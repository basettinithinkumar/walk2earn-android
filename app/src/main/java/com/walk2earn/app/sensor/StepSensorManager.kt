
package com.walk2earn.app.sensor

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.content.ContextCompat
import com.walk2earn.app.data.StepRepository

class StepSensorManager(
    private val context: Context,
    private val repository: StepRepository,
    private val onStepsUpdated: (Long) -> Unit = {}
) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val stepSensor =
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    private val activityPermissionGranted: Boolean
        get() = android.os.Build.VERSION.SDK_INT <
                android.os.Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED

    private var lastCumulativeSteps = -1L
    private var lastTimestampNs = 0L

    val isAvailable: Boolean
        get() = stepSensor != null

    fun start() {
        if (!activityPermissionGranted) return

        stepSensor?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_STEP_COUNTER) return

        // Check for a new calendar day before processing sensor data.
        repository.loadToday()

        val rawCumulativeSteps = event.values[0].toLong()
        val timestampNs = event.timestamp
        
        // Anti-Cheat: Cadence Filter
        if (lastCumulativeSteps > 0 && lastTimestampNs > 0) {
            val deltaSteps = rawCumulativeSteps - lastCumulativeSteps
            val deltaSeconds = (timestampNs - lastTimestampNs) / 1_000_000_000.0
            
            if (deltaSeconds > 0 && deltaSteps > 0) {
                val stepsPerSecond = deltaSteps / deltaSeconds
                // 3.5 steps/sec is ~210 steps/min. 
                // Exceeding this physically means they are aggressively shaking the phone
                if (stepsPerSecond > 3.5) {
                    repository.addFakeSteps(deltaSteps)
                }
            }
        }
        
        lastCumulativeSteps = rawCumulativeSteps
        lastTimestampNs = timestampNs

        // Effective steps subtracts the flagged fake steps
        val cumulativeSteps = rawCumulativeSteps - repository.getFakeSteps()
        
        val baseline = repository.getBaseline()

        // Establish a fresh baseline for the current day or after cloud restore.
        if (baseline < 0L) {
            // We subtract existing saved steps so we don't overwrite steps restored from the cloud
            repository.saveBaseline(cumulativeSteps - repository.getSensorSteps())
            return
        }

        val todaySteps = cumulativeSteps - baseline

        if (todaySteps >= 0L) {
            repository.saveSteps(todaySteps)
            onStepsUpdated(repository.getSteps())
        } else {
            // Sensor counter reset (for example, device reboot).
            repository.saveBaseline(cumulativeSteps)
            repository.saveSteps(0L)
            onStepsUpdated(0L)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
