package com.outstanding.essencesuperalarm

import com.outstanding.essencesuperalarm.data.model.ScanObjectDefaults
import com.outstanding.essencesuperalarm.ui.missions.ObjectScanMatcher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
    fun matchesRealisticMlKitLabels() {
        assertTrue(ObjectScanMatcher.isTargetMatched("Bag", "Handbag"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Bag", "Backpack"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Coffee", "Mug"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Laptop", "Keyboard"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Teddy Bear", "Plush"))
        assertTrue(ObjectScanMatcher.isTargetMatched("TV", "Television"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Stairs", "Staircase"))
        assertTrue(ObjectScanMatcher.isTargetMatched("Kitchen", "Refrigerator"))
    }

    @Test
    fun doesNotMatchUnrelatedLabelsOrBlankInput() {
        assertFalse(ObjectScanMatcher.isTargetMatched("Coffee", "Bicycle"))
        assertFalse(ObjectScanMatcher.isTargetMatched("Dog", "Laptop"))
        assertFalse(ObjectScanMatcher.isTargetMatched("", "Laptop"))
        assertFalse(ObjectScanMatcher.isTargetMatched("Laptop", ""))
    }
}
