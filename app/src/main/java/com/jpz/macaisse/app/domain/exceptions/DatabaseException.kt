package com.jpz.macaisse.app.domain.exceptions

class DatabaseException(message: String, cause: Throwable? = null) :
    AppException(message) {
    init {
        cause?.let { initCause(it) }
    }
}