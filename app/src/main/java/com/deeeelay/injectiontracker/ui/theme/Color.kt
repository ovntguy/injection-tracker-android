package com.deeeelay.injectiontracker.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The one role kept off the seed-#6750A4 baseline: the lighter card/field tint the app already
 * shipped (baseline is #E7E0EC). Every other role, including the secondary family the nav
 * indicator uses, comes from the baseline scheme.
 */
val SurfaceVariant = Color(0xFFF7F2FA)

/**
 * Dark counterpart of [SurfaceVariant]: the baseline dark surfaceContainerLow, one quiet step above
 * the #141218 surface (the baseline dark surfaceVariant, #49454F, would be a loud gray slab).
 */
val SurfaceVariantDark = Color(0xFF1D1B20)
