package com.apoorvdarshan.calorietracker.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.apoorvdarshan.calorietracker.AppContainer
import com.apoorvdarshan.calorietracker.models.FoodEntry
import com.apoorvdarshan.calorietracker.services.MealShare
import kotlinx.coroutines.launch

@Composable
fun rememberMealSharer(container: AppContainer): (List<FoodEntry>) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    return remember(container, context, scope) {
        { entries ->
            if (entries.isNotEmpty()) scope.launch { MealShare.share(context, entries) }
        }
    }
}
