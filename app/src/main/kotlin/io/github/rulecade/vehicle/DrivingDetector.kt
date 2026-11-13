package io.github.rulecade.vehicle

// Turns speed readings into a driving state. It locks as soon as the car is clearly moving and
// unlocks only after the car has stayed nearly still for a while, so GPS jitter while parked
// never locks and a short slowdown never unlocks. No readings means no change.
class DrivingDetector {
    var driving = false
        private set

    private var slowSince: Long? = null

    fun onSpeed(kmh: Float, atMillis: Long): Boolean {
        when {
            kmh >= LOCK_KMH -> {
                driving = true
                slowSince = null
            }
            !driving -> Unit
            kmh < STOP_KMH -> {
                val since = slowSince ?: atMillis.also { slowSince = it }
                if (atMillis - since >= STOP_MILLIS) {
                    driving = false
                    slowSince = null
                }
            }
            else -> slowSince = null
        }
        return driving
    }

    companion object {
        const val LOCK_KMH = 10f
        const val STOP_KMH = 3f
        const val STOP_MILLIS = 3_000L
    }
}
