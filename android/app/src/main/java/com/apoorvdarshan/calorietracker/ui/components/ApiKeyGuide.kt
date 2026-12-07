package com.apoorvdarshan.calorietracker.ui.components

import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.apoorvdarshan.calorietracker.R
import com.apoorvdarshan.calorietracker.models.AIProvider
import com.apoorvdarshan.calorietracker.models.ApiKeyCost
import com.apoorvdarshan.calorietracker.ui.theme.AppColors

/**
 * Step-by-step help for getting an API key from [provider]: opens the provider's key page,
 * says whether it is free, and pastes the copied key back with one tap. Shows nothing for
 * providers without a key page (on-device, Ollama, custom endpoints).
 */
@Composable
fun ApiKeyGuideCard(
    provider: AIProvider,
    onPasteKey: (String) -> Unit,
    modifier: Modifier = Modifier,
    onUseGemini: (() -> Unit)? = null
) {
    val url = provider.apiKeyPageUrl ?: return
    val context = LocalContext.current
    val brand = provider.apiKeyBrandName
    val host = Uri.parse(url).host.orEmpty().removePrefix("www.")
    val nothingCopied = stringResource(R.string.api_key_guide_nothing_copied)
    FudGlassColumn(modifier = modifier.fillMaxWidth(), cornerRadius = 16.dp, padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.api_key_guide_title, brand),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            CostPill(provider.apiKeyCost)
        }
        if (provider == AIProvider.GEMINI) {
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.api_key_guide_gemini_pitch),
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.Calorie,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GuideStep("1", stringResource(R.string.api_key_guide_step_open, host))
            GuideStep(
                "2",
                when {
                    provider == AIProvider.GEMINI -> stringResource(R.string.api_key_guide_step_sign_in_google)
                    provider.apiKeyCost == ApiKeyCost.PAID -> stringResource(R.string.api_key_guide_step_sign_in_paid, brand)
                    else -> stringResource(R.string.api_key_guide_step_sign_in)
                }
            )
            GuideStep(
                "3",
                if (provider == AIProvider.GEMINI) stringResource(R.string.api_key_guide_step_create_gemini)
                else stringResource(R.string.api_key_guide_step_create)
            )
            GuideStep("4", stringResource(R.string.api_key_guide_step_paste))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FudGlassPrimaryButton(
                text = stringResource(R.string.api_key_guide_open),
                onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                },
                modifier = Modifier.weight(1f),
                height = 46.dp
            ) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.api_key_guide_open), color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            FudGlassPrimaryButton(
                text = stringResource(R.string.api_key_guide_paste),
                onClick = {
                    val clip = context.getSystemService(ClipboardManager::class.java)?.primaryClip
                    val text = clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()?.trim()
                    if (text.isNullOrEmpty()) Toast.makeText(context, nothingCopied, Toast.LENGTH_SHORT).show()
                    else onPasteKey(text)
                },
                modifier = Modifier.weight(1f),
                height = 46.dp
            ) {
                Icon(Icons.Outlined.ContentPaste, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.api_key_guide_paste), color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
        if (onUseGemini != null && provider != AIProvider.GEMINI && provider.apiKeyCost == ApiKeyCost.PAID) {
            Spacer(Modifier.height(10.dp))
            FudGlassTextButton(
                text = stringResource(R.string.api_key_guide_use_gemini),
                onClick = onUseGemini,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CostPill(cost: ApiKeyCost) {
    val (label, color) = when (cost) {
        ApiKeyCost.FREE -> stringResource(R.string.api_key_cost_free) to AppColors.Calorie
        ApiKeyCost.FREE_CREDITS -> stringResource(R.string.api_key_cost_free_credits) to AppColors.Calorie
        ApiKeyCost.PAID -> stringResource(R.string.api_key_cost_paid) to MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    }
    Text(
        label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = color,
        maxLines = 1,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun GuideStep(number: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(AppColors.Calorie),
            contentAlignment = Alignment.Center
        ) {
            Text(number, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
