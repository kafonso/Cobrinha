package pt.martim.cobrinha

import kotlin.random.Random

enum class Dir(val dx: Int, val dy: Int) { CIMA(0, -1), BAIXO(0, 1), ESQ(-1, 0), DIR(1, 0) }

/** Regras: a cobra atravessa as paredes, cresce ao comer e perde se bater em si própria. */
class Cobra(private val rnd: Random = Random.Default) {
    val w = 15
    val h = 20
    val corpo = ArrayList<Int>()        // a cabeça é o primeiro
    var comida = -1
    var dir = Dir.DIR
    var pontos = 0
    var acabou = false
    private val fila = ArrayList<Dir>() // viragens pedidas, uma por passo

    /** Tempo entre passos: começa devagar e acelera até um limite. */
    val intervalo: Long get() = (230 - pontos * 4).coerceAtLeast(90).toLong()

    init { novo() }

    fun novo() {
        corpo.clear()
        fila.clear()
        val meio = h / 2 * w + w / 2
        for (k in 0..2) corpo.add(meio - k)
        dir = Dir.DIR
        pontos = 0
        acabou = false
        porComida()
    }

    private fun porComida() {
        val livres = (0 until w * h).filter { it !in corpo }
        if (livres.isEmpty()) { comida = -1; acabou = true } else comida = livres.random(rnd)
    }

    fun virar(d: Dir) {
        val ultima = fila.lastOrNull() ?: dir
        val mesmoEixo = (d.dx == 0) == (ultima.dx == 0)
        if (!mesmoEixo && fila.size < 2) fila.add(d)
    }

    fun passo() {
        if (acabou) return
        if (fila.isNotEmpty()) dir = fila.removeAt(0)
        val x = (corpo[0] % w + dir.dx + w) % w
        val y = (corpo[0] / w + dir.dy + h) % h
        val nova = y * w + x
        val come = nova == comida
        if (!come) corpo.removeAt(corpo.size - 1)   // a cauda sai antes de a cabeça entrar
        if (nova in corpo) {
            acabou = true
            return
        }
        corpo.add(0, nova)
        if (come) {
            pontos++
            porComida()
        }
    }
}
