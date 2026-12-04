package com.aac.playnow.data.network

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

sealed interface NetworkError {

    data object NoInternet : NetworkError

    data class Http(
        val code: Int
    ) : NetworkError

    data object InvalidResponse : NetworkError

    data object Unknown : NetworkError
}

fun Throwable.toNetworkError(): NetworkError {
    return when (this) {
        is IOException -> NetworkError.NoInternet
        is HttpException -> NetworkError.Http(code())
        is SerializationException -> NetworkError.InvalidResponse
        else -> NetworkError.Unknown
    }
}