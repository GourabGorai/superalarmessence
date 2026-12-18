package com.outstanding.essencesuperalarm.ui.missions

import com.google.mlkit.vision.label.ImageLabel
import com.outstanding.essencesuperalarm.data.model.ScanObjectDefaults
import com.outstanding.essencesuperalarm.data.model.ScanObjectItem

object ObjectScanMatcher {

    const val MIN_MATCH_CONFIDENCE = 0.65f
    const val REQUIRED_CONSECUTIVE_FRAMES = 3

    private val NON_ALPHANUMERIC_REGEX = Regex("[^a-z0-9]+")

    fun findScanObjectItem(target: String): ScanObjectItem? {
        return ScanObjectDefaults.objects.firstOrNull {
            it.name.equals(target, ignoreCase = true) ||
                it.id.equals(target, ignoreCase = true)
        }
    }

    fun findBestMatch(
        target: String,
        labels: List<ImageLabel>,
        minConfidence: Float = MIN_MATCH_CONFIDENCE
    ): ImageLabel? {
        return labels
            .filter { it.confidence >= minConfidence && isTargetMatched(target, it.text) }
            .maxByOrNull { it.confidence }
    }

    fun isTargetMatched(target: String, detectedLabel: String): Boolean {
        val t = normalize(target)
        val l = normalize(detectedLabel)
        if (t.isEmpty() || l.isEmpty()) return false

        val synonyms = synonymsForTarget(t)
        return synonyms.any { candidate -> containsWholePhrase(l, candidate) }
    }

    private fun normalize(value: String): String {
        return value
            .trim()
            .lowercase()
            .replace(NON_ALPHANUMERIC_REGEX, " ")
            .trim()
    }

    private fun containsWholePhrase(detectedNormalized: String, candidateNormalized: String): Boolean {
        if (candidateNormalized.isEmpty()) return false
        if (detectedNormalized == candidateNormalized) return true
        return " $detectedNormalized ".contains(" $candidateNormalized ")
    }

    private fun synonymsForTarget(normalizedTarget: String): List<String> {
        return when {
            containsWholePhrase(normalizedTarget, "bag") -> listOf(
                "bag", "bags", "handbag", "handbags", "backpack", "backpacks",
                "rucksack", "knapsack", "school bag", "shoulder bag", "tote bag",
                "tote", "messenger bag", "duffel bag", "duffel", "satchel",
                "briefcase", "purse", "luggage", "baggage", "suitcase",
                "carry on", "gym bag", "travel bag", "shopping bag",
                "plastic bag", "paper bag", "sling bag", "waist bag", "fanny pack"
            )
            containsWholePhrase(normalizedTarget, "bathroom") -> listOf(
                "bathroom", "bathtub", "tub", "shower", "toilet", "washbasin", "sink"
            )
            containsWholePhrase(normalizedTarget, "bicycle") -> listOf(
                "bicycle", "bicycles", "bike", "cycle", "mountain bike",
                "road bike", "bicycle wheel", "handlebar", "bicycle helmet"
            )
            containsWholePhrase(normalizedTarget, "car") || containsWholePhrase(normalizedTarget, "vehicle") -> listOf(
                "car", "cars", "vehicle", "automobile", "sedan", "suv",
                "hatchback", "coupe", "minivan", "taxi", "sports car",
                "motor vehicle", "car wheel", "windshield"
            )
            containsWholePhrase(normalizedTarget, "cat") -> listOf(
                "cat", "cats", "kitten", "feline", "tabby", "domestic cat"
            )
            containsWholePhrase(normalizedTarget, "chair") -> listOf(
                "chair", "chairs", "armchair", "office chair", "swivel chair",
                "rocking chair", "folding chair", "stool", "bar stool",
                "dining chair", "high chair"
            )
            containsWholePhrase(normalizedTarget, "coffee") -> listOf(
                "coffee", "coffee cup", "espresso", "latte", "cappuccino",
                "caffeine", "coffeemaker", "coffee maker", "mug", "cup", "cafe"
            )
            containsWholePhrase(normalizedTarget, "laptop") -> listOf(
                "laptop", "laptops", "notebook computer", "personal computer",
                "computer", "computer keyboard", "keyboard", "netbook"
            )
            containsWholePhrase(normalizedTarget, "couch") -> listOf(
                "couch", "sofa", "loveseat", "settee", "chesterfield",
                "sofa bed", "studio couch"
            )
            containsWholePhrase(normalizedTarget, "cup") -> listOf(
                "cup", "cups", "glass", "mug", "tumbler", "drinkware",
                "coffee cup", "teacup", "goblet", "drinking glass"
            )
            containsWholePhrase(normalizedTarget, "dog") -> listOf(
                "dog", "dogs", "puppy", "canine", "hound", "domestic dog"
            )
            containsWholePhrase(normalizedTarget, "flower") -> listOf(
                "flower", "flowers", "petal", "rose", "blossom", "bouquet",
                "wildflower", "floral", "daisy", "tulip", "sunflower",
                "lotus", "hibiscus", "lily"
            )
            containsWholePhrase(normalizedTarget, "kitchen") -> listOf(
                "kitchen", "stove", "oven", "gas stove", "refrigerator",
                "fridge", "microwave", "countertop", "cookware", "frying pan",
                "kitchenware", "sink"
            )
            containsWholePhrase(normalizedTarget, "newspaper") || containsWholePhrase(normalizedTarget, "book") -> listOf(
                "newspaper", "newspapers", "book", "books", "magazine",
                "publication", "journal", "comic book", "paperback", "hardcover"
            )
            containsWholePhrase(normalizedTarget, "piano") -> listOf(
                "piano", "grand piano", "upright piano", "digital piano",
                "keyboard", "musical keyboard", "organ", "musical instrument"
            )
            containsWholePhrase(normalizedTarget, "plant") -> listOf(
                "plant", "plants", "houseplant", "potted plant", "leaf",
                "foliage", "fern", "shrub", "herb", "succulent", "cactus",
                "bonsai", "flora", "flower"
            )
            containsWholePhrase(normalizedTarget, "shoe") -> listOf(
                "shoe", "shoes", "footwear", "sneaker", "sneakers",
                "boot", "boots", "cleat", "sandal", "sandals", "running shoe"
            )
            containsWholePhrase(normalizedTarget, "sink") -> listOf(
                "sink", "sinks", "faucet", "tap", "washbasin", "basin"
            )
            containsWholePhrase(normalizedTarget, "stairs") -> listOf(
                "stairs", "staircase", "stairway", "stair", "step", "steps",
                "handrail", "banister"
            )
            containsWholePhrase(normalizedTarget, "tv") -> listOf(
                "tv", "television", "flat panel display", "computer monitor",
                "monitor", "television set"
            )
            containsWholePhrase(normalizedTarget, "bear") -> listOf(
                "teddy bear", "stuffed toy", "plush", "plush toy",
                "bear", "stuffed animal"
            )
            else -> listOf(normalizedTarget)
        }
    }
}
