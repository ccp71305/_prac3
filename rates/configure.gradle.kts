import com.uchuhimo.konf.Config
import com.uchuhimo.konf.ConfigSpec
import com.uchuhimo.konf.source.yaml.toYaml
import java.io.File
import java.io.FileWriter
import java.io.FileInputStream
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Generates configs per app using definitions below.
 *
 * Usage: > gradle -b configure.gradle.kts do
 *
 * Definitions start.
 */
val ratesApiConfigDir = "$projectDir/rates-api/conf"
val ratesBatchConfigDir = "$projectDir/rates-batch/conf"


enum class Environment(val domainSuffix: String = "",
                       val awsDynamoPrefix: String,
                       val awsS3Prefix: String,
                       val awsSqsPrefix: String,
                       val swaggerEnabled: Boolean = false) {
    BBTEST("for test purpose", "test_", "test-", "test_"),
    INT("-alpha", "inttra_int_", "inttra-int-", "inttra_int_", true),
    QA("-beta", "inttra2_qa_", "inttra2-qa-", "inttra2_qa_", true),
    CVT("-test", "inttra2_test_", "inttra2-cv-", "inttra2_cv_"),
    PROD(awsDynamoPrefix = "inttra2_pr_", awsS3Prefix = "inttra2-pr-", awsSqsPrefix = "inttra2_pr_");

    fun dir(): String = this.name.toLowerCase()

    fun apiHost() = if (this == BBTEST) "http://localhost" else "https://api${this.domainSuffix}.inttra.com"
    fun uploadHost() = if (this == BBTEST) "http://localhost" else "https://upload${this.domainSuffix}.inttra.com"
}

// MAERSK company name to INTTRA company id mapping
val maerskCompanyMapping = mapOf(
        Environment.BBTEST to mapOf(
                "inttra" to 1000,
                "crane" to 802256,
                "jas" to 834286,
                "savino" to 803613,
                "kerry" to 818716,
                "hillebrand" to 803506,
                "rim" to 819332,
                "agility" to 803701,
                "seko" to 1000,
                "seaquest" to 808622,
                "triumph" to 823524,
                "craft" to 816495,
                "sync" to 852378
        ),
        Environment.INT to mapOf(
                "inttra" to 1000,
                "crane" to 802256,
                "jas" to 834286,
                "savino" to 803613,
                "kerry" to 818716,
                "hillebrand" to 803506,
                "rim" to 819332,
                "agility" to 803701,
                "seko" to 1000,
                "seaquest" to 808622,
                "triumph" to 823524,
                "craft" to 816495,
                "sync" to 852378
        ),
        Environment.QA to mapOf(
                "inttra" to 1000,
                "crane" to 802256,
                "jas" to 834286,
                "savino" to 803613,
                "kerry" to 817592,
                "hillebrand" to 803506,
                "rim" to 819332,
                "agility" to 803701,
                "seko" to 842022,
                "seaquest" to 808622,
                "triumph" to 823524,
                "craft" to 816495,
                "sync" to 852378
        ),
        Environment.CVT to mapOf(
                "inttra" to 1000,
                "crane" to 804892,
                "jas" to 834286,
                "savino" to 804422,
                "kerry" to 803350,
                "hillebrand" to 802549,
                "agility" to 803789,
                "seko" to 804907,
                "triumph" to 808055,
                "craft" to 806370,
                "sync" to 808056
        ),
        Environment.PROD to mapOf(
                "inttra" to 1000,
                "crane" to 825598,
                "jas" to 834286,
                "savino" to 847271,
                "kerry" to 842081,
                "hillebrand" to 803506,
                "rim" to 970304,
                "seko" to 842022,
                "triumph" to 884879,
                "craft" to 838498,
                "sync" to 929639
        )
)

// EVERGREEN company name to INTTRA company id mapping
val evergreenCompanyMapping = mapOf(
        Environment.BBTEST to mapOf(
                "inttra" to 1000,
                "crane" to 802256,
                "jas" to 834286,
                "savino" to 803613,
                "kerry" to 818716,
                "hillebrand" to 803506,
                "rim" to 819332,
                "agility" to 803701,
                "seko" to 1000,
                "seaquest" to 808622,
                "triumph" to 823524,
                "craft" to 816495,
                "sync" to 852378
        ),
        Environment.INT to mapOf(
                "inttra" to 1000,
                "crane" to 802256,
                "jas" to 834286,
                "savino" to 803613,
                "kerry" to 818716,
                "hillebrand" to 803506,
                "rim" to 819332,
                "agility" to 803701,
                "seko" to 1000,
                "seaquest" to 808622,
                "triumph" to 823524,
                "craft" to 816495,
                "sync" to 852378
        ),
        Environment.QA to mapOf(
                "inttra" to 1000,
                "crane" to 802256,
                "jas" to 834286,
                "savino" to 803613,
                "kerry" to 817592,
                "hillebrand" to 803506,
                "rim" to 819332,
                "agility" to 803701,
                "seko" to 842022,
                "seaquest" to 808622,
                "triumph" to 823524,
                "craft" to 816495,
                "sync" to 852378
        ),
        Environment.CVT to mapOf(
                "inttra" to 1000,
                "crane" to 804892,
                "jas" to 834286,
                "savino" to 804422,
                "kerry" to 803350,
                "hillebrand" to 802549,
                "rim" to 970304,
                "agility" to 803789,
                "seko" to 804907,
                "triumph" to 808055,
                "craft" to 806370,
                "sync" to 808056
        ),
        Environment.PROD to mapOf(
                "inttra" to 1000,
                "crane" to 825598,
                "jas" to 834286,
                "savino" to 847271,
                "kerry" to 842081,
                "hillebrand" to 803506,
                "rim" to 970304,
                "seko" to 842022,
                "triumph" to 884879,
                "craft" to 838498,
                "sync" to 929639
        )
)

val authCredentials = mapOf(
        Environment.BBTEST to ("RATES_APP" to "RATES_SECRET"),
        Environment.INT to ("\${awsps:/inttra/int/rates/mercuryservices/authclientid}" to "\${awsps:/inttra/int/rates/mercuryservices/authclientsecret}"),
        Environment.QA to ("\${awsps:/inttra2/qa/rates/mercuryservices/authclientid}" to "\${awsps:/inttra2/qa/rates/mercuryservices/authclientsecret}"),
        Environment.CVT to ("\${awsps:/inttra2/cvt/rates/mercuryservices/authclientid}" to "\${awsps:/inttra2/cvt/rates/mercuryservices/authclientsecret}"),
        Environment.PROD to ("\${awsps:/inttra2/prod/rates/mercuryservices/authclientid}" to "\${awsps:/inttra2/prod/rates/mercuryservices/authclientsecret}")
)

val eventsSnsArns = mapOf(
        Environment.BBTEST to "arn:aws:sns:us-east-1:localhost:sns_event",
        Environment.INT to "arn:aws:sns:us-east-1:081020446316:inttra_int_sns_event",
        Environment.QA to "arn:aws:sns:us-east-1:642960533737:inttra2_qa_sns_event",
        Environment.CVT to "arn:aws:sns:us-east-1:642960533737:inttra2_cv_sns_event",
        Environment.PROD to "arn:aws:sns:us-east-1:642960533737:inttra2_pr_sns_event"
)
/**
 * Definitions end.
 */

tasks.register("do") {
    doLast {
        Environment.values().forEach { env ->
            val rateApiTargetConfig = if (env == Environment.BBTEST) "$ratesApiConfigDir/sample.yaml" else "$ratesApiConfigDir/${env.dir()}/config.yaml"
            createRatesApiConfig(rateApiTargetConfig, env)
            val rateBatchTargetConfig = if (env == Environment.BBTEST) "$ratesBatchConfigDir/sample.yaml" else "$ratesBatchConfigDir/${env.dir()}/config.yaml"
            createRatesBatchConfig(rateBatchTargetConfig, env)
        }
    }
}

buildscript {
    repositories {
        mavenLocal()
        mavenCentral()
        jcenter()
    }

    dependencies {
        classpath("com.uchuhimo:konf:0.12")
    }
}


data class HttpConnector(val type: String, val port: Int)

class ServerSpec(val baseApplicationPath: String) : ConfigSpec("server") {
    val type by optional("default")
    val rootPath by lazy { baseApplicationPath }
    val applicationContextPath by optional("/")
    val adminContextPath by optional("/admin")
    val applicationConnectors by optional<List<HttpConnector>>(arrayListOf(
            HttpConnector("http", 8080)
    ))
    val adminConnectors by optional<List<HttpConnector>>(arrayListOf(
            HttpConnector("http", 8081)
    ))
    val detailedJsonProcessingExceptionMapper by optional(true)
}

class LoggingSpec(val appLogLevel: String) : ConfigSpec("logging") {
    data class Level(val level: String)

    val level by lazy { appLogLevel }
    val loggers by optional<Map<String, Level>>(mapOf(
            "org.eclipse.jetty" to Level("INFO"),
            "org.apache.http" to Level("INFO"),
            "org.coursera.metrics.datadog.transport" to Level("INFO")
    ))
}

object JerseyClientSpec : ConfigSpec("jerseyClient") {
    val minThreads by optional(32)
    val maxThreads by optional(128)
    val workQueueSize by optional(8)
    val gzipEnabled by optional(true)
    val gzipEnabledForRequests by optional(false)
    val chunkedEncodingEnabled by optional(false)
    val retries by optional(2)
    val timeout by optional("10s")
}

class SecurityResources(val env: Environment) : ConfigSpec("securityResources") {
    val oauthTokenValidationUri by lazy { env.apiHost() + "/auth/validate" }
    val userInfoUri by optional(env.apiHost() + "/auth/validate-user")
    val userPrincipalUri by optional(env.apiHost() + "/auth/principal")
}

class NetworkServiceConfig(val env: Environment) : ConfigSpec("networkServiceConfig") {
    val uri by optional(env.apiHost())
}

class UploadServiceConfig(val env: Environment) : ConfigSpec("uploadServiceConfig") {
    val uri by optional(env.uploadHost())
}

class CurrencyLayerConfig() : ConfigSpec("currencyLayerConfig") {
    val uri by optional("https://apilayer.net")
    val accessKey by optional("5083c79c0e2a5578e5782da12b446dbe")
}

class DynamoDbOptions(val env: Environment, val projectPrefix: String) : ConfigSpec("dynamoDbOptions") {
    val tablesPrefix by lazy { "${env.awsDynamoPrefix}$projectPrefix" }
}

class AuthServiceConfig(val env: Environment) : ConfigSpec("authServiceConfig") {
    val uri by lazy { env.apiHost() }
    val clientId by lazy { authCredentials.get(env)?.first }
    val clientSecret by lazy { authCredentials.get(env)?.second }
}

data class CachingConfig(val cacheMaxSize: Int, val invalidationTimeInSeconds: Int)
class CachingConfigs() : ConfigSpec("cachingConfigs") {
    val geographyConfig by optional(CachingConfig(1000, 300))
    val countryConfig by optional(CachingConfig(250, 300))
    val networkParticipantByScacConfig by optional(CachingConfig(5, 300))
    val networkParticipantByCompanyIdConfig by optional(CachingConfig(10, 60))
    val containerTypeConfig by optional(CachingConfig(10, 300))
}

class DatadogSpec(val env: Environment, val tag: String) : ConfigSpec("metrics") {
    val frequency by optional("5 second")
    val reporters by optional(listOf(
            Reporter("datadog", "https://app.datadoghq.com/api/",
                    listOf("$tag:${env.dir()}"),
                    Transport("http", "6e7a9baece7a210a6b377b816338620a"))
    ))

    data class Reporter(
            val type: String,
            val host: String,
            val tags: List<String>,
            val transport: Transport
    )

    data class Transport(val type: String, val apiKey: String)
}

class MaerskCompanyNameToInttraIdMapping(val env: Environment) : ConfigSpec("maerskCompanyNameToIdConfig") {
    val companyNameToId by lazy { maerskCompanyMapping.get(env) }
}

class EvergreenCompanyNameToInttraIdMapping(val env: Environment) : ConfigSpec("evergreenCompanyNameToIdConfig") {
    val companyNameToId by lazy { evergreenCompanyMapping.get(env) }
}

class SwaggerEnabled(val env: Environment) : ConfigSpec() {
    val swaggerEnabled by optional(env.swaggerEnabled)
}

class AppianWayConfig(val env: Environment) : ConfigSpec("appianWayConfig") {
    val componentName by optional("rates")
    val snsTopicARN by lazy { eventsSnsArns.get(env) }
}

class PodConfig(val env: Environment, val numberOfPods: Int = 2) : ConfigSpec("podConfiguration") {
    val numberOfApplicationInstances by lazy { numberOfPods }
}

class FileStorageConfig(val env: Environment, val bucketName: String) : ConfigSpec("fileStorageConfig") {
    val bucket by lazy { env.awsS3Prefix + bucketName }
    val logPath by optional("rates/logs/ingestion")
}

class QueueConfig(val configRootName: String,
                  val env: Environment,
                  val qName: String,
                  val maxPerPoll: Int,
                  val visibilityTimeout: Int,
                  val pollWait: Int = 5) : ConfigSpec(configRootName) {
    val queueName by lazy { env.awsSqsPrefix + qName }
    val deadLetterQueueName by lazy { env.awsSqsPrefix + qName + "_dlq" }
    val maxMessagesPerPoll by lazy { maxPerPoll }
    val visibilityTimeoutSeconds by lazy { visibilityTimeout }
    val pollWaitTimeSeconds by lazy { pollWait }
}


fun createRatesApiConfig(targetConfig: String, env: Environment) {
    val config = Config {
        addSpec(ServerSpec("/rates"))
        addSpec(LoggingSpec("INFO"))
        addSpec(SwaggerEnabled(env))
        addSpec(JerseyClientSpec)
        addSpec(SecurityResources(env))
        addSpec(NetworkServiceConfig(env))
        addSpec(AuthServiceConfig(env))
        addSpec(DynamoDbOptions(env, "rates_"))
        addSpec(CurrencyLayerConfig())
        addSpec(CachingConfigs())
        addSpec(MaerskCompanyNameToInttraIdMapping(env))
        addSpec(EvergreenCompanyNameToInttraIdMapping(env))
        addSpec(DatadogSpec(env, "rates-api"))
    }
    config.toYaml.toFile(targetConfig)
}

fun createRatesBatchConfig(targetConfig: String, env: Environment) {
    val config = Config {
        addSpec(ServerSpec("/rates/batch"))
        addSpec(LoggingSpec("INFO"))
        addSpec(JerseyClientSpec)
        addSpec(SecurityResources(env))
        addSpec(NetworkServiceConfig(env))
        addSpec(UploadServiceConfig(env))
        addSpec(AuthServiceConfig(env))
        addSpec(DynamoDbOptions(env, "rates_"))
        addSpec(QueueConfig("fileQueueConfig", env, "sqs_rates_inbound", 1, 7200))
        addSpec(QueueConfig("dynamoBackpressureQueueConfig", env, "sqs_rates_dynamo", 10, 60))
        addSpec(FileStorageConfig(env, "rates-workspace"))
        addSpec(PodConfig(env))
        addSpec(AppianWayConfig(env))
        addSpec(CachingConfigs())
        addSpec(MaerskCompanyNameToInttraIdMapping(env))
        addSpec(EvergreenCompanyNameToInttraIdMapping(env))
        addSpec(DatadogSpec(env, "rates-batch"))
    }
    config.toYaml.toFile(targetConfig)
}