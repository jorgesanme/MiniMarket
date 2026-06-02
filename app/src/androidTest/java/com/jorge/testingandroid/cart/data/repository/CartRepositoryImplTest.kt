package com.jorge.testingandroid.cart.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.core.mockwebserver.MockWebServerURLHolder
import com.jorge.testingandroid.core.mockwebserver.rules.MockWebServerRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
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
    fun setUp() {
        hiltRule.inject()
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
        cartRepository.addToCart("papas", 2)
        //Then
        val result = cartRepository.getCartItems().first()
        assertTrue(result.isNotEmpty())
        assertEquals(result.size, 1)
        assertEquals("papas",result[0].productId)
        assertEquals(2,result[0].quantity)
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
    fun givenCartWithItems_whenUpdateItems_thenReturnsUpdatedList() = runTest {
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
}