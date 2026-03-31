package com.jorge.testingandroid.productList.data.repository

import com.jorge.testingandroid.core.domain.coroutines.DispatchersProvider
import com.jorge.testingandroid.productList.data.local.LocalDataSource
import com.jorge.testingandroid.productList.data.local.database.entity.PromotionEntity
import com.jorge.testingandroid.productList.data.mappers.toDomain
import com.jorge.testingandroid.productList.data.mappers.toEntity
import com.jorge.testingandroid.productList.data.remote.RemoteDataSource
import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class PromotionRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource,
    private val dispatchers: DispatchersProvider,
    private val json: Json
) : PromotionRepository {

    private val refreshScope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val refreshMutex = Mutex()
    override fun getActivePromotions(): Flow<List<DomainPromotion>> {
        return localDataSource.getAllPromotions()
            .map { entities -> entities.mapNotNull { it.toDomain(json) } }
            .onStart {
                refreshScope.launch {
                    if (!refreshMutex.tryLock()) return@launch
                    try {
                        refreshPromotions()
                    } catch (e: Exception) {

                    } finally {
                        refreshMutex.unlock()
                    }
                }
            }
            .catch {
                //Log para poder traquetear el error
            }
    }


    override suspend fun refreshPromotions() {
        withContext(dispatchers.io) {
            val promotions = remoteDataSource.getPromotions().getOrThrow()
            val promotionsEntity: List<PromotionEntity> = promotions.mapNotNull { it ->
                it.toEntity(json)
            }
            localDataSource.savePromotions(promotionsEntity)
        }
    }
}