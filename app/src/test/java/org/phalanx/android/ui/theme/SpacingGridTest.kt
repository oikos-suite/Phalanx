package org.phalanx.android.ui.theme

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every padding and gap written in the app sits on the 4 dp grid, as Material lays out its own
 * components, so neighbouring screens keep the same rhythm. 2 dp and less stays allowed for a
 * hairline. Read from the sources, since a value set in code leaves no trace at run time.
 */
class SpacingGridTest {
    @Test
    fun `paddings and gaps sit on the 4 dp grid`() {
        val sources = File("src/main/java")
        assertTrue("Run from the app module: ${sources.absolutePath}", sources.isDirectory)
        val offGrid = sources.walkTopDown()
            .filter { it.extension == "kt" }
            .flatMap { file -> file.readLines().mapIndexed { index, line -> "${file.name}:${index + 1}" to line } }
            .flatMap { (place, line) -> offGrid(line).map { "$place uses $it.dp" } }
            .toList()
        assertEquals("Move these to a multiple of 4 dp", emptyList<String>(), offGrid)
    }

    private fun offGrid(line: String): List<Int> = Spacing.findAll(line)
        .flatMap { call -> Value.findAll(call.groupValues[2]).map { it.groupValues[1].toInt() } }
        .filter { it > HAIRLINE && it % GRID != 0 }
        .toList()

    private companion object {
        /** A padding, a content padding, an arrangement's gap or a spacer, with only plain values inside. */
        val Spacing = Regex("""(padding|PaddingValues|spacedBy|Spacer\(Modifier\.(?:height|width))\(([^()]*)\)""")
        val Value = Regex("""(?<![\w.])(\d+)\.dp\b""")
        const val GRID = 4
        const val HAIRLINE = 2
    }
}
