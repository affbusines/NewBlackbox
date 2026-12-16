package top.niunaijun.blackboxa.data

import androidx.lifecycle.MutableLiveData
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackboxa.R
import top.niunaijun.blackboxa.app.AppManager
import top.niunaijun.blackboxa.bean.GmsBean
import top.niunaijun.blackboxa.bean.GmsInstallBean
import top.niunaijun.blackboxa.util.getString


class GmsRepository {


    fun getGmsInstalledList(mInstalledLiveData: MutableLiveData<List<GmsBean>>) {
        val userList = arrayListOf<GmsBean>()

        try {
            BlackBoxCore.get().users.forEach {
                val userId = it.id
                val userName =
                    AppManager.mRemarkSharedPreferences.getString("Remark$userId", "User $userId") ?: ""
                val isInstalled = BlackBoxCore.get().isInstallGms(userId)
                val bean = GmsBean(userId, userName, isInstalled)
                userList.add(bean)
            }
        } catch (t: Throwable) {
            t.printStackTrace()
        }

        mInstalledLiveData.postValue(userList)
    }

    /**
     * Installs the Google packages that exist on the host device into [userID].
     *
     * GmsCore only copies packages that the host phone actually has, so the
     * engine can report success while nothing was installed (for example on a
     * phone without Google Play Services). We therefore verify the result with
     * isInstallGms() instead of trusting the return value, and always post a
     * result so the screen can never stay stuck on the loading dialog.
     */
    fun installGms(
        userID: Int,
        mUpdateInstalledLiveData: MutableLiveData<GmsInstallBean>
    ) {
        var success = false
        var msg = ""

        try {
            val installResult = BlackBoxCore.get().installGms(userID)
            success = installResult.success && BlackBoxCore.get().isInstallGms(userID)

            msg = when {
                success -> getString(R.string.install_success)
                !installResult.success -> installResult.msg?.takeIf { it.isNotBlank() }
                    ?: getString(R.string.install_fail_no_msg)
                else -> getString(R.string.gms_install_incomplete)
            }
        } catch (t: Throwable) {
            t.printStackTrace()
            msg = getString(R.string.gms_install_incomplete)
        }

        mUpdateInstalledLiveData.postValue(GmsInstallBean(userID, success, msg))
    }

    fun uninstallGms(
        userID: Int,
        mUpdateInstalledLiveData: MutableLiveData<GmsInstallBean>
    ) {
        var success = false
        var msg = ""

        try {
            if (BlackBoxCore.get().isInstallGms(userID)) {
                success = BlackBoxCore.get().uninstallGms(userID)
            } else {
                // Nothing installed, the switch is already in the right state.
                success = true
            }
            msg = if (success) {
                getString(R.string.uninstall_success)
            } else {
                getString(R.string.uninstall_fail)
            }
        } catch (t: Throwable) {
            t.printStackTrace()
            success = false
            msg = getString(R.string.uninstall_fail)
        }

        mUpdateInstalledLiveData.postValue(GmsInstallBean(userID, success, msg))
    }
}
