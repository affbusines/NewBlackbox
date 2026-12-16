package top.niunaijun.blackbox.fake.delegate;

import android.app.IBinderSession;
import android.app.IServiceConnection;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Wraps the app's IServiceConnection so the sandbox can rewrite the component
 * name the service was bound with.
 *
 * Android 17 (API 37) changed IServiceConnection.connected() to take an
 * IBinderSession argument. The platform Stub then dispatches to that 4-arg
 * method, which this class used to leave unimplemented -> AbstractMethodError
 * inside a binder transaction, killing the sandboxed app (GMS, YouTube, Uber...).
 *
 * The forwarding is done reflectively so the same class works on every API
 * level: 4 args (37+), 3 args (26..36) or 2 args (<=25).
 */
public class ServiceConnectionDelegate extends IServiceConnection.Stub {
    private static final Map<IBinder, ServiceConnectionDelegate> sServiceConnectDelegate = new HashMap<>();
    private final IServiceConnection mConn;
    private final ComponentName mComponentName;

    private ServiceConnectionDelegate(IServiceConnection mConn, ComponentName targetComponent) {
        this.mConn = mConn;
        this.mComponentName = targetComponent;
    }

    public static ServiceConnectionDelegate getDelegate(IBinder iBinder) {
        return sServiceConnectDelegate.get(iBinder);
    }

    public static IServiceConnection createProxy(IServiceConnection base, Intent intent) {
        final IBinder iBinder = base.asBinder();
        ServiceConnectionDelegate delegate = sServiceConnectDelegate.get(iBinder);
        if (delegate == null) {
            try {
                iBinder.linkToDeath(new IBinder.DeathRecipient() {
                    @Override
                    public void binderDied() {
                        sServiceConnectDelegate.remove(iBinder);
                        iBinder.unlinkToDeath(this, 0);
                    }
                }, 0);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
            delegate = new ServiceConnectionDelegate(base, intent.getComponent());
            sServiceConnectDelegate.put(iBinder, delegate);
        }
        return delegate;
    }

    /**
     * Android 17+ entry point, dispatched by the platform Stub.
     */
    @Override
    public void connected(ComponentName name, IBinder service, IBinderSession session, boolean dead) throws RemoteException {
        forward(service, session, dead);
    }

    /**
     * Entry point on Android 8..16, dispatched by the platform Stub there.
     */
    public void connected(ComponentName name, IBinder service, boolean dead) throws RemoteException {
        forward(service, null, dead);
    }

    /**
     * Entry point before Android 8.
     */
    public void connected(ComponentName name, IBinder service) throws RemoteException {
        forward(service, null, false);
    }

    private void forward(IBinder service, IBinderSession session, boolean dead) {
        try {
            // Resolves to the platform's IServiceConnection at runtime, which has
            // the exact overload this Android version expects.
            Class<?> iface = Class.forName("android.app.IServiceConnection");
            Method connected4 = null;
            Method connected3 = null;
            Method connected2 = null;
            for (Method m : iface.getMethods()) {
                if (!"connected".equals(m.getName())) {
                    continue;
                }
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 4 && p[0] == ComponentName.class && p[1] == IBinder.class) {
                    connected4 = m;
                } else if (p.length == 3 && p[0] == ComponentName.class && p[1] == IBinder.class) {
                    connected3 = m;
                } else if (p.length == 2 && p[0] == ComponentName.class && p[1] == IBinder.class) {
                    connected2 = m;
                }
            }

            if (connected4 != null) {
                connected4.invoke(mConn, mComponentName, service, session, dead);
            } else if (connected3 != null) {
                connected3.invoke(mConn, mComponentName, service, dead);
            } else if (connected2 != null) {
                connected2.invoke(mConn, mComponentName, service);
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
}
