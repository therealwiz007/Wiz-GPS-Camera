package com.wizlabs.gpscamera

import java.io.File
import org.junit.Assert.*
import org.junit.Test

/** Keeps build.gradle.kts localeFilters, res/values-* folders and res/xml/locales_config.xml in step (PLAN 5.5). */
class LocaleFiltersTest {
    private val app = File(System.getProperty("user.dir")).let { if (File(it, "src/main").exists()) it else File(it, "app") }
    private val res = File(app, "src/main/res")

    private fun filters(): Set<String> {
        val gradle = File(app, "build.gradle.kts").readText()
        val m = Regex("localeFilters \\+= listOf\\(([^)]*)\\)").find(gradle)!!
        return Regex("\"([^\"]+)\"").findAll(m.groupValues[1]).map { it.groupValues[1] }.toSet()
    }

    @Test fun everyFilterHasAStringsFile() {
        val f = filters()
        assertEquals(15, f.size)
        for (l in f - "en") assertTrue("missing values-$l", File(res, "values-$l/strings.xml").exists())
    }

    @Test fun noStrayLocaleFolders() {
        val dirs = res.listFiles { d -> d.isDirectory && d.name.startsWith("values-") && File(d, "strings.xml").exists() }!!
            .map { it.name.removePrefix("values-") }.toSet()
        assertEquals(filters() - "en", dirs)
    }

    @Test fun localesConfigMatchesFilters() {
        val cfg = File(res, "xml/locales_config.xml").readText()
        val tags = Regex("android:name=\"([^\"]+)\"").findAll(cfg).map { it.groupValues[1] }.toSet()
        val expected = filters().map { when (it) { "pt-rBR" -> "pt-BR"; "in" -> "id"; else -> it } }.toSet()
        assertEquals(expected, tags)
    }

    private fun keys(f: File): Map<String, String> =
        Regex("<(string|plurals) name=\"([^\"]+)\"[^>]*>(.*?)</\\1>", RegexOption.DOT_MATCHES_ALL)
            .findAll(f.readText()).associate { it.groupValues[2] to it.groupValues[3] }

    private fun placeholders(s: String) = Regex("%\\d*\\$?[ds]").findAll(s).map { it.value }.sorted().toList()

    @Test fun translationsKeepPlaceholdersAndOnlyKnownKeys() {
        val en = keys(File(res, "values/strings.xml"))
        val brand = setOf("app_name", "app_full_name", "share_whatsapp", "coord_utm", "coord_mgrs")
        for (l in filters() - "en") {
            val tr = keys(File(res, "values-$l/strings.xml"))
            for ((k, v) in tr) {
                assertTrue("$l has unknown key $k", k in en)
                if (!en.getValue(k).contains("<item")) assertEquals("$l/$k placeholders", placeholders(en.getValue(k)), placeholders(v))
            }
            val missing = en.keys - tr.keys
            assertTrue("$l missing $missing", missing.all { it in brand })
        }
    }

    @Test fun generatedLocalesAreMarkedMachineTranslated() {
        for (l in filters() - setOf("en", "hi", "ar")) {
            assertTrue("$l needs the machine translated comment", File(res, "values-$l/strings.xml").readText().contains("<!-- machine translated -->"))
        }
    }
}
