package com.creditchek.approval_android.core.network

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Runs an API call and turns failures into a [Result] whose message can be shown
 * to the customer: the server's `message` (or `error`) when there is one, otherwise
 * a friendly network / timeout message.
 */
internal inline fun <T> safeApiCall(operationName: String, block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: HttpException) {
    val message = extractApiErrorMessage(e.response()?.errorBody()?.string())
    Result.failure(Exception(message ?: "$operationName failed (${e.code()})"))
} catch (e: SocketTimeoutException) {
    Result.failure(Exception("The request timed out. Please check your connection and try again."))
} catch (e: IOException) {
    Result.failure(Exception("Network error. Please check your connection and try again."))
} catch (e: Exception) {
    Result.failure(e)
}

/** Reads `message`, then `error`, from a JSON error body. */
internal fun extractApiErrorMessage(errorJson: String?): String? = runCatching {
    if (errorJson.isNullOrBlank()) return@runCatching null
    val json = JSONObject(errorJson)
    json.optString("message").takeIf { it.isNotBlank() }
        ?: json.optString("error").takeIf { it.isNotBlank() }
}.getOrNull()
