package com.outstanding.essencesuperalarm

import com.google.mlkit.vision.label.ImageLabel
import com.outstanding.essencesuperalarm.data.model.ScanObjectDefaults
import com.outstanding.essencesuperalarm.ui.missions.ObjectScanMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObjectScanMatcherTest {

    @Test
    fun allDefaultObjectsMatchTheirOwnNameAndSynonyms() {
        for (item in ScanObjectDefaults.objects) {
            assertNotNull("Expected item for ${item.name}", ObjectScanMatcher.findScanObjectItem(item.name))
            assertTrue(
                "Expected exact name match for ${item.name}",
                ObjectScanMatcher.isTargetMatched(item.name, item.name)
            )
        }
    }

    @Test
    fun matchesAllValidBagTypes() {
        val validBagLabels = listOf(
            "Bag",
            "Handbag",
            "Backpack",
            "Luggage & bags",
            "Tote bag",
            "Shoulder bag",
            "School bag",
            "Rucksack",
            "Duffel bag",
            "Messenger bag",
            "Briefcase",
            "Suitcase",
            "Purse",
            "Satchel"
        )
        for (label in validBagLabels) {
            assertTrue("Expected Bag to match '$label'", ObjectScanMatcher.isTargetMatched("Bag", label))
        }
    }

    @Test
    fun rejectsHandsFurnitureBedsAndSubstringFalsePositivesForBag() {
        val nonBagLabels = listOf(
            "Hand",
            "Finger",
            "Arm",
            "Sleeve",
            "Chair",
            "Table",
            "Desk",
            "Bed",
            "Pillow",
            "Bedding",
            "Room",
            "Wall",
            "Floor",
            "Textile",
            "Garbage",
            "Cabbage",
            "Pack"
        )
        for (label in nonBagLabels) {
            assertFalse("Expected Bag NOT to match '$label'", ObjectScanMatcher.isTargetMatched("Bag", label))
        }
    }

    @Test
    fun matchesRealisticMlKitLabelsWithoutSubstringFalsePositives() {
        assertTrue(ObjectScanMatcher.isTargetMatched("Coffee", "Mug"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Laptop", "Keyboard"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Teddy Bear", "Plush"))
        assertTrue(ObjectScanMatcher.isTargetMatched("TV", "Television"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Stairs", "Staircase"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Kitchen", "Refrigerator"))

        assertFalse(ObjectScanMatcher.isTargetMatched("Bathroom", "Room"))
        assertFalse(ObjectScanMatcher.isTargetMatched("Car", "Cardboard"))
        assertFalse(ObjectScanMatcher.isTargetMatched("Car", "Carpet"))
        assertFalse(ObjectScanMatcher.isTargetMatched("Cup", "Cupboard"))
        assertFalse(ObjectScanMatcher.isTargetMatched("Cup", "Glasses"))
        assertFalse(ObjectScanMatcher.isTargetMatched("Teddy Bear", "Beard"))
    }

    @Test
    fun doesNotMatchUnrelatedLabelsOrBlankInput() {
        assertFalse(ObjectScanMatcher.isTargetMatched("Coffee", "Bicycle"))
        assertFalse(ObjectScanMatcher.isTargetMatched("Dog", "Laptop"))
        assertFalse(ObjectScanMatcher.isTargetMatched("", "Laptop"))
        assertFalse(ObjectScanMatcher.isTargetMatched("Laptop", ""))
    }

    @Test
    fun findBestMatchRequiresConfidenceThreshold() {
        val lowConfidenceBag = ImageLabel("Handbag", 0.52f, 0)
        val highConfidenceHand = ImageLabel("Hand", 0.92f, 1)
        val highConfidenceBackpack = ImageLabel("Backpack", 0.78f, 2)

        assertNull(ObjectScanMatcher.findBestMatch("Bag", listOf(lowConfidenceBag, highConfidenceHand)))

        val best = ObjectScanMatcher.findBestMatch(
            "Bag",
            listOf(lowConfidenceBag, highConfidenceHand, highConfidenceBackpack)
        )
        assertNotNull(best)
        assertEquals("Backpack", best?.text)
    }
}
