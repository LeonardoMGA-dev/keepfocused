package com.example.data.detector

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import com.example.domain.detector.MotionDetector
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

@Singleton
class MotionDetectorImp @Inject constructor(
    @ApplicationContext private val context: Context
) : MotionDetector {

    private var sensorManager: SensorManager? = null
    private var listener: SensorEventListener? = null
    private var isListening = false

    override fun startListening() {
        if (isListening) return

        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        isListening = true
    }

    override fun stopListening() {
        if (!isListening) return

        listener?.let { sensorManager?.unregisterListener(it) }
        listener = null
        sensorManager = null
        isListening = false
    }

    override fun getMotionLevel(): Flow<Int> = callbackFlow {
        val manager = sensorManager ?: run {
            close()
            return@callbackFlow
        }

        val accelerometer = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: run {
            close()
            return@callbackFlow
        }

        trySend(0)

        val sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val magnitude = sqrt((x * x + y * y + z * z).toDouble())
                val motion = (magnitude - SensorManager.GRAVITY_EARTH).toInt().coerceAtLeast(0)

                Log.d("DETECTOR", motion.toString())
                trySend(motion)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        listener = sensorListener
        manager.registerListener(sensorListener, accelerometer, SensorManager.SENSOR_DELAY_UI)

        awaitClose {
            manager.unregisterListener(sensorListener)
        }
    }
}
