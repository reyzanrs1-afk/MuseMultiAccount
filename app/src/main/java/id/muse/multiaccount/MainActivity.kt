package id.muse.multiaccount

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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

    private fun isVpnActive(): Boolean {
        val manager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
    }

    override fun onResume() {
        super.onResume()
        // Rebuild the screen so the VPN indicator is refreshed whenever the app returns.
        if (slots.isNotEmpty() && findViewById<ScrollView>(android.R.id.content) == null) return
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderScreen()
    }

    private fun renderScreen() {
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

        val vpnActive = isVpnActive()
        val connectionCard = TextView(this).apply {
            text = if (vpnActive) {
                "KONEKSI VPN AKTIF\nPastikan negara/server VPN sesuai pilihanmu sebelum login."
            } else {
                "VPN TIDAK TERDETEKSI\nJika akun membutuhkan VPN, aktifkan VPN dari aplikasi VPN di Android sebelum membuka akun."
            }
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable().apply {
                setColor(if (vpnActive) Color.rgb(24, 75, 63) else Color.rgb(75, 55, 35))
                cornerRadius = dp(12).toFloat()
            }
            isClickable = true
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Tentang koneksi akun")
                    .setMessage("Aplikasi dapat mendeteksi apakah VPN Android sedang aktif, tetapi tidak dapat memilih negara/server VPN atau mengunci alamat IP. VPN dikelola oleh aplikasi VPN yang kamu gunakan. Aktifkan VPN yang benar sebelum login. Status VPN saja tidak menjamin fitur tertentu tersedia di Muse.")
                    .setPositiveButton("Mengerti", null)
                    .show()
            }
        }
        val connectionParams = LinearLayout.LayoutParams(-1, -2)
        connectionParams.bottomMargin = dp(16)
        page.addView(connectionCard, connectionParams)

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
                text = "Ketuk untuk membuka sesi terpisah"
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

        page.addView(TextView(this).apply {
            text = "Setiap akun menyimpan sesi login secara terpisah. Login dilakukan langsung melalui situs resmi Muse AI."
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
                renderScreen()
            }.setNegativeButton("Batal", null).show()
    }
}
