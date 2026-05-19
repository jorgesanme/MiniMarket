package com.jorge.testingandroid.productList.data.remote

import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.productList.data.remote.response.ProductResponse
import com.jorge.testingandroid.productList.data.remote.response.ProductsResponse
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class RemoteDataSourceTest {
    private val server = MockWebServer()
    private lateinit var remoteDataSource: RemoteDataSource
    private lateinit var json: Json


    @Before
    fun setUp() {
        server.start()
        json = Json{
            ignoreUnknownKeys = true
            isLenient= true
            coerceInputValues = true
        }
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        val apiService = retrofit.create(MarketApiService::class.java)
        remoteDataSource = RemoteDataSource(apiService)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `given empty json response, when getProducts, then return empty list`() = runTest {
        //Given
        server.enqueue(MockResponse().setBody("""{"products": []}""").setResponseCode(200))
        //When
        val result = remoteDataSource.getProduct()
        //Then
        assertTrue(result.isSuccess)
        assertEquals(0, result.getOrNull()?.size)
        assertTrue(result.getOrThrow().isEmpty())
    }

    @Test
    fun `given valid json file when getProducts, then return DTOs mapped to domain products`() = runTest {
        //Given
        val jsonResource = ClassLoader.getSystemResource("products_success.json").readText()
        server.enqueue(MockResponse().setBody(jsonResource).setResponseCode(200))
        //When
        val result = remoteDataSource.getProduct()
        //Then
        assertTrue(result.isSuccess)
        assertEquals(40, result.getOrThrow().size)
    }

    @Test
    fun `given serialized product when getProducts, then data matches original object`() = runTest {
        //Given
        val productResponse = ProductResponse(
            id = "id1",
            name = "pan",
            description = "description del pan",
            priceCents = 100,
            category = "panaderia",
            stock = 5,
            imageUrl = "url de la imagen"
        )
        val productsResponse = json.encodeToString(ProductsResponse(listOf(productResponse)))

        server.enqueue(MockResponse().setBody(productsResponse).setResponseCode(200))

        //When
        val result = remoteDataSource.getProduct()

        //Then
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrThrow().size)
        assertEquals("id1", result.getOrThrow().first().id)
    }

    @Test
    fun `given 404 response when getProducts, then return not found Error`() = runTest {
        //Given
        server.enqueue(MockResponse().setResponseCode(404))
        //When
        val result = remoteDataSource.getProduct()
        //Then
        assertTrue(result.isFailure)
        assertEquals(ErrorModel.NotFoundError, result.exceptionOrNull())
    }

    @Test
    fun `given 500 response when getProducts, then return not found Error`() = runTest {
        //Given
        server.enqueue(MockResponse().setResponseCode(500))
        //When
        val result = remoteDataSource.getProduct()
        //Then
        assertTrue(result.isFailure)
        assertEquals(ErrorModel.DatabaseError, result.exceptionOrNull())
    }

    @Test
    fun `given other exception response when getProducts, then return Unknow Error`() = runTest {
        //Given
        server.enqueue(MockResponse().setResponseCode(400))
        //When
        val result = remoteDataSource.getProduct()
        //Then
        assertTrue(result.isFailure)
        assertEquals(ErrorModel.UnknownError("Client Error").message, result.exceptionOrNull()?.message)
    }

    @Test
    fun `given malFormated json when getProducts, then return UnknownError`() = runTest {
        //Given
        server.enqueue(MockResponse().setBody("malFormated json").setResponseCode(200))
        //When
        val result = remoteDataSource.getProduct()
        //Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ErrorModel.UnknownError)
    }

    @Test
    fun `given promotions request when getPromotions then calls correct endpoint`() = runTest {
        //Given
        server.enqueue(MockResponse().setBody("""{"promotions": []}""").setResponseCode(200))
        //When
        remoteDataSource.getPromotions()
        val result = server.takeRequest()
        //Then
        assertEquals("/promotions.json",result.path)
        assertEquals( "GET", result.method)
    }

}