package com.jorge.testingandroid.cart.domain.extension

import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import com.jorge.testingandroid.productList.presentation.core.builders.promotion
import junit.framework.TestCase.assertEquals
import org.junit.Test
import java.time.Instant

class PromotionsExtensionsTest {
    private val now = Instant.parse("2026-04-13T19:40:00Z")

    @Test
    fun `Given future promotion when activeAt then Exclude`() {
        //Given
        val futurePromotion = promotion {
            withStarTime(now.plusSeconds(10))
            withEndTime(now.plusSeconds(300))
        }
        val promotion = listOf(futurePromotion)

        //When
        val response = promotion.activeAt(now)

        //Then
        assertEquals(0, response.size)
    }

    @Test
    fun `Given Expired promotion when activeAt then Exclude`() {
        //Given
        val expiredPromotion = promotion {
            withStarTime(now.minusSeconds(100))
            withEndTime(now.minusSeconds(30))
        }
        val promotion = listOf(expiredPromotion)

        //When
        val response = promotion.activeAt(now)

        //Then
        assertEquals(0, response.size)
    }

    @Test
    fun `Given On Going promotion when activeAt then Include`() {
        //Given
        val activePromotion = promotion {
            withStarTime(now.minusSeconds(1))
            withEndTime(now.plusSeconds(1))
        }
        val promotion = listOf(activePromotion)

        //When
        val response = promotion.activeAt(now)

        //Then
        assertEquals(1, response.size)
    }

    @Test
    fun `Given exact Start Time promotion when activeAt then Include`() {
        //Given
        val startPromotion = promotion {
            withStarTime(now)
            withEndTime(now.plusSeconds(30))
        }
        val promotion = listOf(startPromotion)

        //When
        val response = promotion.activeAt(now)

        //Then
        assertEquals(1, response.size)
    }

    @Test
    fun `Given exact End Time promotion when activeAt then Include`() {
        //Given
        val startPromotion = promotion {
            withStarTime(now.minusSeconds(30))
            withEndTime(now)
        }
        val promotion = listOf(startPromotion)

        //When
        val response = promotion.activeAt(now)

        //Then
        assertEquals(1, response.size)
    }

    @Test
    fun `Given empty list promotion when activeAt then return empty list`() {
        //Given
        val promotion = emptyList<DomainPromotion>()

        //When
        val response = promotion.activeAt(now)

        //Then
        assertEquals(0, response.size)
    }
}