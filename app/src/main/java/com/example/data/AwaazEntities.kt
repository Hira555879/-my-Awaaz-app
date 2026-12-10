package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PostAudience(
  val label: String,
  val shortLabel: String,
  val description: String,
) {
  PUBLIC("Public (Everyone)", "Public", "Visible to all AWAAZ members"),
  PRIVATE("Private (Only Me)", "Private", "Visible only to you"),
  VERIFIED_CAMPUS("Campus Members", "Campus", "Visible to signed-in campus members"),
}

enum class FeatureType(
  val label: String,
  val badge: String,
) {
  COMMUNITY("Community", "Community"),
  LOST_FOUND("Lost & Found", "Lost & Found"),
  NOTES("Study Notes", "Study Notes"),
  FUNDRAISING("Foundation", "Foundation"),
  HELP("Any Other Help", "Help"),
  THANK_YOU("Thank You All", "Thank You"),
  STORY("Impact Story", "Admin Story"),
}

enum class IssueCategory(
  val label: String,
  val summary: String,
) {
  NONE("General Discussion", "Open campus update or gratitude"),
  MENTAL_HEALTH_ANXIETY("Anxiety & Stress", "Overwhelm, stress, panic, or emotional support"),
  ACADEMIC_STRESS("Study & Exams", "Study techniques, deadlines, or lecture notes"),
  FINANCIAL_AID("Foundation & Aid", "Tuition support, meal help, or bursary grants"),
  LOST_FOUND("Lost & Found Item", "Missing ID cards, laptops, books, or keys"),
  CAMPUS_SAFETY("Urgent Safety & Respect", "Harassment, unsafe areas, or immediate escort"),
  HEALTH_MEDICAL("Health & Medical Care", "Clinic guidance, hydration, or care support"),
}

enum class HelpActionType {
  OPEN_BREATHING,
  OPEN_ANXIETY_MODE,
  OPEN_URGENT_ADMIN,
  OPEN_SHOP_PHARMACY,
  CREATE_HELP_POST,
  VIEW_SUPPORT_GUIDE,
}

data class HelpOption(
  val title: String,
  val subtitle: String,
  val actionLabel: String,
  val actionType: HelpActionType,
)

object IssueHelpCatalog {
  fun optionsFor(category: IssueCategory): List<HelpOption> = when (category) {
    IssueCategory.MENTAL_HEALTH_ANXIETY -> listOf(
      HelpOption(
        title = "1-Minute Guided Breathing",
        subtitle = "Slow inhale-hold-exhale cadence to steady your heart rate.",
        actionLabel = "Start 1-Min Calm",
        actionType = HelpActionType.OPEN_BREATHING,
      ),
      HelpOption(
        title = "Send Urgent Message to Admin",
        subtitle = "Need immediate support? Notify an admin (ID can stay hidden).",
        actionLabel = "Message Admin",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
    )
    IssueCategory.ACADEMIC_STRESS -> listOf(
      HelpOption(
        title = "Request or Share Study Notes",
        subtitle = "Exchange lecture summaries and past-paper guides in Study Notes.",
        actionLabel = "Post Note Request",
        actionType = HelpActionType.CREATE_HELP_POST,
      ),
      HelpOption(
        title = "1-Minute Study Reset",
        subtitle = "Pause for 60 seconds of breathing before your next study block.",
        actionLabel = "1-Min Reset",
        actionType = HelpActionType.OPEN_BREATHING,
      ),
    )
    IssueCategory.FINANCIAL_AID -> listOf(
      HelpOption(
        title = "AWAAZ Foundation Aid Desk",
        subtitle = "Request confidential fee or textbook assistance (hidden ID option supported).",
        actionLabel = "Message Admin",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
      HelpOption(
        title = "Community Aid Request",
        subtitle = "Share verified student support needs in Foundation.",
        actionLabel = "Create Aid Post",
        actionType = HelpActionType.CREATE_HELP_POST,
      ),
    )
    IssueCategory.LOST_FOUND -> listOf(
      HelpOption(
        title = "Campus Lost & Found Desk",
        subtitle = "Check Student Affairs Security Desk near Main Gate Plaza.",
        actionLabel = "Desk Info",
        actionType = HelpActionType.VIEW_SUPPORT_GUIDE,
      ),
      HelpOption(
        title = "Report Lost or Found Item",
        subtitle = "Include building, time, and safe drop-off contact.",
        actionLabel = "Post Item",
        actionType = HelpActionType.CREATE_HELP_POST,
      ),
    )
    IssueCategory.CAMPUS_SAFETY -> listOf(
      HelpOption(
        title = "Urgent Admin Safety Alert",
        subtitle = "Send an immediate safety message directly to campus admins.",
        actionLabel = "Urgent Help",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
      HelpOption(
        title = "Calm Grounding Steps",
        subtitle = "Open step-by-step anxiety grounding while support responds.",
        actionLabel = "Open Steps",
        actionType = HelpActionType.OPEN_ANXIETY_MODE,
      ),
    )
    IssueCategory.HEALTH_MEDICAL -> listOf(
      HelpOption(
        title = "Order Hydration & Care Essentials",
        subtitle = "Order water, snacks, or wellness kits for pickup or campus delivery.",
        actionLabel = "Open Shop",
        actionType = HelpActionType.OPEN_SHOP_PHARMACY,
      ),
      HelpOption(
        title = "Message Campus Admin Support",
        subtitle = "Get fast assistance from an admin if you feel unwell on campus.",
        actionLabel = "Urgent Help",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
    )
    IssueCategory.NONE -> listOf(
      HelpOption(
        title = "Peer & Admin Support",
        subtitle = "Ask the community or reach an admin directly anytime.",
        actionLabel = "Message Admin",
        actionType = HelpActionType.OPEN_URGENT_ADMIN,
      ),
    )
  }
}

enum class HomeSupportFocus(val title: String, val subtitle: String) {
  ANXIETY("Anxiety", "Calm panic & racing thoughts"),
  STRESS("Stress", "Release pressure & overwhelm"),
  STUDY("Study", "Focused learning & exam techniques"),
  FAMILY("Family", "Balance & healthy conversations"),
}

data class GuidanceStepItem(
  val title: String,
  val detail: String,
)

object HomeGuidanceCatalog {
  val anxietySteps = listOf(
    GuidanceStepItem(
      title = "1. Drop your shoulders & unclench your jaw",
      detail = "Sit back with both feet flat on the floor and rest your hands softly in your lap.",
    ),
    GuidanceStepItem(
      title = "2. Slow 4-4-6 breathing reset",
      detail = "Inhale softly for 4 seconds, hold for 4 seconds, and exhale slowly for 6 seconds.",
    ),
    GuidanceStepItem(
      title = "3. 5-4-3-2-1 sensory grounding",
      detail = "Name 5 things you see, 4 you can touch, 3 sounds around you, 2 scents, and 1 steady thought.",
    ),
    GuidanceStepItem(
      title = "4. Ask quietly for reassurance",
      detail = "Message an admin with your ID hidden anytime if panic or anxious thoughts feel heavy.",
    ),
  )

  val stressSteps = listOf(
    GuidanceStepItem(
      title = "1. Brain-dump everything onto one list",
      detail = "Write down every task worrying you so your mind stops trying to hold it all at once.",
    ),
    GuidanceStepItem(
      title = "2. Pick only the single next 10-minute action",
      detail = "Ignore the whole mountain for now and complete just one small, clear step.",
    ),
    GuidanceStepItem(
      title = "3. Step away from screens & hydrate",
      detail = "Drink a full glass of water, stretch your neck and back, and look away from screens for 3 minutes.",
    ),
    GuidanceStepItem(
      title = "4. Protect tonight's rest window",
      detail = "Set a stop time for studying and talk with peers or an admin if your workload feels unmanageable.",
    ),
  )

  val studyTechniques = listOf(
    GuidanceStepItem(
      title = "Pomodoro 25 / 5 Focus Cycles",
      detail = "Study with full focus for 25 minutes, then take a 5-minute away-from-screen break.",
    ),
    GuidanceStepItem(
      title = "Active Recall Over Re-Reading",
      detail = "Close your notes after each section and write or speak 3 key ideas from memory.",
    ),
    GuidanceStepItem(
      title = "Feynman Explain-Simply Method",
      detail = "Explain a difficult concept in plain words as if teaching a classmate.",
    ),
    GuidanceStepItem(
      title = "Spaced Repetition Review",
      detail = "Revisit new material after 1 day, 3 days, and 7 days instead of cramming overnight.",
    ),
  )

  val familyGuidance = listOf(
    GuidanceStepItem(
      title = "Calm Check-In Timing",
      detail = "Pick a quiet 15-minute window to call or talk with family when neither side is rushed.",
    ),
    GuidanceStepItem(
      title = "Gentle Boundary Phrasing",
      detail = "Try: 'I care about talking with you — my exams are heavy right now, can we catch up at 8 PM?'",
    ),
    GuidanceStepItem(
      title = "Share Needs Clearly",
      detail = "State whether you want practical advice or simply someone to listen for a few minutes.",
    ),
    GuidanceStepItem(
      title = "Need Confidential Support?",
      detail = "Reach out in Any Other Help or send an urgent message to Admin with your identity hidden.",
    ),
  )
}

enum class ShopCategory(val label: String) {
  ALL("All Shops"),
  FOOD("Food & Cafe"),
  BOOKS("Study & Print"),
  HEALTH("Care & Daily"),
}

enum class OrderFulfillmentType(val label: String, val shortLabel: String) {
  PICKUP("Pick Up at Shop", "Shop Pickup"),
  DELIVERY("Shop Delivers to You", "Deliver to Me"),
}

data class ShopMenuItem(
  val id: String,
  val shopId: String,
  val name: String,
  val description: String,
  val priceLabel: String,
  val priceAmount: Double,
  val imageKey: String,
  val badge: String = "",
)

data class CampusShop(
  val id: String,
  val name: String,
  val category: ShopCategory,
  val locationLabel: String,
  val pickupCounterNote: String,
  val distanceMeters: Int,
  val bearingDegrees: Int,
  val bearingLabel: String,
  val pickupMinutes: Int,
  val deliveryMinutes: Int,
  val mapX: Float,
  val mapY: Float,
  val items: List<ShopMenuItem>,
)

object CampusShopCatalog {
  val radiusOptionsMeters = listOf(350, 600, 1000)

  val shops: List<CampusShop> = listOf(
    CampusShop(
      id = "shop_chai_corner",
      name = "South Gate Samosa & Chai",
      category = ShopCategory.FOOD,
      locationLabel = "South Gate Walkway",
      pickupCounterNote = "Counter 1 · Beside South Gate Bookstall",
      distanceMeters = 180,
      bearingDegrees = 215,
      bearingLabel = "215° SW",
      pickupMinutes = 5,
      deliveryMinutes = 11,
      mapX = 0.28f,
      mapY = 0.72f,
      items = listOf(
        ShopMenuItem("item_samosa_plate", "shop_chai_corner", "Crispy Samosa & Chai Combo", "Hot spiced samosas with warm cardamom tea", "OMR 0.750", 0.75, "drawable:img_food_samosa", "Popular"),
        ShopMenuItem("item_shawarma_wrap", "shop_chai_corner", "Grilled Chicken Shawarma", "Toasted wrap with garlic sauce & pickles", "OMR 1.150", 1.15, "drawable:img_food_shawarma"),
        ShopMenuItem("item_classic_burger", "shop_chai_corner", "Crispy Campus Burger", "Fresh grilled patty on toasted brioche bun", "OMR 1.400", 1.40, "drawable:img_food_burger"),
      ),
    ),
    CampusShop(
      id = "shop_juice_bar",
      name = "North Gate Juice & Fruit Bar",
      category = ShopCategory.FOOD,
      locationLabel = "North Plaza Steps",
      pickupCounterNote = "Window 2 · North Plaza Steps",
      distanceMeters = 240,
      bearingDegrees = 28,
      bearingLabel = "28° NE",
      pickupMinutes = 4,
      deliveryMinutes = 10,
      mapX = 0.64f,
      mapY = 0.24f,
      items = listOf(
        ShopMenuItem("item_mango_smoothie", "shop_juice_bar", "Fresh Mango Mint Smoothie", "Chilled fresh mango blended with mint & lime", "OMR 0.950", 0.95, "drawable:img_help_assistance", "Fresh"),
        ShopMenuItem("item_fruit_cup", "shop_juice_bar", "Mixed Seasonal Fruit Cup", "Freshly cut watermelon, pineapple, kiwi & berries", "OMR 1.100", 1.10, "drawable:img_help_assistance"),
      ),
    ),
    CampusShop(
      id = "shop_book_stationery",
      name = "Oasis Study & Print Hub",
      category = ShopCategory.BOOKS,
      locationLabel = "East Academic Road",
      pickupCounterNote = "Express Print Desk · East Gate",
      distanceMeters = 260,
      bearingDegrees = 78,
      bearingLabel = "78° ENE",
      pickupMinutes = 5,
      deliveryMinutes = 12,
      mapX = 0.76f,
      mapY = 0.42f,
      items = listOf(
        ShopMenuItem("item_lab_pack", "shop_book_stationery", "A4 Spiral Notebook Pack (3x)", "160-page ruled notebooks for lectures", "OMR 1.650", 1.65, "drawable:img_notes_exchange", "Study Pack"),
        ShopMenuItem("item_usb_print", "shop_book_stationery", "20-Page Notes Print & Bind", "Spiral-bound lecture handout print", "OMR 1.000", 1.00, "drawable:img_notes_exchange"),
        ShopMenuItem("item_pen_highlighters", "shop_book_stationery", "Gel Pens & Highlighter Set", "4 smooth ink pens + 3 pastel highlighters", "OMR 0.900", 0.90, "drawable:img_notes_exchange"),
      ),
    ),
    CampusShop(
      id = "shop_bakery_cafe",
      name = "Al-Aman Bakery & Coffee",
      category = ShopCategory.FOOD,
      locationLabel = "West Courtyard Lane",
      pickupCounterNote = "Bakery Counter · West Courtyard",
      distanceMeters = 330,
      bearingDegrees = 302,
      bearingLabel = "302° NW",
      pickupMinutes = 6,
      deliveryMinutes = 13,
      mapX = 0.22f,
      mapY = 0.30f,
      items = listOf(
        ShopMenuItem("item_karak_latte", "shop_bakery_cafe", "Cardamom Karak Coffee Cup", "Fresh brewed espresso with spiced evaporated milk", "OMR 0.650", 0.65, "drawable:img_food_samosa"),
        ShopMenuItem("item_zaatar_croissant", "shop_bakery_cafe", "Warm Zaatar Cheese Croissant", "Flaky oven-baked pastry with thyme & cheese", "OMR 0.850", 0.85, "drawable:img_food_shawarma"),
        ShopMenuItem("item_club_sandwich", "shop_bakery_cafe", "Wholemeal Club Sandwich", "Grilled chicken, lettuce & tomato toasted triple-decker", "OMR 1.350", 1.35, "drawable:img_food_burger"),
      ),
    ),
    CampusShop(
      id = "shop_care_pharmacy",
      name = "Campus Care Pharmacy & Mart",
      category = ShopCategory.HEALTH,
      locationLabel = "North Avenue Clinic Side",
      pickupCounterNote = "Care Counter · North Avenue",
      distanceMeters = 410,
      bearingDegrees = 342,
      bearingLabel = "342° NNW",
      pickupMinutes = 6,
      deliveryMinutes = 15,
      mapX = 0.42f,
      mapY = 0.16f,
      items = listOf(
        ShopMenuItem("item_hydration", "shop_care_pharmacy", "Electrolyte Hydration & Water Kit", "Chilled mineral water & hydration sachets", "OMR 1.100", 1.10, "drawable:img_help_assistance", "Wellness"),
        ShopMenuItem("item_calm_tea", "shop_care_pharmacy", "Chamomile Calm Tea Box", "20 caffeine-free soothing herbal tea bags", "OMR 1.550", 1.55, "drawable:img_help_assistance"),
        ShopMenuItem("item_care_kit", "shop_care_pharmacy", "Pocket First-Aid & Plaster Kit", "Antiseptic wipes, bandages & cooling patch", "OMR 1.750", 1.75, "drawable:img_help_assistance"),
      ),
    ),
    CampusShop(
      id = "shop_fresh_kitchen",
      name = "Main Boulevard Kitchen",
      category = ShopCategory.FOOD,
      locationLabel = "Main Boulevard Arcade",
      pickupCounterNote = "Pickup Window B · Main Boulevard",
      distanceMeters = 520,
      bearingDegrees = 128,
      bearingLabel = "128° SE",
      pickupMinutes = 9,
      deliveryMinutes = 17,
      mapX = 0.80f,
      mapY = 0.70f,
      items = listOf(
        ShopMenuItem("item_biryani_bowl", "shop_fresh_kitchen", "Spiced Chicken Biryani Bowl", "Fragrant saffron basmati rice with raita", "OMR 1.850", 1.85, "drawable:img_food_biryani", "Student Meal"),
        ShopMenuItem("item_margherita_pizza", "shop_fresh_kitchen", "Stone-Baked Cheese Pizza", "Fresh mozzarella & herb tomato slice box", "OMR 1.950", 1.95, "drawable:img_food_pizza"),
      ),
    ),
    CampusShop(
      id = "shop_tech_stall",
      name = "Campus Tech & Chargers Stall",
      category = ShopCategory.BOOKS,
      locationLabel = "South Engineering Gate",
      pickupCounterNote = "Tech Desk · Engineering Gate",
      distanceMeters = 590,
      bearingDegrees = 165,
      bearingLabel = "165° SSE",
      pickupMinutes = 8,
      deliveryMinutes = 18,
      mapX = 0.56f,
      mapY = 0.84f,
      items = listOf(
        ShopMenuItem("item_usbc_cable", "shop_tech_stall", "Braided USB-C Fast Cable (1.5m)", "60W quick-charge data & laptop cable", "OMR 2.200", 2.20, "drawable:img_notes_exchange"),
        ShopMenuItem("item_earphones", "shop_tech_stall", "Wired Study Earphones", "Clear mic for lectures & quiet study focus", "OMR 2.500", 2.50, "drawable:img_notes_exchange"),
      ),
    ),
    CampusShop(
      id = "shop_greenleaf_snacks",
      name = "Greenleaf Bowls & Wraps",
      category = ShopCategory.HEALTH,
      locationLabel = "West Hostel Road",
      pickupCounterNote = "Takeaway Counter · West Hostel Road",
      distanceMeters = 780,
      bearingDegrees = 258,
      bearingLabel = "258° WSW",
      pickupMinutes = 10,
      deliveryMinutes = 20,
      mapX = 0.14f,
      mapY = 0.56f,
      items = listOf(
        ShopMenuItem("item_falafel_wrap", "shop_greenleaf_snacks", "Warm Falafel & Tahini Wrap", "Crispy chickpea falafel with fresh salad", "OMR 1.250", 1.25, "drawable:img_food_shawarma"),
        ShopMenuItem("item_yogurt_bowl", "shop_greenleaf_snacks", "Greek Yogurt & Almond Cup", "Honey granola bowl for study energy", "OMR 1.450", 1.45, "drawable:img_help_assistance"),
      ),
    ),
  )

  fun shopsWithinRadius(radiusMeters: Int): List<CampusShop> =
    shops.filter { it.distanceMeters <= radiusMeters }

  fun formatDistance(meters: Int): String =
    if (meters >= 1000) String.format("%.1f km", meters / 1000.0) else "${meters}m"
}

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
  @PrimaryKey val uid: String,
  val displayName: String,
  val email: String,
  val authProvider: String = "EMAIL", // EMAIL or GOOGLE
  val age: Int? = null,
  val showAge: Boolean = false,
  val department: String = "Campus Student",
  val defaultAudience: String = PostAudience.PUBLIC.name,
  val isProfilePrivate: Boolean = false,
  val hideIdentityOnHelp: Boolean = false,
  val isOnline: Boolean = true,
  val isAvailableToHelp: Boolean = false,
  val isAdmin: Boolean = false,
  val isBlockedByAdmin: Boolean = false,
  val welcomeVoiceMuted: Boolean = false,
  val clickSoundEnabled: Boolean = true,
  val breathingSessionsDone: Int = 0,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "awaaz_posts")
data class AwaazPostEntity(
  @PrimaryKey val id: String,
  val authorUid: String,
  val authorName: String,
  val authorAge: Int? = null,
  val isIdentityHidden: Boolean = false,
  val isAdminImpactStory: Boolean = false,
  val featureType: String = FeatureType.COMMUNITY.name,
  val issueCategory: String = IssueCategory.NONE.name,
  val title: String,
  val body: String,
  val imageUri: String? = null,
  val audience: String = PostAudience.PUBLIC.name,
  val allowComments: Boolean = true,
  val likesCount: Int = 0,
  val locationLabel: String = "",
  val contactInfo: String = "",
  val targetAmount: String = "",
  val raisedAmount: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "post_likes",
  primaryKeys = ["postId", "userUid"],
)
data class PostLikeEntity(
  val postId: String,
  val userUid: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "post_bookmarks",
  primaryKeys = ["postId", "userUid"],
)
data class PostBookmarkEntity(
  val postId: String,
  val userUid: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "post_comments")
data class PostCommentEntity(
  @PrimaryKey val id: String,
  val postId: String,
  val authorUid: String,
  val authorName: String,
  val text: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "blocked_users",
  primaryKeys = ["blockerUid", "blockedUid"],
)
data class BlockedUserEntity(
  val blockerUid: String,
  val blockedUid: String,
  val blockedName: String,
  val reason: String = "Blocked for community safety",
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "urgent_messages")
data class UrgentMessageEntity(
  @PrimaryKey val id: String,
  val senderUid: String,
  val senderName: String,
  val isIdentityHidden: Boolean = false,
  val urgencyType: String = "Immediate Help",
  val messageText: String,
  val status: String = "PENDING", // PENDING or ACKNOWLEDGED
  val adminReply: String = "",
  val acknowledgedBy: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
  val acknowledgedAtMillis: Long? = null,
)

@Entity(tableName = "daily_reminders")
data class DailyReminderEntity(
  @PrimaryKey val id: String,
  val userUid: String,
  val title: String,
  val message: String,
  val hour: Int,
  val minute: Int,
  val isEnabled: Boolean = true,
  val lastCompletedDate: String = "",
)

@Entity(tableName = "shop_orders")
data class ShopOrderEntity(
  @PrimaryKey val id: String,
  val userUid: String,
  val shopId: String,
  val shopName: String,
  val itemsSummary: String,
  val totalLabel: String,
  val fulfillmentType: String = OrderFulfillmentType.DELIVERY.name,
  val deliveryLocation: String,
  val estimatedMinutes: Int,
  val status: String = "Confirmed",
  val createdAtMillis: Long = System.currentTimeMillis(),
)
