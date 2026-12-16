package top.niunaijun.blackbox.fake.service;

import android.os.IInterface;

import java.lang.reflect.Method;

import top.niunaijun.blackbox.fake.hook.ClassInvocationStub;
import top.niunaijun.blackbox.utils.MethodParameterUtils;


/**
 * Wraps the IPackageInstaller binder returned by IPackageManager.getPackageInstaller().
 *
 * Android 17 PackageInstallerService validates arguments such as the installer package name
 * with AppOpsManager.checkPackage(Binder.getCallingUid(), packageName). Sandboxed Play Store
 * passes "com.android.vending" while the kernel uid is the host app uid, so the host rejects
 * the call with "Package com.android.vending does not belong to 10380". Rewriting virtual
 * package names to the host package makes those checks pass without changing what the
 * sandboxed app sees.
 */
public class IPackageInstallerProxy extends ClassInvocationStub {
    private final Object mBase;

    public IPackageInstallerProxy(Object base) {
        mBase = base;
    }

    public IInterface wrapper() {
        injectHook();
        return (IInterface) getProxyInvocation();
    }

    @Override
    protected Object getWho() {
        return mBase;
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        MethodParameterUtils.replaceAllAppPkg(args);
        return super.invoke(proxy, method, args);
    }
}
