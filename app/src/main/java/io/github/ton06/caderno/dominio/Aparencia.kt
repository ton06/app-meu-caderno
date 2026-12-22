package io.github.ton06.caderno.dominio

/** Tema escolhido; "Sistema" acompanha o modo escuro do Android (sabatina 08, P1). */
enum class Tema(val rotulo: String) { SISTEMA("Sistema"), CLARO("Claro"), ESCURO("Escuro") }

/** Onde um plano de fundo é aplicado, como na web: a página toda ou só o editor. */
enum class Alvo(val rotulo: String) { PAGINA("página"), EDITOR("editor") }
