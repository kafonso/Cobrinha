package pt.martim.cobrinha

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.min

/** Desenha o jogo, marca o andamento e lê os deslizes do dedo. */
@SuppressLint("ViewConstructor")
class CobraView(context: Context, private val jogo: Cobra) : View(context) {
    var parado = true
        private set
    var aoMudar: () -> Unit = {}

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val relogio = Handler(Looper.getMainLooper())
    private var casa = 0f
    private var esq = 0f
    private var topo = 0f
    private var x0 = 0f
    private var y0 = 0f

    private val passo = object : Runnable {
        override fun run() {
            jogo.passo()
            if (jogo.acabou) parado = true else relogio.postDelayed(this, jogo.intervalo)
            invalidate()
            aoMudar()
        }
    }

    fun andar() {
        if (jogo.acabou) return
        parado = false
        relogio.removeCallbacks(passo)
        relogio.postDelayed(passo, jogo.intervalo)
        invalidate()
        aoMudar()
    }

    fun parar() {
        parado = true
        relogio.removeCallbacks(passo)
        invalidate()
        aoMudar()
    }

    fun virar(d: Dir) {
        if (jogo.acabou) return
        jogo.virar(d)
        if (parado) andar()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { x0 = e.x; y0 = e.y }
            MotionEvent.ACTION_MOVE -> {
                val dx = e.x - x0
                val dy = e.y - y0
                if (maxOf(abs(dx), abs(dy)) > 24 * resources.displayMetrics.density) {
                    virar(if (abs(dx) > abs(dy)) (if (dx > 0) Dir.DIR else Dir.ESQ)
                          else (if (dy > 0) Dir.BAIXO else Dir.CIMA))
                    x0 = e.x
                    y0 = e.y
                }
            }
        }
        return true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val m = 10 * resources.displayMetrics.density
        casa = min((w - 2 * m) / jogo.w, (h - 2 * m) / jogo.h)
        esq = (w - casa * jogo.w) / 2
        topo = (h - casa * jogo.h) / 2
    }

    override fun onDraw(c: Canvas) {
        p.color = Color.rgb(0xDD, 0xE8, 0xC8)
        c.drawRoundRect(esq, topo, esq + casa * jogo.w, topo + casa * jogo.h, casa * 0.3f, casa * 0.3f, p)
        fun cx(i: Int) = esq + (i % jogo.w + 0.5f) * casa
        fun cy(i: Int) = topo + (i / jogo.w + 0.5f) * casa
        if (jogo.comida >= 0) {
            p.color = Color.rgb(0xD9, 0x3F, 0x2E)
            c.drawCircle(cx(jogo.comida), cy(jogo.comida), casa * 0.38f, p)
        }
        for (k in jogo.corpo.indices.reversed()) {
            val i = jogo.corpo[k]
            p.color = if (k == 0) Color.rgb(0x1E, 0x5B, 0x34) else Color.rgb(0x3D, 0x8B, 0x52)
            val a = casa * 0.47f
            c.drawRoundRect(cx(i) - a, cy(i) - a, cx(i) + a, cy(i) + a, casa * 0.25f, casa * 0.25f, p)
        }
        // olhos, virados para onde a cobra vai
        val f = casa * 0.16f
        val o = casa * 0.19f
        val hx = cx(jogo.corpo[0]) + jogo.dir.dx * f
        val hy = cy(jogo.corpo[0]) + jogo.dir.dy * f
        p.color = Color.WHITE
        c.drawCircle(hx + jogo.dir.dy * o, hy + jogo.dir.dx * o, casa * 0.1f, p)
        c.drawCircle(hx - jogo.dir.dy * o, hy - jogo.dir.dx * o, casa * 0.1f, p)
    }
}
