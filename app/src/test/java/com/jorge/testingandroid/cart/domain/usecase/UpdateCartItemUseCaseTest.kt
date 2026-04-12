package com.jorge.testingandroid.cart.domain.usecase

import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.productList.presentation.core.builders.cartItem
import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.fake.FakeCartRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCartItemUseCaseTest {

    @Test
    fun `given quantity is less than 0 then throw exception with QuantityMustBePositive`() =
        runTest {
            //Given
            val cartRepository = FakeCartRepository()
            val productRepository = FakeProductRepository()
            val useCase = UpdateCartItemUseCase(cartRepository, productRepository)

            //When
            val productId = "product-1"
            val quantity = -1
            val result = runCatching { useCase(productId, quantity) }.exceptionOrNull()

            //Then
            assertTrue(result is ErrorModel.Validation.QuantityMustBePositive)
        }

    @Test
    fun `given a quantity equals 0 then remove item from cart`() = runTest {
        //Given
        val cartRepository = FakeCartRepository()
        val productRepository = FakeProductRepository()
        val useCase = UpdateCartItemUseCase(cartRepository, productRepository)

        val productId = "product-1"
        val product = product {
            withId(productId)
        }
        val cartItem = cartItem {
            withProductId(productId)
            withQuantity(3)
        }
        productRepository.apply { setProduct(listOf(product)) }
        cartRepository.apply { setCartItems(listOf(cartItem)) }

        //When
        val quantity = 0
        useCase(productId, quantity)

        //Then
        val items = cartRepository.getCartItems().first()
        assertTrue(items.find { it.productId == productId } == null)
        assertEquals(0, items.size)
    }

    @Test
    fun `Given a false id then throw exception NotFoundError`() = runTest {
        //Given
        val cartRepository = FakeCartRepository()
        val productRepository = FakeProductRepository()
        val useCase = UpdateCartItemUseCase(cartRepository, productRepository)

        val productId = "product-1"
        val product = product {
            withId(productId)
        }
        productRepository.apply { setProduct(listOf(product)) }

        //When
        val falseId = "false-id"
        val quantity = 3
        val result = runCatching { useCase(falseId, quantity) }.exceptionOrNull()

        //Then
        assertTrue(result is ErrorModel.NotFoundError)
    }

    @Test
    fun `given a quantity greater than stock then invoke throw exception InsufficientStock`() =
        runTest {
            //Given
            val cartRepository = FakeCartRepository()
            val productRepository = FakeProductRepository()
            val useCase = UpdateCartItemUseCase(cartRepository, productRepository)

            val productId = "product-1"
            val product = product {
                withId(productId)
                withStock(3)
            }
            productRepository.apply { setProduct(listOf(product)) }
            cartRepository.apply {
                setCartItems(listOf(cartItem { withProductId(productId); withQuantity(3) }))
            }
            //When
            val quantity = 4
            val result = runCatching { useCase(productId, quantity) }.exceptionOrNull()

            //Then
            assertTrue(result is ErrorModel.Validation.InsufficientStock)
            assertEquals(3, (result as ErrorModel.Validation.InsufficientStock).availableStock)
        }

    @Test
    fun `given a valid id and valid quantity then update quantity`() = runTest {
        //Given
        val productId = "product-1"
        val product = product {
            withId(productId)
            withStock(20)
        }
        val cartRepository = FakeCartRepository().apply {
            setCartItems(listOf(cartItem {
                withProductId(productId); withQuantity(1)
            }))
        }
        val productRepository = FakeProductRepository().apply { setProduct(listOf(product)) }

        val useCase = UpdateCartItemUseCase(cartRepository, productRepository)

        //When
        val quantity = 5
        useCase(productId, quantity)

        //Then
        val items = cartRepository.getCartItems().first()
        assertEquals(1, items.size)
        assertEquals(5, items.first().quantity)
    }
}