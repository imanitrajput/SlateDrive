package com.samsara.slatedrive

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object DashboardDestination : NavKey
@Serializable data object AppDrawerDestination : NavKey
@Serializable data class SettingsDestination(val initialTab: String = "PERSONALISATION") : NavKey
@Serializable data object SpeedometerGalleryDestination : NavKey
