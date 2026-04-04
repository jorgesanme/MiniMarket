package com.jorge.testingandroid.cart.domain.usecase

import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AddToCartUseCase @Inject constructor(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(productId: String, quantity: Int = 1) {
        if (quantity <= 0) {
            throw ErrorModel.Validation.QuantityMustBePositive
        }
        val product =
            productRepository.getProductById(productId).first() ?: throw ErrorModel.NotFoundError

        val existingItem = cartRepository.getCartItemById(productId)
        val newQuantity = (existingItem?.quantity ?: 0) + quantity

        if (newQuantity > product.stock) throw ErrorModel.Validation.InsufficientStock(product.stock)

        cartRepository.addToCart(productId, quantity)
    }
}