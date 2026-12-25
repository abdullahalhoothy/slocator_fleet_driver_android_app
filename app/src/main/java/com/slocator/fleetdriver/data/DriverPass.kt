package com.slocator.fleetdriver.data

/**
 * The driver pass: what the server gives back when a driver signs in with their
 * own phone and their manager's phone (GET /api/tracking/driver-id).
 *
 * Every tracking call sends it in the [HEADER] header; the server refuses calls
 * without it (or with one for another driver). It lasts 30 days; after that the
 * server answers 401 and the app goes back to sign-in.
 *
 * [value] mirrors [PreferencesStore.driverPass] so the HTTP helpers and the
 * background tracking service can read it without a Context.
 */
object DriverPass {
    const val HEADER = "X-Driver-Pass"

    @Volatile
    var value: String? = null
}
