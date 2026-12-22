package io.github.ton06.caderno.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.ton06.caderno.dominio.Tema
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** O que a aparência escolhida muda no desenho, lido pelos cartões e pelo editor. */
data class Visual(
    val escuro: Boolean = false,
    val papelDeCarta: Boolean = false,
    val carta: Carta = CartaClara,
    val fundoPagina: ImageBitmap? = null,
    val fundoEditor: ImageBitmap? = null,
)

val LocalVisual = compositionLocalOf { Visual() }

// `--stationery-*` da web.
class Carta(val papel: Color, val pauta: Color, val margem: Color)
private val CartaClara = Carta(Color(0xFFFFFDF6), Color(109, 156, 194, 64), Color(202, 105, 105, 97))
private val CartaEscura = Carta(Color(0xFF1D2B40), Color(138, 180, 248, 56), Color(241, 155, 148, 87))

/** Claro e Escuro usam o papel da web; os outros, a cor dos próprios cartões. */
internal fun carta(tema: Tema): Carta = when (tema) {
    Tema.CLARO -> CartaClara
    Tema.ESCURO -> CartaEscura
    else -> cores(tema).let {
        Carta(it.surfaceContainerLow, it.primary.copy(alpha = 0.25f), (if (tema.escuro) CartaEscura else CartaClara).margem)
    }
}

/**
 * Folha atrás de um texto: a pauta e a margem do papel de carta, e uma imagem
 * de fundo sob um véu da cor do papel para manter a leitura, como na web.
 */
@Composable
fun Folha(modifier: Modifier = Modifier, imagem: ImageBitmap? = null, conteudo: @Composable () -> Unit) {
    val visual = LocalVisual.current
    val carta = visual.carta
    val cartao = MaterialTheme.colorScheme.surfaceContainerLow
    val linha = with(LocalDensity.current) { MaterialTheme.typography.bodyLarge.lineHeight.toPx() }
    val margem = with(LocalDensity.current) { 23.5.dp.toPx() }
    if (!visual.papelDeCarta && imagem == null) {
        Box(modifier) { conteudo() }
        return
    }
    Box(
        modifier
            .clip(RoundedCornerShape(6.dp))
            .drawBehind {
                if (imagem != null) {
                    cobrir(imagem)
                    drawRect(if (visual.papelDeCarta) carta.papel.copy(alpha = 0.66f) else cartao.copy(alpha = 0.52f))
                } else {
                    drawRect(carta.papel)
                }
                if (visual.papelDeCarta) {
                    var y = linha
                    while (y < size.height) {
                        drawLine(carta.pauta, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += linha
                    }
                    drawLine(carta.margem, Offset(margem, 0f), Offset(margem, size.height), strokeWidth = 1.dp.toPx())
                }
            }
            .padding(start = if (visual.papelDeCarta) 28.dp else 12.dp, end = 8.dp),
    ) { conteudo() }
}

/** `background-size: cover`: recorta o centro da imagem na proporção da área. */
fun DrawScope.cobrir(imagem: ImageBitmap) {
    if (size.width <= 0f || size.height <= 0f) return
    val escala = maxOf(size.width / imagem.width, size.height / imagem.height)
    val largura = (size.width / escala).roundToInt().coerceIn(1, imagem.width)
    val altura = (size.height / escala).roundToInt().coerceIn(1, imagem.height)
    drawImage(
        imagem,
        srcOffset = IntOffset((imagem.width - largura) / 2, (imagem.height - altura) / 2),
        srcSize = IntSize(largura, altura),
        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
    )
}

/** Decodifica fora da thread principal, reduzindo a imagem para caber em `maiorLado`. */
@Composable
fun lembrarImagem(bytes: ByteArray?, maiorLado: Int): ImageBitmap? {
    val imagem by produceState<ImageBitmap?>(null, bytes, maiorLado) {
        value = bytes?.let { withContext(Dispatchers.Default) { decodificar(it, maiorLado) } }
    }
    return imagem
}

fun decodificar(bytes: ByteArray, maiorLado: Int): ImageBitmap? {
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, limites)
    if (limites.outWidth <= 0 || limites.outHeight <= 0) return null
    var amostra = 1
    while (maxOf(limites.outWidth, limites.outHeight) / (amostra * 2) >= maiorLado) amostra *= 2
    val opcoes = BitmapFactory.Options().apply { inSampleSize = amostra }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opcoes)?.asImageBitmap()
}
