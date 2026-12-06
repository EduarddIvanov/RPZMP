package ua.kpi.tv33.tes

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.kpi.tv33.tes.data.local.ReadingEntity
import ua.kpi.tv33.tes.data.remote.ErrorType
import ua.kpi.tv33.tes.data.remote.NetworkResult

class TesRepositoryTest {

    @Test
    fun `login with correct credentials saves token`() = runTest {
        val repo = testRepository()
        val r = repo.login("operator", "1234")
        assertTrue(r is NetworkResult.Success)
        assertTrue(repo.isLoggedIn)
    }

    @Test
    fun `wrong password returns unauthorized`() = runTest {
        val repo = testRepository()
        val r = repo.login("operator", "0000")
        assertEquals(ErrorType.UNAUTHORIZED, (r as NetworkResult.Error).type)
        assertFalse(repo.isLoggedIn)
    }

    @Test
    fun `units are not available without login`() = runTest {
        val r = testRepository().getUnits()
        assertEquals(ErrorType.UNAUTHORIZED, (r as NetworkResult.Error).type)
    }

    @Test
    fun `units are loaded after login`() = runTest {
        val repo = testRepository()
        repo.login("operator", "1234")
        val r = repo.getUnits()
        assertEquals(6, (r as NetworkResult.Success).data.size)
        assertEquals(6, repo.lastUnits().size)
    }

    @Test
    fun `server error after retries is mapped to SERVER`() = runTest {
        val repo = testRepository(failureRate = 1.0)
        repo.login("operator", "1234")
        val r = repo.getUnits()
        assertEquals(ErrorType.SERVER, (r as NetworkResult.Error).type)
    }

    @Test
    fun `offline mode returns NO_CONNECTION`() = runTest {
        val r = testRepository(online = false).login("operator", "1234")
        assertEquals(ErrorType.NO_CONNECTION, (r as NetworkResult.Error).type)
    }

    @Test
    fun `readings are stored and deleted`() = runTest {
        val repo = testRepository()
        repo.addReading(ReadingEntity(timestamp = 1, unitName = "ГТУ-1", gasFlow = 1.0, heatValue = 34.0, efficiency = 38.0, powerMw = 1.0, co2Tons = 0.1))
        val list = repo.readings().first()
        assertEquals(1, list.size)
        repo.deleteReading(list[0])
        assertTrue(repo.readings().first().isEmpty())
    }
}
