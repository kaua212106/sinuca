package com.poolaim

import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

// ==========================================
// 📱 TELA PRINCIPAL
// ==========================================
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        findViewById<Button>(R.id.btn_start).setOnClickListener {
            val intent = Intent(this, LineService::class.java)
            startService(intent)
            Toast.makeText(this, "✅ Linha ativada! Abra o jogo e toque na tela!", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}

// ==========================================
// 🟢 JANELA FLUTUANTE COM LINHA
// ==========================================
class LineService : Service() {
    private lateinit var wm: WindowManager
    private var drawView: DrawView? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or 
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        drawView = DrawView(this)
        wm.addView(drawView, params)
        
        createNotification()
    }

    private fun createNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel("line", "Linha Ativada", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
            startForeground(1, Notification.Builder(this, "line")
                .setContentTitle("🎱 Linha ativa!")
                .setContentText("Toque 1: Bola branca | Toque 2: Alvo")
                .setSmallIcon(android.R.drawable.ic_menu_edit)
                .build())
        }
    }

    override fun onBind(i: Intent?): IBinder? = null
    override fun onDestroy() { super.onDestroy(); drawView?.let { wm.removeView(it) } }
}

// ==========================================
// 🖌️ ÁREA DE DESENHO E TOQUE
// ==========================================
class DrawView(ctx: Context) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GREEN
        strokeWidth = 5f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    
    private var x1 = 0f
    private var y1 = 0f
    private var x2 = 0f
    private var y2 = 0f
    private var toque = 1 // 1 = escolher branca, 2 = escolher alvo

    init {
        setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                if (toque == 1) {
                    x1 = event.x
                    y1 = event.y
                    toque = 2
                } else {
                    x2 = event.x
                    y2 = event.y
                    toque = 1
                }
                invalidate() // redesenha
            }
            true
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (x2 > 0 && y2 > 0) {
            canvas.drawLine(x1, y1, x2, y2, paint)
        }
        // Ponto da bola branca
        if (toque == 2) {
            paint.style = Paint.Style.FILL
            canvas.drawCircle(x1, y1, 8f, paint)
            paint.style = Paint.Style.STROKE
        }
    }
}
