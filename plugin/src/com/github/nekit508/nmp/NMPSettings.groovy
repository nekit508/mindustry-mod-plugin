package com.github.nekit508.nmp

import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.gradle.api.logging.Logging

class Shit {

}

class NMPSettings implements Plugin<Settings> {
    protected static final var logger = Logging.getLogger(NMPSettings)

    protected Settings attached

    @Override
    void apply(Settings target) {
        attached = target

        createBus()
    }

    protected void createBus() {
        attached.extensions.create "nmps", Shit
        logger.lifecycle "Applied"
    }
}
