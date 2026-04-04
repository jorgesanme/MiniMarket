package com.jorge.testingandroid.core.domain.model

sealed class ErrorModel: Exception() {
    data object NetworkError: ErrorModel() {
        private fun readResolve(): Any = NetworkError
    }
    data object NotFoundError: ErrorModel() {
        private fun readResolve(): Any = NotFoundError
    }
    data object DatabaseError: ErrorModel() {
        private fun readResolve(): Any = DatabaseError
    }
    data class UnknownError(override val message: String?): ErrorModel()

    sealed class Validation: ErrorModel(){
        data object QuantityMustBePositive: Validation() {
            private fun readResolve(): Any = QuantityMustBePositive
        }
        data class InsufficientStock(val availableStock: Int): Validation()
    }
}