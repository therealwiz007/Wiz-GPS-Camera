package com.wizlabs.gpscamera

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder

/** "Send feedback": a mail draft to the developer with the app version, Android version and device model only (PLAN §10). */
object Feedback {
    const val ADDRESS = "valvetecho77@gmail.com"

    fun subject(appName: String, versionName: String) = "$appName $versionName feedback"

    /** No IDs, no logs: just enough to reproduce a problem. */
    fun body(versionName: String, versionCode: Int, androidRelease: String, sdk: Int, device: String) =
        "\n\n---\nApp: $versionName ($versionCode)\nAndroid: $androidRelease (API $sdk)\nDevice: $device\n"

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")

    /** `mailto:` URI string with subject and body, safe for any mail app. */
    fun mailto(subject: String, body: String) = "mailto:$ADDRESS?subject=${enc(subject)}&body=${enc(body)}"

    fun send(context: Context) {
        val version = runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
        val name = version?.versionName ?: BuildConfig.VERSION_NAME
        val code = BuildConfig.VERSION_CODE
        val device = listOf(android.os.Build.MANUFACTURER, android.os.Build.MODEL).filter { it.isNotBlank() }.joinToString(" ")
        val uri = Uri.parse(mailto(subject("Wiz GPS Camera", name), body(name, code, android.os.Build.VERSION.RELEASE, android.os.Build.VERSION.SDK_INT, device)))
        val intent = Intent(Intent.ACTION_SENDTO, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            runCatching {
                (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("email", ADDRESS))
            }
            Toast.makeText(context, context.getString(R.string.feedback_no_mail, ADDRESS), Toast.LENGTH_LONG).show()
        }
    }
}
