package com.siteflow.atlas.core.domain

expect class LocationService {
    fun getCurrentLocation(
        onSuccess: (Double, Double) -> Unit,
        onFailure: (String) -> Unit
    )
}