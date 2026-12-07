package com.apoorvdarshan.calorietracker.ui.workouts

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import coil.imageLoader
import coil.request.ImageRequest
import com.apoorvdarshan.calorietracker.FudAIApp
import com.apoorvdarshan.calorietracker.data.ExerciseRepository
import com.apoorvdarshan.calorietracker.data.ExerciseVisual
import com.apoorvdarshan.calorietracker.data.ExerciseVisualFormat
import com.apoorvdarshan.calorietracker.models.UserExercise
import com.apoorvdarshan.calorietracker.services.FoodImageStore
import kotlinx.coroutines.delay

/**
 * Cycles through local exercise photos and animations while respecting the system
 * "remove animations" setting.
 */
private val ExerciseImageFilter: ColorFilter = run {
    val saturation = ColorMatrix().apply { setToSaturation(0.19f) }
    val contrast = 1.10f
    val translate = (1f - contrast) * 127.5f + (-0.05f * 255f)
    val contrastBrightness = ColorMatrix(
        floatArrayOf(
            contrast, 0f, 0f, 0f, translate,
            0f, contrast, 0f, 0f, translate,
            0f, 0f, contrast, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        )
    )
    contrastBrightness.timesAssign(saturation)
    ColorFilter.colorMatrix(contrastBrightness)
}

@Composable
fun AnimatedExerciseImage(
    visual: ExerciseVisual,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackLabel: String? = null,
    animatesFrames: Boolean = true,
    /** The image credit is shown where the exercise is studied (its detail), not on previews. */
    showCredit: Boolean = false
) {
    val colors = workoutsColors()
    if (visual.isAnimated) {
        CatalogMediaImage(visual, modifier, animatesFrames, fallbackLabel, showCredit)
        return
    }
    val imagePaths = visual.framePaths

    if (imagePaths.isEmpty()) {
        ExerciseImagePlaceholder(modifier, colors, fallbackLabel)
        return
    }

    val context = LocalContext.current
    // The app-wide store: constructing one per list row did directory I/O on the main
    // thread for every exercise scrolled into view, which made the Training list stutter.
    val imageStore = remember(context) { (context.applicationContext as FudAIApp).container.imageStore }
    val imageLoader = context.imageLoader
    val animationsEnabled = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
    val representativeIndex = visual.representativeFrameIndex.coerceIn(imagePaths.indices)
    val shouldAnimate = animatesFrames && animationsEnabled
    var index by remember(imagePaths, visual.format, shouldAnimate) {
        mutableIntStateOf(if (shouldAnimate) 0 else representativeIndex)
    }

    LaunchedEffect(imagePaths, visual.format, shouldAnimate) {
        if (!shouldAnimate) {
            index = representativeIndex
            return@LaunchedEffect
        }
        if (imagePaths.size <= 1) return@LaunchedEffect
        while (true) {
            delay(850)
            index = (index + 1) % imagePaths.size
        }
    }

    val prefetchIndex = if (shouldAnimate && imagePaths.size > 1) (index + 1) % imagePaths.size else null

    LaunchedEffect(prefetchIndex, visual) {
        val next = prefetchIndex ?: return@LaunchedEffect
        imageLoader.enqueue(exerciseImageRequest(context, imageStore, visual, next))
    }

    val isJpeg = visual.format == ExerciseVisualFormat.JPEG
    var frameUnavailable by remember(visual) { mutableStateOf(false) }
    Box(modifier.background(colors.background)) {
        if (frameUnavailable) {
            ExerciseImagePlaceholder(Modifier.fillMaxSize(), colors, fallbackLabel)
        }
        AsyncImage(
            model = remember(visual, index) {
                exerciseImageRequest(context, imageStore, visual, index)
            },
            imageLoader = imageLoader,
            contentDescription = null,
            onSuccess = { frameUnavailable = false },
            onError = { frameUnavailable = true },
            contentScale = if (isJpeg) contentScale else ContentScale.Fit,
            colorFilter = if (isJpeg) ExerciseImageFilter else null,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Catalog media: the still JPEG in lists, the animated WebP where the exercise is shown on
 * its own (the still on Android 8.x, which has no animated WebP decoder). White-background
 * art, so it sits on a white card. Builds made without the media show the placeholder.
 */
@Composable
private fun CatalogMediaImage(
    visual: ExerciseVisual,
    modifier: Modifier,
    animates: Boolean,
    fallbackLabel: String?,
    showCredit: Boolean
) {
    val context = LocalContext.current
    val animationsEnabled = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
    val plays = animates && animationsEnabled && visual.framePaths.size > 1 &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
    val path = if (plays) visual.framePaths.last() else visual.framePaths.first()
    val request = remember(path) {
        ImageRequest.Builder(context)
            .data(ExerciseRepository.imageAssetUri(path))
            .memoryCacheKey(path)
            .apply { if (plays) decoderFactory(ImageDecoderDecoder.Factory()) }
            .build()
    }
    var unavailable by remember(path) { mutableStateOf(false) }
    if (unavailable) {
        ExerciseImagePlaceholder(modifier, workoutsColors(), fallbackLabel)
        return
    }
    Box(modifier.background(Color.White)) {
        AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            onError = { unavailable = true },
            modifier = Modifier.fillMaxSize()
        )
        if (showCredit) {
            Text(
                "© trAIng",
                color = Color(0xFF8A8A8A),
                fontSize = 9.sp,
                modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
            )
        }
    }
}

@Composable
private fun ExerciseImagePlaceholder(
    modifier: Modifier,
    colors: WorkoutsColors,
    fallbackLabel: String?
) {
    Box(
        modifier.background(
            Brush.linearGradient(listOf(colors.panel, colors.card, colors.accent.copy(alpha = 0.12f)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.FitnessCenter, null, tint = colors.charcoal, modifier = Modifier.size(36.dp))
            if (!fallbackLabel.isNullOrBlank()) {
                Text(
                    fallbackLabel.uppercase(),
                    color = colors.charcoal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}

private fun exerciseImageRequest(
    context: Context,
    imageStore: FoodImageStore,
    visual: ExerciseVisual,
    index: Int
): ImageRequest {
    val path = visual.framePaths[index]
    val localFile = path
        .takeIf { UserExercise.isUserPhotoFilename(it) }
        ?.let { imageStore.file(it).takeIf { file -> file.isFile } }
    return ImageRequest.Builder(context)
        .data(localFile ?: ExerciseRepository.imageAssetUri(path))
        .memoryCacheKey(path)
        .diskCacheKey(path)
        .build()
}
