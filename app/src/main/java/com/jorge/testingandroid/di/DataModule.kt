package com.jorge.testingandroid.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.jorge.testingandroid.cart.data.local.database.dao.CartItemDao
import com.jorge.testingandroid.cart.data.repository.CartRepositoryImpl
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.core.data.coroutines.DefaultDispatchersProvider
import com.jorge.testingandroid.core.domain.coroutines.DispatchersProvider
import com.jorge.testingandroid.core.data.local.localDataBase.MarketDatabase
import com.jorge.testingandroid.core.data.util.SystemClock
import com.jorge.testingandroid.core.domain.util.Clock
import com.jorge.testingandroid.productList.data.local.database.dao.ProductDao
import com.jorge.testingandroid.productList.data.local.database.dao.PromotionDao
import com.jorge.testingandroid.productList.data.repository.ProductRepositoryImpl
import com.jorge.testingandroid.productList.data.repository.PromotionRepositoryImpl
import com.jorge.testingandroid.productList.data.repository.SettingsRepositoryImpl
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDispatchersProvider(defaultDispatchersProvider: DefaultDispatchersProvider): DispatchersProvider {
        return defaultDispatchersProvider
    }

    @Provides
    @Singleton
    fun provideProductRepository(productRepositoryImpl: ProductRepositoryImpl): ProductRepository {
        return productRepositoryImpl
    }
    @Provides
    @Singleton
    fun providePromotionRepository(promotionRepositoryImpl: PromotionRepositoryImpl): PromotionRepository {
        return promotionRepositoryImpl
    }

    @Provides
    @Singleton
    fun provideProductDao(database: MarketDatabase): ProductDao = database.productDao()

    @Provides
    @Singleton
    fun providePromotionDao(database: MarketDatabase): PromotionDao = database.promotionDao()

    @Provides
    @Singleton
    fun provideCartItemDao(database: MarketDatabase): CartItemDao = database.cartItemDao()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MarketDatabase {
        return Room.databaseBuilder(context, MarketDatabase::class.java, "market-db").build()
    }

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences>{
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(settingsRepositoryImpl: SettingsRepositoryImpl): SettingsRepository {
        return settingsRepositoryImpl
    }

    @Provides
    @Singleton
    fun provideCartItemRepository(cartItemRepositoryImpl: CartRepositoryImpl): CartRepository {
        return cartItemRepositoryImpl
    }

    @Provides
    @Singleton
    fun provideSystemClock(systemClock: SystemClock) : Clock{
        return systemClock
    }
}