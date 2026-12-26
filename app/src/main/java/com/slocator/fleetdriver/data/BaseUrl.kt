package com.slocator.fleetdriver.data

import com.slocator.fleetdriver.BuildConfig

/** The territory service: production (HTTPS) in release builds, the dev server in debug builds. */
object BaseUrl {
    val URL: String = BuildConfig.TERRITORY_BASE_URL
}
