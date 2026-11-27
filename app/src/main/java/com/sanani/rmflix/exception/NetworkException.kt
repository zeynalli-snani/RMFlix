package com.sanani.rmflix.exception

// api failures after translation at the repository boundary
sealed class NetworkException(message: String) : Exception(message) {
    class Http(val code: Int) : NetworkException("http error $code")
    class Connection : NetworkException("connection failed")
    class SecureConnection : NetworkException("secure connection failed")
    class Timeout : NetworkException("request timed out")
    class Decoding : NetworkException("response could not be decoded")
    class Unknown : NetworkException("unexpected network failure")
}
