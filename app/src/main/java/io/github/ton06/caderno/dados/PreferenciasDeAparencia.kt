package io.github.ton06.caderno.dados

import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.ton06.caderno.dominio.Alvo
import io.github.ton06.caderno.dominio.Tema

/**
 * Escolhas de aparência deste aparelho. Tema e papel valem para o app todo;
 * o fundo é por espaço, porque cada servidor tem a sua galeria (sabatina 08, P5).
 */
class PreferenciasDeAparencia(private val prefs: SharedPreferences) {
    var tema: Tema
        get() = runCatching { Tema.valueOf(prefs.getString(TEMA, null) ?: "") }.getOrDefault(Tema.SISTEMA)
        set(valor) = prefs.edit { putString(TEMA, valor.name) }

    var papelDeCarta: Boolean
        get() = prefs.getBoolean(PAPEL, false)
        set(valor) = prefs.edit { putBoolean(PAPEL, valor) }

    fun fundo(espaco: String, alvo: Alvo): String? = prefs.getString(chave(espaco, alvo), null)

    fun escolherFundo(espaco: String, alvo: Alvo, id: String?) = prefs.edit {
        if (id == null) remove(chave(espaco, alvo)) else putString(chave(espaco, alvo), id)
    }

    private fun chave(espaco: String, alvo: Alvo) = "fundo-${alvo.name.lowercase()}-$espaco"

    private companion object {
        const val TEMA = "tema"
        const val PAPEL = "papel-de-carta"
    }
}
