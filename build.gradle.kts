// Arquivo de build do projeto (raiz): declara os plugins usados pelos módulos.
// O AGP 9 já traz o suporte a Kotlin embutido; aqui adicionamos apenas os
// plugins do compilador do Compose e do kotlinx.serialization.
plugins {
    id("com.android.application") version "9.1.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.10" apply false
}
