package top.niunaijun.blackboxa.view.gms

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import cbfg.rvadapter.RVAdapter
import com.afollestad.materialdialogs.MaterialDialog
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackboxa.R
import top.niunaijun.blackboxa.bean.GmsBean
import top.niunaijun.blackboxa.databinding.ActivityGmsBinding
import top.niunaijun.blackboxa.util.InjectionUtil
import top.niunaijun.blackboxa.util.inflate
import top.niunaijun.blackboxa.util.toast
import top.niunaijun.blackboxa.view.base.LoadingActivity


class GmsManagerActivity : LoadingActivity() {

    private lateinit var viewModel: GmsViewModel

    private lateinit var mAdapter: RVAdapter<GmsBean>

    private val viewBinding: ActivityGmsBinding by inflate()

    /**
     * True while an install/uninstall is running, so a second row tap cannot
     * queue another job behind the blocking GMS copy.
     */
    private var working = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(viewBinding.root)
        initToolbar(viewBinding.toolbarLayout.toolbar, R.string.gms_manager, true)
        initViewModel()

        initRecyclerView()
    }

    private fun initViewModel() {
        viewModel = ViewModelProvider(this, InjectionUtil.getGmsFactory())[GmsViewModel::class.java]
        showLoading()

        viewModel.mInstalledLiveData.observe(this) {
            hideLoading()
            mAdapter.setItems(it)
        }

        viewModel.mUpdateInstalledLiveData.observe(this) { result ->
            if (result == null) {
                return@observe
            }

            working = false
            hideLoading()

            val items = mAdapter.getItems()
            for (index in items.indices) {
                val bean = items[index]
                if (bean.userID == result.userID) {
                    if (result.success) {
                        bean.isInstalledGms = !bean.isInstalledGms
                    }
                    mAdapter.replaceAt(index, bean)
                    break
                }
            }

            if (result.success) {
                toast(result.msg)
            } else {
                MaterialDialog(this).show {
                    title(R.string.gms_manager)
                    message(text = result.msg)
                    positiveButton(R.string.done)
                }
            }
        }

        viewModel.getInstalledUser()
    }

    private fun initRecyclerView() {
        mAdapter = RVAdapter<GmsBean>(this, GmsAdapter()).bind(viewBinding.recyclerView)
            .setItemClickListener { _, item, _ ->
                if (working) {
                    return@setItemClickListener
                }

                // Read the state from the item, never from the switch view.
                // (The old code cast the layout switch to android.widget.Switch,
                // which crashed for SwitchCompat and left the screen stuck.)
                if (item.isInstalledGms) {
                    confirmUninstall(item)
                } else {
                    confirmInstall(item)
                }
            }
        viewBinding.recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun confirmInstall(item: GmsBean) {
        if (!isGmsAvailable()) {
            showNoGmsDialog()
            return
        }

        MaterialDialog(this).show {
            title(R.string.enable_gms)
            message(R.string.enable_gms_hint)
            positiveButton(R.string.done) {
                startWork { viewModel.installGms(item.userID) }
            }
            negativeButton(R.string.cancel)
        }
    }

    private fun confirmUninstall(item: GmsBean) {
        MaterialDialog(this).show {
            title(R.string.disable_gms)
            message(R.string.disable_gms_hint)
            positiveButton(R.string.done) {
                startWork { viewModel.uninstallGms(item.userID) }
            }
            negativeButton(R.string.cancel)
        }
    }

    private fun startWork(block: () -> Unit) {
        working = true
        showLoading()
        block()
    }

    private fun isGmsAvailable(): Boolean {
        return try {
            BlackBoxCore.get().isSupportGms
        } catch (t: Throwable) {
            t.printStackTrace()
            false
        }
    }

    private fun showNoGmsDialog() {
        MaterialDialog(this).show {
            title(R.string.gms_manager)
            message(R.string.no_gms_hint)
            positiveButton(R.string.done)
        }
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, GmsManagerActivity::class.java)
            context.startActivity(intent)
        }
    }
}
