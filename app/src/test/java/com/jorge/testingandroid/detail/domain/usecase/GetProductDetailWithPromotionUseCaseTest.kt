package com.jorge.testingandroid.detail.domain.usecase

import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.builders.promotion
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakePromotionRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSystemClock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.Instant

class GetProductDetailWithPromotionUseCaseTest {

    private lateinit var clock: FakeSystemClock
    private lateinit var productRepository: FakeProductRepository
    private lateinit var promotionsRepository: FakePromotionRepository

    @Before
    fun setUp() {
        clock = FakeSystemClock().apply { setTime(Instant.parse("2026-04-17T18:25:00Z")) }
        productRepository = FakeProductRepository()
        promotionsRepository = FakePromotionRepository()
    }

    private fun useCase(): GetProductDetailWithPromotionUseCase =
        GetProductDetailWithPromotionUseCase(
            productRepository,
            promotionsRepository,
            GetPromotionForProductUseCase(),
            clock
        )

    @Test
    fun `Given active promotion when invoke then return product with promotion`() = runTest {
        //Given
        val productId = "p1"
        val product = product { withId(productId); withName("juan") }
        val now = clock.now()
        val promo = promotion {
            withProductIds(listOf(productId))
            withStarTime(now.minusSeconds(10))
            withEndTime(now.plusSeconds(10))
        }
        productRepository.setProduct(listOf(product))
        promotionsRepository.setPromotions(listOf(promo))

        //When
        val result = useCase()(productId).first()

        //Then
        assertNotNull(result)
        assertNotNull(result?.promotions)
        assertEquals(productId, result?.product?.id)
    }

    @Test
    fun `Given inactive promotion when invoke then return product without promotion`() = runTest {
        //Given
        val productId = "p1"
        val product = product { withId(productId); withName("juan") }
        val now = clock.now()
        val promo = promotion {
            withProductIds(listOf(productId))
            withStarTime(now.minusSeconds(10))
            withEndTime(now.minusSeconds(10))
        }
        productRepository.setProduct(listOf(product))
        promotionsRepository.setPromotions(listOf(promo))

        //When
        val result = useCase()(productId).first()

        //Then
        assertNotNull(result)
        assertEquals(productId, result?.product?.id)
        assertNull(result?.promotions)
    }

    @Test
    fun `Given non existing product when invoke then return null`() = runTest {
        //Given
        productRepository.setProduct(emptyList())

        //When
        val result = useCase().invoke("p1").first()

        //Then
        assertNull(result)
    }

    @Test
    fun `Given active promotion when time advances then product promotion is null`() = runTest {
        //Given
        val productId = "p1"
        val product = product { withId(productId); withName("juan") }
        val now = clock.now()
        val promo = promotion {
            withProductIds(listOf(productId))
            withStarTime(now.minusSeconds(10))
            withEndTime(now.plusSeconds(5))
        }
        productRepository.setProduct(listOf(product))
        promotionsRepository.setPromotions(listOf(promo))

        //When
        val result = useCase()(productId)


        //Then
        assertNotNull(result.first()?.promotions)

        clock.setTime(now.plusSeconds(6))
        assertNull(result.first()?.promotions)
    }

}