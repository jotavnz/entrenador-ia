package com.apoorvdarshan.calorietracker.ui.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.apoorvdarshan.calorietracker.R

@Composable
internal fun AiAccessSettings() {
    SectionCard(title = stringResource(R.string.hosted_mode_title)) {
        Text(
            text = stringResource(R.string.onboarding_ai_byok_subtitle),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
