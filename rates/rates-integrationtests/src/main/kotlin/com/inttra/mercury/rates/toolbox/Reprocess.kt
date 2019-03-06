package com.inttra.mercury.rates.toolbox

import com.fasterxml.jackson.jaxrs.json.JacksonJsonProvider
import com.google.inject.AbstractModule
import com.google.inject.Guice
import com.inttra.atlantida.network.NetworkServiceConfig
import com.inttra.atlantida.network.NetworkServicesModule
import com.inttra.atlantida.network.auth.AuthServiceConfig
import com.inttra.atlantida.network.txtracking.TxTrackingByIdClient
import com.inttra.atlantida.network.txtracking.TxTrackingReprocessEventClient
import io.dropwizard.jackson.Jackson
import org.glassfish.jersey.client.ClientConfig
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.util.concurrent.TimeUnit
import javax.ws.rs.client.Client
import javax.ws.rs.client.ClientBuilder


fun main(args: Array<String>) {
    val progressFile = File("progress.count")
    progressFile.createNewFile()
    val progress = FileReader(progressFile).use {
        val readText = it.readText()
        if (readText.isBlank()) -1 else readText.toInt()
    }
    println("Progress = $progress")
    println()
    println()

    val networkServicesModule = NetworkServicesModule(NetworkServiceConfig(apiUrl),
            AuthServiceConfig(apiUrl, clientId, clientSecret), null)

    val createInjector = Guice.createInjector(networkServicesModule, Module())
    val txTrackingByIdClient = createInjector.getInstance(TxTrackingByIdClient::class.java)
    val txTrackingReprocessClient = createInjector.getInstance(TxTrackingReprocessEventClient::class.java)


    val workflowIds = arrayListOf<String>()
    val fileNames = arrayListOf<String>()
    reprocessList.lines().forEach { line ->
        when {
            line.startsWith(workflowIdPrefix) -> workflowIds.add(line.substring(workflowIdPrefix.length, line.length - 1))
            line.startsWith(pickupFileNamePrefix) -> fileNames.add(line.substring(pickupFileNamePrefix.length, line.length - 1))
        }
    }
    val zipped = workflowIds.zip(fileNames)
    zipped.forEachIndexed { index, it ->
        val workflowId = it.first
        val file = it.second
        if (index <= progress) {
            println("Skipping file $file.")
            return@forEachIndexed
        }
        println("Starting $workflowId")

        val workflowById = txTrackingByIdClient.workflowById(workflowId)

        val runId = workflowById.components.last().runId

        println("Got runId: $runId")

        val reprocessEvent = txTrackingReprocessClient.reprocessEvent(workflowId, runId)

        val successful = reprocessEvent.messages.any {
            it.contains("MetaData sent ")
        }

        if (successful) {
            println("$index. Successful processing $file ($workflowId).")

            FileWriter(progressFile).use {
                it.write("$index")
            }
            delayWhileProcessing(delayBeforeNextInSeconds)
        } else {
            println(reprocessEvent)
            return
        }
    }


}

class Module : AbstractModule() {
    override fun configure() {
        val mapper = Jackson.newObjectMapper()
        bind(Client::class.java).toInstance(ClientBuilder.newClient(ClientConfig(JacksonJsonProvider(mapper))))
    }
}

fun delayWhileProcessing(seconds: Int) {
    println()
    print("Waiting")
    for (i in 1..seconds) {
        TimeUnit.SECONDS.sleep(1)
        print(".")
        if (i % 80 == 0) {
            println()
        }
    }
    println("Done.")
    println()
    println()
}

val workflowIdPrefix = "\"workflowId\":\""
val pickupFileNamePrefix = "\"pickupFileName\":\""


/**
 * Configure params below
 */
val apiUrl = "https://api-x.inttra.com"
val clientId = "a"
val clientSecret = "b"
val delayBeforeNextInSeconds = 3 * 300

val reprocessList = """

"workflowId":"f8d13009-8fe3-4d0c-8af6-dcd376e731b0"
"pickupFileName":"Rates_v1/beta"

""".trimIndent()