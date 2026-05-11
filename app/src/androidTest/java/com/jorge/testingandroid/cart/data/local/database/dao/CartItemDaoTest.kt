package com.jorge.testingandroid.cart.data.local.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jorge.testingandroid.core.builders.cartItemEntity
import com.jorge.testingandroid.core.data.local.localDataBase.MarketDatabase
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartItemDaoTest {
    private lateinit var  dao: CartItemDao
    private lateinit var  database: MarketDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MarketDatabase::class.java
        ).build()
        dao = database.cartItemDao()
    }

    @After
    fun tearDown() {
        database.close()
    }


    @Test
    fun givenEmptyCart_whenGetAllCarItems_thenReturnEmptyList() = runTest {
        //When
        val item = dao.getAllCartItems().first()
        //Then
        assertTrue(item.isEmpty())
    }

    @Test
    fun givenEmptyCart_whenInsertItem_thenItemIsPersisted() = runTest {
        //Given
        val id = "id"
        val quantity = 3
        val item = cartItemEntity { withProductId(id); withQuantity(quantity) }

        //When
        dao.insertCartItem(item)
        //Then
        val items = dao.getAllCartItems().first()
        assertTrue(1 == items.size)
        assertEquals(id, items.first().productId)
        assertEquals(quantity, items.first().quantity)
    }
    @Test
    fun givenInsertedItem_whenGetItemById_thenReturnsCorrectItem() = runTest {
        //Given
        val id = "id"
        val quantity = 3
        val item = cartItemEntity { withProductId(id); withQuantity(quantity) }
        dao.insertCartItem(item)
        //When
        val itemById = dao.getCartItemById(id)
        //Then
        assertEquals(id, itemById?.productId)
        assertEquals(quantity, itemById?.quantity)

    }

    @Test
    fun givenEmptyCart_whenGetItemById_thenReturnsNull() = runTest {
        val result = dao.getCartItemById("id")
        assertEquals(null, result)
        assertNull(result)
    }

    @Test
    fun givenExistingItem_whenUpdateItemQuantity_thenQuantityIsUpdated() = runTest {
        //Given
        val id = "id"
        val quantity = 1
        dao.insertCartItem( cartItemEntity { withProductId(id); withQuantity(quantity) })
        //When
        val updatedQuantity = 2
        dao.updateCarItem(cartItemEntity {  withProductId(id); withQuantity(updatedQuantity) })
        //Then
        val result = dao.getCartItemById(id)
        assertEquals(updatedQuantity, result?.quantity)
    }

    @Test
    fun givenItemCard_whenDeleteItem_thenItemBecomesEmpty() = runTest {
        //Given
        val id = "id"
        val item = cartItemEntity { withProductId("id"); withQuantity(1) }
        dao.insertCartItem(item)
        //When
        dao.deleteCartItem(item)
        //Then
        val result = dao.getAllCartItems().first()
        assertTrue(result.isEmpty())

    }
    @Test
    fun givenMultipleItems_whenClearCart_thenCartBecomesEmpty() = runTest {
        //Given
        val item1 = cartItemEntity { withProductId("id1"); withQuantity(1) }
        val item2 = cartItemEntity { withProductId("id2"); withQuantity(1) }
        val item3 = cartItemEntity { withProductId("id3"); withQuantity(1) }
        dao.insertCartItem(item1)
        dao.insertCartItem(item2)
        dao.insertCartItem(item3)
        //When
        dao.clearCart()
        //Then
        val result = dao.getAllCartItems().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun givenExistingItemId_whenInsertDuplicatedId_thenReplaceItem() = runTest {
        //Given
        val item1 = cartItemEntity { withProductId("id1"); withQuantity(1) }
        val item2 = cartItemEntity { withProductId("id1"); withQuantity(5) }
        dao.insertCartItem(item1)

        //When
        dao.insertCartItem(item2)
        //Then
        val result = dao.getAllCartItems().first()
        assertEquals(5, result.first().quantity)
    }
}