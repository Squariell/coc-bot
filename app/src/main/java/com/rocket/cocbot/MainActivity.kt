package com.rocket.cocbot

import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var log: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        log = findViewById(R.id.logView)

        findViewById<Button>(R.id.btnCapture).setOnClickListener {
            val mgr = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            startActivityForResult(mgr.createScreenCaptureIntent(), 100)
        }
        
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            BotEngine.start(this) { msg: String -> 
                runOnUiThread { log.append("$msg\n") } 
            }
            log.append("Бот запущен\n")
        }
        
        findViewById<Button>(R.id.btnStop).setOnClickListener {
            BotEngine.stop()
            // Принудительно останавливаем сервис захвата экрана
            stopService(Intent(this, ScreenCaptureService::class.java))
            log.append("Бот остановлен, захват экрана выключен\n")
        }
        
        log.append("1) Разреши захват экрана\n2) Включи Accessibility для CoC Bot\n3) Жми Старт\n")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            val i = Intent(this, ScreenCaptureService::class.java)
            i.putExtra("resultCode", resultCode)
            i.putExtra("data", data)
            startForegroundService(i)
            log.append("Захват экрана разрешён\n")
        }
    }
}
