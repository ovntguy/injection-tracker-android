package com.deeeelay.injectiontracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Light scheme from the Material 3 baseline, which is the tonal scheme generated from seed
 * #6750A4 (dynamic color off). Only roles that differ from the baseline would be overridden here;
 * the old teal secondary family (#00897B / #B2DFDB) is gone so the nav indicator uses the
 * seed's secondaryContainer (Design polish spec, item 11).
 */
internal val LightColors = lightColorScheme(
    surfaceVariant = SurfaceVariant,
)

/** The dark half of the same baseline, with the same single override. */
internal val DarkColors = darkColorScheme(
    surfaceVariant = SurfaceVariantDark,
)

/** Follows the system light/dark setting; there is no in-app toggle. */
@Composable
fun InjectionTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
