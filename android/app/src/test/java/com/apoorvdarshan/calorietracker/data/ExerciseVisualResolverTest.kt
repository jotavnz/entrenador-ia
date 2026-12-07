package com.apoorvdarshan.calorietracker.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseVisualResolverTest {
    @Test
    fun catalogMediaUsesLocalAnimationWhenAvailable() {
        val visual = ExerciseVisualResolver.resolve(item("exercise-media/0659.jpg", "exercise-media/0659.webp"))

        assertEquals(ExerciseVisualFormat.ANIMATED, visual.format)
        assertEquals(listOf("exercise-media/0659.jpg", "exercise-media/0659.webp"), visual.framePaths)
    }

    @Test
    fun catalogMediaUsesItsLocalStillImageWhenNoAnimationExists() {
        val visual = ExerciseVisualResolver.resolve(item("exercise-media/1512.jpg"))

        assertEquals(ExerciseVisualFormat.ANIMATED, visual.format)
        assertEquals(listOf("exercise-media/1512.jpg"), visual.framePaths)
    }

    @Test
    fun nonCatalogExercisePhotosRemainJpegs() {
        val paths = listOf("Barbell_Full_Squat/0.jpg", "Barbell_Full_Squat/1.jpg")
        val visual = ExerciseVisualResolver.resolve(item(*paths.toTypedArray()))

        assertEquals(ExerciseVisualFormat.JPEG, visual.format)
        assertEquals(paths, visual.framePaths)
    }

    private fun item(vararg imagePaths: String) = ExerciseItem(
        id = "test-exercise",
        name = "Test Exercise",
        level = "Intermediate",
        imagePaths = imagePaths.toList(),
        force = "Push",
        mechanic = "Compound",
        category = "Strength",
        equipment = "Barbell",
        primaryMuscles = listOf("Quadriceps"),
        secondaryMuscles = listOf("Glutes"),
        instructions = listOf("Squat with control.")
    )
}
