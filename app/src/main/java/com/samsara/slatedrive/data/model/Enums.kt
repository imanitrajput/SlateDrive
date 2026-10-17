package com.samsara.slatedrive.data.model

enum class ThemeMode(val displayName: String) {
    LIGHT("Light"),
    AUTO("Auto"),
    DARK("Dark"),
    AMOLED("AMOLED Black")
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

enum class QuickActionType(val displayName: String) {
    LAUNCH_APP("Launch App"),
    TOGGLE_KEEP_SCREEN_ON("Toggle Screen Lock (Keep On)"),
    TOGGLE_MUTE("Toggle Mute Audio"),
    TOGGLE_STEALTH_HUD("Stealth HUD Mode")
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

