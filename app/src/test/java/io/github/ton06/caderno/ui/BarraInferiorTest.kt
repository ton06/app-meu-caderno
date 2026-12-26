package io.github.ton06.caderno.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.ton06.caderno.dados.BancoCaderno
import io.github.ton06.caderno.dados.RepositorioDeNotas
import io.github.ton06.caderno.dominio.Armazem
import io.github.ton06.caderno.dominio.ESPACO_APARELHO
import io.github.ton06.caderno.dominio.Tema
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.math.sqrt

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class BarraInferiorTest {
    @get:Rule
    val regra = createAndroidComposeRule<ComponentActivity>()

    private lateinit var banco: BancoCaderno
    private lateinit var vm: NotasViewModel
    private var tema by mutableStateOf(Tema.CLARO)
    private var escala by mutableFloatStateOf(1f)
    private val armazem = object : Armazem {
        override fun ler(chave: String) = null
        override fun gravar(chave: String, valor: String) {}
    }

    @Before
    fun abrir() {
        banco = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), BancoCaderno::class.java)
            .allowMainThreadQueries().build()
        vm = NotasViewModel(RepositorioDeNotas(banco.notas()), MutableStateFlow(ESPACO_APARELHO))
        regra.setContent {
            val densidade = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(densidade.density, escala)) {
                TemaCaderno(tema) { TelaPrincipal(vm, presenca = armazem) }
            }
        }
    }

    @After
    fun fechar() = banco.close()

    private data class Regiao(val esquerda: Int, val topo: Int, val direita: Int, val base: Int) {
        val largura get() = direita - esquerda
        val altura get() = base - topo
    }

    private fun corInt(c: Color): Int = c.toArgb()

    private fun canais(c: Int) = Triple((c shr 16) and 0xFF, (c shr 8) and 0xFF, c and 0xFF)

    private fun distancia(a: Int, b: Int): Double {
        val (ar, ag, ab) = canais(a)
        val (br, bg, bb) = canais(b)
        val dr = (ar - br).toDouble()
        val dg = (ag - bg).toDouble()
        val db = (ab - bb).toDouble()
        return sqrt(dr * dr + dg * dg + db * db)
    }

    private fun distanciaAoSegmento(p: Int, a: Int, b: Int): Double {
        val (pr, pg, pb) = canais(p)
        val (ar, ag, ab) = canais(a)
        val (br, bg, bb) = canais(b)
        val vx = (br - ar).toDouble()
        val vy = (bg - ag).toDouble()
        val vz = (bb - ab).toDouble()
        val wx = (pr - ar).toDouble()
        val wy = (pg - ag).toDouble()
        val wz = (pb - ab).toDouble()
        val comprimento = vx * vx + vy * vy + vz * vz
        val t = if (comprimento == 0.0) 0.0 else ((wx * vx + wy * vy + wz * vz) / comprimento).coerceIn(0.0, 1.0)
        val dx = pr - (ar + t * vx)
        val dy = pg - (ag + t * vy)
        val dz = pb - (ab + t * vz)
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    private fun esperarTexto(texto: String) =
        regra.waitUntil(5_000) { regra.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }

    private fun capturar(): Bitmap {
        regra.waitForIdle()
        val conteudo = regra.activity.findViewById<ViewGroup>(android.R.id.content)
        val raiz = conteudo.getChildAt(0)
        val bitmap = Bitmap.createBitmap(raiz.width, raiz.height, Bitmap.Config.ARGB_8888)
        raiz.draw(Canvas(bitmap))
        return bitmap
    }

    private fun regiaoDoIcone(rotulo: String, bmp: Bitmap): Regiao {
        val item = regra.onNodeWithText(rotulo).fetchSemanticsNode().boundsInRoot
        val rotuloTopo = regra.onNodeWithText(rotulo, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top
        val esquerda = item.left.toInt().coerceIn(0, bmp.width)
        val direita = item.right.toInt().coerceIn(esquerda, bmp.width)
        val topo = item.top.toInt().coerceIn(0, bmp.height)
        val base = rotuloTopo.toInt().coerceIn(topo, bmp.height)
        return Regiao(esquerda, topo, direita, base)
    }

    /** Confere que a área do ícone só tem o par de cores da barra, com antisserrilhado entre elas. */
    private fun conferirCores(bmp: Bitmap, r: Regiao, fg: Int, bgEsperado: Int, bgOutro: Int): String? {
        var tinta = 0
        var fundo = 0
        var estranhas = 0
        var exemplo = 0
        var maisForte = 0
        var maiorDistancia = -1.0
        for (y in r.topo until r.base) {
            for (x in r.esquerda until r.direita) {
                val p = bmp.getPixel(x, y)
                val dEsperado = distancia(p, bgEsperado)
                val dOutro = distancia(p, bgOutro)
                if (dEsperado <= 24) {
                    fundo++
                    continue
                }
                if (dOutro <= 24) continue
                val dFundo = minOf(dEsperado, dOutro)
                if (dFundo > maiorDistancia) {
                    maiorDistancia = dFundo
                    maisForte = p
                }
                val anti = minOf(
                    distanciaAoSegmento(p, fg, bgEsperado),
                    distanciaAoSegmento(p, fg, bgOutro),
                    distanciaAoSegmento(p, bgEsperado, bgOutro),
                )
                if (anti > 24) {
                    estranhas++
                    if (exemplo == 0) exemplo = p
                } else {
                    tinta++
                }
            }
        }
        return when {
            estranhas > 0 -> "cor fora do par esperado: $estranhas px, ex #${Integer.toHexString(exemplo)}"
            tinta < 5 -> "ícone sem cor esperada #${Integer.toHexString(fg)}, pixel mais forte #${Integer.toHexString(maisForte)}"
            fundo < 5 -> "fundo sem a cor esperada #${Integer.toHexString(bgEsperado)}"
            else -> null
        }
    }

    private fun mascara(bmp: Bitmap, r: Regiao, fg: Int, bg: Int): BooleanArray {
        val limite = 0.25 * distancia(fg, bg)
        val m = BooleanArray(r.largura * r.altura)
        for (y in 0 until r.altura) {
            for (x in 0 until r.largura) {
                val p = bmp.getPixel(r.esquerda + x, r.topo + y)
                m[y * r.largura + x] = distancia(p, bg) > limite
            }
        }
        return m
    }

    private fun diferencaDasMascaras(a: BooleanArray, b: BooleanArray): Double {
        if (a.size != b.size) return 1.0
        var uniao = 0
        var xor = 0
        for (i in a.indices) {
            if (a[i] || b[i]) uniao++
            if (a[i] != b[i]) xor++
        }
        return if (uniao == 0) 0.0 else xor.toDouble() / uniao
    }

    private fun caixasDosIcones(bmp: Bitmap, esquema: androidx.compose.material3.ColorScheme): Map<Aba, Pair<Int, Int>> =
        Aba.entries.associateWith { aba ->
            val escolhida = aba == Aba.NOTAS
            val fg = corInt(if (escolhida) esquema.onSecondaryContainer else esquema.onSurfaceVariant)
            val bg = corInt(if (escolhida) esquema.secondaryContainer else esquema.surfaceContainer)
            val r = regiaoDoIcone(aba.rotulo, bmp)
            val m = mascara(bmp, r, fg, bg)
            var minX = r.largura
            var maxX = -1
            var minY = r.altura
            var maxY = -1
            for (y in 0 until r.altura) {
                for (x in 0 until r.largura) {
                    if (m[y * r.largura + x]) {
                        if (x < minX) minX = x
                        if (x > maxX) maxX = x
                        if (y < minY) minY = y
                        if (y > maxY) maxY = y
                    }
                }
            }
            val largura = if (maxX >= 0) maxX - minX + 1 else 0
            val altura = if (maxY >= 0) maxY - minY + 1 else 0
            largura to altura
        }

    @Test
    fun iconesUsamAsCoresDaBarraEmTodosOsTemas() {
        val falhas = mutableListOf<String>()
        for (t in Tema.entries.filter { it != Tema.SISTEMA }) {
            regra.runOnIdle { tema = t }
            for (escolhida in listOf(Aba.NOTAS, Aba.FIXADAS)) {
                regra.onNodeWithText(escolhida.rotulo).performClick()
                regra.waitForIdle()
                val bmp = capturar()
                val esquema = cores(t)
                for (aba in Aba.entries) {
                    val r = regiaoDoIcone(aba.rotulo, bmp)
                    val selecionada = aba == escolhida
                    val fg = corInt(if (selecionada) esquema.onSecondaryContainer else esquema.onSurfaceVariant)
                    val bg = corInt(if (selecionada) esquema.secondaryContainer else esquema.surfaceContainer)
                    val outroBg = corInt(if (selecionada) esquema.surfaceContainer else esquema.secondaryContainer)
                    val erro = conferirCores(bmp, r, fg, bg, outroBg)
                    if (erro != null) {
                        falhas += "${t.rotulo} ${aba.rotulo} (${if (selecionada) "escolhida" else "não escolhida"}): $erro"
                    }
                }
            }
        }
        assertEquals("", falhas.joinToString("\n"))
    }

    @Test
    fun formaDoIconeMudaComASelecao() {
        regra.runOnIdle { tema = Tema.CLARO }
        val esquema = cores(Tema.CLARO)
        val selecionada = mutableMapOf<Aba, BooleanArray>()
        val outra = mutableMapOf<Aba, BooleanArray>()
        for (alvo in Aba.entries) {
            regra.onNodeWithText(alvo.rotulo).performClick()
            regra.waitForIdle()
            val bmp = capturar()
            for (aba in Aba.entries) {
                val escolhida = aba == alvo
                val fg = corInt(if (escolhida) esquema.onSecondaryContainer else esquema.onSurfaceVariant)
                val bg = corInt(if (escolhida) esquema.secondaryContainer else esquema.surfaceContainer)
                val m = mascara(bmp, regiaoDoIcone(aba.rotulo, bmp), fg, bg)
                if (escolhida) selecionada[aba] = m else outra[aba] = m
            }
        }
        for (aba in Aba.entries) {
            val d = diferencaDasMascaras(selecionada.getValue(aba), outra.getValue(aba))
            assertTrue("${aba.rotulo}: forma do ícone não muda com a seleção (${"%.2f".format(d)})", d > 0.12)
        }
    }

    @Test
    fun iconeMantemOTamanhoComAFonteEmDobro() {
        regra.runOnIdle {
            tema = Tema.CLARO
            escala = 1f
        }
        regra.onNodeWithText(Aba.NOTAS.rotulo).performClick()
        val esquema = cores(Tema.CLARO)
        val normal = caixasDosIcones(capturar(), esquema)
        regra.runOnIdle { escala = 2f }
        val dobrada = caixasDosIcones(capturar(), esquema)
        for (aba in Aba.entries) {
            val (ln, an) = normal.getValue(aba)
            val (ld, ad) = dobrada.getValue(aba)
            assertTrue("${aba.rotulo}: largura $ln em 100% e $ld em 200%", abs(ln - ld) <= 1)
            assertTrue("${aba.rotulo}: altura $an em 100% e $ad em 200%", abs(an - ad) <= 1)
        }
    }

    @Test
    fun barraPreservaRotulosOrdemDestinosESemantica() {
        val rotulos = Aba.entries.map { it.rotulo }
        val esquerdas = rotulos.map { regra.onNodeWithText(it).fetchSemanticsNode().boundsInRoot.left }
        assertEquals(esquerdas.sorted(), esquerdas)
        for (rotulo in rotulos) {
            regra.onNodeWithText(rotulo)
                .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
        }

        regra.onNodeWithText("Notas").assertIsSelected()
        for (outro in rotulos.drop(1)) regra.onNodeWithText(outro).assertIsNotSelected()
        regra.onNodeWithText("Seu diário começa aqui.").assertIsDisplayed()

        regra.onNodeWithText("Fixadas").performClick()
        regra.onNodeWithText("Ainda não há notas fixadas.").assertIsDisplayed()
        regra.onNodeWithText("Fixadas").assertIsSelected()
        regra.onNodeWithText("Notas").assertIsNotSelected()

        regra.onNodeWithText("Calendário").performClick()
        regra.onNodeWithContentDescription("Próximo mês").assertExists()
        regra.onNodeWithText("Calendário").assertIsSelected()

        regra.onNodeWithText("Perfil").performClick()
        // TelaPerfil não desenha enquanto vm.todas não carrega; espera renderizar.
        esperarTexto("Só no aparelho")
        regra.onNodeWithText("Só no aparelho").assertIsDisplayed()
        regra.onNodeWithText("Perfil").assertIsSelected()

        regra.onNodeWithText("Notas").performClick()
        regra.onNodeWithText("Seu diário começa aqui.").assertIsDisplayed()
        regra.onNodeWithText("Notas").assertIsSelected()
    }
}
