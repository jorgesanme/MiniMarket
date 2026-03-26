package com.jorge.testingandroid.productList.data.remote

import com.jorge.testingandroid.productList.data.remote.response.ProductsResponse
import com.jorge.testingandroid.productList.data.remote.response.PromotionsResponse
import retrofit2.http.GET

interface MarketApiService {
    @GET("data/products.json")
    suspend fun getProducts(): ProductsResponse

    @GET("data/promotions.json")
    suspend fun getPromotions(): PromotionsResponse
}