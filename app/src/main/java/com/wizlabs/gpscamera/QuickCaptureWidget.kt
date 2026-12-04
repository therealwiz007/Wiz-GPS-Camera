package com.wizlabs.gpscamera

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.util.Size
import android.widget.RemoteViews

/**
 * Quick-capture home widget (2 x 1): a teal shutter tile, the current project and the last photo. Tapping it opens the
 * camera; the GPS gate still applies. It reads no location, makes no network call and shows no ad. The project name comes
 * from the app's own settings, the thumbnail from the app's own newest photo (the same one the camera screen shows).
 */
class QuickCaptureWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { manager.updateAppWidget(it, views(context)) }
    }

    companion object {
        /** Redraws every placed widget (after a photo is saved, or when the app stops). Cheap and safe to call often. */
        fun refresh(context: Context) {
            runCatching {
                val app = context.applicationContext
                val manager = AppWidgetManager.getInstance(app)
                val ids = manager.getAppWidgetIds(ComponentName(app, QuickCaptureWidget::class.java))
                if (ids.isNotEmpty()) ids.forEach { manager.updateAppWidget(it, views(app)) }
            }
        }

        private fun views(context: Context): RemoteViews {
            val rv = RemoteViews(context.packageName, R.layout.widget_quick_capture)
            val id = context.getSharedPreferences("wiz_settings", Context.MODE_PRIVATE).getString("projectId", "") ?: ""
            val project = runCatching { ProjectStore(context).byId(id)?.name }.getOrNull()
            rv.setTextViewText(R.id.widget_project, project ?: context.getString(R.string.widget_no_project))
            val thumb = runCatching {
                loadPhotos(context).firstOrNull()?.let { context.contentResolver.loadThumbnail(it.uri, Size(160, 160), null) }
            }.getOrNull()
            if (thumb != null) {
                rv.setImageViewBitmap(R.id.widget_thumb, rounded(thumb))
                rv.setViewVisibility(R.id.widget_thumb, android.view.View.VISIBLE)
            } else rv.setViewVisibility(R.id.widget_thumb, android.view.View.GONE)
            val open = Intent(context, MainActivity::class.java)
                .setAction(LaunchIntents.ACTION_NEW_PHOTO)
                .putExtra(LaunchIntents.EXTRA_OPEN_CAMERA, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            val pi = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            rv.setOnClickPendingIntent(R.id.widget_root, pi)
            return rv
        }

        private fun rounded(src: Bitmap): Bitmap {
            val side = minOf(src.width, src.height)
            val out = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
            val c = Canvas(out)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            c.drawRoundRect(RectF(0f, 0f, side.toFloat(), side.toFloat()), side * 0.2f, side * 0.2f, p)
            p.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            c.drawBitmap(src, (side - src.width) / 2f, (side - src.height) / 2f, p)
            return out
        }
    }
}
