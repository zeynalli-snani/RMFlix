package com.sanani.rmflix.network

import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import com.sanani.rmflix.data.model.NetworkErrorDataModel
import com.sanani.rmflix.data.model.NetworkResultDataModel
import retrofit2.Response
import java.io.IOException
import java.io.InterruptedIOException
import javax.inject.Inject
import javax.net.ssl.SSLException
import kotlin.coroutines.cancellation.CancellationException

class ApiResponseHandler @Inject constructor() {

    suspend fun <T : Any> handle(
        errorHandler: HttpErrorHandler<T> = HttpErrorHandler.none(),
        call: suspend () -> Response<T>,
    ): NetworkResultDataModel<T> = try {
        call().toResult(errorHandler)
    } catch (e: CancellationException) {
        // cancellation must reach the caller untouched
        throw e
    } catch (e: Exception) {
        NetworkResultDataModel.Failure(e.toNetworkError())
    }

    private fun <T : Any> Response<T>.toResult(errorHandler: HttpErrorHandler<T>): NetworkResultDataModel<T> {
        if (isSuccessful) {
            val body = body() ?: return NetworkResultDataModel.Failure(NetworkErrorDataModel.Decoding)
            return NetworkResultDataModel.Success(body)
        }
        val replacement = errorHandler.handle(code(), errorBody()?.string())
        return if (replacement != null) {
            NetworkResultDataModel.Success(replacement)
        } else {
            NetworkResultDataModel.Failure(NetworkErrorDataModel.Http(code()))
        }
    }

    // order matters, the specific io exceptions come before plain IOException
    private fun Exception.toNetworkError(): NetworkErrorDataModel = when (this) {
        is InterruptedIOException -> NetworkErrorDataModel.Timeout
        is SSLException -> NetworkErrorDataModel.Tls
        is MalformedJsonException, is JsonParseException -> NetworkErrorDataModel.Decoding
        is IOException -> NetworkErrorDataModel.Connection
        else -> NetworkErrorDataModel.Unknown
    }
}
