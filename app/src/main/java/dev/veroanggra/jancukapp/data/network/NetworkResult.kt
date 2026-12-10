package dev.veroanggra.jancukapp.data.network

import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

/** Uniform outcome for anything that crosses the network (Gemini, Google Forms). */
sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : NetworkResult<Nothing>
}

private const val NETWORK_TIMEOUT_MS = 20_000L

/**
 * Bounds every network boundary call so a stuck underlying client (e.g. the
 * Firebase AI SDK retrying an invalid App Check token internally) surfaces
 * as a clear error instead of leaving the UI spinning forever.
 */
suspend fun <T> networkCall(block: suspend () -> T): NetworkResult<T> = try {
    NetworkResult.Success(withTimeout(NETWORK_TIMEOUT_MS) { block() })
} catch (e: TimeoutCancellationException) {
    NetworkResult.Error("Kelamaan ga mbales, jaringane kayane angel", e)
} catch (e: Exception) {
    NetworkResult.Error(e.message ?: "Unknown network error", e)
}
