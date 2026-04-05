package com.jorge.testingandroid.cart.domain.extension

import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import java.time.Instant

fun List<DomainPromotion>.activeAt(now: Instant): List<DomainPromotion> = this.filter {
        it.starTime <= now  && it.endTime >= now
    }
