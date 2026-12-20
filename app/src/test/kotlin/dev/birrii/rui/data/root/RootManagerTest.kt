package dev.birrii.rui.data.root

import dev.birrii.rui.domain.diagnostics.RootStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RootManagerTest {
    @Test
    fun requestAuthorization_transitionsThroughCheckingToGranted() = runTest {
        val fake = FakeRootManager()
        fake.nextResult = dev.birrii.rui.domain.diagnostics.RootState(
            status = RootStatus.ROOT_GRANTED,
            detail = "uid=0(root)",
            checkedAtMillis = 1L,
        )

        fake.requestAuthorization()
        advanceUntilIdle()

        assertEquals(1, fake.requestCount)
        assertEquals(RootStatus.ROOT_GRANTED, fake.state.value.status)
        assertEquals("uid=0(root)", fake.state.value.detail)
    }

    @Test
    fun requestAuthorization_reportsDeniedUnavailableTimeoutAndError() = runTest {
        val fake = FakeRootManager()

        fake.nextResult = dev.birrii.rui.domain.diagnostics.RootState(status = RootStatus.PERMISSION_DENIED)
        fake.requestAuthorization(); advanceUntilIdle()
        assertEquals(RootStatus.PERMISSION_DENIED, fake.state.value.status)

        fake.nextResult = dev.birrii.rui.domain.diagnostics.RootState(status = RootStatus.ROOT_UNAVAILABLE)
        fake.requestAuthorization(); advanceUntilIdle()
        assertEquals(RootStatus.ROOT_UNAVAILABLE, fake.state.value.status)

        fake.nextResult = dev.birrii.rui.domain.diagnostics.RootState(status = RootStatus.TIMEOUT)
        fake.requestAuthorization(); advanceUntilIdle()
        assertEquals(RootStatus.TIMEOUT, fake.state.value.status)

        fake.nextResult = dev.birrii.rui.domain.diagnostics.RootState(status = RootStatus.ERROR, detail = "boom")
        fake.requestAuthorization(); advanceUntilIdle()
        assertEquals(RootStatus.ERROR, fake.state.value.status)
        assertEquals("boom", fake.state.value.detail)
    }
}
