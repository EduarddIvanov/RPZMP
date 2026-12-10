package ua.kpi.tv33.gas.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.Process
import android.os.SystemClock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class ResourceSnapshot(
    val cpu: Float,          // частка процесорного часу застосунку, %
    val heapUsedMb: Float,
    val heapMaxMb: Float,
    val sysAvailMb: Float,
    val sysTotalMb: Float,
    val battery: Int,        // %
    val batteryTemp: Float,  // °C
    val charging: Boolean,
    val rxKbs: Float,
    val txKbs: Float,
    val network: String
)

// відсоток використання процесора за інтервал, нормований на кількість ядер
fun cpuPercent(cpuDeltaMs: Long, wallDeltaMs: Long, cores: Int): Float {
    if (wallDeltaMs <= 0 || cores <= 0) return 0f
    return (cpuDeltaMs.toFloat() / wallDeltaMs / cores * 100f).coerceIn(0f, 100f)
}

fun kbPerSec(bytesDelta: Long, wallDeltaMs: Long): Float {
    if (wallDeltaMs <= 0 || bytesDelta < 0) return 0f
    return bytesDelta / 1024f / (wallDeltaMs / 1000f)
}

class ResourceMonitor(private val context: Context) {
    private val cores = Runtime.getRuntime().availableProcessors()

    fun snapshots(periodMs: Long): Flow<ResourceSnapshot> = flow {
        var lastWall = SystemClock.elapsedRealtime()
        var lastCpu = Process.getElapsedCpuTime()
        var lastRx = rxBytes()
        var lastTx = txBytes()
        while (true) {
            delay(periodMs)
            val wall = SystemClock.elapsedRealtime()
            val cpu = Process.getElapsedCpuTime()
            val rx = rxBytes()
            val tx = txBytes()
            val dt = wall - lastWall
            val snap = read(cpuPercent(cpu - lastCpu, dt, cores), kbPerSec(rx - lastRx, dt), kbPerSec(tx - lastTx, dt))
            lastWall = wall; lastCpu = cpu; lastRx = rx; lastTx = tx
            emit(snap)
        }
    }

    private fun read(cpu: Float, rxKbs: Float, txKbs: Float): ResourceSnapshot {
        val rt = Runtime.getRuntime()
        val mem = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(mem)
        val bat: Intent? = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = bat?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = bat?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = bat?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        return ResourceSnapshot(
            cpu = cpu,
            heapUsedMb = (rt.totalMemory() - rt.freeMemory()) / MB,
            heapMaxMb = rt.maxMemory() / MB,
            sysAvailMb = mem.availMem / MB,
            sysTotalMb = mem.totalMem / MB,
            battery = if (level >= 0 && scale > 0) level * 100 / scale else -1,
            batteryTemp = (bat?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f,
            charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL,
            rxKbs = rxKbs,
            txKbs = txKbs,
            network = networkName()
        )
    }

    private fun networkName(): String {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "Немає мережі"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Мобільна мережа"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Інша мережа"
        }
    }

    // статистика по UID може бути недоступна, тоді беремо загальну по пристрою
    private fun rxBytes(): Long =
        TrafficStats.getUidRxBytes(Process.myUid()).takeIf { it != TrafficStats.UNSUPPORTED.toLong() }
            ?: TrafficStats.getTotalRxBytes().coerceAtLeast(0L)

    private fun txBytes(): Long =
        TrafficStats.getUidTxBytes(Process.myUid()).takeIf { it != TrafficStats.UNSUPPORTED.toLong() }
            ?: TrafficStats.getTotalTxBytes().coerceAtLeast(0L)

    private companion object {
        const val MB = 1024f * 1024f
    }
}
