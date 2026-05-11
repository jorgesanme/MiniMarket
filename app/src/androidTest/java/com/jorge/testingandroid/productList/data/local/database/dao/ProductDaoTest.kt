package com.jorge.testingandroid.productList.data.local.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.jorge.testingandroid.core.builders.productEntity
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
class ProductDaoTest {
    private lateinit var database: MarketDatabase
    private lateinit var dao: ProductDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MarketDatabase::class.java
        ).build()
        dao = database.productDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun givenEmptyDatabase_WhenGetAllProducts_ThenReturnEmptyList() = runTest {
        val product = dao.getAllProducts().first()

        assertTrue(product.isEmpty())
    }

    @Test
    fun givenInsertProducts_WhenGetProductById_ThenReturnProductRow() = runTest {
        val productId = "1"
        val p1 = productEntity { withId(productId); withName("product-1") }
        dao.insertProducts(listOf(p1))

        val product = dao.getProductById(productId).first()

        assertNotNull(product)
        assertEquals(productId, product.id)
    }

    @Test
    fun givenThreeProducts_whenGetProductsByIds_thenReturnRequestSubset() = runTest {
        val p1 = productEntity { withId("1"); withName("product-1") }
        val p2 = productEntity { withId("2"); withName("product-2") }
        val p3 = productEntity { withId("3"); withName("product-3") }

        dao.insertProducts(listOf(p1, p2, p3))

        val product = dao.getProductsByIds(listOf("1", "3")).first()

        assertTrue(product.any { it.id == "1" })
        assertTrue(product.any { it.id == "3" })
        assertTrue(product.none() { it.id == "2" })
    }

    @Test
    fun givenOldProduct_whenReplaceAll_thenOnlyNewProductsRemain() = runTest {
        val p1 = productEntity { withId("old-1"); withName("product-1") }
        val p2 = productEntity { withId("old-2"); withName("product-2") }
        dao.insertProducts(listOf(p1, p2))

        val p4 = productEntity { withId("new-1"); withName("product-1") }
        val p5 = productEntity { withId("new-2"); withName("product-2") }
        val p6 = productEntity { withId("new-3"); withName("product-3") }

        dao.replaceAll(listOf(p4, p5, p6))

        val product = dao.getAllProducts().first()

        assertEquals(3, product.size)
        assertTrue(product.none { it.id == "old-1" })
        assertTrue(product.none { it.id == "old-2" })

        assertTrue(product.any { it.id == "new-1" })
        assertTrue(product.any { it.id == "new-2" })
        assertTrue(product.any { it.id == "new-3" })
    }

    @Test
    fun givenExistingProduct_whenInsertSameIdWithDifferentData_thenReplaceOldData() = runTest {
        //Given
        dao.insertProducts(
            listOf(
                productEntity { withId("p-1"); withName("product-1") },
                productEntity { withId("p-2"); withName("product-2") })
        )

        //When
        dao.insertProducts(
            listOf(
                productEntity { withId("p-1"); withName("product-3") },
                productEntity { withId("p-2"); withName("product-4") })
        )
        val product = dao.getAllProducts().first()
        //Then

        assertEquals(2, product.size)
        assertTrue(product.any { it.id == "p-1" && it.name =="product-3" })
        assertTrue(product.any { it.id == "p-2" && it.name =="product-4" })
    }
    @Test
    fun givenFlowSubscribed_whenInsertProductAfterSubscribe_thenEmitsUpdateList() = runTest {
        dao.getAllProducts().test{
            val initialValue = awaitItem()
            assertTrue(initialValue.isEmpty())
            dao.insertProducts(listOf( productEntity { withId("p-1")}))

            val update = awaitItem()
            assertEquals(1,update.size)
            assertEquals("p-1",update.first().id)
            cancelAndIgnoreRemainingEvents()
        }
    }
}