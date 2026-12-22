package io.github.ton06.caderno.dominio

import org.junit.Assert.assertEquals
import org.junit.Test

class TagsTest {
    @Test
    fun extraiTagsComoAWeb() {
        assertEquals(listOf("ideia", "ação_1", "a-b"), Tags.de("#ideia texto #ação_1 e#nao #a-b #ideia"))
    }

    @Test
    fun tagNoInicioDeLinha() {
        assertEquals(listOf("x"), Tags.de("linha\n#x"))
    }

    @Test
    fun semTags() {
        assertEquals(emptyList<String>(), Tags.de("# título não é tag"))
    }
}
