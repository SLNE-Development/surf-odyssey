plugins {
    id("dev.slne.surf.api.gradle.paper-raw")
}

surfRawPaperApi {
    testing {
        mockBukkit = false
    }
}

dependencies {
    api(projects.surfOdysseyCore.surfOdysseyCoreClient)
    // The player texts are rendered through the translations of surf-core
    compileOnlyApi(libs.surf.core.api.paper)
    testImplementation(libs.surf.core.api.paper)
    testImplementation("dev.slne.surf.core:surf-core-i18n:${libs.versions.surf.core.get()}")
}

sourceSets.test {
    runtimeClasspath += sourceSets.main.get().compileClasspath
}