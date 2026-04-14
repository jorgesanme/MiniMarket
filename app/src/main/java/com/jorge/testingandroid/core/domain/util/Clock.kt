package com.jorge.testingandroid.core.domain.util

import java.time.Instant

interface Clock {
    fun now(): Instant
}