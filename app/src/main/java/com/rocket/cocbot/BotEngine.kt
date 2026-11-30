package com.rocket.cocbot

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Point
import org.opencv.android.OpenCVLoader
import org.opencv.core.Mat
import kotlin.random.Random

object BotEngine {
    private var running = false
    private var thread: Thread? = null

    fun start(ctx: Context, log: (String) -> Unit) {
        if (running) return
        if (!OpenCVLoader.initLocal()) { log("Ошибка: OpenCV не загружен"); return }

        running = true
        thread = Thread {
            try {
                val allFiles = ctx.assets.list("templates") ?: emptyArray()
                
                val tplAttackMain = loadIfExists(ctx, "btn_attack_main.png")
                val tplBuild = loadIfExists(ctx, "btn_build.png")
                val tplCollect = loadIfExists(ctx, "btn_collect.png")
                val tplFind = loadIfExists(ctx, "btn_find.png")
                val tplAttackArmy = loadIfExists(ctx, "btn_attack_army.png")
                val tplClose = loadIfExists(ctx, "btn_close_x.png")
                val tplUpgrade = loadIfExists(ctx, "btn_confirm_upgrade.png")
                val tplHome = loadIfExists(ctx, "btn_home.png")
                val tplConfirmBuild = loadIfExists(ctx, "btn_confirm_build.png")
                val tplClosePopup = loadIfExists(ctx, "btn_close_popup.png")
                val tplRemove = loadIfExists(ctx, "btn_remove_obstacle.png")

                val troops = allFiles.filter { it.startsWith("troop_") }.map { loadIfExists(ctx, it) }.filterNotNull()
                val obstacles = allFiles.filter { it.startsWith("obstacle_") }.map { loadIfExists(ctx, it) }.filterNotNull()

                log("Загружено войск: ${troops.size}, препятствий: ${obstacles.size}")

                while (running) {
                    val cap = ScreenCaptureService.instance
                    val acc = BotAccessibilityService.instance
                    if (cap == null || acc == null) { Thread.sleep(1000); continue }

                    val frame = cap.grabFrame()
                    if (frame != null) {
                        if (tplClosePopup != null) {
                            val popup = VisionEngine.find(frame, tplClosePopup, 0.85f)
                            if (popup != null) { acc.tap(popup.x, popup.y); log("Закрыто окно"); continue }
                        }

                        var removed = false
                        for (obs in obstacles) {
                            val pt = VisionEngine.find(frame, obs, 0.80f)
                            if (pt != null) {
                                acc.tap(pt.x, pt.y); Thread.sleep(800)
                                val menu = cap.grabFrame()
                                if (menu != null && tplRemove != null) {
                                    val remBtn = VisionEngine.find(menu, tplRemove, 0.80f)
                                    if (remBtn != null) {
                                        acc.tap(remBtn.x, remBtn.y); Thread.sleep(1000)
                                        val conf = cap.grabFrame()
                                        if (conf != null && tplConfirmBuild != null) {
                                            val c = VisionEngine.find(conf, tplConfirmBuild)
                                            if (c != null) acc.tap(c.x, c.y)
                                        }
                                        log("Препятствие убрано"); removed = true; break
                                    } else {
                                        if (tplClose != null) {
                                            val c = VisionEngine.find(menu, tplClose)
                                            if (c != null) acc.tap(c.x, c.y)
                                        }
                                    }
                                }
                            }
                        }
                        if (removed) { Thread.sleep(2000); continue }

                        if (tplCollect != null) {
                            val col = VisionEngine.find(frame, tplCollect, 0.85f)
                            if (col != null) { acc.tap(col.x, col.y); log("Сбор"); Thread.sleep(1000); continue }
                        }

                        if (tplBuild != null) {
                            val bld = VisionEngine.find(frame, tplBuild, 0.85f)
                            if (bld != null) {
                                acc.tap(bld.x, bld.y); Thread.sleep(1500)
                                val menu = cap.grabFrame()
                                if (menu != null) {
                                    if (tplUpgrade != null) {
                                        val upg = VisionEngine.find(menu, tplUpgrade, 0.85f)
                                        if (upg != null) { 
                                            acc.tap(upg.x, upg.y); log("Улучшение"); Thread.sleep(1500); continue 
                                        }
                                    }
                                    if (tplConfirmBuild != null) {
                                        val conf = VisionEngine.find(menu, tplConfirmBuild, 0.85f)
                                        if (conf != null) { 
                                            acc.tap(conf.x, conf.y); log("Постройка"); Thread.sleep(1500); continue 
                                        }
                                    }
                                    if (tplClose != null) {
                                        val c = VisionEngine.find(menu, tplClose)
                                        if (c != null) acc.tap(c.x, c.y)
                                    }
                                }
                                Thread.sleep(1000); continue
                            }
                        }

                        if (tplAttackMain != null) {
                            val atk = VisionEngine.find(frame, tplAttackMain, 0.85f)
                            if (atk != null) {
                                acc.tap(atk.x, atk.y); Thread.sleep(2000)
                                val step2 = cap.grabFrame()
                                if (step2 != null && tplFind != null) {
                                    val find = VisionEngine.find(step2, tplFind, 0.85f)
                                    if (find != null) {
                                        acc.tap(find.x, find.y); Thread.sleep(2000)
                                        val step3 = cap.grabFrame()
                                        if (step3 != null && tplAttackArmy != null) {
                                            val army = VisionEngine.find(step3, tplAttackArmy, 0.85f)
                                            if (army != null) {
                                                acc.tap(army.x, army.y); Thread.sleep(5000)
                                                for (t in troops) {
                                                    val tPt = VisionEngine.find(cap.grabFrame() ?: continue, t, 0.80f)
                                                    if (tPt != null) {
                                                        acc.tap(tPt.x, tPt.y); Thread.sleep(300)
                                                        acc.swipe(100, 800, 100, 400, 500)
                                                        Thread.sleep(3000)
                                                    }
                                                }
                                                log("Войска высажены")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (tplHome != null) {
                            val home = VisionEngine.find(frame, tplHome, 0.85f)
                            if (home != null) { 
                                acc.tap(home.x, home.y); log("Домой"); Thread.sleep(3000); continue 
                            }
                        }
                    }
                    Thread.sleep(Random.nextLong(1500, 3000))
                }
            } catch (e: Exception) {
                log("Ошибка: ${e.message}")
            }
        }.also { it.start() }
    }

    private fun loadIfExists(ctx: Context, name: String): Mat? {
        return try { VisionEngine.loadTemplate(ctx, name) } catch (e: Exception) { null }
    }

    fun stop() { running = false; thread?.interrupt(); thread = null }
}
