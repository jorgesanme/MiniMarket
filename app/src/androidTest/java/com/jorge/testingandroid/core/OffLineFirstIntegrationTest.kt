package com.jorge.testingandroid.core

import com.jorge.testingandroid.core.data.local.localDataBase.MarketDatabase
import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.core.mockwebserver.MarketApiDispatcher
import com.jorge.testingandroid.core.mockwebserver.MockWebServerURLHolder
import com.jorge.testingandroid.core.mockwebserver.ProductErrorDispatcher
import com.jorge.testingandroid.core.mockwebserver.rules.MockWebServerRule
import com.jorge.testingandroid.core.utils.asAsset
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject
import kotlin.test.assertFailsWith


@HiltAndroidTest
class OffLineFirstIntegrationTest {

    companion object{
        const val DEFAULT_PRODUCT_ASSET = "product_default_list.json"
        const val UPDATED_PRODUCT_ASSET = "product_updated_list.json"
        const val DEFAULT_PRODUCT_SIZE = 3
        const val UPDATED_PRODUCT_SIZE = 2
    }

    @get:Rule(0)
    val mockWebServerRule = MockWebServerRule()

    @get:Rule(1)
    var hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var db: MarketDatabase

    @Inject
    lateinit var productRepository: ProductRepository

    @Before
    fun setUp() = runTest {
        hiltRule.inject()
        db.clearAllTables()
    }

    @After
    fun tearDown() {
        MockWebServerURLHolder.baseUrl = "http://localhost:8080"
    }

    @Test
    fun giveSuccessfulRefresh_whenGetProducts_thenRoomContainsRemoteProducts() = runTest {
        //Given
        serveProductsFromAsset(DEFAULT_PRODUCT_ASSET)
        productRepository.refreshProducts()
        //When
        val cachedProducts= productRepository.getProducts().first{ products ->
            products.size == DEFAULT_PRODUCT_SIZE
        }
        //Then
        assertEquals(DEFAULT_PRODUCT_SIZE, cachedProducts.size)
        assertEquals("p1", productRepository.getProducts().first().first().id)
        assertEquals("p2", productRepository.getProducts().first()[1].id)
        assertEquals("p3", productRepository.getProducts().first()[2].id)
    }

    @Test
    fun givenEmptyCacheDBAndFailedRefresh_whenGetProducts_thenReturnEmptyList()= runTest {
        //Given
        serveProductsError()
        //When
        assertFailsWith<ErrorModel.DatabaseError> { productRepository.refreshProducts() }
        val products = productRepository.getProducts().first { it.isEmpty() }
        //Then
        assertTrue(products.isEmpty())
    }

    @Test
    fun givenCachedAndFailedRefresh_whenGetProducts_thenReturnPreviousCachedProducts()= runTest {
        //Given
        serveProductsFromAsset(DEFAULT_PRODUCT_ASSET)
        //When
        productRepository.refreshProducts()
        productRepository.getProducts().first { it.size == DEFAULT_PRODUCT_SIZE }
        serveProductsError()
        assertFailsWith<ErrorModel.DatabaseError> { productRepository.refreshProducts() }
        val cachedProducts = productRepository.getProducts().first { products ->
            products.size == DEFAULT_PRODUCT_SIZE
        }
        //Then
        assertEquals(DEFAULT_PRODUCT_SIZE, cachedProducts.size)
        assertEquals("p1", cachedProducts.first().id)
    }

    @Test
    fun givenCachedProducts_whenRefreshWithNewPayload_thenUpdateProducts()= runTest {
        //Given
        serveProductsFromAsset(DEFAULT_PRODUCT_ASSET)
        productRepository.refreshProducts()
        productRepository.getProducts().first { it.size == DEFAULT_PRODUCT_SIZE }
        //When
        serveProductsFromAsset(UPDATED_PRODUCT_ASSET)
        productRepository.refreshProducts()
        //Then
        val updatedProducts = productRepository.getProducts().first { products ->
            products.size == UPDATED_PRODUCT_SIZE
        }
        assertEquals(UPDATED_PRODUCT_SIZE, updatedProducts.size)
        assertEquals("p4", updatedProducts.first().id)
        assertEquals(3.10, updatedProducts[1].price)
    }


    private fun serveProductsFromAsset(assetName: String) {
        mockWebServerRule.server.dispatcher = MarketApiDispatcher(
            productJson = assetName.asAsset()
        )
    }

    private fun serveProductsError(){
        mockWebServerRule.server.dispatcher = ProductErrorDispatcher()
    }
}