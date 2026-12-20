package dev.birrii.rui.domain.diagnostics

sealed interface DiagnosticValue<out T> {
    data object Unavailable : DiagnosticValue<Nothing>
    data object Loading : DiagnosticValue<Nothing>
    data class Value<T>(val value: T) : DiagnosticValue<T>
    data class Error(val message: String) : DiagnosticValue<Nothing>
}

fun <T> DiagnosticValue<T>.orUnavailable(fallback: String = "Unavailable"): String = when (this) {
    is DiagnosticValue.Value -> value.toString()
    DiagnosticValue.Loading -> "Checking..."
    DiagnosticValue.Unavailable -> fallback
    is DiagnosticValue.Error -> "Unavailable"
}
