package com.jorge.testingandroid.cart.domain.usecase

import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.fake.FakeCartRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddToCartUseCaseTest {
    private val cartRepository = FakeCartRepository()
    private val productRepository = FakeProductRepository()

    @Test
    fun `when quantity is 0 then throw exception with QuantityMustBePositive`() = runTest {
        //Given
        val useCase = AddToCartUseCase(cartRepository, productRepository)

        //when
        val productId = "1"
        val quantity = 0
        val result = runCatching { useCase(productId, quantity) }.exceptionOrNull()
        //Then
        assertTrue(result is ErrorModel.Validation.QuantityMustBePositive)
    }

    @Test
    fun `when quantity is negative then throw exception QuantityMustBePositive`() = runTest {
        //Given
        val useCase = AddToCartUseCase(cartRepository, productRepository)

        //when
        val productId = "1"
        val quality = -1
        val result = runCatching { useCase(productId, quality) }.exceptionOrNull()
        //Then
        assertTrue(result is ErrorModel.Validation.QuantityMustBePositive)
    }

    @Test
    fun `when id is non_existing_product then throw exception NotFoundError `() = runTest {
        //Given
        val useCase = AddToCartUseCase(cartRepository, productRepository)

        //when
        val productId = "1"
        val quality = 123
        val result = runCatching { useCase(productId, quality) }.exceptionOrNull()
        //Then
        assertTrue(result is ErrorModel.NotFoundError)
    }

    @Test
    fun `when is insufficient stock then throw exception InsufficientSTock`() = runTest {
        //Given
        val productId = "id-test_1"
        val product = product {
            withId(productId)
            withStock(2)
        }
        productRepository.setProduct(listOf(product))
        val useCase = AddToCartUseCase(cartRepository, productRepository)
        //when
        val quality = 3
        val result = runCatching { useCase(productId, quality) }.exceptionOrNull()

        //Then
        assertTrue(result is ErrorModel.Validation.InsufficientStock)
        assertEquals(2, (result as ErrorModel.Validation.InsufficientStock).availableStock)
    }

    @Test
    fun `when is valid then add to cart`() = runTest {
        //Given
        val productId = "id-test_1"
        val product = product {
            withId(productId)
            withStock(10)
        }
        productRepository.setProduct(listOf(product))
        val useCase = AddToCartUseCase(cartRepository, productRepository)

        //When
        val quality = 3
        useCase(productId, quality)
        //Then
        val items = cartRepository.getCartItems().first()
        assertEquals(productId, items.first().productId)
        assertEquals(1, items.size)
        assertEquals(3, items.first().quantity)
    }

    @Test
    fun `when cart received default quantity value then set to one item`() = runTest {
        //Given
        val productId = "id-test_1"
        val product = product {
            withId(productId)
            withStock(10)
        }
        productRepository.setProduct(listOf(product))
        val useCase = AddToCartUseCase(cartRepository, productRepository)

        //When
        useCase(productId)
        //Then
        val items = cartRepository.getCartItems().first()
        assertEquals(productId, items.first().productId)
        assertEquals(1, items.first().quantity)
    }

    @Test
    fun `zero quantity does not call any repository`() = runTest {
        //Given
        val productRepository = mockk<ProductRepository>()
        val cartRepository = mockk<CartRepository>()
        val useCase = AddToCartUseCase(cartRepository, productRepository)

        //When
        runCatching { useCase("id", 0) }.exceptionOrNull()
        //Then
        coVerify(exactly = 0) { productRepository.getProductById(any()) }
        coVerify(exactly = 0) { cartRepository.getCartItemById(any()) }
        coVerify(exactly = 0) { cartRepository.getCartItems() }
    }

    @Test
    fun `valid product calls addToCart with expect values`() = runTest {
        //Given
        val productRepository = mockk<ProductRepository>()
        val cartRepository = mockk<CartRepository>()
        val productId = "id-1"
        val quantity = 3
        val product = product {
            withId(productId)
            withStock(9)
        }
        coEvery { productRepository.getProductById(productId) } returns flowOf(product)
        coEvery { cartRepository.getCartItemById(productId) } returns null
        coEvery { cartRepository.addToCart(productId, quantity) } just Runs
        val useCase = AddToCartUseCase(cartRepository, productRepository)

        //When
        useCase(productId, quantity)
        //Then
        coVerify(exactly = 1) { productRepository.getProductById(productId) }
        coVerify(exactly = 1) { cartRepository.getCartItemById(productId) }
        coVerify(exactly = 1) { cartRepository.addToCart(productId, quantity) }
    }

}