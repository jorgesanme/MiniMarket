package com.jorge.testingandroid.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.jorge.testingandroid.cart.data.local.database.dao.CartItemDao
import com.jorge.testingandroid.cart.data.repository.CartRepositoryImpl
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.core.data.coroutines.DefaultDispatchersProvider
import com.jorge.testingandroid.core.data.local.localDataBase.MarketDatabase
import com.jorge.testingandroid.core.data.util.SystemClock
import com.jorge.testingandroid.core.domain.coroutines.DispatchersProvider
import com.jorge.testingandroid.core.domain.util.Clock
import com.jorge.testingandroid.di.DataModule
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
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.runBlocking
import javax.inject.Singleton


private val Context.testingDataStore: DataStore<Preferences> by preferencesDataStore(name = "testing_settings")

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DataModule::class]
)
object TestDataModule {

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
    fun provideDatabase(): MarketDatabase {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return Room.inMemoryDatabaseBuilder(
            context,
            MarketDatabase::class.java
        ).build()
    }

    @Provides
    @Singleton
    fun provideDataStore(): DataStore<Preferences> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return context.testingDataStore.apply {
            runBlocking { edit { it.clear() } }
        }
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