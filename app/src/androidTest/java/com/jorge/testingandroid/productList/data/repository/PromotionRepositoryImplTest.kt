package com.jorge.testingandroid.productList.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.jorge.testingandroid.core.mockwebserver.MockWebServerURLHolder
import com.jorge.testingandroid.core.mockwebserver.rules.MockWebServerRule
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class PromotionRepositoryImplTest {
    @get:Rule(0)
    val mockWebServerRule = MockWebServerRule()
    @get:Rule(1)
    val hiltRule = HiltAndroidRule(this)
    @Inject
    lateinit var promotionsRepository: PromotionRepository

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @After
    fun tearDown() {
        MockWebServerURLHolder.baseUrl = "http://localhost:8080"
    }
    private fun readJson(fileName: String): String {
        val context = InstrumentationRegistry.getInstrumentation().context
        return context.assets.open(fileName).bufferedReader().use { it.readText() }
    }

    @Test
    fun givenActivePromotionsJson_whenRefreshIsCalled_thenFlowEmitsActivePromotions()= runTest {
        //Given
        val json = readJson("promotions_percent.json")
        mockWebServerRule.server.enqueue(MockResponse().setBody(json).setResponseCode(200))
        //When
        promotionsRepository.refreshPromotions()
        //Then
        val response = promotionsRepository.getActivePromotions().first()
        assertTrue(response.isNotEmpty())
    }

    @Test
    fun givenEmptyPromotionsJson_whenRefreshIsCalled_thenFlowEmitsEmptyList()= runTest {
        //Given
        mockWebServerRule.server.enqueue(MockResponse().setBody("""{"promotions": []}""").setResponseCode(200))
        //When
        promotionsRepository.refreshPromotions()
        //Then
        val response = promotionsRepository.getActivePromotions().first()
        assertTrue(response.isEmpty())
    }

    @Test
    fun givenBuyXPayYJson_whenRefreshIsCalled_thenDomainMapsQuantitiesCorrectly()= runTest {
        //Given
        val json = readJson("promotions_bay_x_pay_y.json")
        mockWebServerRule.server.enqueue(MockResponse().setBody(json).setResponseCode(200))
        //When
        promotionsRepository.refreshPromotions()
        //Then
        val response = promotionsRepository.getActivePromotions()
            .first()
            .find { it.id == "promo2" }
        assertNotNull(response)
        assertEquals(3.0, response?.value)
        assertEquals(2, response?.buyQuantity)
    }

    @Test(expected = Exception::class)
    fun givenServerReturns500_whenRefreshIsCalled_thenItThrowsException()= runTest {
        //Given
        mockWebServerRule.server.enqueue(MockResponse().setResponseCode(500))
        //When
        promotionsRepository.refreshPromotions()
        //Then  Exception is thrown
    }

    @Test
    fun givenPromotionsEndPoint_whenRefreshIsCalled_thenRequestIsGetToCorrectPath()= runTest {
        //Given
        val json = readJson("promotions_bay_x_pay_y.json")
        mockWebServerRule.server.enqueue(MockResponse().setBody(json).setResponseCode(200))
        //When
        promotionsRepository.refreshPromotions()
        //Then
        val request = mockWebServerRule.server.takeRequest()
        assertEquals("GET", request.method)
        assertTrue( request.path?.contains("/promotions") == true)
    }
}