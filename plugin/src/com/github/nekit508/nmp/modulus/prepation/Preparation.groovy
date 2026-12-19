package com.github.nekit508.nmp.modulus.prepation

import org.gradle.api.initialization.Settings

interface Preparation {
    void prepare(Settings settings)
}