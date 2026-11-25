package com.vitalpulse.app.core.sensor

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface HardwareStepEvent {
    data class CumulativeCounter(val totalSinceBoot: Int) : HardwareStepEvent
    data class StepDetected(val delta: Int = 1) : HardwareStepEvent
}

/**
 * Wraps Android's hardware step counter (TYPE_STEP_COUNTER, ultra low-power)
 * with fallback to TYPE_STEP_DETECTOR, exposed cleanly as a cold Kotlin Flow via callbackFlow.
 */
@Singleton
class StepCounterManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sensorManager: SensorManager? =
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    private val stepCounterSensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    private val stepDetectorSensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)

    val hasHardwareStepSensor: Boolean
        get() = stepCounterSensor != null || stepDetectorSensor != null

    fun hasActivityRecognitionPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun observeSteps(): Flow<HardwareStepEvent> = callbackFlow {
        val manager = sensorManager
        val activeSensor = stepCounterSensor ?: stepDetectorSensor
        if (manager == null || activeSensor == null || !hasActivityRecognitionPermission()) {
            close()
            return@callbackFlow
        }

        val isCumulative = activeSensor.type == Sensor.TYPE_STEP_COUNTER
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val raw = event.values.firstOrNull() ?: return
                if (isCumulative) {
                    trySend(HardwareStepEvent.CumulativeCounter(raw.toInt()))
                } else if (raw >= 1f) {
                    trySend(HardwareStepEvent.StepDetected(1))
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        manager.registerListener(listener, activeSensor, SensorManager.SENSOR_DELAY_UI)

        awaitClose {
            manager.unregisterListener(listener)
        }
    }
}
