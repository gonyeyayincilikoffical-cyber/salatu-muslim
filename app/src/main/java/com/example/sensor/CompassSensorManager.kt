package com.example.sensor

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.abs

class CompassSensorManager(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    fun getAzimuthFlow(latitude: Double = 41.0082, longitude: Double = 28.9784): Flow<CompassData> = callbackFlow {
        var gravity: FloatArray? = null
        var geomagnetic: FloatArray? = null
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        var lastTrueAzimuth = 0f
        var lastEmitTime = 0L
        val alpha = 0.2f // Smoothing factor

        // Calculate Geomagnetic Declination to convert Magnetic North to True Geographic North
        val geoField = try {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            )
        } catch (e: Exception) {
            null
        }
        val declination = geoField?.declination ?: 0f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return

                val now = System.currentTimeMillis()
                if (now - lastEmitTime < 40) { // Limit to max 25 updates per second
                    return
                }

                var rawMagneticAzimuth = 0f
                var hasReading = false

                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    SensorManager.getOrientation(rotationMatrix, orientation)
                    var az = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    rawMagneticAzimuth = (az + 360f) % 360f
                    hasReading = true
                } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    gravity = event.values.clone()
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    geomagnetic = event.values.clone()
                }

                if (!hasReading && gravity != null && geomagnetic != null) {
                    val success = SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
                    if (success) {
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        var az = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        rawMagneticAzimuth = (az + 360f) % 360f
                        hasReading = true
                    }
                }

                if (hasReading) {
                    // Convert Magnetic North to True North
                    val trueAzimuth = (rawMagneticAzimuth + declination + 360f) % 360f

                    // Handle 360/0 degree wraparound gracefully in filter
                    var diff = trueAzimuth - lastTrueAzimuth
                    while (diff < -180f) diff += 360f
                    while (diff > 180f) diff -= 360f

                    val smoothedAzimuth = (lastTrueAzimuth + alpha * diff + 360f) % 360f
                    lastTrueAzimuth = smoothedAzimuth
                    lastEmitTime = now

                    trySend(
                        CompassData(
                            azimuth = smoothedAzimuth,
                            declination = declination,
                            accuracy = event.accuracy,
                            isSensorAvailable = true
                        )
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        var registered = false
        if (rotationVectorSensor != null) {
            registered = sensorManager.registerListener(
                listener,
                rotationVectorSensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        if (!registered) {
            val hasAccel = accelerometer != null && sensorManager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
            )
            val hasMag = magnetometer != null && sensorManager.registerListener(
                listener,
                magnetometer,
                SensorManager.SENSOR_DELAY_UI
            )
            registered = hasAccel && hasMag
        }

        if (!registered) {
            trySend(CompassData(azimuth = 0f, declination = declination, accuracy = 0, isSensorAvailable = false))
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}

data class CompassData(
    val azimuth: Float = 0f,
    val declination: Float = 0f,
    val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_HIGH,
    val isSensorAvailable: Boolean = true
)

