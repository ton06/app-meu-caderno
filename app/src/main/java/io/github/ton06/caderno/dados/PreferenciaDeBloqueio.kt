package io.github.ton06.caderno.dados

import android.content.SharedPreferences
import androidx.core.content.edit

/** Bloqueio do app neste aparelho; desligado por padrão (R1). */
class PreferenciaDeBloqueio(private val prefs: SharedPreferences) {
    var ligado: Boolean
        get() = prefs.getBoolean(LIGADO, false)
        set(valor) = prefs.edit { putBoolean(LIGADO, valor) }

    /** O aviso de desativação por falta de bloqueio de tela fica até a pessoa confirmar (R16). */
    var desativacaoPorAvisar: Boolean
        get() = prefs.getBoolean(DESATIVACAO_POR_AVISAR, false)
        set(valor) = prefs.edit { putBoolean(DESATIVACAO_POR_AVISAR, valor) }

    private companion object {
        const val LIGADO = "ligado"
        const val DESATIVACAO_POR_AVISAR = "desativacao-por-avisar"
    }
}
