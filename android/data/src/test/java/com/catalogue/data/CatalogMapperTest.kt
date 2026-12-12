package com.catalogue.data

import com.catalogue.data.mapper.toDomain
import com.catalogue.domain.error.CatalogException
import com.catalogue.network.ApiExceptionMapper
import com.catalogue.network.dto.ProductDto
import com.catalogue.network.dto.RatingDto
import java.io.IOException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class CatalogMapperTest {

    private val mapper = ApiExceptionMapper(Json { ignoreUnknownKeys = true })

    @Test
    fun `maps ProductDto to domain Product accurately`() {
        val dto = ProductDto(
            id = 42,
            title = "Desk Lamp",
            price = 34.5,
            description = "LED adjustable lamp",
            category = "home office",
            imageUrl = "https://example.com/lamp.png",
            rating = RatingDto(rate = 4.4, count = 72),
        )

        val domain = dto.toDomain()

        assertEquals(42, domain.id)
        assertEquals("Desk Lamp", domain.title)
        assertEquals(34.5, domain.price, 0.001)
        assertEquals(4.4, domain.rating.rate, 0.001)
        assertEquals(72, domain.rating.count)
    }

    @Test
    fun `maps IOException to CatalogException Network`() {
        val mapped = mapper.toCatalogException(IOException("timeout"))
        assertTrue(mapped is CatalogException.Network)
    }

    @Test
    fun `maps HTTP 404 envelope to CatalogException NotFound with server message`() {
        val errorJson = """{"error":{"code":"PRODUCT_NOT_FOUND","message":"Product 99 missing"}}"""
        val response = Response.error<Any>(
            404,
            errorJson.toResponseBody("application/json".toMediaType()),
        )
        val mapped = mapper.toCatalogException(HttpException(response))

        assertTrue(mapped is CatalogException.NotFound)
        assertEquals("Product 99 missing", mapped.message)
    }
}
