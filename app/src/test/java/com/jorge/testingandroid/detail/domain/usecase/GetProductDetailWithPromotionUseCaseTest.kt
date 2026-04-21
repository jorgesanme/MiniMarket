package com.jorge.testingandroid.detail.domain.usecase

import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import com.jorge.testingandroid.productList.presentation.core.fake.FakeCartRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakePromotionRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSystemClock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.Instant

class GetProductDetailWithPromotionUseCaseTest {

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

    private fun useCase(): GetProductDetailWithPromotionUseCase = GetProductDetailWithPromotionUseCase(
        productRepository,
        promotionsRepository,
        GetPromotionForProductUseCase(),
        clock
    )

    @Test
    fun test()= runTest {

    }

}