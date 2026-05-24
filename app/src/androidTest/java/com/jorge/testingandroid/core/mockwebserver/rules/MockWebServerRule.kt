package com.jorge.testingandroid.core.mockwebserver.rules

import com.jorge.testingandroid.core.mockwebserver.MockWebServerURLHolder
import okhttp3.mockwebserver.MockWebServer
import org.junit.rules.TestWatcher
import org.junit.runner.Description

class MockWebServerRule: TestWatcher() {
    val server = MockWebServer()

    override fun starting(description: Description?) {
        super.starting(description)
        server.start()

        MockWebServerURLHolder.baseUrl = server.url("/").toString()
    }

    override fun finished(description: Description?) {
        server.shutdown()
        super.finished(description)
    }
}