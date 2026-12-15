package com.m3widgetstudio.app.domain.model

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

/**
 * Phase 9E: 20 Visually Distinct Search Bar Designs.
 * Each design defines structural layout properties, typography cues, icon chrome,
 * divider/tray treatments, and default palette accents.
 */
enum class SearchDesignPreset(
    val displayName: String,
    val subtitle: String,
    val defaultShape: SearchShapeOption,
    val defaultCornerDp: Float,
    val defaultHeightDp: Int,
    val showShortcutsTrayByDefault: Boolean,
    val hasInnerDivider: Boolean,
    val hasElevatedShadowLip: Boolean,
    val isGlassEffect: Boolean,
    val isHolographicEffect: Boolean,
    val isMultiColorRing: Boolean,
    val defaultPlaceholder: String,
    val defaultBgHex: String,
    val defaultGradStartHex: String,
    val defaultGradEndHex: String,
    val defaultTextHex: String,
    val defaultAccentHex: String,
    val defaultBorderHex: String,
    val defaultGlowHex: String,
    val defaultBorderDp: Float,
    val defaultTransparency: Float,
    val defaultAnim: SearchAnimationEffect
) {
    CLASSIC_G(
        displayName = "Classic Google-Style",
        subtitle = "Crisp pill, tri-tone G badge, voice & lens right dock",
        defaultShape = SearchShapeOption.PILL,
        defaultCornerDp = 32f,
        defaultHeightDp = 56,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Search…",
        defaultBgHex = "#FFFFFF",
        defaultGradStartHex = "",
        defaultGradEndHex = "",
        defaultTextHex = "#3C4043",
        defaultAccentHex = "#4285F4",
        defaultBorderHex = "#E0E3E7",
        defaultGlowHex = "#4285F4",
        defaultBorderDp = 1f,
        defaultTransparency = 0.98f,
        defaultAnim = SearchAnimationEffect.FOCUS_TRANSITION
    ),
    MATERIAL_YOU(
        displayName = "Material You Search",
        subtitle = "Expressive tonal container pill with filled badge orb",
        defaultShape = SearchShapeOption.PILL,
        defaultCornerDp = 32f,
        defaultHeightDp = 58,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Search apps & web",
        defaultBgHex = "#2B2440",
        defaultGradStartHex = "",
        defaultGradEndHex = "",
        defaultTextHex = "#F3EDFF",
        defaultAccentHex = "#D0BCFF",
        defaultBorderHex = "#4F378B",
        defaultGlowHex = "#D0BCFF",
        defaultBorderDp = 1f,
        defaultTransparency = 0.94f,
        defaultAnim = SearchAnimationEffect.EXPAND_ON_TAP
    ),
    PREMIUM_GLASS(
        displayName = "Premium Glass Search",
        subtitle = "Frosted specular rim with crisp translucent pills",
        defaultShape = SearchShapeOption.ROUNDED_RECT,
        defaultCornerDp = 24f,
        defaultHeightDp = 56,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = true,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Search in glass…",
        defaultBgHex = "#1E293B",
        defaultGradStartHex = "#334155",
        defaultGradEndHex = "#1E293B",
        defaultTextHex = "#F8FAFC",
        defaultAccentHex = "#E2E8F0",
        defaultBorderHex = "#CBD5E1",
        defaultGlowHex = "#94A3B8",
        defaultBorderDp = 1.4f,
        defaultTransparency = 0.52f,
        defaultAnim = SearchAnimationEffect.SHIMMER
    ),
    TRANSPARENT(
        displayName = "Transparent Search",
        subtitle = "Ultra-clean hairline frame blending into wallpaper",
        defaultShape = SearchShapeOption.PILL,
        defaultCornerDp = 32f,
        defaultHeightDp = 52,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Type to search",
        defaultBgHex = "#0F172A",
        defaultGradStartHex = "",
        defaultGradEndHex = "",
        defaultTextHex = "#FFFFFF",
        defaultAccentHex = "#FFFFFF",
        defaultBorderHex = "#FFFFFF",
        defaultGlowHex = "#E2E8F0",
        defaultBorderDp = 1.5f,
        defaultTransparency = 0.16f,
        defaultAnim = SearchAnimationEffect.SUBTLE_FLOAT
    ),
    AMOLED_BLACK(
        displayName = "AMOLED Black Search",
        subtitle = "True #000000 battery-saving shell with sharp hairline",
        defaultShape = SearchShapeOption.ROUNDED_RECT,
        defaultCornerDp = 20f,
        defaultHeightDp = 54,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = true,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "AMOLED Search",
        defaultBgHex = "#000000",
        defaultGradStartHex = "",
        defaultGradEndHex = "",
        defaultTextHex = "#F1F5F9",
        defaultAccentHex = "#38BDF8",
        defaultBorderHex = "#27272A",
        defaultGlowHex = "#38BDF8",
        defaultBorderDp = 1.2f,
        defaultTransparency = 1.0f,
        defaultAnim = SearchAnimationEffect.NONE
    ),
    NEON_CYBER(
        displayName = "Neon Cyber Search",
        subtitle = "HUD cyber bezel, terminal prefix & glowing neon icons",
        defaultShape = SearchShapeOption.ROUNDED_RECT,
        defaultCornerDp = 12f,
        defaultHeightDp = 56,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = true,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "QUERY // WEB_NET",
        defaultBgHex = "#090A1A",
        defaultGradStartHex = "#090A1A",
        defaultGradEndHex = "#1A103D",
        defaultTextHex = "#00F5D4",
        defaultAccentHex = "#FF2A85",
        defaultBorderHex = "#00F5D4",
        defaultGlowHex = "#00F5D4",
        defaultBorderDp = 1.8f,
        defaultTransparency = 0.94f,
        defaultAnim = SearchAnimationEffect.GLOWING_BORDER
    ),
    GRADIENT_FLOW(
        displayName = "Gradient Search",
        subtitle = "Vibrant dual-stop mesh gradient bar with crisp icons",
        defaultShape = SearchShapeOption.PILL,
        defaultCornerDp = 32f,
        defaultHeightDp = 56,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Explore the web…",
        defaultBgHex = "#3B28CC",
        defaultGradStartHex = "#4C1D95",
        defaultGradEndHex = "#EC4899",
        defaultTextHex = "#FFFFFF",
        defaultAccentHex = "#FDE047",
        defaultBorderHex = "#F472B6",
        defaultGlowHex = "#EC4899",
        defaultBorderDp = 1f,
        defaultTransparency = 0.96f,
        defaultAnim = SearchAnimationEffect.GRADIENT_FLOW
    ),
    FLOATING_3D(
        displayName = "3D Floating Search",
        subtitle = "Layered depth lip & raised inner tactile capsule",
        defaultShape = SearchShapeOption.ROUNDED_RECT,
        defaultCornerDp = 20f,
        defaultHeightDp = 62,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = true,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Search anything…",
        defaultBgHex = "#1E293B",
        defaultGradStartHex = "#334155",
        defaultGradEndHex = "#0F172A",
        defaultTextHex = "#F8FAFC",
        defaultAccentHex = "#38BDF8",
        defaultBorderHex = "#64748B",
        defaultGlowHex = "#38BDF8",
        defaultBorderDp = 1.5f,
        defaultTransparency = 0.98f,
        defaultAnim = SearchAnimationEffect.SUBTLE_FLOAT
    ),
    MINIMAL_PILL(
        displayName = "Minimal Pill Search",
        subtitle = "Whisper-thin sleek capsule focused on query clarity",
        defaultShape = SearchShapeOption.PILL,
        defaultCornerDp = 32f,
        defaultHeightDp = 48,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Search",
        defaultBgHex = "#F1F5F9",
        defaultGradStartHex = "",
        defaultGradEndHex = "",
        defaultTextHex = "#0F172A",
        defaultAccentHex = "#475569",
        defaultBorderHex = "#CBD5E1",
        defaultGlowHex = "#94A3B8",
        defaultBorderDp = 0.8f,
        defaultTransparency = 0.95f,
        defaultAnim = SearchAnimationEffect.NONE
    ),
    ROUNDED_RECT(
        displayName = "Rounded Rectangle",
        subtitle = "Structured editorial box with action divider rule",
        defaultShape = SearchShapeOption.ROUNDED_RECT,
        defaultCornerDp = 14f,
        defaultHeightDp = 54,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = true,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Enter keywords…",
        defaultBgHex = "#1F2421",
        defaultGradStartHex = "",
        defaultGradEndHex = "",
        defaultTextHex = "#E6F4EA",
        defaultAccentHex = "#86EFAC",
        defaultBorderHex = "#2D4F3E",
        defaultGlowHex = "#86EFAC",
        defaultBorderDp = 1.2f,
        defaultTransparency = 0.95f,
        defaultAnim = SearchAnimationEffect.FOCUS_TRANSITION
    ),
    SQUIRCLE_SEARCH(
        displayName = "Squircle Search",
        subtitle = "Soft sculpted superellipse with blocky icon capsules",
        defaultShape = SearchShapeOption.SQUIRCLE,
        defaultCornerDp = 22f,
        defaultHeightDp = 58,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Quick find…",
        defaultBgHex = "#2A1F3D",
        defaultGradStartHex = "#3A2857",
        defaultGradEndHex = "#1E1630",
        defaultTextHex = "#F5EEFF",
        defaultAccentHex = "#C084FC",
        defaultBorderHex = "#7E22CE",
        defaultGlowHex = "#C084FC",
        defaultBorderDp = 1.2f,
        defaultTransparency = 0.94f,
        defaultAnim = SearchAnimationEffect.PULSE
    ),
    LIQUID_GLASS(
        displayName = "Liquid Glass Search",
        subtitle = "Fluid glossy wave highlight over refractive frost tint",
        defaultShape = SearchShapeOption.PILL,
        defaultCornerDp = 32f,
        defaultHeightDp = 58,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = true,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Flow search…",
        defaultBgHex = "#0C4A6E",
        defaultGradStartHex = "#0EA5E9",
        defaultGradEndHex = "#0369A1",
        defaultTextHex = "#F0F9FF",
        defaultAccentHex = "#7DD3FC",
        defaultBorderHex = "#BAE6FD",
        defaultGlowHex = "#38BDF8",
        defaultBorderDp = 1.5f,
        defaultTransparency = 0.62f,
        defaultAnim = SearchAnimationEffect.LIQUID_WAVE
    ),
    HOLOGRAPHIC(
        displayName = "Holographic Search",
        subtitle = "Iridescent prismatic sheen & shifting chrome aura",
        defaultShape = SearchShapeOption.PILL,
        defaultCornerDp = 30f,
        defaultHeightDp = 56,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = true,
        isHolographicEffect = true,
        isMultiColorRing = false,
        defaultPlaceholder = "Holo Search",
        defaultBgHex = "#1E1B4B",
        defaultGradStartHex = "#EC4899",
        defaultGradEndHex = "#06B6D4",
        defaultTextHex = "#FFFFFF",
        defaultAccentHex = "#A5F3FC",
        defaultBorderHex = "#F9A8D4",
        defaultGlowHex = "#C084FC",
        defaultBorderDp = 1.6f,
        defaultTransparency = 0.78f,
        defaultAnim = SearchAnimationEffect.COLOR_MORPH
    ),
    FUTURISTIC_AI(
        displayName = "Futuristic AI Search",
        subtitle = "Spark-indexed prompt pill with Voice + Lens action chips",
        defaultShape = SearchShapeOption.ROUNDED_RECT,
        defaultCornerDp = 24f,
        defaultHeightDp = 62,
        showShortcutsTrayByDefault = true,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = true,
        isMultiColorRing = false,
        defaultPlaceholder = "Ask or search anything…",
        defaultBgHex = "#111827",
        defaultGradStartHex = "#1E1B4B",
        defaultGradEndHex = "#312E81",
        defaultTextHex = "#F9FAFB",
        defaultAccentHex = "#60A5FA",
        defaultBorderHex = "#818CF8",
        defaultGlowHex = "#6366F1",
        defaultBorderDp = 1.4f,
        defaultTransparency = 0.96f,
        defaultAnim = SearchAnimationEffect.GLOWING_BORDER
    ),
    LUXURY_GOLD(
        displayName = "Luxury Gold Search",
        subtitle = "Obsidian velvet bar framed by brushed champagne gold",
        defaultShape = SearchShapeOption.ROUNDED_RECT,
        defaultCornerDp = 22f,
        defaultHeightDp = 56,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = true,
        hasElevatedShadowLip = true,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Atelier Search…",
        defaultBgHex = "#14110F",
        defaultGradStartHex = "#1F1A14",
        defaultGradEndHex = "#100D0B",
        defaultTextHex = "#FFF8E7",
        defaultAccentHex = "#EAB308",
        defaultBorderHex = "#D4AF37",
        defaultGlowHex = "#FACC15",
        defaultBorderDp = 1.6f,
        defaultTransparency = 0.98f,
        defaultAnim = SearchAnimationEffect.SHIMMER
    ),
    RETRO_SEARCH(
        displayName = "Retro Search",
        subtitle = "Tactile pixel-era frame with crisp offset drop lip",
        defaultShape = SearchShapeOption.SQUARE,
        defaultCornerDp = 4f,
        defaultHeightDp = 54,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = true,
        hasElevatedShadowLip = true,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "[ TYPE QUERY ]",
        defaultBgHex = "#FEF3C7",
        defaultGradStartHex = "",
        defaultGradEndHex = "",
        defaultTextHex = "#1C1917",
        defaultAccentHex = "#EA580C",
        defaultBorderHex = "#1C1917",
        defaultGlowHex = "#EA580C",
        defaultBorderDp = 2.2f,
        defaultTransparency = 1.0f,
        defaultAnim = SearchAnimationEffect.SEARCH_ICON_ROTATION
    ),
    SPECTRUM_SEARCH(
        displayName = "Colorful Spectrum",
        subtitle = "4-color chromatic halo edge & playful vibrant icons",
        defaultShape = SearchShapeOption.PILL,
        defaultCornerDp = 32f,
        defaultHeightDp = 56,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = true,
        defaultPlaceholder = "Search across the web",
        defaultBgHex = "#18181B",
        defaultGradStartHex = "",
        defaultGradEndHex = "",
        defaultTextHex = "#FAFAFA",
        defaultAccentHex = "#F43F5E",
        defaultBorderHex = "#4285F4",
        defaultGlowHex = "#FBBC05",
        defaultBorderDp = 2.0f,
        defaultTransparency = 0.97f,
        defaultAnim = SearchAnimationEffect.COLOR_MORPH
    ),
    COMPACT_MINI(
        displayName = "Compact Search",
        subtitle = "Space-saving pill or orb built for tight home rows",
        defaultShape = SearchShapeOption.CIRCULAR_COMPACT,
        defaultCornerDp = 28f,
        defaultHeightDp = 46,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Search",
        defaultBgHex = "#27272A",
        defaultGradStartHex = "",
        defaultGradEndHex = "",
        defaultTextHex = "#FAFAFA",
        defaultAccentHex = "#A1A1AA",
        defaultBorderHex = "#3F3F46",
        defaultGlowHex = "#A1A1AA",
        defaultBorderDp = 1.0f,
        defaultTransparency = 0.94f,
        defaultAnim = SearchAnimationEffect.EXPAND_ON_TAP
    ),
    LARGE_SHORTCUTS_DECK(
        displayName = "Large Search + Shortcuts",
        subtitle = "Full 4x2 search deck with instant voice, lens & shortcuts",
        defaultShape = SearchShapeOption.ROUNDED_RECT,
        defaultCornerDp = 24f,
        defaultHeightDp = 112,
        showShortcutsTrayByDefault = true,
        hasInnerDivider = true,
        hasElevatedShadowLip = false,
        isGlassEffect = false,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Search web, images, maps…",
        defaultBgHex = "#1C2436",
        defaultGradStartHex = "#1E293B",
        defaultGradEndHex = "#0F172A",
        defaultTextHex = "#F1F5F9",
        defaultAccentHex = "#60A5FA",
        defaultBorderHex = "#334155",
        defaultGlowHex = "#60A5FA",
        defaultBorderDp = 1.1f,
        defaultTransparency = 0.95f,
        defaultAnim = SearchAnimationEffect.FOCUS_TRANSITION
    ),
    ANIMATED_DYNAMIC(
        displayName = "Animated Dynamic",
        subtitle = "Living aurora glow ring with animated mic & wave pulse",
        defaultShape = SearchShapeOption.PILL,
        defaultCornerDp = 32f,
        defaultHeightDp = 58,
        showShortcutsTrayByDefault = false,
        hasInnerDivider = false,
        hasElevatedShadowLip = false,
        isGlassEffect = true,
        isHolographicEffect = false,
        isMultiColorRing = false,
        defaultPlaceholder = "Tap to launch search…",
        defaultBgHex = "#1A1333",
        defaultGradStartHex = "#6D28D9",
        defaultGradEndHex = "#0EA5E9",
        defaultTextHex = "#F5F3FF",
        defaultAccentHex = "#C4B5FD",
        defaultBorderHex = "#8B5CF6",
        defaultGlowHex = "#38BDF8",
        defaultBorderDp = 1.8f,
        defaultTransparency = 0.90f,
        defaultAnim = SearchAnimationEffect.MIC_PULSE
    );

    companion object {
        fun fromName(name: String): SearchDesignPreset =
            entries.firstOrNull { it.name == name } ?: CLASSIC_G
    }
}

enum class SearchShapeOption(val label: String, val suggestedRadiusDp: Float) {
    PILL("Fully Rounded Pill", 32f),
    ROUNDED_RECT("Rounded Rectangle", 16f),
    SQUARE("Square Corners", 0f),
    SQUIRCLE("Squircle", 22f),
    CIRCULAR_COMPACT("Circular Compact", 32f)
}

enum class SearchIconPosition(val label: String) {
    START("Start"),
    END("End"),
    HIDDEN("Hidden")
}

enum class SearchTextAlignment(val label: String) {
    START("Left / Start"),
    CENTER("Centered"),
    END("Right / End")
}

enum class SearchProvider(
    val displayName: String,
    val baseUrl: String,
    val badgeChar: String
) {
    GOOGLE("Google", "https://www.google.com/search?q=", "G"),
    BING("Bing", "https://www.bing.com/search?q=", "b"),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=", "D"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=", "B"),
    YAHOO("Yahoo", "https://search.yahoo.com/search?p=", "Y"),
    ECOSIA("Ecosia", "https://www.ecosia.org/search?q=", "E");

    fun buildSearchUrl(query: String): String {
        val clean = query.trim()
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "$baseUrl$encoded"
    }

    companion object {
        fun fromName(name: String): SearchProvider =
            entries.firstOrNull { it.name == name } ?: GOOGLE
    }
}

enum class SearchShortcutType(
    val label: String,
    val shortLabel: String
) {
    VOICE("Voice Search", "Voice"),
    LENS("Visual / Lens Search", "Lens"),
    IMAGES("Image Search", "Images"),
    TRANSLATE("Translate", "Translate"),
    MAPS("Maps Search", "Maps"),
    YOUTUBE("YouTube Search", "YouTube"),
    WEATHER("Weather Search", "Weather"),
    AI_ASSISTANT("AI Search Assistant", "AI"),
    QR_SCANNER("QR & Barcode Scan", "Scan");

    fun buildFallbackWebUrl(query: String = "", provider: SearchProvider = SearchProvider.GOOGLE): String {
        val clean = query.trim()
        val enc = URLEncoder.encode(clean.ifBlank { "weather" }, "UTF-8")
        return when (this) {
            VOICE -> provider.buildSearchUrl(clean.ifBlank { "voice assistant" })
            LENS -> "https://lens.google.com/"
            IMAGES -> "https://www.google.com/search?tbm=isch&q=${URLEncoder.encode(clean.ifBlank { "wallpapers" }, "UTF-8")}"
            TRANSLATE -> "https://translate.google.com/${if (clean.isNotBlank()) "?text=$enc" else ""}"
            MAPS -> "https://maps.google.com/?q=${URLEncoder.encode(clean.ifBlank { "nearby" }, "UTF-8")}"
            YOUTUBE -> "https://www.youtube.com/results?search_query=${URLEncoder.encode(clean.ifBlank { "trending" }, "UTF-8")}"
            WEATHER -> provider.buildSearchUrl("weather today")
            AI_ASSISTANT -> "https://www.google.com/search?udm=50&q=${URLEncoder.encode(clean.ifBlank { "explain" }, "UTF-8")}"
            QR_SCANNER -> "https://www.google.com/search?q=qr+code+scanner"
        }
    }
}

enum class SearchAnimationEffect(val label: String) {
    NONE("Static (Battery Saver)"),
    GLOWING_BORDER("Glowing Border"),
    GRADIENT_FLOW("Animated Gradient Flow"),
    SUBTLE_FLOAT("Subtle Float"),
    PULSE("Pulse Effect"),
    FLIP_3D("3D Flip Transition"),
    EXPAND_ON_TAP("Expand on Tap"),
    SEARCH_ICON_ROTATION("Search Icon Spin"),
    MIC_PULSE("Microphone Pulse"),
    LENS_HIGHLIGHT("Lens Highlight"),
    FOCUS_TRANSITION("Smooth Focus Transition"),
    SHIMMER("Shimmer Sweep"),
    COLOR_MORPH("Color Morphing"),
    LIQUID_WAVE("Liquid Sheen")
}

data class SearchColorPalette(
    val id: String,
    val name: String,
    val bgHex: String,
    val gradStartHex: String,
    val gradEndHex: String,
    val searchIconHex: String,
    val brandBadgeHex: String,
    val micHex: String,
    val lensHex: String,
    val placeholderHex: String,
    val borderHex: String,
    val glowHex: String
)

object SearchColorPalettes {
    val all = listOf(
        SearchColorPalette(
            id = "galaxy_purple",
            name = "Galaxy Purple",
            bgHex = "#1E1038",
            gradStartHex = "#3B1C7A",
            gradEndHex = "#140926",
            searchIconHex = "#D8B4FE",
            brandBadgeHex = "#C084FC",
            micHex = "#A855F7",
            lensHex = "#38BDF8",
            placeholderHex = "#E9D5FF",
            borderHex = "#7E22CE",
            glowHex = "#A855F7"
        ),
        SearchColorPalette(
            id = "ocean_blue",
            name = "Ocean Blue",
            bgHex = "#0C2340",
            gradStartHex = "#0369A1",
            gradEndHex = "#0F172A",
            searchIconHex = "#7DD3FC",
            brandBadgeHex = "#38BDF8",
            micHex = "#22D3EE",
            lensHex = "#93C5FD",
            placeholderHex = "#E0F2FE",
            borderHex = "#0284C7",
            glowHex = "#38BDF8"
        ),
        SearchColorPalette(
            id = "neon_green",
            name = "Neon Green",
            bgHex = "#08140D",
            gradStartHex = "#064E3B",
            gradEndHex = "#050A07",
            searchIconHex = "#34D399",
            brandBadgeHex = "#4ADE80",
            micHex = "#22C55E",
            lensHex = "#A3E635",
            placeholderHex = "#D1FAE5",
            borderHex = "#10B981",
            glowHex = "#22C55E"
        ),
        SearchColorPalette(
            id = "sunset",
            name = "Sunset",
            bgHex = "#36151E",
            gradStartHex = "#EA580C",
            gradEndHex = "#BE123C",
            searchIconHex = "#FDE047",
            brandBadgeHex = "#FB923C",
            micHex = "#FBBF24",
            lensHex = "#FDA4AF",
            placeholderHex = "#FFF7ED",
            borderHex = "#FB7185",
            glowHex = "#F97316"
        ),
        SearchColorPalette(
            id = "rose_gold",
            name = "Rose Gold",
            bgHex = "#29181C",
            gradStartHex = "#5E323C",
            gradEndHex = "#2B181C",
            searchIconHex = "#FBCFE8",
            brandBadgeHex = "#F472B6",
            micHex = "#FDE68A",
            lensHex = "#E9D5FF",
            placeholderHex = "#FFF1F2",
            borderHex = "#F9A8D4",
            glowHex = "#F472B6"
        ),
        SearchColorPalette(
            id = "midnight_amoled",
            name = "Midnight AMOLED",
            bgHex = "#000000",
            gradStartHex = "",
            gradEndHex = "",
            searchIconHex = "#E2E8F0",
            brandBadgeHex = "#94A3B8",
            micHex = "#38BDF8",
            lensHex = "#A78BFA",
            placeholderHex = "#CBD5E1",
            borderHex = "#27272A",
            glowHex = "#38BDF8"
        ),
        SearchColorPalette(
            id = "rainbow",
            name = "Rainbow",
            bgHex = "#18181B",
            gradStartHex = "#EF4444",
            gradEndHex = "#3B82F6",
            searchIconHex = "#FBBF24",
            brandBadgeHex = "#34D399",
            micHex = "#60A5FA",
            lensHex = "#F472B6",
            placeholderHex = "#FFFFFF",
            borderHex = "#F59E0B",
            glowHex = "#EC4899"
        ),
        SearchColorPalette(
            id = "arctic",
            name = "Arctic",
            bgHex = "#F0F9FF",
            gradStartHex = "#E0F2FE",
            gradEndHex = "#F8FAFC",
            searchIconHex = "#0284C7",
            brandBadgeHex = "#0369A1",
            micHex = "#0EA5E9",
            lensHex = "#6366F1",
            placeholderHex = "#0F172A",
            borderHex = "#BAE6FD",
            glowHex = "#38BDF8"
        ),
        SearchColorPalette(
            id = "cyberpunk",
            name = "Cyberpunk",
            bgHex = "#0D0417",
            gradStartHex = "#3B0764",
            gradEndHex = "#090D1F",
            searchIconHex = "#22D3EE",
            brandBadgeHex = "#F43F5E",
            micHex = "#FACC15",
            lensHex = "#2DD4BF",
            placeholderHex = "#E0F2FE",
            borderHex = "#F43F5E",
            glowHex = "#22D3EE"
        ),
        SearchColorPalette(
            id = "material_you_dynamic",
            name = "Material You Dynamic",
            bgHex = "#2B2440",
            gradStartHex = "",
            gradEndHex = "",
            searchIconHex = "#D0BCFF",
            brandBadgeHex = "#D0BCFF",
            micHex = "#D0BCFF",
            lensHex = "#CCC2DC",
            placeholderHex = "#E6E0E9",
            borderHex = "#4F378B",
            glowHex = "#D0BCFF"
        )
    )

    fun byId(id: String): SearchColorPalette = all.firstOrNull { it.id == id } ?: all.first()
}

data class SearchWidgetConfig(
    val designPreset: SearchDesignPreset = SearchDesignPreset.MATERIAL_YOU,
    val shapeOption: SearchShapeOption = SearchShapeOption.PILL,
    val customCornerRadiusDp: Float = 32f,
    val heightDp: Int = 56,
    val widthPercent: Float = 1.0f,
    val internalPaddingDp: Float = 14f,
    val searchIconPosition: SearchIconPosition = SearchIconPosition.START,
    val showBrandBadge: Boolean = true,
    val showMic: Boolean = true,
    val showLens: Boolean = true,
    val placeholderText: String = "Search apps & web",
    val textAlignment: SearchTextAlignment = SearchTextAlignment.START,
    val borderThicknessDp: Float = 1.2f,
    val shadowElevationDp: Float = 6f,
    val bgColorHex: String = "#2B2440",
    val searchIconColorHex: String = "#D0BCFF",
    val brandBadgeColorHex: String = "#D0BCFF",
    val micColorHex: String = "#D0BCFF",
    val lensColorHex: String = "#CCC2DC",
    val placeholderColorHex: String = "#E6E0E9",
    val borderColorHex: String = "#4F378B",
    val gradientStartHex: String = "",
    val gradientEndHex: String = "",
    val glowColorHex: String = "#D0BCFF",
    val transparency: Float = 0.94f,
    val searchProvider: SearchProvider = SearchProvider.GOOGLE,
    val enabledShortcuts: List<SearchShortcutType> = listOf(
        SearchShortcutType.VOICE,
        SearchShortcutType.LENS,
        SearchShortcutType.IMAGES,
        SearchShortcutType.TRANSLATE
    ),
    val animEffect: SearchAnimationEffect = SearchAnimationEffect.EXPAND_ON_TAP,
    val animSpeed: Float = 1.0f,
    val animIntensity: Float = 0.6f,
    val animClockwise: Boolean = true,
    val animDurationMs: Int = 2200,
    val animsEnabled: Boolean = true,
    val batteryFriendlyAnim: Boolean = true
) {
    fun effectiveCornerRadiusDp(): Float = when (shapeOption) {
        SearchShapeOption.PILL -> 36f
        SearchShapeOption.CIRCULAR_COMPACT -> 36f
        SearchShapeOption.SQUARE -> 0f
        SearchShapeOption.ROUNDED_RECT -> customCornerRadiusDp.coerceIn(4f, 28f)
        SearchShapeOption.SQUIRCLE -> customCornerRadiusDp.coerceIn(14f, 30f)
    }

    fun applyDesignPreset(preset: SearchDesignPreset): SearchWidgetConfig = copy(
        designPreset = preset,
        shapeOption = preset.defaultShape,
        customCornerRadiusDp = preset.defaultCornerDp,
        heightDp = preset.defaultHeightDp,
        placeholderText = preset.defaultPlaceholder,
        bgColorHex = preset.defaultBgHex,
        gradientStartHex = preset.defaultGradStartHex,
        gradientEndHex = preset.defaultGradEndHex,
        placeholderColorHex = preset.defaultTextHex,
        searchIconColorHex = preset.defaultAccentHex,
        brandBadgeColorHex = preset.defaultAccentHex,
        micColorHex = preset.defaultAccentHex,
        lensColorHex = preset.defaultAccentHex,
        borderColorHex = preset.defaultBorderHex,
        glowColorHex = preset.defaultGlowHex,
        borderThicknessDp = preset.defaultBorderDp,
        transparency = preset.defaultTransparency,
        animEffect = preset.defaultAnim
    )

    fun applyColorPalette(palette: SearchColorPalette): SearchWidgetConfig = copy(
        bgColorHex = palette.bgHex,
        gradientStartHex = palette.gradStartHex,
        gradientEndHex = palette.gradEndHex,
        searchIconColorHex = palette.searchIconHex,
        brandBadgeColorHex = palette.brandBadgeHex,
        micColorHex = palette.micHex,
        lensColorHex = palette.lensHex,
        placeholderColorHex = palette.placeholderHex,
        borderColorHex = palette.borderHex,
        glowColorHex = palette.glowHex
    )

    fun syncToWidgetConfig(base: WidgetConfig): WidgetConfig = base.copy(
        category = WidgetCategory.SEARCH_BAR,
        name = "${designPreset.displayName}",
        backgroundColorHex = bgColorHex,
        textColorHex = placeholderColorHex,
        accentColorHex = searchIconColorHex,
        iconColorHex = searchIconColorHex,
        borderColorHex = borderColorHex,
        glowColorHex = glowColorHex,
        gradientStartHex = gradientStartHex,
        gradientEndHex = gradientEndHex,
        borderWidthDp = borderThicknessDp,
        opacity = transparency,
        cornerRadiusDp = effectiveCornerRadiusDp(),
        internalPaddingDp = internalPaddingDp.coerceIn(8f, 28f),
        widthCells = if (designPreset == SearchDesignPreset.COMPACT_MINI) 2 else 4,
        heightCells = if (designPreset == SearchDesignPreset.LARGE_SHORTCUTS_DECK || heightDp >= 90) 2 else 1,
        useMaterialYouDynamic = designPreset == SearchDesignPreset.MATERIAL_YOU,
        backgroundStyle = when {
            gradientStartHex.isNotBlank() && gradientEndHex.isNotBlank() -> BackgroundStyle.GRADIENT
            designPreset.isGlassEffect -> BackgroundStyle.FROSTED_TONAL
            designPreset == SearchDesignPreset.TRANSPARENT -> BackgroundStyle.TRANSPARENT
            else -> BackgroundStyle.SOLID
        },
        shapeStyle = when (shapeOption) {
            SearchShapeOption.PILL, SearchShapeOption.CIRCULAR_COMPACT -> WidgetShapeStyle.PILL
            SearchShapeOption.SQUIRCLE -> WidgetShapeStyle.SQUIRCLE
            SearchShapeOption.SQUARE -> WidgetShapeStyle.ROUNDED
            SearchShapeOption.ROUNDED_RECT -> WidgetShapeStyle.ROUNDED
        },
        searchConfigJson = SearchConfigCodec.encode(this)
    )

    companion object {
        fun fromPreset(preset: SearchDesignPreset): SearchWidgetConfig =
            SearchWidgetConfig().applyDesignPreset(preset)
    }
}

object SearchConfigCodec {
    private val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")
    private val ctrlRegex = Regex("[\\u0000-\\u001F\\u007F]")

    fun encode(config: SearchWidgetConfig): String = JSONObject().apply {
        put("designPreset", config.designPreset.name)
        put("shapeOption", config.shapeOption.name)
        put("customCornerRadiusDp", config.customCornerRadiusDp.toDouble())
        put("heightDp", config.heightDp)
        put("widthPercent", config.widthPercent.toDouble())
        put("internalPaddingDp", config.internalPaddingDp.toDouble())
        put("searchIconPosition", config.searchIconPosition.name)
        put("showBrandBadge", config.showBrandBadge)
        put("showMic", config.showMic)
        put("showLens", config.showLens)
        put("placeholderText", cleanStr(config.placeholderText, 48))
        put("textAlignment", config.textAlignment.name)
        put("borderThicknessDp", config.borderThicknessDp.toDouble())
        put("shadowElevationDp", config.shadowElevationDp.toDouble())
        put("bgColorHex", config.bgColorHex)
        put("searchIconColorHex", config.searchIconColorHex)
        put("brandBadgeColorHex", config.brandBadgeColorHex)
        put("micColorHex", config.micColorHex)
        put("lensColorHex", config.lensColorHex)
        put("placeholderColorHex", config.placeholderColorHex)
        put("borderColorHex", config.borderColorHex)
        put("gradientStartHex", config.gradientStartHex)
        put("gradientEndHex", config.gradientEndHex)
        put("glowColorHex", config.glowColorHex)
        put("transparency", config.transparency.toDouble())
        put("searchProvider", config.searchProvider.name)
        put("enabledShortcuts", JSONArray().apply { config.enabledShortcuts.forEach { put(it.name) } })
        put("animEffect", config.animEffect.name)
        put("animSpeed", config.animSpeed.toDouble())
        put("animIntensity", config.animIntensity.toDouble())
        put("animClockwise", config.animClockwise)
        put("animDurationMs", config.animDurationMs)
        put("animsEnabled", config.animsEnabled)
        put("batteryFriendlyAnim", config.batteryFriendlyAnim)
    }.toString()

    fun decode(raw: String, fallbackWidget: WidgetConfig? = null): SearchWidgetConfig {
        if (raw.isBlank() || raw.length > 16_384) {
            return if (fallbackWidget != null) {
                SearchWidgetConfig(
                    bgColorHex = fallbackWidget.backgroundColorHex,
                    placeholderColorHex = fallbackWidget.textColorHex,
                    searchIconColorHex = fallbackWidget.accentColorHex,
                    micColorHex = fallbackWidget.accentColorHex,
                    lensColorHex = fallbackWidget.accentColorHex,
                    transparency = fallbackWidget.opacity,
                    borderThicknessDp = fallbackWidget.borderWidthDp,
                    borderColorHex = fallbackWidget.borderColorHex,
                    gradientStartHex = fallbackWidget.gradientStartHex,
                    gradientEndHex = fallbackWidget.gradientEndHex
                )
            } else {
                SearchWidgetConfig()
            }
        }
        return runCatching {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("enabledShortcuts")
            val shortcuts = if (arr != null) {
                buildList {
                    for (i in 0 until minOf(arr.length(), SearchShortcutType.entries.size)) {
                        enumOrDefault<SearchShortcutType>(arr.optString(i, ""), null)?.let { add(it) }
                    }
                }.distinct()
            } else {
                SearchWidgetConfig().enabledShortcuts
            }
            SearchWidgetConfig(
                designPreset = SearchDesignPreset.fromName(o.optString("designPreset", SearchDesignPreset.MATERIAL_YOU.name)),
                shapeOption = enumOrDefault(o.optString("shapeOption", ""), SearchShapeOption.PILL)!!,
                customCornerRadiusDp = o.optDouble("customCornerRadiusDp", 24.0).toFloat().coerceIn(0f, 36f),
                heightDp = o.optInt("heightDp", 56).coerceIn(40, 140),
                widthPercent = o.optDouble("widthPercent", 1.0).toFloat().coerceIn(0.6f, 1.0f),
                internalPaddingDp = o.optDouble("internalPaddingDp", 14.0).toFloat().coerceIn(6f, 26f),
                searchIconPosition = enumOrDefault(o.optString("searchIconPosition", ""), SearchIconPosition.START)!!,
                showBrandBadge = o.optBoolean("showBrandBadge", true),
                showMic = o.optBoolean("showMic", true),
                showLens = o.optBoolean("showLens", true),
                placeholderText = cleanStr(o.optString("placeholderText", "Search apps & web"), 48).ifBlank { "Search…" },
                textAlignment = enumOrDefault(o.optString("textAlignment", ""), SearchTextAlignment.START)!!,
                borderThicknessDp = o.optDouble("borderThicknessDp", 1.2).toFloat().coerceIn(0f, 5f),
                shadowElevationDp = o.optDouble("shadowElevationDp", 6.0).toFloat().coerceIn(0f, 20f),
                bgColorHex = safeHex(o.optString("bgColorHex", "#2B2440"), "#2B2440"),
                searchIconColorHex = safeHex(o.optString("searchIconColorHex", "#D0BCFF"), "#D0BCFF"),
                brandBadgeColorHex = safeHex(o.optString("brandBadgeColorHex", "#D0BCFF"), "#D0BCFF"),
                micColorHex = safeHex(o.optString("micColorHex", "#D0BCFF"), "#D0BCFF"),
                lensColorHex = safeHex(o.optString("lensColorHex", "#CCC2DC"), "#CCC2DC"),
                placeholderColorHex = safeHex(o.optString("placeholderColorHex", "#E6E0E9"), "#E6E0E9"),
                borderColorHex = optHex(o.optString("borderColorHex", "#4F378B")),
                gradientStartHex = optHex(o.optString("gradientStartHex", "")),
                gradientEndHex = optHex(o.optString("gradientEndHex", "")),
                glowColorHex = optHex(o.optString("glowColorHex", "#D0BCFF")),
                transparency = o.optDouble("transparency", 0.94).toFloat().coerceIn(0.05f, 1.0f),
                searchProvider = SearchProvider.fromName(o.optString("searchProvider", SearchProvider.GOOGLE.name)),
                enabledShortcuts = shortcuts,
                animEffect = enumOrDefault(o.optString("animEffect", ""), SearchAnimationEffect.EXPAND_ON_TAP)!!,
                animSpeed = o.optDouble("animSpeed", 1.0).toFloat().coerceIn(0.4f, 2.2f),
                animIntensity = o.optDouble("animIntensity", 0.6).toFloat().coerceIn(0.1f, 1.0f),
                animClockwise = o.optBoolean("animClockwise", true),
                animDurationMs = o.optInt("animDurationMs", 2200).coerceIn(500, 6000),
                animsEnabled = o.optBoolean("animsEnabled", true),
                batteryFriendlyAnim = o.optBoolean("batteryFriendlyAnim", true)
            )
        }.getOrDefault(SearchWidgetConfig())
    }

    private fun cleanStr(s: String, maxLen: Int): String =
        s.replace(ctrlRegex, "").trim().take(maxLen)

    private fun safeHex(raw: String, fallback: String): String {
        val c = raw.trim().uppercase()
        return if (hexRegex.matches(c)) c else fallback
    }

    private fun optHex(raw: String): String {
        val c = raw.trim().uppercase()
        return if (hexRegex.matches(c)) c else ""
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T?): T? =
        runCatching { enumValueOf<T>(raw.trim().uppercase()) }.getOrElse { fallback }
}
