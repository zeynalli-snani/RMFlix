package com.sanani.rmflix.network

import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import com.sanani.rmflix.data.model.NetworkFailureDataModel
import com.sanani.rmflix.data.model.NetworkResultDataModel
import retrofit2.Response
import java.io.IOException
import java.io.InterruptedIOException
import javax.net.ssl.SSLException
import kotlin.coroutines.cancellation.CancellationException

// runs a retrofit call, onHttpError lets an endpoint turn an http error into a normal body
suspend fun <T : Any> handleRetrofitCall(
    onHttpError: (code: Int, errorBody: String?) -> T? = { _, _ -> null },
    call: suspend () -> Response<T>,
): NetworkResultDataModel<T> = try {
    val response = call()
    val body = response.body()
    when {
        response.isSuccessful && body != null -> NetworkResultDataModel.Success(body)
        response.isSuccessful -> NetworkResultDataModel.Failure(NetworkFailureDataModel.Decoding)
        else -> onHttpError(response.code(), response.errorBody()?.string())
            ?.let { NetworkResultDataModel.Success(it) }
            ?: NetworkResultDataModel.Failure(NetworkFailureDataModel.Http(response.code()))
    }
} catch (e: CancellationException) {
    // cancellation must reach the caller untouched
    throw e
} catch (e: Exception) {
    // order matters, the specific io exceptions come before plain IOException
    val failure = when (e) {
        is InterruptedIOException -> NetworkFailureDataModel.Timeout
        is SSLException -> NetworkFailureDataModel.Tls
        is MalformedJsonException, is JsonParseException -> NetworkFailureDataModel.Decoding
        is IOException -> NetworkFailureDataModel.Connection
        else -> NetworkFailureDataModel.Unknown
    }
    NetworkResultDataModel.Failure(failure)
}
