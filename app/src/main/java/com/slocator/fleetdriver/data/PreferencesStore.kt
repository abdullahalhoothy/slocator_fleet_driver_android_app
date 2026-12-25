package com.slocator.fleetdriver.data

import android.content.Context

/**
 * Tiny KV wrapper for app-level preferences.
 *
 *  - [driverId]          Server-assigned driver UUID (from /api/tracking/driver-id).
 *  - [driverPhone]       Phone number the driver logged in with.
 *  - [managerPhone]      The manager's phone the driver signed in with.
 *  - [driverPass]        Driver pass from sign-in, sent on every call (see [DriverPass]).
 *  - [sessionId]         Active tracking session (from /api/tracking/start-route).
 *  - [languageOverride]  "ar" (default) or "en".
 */
class PreferencesStore(context: Context) {

    private val prefs = context.getSharedPreferences("slocator_app", Context.MODE_PRIVATE)

    var driverId: String?
        get() = prefs.getString("driver_id", null)
        set(value) = prefs.edit().putString("driver_id", value).apply()

    var driverPhone: String?
        get() = prefs.getString("driver_phone", null)
        set(value) = prefs.edit().putString("driver_phone", value).apply()

    var managerPhone: String?
        get() = prefs.getString("manager_phone", null)
        set(value) = prefs.edit().putString("manager_phone", value).apply()

    var driverPass: String?
        get() = prefs.getString("driver_pass", null)
        set(value) {
            prefs.edit().putString("driver_pass", value).apply()
            DriverPass.value = value
        }

    var sessionId: String?
        get() = prefs.getString("session_id", null)
        set(value) = prefs.edit().putString("session_id", value).apply()

    var languageOverride: String?
        get() = prefs.getString("language_override", null)
        set(value) = prefs.edit().putString("language_override", value).apply()
}
