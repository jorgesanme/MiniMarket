package com.jorge.testingandroid.productList.presentation.coroutines

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CoroutinesExampleTest {

    private suspend fun coroutinesTest(a: Int, b: Int): Int {
        delay(500)
        return a + b
    }

    @Test
    fun testCoroutines() = runTest{
        val result = coroutinesTest(2, 3)
        assert( result == 5)
    }

}