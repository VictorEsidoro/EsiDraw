package io.github.victoresidoro.esidraw

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * As regras de interface do EsiApps (CLAUDE.md do EsiApps-Android-Template), conferidas nas fontes do app,
 * como o `TemplateTest` do template faz.
 */
class EsiAppsRulesTest {
    private val sources = File("src/main/kotlin")
    private fun files() = sources.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

    /** O app usa as bibliotecas (as classes do próprio app, EsiDraw*, não contam); nunca carrega uma cópia própria de um componente compartilhado. */
    @Test
    fun nenhumComponenteCompartilhadoECopiadoNoApp() {
        val shared = Regex("""^\s*(fun|class|object)\s+(Esi(?!Draw)[A-Z]\w*|Glass(TabBar|ActionBar|Sheet|Dialog|IconButton|BackdropHost)|esiGlass\w*)\b""")
        val copies = files().flatMap { f -> f.readLines().filter { shared.containsMatchIn(it) }.map { "${f.name}: ${it.trim()}" } }
        assertTrue("componentes compartilhados redefinidos no app: $copies", copies.isEmpty())
        files().forEach { f -> assertFalse("${f.name} depende do EsiSpotter24", f.readText().contains("esispotter")) }
    }

    /** Nenhuma cor crua nem canto literal fora de exceção explicada; parágrafos nunca justificados. */
    @Test
    fun valoresVisuaisVemDosTokens() {
        val raw = Regex("""\bColor\(0x""")
        val corner = Regex("""RoundedCornerShape\(\d+(\.\d+)?\.dp""")
        val spacing = Regex("""\b\d+(\.\d+)?\.dp\b""")
        val offenders = files().filter { "/lab/" !in it.invariantSeparatorsPath }.flatMap { f ->
            var block = false
            f.readLines().mapIndexedNotNull { i, line ->
                when {
                    line.contains("token-exception-begin:") -> { block = true; null }
                    line.contains("token-exception-end") -> { block = false; null }
                    block || line.contains("token-exception:") -> null
                    raw.containsMatchIn(line) || corner.containsMatchIn(line) || spacing.containsMatchIn(line) ||
                        line.contains("TextAlign.Justify") -> "${f.name}:${i + 1}"
                    else -> null
                }
            }
        }
        assertTrue("valores visuais fora dos tokens: $offenders", offenders.isEmpty())
    }

    /** Só tema claro: nada de esquema escuro nem de recursos noturnos. */
    @Test
    fun soTemaClaro() {
        files().forEach { f ->
            val text = f.readText()
            assertFalse("${f.name} usa tema escuro", text.contains("darkColorScheme") || text.contains("isSystemInDarkTheme"))
        }
        assertFalse("res/values-night voltou", File("src/main/res/values-night").exists())
    }
}
