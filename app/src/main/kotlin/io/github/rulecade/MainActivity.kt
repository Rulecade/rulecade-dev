package io.github.rulecade

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.rulecade.ui.theme.RulecadeTheme
import io.github.rulecade.vehicle.LocationAccess

class MainActivity : ComponentActivity() {

    private val model: RulecadeModel by viewModels()

    // Set once the system stops showing the permission dialog; then only settings can grant it.
    private var settingsOnly by mutableStateOf(false)

    private val askLocation =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            model.driving.refresh()
            settingsOnly = model.driving.access == LocationAccess.Denied &&
                !shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The opening plays once per process: not on resume, rotation, or split-screen changes,
        // and never while the car moves.
        val playOpening = savedInstanceState == null &&
            !openingShown &&
            animationsEnabled() &&
            !model.driving.driving
        openingShown = true
        setContent {
            RulecadeTheme {
                RulecadeApp(
                    model = model,
                    playOpening = playOpening,
                    settingsOnly = settingsOnly,
                    onAskLocation = ::askForLocation
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        model.driving.start()
    }

    override fun onStop() {
        model.driving.stop()
        super.onStop()
    }

    private fun askForLocation() {
        when {
            model.driving.access == LocationAccess.Off ->
                open(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            settingsOnly -> open(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", packageName, null)
                )
            )
            else -> askLocation.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Settings open in their own task, so returning to Rulecade shows the app, not settings.
    private fun open(intent: Intent) {
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (missing: ActivityNotFoundException) {
            // No settings screen on this system; the gate keeps explaining what is needed.
        }
    }

    private fun animationsEnabled() =
        Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

    private companion object {
        var openingShown = false
    }
}
