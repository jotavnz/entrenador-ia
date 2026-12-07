package com.apoorvdarshan.calorietracker.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiKeyPageTest {
    @Test
    fun everyHostedKeyProviderLinksToAnHttpsKeyPage() {
        AIProvider.values()
            .filter { it.requiresApiKey && it != AIProvider.CUSTOM_OPENAI }
            .forEach { assertTrue("$it", it.apiKeyPageUrl.orEmpty().startsWith("https://")) }
    }

    @Test
    fun providersWithoutAKeyPageShowNoGuide() {
        assertNull(AIProvider.LOCAL_GEMMA.apiKeyPageUrl)
        assertNull(AIProvider.OLLAMA.apiKeyPageUrl)
        assertNull(AIProvider.CUSTOM_OPENAI.apiKeyPageUrl)
    }

    @Test
    fun geminiIsTheFreeSuggestion() {
        assertEquals(ApiKeyCost.FREE, AIProvider.GEMINI.apiKeyCost)
        assertEquals("https://aistudio.google.com/apikey", AIProvider.GEMINI.apiKeyPageUrl)
    }
}
