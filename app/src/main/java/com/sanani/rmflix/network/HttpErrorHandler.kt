package com.sanani.rmflix.network

// lets an endpoint turn some http errors into a normal body, null keeps the error
fun interface HttpErrorHandler<out T> {
    fun handle(code: Int, errorBody: String?): T?

    companion object {
        fun <T> none(): HttpErrorHandler<T> = HttpErrorHandler { _, _ -> null }
    }
}
