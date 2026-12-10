package ua.kpi.tv33.gas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.kpi.tv33.gas.data.DataExchange
import ua.kpi.tv33.gas.data.Sample
import ua.kpi.tv33.gas.data.SensorType
import ua.kpi.tv33.gas.data.statsByType
import ua.kpi.tv33.gas.data.statsOf

class DataExchangeTest {
    private val samples = listOf(
        Sample(1000L, SensorType.TURBINE_TEMP, 512.34f),
        Sample(2000L, SensorType.GAS_PRESSURE, 31.5f),
        Sample(3000L, SensorType.TURBINE_TEMP, 540f)
    )

    @Test
    fun csvRoundTrip() {
        val res = DataExchange.parseCsv(DataExchange.toCsv(samples))
        assertEquals(3, res.samples.size)
        assertEquals(0, res.skipped)
        assertEquals(SensorType.GAS_PRESSURE, res.samples[1].type)
        assertEquals(512.34f, res.samples[0].value, 0.01f)
    }

    @Test
    fun csvSkipsBrokenLines() {
        val text = "time_ms;sensor;value;unit\n1;CURRENT;1200;А\nабв;CURRENT;1;А\n2;UNKNOWN;5;x\n3;VOLTAGE;10,5;кВ\n"
        val res = DataExchange.parseCsv(text)
        assertEquals(2, res.samples.size)
        assertEquals(2, res.skipped)
        assertEquals(10.5f, res.samples[1].value, 0.001f)
    }

    @Test
    fun jsonRoundTrip() {
        val res = DataExchange.parseJson(DataExchange.toJson(samples, 5000L))
        assertEquals(samples.size, res.samples.size)
        assertEquals(3000L, res.samples[2].time)
        assertEquals(SensorType.TURBINE_TEMP, res.samples[2].type)
    }

    @Test
    fun jsonAcceptsBareArray() {
        val res = DataExchange.parseJson("""[{"time":1,"sensor":"CURRENT","value":900.5}]""")
        assertEquals(1, res.samples.size)
    }

    @Test
    fun brokenJsonGivesError() {
        val res = DataExchange.parse("{ not json")
        assertNotNull(res.error)
        assertTrue(res.samples.isEmpty())
    }

    @Test
    fun parseDetectsFormat() {
        assertEquals(3, DataExchange.parse(DataExchange.toCsv(samples)).samples.size)
        assertEquals(3, DataExchange.parse(DataExchange.toJson(samples, 0L)).samples.size)
    }

    @Test
    fun statsPerSensor() {
        val st = samples.statsByType()
        val temp = st.getValue(SensorType.TURBINE_TEMP)
        assertEquals(2, temp.count)
        assertEquals(512.34f, temp.min, 0.001f)
        assertEquals(540f, temp.max, 0.001f)
        assertEquals(null, statsOf(emptyList()))
    }
}
