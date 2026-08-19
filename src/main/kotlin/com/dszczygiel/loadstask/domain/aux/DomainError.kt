package com.dszczygiel.loadstask.domain.aux

// this should be defined in some common module to make sure all modules will use same pattern
abstract class DomainError(val code: String) {
    open val metadata: Map<String, String>?
        get() = null
}
