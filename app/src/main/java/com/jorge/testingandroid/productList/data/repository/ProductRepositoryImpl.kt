package com.jorge.testingandroid.productList.data.repository

import android.util.Log
import com.jorge.testingandroid.core.domain.coroutines.DispatchersProvider
import com.jorge.testingandroid.productList.data.local.LocalDataSource
import com.jorge.testingandroid.productList.data.mappers.toDomain
import com.jorge.testingandroid.productList.data.mappers.toEntity
import com.jorge.testingandroid.productList.data.remote.RemoteDataSource
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.model.DomainProduct
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource,
    private val dispatchers: DispatchersProvider
) : ProductRepository {
    private val refreshScope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val refreshMutex = Mutex()

    override fun getProducts(): Flow<List<DomainProduct>> {
        return localDataSource.getAllProducts()
            .map { entities -> entities.mapNotNull { it.toDomain() } }
            .onStart {
                refreshScope.launch {
                    if (!refreshMutex.tryLock()) return@launch
                    try {
                        refreshProducts()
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

    override fun getProductById(productId: String): Flow<DomainProduct?> {
        return localDataSource.getProductById(productId)
            .map {product -> product?.toDomain()}
            .catch { e ->
                Log.e("ProductRepositoryImpl", "Error al obtener el producto por ID", e)
            }
    }

    override fun getProductsByIds(ids: Set<String>): Flow<List<DomainProduct>> {
        return localDataSource.getProductsByIds(ids)
            .map { entities -> entities.mapNotNull { it.toDomain() } }
    }

    override suspend fun refreshProducts() {
        withContext(dispatchers.io) {
            val product = remoteDataSource.getProduct().getOrThrow()
            val productEntity = product.map { productResponse ->
                productResponse.toEntity()
            }
            localDataSource.saveProducts(productEntity)
        }
    }
}