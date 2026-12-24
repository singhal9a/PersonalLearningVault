package com.singhal9a.personallearningvault

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private var pendingShare: JSONObject? = null
    private var pendingBackupJson: String? = null
    private lateinit var createBackupLauncher: ActivityResultLauncher<String>
    private lateinit var openBackupLauncher: ActivityResultLauncher<Array<String>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createBackupLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null) {
                try {
                    contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(pendingBackupJson ?: "{}") }
                    Toast.makeText(this, "Backup saved", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Could not save backup: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
            pendingBackupJson = null
        }
        openBackupLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) importBackup(uri)
        }

        webView = WebView(this)
        setContentView(webView)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.databaseEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.allowContentAccess = false
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(VaultBridge(), "AndroidVault")
        handleShareIntent(intent)
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
        val payload = pendingShare?.toString() ?: "null"
        if (::webView.isInitialized) {
            webView.post {
                webView.evaluateJavascript("window.receiveNativeShare && window.receiveNativeShare($payload)", null)
            }
        }
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val sharedText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val sharedTitle = intent.getStringExtra(Intent.EXTRA_SUBJECT)
            ?: intent.getCharSequenceExtra(Intent.EXTRA_TITLE)?.toString()
            ?: ""
        val stream = if (intent.type?.startsWith("image/") == true) intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)?.toString() else null
        if (sharedText.isBlank() && stream.isNullOrBlank()) return

        pendingShare = JSONObject().apply {
            put("text", sharedText)
            put("title", sharedTitle)
            put("mediaUri", stream ?: JSONObject.NULL)
            put("mimeType", intent.type ?: "text/plain")
            put("receivedAt", System.currentTimeMillis())
        }
    }

    private fun importBackup(uri: Uri) {
        try {
            val content = contentResolver.openInputStream(uri)?.use { input ->
                BufferedReader(InputStreamReader(input)).readText()
            } ?: throw IllegalStateException("Unable to read selected file")
            val quoted = JSONObject.quote(content)
            webView.post {
                webView.evaluateJavascript("window.importBackupFromNative && window.importBackupFromNative($quoted)", null)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Could not import backup: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    inner class VaultBridge {
        @JavascriptInterface
        fun consumePendingShare(): String {
            val result = pendingShare?.toString() ?: "null"
            pendingShare = null
            return result
        }

        @JavascriptInterface
        fun exportBackup(json: String) {
            runOnUiThread {
                pendingBackupJson = json
                val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
                createBackupLauncher.launch("PLV-backup-$stamp.json")
            }
        }

        @JavascriptInterface
        fun requestImportBackup() {
            runOnUiThread { openBackupLauncher.launch(arrayOf("application/json", "text/json", "text/plain")) }
        }

        @JavascriptInterface
        fun copyText(text: String) {
            runOnUiThread {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Personal Learning Vault", text))
                Toast.makeText(this@MainActivity, "Copied to clipboard", Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun openChatGPT() {
            runOnUiThread {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/")))
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Could not open ChatGPT", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    @Deprecated("Deprecated in Android API; retained for WebView back navigation compatibility")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
