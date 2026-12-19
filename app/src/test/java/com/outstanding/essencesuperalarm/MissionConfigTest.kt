package com.outstanding.essencesuperalarm

import com.google.gson.Gson
import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.data.model.MissionType
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MissionConfigTest {

    @Test
    fun legacySingleObjectResolvesAndFormatsSummary() {
        val config = MissionConfig(
            type = MissionType.OBJECT_SCAN,
            targetObject = "Coffee",
            targetObjects = null,
        )

        assertEquals(listOf("Coffee"), config.getResolvedTargetObjects())
        assertEquals("Object Scan • Coffee", config.getSummaryText())
        assertEquals(
            "Object Scan • Coffee (Save Photo)",
            config.copy(saveScannedPhotoToGallery = true).getSummaryText(),
        )
    }

    @Test
    fun gsonDeserializationWithoutTargetObjectsFallsBackSafely() {
        val legacyJson = """{"type":"OBJECT_SCAN","difficulty":"Medium","targetCount":3,"targetObject":"Bag"}"""
        val config = Gson().fromJson(legacyJson, MissionConfig::class.java)

        assertEquals(listOf("Bag"), config.getResolvedTargetObjects())
        assertEquals("Bag", config.pickRandomTargetObject())
        assertEquals("Object Scan • Bag", config.getSummaryText())
    }

    @Test
    fun multipleObjectsDeduplicateAndFormatSummary() {
        val twoObjects = MissionConfig(
            type = MissionType.OBJECT_SCAN,
            targetObject = "Bag",
            targetObjects = listOf("Bag", "bag", " Coffee ", ""),
        )
        assertEquals(listOf("Bag", "Coffee"), twoObjects.getResolvedTargetObjects())
        assertEquals("Object Scan • Bag, Coffee (Random)", twoObjects.getSummaryText())

        val threeObjects = twoObjects.copy(
            targetObjects = listOf("Bag", "Coffee", "Laptop"),
            saveScannedPhotoToGallery = true,
        )
        assertEquals("Object Scan • 3 objects (Random) (Save Photo)", threeObjects.getSummaryText())
    }

    @Test
    fun pickRandomTargetObjectAlwaysSelectsFromChosenPool() {
        val pool = listOf("Bag", "Coffee", "Laptop")
        val config = MissionConfig(
            type = MissionType.OBJECT_SCAN,
            targetObject = "Bag",
            targetObjects = pool,
        )
        val seeded = Random(42)
        val picks = (1..30).map { config.pickRandomTargetObject(seeded) }

        assertTrue(picks.all { it in pool })
        assertTrue(picks.toSet().size > 1)
    }
}
