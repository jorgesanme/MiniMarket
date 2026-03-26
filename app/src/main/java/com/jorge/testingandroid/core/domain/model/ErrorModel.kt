package com.jorge.testingandroid.core.domain.model

sealed class ErrorModel: Exception() {

    data object NetworkError: ErrorModel()
    data object NotFoundError: ErrorModel()
    data object DatabaseError: ErrorModel()
    data class UnknownError(override val message: String?): ErrorModel()
    data class ValidationError(override val message: String): ErrorModel()

}