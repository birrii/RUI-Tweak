package dev.birrii.rui.domain.catalog

enum class FeatureCategory(val label: String, val description: String) {
    VISUAL("Visual", "AOD, blur, animation, and OEM visual behavior."),
    DISPLAY("Display", "Refresh rate and display policy controls."),
    PERFORMANCE("Performance", "CPU, GPU, I/O, and rendering latency controls."),
    POWER("Power", "Background and power-management behavior."),
}

data class FeatureSpec(
    val id: String,
    val name: String,
    val category: FeatureCategory,
    val section: String,
    val status: String,
)

object FeatureCatalog {
    val features: List<FeatureSpec> = listOf(
        // Visual - AOD
        FeatureSpec("RUI-VIS-001", "AOD status / diagnostics", FeatureCategory.VISUAL, "Always-on display", "Read-only planned"),
        FeatureSpec("RUI-VIS-002", "AOD master control", FeatureCategory.VISUAL, "Always-on display", "Planned"),
        FeatureSpec("RUI-VIS-003", "Full / partial AOD mode", FeatureCategory.VISUAL, "Always-on display", "Planned"),
        FeatureSpec("RUI-VIS-004", "All-day panoramic AOD", FeatureCategory.VISUAL, "Always-on display", "Planned"),
        // Visual - runtime controls
        FeatureSpec("RUI-VIS-005", "Animation / blur tier", FeatureCategory.VISUAL, "Runtime visual controls", "Planned"),
        FeatureSpec("RUI-VIS-006", "Control Center glass blur", FeatureCategory.VISUAL, "Runtime visual controls", "Planned"),
        FeatureSpec("RUI-VIS-007", "Live Control Center blur", FeatureCategory.VISUAL, "Runtime visual controls", "Planned"),
        FeatureSpec("RUI-VIS-008", "Contour glow", FeatureCategory.VISUAL, "Runtime visual controls", "Planned"),
        FeatureSpec("RUI-VIS-009", "Live alert blur", FeatureCategory.VISUAL, "Runtime visual controls", "Planned"),
        FeatureSpec("RUI-VIS-010", "Manual SystemUI restart", FeatureCategory.VISUAL, "Runtime visual controls", "Planned"),
        // Visual - boot blur/rendering
        FeatureSpec("RUI-VIS-011", "SurfaceFlinger background blur", FeatureCategory.VISUAL, "Boot blur & rendering", "Research / blocked"),
        FeatureSpec("RUI-VIS-012", "Media panel background blur", FeatureCategory.VISUAL, "Boot blur & rendering", "Research / blocked"),
        FeatureSpec("RUI-VIS-013", "OEM gaussian blur level", FeatureCategory.VISUAL, "Boot blur & rendering", "Research / blocked"),
        FeatureSpec("RUI-VIS-014", "OEM animation level", FeatureCategory.VISUAL, "Boot blur & rendering", "Research / blocked"),
        FeatureSpec("RUI-VIS-015", "Launcher blur / app-launch behavior", FeatureCategory.VISUAL, "Boot blur & rendering", "Research / blocked"),
        FeatureSpec("RUI-VIS-016", "Volume blur behavior", FeatureCategory.VISUAL, "Boot blur & rendering", "Research / blocked"),
        FeatureSpec("RUI-VIS-017", "Window blur policy", FeatureCategory.VISUAL, "Boot blur & rendering", "Research / blocked"),
        FeatureSpec("RUI-VIS-018", "Rounded corner capability", FeatureCategory.VISUAL, "Boot blur & rendering", "Deferred / research"),
        // Visual - OEM animation/wallpaper
        FeatureSpec("RUI-VIS-019", "Blockable animation (OEM verify)", FeatureCategory.VISUAL, "Wallpaper & animations", "OEM-provided / verify"),
        FeatureSpec("RUI-VIS-020", "Fluid entry animation (OEM verify)", FeatureCategory.VISUAL, "Wallpaper & animations", "OEM-provided / verify"),
        FeatureSpec("RUI-VIS-021", "Fluid notification replacement (OEM verify)", FeatureCategory.VISUAL, "Wallpaper & animations", "OEM-provided / verify"),
        FeatureSpec("RUI-VIS-022", "Wallpaper animation", FeatureCategory.VISUAL, "Wallpaper & animations", "Research / blocked"),
        FeatureSpec("RUI-VIS-023", "Zoom wallpaper", FeatureCategory.VISUAL, "Wallpaper & animations", "Research / blocked"),
        FeatureSpec("RUI-VIS-027", "Spring app-start animation", FeatureCategory.VISUAL, "Wallpaper & animations", "Research / blocked"),
        // Visual - launcher
        FeatureSpec("RUI-VIS-024", "Premium launcher capabilities", FeatureCategory.VISUAL, "Launcher & system UI", "Research / blocked"),
        FeatureSpec("RUI-VIS-025", "Recent apps vibration", FeatureCategory.VISUAL, "Launcher & system UI", "Research / blocked"),
        FeatureSpec("RUI-VIS-026", "Launcher GC policy", FeatureCategory.VISUAL, "Launcher & system UI", "Research / blocked"),
        FeatureSpec("RUI-VIS-028", "Launcher layout selection", FeatureCategory.VISUAL, "Launcher & system UI", "Research / blocked"),
        FeatureSpec("RUI-VIS-029", "Automatic search widget addition", FeatureCategory.VISUAL, "Launcher & system UI", "Deferred"),
        FeatureSpec("RUI-VIS-030", "OEM extension integrity audit", FeatureCategory.VISUAL, "Launcher & system UI", "Infrastructure / blocked"),

        // Display
        FeatureSpec("RUI-DSP-001", "Maximum refresh rate", FeatureCategory.DISPLAY, "Refresh rate", "Blocked"),
        FeatureSpec("RUI-DSP-002", "Minimum refresh rate", FeatureCategory.DISPLAY, "Refresh rate", "Blocked"),
        FeatureSpec("RUI-DSP-003", "Force refresh rate", FeatureCategory.DISPLAY, "Refresh rate", "Blocked"),
        FeatureSpec("RUI-DSP-004", "Battery saver refresh-rate policy", FeatureCategory.DISPLAY, "Power-aware display", "Blocked"),
        FeatureSpec("RUI-DSP-005", "Remove default OS FPS limitations (where supported)", FeatureCategory.DISPLAY, "Power-aware display", "Research / blocked"),

        // Performance
        FeatureSpec("RUI-PRF-001", "CPU governor management", FeatureCategory.PERFORMANCE, "Schedulers", "Blocked"),
        FeatureSpec("RUI-PRF-002", "GPU governor management", FeatureCategory.PERFORMANCE, "Schedulers", "Blocked"),
        FeatureSpec("RUI-PRF-003", "I/O scheduler management", FeatureCategory.PERFORMANCE, "Schedulers", "Blocked"),
        FeatureSpec("RUI-PRF-004", "Adaptive SurfaceFlinger latency", FeatureCategory.PERFORMANCE, "Rendering", "Blocked"),

        // Power
        FeatureSpec("RUI-PWR-001", "Google Play Services background activity management", FeatureCategory.POWER, "App power management", "Blocked"),
    )

    fun byCategory(category: FeatureCategory): List<FeatureSpec> = features.filter { it.category == category }
    fun count(category: FeatureCategory): Int = byCategory(category).size
    fun sections(category: FeatureCategory): List<String> = byCategory(category).map { it.section }.distinct()
    fun bySection(category: FeatureCategory, section: String): List<FeatureSpec> =
        byCategory(category).filter { it.section == section }
}
