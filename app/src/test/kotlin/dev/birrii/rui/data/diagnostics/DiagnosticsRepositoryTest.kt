package dev.birrii.rui.data.diagnostics

import dev.birrii.rui.data.root.FakeRootManager
import dev.birrii.rui.domain.diagnostics.DiagnosticValue
import dev.birrii.rui.domain.diagnostics.RootState
import dev.birrii.rui.domain.diagnostics.RootStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiagnosticsRepositoryTest {

    @Test
    fun refresh_collectsDeviceInfoAndExposesRootState() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = TestScope(dispatcher)
        val device = FakeDeviceInfoProvider(Result.success(FakeDeviceInfoProvider.sampleDevice()))
        val root = FakeRootManager()
        val repo = DiagnosticsRepository(device, root, scope = scope, now = { 123L })

        scope.advanceUntilIdle()

        val snap = repo.snapshot.value
        assertFalse(snap.isRefreshing)
        assertEquals(123L, snap.lastRefreshMillis)
        assertNull(snap.lastError)
        assertEquals("realme", (snap.deviceInfo.manufacturer as DiagnosticValue.Value).value)
        assertEquals(RootStatus.NOT_CHECKED, snap.rootState.status)
        assertEquals(1, device.calls)
    }

    @Test
    fun refresh_handlesProviderFailureWithoutCrashing() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = TestScope(dispatcher)
        val device = FakeDeviceInfoProvider(Result.failure(IllegalStateException("boom")))
        val root = FakeRootManager()
        val repo = DiagnosticsRepository(device, root, scope = scope, now = { 55L })

        scope.advanceUntilIdle()

        val snap = repo.snapshot.value
        assertFalse(snap.isRefreshing)
        assertEquals(55L, snap.lastRefreshMillis)
        assertEquals("boom", snap.lastError)
        // existing/default device info remains present (unavailable/default), app stays functional
        assertTrue(snap.deviceInfo.model is DiagnosticValue.Unavailable)
    }

    @Test
    fun requestRootAuthorization_delegatesToManager() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = TestScope(dispatcher)
        val device = FakeDeviceInfoProvider(Result.success(FakeDeviceInfoProvider.sampleDevice()))
        val root = FakeRootManager()
        root.nextResult = RootState(status = RootStatus.ROOT_GRANTED, detail = "uid=0")
        val repo = DiagnosticsRepository(device, root, scope = scope, now = { 1L })

        scope.advanceUntilIdle()
        repo.requestRootAuthorization()
        scope.advanceUntilIdle()

        assertEquals(1, root.requestCount)
        assertEquals(RootStatus.ROOT_GRANTED, repo.snapshot.value.rootState.status)
    }
}
