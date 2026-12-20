package dev.birrii.rui.domain.diagnostics

enum class RootStatus {
    NOT_CHECKED,
    CHECKING,
    ROOT_UNAVAILABLE,
    PERMISSION_DENIED,
    ROOT_GRANTED,
    TIMEOUT,
    ERROR,
}

data class RootState(
    val status: RootStatus = RootStatus.NOT_CHECKED,
    val detail: String? = null,
    val checkedAtMillis: Long? = null,
) {
    val isChecking: Boolean get() = status == RootStatus.CHECKING
    val isGranted: Boolean get() = status == RootStatus.ROOT_GRANTED

    fun label(): String = when (status) {
        RootStatus.NOT_CHECKED -> "Not checked"
        RootStatus.CHECKING -> "Checking..."
        RootStatus.ROOT_UNAVAILABLE -> "Root unavailable"
        RootStatus.PERMISSION_DENIED -> "Permission denied"
        RootStatus.ROOT_GRANTED -> "Root granted"
        RootStatus.TIMEOUT -> "Timeout"
        RootStatus.ERROR -> "Error"
    }
}
