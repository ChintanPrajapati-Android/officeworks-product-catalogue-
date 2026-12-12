package com.catalogue.network

import com.catalogue.domain.error.CatalogException
import com.catalogue.network.dto.ApiErrorEnvelopeDto
import java.io.IOException
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class ApiExceptionMapper(private val json: Json) {
    fun toCatalogException(throwable: Throwable): CatalogException {
        return when (throwable) {
            is CatalogException -> throwable
            is IOException -> CatalogException.Network()
            is HttpException -> mapHttpException(throwable)
            else -> CatalogException.Server(throwable.message ?: "Unexpected error.")
        }
    }

    private fun mapHttpException(exception: HttpException): CatalogException {
        val rawBody = exception.response()?.errorBody()?.string()
        val serverMessage = rawBody?.let {
            runCatching { json.decodeFromString<ApiErrorEnvelopeDto>(it).error.message }.getOrNull()
        }

        return when (exception.code()) {
            400 -> CatalogException.Validation(serverMessage ?: "Please check your input.")
            404 -> CatalogException.NotFound(serverMessage ?: "Item not found.")
            else -> CatalogException.Server(serverMessage ?: "Server error (${exception.code()}).")
        }
    }
}

suspend inline fun <T> safeApiCall(
    mapper: ApiExceptionMapper,
    crossinline block: suspend () -> T,
): Result<T> = try {
    Result.success(block())
} catch (throwable: Throwable) {
    Result.failure(mapper.toCatalogException(throwable))
}
