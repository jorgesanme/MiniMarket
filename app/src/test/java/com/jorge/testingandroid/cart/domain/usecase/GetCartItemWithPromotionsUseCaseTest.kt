package com.jorge.testingandroid.cart.domain.usecase

import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import com.jorge.testingandroid.productList.presentation.core.builders.cartItem
import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.builders.promotion
import com.jorge.testingandroid.productList.presentation.core.fake.FakeCartRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakePromotionRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSystemClock
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.time.Instant

class GetCartItemWithPromotionsUseCaseTest {

    private val clock = FakeSystemClock().apply { setTime(Instant.parse("2026-04-15T18:40:00Z")) }

    private fun useCase(
        cartRepository: FakeCartRepository = FakeCartRepository(),
        productRepository: FakeProductRepository = FakeProductRepository(),
        promotionRepository: FakePromotionRepository = FakePromotionRepository(),
        getPromotionForProductUseCase: GetPromotionForProductUseCase = GetPromotionForProductUseCase(),
        clock: FakeSystemClock = this.clock
    ) = GetCartItemWithPromotionsUseCase(
        cartRepository,
        productRepository,
        promotionRepository,
        getPromotionForProductUseCase,
        clock
    )

    @Test
    fun `Given empty cart when invokes then return empty list`() = runTest {
        //Given
        val cart = FakeCartRepository().apply { setCartItems(emptyList()) }
        //When
        val result = (useCase(cart)()).first()

        //Then
        assert(result.isEmpty())
        assertTrue("estado inicial debería ser una lista vacía", result.isEmpty())
    }

    @Test
    fun `given existing cart item with active promotion when invoke return item with promotion`() =
        runTest {
            //Given
            val productId = "product-id"
            val product = product { withId(productId) }
            val now = clock.now()
            val promotion = promotion {
                withProductIds(listOf(productId))
                withStarTime(now.minusSeconds(10))
                withEndTime(now.plusSeconds(10))
            }
            val cartItem = cartItem { withProductId(productId); withQuantity(2) }
            val cart = FakeCartRepository().apply { setCartItems(listOf(cartItem)) }
            val productRepository = FakeProductRepository().apply { setProduct(listOf(product)) }
            val promotionRepository =
                FakePromotionRepository().apply { setPromotions(listOf(promotion)) }
            //When
            val result = useCase(
                cartRepository = cart,
                productRepository = productRepository,
                promotionRepository = promotionRepository
            )().first()

            //Then
            assertEquals(1, result.size)
            assertEquals(productId, result.first().item.product.id)
            assertNotNull(result.first().item.promotions)
        }

    @Test
    fun `given cart item without matching product when invoke then skip item`() = runTest {
        //Given
        val cartRepository =
            FakeCartRepository().apply { setCartItems(listOf(cartItem { withProductId("ghost-id") })) }
        val productRepository =
            FakeProductRepository().apply { setProduct(listOf(product { withId("other-id") })) }
        //When
        val result = (useCase(cartRepository, productRepository)()).first()

        //Then
        assertTrue(result.isEmpty())
    }

    @Test
    fun `given promotion ending exactly now when invoke then it must be include`() = runTest {
        //Given
        val now = clock.now()
        val productId = "product-id"
        val product = product { withId(productId) }
        val endingPromotion = promotion {
            withProductIds(listOf(productId))
            withStarTime(now.minusSeconds(10))
            withEndTime(now)
        }
        val cartItem = cartItem { withProductId(productId); withQuantity(2) }
        val cart = FakeCartRepository().apply { setCartItems(listOf(cartItem)) }
        val productRepository = FakeProductRepository().apply { setProduct(listOf(product)) }
        val promotionRepository =
            FakePromotionRepository().apply { setPromotions(listOf(endingPromotion)) }

        //When
        val result = (useCase(
            cartRepository = cart,
            productRepository = productRepository,
            promotionRepository = promotionRepository
        ))().first()

        //Then
        assertEquals(1, result.size)
        assertEquals(productId, result.first().item.product.id)
        assertNotNull(result.first().item.promotions)
    }

    @Test
    fun `given expired promotion when invoke then item remains but without promotion`() = runTest {
        //Given
        val now = clock.now()
        val productId = "product-id"
        val product = product { withId(productId) }
        val endPromotion = promotion {
            withProductIds(listOf(productId))
            withStarTime(now.minusSeconds(10))
            withEndTime(now.minusSeconds(1))
        }
        val cartItem = cartItem { withProductId(productId); withQuantity(2) }
        val cart = FakeCartRepository().apply { setCartItems(listOf(cartItem)) }
        val productRepository = FakeProductRepository().apply { setProduct(listOf(product)) }
        val promotionRepository =
            FakePromotionRepository().apply { setPromotions(listOf(endPromotion)) }

        //When
        val result = (useCase(
            cartRepository = cart,
            productRepository = productRepository,
            promotionRepository = promotionRepository
        ))().first()

        //Then
        assertEquals(1, result.size)
        assertNull(result.first().item.promotions)
    }

    @Test
    fun `given active promotion when time advance then flow emits list without promotion`() =
        runTest {
            //Given
            val now = clock.now()
            val productId = "product-id"
            val product = product { withId(productId) }
            val promotion = promotion {
                withProductIds(listOf(productId))
                withStarTime(now.minusSeconds(100))
                withEndTime(now.plusSeconds(5))
            }
            val cartItem = cartItem { withProductId(productId); withQuantity(2) }
            val cart = FakeCartRepository().apply { setCartItems(listOf(cartItem)) }
            val productRepository = FakeProductRepository().apply { setProduct(listOf(product)) }
            val promotionRepository =
                FakePromotionRepository().apply { setPromotions(listOf(promotion)) }

            //When
            val useCase = useCase(
                cartRepository = cart,
                productRepository = productRepository,
                promotionRepository = promotionRepository
            )()

            //Then
            val firstEmission = useCase.first()
            assertNotNull(firstEmission.first().item.promotions)
            clock.advanceTime(6)
            val secondEmission = useCase.first()
            assertNull(secondEmission.first().item.promotions)
        }
}