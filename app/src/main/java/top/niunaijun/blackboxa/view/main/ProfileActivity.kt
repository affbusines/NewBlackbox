package top.niunaijun.blackboxa.view.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import top.niunaijun.blackboxa.R
import top.niunaijun.blackboxa.app.AppManager
import top.niunaijun.blackboxa.databinding.ActivityProfileBinding
import top.niunaijun.blackboxa.databinding.ItemInfoRowBinding
import top.niunaijun.blackboxa.util.inflate
import top.niunaijun.blackboxa.view.base.BaseActivity

class ProfileActivity : BaseActivity() {

    private val viewBinding: ActivityProfileBinding by inflate()

    private var userId = 0

    companion object {
        fun start(context: Context, userId: Int) {
            val intent = Intent(context, ProfileActivity::class.java)
            intent.putExtra("userID", userId)
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(viewBinding.root)

        userId = intent.getIntExtra("userID", 0)

        viewBinding.btnBack.setOnClickListener { finish() }
        viewBinding.btnSource.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/ALEX5402/NewBlackbox")))
        }

        fillHeader()
        fillInfo()
    }

    private fun fillHeader() {
        val remark = AppManager.mRemarkSharedPreferences.getString("Remark$userId", null)
        viewBinding.tvName.text =
                if (remark.isNullOrBlank()) "BlackBox User" else remark
        viewBinding.tvSubtitle.text = "${getString(R.string.local_profile)} • User $userId"
        viewBinding.tvFooter.text =
                "BlackBox Virtual Engine v${appVersion()} • ${Build.SUPPORTED_ABIS.firstOrNull() ?: "-"}"
    }

    private fun appVersion(): String {
        return try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "-"
        } catch (e: Exception) {
            "-"
        }
    }

    private fun fillInfo() {
        val deviceId = try {
            Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID) ?: "-"
        } catch (e: Exception) {
            "-"
        }

        addRow(R.drawable.ic_phone, getString(R.string.device_model),
                "${Build.MANUFACTURER} ${Build.MODEL}".trim())

        addRow(R.drawable.ic_android, getString(R.string.android_version),
                "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")

        addRow(R.drawable.ic_cpu, getString(R.string.architecture),
                Build.SUPPORTED_ABIS.firstOrNull() ?: "-")

        addRow(R.drawable.ic_copy, getString(R.string.device_id), deviceId, copyable = true)

        addRow(R.drawable.ic_apps, getString(R.string.app_version), appVersion())
    }

    private fun addRow(icon: Int, label: String, value: String, copyable: Boolean = false) {
        try {
            val row = ItemInfoRowBinding.inflate(layoutInflater, viewBinding.containerInfo, false)
            row.icon.setImageResource(icon)
            row.label.text = label
            row.value.text = value

            if (copyable) {
                row.copy.visibility = View.VISIBLE
                row.copy.setOnClickListener {
                    copyToClipboard(value)
                }
            }

            if (viewBinding.containerInfo.childCount > 0) {
                viewBinding.containerInfo.addView(divider())
            }
            viewBinding.containerInfo.addView(row.root)
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun divider(): View {
        val view = View(this)
        val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (1 * resources.displayMetrics.density).toInt()
        )
        val margin = (14 * resources.displayMetrics.density).toInt()
        params.marginStart = margin
        params.marginEnd = margin
        view.layoutParams = params
        view.setBackgroundColor(0xFF1B2739.toInt())
        return view
    }

    private fun copyToClipboard(text: String) {
        try {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Device ID", text))
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            // ignore
        }
    }
}
