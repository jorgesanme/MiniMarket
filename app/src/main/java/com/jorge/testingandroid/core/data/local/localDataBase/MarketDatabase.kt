package com.jorge.testingandroid.core.data.local.localDataBase

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jorge.testingandroid.cart.data.local.database.dao.CartItemDao
import com.jorge.testingandroid.cart.data.local.database.entity.CartItemEntity
import com.jorge.testingandroid.productList.data.local.database.dao.ProductDao
import com.jorge.testingandroid.productList.data.local.database.dao.PromotionDao
import com.jorge.testingandroid.productList.data.local.database.entity.ProductEntity
import com.jorge.testingandroid.productList.data.local.database.entity.PromotionEntity

@Database(
    entities = [ProductEntity::class, PromotionEntity::class, CartItemEntity::class],
    version = 1,
    exportSchema = true
)
abstract class MarketDatabase: RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun promotionDao(): PromotionDao
    abstract fun cartItemDao(): CartItemDao

}