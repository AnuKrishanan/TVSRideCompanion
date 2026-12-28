package dev.tvsopen.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NtorqPaletteTest {

    @Test
    fun `every Ntorq edition has at least one palette entry`() {
        val covered = NtorqPalette.entries.map { it.edition }.toSet()
        assertEquals(NtorqEdition.entries.toSet(), covered)
    }

    @Test
    fun `all palettes build valid Light Dark and Deep Black schemes`() {
        for (palette in NtorqPalette.entries) {
            val light = buildExpressiveColorScheme(palette, SurfaceStyle.LIGHT)
            val dark = buildExpressiveColorScheme(palette, SurfaceStyle.DARK)
            val deepBlack = buildExpressiveColorScheme(palette, SurfaceStyle.DEEP_BLACK)

            assertTrue("${palette.name} light bg", light.background.luminance() > 0.85f)
            assertTrue("${palette.name} dark bg", dark.background.luminance() < 0.08f)
            assertEquals("${palette.name} deep black bg", Color.Black, deepBlack.background)
            assertEquals("${palette.name} deep black surface", Color.Black, deepBlack.surface)
            assertEquals(0f, deepBlack.background.luminance(), 0.0001f)

            val lightTiles = buildExpressiveTilePalette(light)
            val darkTiles = buildExpressiveTilePalette(dark)
            val blackTiles = buildExpressiveTilePalette(deepBlack)
            assertTrue(lightTiles.largeLeft.luminance() > darkTiles.largeLeft.luminance())
            assertTrue(darkTiles.neutral.luminance() > blackTiles.neutral.luminance())
        }
    }

    @Test
    fun `resolveSurfaceStyle maps all four ThemeMode values accurately`() {
        assertEquals(SurfaceStyle.LIGHT, resolveSurfaceStyle(ThemeMode.LIGHT, systemDark = true))
        assertEquals(SurfaceStyle.DARK, resolveSurfaceStyle(ThemeMode.DARK, systemDark = false))
        assertEquals(SurfaceStyle.DEEP_BLACK, resolveSurfaceStyle(ThemeMode.DEEP_BLACK, systemDark = false))
        assertEquals(SurfaceStyle.DEEP_BLACK, resolveSurfaceStyle(ThemeMode.DEEP_BLACK, systemDark = true))
        assertEquals(SurfaceStyle.DARK, resolveSurfaceStyle(ThemeMode.AUTO, systemDark = true))
        assertEquals(SurfaceStyle.LIGHT, resolveSurfaceStyle(ThemeMode.AUTO, systemDark = false))
    }
}
