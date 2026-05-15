package com.jorge.testingandroid.productList.data.local.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jorge.testingandroid.core.builders.promotionEntity
import com.jorge.testingandroid.core.data.local.localDataBase.MarketDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PromotionDaoTest {
    private lateinit var promotionDao: PromotionDao
    private lateinit var database: MarketDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MarketDatabase::class.java
        ).build()
        promotionDao = database.promotionDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun givenEmptyPromotions_whenGetAllPromotions_thenReturnEmptyList() = runTest {
        val promotions = promotionDao.getAllPromotions().first()

        assertTrue(promotions.isEmpty())
    }

    @Test
    fun givenDatabaseWithPromotions_whenGetAllPromotions_thenReturnPromotions() = runTest {
        //Given
        val insertPromotions = listOf(
            promotionEntity { withId("1"); withType("PERCENT") },
            promotionEntity { withId("2"); withType("BUY_X_PAY_Y") }
        )
        promotionDao.insertPromotions(insertPromotions)
        //when
        val promotions = promotionDao.getAllPromotions().first()
        //then
        assertEquals(2, promotions.size)
        assertEquals("PERCENT", promotions[0].type)
        assertEquals("BUY_X_PAY_Y", promotions[1].type)
    }

    @Test
    fun givenDatabaseWithPromotions_whenClearPromotions_thenAllPromotionsAreDeletedAndReturnEmpty() = runTest {
        //Given
        val insertPromotions = listOf(
            promotionEntity { withId("1") },
            promotionEntity { withId("2") },
            promotionEntity { withId("3") }
        )
        promotionDao.insertPromotions(insertPromotions)
        //when
        promotionDao.clearPromotions()
        //then
        val promotions = promotionDao.getAllPromotions().first()
        assertTrue(promotions.isEmpty())
    }

    @Test
    fun givenActivePromotions_whenInsertSamePromotions_thenPromotionsAreReplaced() = runTest {
        //Given
        val insertPromotions = listOf(
            promotionEntity { withId("1"); withType("PERCENT") },
            promotionEntity { withId("2"); withType("BUY_X_PAY_Y") }
        )
        promotionDao.insertPromotions(insertPromotions)
        //When
        val updatedPromotions = listOf(
            promotionEntity { withId("1"); withType("BUY_X_PAY_Y") },
            promotionEntity { withId("2"); withType("PERCENT") }
        )
        promotionDao.insertPromotions(updatedPromotions)
        //Then
        val result = promotionDao.getAllPromotions().first()
        assertEquals(2, result.size)
        assertEquals("BUY_X_PAY_Y", result[0].type)
        assertEquals("PERCENT", result[1].type)
    }
}