package com.samsara.slatedrive.ui.dashboard

import com.samsara.slatedrive.data.model.ThreeTileLayout

enum class DashboardBentoTile(val label: String) {
    SPEEDOMETER("Speedometer"),
    SECONDARY("Clock & Weather"),
    NAVIGATION("Navigation"),
    MEDIA("Now Playing")
}

data class DashboardGridPlan(
    val rows: List<List<DashboardBentoTile>>,
    val layoutLabel: String
) {
    val isEmpty: Boolean get() = rows.isEmpty()
    val totalTiles: Int get() = rows.sumOf { it.size }
}

/**
 * Computes the adaptive bento grid rows for any enabled subset of the 4 main dashboard tiles:
 * - 4 tiles -> 2 / 2
 * - 3 tiles -> 1 / 2 (Top hero) or 2 / 1 (Bottom hero)
 * - 2 tiles -> 1 / 1 (side by side)
 * - 1 tile  -> Single full-area hero tile
 * - 0 tiles -> Empty (prompts user to configure tiles)
 */
object DashboardGridLayout {
    fun resolve(
        showSpeedometer: Boolean,
        showSecondary: Boolean,
        showNavigation: Boolean,
        showMedia: Boolean,
        threeTileLayout: ThreeTileLayout = ThreeTileLayout.TOP_HERO
    ): DashboardGridPlan {
        val enabled = buildList {
            if (showSpeedometer) add(DashboardBentoTile.SPEEDOMETER)
            if (showSecondary) add(DashboardBentoTile.SECONDARY)
            if (showNavigation) add(DashboardBentoTile.NAVIGATION)
            if (showMedia) add(DashboardBentoTile.MEDIA)
        }

        return when (enabled.size) {
            4 -> DashboardGridPlan(
                rows = listOf(
                    listOf(enabled[0], enabled[1]),
                    listOf(enabled[2], enabled[3])
                ),
                layoutLabel = "2 / 2"
            )
            3 -> if (threeTileLayout == ThreeTileLayout.BOTTOM_HERO) {
                DashboardGridPlan(
                    rows = listOf(
                        listOf(enabled[1], enabled[2]),
                        listOf(enabled[0])
                    ),
                    layoutLabel = "2 / 1"
                )
            } else {
                DashboardGridPlan(
                    rows = listOf(
                        listOf(enabled[0]),
                        listOf(enabled[1], enabled[2])
                    ),
                    layoutLabel = "1 / 2"
                )
            }
            2 -> DashboardGridPlan(
                rows = listOf(listOf(enabled[0], enabled[1])),
                layoutLabel = "1 / 1"
            )
            1 -> DashboardGridPlan(
                rows = listOf(listOf(enabled[0])),
                layoutLabel = "Single"
            )
            else -> DashboardGridPlan(
                rows = emptyList(),
                layoutLabel = "Empty"
            )
        }
    }
}
