package com.samsara.slatedrive.data.model

/**
 * Curated subgreeting pools by driving state and user-selected style.
 * Kept short and glanceable so they add personality without distracting the driver.
 */
object Subgreetings {
    private val classicStationary = listOf(
        "Parked • Ready when you are",
        "All systems ready",
        "Ready to depart"
    )
    private val classicMoving = listOf(
        "Cruising • Eyes on the road",
        "Drive safe",
        "Steady progress"
    )
    private val classicJustStopped = listOf(
        "Just stopped • Quick pause",
        "Stopped • Standing by"
    )

    private val friendlyStationary = listOf(
        "Parked • Ready when you are",
        "Hope you're having a great day",
        "Take a breath before you roll",
        "Mirrors set, playlists ready",
        "Where are we headed today?"
    )
    private val friendlyMoving = listOf(
        "Smooth sailing ahead",
        "Enjoy the drive",
        "Good roads, good vibes",
        "Eyes up, enjoy the ride",
        "Hope the traffic treats you well"
    )
    private val friendlyJustStopped = listOf(
        "Quick pit stop",
        "Safe stop • Take your time",
        "Arrived? Don't forget your phone"
    )

    private val playfulStationary = listOf(
        "Engine warm? Let's roll",
        "Buckle up, captain",
        "Destination unknown, vibes immaculate",
        "Fuel up, tunes up",
        "Standing by for adventure",
        "Windows down, volume up?",
        "Co-pilot reporting for duty"
    )
    private val playfulMoving = listOf(
        "Keep it between the lines",
        "Rolling steady • Main character energy",
        "Road trip mode engaged",
        "Eyes forward, hero",
        "Smooth tarmac ahead (hopefully)",
        "Good songs only from here"
    )
    private val playfulJustStopped = listOf(
        "Quick pit stop • Stretch those legs",
        "Box box! Pit stop complete",
        "Keys, wallet, phone check",
        "Parked like a pro"
    )

    fun poolFor(state: VehicleMovementState, style: SubgreetingStyle): List<String> = when (style) {
        SubgreetingStyle.CLASSIC -> when (state) {
            VehicleMovementState.STATIONARY -> classicStationary
            VehicleMovementState.MOVING -> classicMoving
            VehicleMovementState.JUST_STOPPED -> classicJustStopped
        }
        SubgreetingStyle.FRIENDLY -> when (state) {
            VehicleMovementState.STATIONARY -> friendlyStationary
            VehicleMovementState.MOVING -> friendlyMoving
            VehicleMovementState.JUST_STOPPED -> friendlyJustStopped
        }
        SubgreetingStyle.PLAYFUL -> when (state) {
            VehicleMovementState.STATIONARY -> playfulStationary
            VehicleMovementState.MOVING -> playfulMoving
            VehicleMovementState.JUST_STOPPED -> playfulJustStopped
        }
    }

    fun pick(
        state: VehicleMovementState,
        style: SubgreetingStyle,
        seed: Int
    ): String {
        val pool = poolFor(state, style)
        val idx = ((seed % pool.size) + pool.size) % pool.size
        return pool[idx]
    }
}
