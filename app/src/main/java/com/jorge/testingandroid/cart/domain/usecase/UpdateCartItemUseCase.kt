package com.jorge.testingandroid.cart.domain.usecase

import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class UpdateCartItemUseCase @Inject constructor(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(productId: String, quantity: Int) {
        if (quantity < 0)  throw ErrorModel.Validation.QuantityMustBePositive
        if(quantity == 0) {
            cartRepository.removeFromCart(productId)
            return
        }
        val product = productRepository.getProductById(productId).first() ?: throw ErrorModel.NotFoundError

        if(quantity > product.stock) throw ErrorModel.Validation.InsufficientStock(product.stock)

        cartRepository.updateQuantity(productId, quantity)
    }
}