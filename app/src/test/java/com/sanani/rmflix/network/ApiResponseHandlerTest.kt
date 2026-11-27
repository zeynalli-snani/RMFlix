package com.sanani.rmflix.network

import com.google.gson.JsonSyntaxException
import com.sanani.rmflix.data.model.NetworkErrorDataModel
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

class ApiResponseHandlerTest {

    private val handler = ApiResponseHandler()

    private suspend fun failureFor(error: Exception): NetworkErrorDataModel =
        (handler.handle<String> { throw error } as NetworkResultDataModel.Failure).error

    @Test
    fun successfulBodyIsReturned() = runTest {
        assertEquals(NetworkResultDataModel.Success("body"), handler.handle { Response.success("body") })
    }

    @Test
    fun httpErrorKeepsItsCode() = runTest {
        val result = handler.handle<String> { Response.error(500, "oops".toResponseBody()) }
        assertEquals(NetworkResultDataModel.Failure(NetworkErrorDataModel.Http(500)), result)
    }

    // checking that an endpoint can turn its own 404 into a normal result
    @Test
    fun endpointHandlerCanReplaceAnError() = runTest {
        val notFoundAsEmpty = HttpErrorHandler { code, body -> if (code == 404 && body?.contains("There is nothing here") == true) "empty" else null }

        val result = handler.handle(notFoundAsEmpty) {
            Response.error(404, """{"error":"There is nothing here"}""".toResponseBody())
        }

        assertEquals(NetworkResultDataModel.Success("empty"), result)
    }

    @Test
    fun failuresAreClassified() = runTest {
        assertEquals(NetworkErrorDataModel.Connection, failureFor(UnknownHostException()))
        assertEquals(NetworkErrorDataModel.Connection, failureFor(IOException()))
        assertEquals(NetworkErrorDataModel.Timeout, failureFor(SocketTimeoutException()))
        assertEquals(NetworkErrorDataModel.Tls, failureFor(SSLHandshakeException("bad cert")))
        assertEquals(NetworkErrorDataModel.Decoding, failureFor(JsonSyntaxException("bad json")))
        assertEquals(NetworkErrorDataModel.Unknown, failureFor(IllegalStateException()))
    }

    @Test
    fun cancellationIsNotSwallowed() = runTest {
        try {
            handler.handle<String> { throw CancellationException("cancelled") }
            fail("cancellation should propagate")
        } catch (e: CancellationException) {
            assertEquals("cancelled", e.message)
        }
    }
}
