package com.jorge.testingandroid.productList.presentation.core.fake

import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakePromotionRepository: PromotionRepository {

    private val _promotions = MutableStateFlow<List<DomainPromotion>>(emptyList())

    fun setPromotions(promotions: List<DomainPromotion>) {
        _promotions.value = promotions
    }

    override fun getActivePromotions(): Flow<List<DomainPromotion>> {
        return _promotions.asStateFlow()
    }

    override suspend fun refreshPromotions() {
        TODO("Not yet necessary")
    }
}