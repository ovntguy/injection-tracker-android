package com.deeeelay.injectiontracker.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class ThemeContrastTest {
    private fun contrast(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
    }

    /** Text pairs the screens draw; WCAG AA for body text. */
    private fun textPairs(c: ColorScheme) = mapOf(
        "onSurface/surface" to (c.onSurface to c.surface),
        "onSurfaceVariant/surface" to (c.onSurfaceVariant to c.surface),
        "onSurface/surfaceVariant" to (c.onSurface to c.surfaceVariant),
        "onSurfaceVariant/surfaceVariant" to (c.onSurfaceVariant to c.surfaceVariant),
        "primary/surface" to (c.primary to c.surface),
        "onPrimary/primary" to (c.onPrimary to c.primary),
        "onPrimaryContainer/primaryContainer" to (c.onPrimaryContainer to c.primaryContainer),
        "onSecondaryContainer/secondaryContainer" to (c.onSecondaryContainer to c.secondaryContainer),
        "error/surface" to (c.error to c.surface),
        "error/surfaceVariant" to (c.error to c.surfaceVariant),
        "onErrorContainer/errorContainer" to (c.onErrorContainer to c.errorContainer),
    )

    @Test
    fun textMeetsAaInBothSchemes() {
        listOf("light" to LightColors, "dark" to DarkColors).forEach { (name, scheme) ->
            textPairs(scheme).forEach { (pair, colors) ->
                assertWithMessage("$name $pair").that(contrast(colors.first, colors.second)).isAtLeast(4.5f)
            }
        }
    }

    /** The body figure outline is #79747E in both drawable and drawable-night. */
    @Test
    fun figureOutlineIsVisibleOnBothSurfaces() {
        val outline = Color(0xFF79747E)
        listOf(LightColors.surface, DarkColors.surface).forEach { surface ->
            assertWithMessage("outline on $surface").that(contrast(outline, surface)).isAtLeast(3f)
        }
    }
}
