package com.rocket.cocbot

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Point
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc

object VisionEngine {
    fun loadTemplate(ctx: Context, name: String): Mat {
        val bmp = BitmapFactory.decodeStream(ctx.assets.open("templates/$name"))
        val m = Mat(); Utils.bitmapToMat(bmp, m)
        Imgproc.cvtColor(m, m, Imgproc.COLOR_RGBA2RGB)
        return m
    }
    
    fun find(screen: Bitmap, tpl: Mat?, threshold: Float = 0.8f): Point? {
        if (tpl == null) return null
        val s = Mat()
        val r = Mat()
        try {
            Utils.bitmapToMat(screen, s)
            Imgproc.cvtColor(s, s, Imgproc.COLOR_RGBA2RGB)
            Imgproc.matchTemplate(s, tpl, r, Imgproc.TM_CCOEFF_NORMED)
            val mmr = Core.minMaxLoc(r)
            return if (mmr.maxVal >= threshold) {
                Point(mmr.maxLoc.x.toInt() + tpl.cols() / 2, mmr.maxLoc.y.toInt() + tpl.rows() / 2)
            } else null
        } catch (e: Exception) { 
            return null 
        } finally {
            s.release()
            r.release()
        }
    }
}
