plugins {
    id("dev.slne.surf.api.gradle.velocity")
}

surfVelocityApi {
    withSurfRedis()
}

velocityPluginFile {
    main.set("dev.slne.surf.odyssey.runtime.velocity.VelocityMain")

    pluginDependencies {
        // surf-api registers this entry disabled unless withCoreVelocity() is used; replace it.
        findByName("surf-core-velocity")?.let(::remove)
        register("surf-core-velocity")
    }
}

dependencies {
    compileOnly(libs.surf.core.api.velocity)
    testImplementation(libs.surf.core.api.velocity)
    api(projects.surfOdysseyCore.surfOdysseyCoreClient)
}
