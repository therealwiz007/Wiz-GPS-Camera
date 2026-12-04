package com.wizlabs.gpscamera.engine

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class IrisLinesTest {
    @Test fun everyIrisLineFitsInEveryLocale() {
        val dirs = File("src/main/res").listFiles { f -> f.name.startsWith("values") }!!
        var checked = 0
        for (d in dirs) {
            val f = File(d, "strings.xml").takeIf { it.exists() } ?: continue
            Regex("""<string name="(iris_[a-z0-9_]+)"[^>]*>([^<]*)</string>""").findAll(f.readText()).forEach {
                checked++
                val text = it.groupValues[2].replace("\\'", "'").replace(Regex("%[0-9]?[$]?[ds]"), "00")
                assertTrue("${d.name}/${it.groupValues[1]} too long (${text.length})", text.length <= IrisBrain.MAX_LINE)
            }
        }
        assertTrue("no iris lines found", checked >= 15)
    }
}
