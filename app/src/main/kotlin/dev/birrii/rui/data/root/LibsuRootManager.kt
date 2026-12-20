package dev.birrii.rui.data.root

import com.topjohnwu.superuser.Shell
import dev.birrii.rui.domain.diagnostics.RootState
import dev.birrii.rui.domain.diagnostics.RootStatus
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class LibsuRootManager(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val timeoutMs: Long = 12_000L,
) : RootManager {

    private val _state = MutableStateFlow(RootState())
    override val state: StateFlow<RootState> = _state.asStateFlow()

    private val configured = AtomicBoolean(false)
    private var requestJob: Job? = null

    override fun requestAuthorization() {
        if (_state.value.isChecking) return
        requestJob = scope.launch {
            _state.value = RootState(status = RootStatus.CHECKING)
            val result = try {
                withContext(ioDispatcher) { checkRoot() }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                RootState(
                    status = RootStatus.ERROR,
                    detail = t.message?.take(120) ?: "Root check failed.",
                    checkedAtMillis = System.currentTimeMillis(),
                )
            }
            _state.value = result
        }
    }

    private suspend fun checkRoot(): RootState {
        configureOnce()
        val shell = withTimeoutOrNull(timeoutMs) { awaitMainShell() }
            ?: return RootState(
                status = RootStatus.TIMEOUT,
                detail = "Root authorization timed out.",
                checkedAtMillis = System.currentTimeMillis(),
            )

        return try {
            evaluateShell(shell)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            RootState(
                status = RootStatus.ERROR,
                detail = t.message?.take(120) ?: "Root check failed.",
                checkedAtMillis = System.currentTimeMillis(),
            )
        }
    }

    private fun evaluateShell(shell: Shell): RootState {
        val now = System.currentTimeMillis()
        if (shell.isRoot) {
            val idResult = runReadOnly(shell, "id")
            val output = idResult.stdout.firstOrNull().orEmpty()
            val authorized = idResult.success && output.contains("uid=0")
            return if (authorized) {
                RootState(
                    status = RootStatus.ROOT_GRANTED,
                    detail = output.ifBlank { "Root shell authorized." },
                    checkedAtMillis = now,
                )
            } else {
                RootState(
                    status = RootStatus.ERROR,
                    detail = "Root shell reported but authorization could not be verified.",
                    checkedAtMillis = now,
                )
            }
        }

        // Not root: distinguish unavailable vs denied without prompting again.
        val suProbe = runReadOnly(shell, "command -v su || which su")
        val suFound = suProbe.success && suProbe.stdout.any { it.contains("su") }
        return if (suFound) {
            RootState(
                status = RootStatus.PERMISSION_DENIED,
                detail = "Root permission was denied or not granted.",
                checkedAtMillis = now,
            )
        } else {
            RootState(
                status = RootStatus.ROOT_UNAVAILABLE,
                detail = "No root shell is available on this device.",
                checkedAtMillis = now,
            )
        }
    }

    private fun configureOnce() {
        if (configured.compareAndSet(false, true)) {
            Shell.enableVerboseLogging = false
            Shell.setDefaultBuilder(
                Shell.Builder.create().setTimeout((timeoutMs / 1000L).coerceAtLeast(1L))
            )
        }
    }

    private suspend fun awaitMainShell(): Shell {
        val cached = Shell.getCachedShell()
        if (cached != null) return cached
        return suspendCancellableCoroutine { cont ->
            Shell.getShell { shell ->
                if (cont.isActive) cont.resume(shell)
            }
        }
    }

    private fun runReadOnly(shell: Shell, command: String): CommandOutcome {
        val result = shell.newJob().add(command).exec()
        return CommandOutcome(
            success = result.isSuccess,
            stdout = result.out,
            stderr = result.err,
        )
    }

    private data class CommandOutcome(
        val success: Boolean,
        val stdout: List<String>,
        val stderr: List<String>,
    )
}
