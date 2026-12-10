package ua.kpi.tv33.gas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.kpi.tv33.gas.data.ReportRow
import ua.kpi.tv33.gas.data.ResourceSnapshot
import ua.kpi.tv33.gas.data.SensorType
import ua.kpi.tv33.gas.data.SortMode
import ua.kpi.tv33.gas.data.cpuPercent
import ua.kpi.tv33.gas.data.kbPerSec
import ua.kpi.tv33.gas.ui.MonitorState

class MonitorStateTest {
    private fun snapshot(battery: Int, charging: Boolean) = ResourceSnapshot(
        cpu = 5f, heapUsedMb = 10f, heapMaxMb = 256f, sysAvailMb = 1000f, sysTotalMb = 4000f,
        battery = battery, batteryTemp = 30f, charging = charging, rxKbs = 0f, txKbs = 0f, network = "Wi-Fi"
    )

    @Test
    fun ratioAndAlarm() {
        val s = MonitorState(latest = mapOf(SensorType.TURBINE_TEMP to 650f))
        assertEquals(0.875f, s.ratio(SensorType.TURBINE_TEMP), 0.001f)
        assertTrue(s.isAlarm(SensorType.TURBINE_TEMP))
        assertFalse(s.isAlarm(SensorType.GAS_PRESSURE))
    }

    @Test
    fun filterOnlyAlarm() {
        val s = MonitorState(
            latest = mapOf(SensorType.TURBINE_TEMP to 650f, SensorType.GAS_PRESSURE to 20f),
            onlyAlarm = true
        )
        assertEquals(listOf(SensorType.TURBINE_TEMP), s.visible())
    }

    @Test
    fun sortByValue() {
        val s = MonitorState(
            latest = mapOf(SensorType.CURRENT to 100f, SensorType.GAS_PRESSURE to 30f),
            selected = setOf(SensorType.CURRENT, SensorType.GAS_PRESSURE),
            sort = SortMode.VALUE
        )
        assertEquals(SensorType.CURRENT, s.visible().first())
    }

    @Test
    fun powerSaveWhenBatteryLow() {
        assertTrue(MonitorState(resources = snapshot(15, false)).powerSave)
        assertFalse(MonitorState(resources = snapshot(15, true)).powerSave)
        assertFalse(MonitorState(resources = snapshot(15, false), autoSave = false).powerSave)
        assertTrue(MonitorState(resources = snapshot(90, false), manualSave = true).powerSave)
    }

    @Test
    fun cpuAndTrafficMath() {
        assertEquals(25f, cpuPercent(500, 1000, 2), 0.01f)
        assertEquals(100f, cpuPercent(5000, 1000, 2), 0.01f)
        assertEquals(0f, cpuPercent(10, 0, 4), 0f)
        assertEquals(2f, kbPerSec(4096, 2000), 0.01f)
        assertEquals(0f, kbPerSec(-1, 1000), 0f)
    }

    @Test
    fun reportRowStatus() {
        val t = SensorType.TURBINE_TEMP
        assertEquals("Немає даних", ReportRow(t, null, null, 600f, emptyList()).status)
        assertEquals("Норма", ReportRow(t, 500f, null, 600f, emptyList()).status)
        assertEquals("Перевищення", ReportRow(t, 650f, null, 600f, emptyList()).status)
    }
}
