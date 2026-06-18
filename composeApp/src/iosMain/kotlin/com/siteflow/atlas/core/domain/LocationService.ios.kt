package com.siteflow.atlas.core.domain

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreLocation.*
import platform.Foundation.NSError
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
actual class LocationService {

    private val locationManager = CLLocationManager()
    private var delegate: CLLocationManagerDelegateProtocol? = null
    private var didResolvePermission = false


    actual fun getCurrentLocation(
        onSuccess: (Double, Double) -> Unit,
        onFailure: (String) -> Unit
    ) {

        delegate = object : NSObject(), CLLocationManagerDelegateProtocol {

            override fun locationManager(
                manager: CLLocationManager,
                didUpdateLocations: List<*>
            ) {
                val location = didUpdateLocations.firstOrNull() as? CLLocation
                if (location != null) {
                    location.coordinate.useContents {
                        onSuccess(latitude, longitude)
                    }
                } else {
                    onFailure("Unable to fetch location")
                }
                manager.stopUpdatingLocation()
            }

            override fun locationManager(
                manager: CLLocationManager,
                didFailWithError: NSError
            ) {
                onFailure(didFailWithError.localizedDescription)
            }

            override fun locationManagerDidChangeAuthorization(
                manager: CLLocationManager
            ) {
                if (didResolvePermission) return

                when (manager.authorizationStatus) {
                    kCLAuthorizationStatusAuthorizedAlways,
                    kCLAuthorizationStatusAuthorizedWhenInUse -> {
                        didResolvePermission = true
                        manager.startUpdatingLocation()
                    }

                    kCLAuthorizationStatusDenied,
                    kCLAuthorizationStatusRestricted -> {
                        didResolvePermission = true
                        onFailure("LOCATION_PERMISSION_PERMANENTLY_DENIED")
                    }

                    else -> Unit
                }
            }

        }

        locationManager.delegate = delegate

        when (locationManager.authorizationStatus) {
            kCLAuthorizationStatusNotDetermined -> {
                locationManager.requestWhenInUseAuthorization()
            }

            kCLAuthorizationStatusAuthorizedAlways,
            kCLAuthorizationStatusAuthorizedWhenInUse -> {
                locationManager.startUpdatingLocation()
            }

            kCLAuthorizationStatusDenied,
            kCLAuthorizationStatusRestricted -> {
                onFailure("LOCATION_PERMISSION_PERMANENTLY_DENIED")
            }

            else -> Unit
        }
    }
}
