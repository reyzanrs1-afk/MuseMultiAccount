package id.muse.multiaccount

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("profiles", MODE_PRIVATE)
        val bg = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 42, 24, 24)
            setBackgroundColor(Color.rgb(13, 17, 32))
        }
        bg.addView(TextView(this).apply {
            text = "MUSE MULTI ACCOUNT"
            textSize = 23f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 70))
        bg.addView(TextView(this).apply {
            text = "Kelola hingga 5 sesi Muse AI terpisah"
            textSize = 14f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 42))
        slots.forEachIndexed { i, item ->
            val label = prefs.getString("name_$i", item.first) ?: item.first
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val open = Button(this).apply {
                text = "BUKA  •  $label"
                setOnClickListener { startActivity(Intent(this@MainActivity, item.second)) }
            }
            row.addView(open, LinearLayout.LayoutParams(0, 62, 1f))
            val rename = Button(this).apply {
                text = "✎"
                setOnClickListener { renameSlot(i, label) }
            }
            row.addView(rename, LinearLayout.LayoutParams(58, 62))
            bg.addView(row)
        }
        val proxy = Button(this).apply {
            text = "PENGATURAN PROXY"
            setOnClickListener { showProxyDialog() }
        }
        bg.addView(proxy, LinearLayout.LayoutParams(-1, 58))
        bg.addView(TextView(this).apply {
            text = "Sesi akun disimpan terpisah per slot. Login dilakukan langsung di situs resmi Muse AI."
            textSize = 12f; setTextColor(Color.LTGRAY); setPadding(4,18,4,4)
        })
        setContentView(bg)
    }
    private fun renameSlot(i:Int, old:String) {
        val input = EditText(this).apply { setText(old); hint = "Nama akun" }
        AlertDialog.Builder(this).setTitle("Nama profil").setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                getSharedPreferences("profiles", MODE_PRIVATE).edit().putString("name_$i", input.text.toString().ifBlank { "Akun ${i+1}" }).apply()
                recreate()
            }.setNegativeButton("Batal", null).show()
    }
    private fun showProxyDialog() {
        val p = getSharedPreferences("proxy", MODE_PRIVATE)
        val host = EditText(this).apply { hint = "Host proxy (kosong = langsung)"; setText(p.getString("host","") ?: "") }
        val port = EditText(this).apply { hint = "Port"; inputType = 2; setText(p.getString("port","") ?: "") }
        val box = LinearLayout(this).apply { orientation=1; setPadding(24,8,24,8); addView(host); addView(port) }
        AlertDialog.Builder(this).setTitle("Proxy HTTP/HTTPS")
            .setMessage("Proxy diterapkan pada sesi WebView baru. Gunakan hanya server yang kamu percaya.")
            .setView(box).setPositiveButton("Simpan") { _, _ ->
                p.edit().putString("host",host.text.toString().trim()).putString("port",port.text.toString().trim()).apply()
                Toast.makeText(this,"Pengaturan proxy disimpan",Toast.LENGTH_SHORT).show()
            }.setNeutralButton("Hapus") { _, _ -> p.edit().clear().apply() }
            .setNegativeButton("Batal",null).show()
    }
}
