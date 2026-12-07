package com.apoorvdarshan.calorietracker.ui.components

import androidx.compose.runtime.compositionLocalOf

/** Whether the user said they wear a watch, band or ring; watch-only buttons and copy hide when false. */
val LocalHasWearable = compositionLocalOf { true }
