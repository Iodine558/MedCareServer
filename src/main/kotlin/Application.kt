package com.example

import io.ktor.server.application.Application

fun Application.rootModule() {
    configureStatusPages()
    configureSerialization()
    configureSecurity()
    val database = Database.from(environment.config)
    environment.monitor.subscribe(io.ktor.server.application.ApplicationStopped) {
        database.close()
    }
    configureAuth(database)
    configureRouting(database)
}
