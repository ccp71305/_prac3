package com.inttra.mercury.rates.integrationtests.rules.configs

data class AppConfiguration(val appPort: Int, val adminAppPort: Int) {
    fun url(): String {
        return "http://127.0.0.1:${appPort}"
    }
}