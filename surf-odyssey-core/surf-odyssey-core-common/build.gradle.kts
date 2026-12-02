import dev.slne.surf.microservice.gradle.plugin.rabbit.RabbitModule

plugins {
    id("dev.slne.surf.api.gradle.core")
    id("dev.slne.surf.microservice")
}

surfMicroservice {
    withCommonApi()
    withRabbitModule(RabbitModule.COMMON_API)
}

dependencies {
    compileOnly(libs.surf.core.api.common)
}
