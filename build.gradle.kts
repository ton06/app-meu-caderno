plugins {
    alias(libs.plugins.android.application) apply false
    // O AGP 9 compila Kotlin sozinho; declarar o plugin aqui fixa a versão do Kotlin.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
