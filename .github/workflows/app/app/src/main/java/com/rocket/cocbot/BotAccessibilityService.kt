package com.rocket.cocbot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class BotAccessibilityService : AccessibilityService() {
    companion object { var instance: BotAccessibilityService? = null }
    override fun onServiceConnected() { instance = this }
    
    fun tap(x: Int, y: Int) {
        val p = Path(); p.moveTo(x.toFloat(), y.toFloat())
        val g = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p, 0, 60)).build()
        dispatchGesture(g, null, null)
    }

    fun swipe(startX: Int, startY: Int, endX: Int, endY: Int, duration: Long) {
        val p = Path(); p.moveTo(startX.toFloat(), startY.toFloat()); p.lineTo(endX.toFloat(), endY.toFloat())
        val g = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p, 0, duration)).build()
        dispatchGesture(g, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
