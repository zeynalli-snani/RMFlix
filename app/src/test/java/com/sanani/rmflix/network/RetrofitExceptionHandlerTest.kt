package com.sanani.rmflix.network

import com.google.gson.JsonSyntaxException
import com.sanani.rmflix.data.model.NetworkFailureDataModel
import com.sanani.rmflix.data.model.NetworkResultDataModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

class RetrofitExceptionHandlerTest {

    private suspend fun failureFor(error: Exception): NetworkFailureDataModel =
        (handleRetrofitCall<String> { throw error } as NetworkResultDataModel.Failure).failure

    @Test
    fun successfulBodyIsReturned() = runTest {
        assertEquals(NetworkResultDataModel.Success("body"), handleRetrofitCall { Response.success("body") })
    }

    @Test
    fun httpErrorKeepsItsCode() = runTest {
        val result = handleRetrofitCall<String> { Response.error(500, "oops".toResponseBody()) }
        assertEquals(NetworkResultDataModel.Failure(NetworkFailureDataModel.Http(500)), result)
    }

    // checking that an endpoint can turn its own 404 into a normal result
    @Test
    fun endpointHandlerCanReplaceAnError() = runTest {
        val result = handleRetrofitCall(
            onHttpError = { code, body -> if (code == 404 && body?.contains("There is nothing here") == true) "empty" else null },
        ) {
            Response.error(404, """{"error":"There is nothing here"}""".toResponseBody())
        }

        assertEquals(NetworkResultDataModel.Success("empty"), result)
    }

    @Test
    fun failuresAreClassified() = runTest {
        assertEquals(NetworkFailureDataModel.Connection, failureFor(UnknownHostException()))
        assertEquals(NetworkFailureDataModel.Connection, failureFor(IOException()))
        assertEquals(NetworkFailureDataModel.Timeout, failureFor(SocketTimeoutException()))
        assertEquals(NetworkFailureDataModel.Tls, failureFor(SSLHandshakeException("bad cert")))
        assertEquals(NetworkFailureDataModel.Decoding, failureFor(JsonSyntaxException("bad json")))
        assertEquals(NetworkFailureDataModel.Unknown, failureFor(IllegalStateException()))
    }

    @Test
    fun cancellationIsNotSwallowed() = runTest {
        try {
            handleRetrofitCall<String> { throw CancellationException("cancelled") }
            fail("cancellation should propagate")
        } catch (e: CancellationException) {
            assertEquals("cancelled", e.message)
        }
    }
}
