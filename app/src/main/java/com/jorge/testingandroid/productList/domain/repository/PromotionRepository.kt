package com.jorge.testingandroid.productList.domain.repository

import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import kotlinx.coroutines.flow.Flow

interface PromotionRepository {
    fun getActivePromotions(): Flow<List<DomainPromotion>>
    suspend fun refreshPromotions()
}