package com.jorge.testingandroid.productList.domain.usecase

import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.builders.promotion
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakePromotionRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSettingsRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSystemClock
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.time.Instant

class GetProductsUseCaseTest {

    private fun useCase(
        product: FakeProductRepository = FakeProductRepository(),
        promotion: FakePromotionRepository = FakePromotionRepository(),
        settings: FakeSettingsRepository = FakeSettingsRepository(),
        fakeClock: FakeSystemClock = FakeSystemClock()
    ) = GetProductsUseCase(
        product,
        promotion,
        GetPromotionForProductUseCase(),
        settings,
        fakeClock
    )

    @Test
    fun `Given promotion ending now when invoke then it should be included`() = runTest {
        //Given
        val now = Instant.parse("2026-04-13T19:00:00Z")
        val clock = FakeSystemClock().apply { setTime(now) }

        val productId = "product-id"
        val product = product {
            withId(productId)
        }
        val promotion = promotion {
            withProductIds(listOf(productId))
            withStarTime(now.minusSeconds(60))
            withEndTime(now)
        }
        val productRepository =
            FakeProductRepository().apply { setProduct(listOf(product)) }
        val promotionRepository =
            FakePromotionRepository().apply { setPromotions(listOf(promotion)) }

        //When
        val result = (useCase(
            product = productRepository,
            promotion = promotionRepository,
            fakeClock = clock
        )()).first()
        //Then
        assertNotNull(result.first())
    }

    @Test
    fun `Given active promotions when time advances then should no be longer be returned`() =
        runTest {
            //Given
            val now = Instant.parse("2026-04-13T19:00:00Z")
            val clock = FakeSystemClock().apply { setTime(now) }

            val productId = "product-id"
            val product = product {
                withId(productId)
            }
            val promotion = promotion {
                withProductIds(listOf(productId))
                withStarTime(now)
                withEndTime(now.plusSeconds(5))
            }
            val productRepository =
                FakeProductRepository().apply { setProduct(listOf(product)) }
            val promotionRepository =
                FakePromotionRepository().apply { setPromotions(listOf(promotion)) }
            //When
            val firstResult = (useCase(
                product = productRepository,
                promotion = promotionRepository,
                fakeClock = clock
            )()).first()
            clock.advanceTime(10)
            val secondResult = (useCase(
                product = productRepository,
                promotion = promotionRepository,
                fakeClock = clock
            )()).first()
            //Then
            assertNotNull(firstResult.first().promotions)
            assertNull(secondResult.first().promotions)
        }

    @Test
    fun `Given inStockOnly enable when product goes out of stock then it should be filtered`() =
        runTest {
            //Given
            val productId = "product-id"
            val product = product {
                withId(productId)
                withStock(0)
            }
            val settings = FakeSettingsRepository().apply { setInStockOnly(true) }
            val productRepository =
                FakeProductRepository().apply { setProduct(listOf(product)) }

            val myUseCase = useCase(product = productRepository, settings = settings)
            //When
            val result = myUseCase().first()

            //Then
            assertTrue(result.isEmpty())
        }
}