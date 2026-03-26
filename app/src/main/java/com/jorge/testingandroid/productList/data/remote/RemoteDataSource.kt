package com.jorge.testingandroid.productList.data.remote

import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.productList.data.remote.response.ProductResponse
import com.jorge.testingandroid.productList.data.remote.response.PromotionResponse
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class RemoteDataSource @Inject constructor(val apiService: MarketApiService) {
    suspend fun getProduct(): Result<List<ProductResponse>> {
        return try {
            val response = apiService.getProducts()
            Result.success(response.products)

        } catch (e: Exception) {
            Result.failure(mapToDomainError(e))
        }
    }

    suspend fun getPromotions(): Result<List<PromotionResponse>> {
        return try {
            val response = apiService.getPromotions()
            Result.success(response.promotions)
        } catch (e: Exception) {
            Result.failure(mapToDomainError(e))
        }
    }

    private fun mapToDomainError(e: Exception): ErrorModel {
        return when (e) {
            is UnknownHostException -> ErrorModel.NetworkError
            is SocketTimeoutException -> ErrorModel.NetworkError
            is IOException -> ErrorModel.NetworkError
            is HttpException -> when (e.code()) {
                404 -> ErrorModel.NotFoundError
                500 -> ErrorModel.DatabaseError
                else -> ErrorModel.UnknownError(e.message())
            }
            else -> ErrorModel.UnknownError(e.message)
        }
    }
}