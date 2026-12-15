package org.phalanx.android.ui.theme

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every rounded corner written as one radius sits on oikos's scale, so a card, a field or a banner
 * never ends up a couple of dp rounder than its neighbour. Read from the sources, as a shape leaves
 * no trace at run time; the named shapes in Shape.kt are where new radii belong.
 */
class ShapeScaleTest {
    @Test
    fun `rounded corners sit on the oikos scale`() {
        val sources = File("src/main/java")
        assertTrue("Run from the app module: ${sources.absolutePath}", sources.isDirectory)
        val offScale = sources.walkTopDown()
            .filter { it.extension == "kt" }
            .flatMap { file -> file.readLines().mapIndexed { index, line -> "${file.name}:${index + 1}" to line } }
            .flatMap { (place, line) -> offScale(line).map { "$place uses $it.dp" } }
            .toList()
        assertEquals("Use a shape from Shape.kt", emptyList<String>(), offScale)
    }

    private fun offScale(line: String): Sequence<Int> =
        Radius.findAll(line).map { it.groupValues[1].toInt() }.filter { it !in Scale }

    private companion object {
        val Radius = Regex("""RoundedCornerShape\((\d+)\.dp\)""")

        /** radius-xs, sm, chip, md, tile, lg, card, xl. */
        val Scale = setOf(8, 12, 10, 18, 24, 26, 28, 36)
    }
}
