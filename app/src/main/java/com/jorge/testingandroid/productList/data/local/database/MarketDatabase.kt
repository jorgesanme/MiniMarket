package com.jorge.testingandroid.productList.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jorge.testingandroid.productList.data.local.database.dao.ProductDao
import com.jorge.testingandroid.productList.data.local.database.dao.PromotionDao
import com.jorge.testingandroid.productList.data.local.database.entity.ProductEntity
import com.jorge.testingandroid.productList.data.local.database.entity.PromotionEntity

@Database(
    entities = [ProductEntity::class, PromotionEntity::class],
    version = 1,
    exportSchema = true
)
abstract class MarketDatabase: RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun promotionDao(): PromotionDao


}