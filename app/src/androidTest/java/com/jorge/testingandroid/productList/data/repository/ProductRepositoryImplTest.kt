package com.jorge.testingandroid.productList.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jorge.testingandroid.core.mockwebserver.MockWebServerURLHolder
import com.jorge.testingandroid.core.mockwebserver.rules.MockWebServerRule
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject


@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ProductRepositoryImplTest {
    @get:Rule(order = 0)
    val mockWebServerRule = MockWebServerRule()
    @get:Rule(order = 1)
    val hiltRule = HiltAndroidRule(this)
    @Inject
    lateinit var productRepository: ProductRepository

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @After
    fun tearDown() {
        MockWebServerURLHolder.baseUrl = "http://localhost:8080"
    }

    private val productJson = """
        {"products": [
    {"id": "p1","name": "Leche","category": "Dairy","priceCents": 120,"stock": 0,"imageUrl": ""},
    {"id": "p2","name": "Huevos Camperos (12u)","category": "Dairy","priceCents": 310,"stock": 8, "imageUrl": ""}
    ]}
    """.trimIndent()

    private val productJsonUpdated = """
        {"products": [{"id": "p1","name": "Leche destanada","category": "Dairy","priceCents": 240,"stock": 10,"imageUrl": ""}]}
    """.trimIndent()

    @Test
    fun givenValidProductsJson_whenRefreshIsCalled_thenDatabaseEmitProductsFromRoom()= runTest {
        //Given
        mockWebServerRule.server.enqueue(MockResponse().setBody(productJson).setResponseCode(200))
        //When
        productRepository.refreshProducts()
        //Then
        val products = productRepository.getProducts().first()
        assertTrue(products.isNotEmpty())
        assertEquals(2, products.size)
        assertEquals("Leche", products.find { it.id == "p1"  }?.name)
    }

    @Test
    fun givenEmptyProductsJson_whenRefreshIsCalled_thenDatabaseEmitEmptyList()= runTest {
        //Given
        mockWebServerRule.server.enqueue(MockResponse().setBody("""{"products":[]}""").setResponseCode(200))
        //When
        productRepository.refreshProducts()
        //Then
        val products = productRepository.getProducts().first()
        assertTrue(products.isEmpty())
    }

    @Test
    fun givenProductsJson_whenRefreshAndGetProductByIdIsCalled_thenReturnsCorrectProduct()= runTest {
        //Given
        mockWebServerRule.server.enqueue(MockResponse().setBody(productJson).setResponseCode(200))
        //When
        productRepository.refreshProducts()
        //Then
        val product = productRepository.getProductById("p1").first()
        assertNotNull(productJson)
        assertEquals("Leche", product?.name)
    }

    @Test(expected = Exception::class)
    fun givenServerReturns500_whenRefreshIsCalled_thenItThrowsException()= runTest {
        //Given
        mockWebServerRule.server.enqueue(MockResponse().setResponseCode(500))
        //When
        productRepository.refreshProducts()
        //Then  Exception is thrown
    }

    @Test
    fun givenCachedProducts_whenRefreshWithNewProducts_thenFlowEmitsUpdatedData()= runTest {
        //Given
        mockWebServerRule.server.enqueue(MockResponse().setBody(productJson).setResponseCode(200))
        productRepository.refreshProducts()
        //When
        mockWebServerRule.server.enqueue(MockResponse().setBody(productJsonUpdated).setResponseCode(200))
        productRepository.refreshProducts()

        //Then
        val products = productRepository.getProducts().first()
        assertTrue(products.isNotEmpty())
        assertEquals("Leche destanada",products.find { it.id == "p1" }?.name)
        assertEquals(2.4,products.find { it.id == "p1" }?.price)
    }

    @Test
    fun givenProductsEndPoint_whenRefreshIsCalled_thenRequestIsGetToCorrectPath()= runTest {
        //Given
        mockWebServerRule.server.enqueue(MockResponse().setBody(productJson).setResponseCode(200))
        //When
        productRepository.refreshProducts()
        //Then
        val request = mockWebServerRule.server.takeRequest()
        assertEquals("GET", request.method)
        assertTrue( request.path?.contains("/products") == true)
    }
}