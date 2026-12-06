package ua.kpi.tv33.tes.data.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random

class SensorSource(private val context: Context) {

    fun readings(): Flow<Reading> = merge(
        plantSensors(),
        hardware(Sensor.TYPE_ACCELEROMETER, SensorType.VIBRATION),
        hardware(Sensor.TYPE_GYROSCOPE, SensorType.ROTATION)
    )

    // технологічних датчиків у телефоні немає, тому значення імітуються
    private fun plantSensors(): Flow<Reading> = flow {
        var temp = 520f
        var pressure = 32f
        var current = 1200f
        var voltage = 10.5f
        while (true) {
            temp = walk(temp, SensorType.TURBINE_TEMP, 12f)
            pressure = walk(pressure, SensorType.GAS_PRESSURE, 1.5f)
            current = walk(current, SensorType.CURRENT, 80f)
            voltage = walk(voltage, SensorType.VOLTAGE, 0.1f)
            emit(Reading(SensorType.TURBINE_TEMP, temp))
            emit(Reading(SensorType.GAS_PRESSURE, pressure))
            emit(Reading(SensorType.CURRENT, current))
            emit(Reading(SensorType.VOLTAGE, voltage))
            delay(800)
        }
    }

    private fun walk(v: Float, t: SensorType, step: Float): Float =
        (v + (Random.nextFloat() * 2 - 1) * step).coerceIn(t.min, t.max)

    private fun hardware(sensorType: Int, type: SensorType): Flow<Reading> {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(sensorType) ?: return simulated(type)

        return callbackFlow {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(e: SensorEvent) {
                    val x = e.values[0]
                    val y = e.values[1]
                    val z = e.values[2]
                    val len = sqrt(x * x + y * y + z * z)
                    // для вібрації віднімаємо g, щоб у спокої було близько нуля
                    val value = if (type == SensorType.VIBRATION) abs(len - SensorManager.GRAVITY_EARTH) else len
                    trySend(Reading(type, value.coerceIn(type.min, type.max), x, y))
                }

                override fun onAccuracyChanged(s: Sensor?, accuracy: Int) {}
            }
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            awaitClose { manager.unregisterListener(listener) }
        }
    }

    // запасний варіант для пристроїв без датчика (наприклад, емулятор)
    private fun simulated(type: SensorType): Flow<Reading> = flow {
        var v = type.min
        while (true) {
            v = walk(v, type, (type.max - type.min) * 0.1f)
            emit(Reading(type, v, Random.nextFloat() * 4 - 2, Random.nextFloat() * 4 - 2))
            delay(300)
        }
    }
}
