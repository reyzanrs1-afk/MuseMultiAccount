package id.muse.multiaccount

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val slots = listOf(
        "Akun 1" to AccountActivity::class.java,
        "Akun 2" to Account2Activity::class.java,
        "Akun 3" to Account3Activity::class.java,
        "Akun 4" to Account4Activity::class.java,
        "Akun 5" to Account5Activity::class.java
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("profiles", MODE_PRIVATE)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
            setBackgroundColor(Color.rgb(13, 17, 32))
        }

        page.addView(TextView(this).apply {
            text = "MUSE MULTI ACCOUNT"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(58)))

        page.addView(TextView(this).apply {
            text = "Kelola hingga 5 sesi Muse AI terpisah"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(42)))

        val gap = dp(12)
        slots.forEachIndexed { i, item ->
            val label = prefs.getString("name_$i", item.first) ?: item.first

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), dp(12), dp(12), dp(12))
                background = GradientDrawable().apply {
                    setColor(Color.rgb(30, 39, 62))
                    cornerRadius = dp(14).toFloat()
                    setStroke(dp(1), Color.rgb(62, 78, 110))
                }
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    startActivity(Intent(this@MainActivity, item.second))
                }
            }

            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
            }
            details.addView(TextView(this).apply {
                text = label
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
            })
            details.addView(TextView(this).apply {
                text = "Ketuk untuk masuk dan login"
                textSize = 12f
                setTextColor(Color.LTGRAY)
                setPadding(0, dp(4), 0, 0)
            })
            card.addView(details, LinearLayout.LayoutParams(0, -2, 1f))

            val edit = TextView(this).apply {
                text = "✎"
                textSize = 22f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                contentDescription = "Ubah nama $label"
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setOnClickListener { renameSlot(i, label) }
            }
            card.addView(edit, LinearLayout.LayoutParams(dp(48), dp(48)))

            val cardParams = LinearLayout.LayoutParams(-1, dp(88))
            cardParams.bottomMargin = gap
            page.addView(card, cardParams)
        }

        val proxy = Button(this).apply {
            text = "PENGATURAN PROXY"
            textSize = 14f
            setOnClickListener { showProxyDialog() }
        }
        val proxyParams = LinearLayout.LayoutParams(-1, dp(54))
        proxyParams.topMargin = dp(8)
        page.addView(proxy, proxyParams)

        page.addView(TextView(this).apply {
            text = "Setiap slot menyimpan sesi login secara terpisah. Login dilakukan langsung melalui situs resmi Muse AI."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(dp(4), dp(18), dp(4), dp(4))
            gravity = Gravity.CENTER
        })

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(page)
            setBackgroundColor(Color.rgb(13, 17, 32))
        }
        setContentView(scroll)
    }

    private fun renameSlot(i: Int, old: String) {
        val input = EditText(this).apply { setText(old); hint = "Nama akun" }
        AlertDialog.Builder(this).setTitle("Nama profil").setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                getSharedPreferences("profiles", MODE_PRIVATE).edit()
                    .putString("name_$i", input.text.toString().ifBlank { "Akun ${i + 1}" })
                    .apply()
                recreate()
            }.setNegativeButton("Batal", null).show()
    }

    private fun showProxyDialog() {
        val p = getSharedPreferences("proxy", MODE_PRIVATE)
        val host = EditText(this).apply {
            hint = "Host proxy (kosong = langsung)"
            setText(p.getString("host", "") ?: "")
        }
        val port = EditText(this).apply {
            hint = "Port"
            inputType = 2
            setText(p.getString("port", "") ?: "")
        }
        val box = LinearLayout(this).apply {
            orientation = 1
            setPadding(dp(24), dp(8), dp(24), dp(8))
            addView(host)
            addView(port)
        }
        AlertDialog.Builder(this).setTitle("Proxy HTTP/HTTPS")
            .setMessage("Proxy diterapkan pada sesi WebView baru. Gunakan hanya server yang kamu percaya.")
            .setView(box).setPositiveButton("Simpan") { _, _ ->
                p.edit().putString("host", host.text.toString().trim())
                    .putString("port", port.text.toString().trim()).apply()
                Toast.makeText(this, "Pengaturan proxy disimpan", Toast.LENGTH_SHORT).show()
            }.setNeutralButton("Hapus") { _, _ -> p.edit().clear().apply() }
            .setNegativeButton("Batal", null).show()
    }
}
