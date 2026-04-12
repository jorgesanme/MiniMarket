package com.jorge.testingandroid.productList.domain.usecase

import com.jorge.testingandroid.productList.domain.model.ProductPromotions
import com.jorge.testingandroid.productList.domain.model.PromotionType
import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.builders.promotion
import org.junit.Assert.*
import org.junit.Test

class GetPromotionForProductUseCaseTest {

    private val useCse = GetPromotionForProductUseCase()

    @Test
    fun `given no promotions when invoke then returns null`() {
        //Given
        val product = product ()

        //When
        val response = useCse(product, emptyList())

        //Then
        assertNull(response)
    }

    @Test
    fun `given percent promotion when invoke then return discounted price rounded to 2 decimals`(){
        //Given
        val productIds = "product-id"
        val product = product {
            withId(productIds)
            withPrice(10.0)
        }
        val promotion = promotion {
            withProductIds(listOf(productIds))
            withType(PromotionType.PERCENT)
            withValue(15.0)
        }
        //When
        val response = useCse(product, listOf(promotion))

        //Then
        assertTrue(response is ProductPromotions.Percent)
        response as ProductPromotions.Percent
        assertEquals(8.5, response.discountedPrice, 0.001)
        assertEquals(15.0, response.percent, 0.001)
    }

    @Test
    fun `given buyX payY and percent promotion when invoke then prioritizes buyX payY`() {
        //Given
        val productIds = "product-id"
        val product = product {
            withId(productIds)
            withPrice(10.0)
        }
        val promotionPercent = promotion {
            withProductIds(listOf(productIds))
            withType(PromotionType.PERCENT)
            withValue(15.0)
        }
        val promotionBuyXPayY = promotion {
            withProductIds(listOf(productIds))
            withType(PromotionType.BUY_X_PAY_Y)
            withBuyQuantity(3)
            withValue(2.0)
        }

        //When
        val response = useCse(product, listOf(promotionPercent, promotionBuyXPayY))

        //Then
        assertTrue(response is ProductPromotions.BuyXPayY)
        response as ProductPromotions.BuyXPayY
        assertEquals(3, response.buyQuantity)
        assertEquals(2, response.payQuantity)
        assertEquals("3x2", response.label)
    }

    @Test
    fun `given multiple percent promotion when invoke then return highest discount`(){
        //Given
        val productIds = "product-id"
        val product = product {
            withId(productIds)
            withPrice(10.0)
        }
        val promotionLow = promotion {
            withProductIds(listOf(productIds))
            withType(PromotionType.PERCENT)
            withValue(15.0)
        }
        val promotionHigh = promotion {
            withProductIds(listOf(productIds))
            withType(PromotionType.PERCENT)
            withValue(20.0)
        }
        //When
        val response = useCse(product, listOf(promotionLow, promotionHigh))

        //Then
        assertTrue(response is ProductPromotions.Percent)

        assertEquals(8.0, (response as ProductPromotions.Percent).discountedPrice, 0.001)
        assertEquals(20.0, (response as ProductPromotions.Percent).percent, 0.001)
    }

    @Test
    fun `given buyX payY without buy quantity when invoke then return null`(){
        //Given
        val productIds = "product-id"
        val product = product {
            withId(productIds)
            withPrice(10.0)
        }
        val brokenBuyXPayYPromotion = promotion {
            withProductIds(listOf(productIds))
            withType(PromotionType.BUY_X_PAY_Y)
            withBuyQuantity(null)
        }
        val promotionValid = promotion {
            withProductIds(listOf(productIds))
            withType(PromotionType.PERCENT)
            withValue(20.0)
        }
        //When
        val response = useCse(product, listOf(promotionValid, brokenBuyXPayYPromotion))

        //Then
        assertNull(response)
    }

}