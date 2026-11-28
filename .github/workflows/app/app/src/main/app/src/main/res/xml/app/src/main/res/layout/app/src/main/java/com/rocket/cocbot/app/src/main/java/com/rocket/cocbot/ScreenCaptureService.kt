package com.rocket.cocbot

import android.app.*
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.IBinder
import android.util.DisplayMetrics

class ScreenCaptureService : Service() {
    companion object { var instance: ScreenCaptureService? = null }
    private var projection: MediaProjection? = null
    private var imageReader: ImageReader? = null
    private var vDisplay: VirtualDisplay? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        val ch = NotificationChannel("bot", "Bot", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        val notif = Notification.Builder(this, "bot").setContentTitle("CoC Bot").setContentText("Работает").build()
        startForeground(1, notif)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val code = intent?.getIntExtra("resultCode", 0) ?: return START_STICKY
        val data = intent.getParcelableExtra<Intent>("data") ?: return START_STICKY
        val mgr = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection = mgr.getMediaProjection(code, data)
        val m = resources.displayMetrics
        imageReader = ImageReader.newInstance(m.widthPixels, m.heightPixels, PixelFormat.RGBA_8888, 2)
        vDisplay = projection?.createVirtualDisplay(
            "cap", m.widthPixels, m.heightPixels, m.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader!!.surface, null, null
        )
        return START_STICKY
    }

    fun grabFrame(): Bitmap? {
        val img = imageReader?.acquireLatestImage() ?: return null
        val buf = img.planes[0].buffer
        val bmp = Bitmap.createBitmap(img.width, img.height, Bitmap.Config.ARGB_8888)
        bmp.copyPixelsFromBuffer(buf)
        img.close()
        return bmp
    }

    override fun onDestroy() {
        vDisplay?.release(); imageReader?.close(); projection?.stop(); instance = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
