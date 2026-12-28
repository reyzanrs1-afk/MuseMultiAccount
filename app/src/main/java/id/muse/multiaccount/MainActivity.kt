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

        val connectionInfo = Button(this).apply {
            text = "STATUS KONEKSI OTOMATIS"
            textSize = 14f
            setOnClickListener { showConnectionInfo() }
        }
        val connectionParams = LinearLayout.LayoutParams(-1, dp(54))
        connectionParams.topMargin = dp(8)
        page.addView(connectionInfo, connectionParams)

        page.addView(TextView(this).apply {
            text = "Setiap akun menyimpan sesi login dan catatan status VPN secara terpisah. Gunakan koneksi yang sesuai dengan aturan layanan Muse."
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

    private fun showConnectionInfo() {
        val p = getSharedPreferences("connection_profiles", MODE_PRIVATE)
        val lines = (1..5).map { slot ->
            val key = "vpn_at_first_open_$slot"
            val status = if (!p.contains(key)) {
                "Belum dicatat — catatan dibuat saat akun pertama kali dibuka"
            } else if (p.getBoolean(key, false)) {
                "VPN aktif saat pertama kali dibuka"
            } else {
                "VPN tidak aktif saat pertama kali dibuka"
            }
            "Akun $slot: $status"
        }.joinToString("\n\n")
        AlertDialog.Builder(this)
            .setTitle("Catatan koneksi per akun")
            .setMessage(lines + "\n\nCatatan ini hanya mendeteksi status VPN aktif/tidak aktif. Aplikasi tidak dapat membaca atau mengunci negara maupun server VPN yang dipilih.")
            .setPositiveButton("Mengerti", null)
            .show()
    }
}
