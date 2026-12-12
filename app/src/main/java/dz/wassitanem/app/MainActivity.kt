package dz.wassitanem.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class MainActivity : Activity() {
    private lateinit var store: android.content.SharedPreferences
    private lateinit var username: EditText
    private lateinit var password: EditText
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
        val masterKey = MasterKey.Builder(this)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        store = EncryptedSharedPreferences.create(
            this, "wassit_secure_vault", masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        showHome()
    }

    private fun baseLayout(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(28, 32, 28, 24)
        setBackgroundColor(0xFFF5F7F6.toInt())
        layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
    }

    private fun showHome() {
        root = baseLayout()
        val title = TextView(this).apply {
            text = "WASSIT ANEM\nمساعدك لخدمات وسيط"
            textSize = 25f; gravity = Gravity.CENTER
            setTextColor(0xFF145B45.toInt()); setPadding(0, 20, 0, 28)
        }
        root.addView(title, match())
        username = EditText(this).apply {
            hint = "اسم المستخدم"; singleLine = true
            setText(store.getString("username", "") ?: "")
        }
        password = EditText(this).apply {
            hint = "كلمة المرور"; singleLine = true
            inputType = 129
            setText(store.getString("password", "") ?: "")
        }
        root.addView(username, match())
        root.addView(password, match())
        root.addView(button("حفظ بيانات الدخول بأمان") {
            store.edit().putString("username", username.text.toString())
                .putString("password", password.text.toString()).apply()
            Toast.makeText(this, "تم حفظ البيانات مشفّرة على هذا الهاتف", Toast.LENGTH_LONG).show()
        }, match())
        root.addView(button("فتح موقع وسيط أونلاين") { showPortal() }, match())
        root.addView(button("حذف بيانات الدخول المحفوظة") {
            store.edit().clear().apply(); username.setText(""); password.setText("")
            Toast.makeText(this, "تم حذف البيانات المحفوظة", Toast.LENGTH_SHORT).show()
        }, match())
        val note = TextView(this).apply {
            text = "تنبيه: هذا إصدار أولي. أدخل بياناتك فقط في الموقع الرسمي، ولا تشارك كلمة المرور مع أي شخص."
            textSize = 14f; setPadding(4, 24, 4, 8); setTextColor(0xFF555555.toInt())
        }
        root.addView(note, match())
        setContentView(root)
    }

    private fun showPortal() {
        val web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    return !(url.startsWith("https://wassitonline.anem.dz/") || url.startsWith("https://anem.dz/"))
                }
            }
            loadUrl("https://wassitonline.anem.dz/")
        }
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(button("رجوع إلى التطبيق") { showHome() }, match())
        page.addView(web, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(page)
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label; isAllCaps = false; setOnClickListener { action() }
    }
    private fun match() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 12 }
}
