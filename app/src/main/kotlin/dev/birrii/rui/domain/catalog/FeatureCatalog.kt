package dev.birrii.rui.domain.catalog

enum class FeatureCategory(val label: String, val description: String) {
    VISUAL("Visual", "Runtime visual and blur-related controls (planned)."),
    DISPLAY("Display", "Refresh-rate and display policy controls (planned)."),
    PERFORMANCE("Performance", "CPU/GPU/IO/scheduler controls (planned)."),
    POWER("Power", "Background/power behavior controls (planned)."),
}

data class FeatureSpec(
    val id: String,
    val name: String,
    val category: FeatureCategory,
    val status: String,
)

object FeatureCatalog {
    val features: List<FeatureSpec> = listOf(
        FeatureSpec("RUI-VIS-001", "AOD status / diagnostics", FeatureCategory.VISUAL, "Read-only planned"),
        FeatureSpec("RUI-VIS-002", "AOD master control", FeatureCategory.VISUAL, "Planned"),
        FeatureSpec("RUI-VIS-003", "Full/partial AOD mode", FeatureCategory.VISUAL, "Planned"),
        FeatureSpec("RUI-VIS-004", "All-day panoramic AOD", FeatureCategory.VISUAL, "Planned"),
        FeatureSpec("RUI-VIS-005", "Animation / blur tier", FeatureCategory.VISUAL, "Planned"),
        FeatureSpec("RUI-VIS-006", "Control Center glass blur", FeatureCategory.VISUAL, "Planned"),
        FeatureSpec("RUI-VIS-007", "Live Control Center blur", FeatureCategory.VISUAL, "Planned"),
        FeatureSpec("RUI-VIS-008", "Contour glow", FeatureCategory.VISUAL, "Planned"),
        FeatureSpec("RUI-VIS-009", "Live alert blur", FeatureCategory.VISUAL, "Planned"),
        FeatureSpec("RUI-VIS-010", "Manual SystemUI restart / refresh", FeatureCategory.VISUAL, "Planned"),
        FeatureSpec("RUI-VIS-011", "SurfaceFlinger background blur capability", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-012", "Media panel background blur capability", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-013", "OEM gaussian blur level", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-014", "OEM animation level", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-015", "Launcher blur / app-launch behavior", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-016", "Volume blur behavior", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-017", "Window blur policy", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-018", "Rounded corner capability", FeatureCategory.VISUAL, "Deferred/research"),
        FeatureSpec("RUI-VIS-019", "Blockable animation (OEM verify)", FeatureCategory.VISUAL, "OEM-provided/verify"),
        FeatureSpec("RUI-VIS-020", "Fluid entry animation (OEM verify)", FeatureCategory.VISUAL, "OEM-provided/verify"),
        FeatureSpec("RUI-VIS-021", "Fluid notification replacement (OEM verify)", FeatureCategory.VISUAL, "OEM-provided/verify"),
        FeatureSpec("RUI-VIS-022", "Wallpaper animation", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-023", "Zoom wallpaper", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-024", "Premium launcher capabilities", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-025", "Recent apps vibration", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-026", "Launcher GC policy", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-027", "Spring app-start animation", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-028", "Launcher layout selection", FeatureCategory.VISUAL, "Research/blocked"),
        FeatureSpec("RUI-VIS-029", "Automatic search widget addition", FeatureCategory.VISUAL, "Deferred"),
        FeatureSpec("RUI-VIS-030", "OEM extension integrity audit", FeatureCategory.VISUAL, "Infrastructure/blocked"),

        FeatureSpec("RUI-DSP-001", "Maximum refresh rate", FeatureCategory.DISPLAY, "Blocked"),
        FeatureSpec("RUI-DSP-002", "Minimum refresh rate", FeatureCategory.DISPLAY, "Blocked"),
        FeatureSpec("RUI-DSP-003", "Force refresh rate", FeatureCategory.DISPLAY, "Blocked"),
        FeatureSpec("RUI-DSP-004", "Battery saver refresh-rate policy", FeatureCategory.DISPLAY, "Blocked"),
        FeatureSpec("RUI-DSP-005", "Remove default OS-level FPS limitations (where supported)", FeatureCategory.DISPLAY, "Research/blocked"),

        FeatureSpec("RUI-PRF-001", "CPU governor management", FeatureCategory.PERFORMANCE, "Blocked"),
        FeatureSpec("RUI-PRF-002", "GPU governor management", FeatureCategory.PERFORMANCE, "Blocked"),
        FeatureSpec("RUI-PRF-003", "I/O scheduler management", FeatureCategory.PERFORMANCE, "Blocked"),
        FeatureSpec("RUI-PRF-004", "Adaptive SurfaceFlinger latency", FeatureCategory.PERFORMANCE, "Blocked"),

        FeatureSpec("RUI-PWR-001", "Google Play Services background activity management", FeatureCategory.POWER, "Blocked"),
    )

    fun byCategory(category: FeatureCategory): List<FeatureSpec> = features.filter { it.category == category }
    fun count(category: FeatureCategory): Int = byCategory(category).size
}
