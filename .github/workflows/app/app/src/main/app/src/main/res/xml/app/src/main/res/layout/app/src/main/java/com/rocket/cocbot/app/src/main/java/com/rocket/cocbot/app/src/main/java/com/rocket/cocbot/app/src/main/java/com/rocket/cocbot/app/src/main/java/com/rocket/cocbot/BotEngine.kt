package com.rocket.cocbot

import android.content.Context
import org.opencv.android.OpenCVLoader
import kotlin.random.Random

object BotEngine {
    private var running = false
    private var thread: Thread? = null

    fun start(ctx: Context, log: (String) -> Unit) {
        if (running) return
        if (!OpenCVLoader.initLocal()) { log("OpenCV не загрузился"); return }
        val tplAttack = VisionEngine.loadTemplate(ctx, "attack.png")
        val tplNext   = VisionEngine.loadTemplate(ctx, "next.png")
        val tplHome   = VisionEngine.loadTemplate(ctx, "home.png")
        val tplCollect= VisionEngine.loadTemplate(ctx, "collect.png")

        running = true
        thread = Thread {
            while (running) {
                val cap = ScreenCaptureService.instance ?: run {
                    Thread.sleep(500); return@Thread
                }
                val acc = BotAccessibilityService.instance ?: run {
                    Thread.sleep(500); return@Thread
                }
                val frame = cap.grabFrame()
                if (frame != null) {
                    val home = VisionEngine.find(frame, tplHome, 0.85f)
                    val collect = VisionEngine.find(frame, tplCollect, 0.85f)
                    val attack = VisionEngine.find(frame, tplAttack, 0.85f)
                    val next = VisionEngine.find(frame, tplNext, 0.85f)

                    when {
                        home != null -> { acc.tap(home.x, home.y); log("→ Home") }
                        collect != null -> { acc.tap(collect.x, collect.y); log("→ Сбор") }
                        attack != null -> { acc.tap(attack.x, attack.y); log("→ Атака") }
                        next != null -> { acc.tap(next.x, next.y); log("→ Next") }
                        else -> {}
                    }
                }
                Thread.sleep(Random.nextLong(700, 1800))
            }
        }.also { it.start() }
    }

    fun stop() { running = false; thread?.interrupt(); thread = null }
}
