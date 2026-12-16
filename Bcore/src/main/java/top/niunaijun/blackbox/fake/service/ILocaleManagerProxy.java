package top.niunaijun.blackbox.fake.service;

import android.os.Build;
import android.os.IBinder;
import android.os.LocaleList;

import java.lang.reflect.Method;

import black.android.os.BRServiceManager;
import top.niunaijun.blackbox.fake.hook.BinderInvocationStub;
import top.niunaijun.blackbox.fake.hook.MethodHook;
import top.niunaijun.blackbox.fake.hook.ProxyMethod;

/**
 * The real LocaleManagerService rejects calls coming from a sandboxed package
 * with:
 *   SecurityException: getApplicationLocales: ... READ_APP_SPECIFIC_LOCALES
 *   SecurityException: setApplicationLocales: ... CHANGE_CONFIGURATION
 * because the app's virtual package is not owned by the sandbox uid.
 *
 * Play Store hits both on startup and aborts part of its initialisation, so we
 * answer locally instead: no per-app locale override, nothing to write.
 */
public class ILocaleManagerProxy extends BinderInvocationStub {
    private static final String TAG = "ILocaleManagerProxy";
    private static final String SERVICE_NAME = "locale";

    public ILocaleManagerProxy() {
        super(BRServiceManager.get().getService(SERVICE_NAME));
    }

    @Override
    protected Object getWho() {
        try {
            IBinder binder = BRServiceManager.get().getService(SERVICE_NAME);
            if (binder == null) {
                return null;
            }
            Class<?> stub = Class.forName("android.app.ILocaleManager$Stub");
            Method asInterface = stub.getMethod("asInterface", IBinder.class);
            return asInterface.invoke(null, binder);
        } catch (Throwable t) {
            // Service only exists on Android 13+.
            return null;
        }
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
        replaceSystemService(SERVICE_NAME);
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }

    @ProxyMethod("getApplicationLocales")
    public static class GetApplicationLocales extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                return LocaleList.getEmptyLocaleList();
            }
            return null;
        }
    }

    @ProxyMethod("setApplicationLocales")
    public static class SetApplicationLocales extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) {
            return null;
        }
    }

    @ProxyMethod("getOverrideLocales")
    public static class GetOverrideLocales extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) {
            return null;
        }
    }

    @ProxyMethod("setOverrideLocaleConfig")
    public static class SetOverrideLocaleConfig extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) {
            return null;
        }
    }
}
