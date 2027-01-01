package pt.martim.cobrinha

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val jogo = Cobra()
    private lateinit var vista: CobraView
    private lateinit var info: TextView
    private lateinit var btnPausa: Button
    private var recorde = 0

    private val prefs by lazy { getSharedPreferences("cobrinha", MODE_PRIVATE) }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val fundo = Color.rgb(0x22, 0x38, 0x2B)
        window.statusBarColor = fundo
        recorde = prefs.getInt("recorde", 0)
        val dp = resources.displayMetrics.density
        fun px(v: Int) = (v * dp).toInt()

        vista = CobraView(this, jogo)
        vista.keepScreenOn = true
        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(fundo)
        }
        val topo = LinearLayout(this)
        topo.setPadding(px(12), px(12), px(12), 0)
        topo.setGravity(Gravity.CENTER_VERTICAL)
        val titulo = TextView(this).apply {
            text = "Cobrinha"
            setTextColor(Color.WHITE)
            textSize = 26f
            paint.isFakeBoldText = true
        }
        btnPausa = Button(this)
        btnPausa.setOnClickListener { if (vista.parado) vista.andar() else vista.parar() }
        val btnNovo = Button(this)
        btnNovo.text = "Novo jogo"
        btnNovo.setOnClickListener {
            jogo.novo()
            vista.parar()
        }
        topo.addView(titulo, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        topo.addView(btnPausa, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT))
        topo.addView(btnNovo, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT))

        info = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(px(12), px(4), px(12), 0)
        }
        val setas = LinearLayout(this)
        setas.setPadding(px(8), 0, px(8), 0)
        for ((s, d) in listOf("◀" to Dir.ESQ, "▲" to Dir.CIMA, "▼" to Dir.BAIXO, "▶" to Dir.DIR)) {
            val b = Button(this)
            b.text = s
            b.textSize = 24f
            // reage logo ao encostar o dedo, sem esperar que levante
            b.setOnTouchListener { v, e ->
                if (e.actionMasked == MotionEvent.ACTION_DOWN) { v.isPressed = true; vista.virar(d) }
                if (e.actionMasked == MotionEvent.ACTION_UP || e.actionMasked == MotionEvent.ACTION_CANCEL) v.isPressed = false
                true
            }
            setas.addView(b, LinearLayout.LayoutParams(0, px(64), 1f))
        }
        vista.aoMudar = { mostrar() }
        raiz.addView(topo, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        raiz.addView(info, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        raiz.addView(vista, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        raiz.addView(setas, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { bottomMargin = px(20) })
        setContentView(raiz)
        mostrar()
    }

    private fun mostrar() {
        if (jogo.pontos > recorde) {
            recorde = jogo.pontos
            prefs.edit().putInt("recorde", recorde).apply()
        }
        val fim = if (jogo.acabou) "Fim do jogo!    " else ""
        info.text = "${fim}Pontos: ${jogo.pontos}    Recorde: $recorde"
        btnPausa.text = if (vista.parado) "Andar" else "Pausa"
        btnPausa.isEnabled = !jogo.acabou
    }

    override fun onPause() {
        super.onPause()
        vista.parar()
    }
}
