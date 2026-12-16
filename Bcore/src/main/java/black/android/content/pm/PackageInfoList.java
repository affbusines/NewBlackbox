package black.android.content.pm;

import java.util.List;

import top.niunaijun.blackreflection.annotation.BClassName;
import top.niunaijun.blackreflection.annotation.BConstructor;

/**
 * Android 17 (API 37) changed IPackageManager.getInstalledPackages() to return
 * android.content.pm.PackageInfoList (a final ParceledListSlice subclass) instead
 * of a plain ParceledListSlice. Returning the wrong type makes the framework
 * throw: "Couldn't convert result of type ParceledListSlice to PackageInfoList".
 */
@BClassName("android.content.pm.PackageInfoList")
public interface PackageInfoList {
    @BConstructor
    Object _new(List<?> List0);
}
