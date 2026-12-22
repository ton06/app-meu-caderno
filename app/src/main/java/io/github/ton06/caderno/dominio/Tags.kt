package io.github.ton06.caderno.dominio

/** Tags `#assim`, pela mesma regra de `memoTags` da web. */
object Tags {
    private val tag = Regex("""(?:^|\s)#([\p{L}\p{N}_-]+)""")

    fun de(conteudo: String): List<String> = tag.findAll(conteudo).map { it.groupValues[1] }.distinct().toList()
}
