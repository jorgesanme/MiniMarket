package com.jorge.testingandroid.productList.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jorge.testingandroid.core.builders.cartItemEntity
import com.jorge.testingandroid.core.builders.productEntity
import com.jorge.testingandroid.core.builders.promotionEntity
import com.jorge.testingandroid.core.data.local.localDataBase.MarketDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalDataSourceTest {
    private lateinit var database: MarketDatabase
    private lateinit var localDataSource: LocalDataSource

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MarketDatabase::class.java
        ).build()
        localDataSource = LocalDataSource(
            database.productDao(),
            database.promotionDao(),
            database.cartItemDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }


    //Products test
    @Test
    fun givenProducts_whenSaveAndGetAll_thenReturnsPersistedProduct() = runTest {
        //Given
        val products = listOf(
            productEntity { withId("1") },
            productEntity { withId("2") },
            productEntity { withId("3") }
        )
        localDataSource.saveProducts(products)
        //When
        val result = localDataSource.getAllProducts().first()

        //Then
        assertEquals(products.size, result.size)
    }

    @Test
    fun givenSaveProduct_whenGetProductById_thenReturnsPersistedProduct() = runTest {
        //Given
        val products = listOf(
            productEntity { withId("1"); withName("manzanas") },
            productEntity { withId("2"); withName("papas") },
            productEntity { withId("3"); withName("peras") }
        )
        localDataSource.saveProducts(products)
        //When
        val result = localDataSource.getProductById("2").first()
        //Then
        assertNotNull(result)
        assertEquals("2", result?.id)
        assertEquals("papas", result?.name)
    }

    @Test
    fun givenThreeProducts_whenGetProductsByIds_thenReturnRequestSubset() = runTest {
        //Given
        val products = listOf(
            productEntity { withId("1"); withName("manzanas") },
            productEntity { withId("2"); withName("papas") },
            productEntity { withId("3"); withName("peras") }
        )
        localDataSource.saveProducts(products)
        //When
        val result = localDataSource.getProductsByIds(setOf("1", "3")).first()
        //Then
        assertEquals(2, result.size)
        assertTrue(result.any { it.id == "1" && it.name == "manzanas" })
        assertTrue(result.any { it.id == "3" && it.name == "peras" })
        assertTrue(result.none { it.id == "2" })
    }

    //Promotions test
    @Test
    fun givenPromotions_whenSaveAndGetAll_thenReturnsPersistedPromotions() = runTest {
        //Given
        val promotions = listOf(
            promotionEntity { withId("id1") },
            promotionEntity { withId("id2") }
        )
        localDataSource.savePromotions(promotions)
        //When
        val result = localDataSource.getAllPromotions().first()
        //Then
        assertEquals(promotions.size, result.size)
    }

    //cartItem test
    @Test
    fun givenCartItem_whenInsertCartItem_thenReturnsSuccessAndPersistedCartItem() = runTest {
        //Given
        val cartItem = cartItemEntity { withProductId("1"); withQuantity(2) }
        //when
        val result = localDataSource.insertCartItem(cartItem)
        assertTrue(result.isSuccess)
        //Then
        val items = localDataSource.getAllCartItems().first()
        assertEquals(1, items.size)
        assertEquals("1", items.first().productId)
    }

    @Test
    fun givenExistingCartItem_whenUpdateCartItem_thenReturnsSuccessAndPersistedCartItem()= runTest {
        //Given
        val cartItem = cartItemEntity { withProductId("1"); withQuantity(2) }
        localDataSource.insertCartItem(cartItem)

        //when
        val cartItem2 = cartItemEntity { withProductId("1"); withQuantity(3) }
        val result = localDataSource.updateCarItem(cartItem2)
        assertTrue(result.isSuccess)
        //Then
        val items = localDataSource.getCartItemById("1")
        assertNotNull(items)
        assertEquals("1", items?.productId)
        assertEquals(3, items?.quantity)
    }

    @Test
    fun givenCartItem_whenDeleteCartItem_thenReturnsSuccessAndCartIsEmpty()= runTest {
        //Given
        val cartItem = cartItemEntity { withProductId("1"); withQuantity(2) }
        localDataSource.insertCartItem(cartItem)
        //when
        val result = localDataSource.deleteCartItem(cartItem)
        assertTrue(result.isSuccess)
        //Then
        val items = localDataSource.getAllCartItems().first()
        assertTrue(items.isEmpty())
    }

    @Test
    fun givenMultipleCartItems_whenClearCart_thenReturnsSuccessAndCartIsEmpty()= runTest {
        //Given
        val cartItem = cartItemEntity { withProductId("1"); withQuantity(1) }
        val cartItem2 = cartItemEntity { withProductId("2"); withQuantity(2) }
        val cartItem3 = cartItemEntity { withProductId("2"); withQuantity(2) }
        localDataSource.insertCartItem(cartItem)
        localDataSource.insertCartItem(cartItem2)
        localDataSource.insertCartItem(cartItem3)
        //when
        val result = localDataSource.clearCart()
        assertTrue(result.isSuccess)
        //Then
        val items = localDataSource.getAllCartItems().first()
        assertTrue(items.isEmpty())
    }

}