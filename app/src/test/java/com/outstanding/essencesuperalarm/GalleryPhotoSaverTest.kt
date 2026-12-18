package com.outstanding.essencesuperalarm

import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.data.model.MissionType
import com.outstanding.essencesuperalarm.ui.missions.GalleryPhotoSaver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GalleryPhotoSaverTest {

    @Test
    fun buildFileNameFormatsTargetObjectAndTimestamp() {
        val fileName = GalleryPhotoSaver.buildFileName("Coffee", 1700000000000L)
        assertTrue(fileName.startsWith("Essence_Coffee_"))
        assertTrue(fileName.endsWith(".jpg"))
        assertTrue(Regex("^Essence_Coffee_\\d{8}_\\d{6}\\.jpg$").matches(fileName))
    }

    @Test
    fun buildFileNameSanitizesSpacesAndSpecialCharacters() {
        val fileName = GalleryPhotoSaver.buildFileName("  Teddy Bear / Toy!  ", 1700000000000L)
        assertTrue(fileName.startsWith("Essence_Teddy_Bear_Toy_"))
        assertTrue(Regex("^Essence_Teddy_Bear_Toy_\\d{8}_\\d{6}\\.jpg$").matches(fileName))
    }

    @Test
    fun buildFileNameFallsBackToObjectWhenBlank() {
        val fileName = GalleryPhotoSaver.buildFileName("   ", 1700000000000L)
        assertTrue(fileName.startsWith("Essence_Object_"))
        assertTrue(Regex("^Essence_Object_\\d{8}_\\d{6}\\.jpg$").matches(fileName))
    }

    @Test
    fun missionConfigSummaryReflectsSavePhotoSetting() {
        val disabledConfig = MissionConfig(
            type = MissionType.OBJECT_SCAN,
            targetObject = "Laptop",
            saveScannedPhotoToGallery = false
        )
        assertEquals("Object Scan • Laptop", disabledConfig.getSummaryText())

        val enabledConfig = disabledConfig.copy(saveScannedPhotoToGallery = true)
        assertEquals("Object Scan • Laptop (Save Photo)", enabledConfig.getSummaryText())
    }
}
