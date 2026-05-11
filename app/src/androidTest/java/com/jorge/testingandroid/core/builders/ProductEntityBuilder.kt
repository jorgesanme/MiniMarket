package com.jorge.testingandroid.core.builders

import com.jorge.testingandroid.productList.data.local.database.entity.ProductEntity
import com.jorge.testingandroid.productList.domain.model.DomainProduct

class ProductEntityBuilder {

    private var id = "product-1"
    private var name = "product_name"
    private var description = "product_description"
    private var price = 12.345
    private var category = "product_category"
    private var stock = 2
    private var imageUrl: String? = null

    fun withId(id: String) = apply { this.id = id }
    fun withName(name: String) = apply { this.name = name }
    fun withDescription(description: String) = apply { this.description = description }
    fun withPrice(price: Double) = apply { this.price = price }
    fun withCategory(category: String) = apply { this.category = category }
    fun withStock(stock: Int) = apply { this.stock = stock }
    fun withImageUrl(imageUrl: String) = apply { this.imageUrl = imageUrl }

    fun build() = ProductEntity(
        id = id,
        name = name,
        description = description,
        price = price,
        category = category,
        stock = stock,
        imageUrl = imageUrl,
    )

}

fun productEntity(block: ProductEntityBuilder.() -> Unit = {}) = ProductEntityBuilder().apply(block).build()