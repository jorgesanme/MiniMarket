package com.jorge.testingandroid.cart.domain.usecase

import com.jorge.testingandroid.productList.domain.model.PromotionType
import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import com.jorge.testingandroid.productList.presentation.core.builders.cartItem
import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.builders.promotion
import com.jorge.testingandroid.productList.presentation.core.fake.FakeCartRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakePromotionRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSystemClock
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.Instant

class GetCartSummaryUseCaseTest {

    private lateinit var clock: FakeSystemClock
    private lateinit var cartRepository: FakeCartRepository
    private lateinit var productRepository: FakeProductRepository
    private lateinit var promotionsRepository: FakePromotionRepository

    @Before
    fun setUp() {
        clock = FakeSystemClock().apply { setTime(Instant.parse("2026-04-17T18:25:00Z")) }
        cartRepository = FakeCartRepository()
        productRepository = FakeProductRepository()
        promotionsRepository = FakePromotionRepository()
    }

    @After
    fun tearDown() {
    }

    private fun useCase(): GetCartSummaryUseCase = GetCartSummaryUseCase(
        cartRepository,
        productRepository,
        promotionsRepository,
        GetPromotionForProductUseCase(),
        clock
    )

    @Test
    fun `Given percent promotion when invoke then calculate correctly`() = runTest{
        //Given
        val productId = "p1"
        val product = product { withId(productId); withPrice(100.0) }
        val promo = promotion {
            withProductIds(listOf(productId))
            withType(PromotionType.PERCENT)
            withValue(10.0)
            withStarTime(clock.now().minusSeconds(10))
            withEndTime(clock.now().plusSeconds(20))
        }
        val cartItem = cartItem { withProductId(productId);withQuantity(2) }

        productRepository.setProduct(listOf(product))
        promotionsRepository.setPromotions(listOf(promo))
        cartRepository.setCartItems(listOf(cartItem))
        //When
        val summary = (useCase()()).first()
        //Then
        assertEquals(20.0, summary.discountTotal)
        assertEquals(200.0, summary.subTotal)
        assertEquals(180.0, summary.finalTotal)
    }

    @Test
    fun `Given 3 items in 2x1 promotions when invoke then only discounts 1 unit`() = runTest {
        //Given
        val productId = "p1"
        val product = product { withId(productId); withPrice(100.0) }
        val promo = promotion {
            withProductIds(listOf(productId))
            withType(PromotionType.BUY_X_PAY_Y)
            withBuyQuantity(2); withValue(1.0)
            withStarTime(clock.now().minusSeconds(10))
            withEndTime(clock.now().plusSeconds(20))
        }
        val cartItem = cartItem { withProductId(productId);withQuantity(3) }

        productRepository.setProduct(listOf(product))
        promotionsRepository.setPromotions(listOf(promo))
        cartRepository.setCartItems(listOf(cartItem))
        //When
        val summary = (useCase()()).first()
        //Then
        assertEquals(300.0, summary.subTotal )
        assertEquals(200.0, summary.finalTotal)
        assertEquals(100.0, summary.discountTotal)

// TODO: Revisar este test y el caso de uso, esta haciendo un 3x1
    }

    @Test
    fun `Given multiple products with different promotions when invoke then calculate correctly`()= runTest{
        //Given
        val productId = listOf("p1","p2")
        val product1 = product { withId(productId[0]); withPrice(100.0) } //como promo
        val product2 = product { withId(productId[1]); withPrice(50.0) } //SIN promo
        val promoPercent = promotion {
            withProductIds(listOf("p1")); withType(PromotionType.PERCENT)
            withValue(10.0)
            withStarTime(clock.now().minusSeconds(10))
            withEndTime(clock.now().plusSeconds(20))
        }
        val cartItem = listOf(
            cartItem {withProductId(productId[0]);withQuantity(1) },
            cartItem {withProductId(productId[1]);withQuantity(1) }
        )

        productRepository.setProduct(listOf(product1, product2))
        promotionsRepository.setPromotions(listOf(promoPercent))
        cartRepository.setCartItems(cartItem)

        //when
        val summary = (useCase()()).first()

        //Then
        assertEquals(150.0, summary.subTotal)
        assertEquals(10.0, summary.discountTotal)
        assertEquals(140.0, summary.finalTotal)
    }

    @Test
    fun `Given expired promotion when invoke then discount is zero`() = runTest {
        //Given
        val productId = listOf("p1")
        val product1 = product { withId(productId[0]); withPrice(100.0) }
        val promoPercent = promotion {
            withProductIds(listOf("p1")); withType(PromotionType.PERCENT)
            withValue(10.0)
            withStarTime(clock.now().minusSeconds(10))
            withEndTime(clock.now().minusSeconds(5))
        }
        val cartItem = listOf(
            cartItem {withProductId(productId[0]);withQuantity(1) }
        )

        productRepository.setProduct(listOf(product1))
        promotionsRepository.setPromotions(listOf(promoPercent))
        cartRepository.setCartItems(cartItem)

        //when
        val summary = (useCase()()).first()

        //Then
        assertEquals(100.0, summary.subTotal)
        assertEquals(0.0, summary.discountTotal)
        assertEquals(100.0 , summary.finalTotal)
    }

    @Test
    fun `Given active promotion when time advance then summary update automatically`() = runTest {
        //Given
        val productId = listOf("p1")
        val product1 = product { withId(productId[0]); withPrice(100.0) }
        val promoPercent = promotion {
            withProductIds(listOf("p1")); withType(PromotionType.PERCENT)
            withValue(10.0)
            withStarTime(clock.now().minusSeconds(10))
            withEndTime(clock.now().plusSeconds(5))
        }
        val cartItem = listOf(
            cartItem {withProductId(productId[0]);withQuantity(1) }
        )

        productRepository.setProduct(listOf(product1))
        promotionsRepository.setPromotions(listOf(promoPercent))
        cartRepository.setCartItems(cartItem)

        //when
        val summary = useCase()()

        assertEquals(10.0 , summary.first().discountTotal)
        assertEquals(90.0, summary.first().finalTotal)
        clock.advanceTime(6)
        assertEquals(0.0, summary.first().discountTotal)
        assertEquals(100.0, summary.first().finalTotal)

    }


}