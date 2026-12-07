package com.apoorvdarshan.calorietracker.ui.settings

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apoorvdarshan.calorietracker.R
import com.apoorvdarshan.calorietracker.ui.components.FudGlassSurface
import com.apoorvdarshan.calorietracker.ui.components.FudIconBubble
import com.apoorvdarshan.calorietracker.ui.theme.AppColors
import kotlinx.coroutines.delay

/** One setting the search box can find: its row title, the page it lives on, and related words. */
internal data class SettingsSearchEntry(
    @StringRes val titleRes: Int,
    val category: SettingsCategory,
    val keywords: List<String> = emptyList()
)

private fun e(@StringRes title: Int, category: SettingsCategory, vararg keywords: String) =
    SettingsSearchEntry(title, category, keywords.toList())

/**
 * What the search box knows about. Keywords are Spanish and English synonyms, slang and
 * related ideas, so a search for what the user means finds the row with a different name.
 */
internal val SettingsSearchIndex: List<SettingsSearchEntry> = SettingsCategory.entries.map { e(it.titleRes, it) } + listOf(
    // Personal info
    e(R.string.settings_gender, SettingsCategory.PERSONAL_INFO, "sexo", "genero", "hombre", "mujer", "gender", "sex"),
    e(R.string.settings_birthday, SettingsCategory.PERSONAL_INFO, "cumpleaños", "fecha de nacimiento", "edad", "años", "birthday", "age"),
    e(R.string.settings_height, SettingsCategory.PERSONAL_INFO, "altura", "estatura", "talla", "mido", "centimetros", "cm", "pies", "height"),
    e(R.string.settings_weight, SettingsCategory.PERSONAL_INFO, "peso", "kilos", "kg", "libras", "bascula", "pesarme", "weight"),
    e(R.string.settings_body_fat, SettingsCategory.PERSONAL_INFO, "grasa", "grasa corporal", "porcentaje", "body fat"),
    e(R.string.settings_goal_body_fat, SettingsCategory.PERSONAL_INFO, "meta de grasa", "grasa objetivo", "definicion"),
    e(R.string.body_measurements_title, SettingsCategory.PERSONAL_INFO, "medidas", "cintura", "cadera", "pecho", "brazo", "cinta metrica", "perimetro", "measurements", "waist"),
    e(R.string.settings_allergen_sensitivities, SettingsCategory.PERSONAL_INFO, "alergias", "alergenos", "intolerancia", "gluten", "lactosa", "mani", "allergy"),
    // Goals and nutrition
    e(R.string.settings_weight_goal, SettingsCategory.GOALS_NUTRITION, "objetivo", "meta", "bajar", "subir", "perder", "ganar", "adelgazar", "mantener", "dieta", "volumen", "definicion", "goal"),
    e(R.string.settings_activity_level, SettingsCategory.GOALS_NUTRITION, "actividad", "sedentario", "activo", "ejercicio diario", "activity"),
    e(R.string.settings_weekly_change, SettingsCategory.GOALS_NUTRITION, "ritmo", "velocidad", "por semana", "kilos semana", "rate"),
    e(R.string.settings_goal_weight, SettingsCategory.GOALS_NUTRITION, "peso meta", "peso deseado", "peso ideal", "target weight"),
    e(R.string.settings_adaptive_goals, SettingsCategory.GOALS_NUTRITION, "adaptativo", "automatico", "ajuste semanal", "recalcular", "adaptive"),
    e(R.string.settings_other_nutrient_goals, SettingsCategory.GOALS_NUTRITION, "fibra", "azucar", "sodio", "sal", "nutrientes", "vitaminas", "minerales", "fiber", "sugar"),
    e(R.string.settings_calc_methods, SettingsCategory.GOALS_NUTRITION, "calorias", "macros", "proteina", "carbohidratos", "grasas", "formula", "calculo", "tdee", "tmb", "metabolismo", "bmr"),
    // App preferences
    e(R.string.settings_appearance, SettingsCategory.APP_PREFERENCES, "tema", "oscuro", "claro", "modo noche", "negro", "dark mode", "light"),
    e(R.string.settings_theme_color, SettingsCategory.APP_PREFERENCES, "color", "colores", "rosa", "acento", "icono", "colour"),
    e(R.string.settings_app_language, SettingsCategory.APP_PREFERENCES, "idioma", "lenguaje", "español", "ingles", "language", "english"),
    e(R.string.settings_time_format, SettingsCategory.APP_PREFERENCES, "hora", "24 horas", "12 horas", "am", "pm", "reloj", "time"),
    e(R.string.settings_week_starts, SettingsCategory.APP_PREFERENCES, "semana", "lunes", "domingo", "calendario", "week"),
    e(R.string.settings_energy_unit, SettingsCategory.APP_PREFERENCES, "calorias", "kcal", "kilojulios", "kj", "unidad", "energia"),
    e(R.string.settings_save_photos_to_gallery, SettingsCategory.APP_PREFERENCES, "fotos", "galeria", "guardar", "imagenes", "camara", "photos"),
    e(R.string.tour_settings_row, SettingsCategory.APP_PREFERENCES, "recorrido", "tutorial", "guia", "tour", "ayuda", "como se usa"),
    e(R.string.settings_quick_actions, SettingsCategory.APP_PREFERENCES, "atajos", "accesos directos", "shortcuts", "mantener pulsado"),
    e(R.string.settings_add_menu_title, SettingsCategory.APP_PREFERENCES, "boton mas", "menu añadir", "agregar", "add"),
    e(R.string.product_information, SettingsCategory.APP_PREFERENCES, "producto", "etiqueta", "codigo de barras", "escanear", "barcode"),
    e(R.string.settings_tab_bar, SettingsCategory.APP_PREFERENCES, "pestañas", "barra", "menu inferior", "orden", "ocultar", "tabs"),
    // Tracking and notifications
    e(R.string.settings_meal_times, SettingsCategory.TRACKING_NOTIFICATIONS, "horario", "comidas", "desayuno", "almuerzo", "cena", "merienda", "meal"),
    e(R.string.settings_water_tracking, SettingsCategory.TRACKING_NOTIFICATIONS, "agua", "hidratacion", "beber", "vasos", "water"),
    e(R.string.settings_water_goal, SettingsCategory.TRACKING_NOTIFICATIONS, "meta de agua", "litros", "cuanta agua"),
    e(R.string.settings_water_unit, SettingsCategory.TRACKING_NOTIFICATIONS, "ml", "onzas", "oz", "vaso", "unidad agua"),
    e(R.string.settings_fasting_tracking, SettingsCategory.TRACKING_NOTIFICATIONS, "ayuno", "intermitente", "ayunar", "fasting"),
    e(R.string.settings_fasting_goal, SettingsCategory.TRACKING_NOTIFICATIONS, "horas de ayuno", "16 8", "meta ayuno"),
    e(R.string.settings_notifications, SettingsCategory.TRACKING_NOTIFICATIONS, "notificaciones", "avisos", "recordatorios", "alertas", "alarma", "notifications", "reminders"),
    e(R.string.settings_notif_food_reminders, SettingsCategory.TRACKING_NOTIFICATIONS, "racha", "recordar comer", "registrar comida", "streak"),
    e(R.string.settings_notif_daily_summary, SettingsCategory.TRACKING_NOTIFICATIONS, "resumen diario", "resumen del dia", "summary"),
    e(R.string.settings_notif_weight_reminder, SettingsCategory.TRACKING_NOTIFICATIONS, "recordar pesarme", "pesaje", "bascula"),
    e(R.string.settings_notif_water_reminder, SettingsCategory.TRACKING_NOTIFICATIONS, "recordar agua", "tomar agua"),
    e(R.string.settings_battery_opt, SettingsCategory.TRACKING_NOTIFICATIONS, "bateria", "ahorro de energia", "segundo plano", "no llegan", "battery"),
    // Training
    e(R.string.settings_training_split, SettingsCategory.WORKOUT, "rutina", "division", "split", "dias de entreno", "plan de entrenamiento", "gym", "gimnasio"),
    e(R.string.settings_simple_logging, SettingsCategory.WORKOUT, "sencillo", "principiante", "simple", "experto", "avanzado", "facil", "beginner"),
    e(R.string.cycle_menu, SettingsCategory.WORKOUT, "ciclo", "menstrual", "regla", "periodo", "menstruacion", "period"),
    e(R.string.settings_rpe_scale, SettingsCategory.WORKOUT, "rpe", "rir", "esfuerzo", "intensidad", "escala"),
    e(R.string.settings_rest_timer, SettingsCategory.WORKOUT, "descanso", "temporizador", "cronometro", "pausa", "timer", "rest"),
    e(R.string.settings_walk_run_quick_log, SettingsCategory.WORKOUT, "caminar", "correr", "caminata", "trotar", "carrera", "walk", "run"),
    e(R.string.settings_smart_suggestions, SettingsCategory.WORKOUT, "sugerencias", "recomendaciones", "ideas"),
    e(R.string.settings_coach_chips, SettingsCategory.WORKOUT, "mensajes sugeridos", "preguntas rapidas", "chips"),
    e(R.string.settings_year_review, SettingsCategory.WORKOUT, "resumen del año", "año", "wrapped", "estadisticas"),
    e(R.string.sleep_settings_toggle, SettingsCategory.WORKOUT, "sueño", "dormir", "descanso nocturno", "acostarme", "sleep"),
    e(R.string.settings_overexertion_alerts, SettingsCategory.WORKOUT, "sobreentrenamiento", "sobrecarga", "agotamiento", "overtraining"),
    e(R.string.tm_settings_toggle, SettingsCategory.WORKOUT, "beta", "estadisticas de uso", "telemetria", "anonimo", "mejorar la app"),
    // AI
    e(R.string.settings_category_ai_access, SettingsCategory.AI_ACCESS, "plan", "plus", "pro", "suscripcion", "pagar", "creditos", "ia alojada"),
    e(R.string.settings_on_device_models, SettingsCategory.AI_PROVIDERS, "gemma", "sin internet", "offline", "local", "descargar modelo", "en el telefono"),
    e(R.string.settings_ai_provider, SettingsCategory.AI_PROVIDERS, "proveedor", "ia", "inteligencia artificial", "gemini", "openai", "chatgpt", "gpt", "claude", "grok", "groq", "ai"),
    e(R.string.settings_ai_model, SettingsCategory.AI_PROVIDERS, "modelo", "version de ia", "model"),
    e(R.string.settings_api_key, SettingsCategory.AI_PROVIDERS, "clave", "api", "key", "llave", "token", "contraseña", "codigo"),
    e(R.string.settings_use_separate_text_provider, SettingsCategory.AI_PROVIDERS, "texto", "chat aparte", "otro proveedor"),
    e(R.string.settings_section_fallback, SettingsCategory.AI_PROVIDERS, "respaldo", "alternativo", "reserva", "si falla", "fallback"),
    e(R.string.settings_section_speech, SettingsCategory.SPEECH_TO_TEXT, "dictado", "microfono", "voz a texto", "transcripcion", "hablar", "whisper", "speech"),
    e(R.string.settings_speech_language, SettingsCategory.SPEECH_TO_TEXT, "idioma de voz", "idioma dictado", "acento"),
    e(R.string.settings_category_voice_assistant, SettingsCategory.VOICE_ASSISTANT, "asistente", "hablar con la app", "conversacion", "manos libres", "live", "voice"),
    // Health and data
    e(R.string.settings_has_wearable, SettingsCategory.HEALTH_DATA, "reloj", "smartwatch", "pulsera", "anillo", "wearable", "galaxy watch", "mi band", "fitbit", "garmin", "amazfit", "huawei watch"),
    e(R.string.settings_health_connect, SettingsCategory.HEALTH_DATA, "health connect", "samsung health", "google fit", "salud", "sincronizar", "pasos", "steps"),
    e(R.string.health_import_title, SettingsCategory.HEALTH_DATA, "importar nutricion", "traer comidas", "otras apps"),
    e(R.string.settings_manage_health_access, SettingsCategory.HEALTH_DATA, "permisos", "acceso", "permissions"),
    e(R.string.cloud_backup_title, SettingsCategory.DATA_MANAGEMENT, "copia de seguridad", "respaldo", "nube", "google drive", "backup", "restaurar", "cambiar de telefono"),
    e(R.string.export_diary_title, SettingsCategory.DATA_MANAGEMENT, "exportar", "descargar", "csv", "json", "excel", "export"),
    e(R.string.import_diary_title, SettingsCategory.DATA_MANAGEMENT, "importar", "cargar", "subir archivo", "import"),
    e(R.string.settings_clear_food_log, SettingsCategory.DATA_MANAGEMENT, "borrar comidas", "limpiar diario", "vaciar"),
    e(R.string.settings_delete_all_data, SettingsCategory.DATA_MANAGEMENT, "borrar todo", "eliminar datos", "reiniciar", "empezar de cero", "reset", "delete"),
    // About
    e(R.string.about_category_app_updates, SettingsCategory.APP_UPDATES, "actualizar", "version", "nueva version", "update"),
    e(R.string.about_category_support, SettingsCategory.SUPPORT, "apoyar", "donar", "donacion", "invitar un cafe", "support"),
    e(R.string.about_category_help_feedback, SettingsCategory.HELP_FEEDBACK, "ayuda", "reportar", "error", "fallo", "bug", "sugerencia", "contacto", "help"),
    e(R.string.about_category_community, SettingsCategory.COMMUNITY, "comunidad", "redes", "instagram", "community"),
    e(R.string.about_category_legal, SettingsCategory.LEGAL, "privacidad", "terminos", "licencias", "legal", "privacy")
)

/** Title of the row a search result opened; that row scrolls into view and flashes once. */
internal val LocalSettingsHighlight = compositionLocalOf<String?> { null }

/** Marks a row with [label] as a search target (see [LocalSettingsHighlight]). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Modifier.settingsSearchTarget(label: String): Modifier {
    val target = LocalSettingsHighlight.current ?: return this
    if (SettingsSearchEngine.normalize(target) != SettingsSearchEngine.normalize(label)) return this
    val requester = remember { BringIntoViewRequester() }
    val flash = remember { Animatable(0f) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    // Room below the row so it lands above the floating tab bar, not behind it.
    val clearance = with(LocalDensity.current) { 160.dp.toPx() }
    LaunchedEffect(target) {
        delay(300)
        requester.bringIntoView(Rect(0f, 0f, size.width.toFloat(), size.height + clearance))
        repeat(2) {
            flash.animateTo(1f, tween(280))
            flash.animateTo(0f, tween(420))
        }
    }
    return this
        .onSizeChanged { size = it }
        .bringIntoViewRequester(requester)
        .drawBehind { drawRect(AppColors.Calorie.copy(alpha = 0.22f * flash.value)) }
}

@Composable
internal fun SettingsSearchField(query: String, onQueryChange: (String) -> Unit) {
    FudGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, padding = 0.dp) {
        Row(Modifier.padding(start = 14.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp),
                cursorBrush = SolidColor(AppColors.Calorie),
                modifier = Modifier.weight(1f).padding(vertical = 15.dp),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(
                            stringResource(R.string.settings_search_placeholder),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            fontSize = 16.sp
                        )
                    }
                    inner()
                }
            )
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.settings_search_clear))
                }
            }
        }
    }
}

/** Results for [query]; [onOpen] receives the page and the row title to highlight. */
@Composable
internal fun SettingsSearchResults(
    query: String,
    onQueryChange: (String) -> Unit,
    onOpen: (SettingsCategory, String) -> Unit
) {
    val resources = LocalContext.current.resources
    val items = remember(resources) {
        SettingsSearchIndex.map {
            SettingsSearchEngine.Item(
                key = it,
                title = resources.getString(it.titleRes),
                section = resources.getString(it.category.titleRes),
                keywords = it.keywords
            )
        }
    }
    val result = remember(query, items) { SettingsSearchEngine.search(query, items) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        result.didYouMean?.let { suggestion ->
            Text(
                stringResource(R.string.settings_search_did_you_mean, suggestion),
                color = AppColors.Calorie,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { onQueryChange(suggestion) }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
        if (result.hits.isEmpty()) {
            Text(
                stringResource(R.string.settings_search_empty, query.trim()),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            return@Column
        }
        SectionCard {
            result.hits.forEachIndexed { index, hit ->
                val entry = hit.item.key
                val isPage = hit.item.title == hit.item.section
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(entry.category, hit.item.title) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FudIconBubble(icon = entry.category.icon, size = 28.dp, iconSize = 17.dp, tint = AppColors.Calorie)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(hit.item.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        if (!isPage) {
                            Text(
                                hit.item.section,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                            )
                        }
                    }
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (index != result.hits.lastIndex) HorizontalDivider()
            }
        }
    }
}
