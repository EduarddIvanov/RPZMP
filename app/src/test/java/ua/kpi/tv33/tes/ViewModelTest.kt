package ua.kpi.tv33.tes

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ua.kpi.tv33.tes.data.remote.model.PowerUnit
import ua.kpi.tv33.tes.data.remote.model.UnitStatus
import ua.kpi.tv33.tes.data.sensor.Reading
import ua.kpi.tv33.tes.data.sensor.SensorType
import ua.kpi.tv33.tes.data.sensor.SortMode
import ua.kpi.tv33.tes.ui.viewmodel.AuthViewModel
import ua.kpi.tv33.tes.ui.viewmodel.JournalViewModel
import ua.kpi.tv33.tes.ui.viewmodel.MonitorViewModel
import ua.kpi.tv33.tes.ui.viewmodel.UnitSort
import ua.kpi.tv33.tes.ui.viewmodel.UnitsViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `auth view model logs in`() = runTest {
        val vm = AuthViewModel(testRepository())
        vm.onLogin("operator")
        vm.onPassword("1234")
        vm.submit()
        advanceUntilIdle()
        assertTrue(vm.state.value.loggedIn)
    }

    @Test
    fun `auth view model requires both fields`() {
        val vm = AuthViewModel(testRepository())
        vm.submit()
        assertNotNull(vm.state.value.error)
    }

    @Test
    fun `units search, filter and sort`() {
        val units = listOf(
            PowerUnit(1, "ГТУ-2", "Газова турбіна", 160.0, 0.0, UnitStatus.RESERVE),
            PowerUnit(2, "ГТУ-1", "Газова турбіна", 160.0, 150.0, UnitStatus.RUNNING),
            PowerUnit(3, "ПТ-1", "Парова турбіна", 110.0, 99.0, UnitStatus.RUNNING)
        )
        val byName = UnitsViewModel.filterUnits(units, "", UnitSort.NAME, null)
        assertEquals(listOf("ГТУ-1", "ГТУ-2", "ПТ-1"), byName.map { it.name })

        val running = UnitsViewModel.filterUnits(units, "", UnitSort.LOAD, UnitStatus.RUNNING)
        assertEquals(listOf("ГТУ-1", "ПТ-1"), running.map { it.name })

        val search = UnitsViewModel.filterUnits(units, "парова", UnitSort.NAME, null)
        assertEquals(listOf("ПТ-1"), search.map { it.name })
    }

    @Test
    fun `units view model loads list after login`() = runTest {
        val repo = testRepository()
        repo.login("operator", "1234")
        val vm = UnitsViewModel(repo)
        advanceUntilIdle()
        assertEquals(6, vm.visible.value.size)
        assertNull(vm.state.value.error)
    }

    @Test
    fun `journal rejects invalid form and saves valid one`() = runTest {
        val dao = InMemoryReadingDao()
        val vm = JournalViewModel(testRepository(readingDao = dao), now = { 1000L })

        vm.save()
        assertNotNull(vm.form.value.validation.gasFlowError)
        assertTrue(dao.items.value.isEmpty())

        vm.update { it.copy(gasFlow = "36000", heatValue = "34", efficiency = "38") }
        vm.save()
        advanceUntilIdle()
        assertEquals(1, dao.items.value.size)
        assertEquals(129.2, dao.items.value[0].powerMw, 1e-9)
        assertTrue(vm.form.value.saved)
    }

    @Test
    fun `monitor raises alarm once and throttles notifications`() = runTest {
        var time = 100_000L
        val notifier = RecordingNotifier()
        val alarms = InMemoryAlarmDao()
        val vm = MonitorViewModel(emptyFlow(), notifier, testRepository(alarmDao = alarms), now = { time })

        vm.onReading(Reading(SensorType.TURBINE_TEMP, 650f))
        time += 1000
        vm.onReading(Reading(SensorType.TURBINE_TEMP, 660f))
        advanceUntilIdle()

        assertTrue(vm.state.value.isAlarm(SensorType.TURBINE_TEMP))
        assertEquals(1, notifier.calls.size)
        assertEquals(1, alarms.items.value.size)

        time += 11_000
        vm.onReading(Reading(SensorType.TURBINE_TEMP, 670f))
        assertEquals(2, notifier.calls.size)
    }

    @Test
    fun `monitor filters and sorts sensors`() {
        val vm = MonitorViewModel(emptyFlow(), RecordingNotifier(), testRepository(), now = { 0L })
        vm.onReading(Reading(SensorType.GAS_PRESSURE, 45f))
        vm.onReading(Reading(SensorType.VOLTAGE, 10f))
        vm.setOnlyAlarm(true)
        assertEquals(listOf(SensorType.GAS_PRESSURE), vm.state.value.visible())

        vm.setOnlyAlarm(false)
        vm.toggle(SensorType.CURRENT)
        vm.setSort(SortMode.LOAD)
        val list = vm.state.value.visible()
        assertTrue(SensorType.CURRENT !in list)
        assertEquals(SensorType.GAS_PRESSURE, list.first())
    }
}
