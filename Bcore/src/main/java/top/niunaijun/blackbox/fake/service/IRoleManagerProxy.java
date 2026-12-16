package top.niunaijun.blackbox.fake.service;

import android.os.IBinder;

import java.lang.reflect.Method;

import black.android.app.role.BRIRoleManagerStub;
import black.android.os.BRServiceManager;
import top.niunaijun.blackbox.fake.hook.BinderInvocationStub;
import top.niunaijun.blackbox.utils.MethodParameterUtils;
import top.niunaijun.blackbox.utils.Slog;

/**
 * Android's RoleManager validates every call with
 * AppOpsManager.checkPackage(Binder.getCallingUid(), packageName). Inside the sandbox the
 * calling uid is BlackBox's uid while the package name is the cloned app's, so services such
 * as RoleService throw:
 *   SecurityException: Package org.mozilla.firefox does not belong to 10384
 * Firefox crashed on startup because of RoleManager.isRoleHeld(BROWSER). Rewriting the
 * package arguments to the host package keeps the host validation happy while the cloned app
 * still gets a sane answer.
 */
public class IRoleManagerProxy extends BinderInvocationStub {
    private static final String TAG = "IRoleManagerProxy";
    private static final String SERVICE_NAME = "role";

    public IRoleManagerProxy() {
        super(BRServiceManager.get().getService(SERVICE_NAME));
    }

    @Override
    protected Object getWho() {
        return BRIRoleManagerStub.get().asInterface(BRServiceManager.get().getService(SERVICE_NAME));
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
        replaceSystemService(SERVICE_NAME);
    }

    @Override
    public boolean isBadEnv() {
        return BRServiceManager.get().getService(SERVICE_NAME) == null;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        MethodParameterUtils.replaceAllAppPkg(args);
        try {
            return super.invoke(proxy, method, args);
        } catch (SecurityException e) {
            Slog.w(TAG, "SecurityException in " + method.getName() + ", returning default", e);
            Class<?> returnType = method.getReturnType();
            if (returnType == boolean.class) {
                return false;
            }
            if (returnType == int.class) {
                return 0;
            }
            return null;
        }
    }
}
