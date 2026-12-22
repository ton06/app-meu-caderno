package io.github.ton06.caderno.ui

import android.graphics.Bitmap
import android.graphics.Matrix
import android.media.ExifInterface
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ton06.caderno.dados.FotoDePerfil
import io.github.ton06.caderno.dados.lerAte
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream

/** A foto do perfil: escolher, trocar e remover. Nada sai do aparelho. */
class FotoViewModel(
    private val arquivo: FotoDePerfil,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _foto = MutableStateFlow<ByteArray?>(null)
    val foto: StateFlow<ByteArray?> = _foto
    private val _mensagens = Channel<String>(Channel.BUFFERED)
    val mensagens: Flow<String> = _mensagens.receiveAsFlow()

    /** Uma operação por vez: a leitura inicial não pode desfazer uma escolha. */
    private val trava = Mutex()

    init {
        emOrdem { _foto.value = withContext(io) { arquivo.ler() } }
    }

    fun escolher(abrir: () -> InputStream?) = emOrdem {
        val original = withContext(io) { abrir()?.use { it.lerAte(LIMITE_DA_FOTO + 1) } }
        if (original != null && original.size > LIMITE_DA_FOTO) {
            _mensagens.send(FOTO_GRANDE)
            return@emOrdem
        }
        val copia = original?.let { withContext(io) { prepararFoto(it)?.also(arquivo::guardar) } }
        if (copia == null) _mensagens.send(FOTO_INVALIDA) else _foto.value = copia
    }

    fun remover() = emOrdem {
        withContext(io) { arquivo.remover() }
        _foto.value = null
    }

    private fun emOrdem(bloco: suspend () -> Unit) {
        viewModelScope.launch {
            trava.withLock {
                try {
                    bloco()
                } catch (_: IOException) {
                    _mensagens.send(FOTO_INVALIDA)
                } catch (_: SecurityException) {
                    _mensagens.send(FOTO_INVALIDA) // o Android retirou o acesso ao arquivo escolhido
                }
            }
        }
    }

    companion object {
        const val LIMITE_DA_FOTO = 30 * 1024 * 1024
        const val FOTO_INVALIDA = "Não foi possível usar esta imagem."
        const val FOTO_GRANDE = "A foto pode ter no máximo 30 MB."
    }
}

/** Cópia reduzida e em pé. Regravar em PNG deixa os metadados (local, câmera) para trás. */
private fun prepararFoto(original: ByteArray): ByteArray? {
    val imagem = decodificar(original, 512)?.asAndroidBitmap() ?: return null
    val girada = Bitmap.createBitmap(imagem, 0, 0, imagem.width, imagem.height, posicao(original), true)
    return ByteArrayOutputStream().also { girada.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
}

/** O giro e o espelhamento que a câmera anotou na foto; o `BitmapFactory` os ignora. */
private fun posicao(original: ByteArray): Matrix {
    val anotada = try {
        ExifInterface(ByteArrayInputStream(original))
            .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    } catch (_: Exception) {
        ExifInterface.ORIENTATION_NORMAL // anotação malformada: a foto vale, só não gira
    }
    val graus = when (anotada) {
        ExifInterface.ORIENTATION_ROTATE_90, ExifInterface.ORIENTATION_TRANSPOSE -> 90f
        ExifInterface.ORIENTATION_ROTATE_180, ExifInterface.ORIENTATION_FLIP_VERTICAL -> 180f
        ExifInterface.ORIENTATION_ROTATE_270, ExifInterface.ORIENTATION_TRANSVERSE -> 270f
        else -> 0f
    }
    val espelhada = anotada in setOf(
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL, ExifInterface.ORIENTATION_FLIP_VERTICAL,
        ExifInterface.ORIENTATION_TRANSPOSE, ExifInterface.ORIENTATION_TRANSVERSE,
    )
    return Matrix().apply {
        postRotate(graus)
        if (espelhada) postScale(-1f, 1f)
    }
}
