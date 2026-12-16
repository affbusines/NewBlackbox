package top.niunaijun.blackboxa.view.setting

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackboxa.R
import top.niunaijun.blackboxa.app.AppManager
import top.niunaijun.blackboxa.databinding.FragmentSettingBinding
import top.niunaijun.blackboxa.databinding.ItemSettingRowBinding
import top.niunaijun.blackboxa.util.inflate
import top.niunaijun.blackboxa.util.toast
import top.niunaijun.blackboxa.view.fake.FakeManagerActivity
import top.niunaijun.blackboxa.view.gms.GmsManagerActivity
import top.niunaijun.blackboxa.view.list.ListActivity
import top.niunaijun.blackboxa.view.main.MainActivity

/**
 * Card based settings screen.
 *
 * All toggles are the plain BlackBox engine options - there is no paid tier,
 * wallet or premium gate anywhere in this app.
 */
class SettingFragment : Fragment() {

    private val viewBinding: FragmentSettingBinding by inflate()

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        return viewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewBinding.tvVersion.text = "BlackBox Virtual Engine v${appVersion()}"

        viewBinding.cardAddApp.setOnClickListener {
            try {
                val intent = Intent(requireContext(), MainActivity::class.java)
                intent.putExtra("open_picker", true)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intent)
            } catch (e: Exception) {
                // ignore
            }
        }

        viewBinding.cardFakeLocation.setOnClickListener {
            try {
                startActivity(Intent(requireContext(), FakeManagerActivity::class.java)
                        .putExtra("userID", 0))
            } catch (e: Exception) {
                // ignore
            }
        }

        val gmsSupported = try {
            BlackBoxCore.get().isSupportGms
        } catch (e: Exception) {
            false
        }

        addLinkRow(
                R.drawable.ic_globe,
                getString(R.string.gms_manager),
                getString(if (gmsSupported) R.string.gms_summary else R.string.no_gms)
        ) {
            if (gmsSupported) {
                GmsManagerActivity.start(requireContext())
            } else {
                toast(R.string.no_gms)
            }
        }

        addSwitchRow(
                R.drawable.ic_shield,
                getString(R.string.hide_root),
                getString(R.string.hide_root_summary),
                AppManager.mBlackBoxLoader.hideRoot()
        ) { enabled ->
            AppManager.mBlackBoxLoader.invalidHideRoot(enabled)
            toast(R.string.restart_module)
        }

        addSwitchRow(
                R.drawable.ic_cpu,
                getString(R.string.daemon_enable),
                getString(R.string.daemon_summary),
                AppManager.mBlackBoxLoader.daemonEnable()
        ) { enabled ->
            AppManager.mBlackBoxLoader.invalidDaemonEnable(enabled)
            toast(R.string.restart_module)
        }

        addSwitchRow(
                R.drawable.ic_lock,
                getString(R.string.use_vpn_network),
                getString(R.string.use_vpn_network_summary),
                AppManager.mBlackBoxLoader.useVpnNetwork()
        ) { enabled ->
            AppManager.mBlackBoxLoader.invalidUseVpnNetwork(enabled)
            toast(R.string.restart_module)
        }

        addSwitchRow(
                R.drawable.ic_shield_check,
                getString(R.string.disable_flag_secure),
                getString(R.string.disable_flag_secure_summary),
                AppManager.mBlackBoxLoader.disableFlagSecure()
        ) { enabled ->
            AppManager.mBlackBoxLoader.invalidDisableFlagSecure(enabled)
            toast(R.string.restart_module)
        }

        addLinkRow(
                R.drawable.ic_send,
                getString(R.string.send_logs_title),
                getString(R.string.send_logs_summary)
        ) {
            sendLogs()
        }

        addLinkRow(
                R.drawable.ic_info,
                getString(R.string.open_source_path),
                getString(R.string.open_source_summary)
        ) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://github.com/ALEX5402/NewBlackbox")))
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    private fun appVersion(): String {
        return try {
            requireContext().packageManager
                    .getPackageInfo(requireContext().packageName, 0).versionName ?: "-"
        } catch (e: Exception) {
            "-"
        }
    }

    private fun addSwitchRow(
            icon: Int,
            title: String,
            subtitle: String,
            checked: Boolean,
            onChange: (Boolean) -> Unit
    ) {
        try {
            val row = ItemSettingRowBinding.inflate(layoutInflater, viewBinding.containerOthers, false)
            row.icon.setImageResource(icon)
            row.title.text = title
            row.subtitle.text = subtitle
            row.chevron.visibility = View.GONE
            row.switchView.visibility = View.VISIBLE
            row.switchView.isChecked = checked
            row.switchView.setOnCheckedChangeListener { _, isChecked -> onChange(isChecked) }
            addWithMargin(row)
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun addLinkRow(
            icon: Int,
            title: String,
            subtitle: String,
            onClick: () -> Unit
    ) {
        try {
            val row = ItemSettingRowBinding.inflate(layoutInflater, viewBinding.containerOthers, false)
            row.icon.setImageResource(icon)
            row.title.text = title
            row.subtitle.text = subtitle
            row.switchView.visibility = View.GONE
            row.chevron.visibility = View.VISIBLE
            row.root.setOnClickListener { onClick() }
            addWithMargin(row)
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun addWithMargin(row: ItemSettingRowBinding) {
        val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = (10 * resources.displayMetrics.density).toInt()
        row.root.layoutParams = params
        viewBinding.containerOthers.addView(row.root)
    }

    private fun sendLogs() {
        try {
            BlackBoxCore.get().sendLogs(
                    "Manual Log Upload from Settings",
                    true,
                    object : BlackBoxCore.LogSendListener {
                        override fun onSuccess() {
                            activity?.runOnUiThread { toast("Logs sent") }
                        }

                        override fun onFailure(error: String?) {
                            activity?.runOnUiThread { toast(error ?: "Log upload failed") }
                        }
                    }
            )
            toast("Sending logs...")
        } catch (e: Exception) {
            toast("Log upload failed")
        }
    }
}
