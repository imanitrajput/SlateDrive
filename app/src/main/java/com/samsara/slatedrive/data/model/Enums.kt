package com.samsara.slatedrive.data.model

enum class ThemeMode(val displayName: String) {
    LIGHT("Light"),
    AUTO("Auto"),
    DARK("Dark")
}

enum class BrightnessMode {
    MANUAL,
    AUTO
}

enum class VehicleBrand(val displayName: String) {
    NONE("SlateDrive (Default)"),
    CUSTOM("Custom Upload")
}

enum class WallpaperMode(val displayName: String) {
    DEFAULT_DARK_NAVY("Deep Navy Infotainment"),
    SUBTLE_WAVES("Subtle Curves"),
    SOLID_SURFACE("Solid Minimal Surface")
}

enum class SpeedUnit(val displayName: String, val unitSymbol: String, val multiplier: Float) {
    KM_H("Kilometers per hour (km/h)", "km/h", 3.6f),
    MPH("Miles per hour (mph)", "mph", 2.236936f)
}

enum class TemperatureUnit(val displayName: String, val unitSymbol: String) {
    CELSIUS("Celsius (°C)", "°C"),
    FAHRENHEIT("Fahrenheit (°F)", "°F")
}

enum class AccentColor(
    val displayName: String,
    val primaryDark: Long,
    val primaryLight: Long,
    val containerDark: Long,
    val containerLight: Long
) {
    SLATE_BLUE("Slate Blue (Default)", 0xFF8CA8FF, 0xFF2563EB, 0xFF1E3A8A, 0xFFDCE4FF),
    COCKPIT_AMBER("Cockpit Amber", 0xFFFFB74D, 0xFFF57C00, 0xFFE65100, 0xFFFFE0B2),
    CRIMSON_REDLINE("Crimson Redline", 0xFFFF8A80, 0xFFD32F2F, 0xFF8B0000, 0xFFFFCDD2),
    ELECTRIC_CYAN("Electric Cyan", 0xFF80DEEA, 0xFF0097A7, 0xFF006064, 0xFFE0F7FA),
    VELOCITY_BLUE("Velocity Blue", 0xFF82B1FF, 0xFF1976D2, 0xFF0D47A1, 0xFFBBDEFB),
    MOTORSPORT_GREEN("Motorsport Green", 0xFFA5D6A7, 0xFF2E7D32, 0xFF1B5E20, 0xFFC8E6C9)
}

enum class QuickActionType(val displayName: String, val description: String) {
    TOGGLE_KEEP_SCREEN_ON(
        "Keep Screen On",
        "Keeps the display awake while driving, or lets it sleep normally."
    ),
    TOGGLE_STEALTH_HUD(
        "Stealth HUD",
        "Opens the pure-black AMOLED night view with speed and turn guidance."
    ),
    LAUNCH_APP(
        "Launch App",
        "Opens your chosen app directly from the dashboard control panel."
    ),
    LAUNCH_CUSTOM_ACTIVITY(
        "Custom Activity",
        "Launches a specific exported activity from an app (e.g. a hidden tool or settings screen)."
    ),
    TOGGLE_AUDIO_RECORDING(
        "Audio Recording",
        "Tap once to start recording cabin audio locally (e.g. into Recordings/SlateDrive); tap again to stop and save automatically."
    )
}

enum class QuickActionIcon(val displayName: String) {
    CAR("Vehicle"),
    CAMERA("Dashcam / Camera"),
    SPEEDOMETER("Speedometer"),
    DIAGNOSTICS("Diagnostics / OBD2"),
    POWER("Power / Screen"),
    SECURITY("Security / Lock"),
    MUSIC("Music / Audio"),
    COMPASS("Compass / Heading"),
    MOON("Night / Stealth HUD")
}

enum class ControlPanelPosition(val displayName: String, val subtitle: String) {
    LEFT("Left (LHD)", "Optimized for Left-Hand Drive vehicles"),
    RIGHT("Right (RHD)", "Optimized for Right-Hand Drive vehicles")
}

enum class DashboardSecondaryTileMode(val displayName: String, val description: String) {
    WEATHER_CLOCK("Weather & Clock", "Shows current weather alongside the digital clock and date."),
    TRIP_CLOCK("Trip & Clock", "Replaces weather with live trip distance, duration, avg & max speed."),
    CLOCK_ONLY("Clock Only", "Clean, oversized digital clock and date with zero extra clutter.")
}

enum class ThreeTileLayout(val displayName: String) {
    TOP_HERO("1 / 2 (Top wide)"),
    BOTTOM_HERO("2 / 1 (Bottom wide)")
}

enum class SpeedometerStyle(val displayName: String, val description: String) {
    CLASSIC_ANALOGUE("Classic Analogue", "Circular 270° dial with major/minor ticks, labels, and rotating needle."),
    DIGITAL("Modern Digital", "Oversized digital speed readout with minimal overhead (lightest option)."),
    HYBRID_ANALOGUE("Hybrid Analogue", "Analogue needle, subtle accent arc, and prominent central digital speed."),
    MINIMAL_ARC("Minimal Arc", "Thick rounded Material 3 progress track with active arc and clean center readout."),
    VINTAGE_ANALOGUE("Vintage Analogue", "Fine classic ticks, thin dial bezel, and optional warm amber accent."),
    LINEAR("Linear", "Large digits above a horizontal progress track, great for ultrawide screens."),
    SPORT("Sport", "Bold outer dial, dynamic arc, strong ticks, and optional warning region."),
    SEGMENTED_DIGITAL("Segmented Digital", "Retro seven-segment vector digits with dim inactive segments.")
}

enum class SpeedometerTickDensity(val displayName: String) {
    LOW("Minimal"),
    STANDARD("Standard"),
    HIGH("Detailed")
}

enum class JourneyProgressPlacement(val displayName: String) {
    CARD("Navigation Card"),
    STRIP("Journey Strip"),
    BOTH("Both")
}

enum class EmblemCropMode(val displayName: String) {
    FIT("Fit"),
    FILL("Fill / Crop")
}

enum class EmblemCropShape(val displayName: String) {
    NONE("Square"),
    ROUNDED("Rounded"),
    CIRCLE("Circle")
}

enum class SubgreetingStyle(val displayName: String, val description: String) {
    CLASSIC("Classic", "Minimal, calm driving prompts"),
    FRIENDLY("Friendly", "Warm everyday messages"),
    PLAYFUL("Playful", "Fun, spirited road-trip lines")
}

enum class SidebarHeaderPosition(val displayName: String) {
    TOP("Top"),
    BOTTOM("Bottom")
}


