package com.jorge.testingandroid.cart.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.core.mockwebserver.MockWebServerURLHolder
import com.jorge.testingandroid.core.mockwebserver.rules.MockWebServerRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class CartRepositoryImplTest {
    @get:Rule(0)
    val mockWebServerRule = MockWebServerRule()
    @get:Rule(1)
    val hiltRule = HiltAndroidRule(this)
    @Inject
    lateinit var cartRepository: CartRepository

    @Before
    fun setUp() = runTest {
        hiltRule.inject()

        cartRepository.clearCart()
        val productJson = """
        {"products": [
    {"id": "p1","name": "Leche","category": "Dairy","priceCents": 120,"stock": 0,"imageUrl": ""},
    {"id": "p2","name": "Huevos Camperos (12u)","category": "Dairy","priceCents": 310,"stock": 8, "imageUrl": ""}
    ]}
    """.trimIndent()

        mockWebServerRule.server.enqueue(MockResponse().setBody(productJson).setResponseCode(200))
    }

    @After
    fun tearDown() {
        MockWebServerURLHolder.baseUrl = "http://localhost:8080"
    }

    @Test
    fun givenEmptyCart_whenGetCartItems_thenReturnsEmptyList() = runTest {
        //Given empty cart
        //When
        val result = cartRepository.getCartItems().first()
        //Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun givenEmptyCart_whenAddToCart_thenReturnsCardItem() = runTest {
        //Given empty cart
        //When
        cartRepository.addToCart("id1", 2)
        //Then
        val result = cartRepository.getCartItems().first()
        assertTrue(result.isNotEmpty())
        assertEquals(result.size, 1)
        assertEquals("id1",result[0].productId)
        assertEquals(2,result[0].quantity)
    }

    @Test
    fun givenItemInCart_whenGetCartItemById_thenReturnsCorrectItem() = runTest {
        //Given
        cartRepository.addToCart("id1", 1)
        cartRepository.addToCart("id2", 2)
        cartRepository.addToCart("id3", 3)
        //When
        val resultList = cartRepository.getCartItems().first()
        val item = cartRepository.getCartItemById("id2")
        //Then
        assertTrue(resultList.isNotEmpty())
        assertNotNull(item)
        assertEquals("id2",item?.productId)
        assertEquals(2,item?.quantity)
    }

    @Test
    fun givenCartWithItem_whenRemoveFromCart_thenReturnsEmptyList() = runTest {
        //Given
        cartRepository.addToCart("tomates", 3)
        //When
        cartRepository.removeFromCart("tomates")
        //Then
        val result = cartRepository.getCartItems().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun givenCartWithItems_whenAddSameItems_thenReturnsAddQuantityToItem() = runTest {
        //Given
        cartRepository.addToCart("tomates", 3)
        //When
        cartRepository.addToCart("tomates", 5)
        //Then
        val result = cartRepository.getCartItems().first()
        assertTrue(result.isNotEmpty())
        assertEquals(1,result.size)
        assertEquals("tomates",result[0].productId)
        assertEquals(8,result[0].quantity)
    }

    @Test
    fun givenCartWithItems_whenUpdateItemsQuantity_thenReturnsUpdated() = runTest {
        //Given
        cartRepository.addToCart("tomates", 3)
        //When
        cartRepository.updateQuantity("tomates", 5)
        //Then
        val result = cartRepository.getCartItems().first()
        assertTrue(result.isNotEmpty())
        assertEquals(1,result.size)
        assertEquals("tomates",result[0].productId)
        assertEquals(5,result[0].quantity)
    }

    @Test
    fun givenCartWithItems_whenClearAll_thenReturnsEmptyList() = runTest {
        //Given
        cartRepository.addToCart("tomates", 3)
        cartRepository.addToCart("gofio", 3)
        //When
        cartRepository.clearCart()
        //Then
        val result = cartRepository.getCartItems().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun givenCartWithMultipleItem_whenGetCartItemsById_thenReturnsCorrectItem() = runTest {
        //Given
        cartRepository.addToCart("tomates", 3)
        cartRepository.addToCart("millos", 5)
        cartRepository.addToCart("gofio", 1)
        //When
        val result = cartRepository.getCartItemById("gofio")
        //Then
        assertNotNull(result)
        assertEquals("gofio",result?.productId)
        assertEquals(1,result?.quantity)
    }

    @Test(expected = ErrorModel.NotFoundError::class)
    fun givenEmptyCart_whenRemoveFromCart_thenThrowsNotFoundError() = runTest {
        //Given empty cart
        //When
        cartRepository.removeFromCart("id1")
        //Then  Exception is thrown
    }
}