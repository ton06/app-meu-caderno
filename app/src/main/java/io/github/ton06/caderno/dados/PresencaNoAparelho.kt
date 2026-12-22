package io.github.ton06.caderno.dados

import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.ton06.caderno.dominio.Armazem

/** Presença e conquistas vistas, por aparelho (como o `localStorage` da web). */
class PresencaNoAparelho(private val prefs: SharedPreferences) : Armazem {
    override fun ler(chave: String): String? = prefs.getString(chave, null)
    override fun gravar(chave: String, valor: String) = prefs.edit { putString(chave, valor) }
}
