package io.github.ton06.caderno.ui

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import io.github.ton06.caderno.dominio.Formato

private val KeyEvent.comCtrl get() = type == KeyEventType.KeyDown && (isCtrlPressed || isMetaPressed)

/** Ctrl+B, Ctrl+I e Ctrl+Enter dentro do editor (teclado físico). */
fun atalhoDoEditor(evento: KeyEvent, aoFormatar: (Formato) -> Unit, aoGuardar: () -> Unit): Boolean {
    if (!evento.comCtrl) return false
    when (evento.key) {
        Key.B -> aoFormatar(Formato.NEGRITO)
        Key.I -> aoFormatar(Formato.ITALICO)
        Key.Enter, Key.NumPadEnter -> aoGuardar()
        else -> return false
    }
    return true
}

/** Ctrl+N em qualquer lugar abre uma nota nova. */
fun atalhoGlobal(evento: KeyEvent, aoNovaNota: () -> Unit): Boolean {
    if (evento.comCtrl && evento.key == Key.N) {
        aoNovaNota()
        return true
    }
    return false
}

/** `/` fora de um campo de texto (o campo consome a tecla antes) foca a busca. */
fun atalhoDaBusca(evento: KeyEvent, aoBuscar: () -> Unit): Boolean {
    if (evento.type == KeyEventType.KeyDown && evento.key == Key.Slash && !evento.isCtrlPressed) {
        aoBuscar()
        return true
    }
    return false
}
