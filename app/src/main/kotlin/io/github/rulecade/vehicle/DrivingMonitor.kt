package io.github.rulecade.vehicle

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Whether the app can tell if the car moves.
enum class LocationAccess { Granted, Denied, Off }

// Watches GPS speed while the app is in front. The platform's driving state is not readable by
// apps on Pleos, so speed is the signal; this class is the one place to swap it out.
class DrivingMonitor(private val context: Context) {
    private val manager = context.getSystemService(LocationManager::class.java)
    private val detector = DrivingDetector()
    private var active = false
    private var listening = false

    var access by mutableStateOf(currentAccess())
        private set

    var driving by mutableStateOf(false)
        private set

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) = read(location)

        override fun onProviderEnabled(provider: String) = refresh()

        override fun onProviderDisabled(provider: String) = refresh()
    }

    init {
        if (access == LocationAccess.Granted) lastKnown()?.let(::read)
    }

    // Called when the app comes to the front and after a permission answer.
    fun start() {
        active = true
        refresh()
    }

    fun stop() {
        active = false
        if (listening) manager.removeUpdates(listener)
        listening = false
    }

    fun refresh() {
        access = currentAccess()
        val permitted = hasPermission()
        if (active && permitted && !listening) {
            listen()
        } else if (!permitted && listening) {
            manager.removeUpdates(listener)
            listening = false
        }
    }

    @SuppressLint("MissingPermission")
    private fun listen() {
        manager.requestLocationUpdates(
            LocationManager.GPS_PROVIDER,
            UPDATE_MILLIS,
            0f,
            listener,
            Looper.getMainLooper()
        )
        listening = true
        lastKnown()?.let(::read)
    }

    @SuppressLint("MissingPermission")
    private fun lastKnown(): Location? = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        ?.takeIf { SystemClock.elapsedRealtime() - it.elapsedRealtimeNanos / NANOS < FRESH_MILLIS }

    private fun read(location: Location) {
        if (!location.hasSpeed()) return
        driving =
            detector.onSpeed(location.speed * MPS_TO_KMH, location.elapsedRealtimeNanos / NANOS)
    }

    private fun hasPermission() =
        context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun currentAccess() = when {
        !hasPermission() -> LocationAccess.Denied
        !manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationAccess.Off
        else -> LocationAccess.Granted
    }

    private companion object {
        // Every fix as it arrives (GPS gives about one a second), so a start locks at once.
        const val UPDATE_MILLIS = 0L
        const val FRESH_MILLIS = 5_000L
        const val NANOS = 1_000_000L
        const val MPS_TO_KMH = 3.6f
    }
}
