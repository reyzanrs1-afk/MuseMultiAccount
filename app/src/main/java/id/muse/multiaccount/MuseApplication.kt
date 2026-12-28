package id.muse.multiaccount

import android.app.Application
import android.os.Build
import android.webkit.WebView

/**
 * Initialize a unique WebView data directory at process startup.
 * This must happen before any WebView-related API is touched in an account process.
 */
class MuseApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val processName = Application.getProcessName()
            val packageName = applicationContext.packageName

            if (processName.startsWith("$packageName:")) {
                val processSuffix = processName.substringAfter(":")
                    .replace(Regex("[^A-Za-z0-9_-]"), "_")
                WebView.setDataDirectorySuffix("muse_$processSuffix")
            }
        }
    }
}
