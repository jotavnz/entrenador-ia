package com.apoorvdarshan.calorietracker.data

enum class ExerciseVisualFormat {
    JPEG,
    ANIMATED
}

data class ExerciseVisual(
    val framePaths: List<String>,
    val format: ExerciseVisualFormat,
    val representativeFrameIndex: Int = 0
) {
    val isAnimated: Boolean
        get() = format == ExerciseVisualFormat.ANIMATED

    companion object {
        private const val CATALOG_MEDIA_DIR = "exercise-media/"

        fun jpeg(paths: List<String>): ExerciseVisual = ExerciseVisual(
            framePaths = paths,
            format = ExerciseVisualFormat.JPEG
        )

        fun fromImagePaths(paths: List<String>): ExerciseVisual {
            if (paths.none { it.startsWith(CATALOG_MEDIA_DIR) }) return jpeg(paths)
            val animation = paths.firstOrNull { it.endsWith(".webp", ignoreCase = true) }
            val still = paths.firstOrNull { it != animation } ?: animation ?: return jpeg(paths)
            return ExerciseVisual(
                framePaths = listOfNotNull(still, animation).distinct(),
                format = ExerciseVisualFormat.ANIMATED
            )
        }
    }
}

internal object ExerciseVisualResolver {
    fun resolve(item: ExerciseItem): ExerciseVisual = ExerciseVisual.fromImagePaths(item.imagePaths)
}
