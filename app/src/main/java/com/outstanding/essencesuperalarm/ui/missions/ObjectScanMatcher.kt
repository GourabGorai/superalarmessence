package com.outstanding.essencesuperalarm.ui.missions

import com.outstanding.essencesuperalarm.data.model.ScanObjectDefaults
import com.outstanding.essencesuperalarm.data.model.ScanObjectItem

object ObjectScanMatcher {

    fun findScanObjectItem(target: String): ScanObjectItem? {
        return ScanObjectDefaults.objects.firstOrNull {
            it.name.equals(target, ignoreCase = true) ||
                it.id.equals(target, ignoreCase = true)
        }
    }

    fun isTargetMatched(target: String, detectedLabel: String): Boolean {
        val t = target.trim().lowercase()
        val l = detectedLabel.trim().lowercase()
        if (t.isEmpty() || l.isEmpty()) return false

        if (l.contains(t) || t.contains(l)) return true

        val synonyms = when {
            t.contains("bag") -> listOf(
                "bag", "handbag", "backpack", "luggage", "suitcase",
                "purse", "briefcase", "tote", "satchel", "duffel"
            )
            t.contains("bathroom") -> listOf(
                "bathroom", "bathtub", "tub", "shower", "toilet",
                "sink", "washbasin", "plumbing", "tile"
            )
            t.contains("bicycle") -> listOf(
                "bicycle", "bike", "cycle", "wheel", "pedal", "handlebar"
            )
            t.contains("car") || t.contains("vehicle") -> listOf(
                "car", "vehicle", "automobile", "sedan", "suv", "wheel", "tire", "windshield"
            )
            t.contains("cat") -> listOf(
                "cat", "pet", "feline", "kitten", "whiskers", "animal", "mammal"
            )
            t.contains("chair") -> listOf(
                "chair", "stool", "seat", "furniture", "armchair", "office chair"
            )
            t.contains("coffee") -> listOf(
                "coffee", "cup", "mug", "drink", "beverage", "espresso",
                "tableware", "coffeemaker", "caffeine", "latte", "tea"
            )
            t.contains("laptop") -> listOf(
                "laptop", "computer", "keyboard", "notebook", "display",
                "screen", "monitor", "gadget", "electronics"
            )
            t.contains("couch") -> listOf(
                "couch", "sofa", "armchair", "furniture", "loveseat", "cushion", "seat"
            )
            t.contains("cup") -> listOf(
                "cup", "glass", "mug", "drink", "beverage", "tableware", "tumbler", "drinkware"
            )
            t.contains("dog") -> listOf(
                "dog", "pet", "canine", "puppy", "animal", "hound", "mammal"
            )
            t.contains("flower") -> listOf(
                "flower", "petal", "rose", "blossom", "plant", "flora", "bouquet", "vase"
            )
            t.contains("kitchen") -> listOf(
                "kitchen", "stove", "oven", "refrigerator", "fridge", "microwave",
                "countertop", "cookware", "pan", "pot", "utensil", "appliance", "kitchenware"
            )
            t.contains("newspaper") || t.contains("book") -> listOf(
                "newspaper", "book", "publication", "paper", "reading", "magazine", "document", "text"
            )
            t.contains("piano") -> listOf(
                "piano", "keyboard", "musical instrument", "organ", "music", "instrument"
            )
            t.contains("plant") -> listOf(
                "plant", "houseplant", "flower", "pot", "flora", "leaf", "vase", "foliage", "herb"
            )
            t.contains("shoe") -> listOf(
                "shoe", "footwear", "sneaker", "boot", "cleat", "sandal"
            )
            t.contains("sink") -> listOf(
                "sink", "faucet", "tap", "washbasin", "basin", "plumbing", "bathroom", "kitchen"
            )
            t.contains("stairs") -> listOf(
                "stairs", "staircase", "step", "steps", "handrail", "banister", "stairway"
            )
            t.contains("tv") -> listOf(
                "television", "display", "screen", "monitor", "tv", "electronics"
            )
            t.contains("bear") -> listOf(
                "teddy bear", "bear", "toy", "plush", "stuffed toy", "doll"
            )
            else -> listOf(t)
        }

        return synonyms.any { l.contains(it) || it.contains(l) }
    }
}
