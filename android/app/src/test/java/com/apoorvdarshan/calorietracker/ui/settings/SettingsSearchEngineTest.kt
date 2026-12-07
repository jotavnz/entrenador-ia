package com.apoorvdarshan.calorietracker.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchEngineTest {
    private fun item(title: String, section: String, vararg keywords: String) =
        SettingsSearchEngine.Item(title, title, section, keywords.toList())

    private val items = listOf(
        item("Idioma de la app", "Ajustes de la app", "idioma", "lenguaje", "language"),
        item("Clave API", "Proveedores de IA", "clave", "api", "key", "contraseña"),
        item("Uso reloj, pulsera o anillo", "Salud y datos", "reloj", "smartwatch", "pulsera"),
        item("Seguimiento de agua", "Seguimiento y notificaciones", "agua", "hidratacion", "beber"),
        item("Apariencia", "Ajustes de la app", "tema", "oscuro", "modo noche")
    )

    private fun top(query: String) = SettingsSearchEngine.search(query, items).hits.firstOrNull()?.item?.key

    @Test
    fun findsByTitleIgnoringCaseAndAccents() {
        assertEquals("Idioma de la app", top("IDIÓMA"))
    }

    @Test
    fun findsByPrefix() {
        assertEquals("Idioma de la app", top("idio"))
    }

    @Test
    fun forgivesTyposAndSuggestsTheFix() {
        val result = SettingsSearchEngine.search("idoma", items)
        assertEquals("Idioma de la app", result.hits.first().item.key)
        assertEquals("idioma", result.didYouMean)
        assertEquals("contraseña", SettingsSearchEngine.search("contrasenia", items).didYouMean)
        assertEquals("Uso reloj, pulsera o anillo", top("rejol"))
    }

    @Test
    fun findsRelatedWords() {
        assertEquals("Uso reloj, pulsera o anillo", top("smartwatch"))
        assertEquals("Apariencia", top("modo oscuro"))
        assertEquals("Seguimiento de agua", top("beber"))
    }

    @Test
    fun fillerWordsDoNotGetInTheWay() {
        assertEquals("Clave API", top("donde cambio mi contraseña"))
    }

    @Test
    fun exactMatchesOfferNoCorrection() {
        assertNull(SettingsSearchEngine.search("agua", items).didYouMean)
    }

    @Test
    fun nonsenseFindsNothing() {
        assertTrue(SettingsSearchEngine.search("zzzz", items).hits.isEmpty())
    }
}
