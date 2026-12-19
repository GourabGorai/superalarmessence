package com.outstanding.essencesuperalarm.data.model

import kotlin.random.Random

enum class MissionType(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val isLocked: Boolean = false
) {
    NONE("none", "None", "Dismiss alarm normally without any task", "Default"),
    MATH("math", "Math", "Solve math equations to turn off the alarm", "Popular"),
    OBJECT_SCAN("object_scan", "Object Scan", "Take a picture of a target object to dismiss", "Popular"),
    PUSH_UP("push_up", "Push-Up", "Perform push-ups using proximity sensor", "Popular"),
    TYPING("typing", "Typing", "Type out motivational quotes or sentences", "Focus"),
    MEMORY("memory", "Memory", "Match all memory card pairs", "Focus"),
    TRIVIA("trivia", "Trivia Quiz", "Answer trivia questions correctly", "Focus"),
    SHAKE("shake", "Shake", "Shake your phone vigorously a set number of times", "Movement"),
    STEP("step", "Step", "Walk steps to deactivate the alarm", "Movement"),
    QR_SCAN("qr_scan", "QR/Barcode Scan", "Scan a registered barcode or QR code", "Movement")
}

data class MissionConfig(
    val type: MissionType = MissionType.NONE,
    val difficulty: String = "Medium", // Easy, Medium, Hard
    val targetCount: Int = 3,         // e.g., 3 math problems, 15 shakes, 5 pushups
    val targetObject: String = "Coffee", // legacy primary Object Scan target (kept for backward compatibility)
    val targetObjects: List<String>? = null, // selected Object Scan targets (nullable for older Gson JSON)
    val saveScannedPhotoToGallery: Boolean = false, // save object scan photo to gallery
    val customText: String = ""       // optional custom qr code or text
) {
    fun getResolvedTargetObjects(): List<String> {
        val normalized = targetObjects
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.distinctBy { it.lowercase() }
            .orEmpty()
        if (normalized.isNotEmpty()) return normalized

        val fallback = targetObject.trim()
        return if (fallback.isNotEmpty()) listOf(fallback) else listOf("Coffee")
    }

    fun pickRandomTargetObject(random: Random = Random.Default): String {
        val pool = getResolvedTargetObjects()
        return pool[random.nextInt(pool.size)]
    }

    fun getSummaryText(): String {
        return when (type) {
            MissionType.NONE -> "No Mission"
            MissionType.MATH -> "Math • $targetCount problems ($difficulty)"
            MissionType.OBJECT_SCAN -> {
                val objects = getResolvedTargetObjects()
                val base = when (objects.size) {
                    1 -> "Object Scan • ${objects.first()}"
                    2 -> "Object Scan • ${objects[0]}, ${objects[1]} (Random)"
                    else -> "Object Scan • ${objects.size} objects (Random)"
                }
                if (saveScannedPhotoToGallery) "$base (Save Photo)" else base
            }
            MissionType.PUSH_UP -> "Push-Up • $targetCount reps"
            MissionType.TYPING -> "Typing • $difficulty"
            MissionType.MEMORY -> "Memory • $difficulty"
            MissionType.TRIVIA -> "Trivia Quiz • $targetCount questions"
            MissionType.SHAKE -> "Shake • $targetCount times"
            MissionType.STEP -> "Step • ${targetCount * 10} steps"
            MissionType.QR_SCAN -> "QR/Barcode Scan"
        }
    }
}

data class ScanObjectItem(
    val id: String,
    val name: String,
    val emoji: String,
    val iconDescription: String
)

object ScanObjectDefaults {
    val objects = listOf(
        ScanObjectItem("bag", "Bag", "👜", "Handbag or backpack"),
        ScanObjectItem("bathroom", "Bathroom", "🛁", "Bathtub or sink"),
        ScanObjectItem("bicycle", "Bicycle", "🚲", "Bicycle or helmet"),
        ScanObjectItem("car", "Car", "🚗", "Car or vehicle"),
        ScanObjectItem("cat", "Cat", "🐱", "Cat or pet item"),
        ScanObjectItem("chair", "Chair", "🪑", "Chair or stool"),
        ScanObjectItem("coffee", "Coffee", "☕", "Coffee cup or mug"),
        ScanObjectItem("laptop", "Laptop", "💻", "Laptop or computer keyboard"),
        ScanObjectItem("couch", "Couch", "🛋️", "Couch or sofa"),
        ScanObjectItem("cup", "Cup", "🥛", "Drinking glass or cup"),
        ScanObjectItem("dog", "Dog", "🐶", "Dog or pet item"),
        ScanObjectItem("flower", "Flower", "🌹", "Flower or plant"),
        ScanObjectItem("kitchen", "Kitchen", "🍳", "Kitchen stove or fridge"),
        ScanObjectItem("newspaper", "Newspaper", "📰", "Newspaper or book"),
        ScanObjectItem("piano", "Piano", "🎹", "Piano or musical instrument"),
        ScanObjectItem("plant", "Plant", "🪴", "Potted plant"),
        ScanObjectItem("shoe", "Shoe", "👟", "Sneaker or shoe"),
        ScanObjectItem("sink", "Sink", "🚰", "Water sink or faucet"),
        ScanObjectItem("stairs", "Stairs", "🪜", "Staircase or steps"),
        ScanObjectItem("tv", "TV", "📺", "Television screen"),
        ScanObjectItem("bear", "Teddy Bear", "🧸", "Teddy bear or toy")
    )
}
