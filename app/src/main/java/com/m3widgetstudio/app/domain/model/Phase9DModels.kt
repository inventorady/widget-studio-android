package com.m3widgetstudio.app.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

enum class WidgetDesignStyle(val label: String, val subtitle: String) {
    MATERIAL_YOU("Material You", "Dynamic tonal Android surface & elevation"),
    GLASSMORPHISM("Glassmorphism", "Translucent frosted glass & specular edge rim"),
    NEUMORPHISM("Neumorphism", "Soft embossed dual-shadow sculptural relief"),
    MINIMAL("Minimal", "Clean ultra-flat typography with hairline frame"),
    NEON("Neon", "Dark chassis with luminous neon outer glow"),
    GRADIENT("Gradient", "Rich multi-stop custom color transition"),
    THREE_D("3D", "Layered bevel depth, shadow & perspective"),
    LIQUID("Liquid", "Fluid wavy organic highlight shimmer"),
    RETRO("Retro", "Classic pixel/CRT scan bezel & nostalgic contrast"),
    CYBERPUNK("Cyberpunk", "High-tech charcoal HUD with cyan/magenta edge"),
    AMOLED("AMOLED", "True #000000 pitch-black pixel-saving surface"),
    LUXURY("Luxury", "Obsidian matte chassis with metallic gold rim"),
    NATURE("Nature", "Organic botanical warmth & natural accent contours"),
    HOLOGRAPHIC("Holographic", "Iridescent prismatic color-shifting surface")
}

enum class WidgetAnimationStyle(val label: String) {
    NONE("None"),
    ROTATE_360("360° Rotation"),
    CARD_FLIP_3D("3D Flip"),
    HORIZONTAL_SPIN("Card Rotation"),
    VERTICAL_FLIP("Vertical Flip"),
    CIRCULAR_PROGRESS("Circular Progress"),
    EXPAND_COLLAPSE("Scale & Bounce"),
    FADE_BREATHE("Smooth Fade"),
    SLIDE_TRANSITION("Slide Transition"),
    PULSE_GLOW("Pulse & Glow"),
    SUBTLE_FLOAT("Floating Motion"),
    LIQUID_WAVE("Liquid Movement"),
    SHAPE_MORPH("Morphing Shapes"),
    GRADIENT_SHIFT("Gradient Transition"),
    PARTICLE_SPARK("Particle Spark"),
    PARALLAX_TILT("Parallax Tilt"),
    NUMBER_TICK("Animated Numbers")
}

enum class WidgetAnimationDirection(val label: String) {
    CLOCKWISE("Clockwise"),
    COUNTER_CLOCKWISE("Counter-Clockwise")
}

enum class WidgetAnimationTrigger(val label: String) {
    AUTOMATIC("Automatic Loop"),
    ON_TAP("Trigger on Tap"),
    WHILE_CHARGING("While Charging")
}

data class ColorPalettePreset(
    val id: String,
    val name: String,
    val bgHex: String,
    val primaryHex: String,
    val secondaryHex: String,
    val accentHex: String,
    val textHex: String,
    val iconHex: String,
    val borderHex: String,
    val glowHex: String,
    val gradStartHex: String,
    val gradMidHex: String,
    val gradEndHex: String
)

object PremiumColorPalettes {
    val all: List<ColorPalettePreset> = listOf(
        ColorPalettePreset("purple_galaxy", "Purple Galaxy", "#160B2E", "#A855F7", "#EC4899", "#C084FC", "#F5F3FF", "#DDD6FE", "#A855F7", "#A855F7", "#2E1065", "#6B21A8", "#831843"),
        ColorPalettePreset("electric_blue", "Electric Blue", "#091A3A", "#2563EB", "#38BDF8", "#60A5FA", "#EFF6FF", "#93C5FD", "#3B82F6", "#38BDF8", "#0F172A", "#1D4ED8", "#0284C7"),
        ColorPalettePreset("cyber_neon", "Cyber Neon", "#080A10", "#00F5D4", "#F72585", "#00F5D4", "#F8FAFC", "#00F5D4", "#F72585", "#00F5D4", "#090A10", "#1E1B4B", "#4C0519"),
        ColorPalettePreset("sunset_orange", "Sunset Orange", "#2B130D", "#F97316", "#F43F5E", "#FBBF24", "#FFF7ED", "#FDBA74", "#F97316", "#FB923C", "#431407", "#9A3412", "#881337"),
        ColorPalettePreset("ocean_blue", "Ocean Blue", "#0C1F2E", "#0284C7", "#2DD4BF", "#7DD3FC", "#ECFEFF", "#5EEAD4", "#0EA5E9", "#2DD4BF", "#082F49", "#0E7490", "#115E59"),
        ColorPalettePreset("emerald_green", "Emerald Green", "#0B2419", "#10B981", "#34D399", "#6EE7B7", "#ECFDF5", "#34D399", "#10B981", "#34D399", "#022C22", "#065F46", "#047857"),
        ColorPalettePreset("rose_gold", "Rose Gold", "#26181A", "#E11D48", "#F4A261", "#F9BEC7", "#FFF1F2", "#FDBA74", "#F4A261", "#FDA4AF", "#26181A", "#4C1D24", "#7C2D12"),
        ColorPalettePreset("midnight_black", "Midnight Black", "#000000", "#CBD5E1", "#64748B", "#F8FAFC", "#FFFFFF", "#CBD5E1", "#334155", "#94A3B8", "#000000", "#0F172A", "#1E293B"),
        ColorPalettePreset("arctic_ice", "Arctic Ice", "#EAF4FF", "#0284C7", "#38BDF8", "#0369A1", "#0F172A", "#0284C7", "#7DD3FC", "#38BDF8", "#F0F9FF", "#E0F2FE", "#BAE6FD"),
        ColorPalettePreset("lavender_dream", "Lavender Dream", "#241C3B", "#C084FC", "#F0ABFC", "#DDD6FE", "#FAF5FF", "#E9D5FF", "#C084FC", "#D8B4FE", "#1E1B4B", "#4C1D95", "#701A75"),
        ColorPalettePreset("cherry_red", "Cherry Red", "#260A10", "#EF4444", "#FB7185", "#FCA5A5", "#FEF2F2", "#FDA4AF", "#EF4444", "#F43F5E", "#450A0A", "#7F1D1D", "#881337"),
        ColorPalettePreset("golden_luxury", "Golden Luxury", "#14110B", "#F59E0B", "#FDE68A", "#FBBF24", "#FEFCE8", "#FCD34D", "#D97706", "#F59E0B", "#14110B", "#29200F", "#422006"),
        ColorPalettePreset("pastel_dreams", "Pastel Dreams", "#FDF2F8", "#A78BFA", "#F472B6", "#7C3AED", "#312E81", "#8B5CF6", "#DDD6FE", "#C4B5FD", "#FDF2F8", "#F5F3FF", "#ECFEFF"),
        ColorPalettePreset("rainbow_spectrum", "Rainbow Spectrum", "#161224", "#FF595E", "#FFCA3A", "#8AC926", "#FFFFFF", "#38BDF8", "#FF595E", "#A855F7", "#9D174D", "#1D4ED8", "#047857")
    )

    fun byId(id: String): ColorPalettePreset? = all.firstOrNull { it.id == id }
}

data class CustomColorTheme(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val backgroundColorHex: String,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val accentColorHex: String,
    val textColorHex: String,
    val iconColorHex: String,
    val borderColorHex: String,
    val gradientStartHex: String,
    val gradientMidHex: String,
    val gradientEndHex: String,
    val glowColorHex: String,
    val opacity: Float = 0.94f,
    val shadowIntensity: Float = 0.35f,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun applyTo(config: WidgetConfig): WidgetConfig = config.copy(
        useMaterialYouDynamic = false,
        backgroundColorHex = backgroundColorHex,
        primaryColorHex = primaryColorHex,
        secondaryColorHex = secondaryColorHex,
        accentColorHex = accentColorHex,
        textColorHex = textColorHex,
        iconColorHex = iconColorHex,
        borderColorHex = borderColorHex,
        gradientStartHex = gradientStartHex,
        gradientMidHex = gradientMidHex,
        gradientEndHex = gradientEndHex,
        glowColorHex = glowColorHex,
        opacity = opacity,
        shadowIntensity = shadowIntensity,
        updatedAt = System.currentTimeMillis()
    )
}

data class WorldClockEntry(
    val zoneId: String,
    val cityLabel: String,
    val formattedTime: String,
    val dayOffsetLabel: String
)

object WorldClockCatalog {
    val presets: List<Pair<String, String>> = listOf(
        "America/New_York" to "New York",
        "Europe/London" to "London",
        "Asia/Tokyo" to "Tokyo",
        "Asia/Kolkata" to "Bengaluru",
        "Europe/Paris" to "Paris",
        "Australia/Sydney" to "Sydney",
        "America/Los_Angeles" to "San Francisco",
        "Asia/Dubai" to "Dubai"
    )

    fun parseZones(csv: String): List<String> = csv
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(4)
        .ifEmpty { listOf("America/New_York", "Europe/London", "Asia/Tokyo") }

    fun evaluateZones(
        csv: String,
        use24Hour: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): List<WorldClockEntry> {
        val pattern = if (use24Hour) "HH:mm" else "hh:mm a"
        return parseZones(csv).map { zId ->
            val tz = TimeZone.getTimeZone(zId)
            val fmt = SimpleDateFormat(pattern, Locale.getDefault()).apply { timeZone = tz }
            val df = SimpleDateFormat("EEE", Locale.getDefault()).apply { timeZone = tz }
            val city = presets.firstOrNull { it.first == zId }?.second
                ?: zId.substringAfterLast('/').replace('_', ' ')
            WorldClockEntry(
                zoneId = zId,
                cityLabel = city,
                formattedTime = fmt.format(Date(nowMillis)),
                dayOffsetLabel = df.format(Date(nowMillis))
            )
        }
    }
}
