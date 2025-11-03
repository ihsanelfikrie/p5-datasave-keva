package id.antasari.p5datasave_230104040214.navigation

import android.content.Context
import android.content.Intent

fun Context.shareApp(appName: String, packageName: String) {
    val shareIntent = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"
        putExtra(
            Intent.EXTRA_TEXT,
            "Check out $appName!\n\nPackage: $packageName"
        )
    }
    startActivity(Intent.createChooser(shareIntent, "Share $appName"))
}