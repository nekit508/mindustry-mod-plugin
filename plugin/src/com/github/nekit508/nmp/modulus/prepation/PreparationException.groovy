package com.github.nekit508.nmp.modulus.prepation

import org.gradle.api.GradleException

class PreparationException extends GradleException {
    PreparationException() {}

    PreparationException(String message) {
        super(message)
    }

    PreparationException(String message, Throwable cause) {
        super(message, cause)
    }
}
