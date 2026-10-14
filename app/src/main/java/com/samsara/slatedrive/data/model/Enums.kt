package com.samsara.slatedrive.data.model

enum class ThemeMode {
    LIGHT,
    AUTO,
    DARK
}

enum class BrightnessMode {
    MANUAL,
    AUTO
}

enum class VehicleBrand(val displayName: String) {
    DEFAULT("App Icon"),
    MAZDA("Mazda"),
    BMW("BMW"),
    MERCEDES("Mercedes-Benz"),
    FORD("Ford"),
    NISSAN("Nissan"),
    CUSTOM("Custom Logo"),
    NONE("No Logo")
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

enum class QuickActionType(val displayName: String) {
    LAUNCH_APP("Launch App"),
    TOGGLE_KEEP_SCREEN_ON("Toggle Screen Lock (Keep On)"),
    TOGGLE_MUTE("Toggle Mute Audio")
}

enum class QuickActionIcon(val displayName: String) {
    CAR("Vehicle"),
    CAMERA("Dashcam / Camera"),
    SPEEDOMETER("Speedometer"),
    DIAGNOSTICS("Diagnostics / OBD2"),
    POWER("Power / Screen"),
    SECURITY("Security / Lock"),
    MUSIC("Music / Audio")
}
