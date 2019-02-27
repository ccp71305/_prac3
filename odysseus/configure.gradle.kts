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
val apiConfigDir = "$projectDir/odysseus-api/conf"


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

val authCredentials = mapOf(
        Environment.BBTEST to ("AIS_APP" to "AIS_SECRET"),
        Environment.INT to ("\${awsps:/inttra/int/ais/mercuryservices/authclientid}" to "\${awsps:/inttra/int/ais/mercuryservices/authclientsecret}"),
        Environment.QA to ("\${awsps:/inttra2/qa/ais/mercuryservices/authclientid}" to "\${awsps:/inttra2/qa/ais/mercuryservices/authclientsecret}"),
        Environment.CVT to ("\${awsps:/inttra2/cvt/ais/mercuryservices/authclientid}" to "\${awsps:/inttra2/cvt/ais/mercuryservices/authclientsecret}"),
        Environment.PROD to ("\${awsps:/inttra2/prod/ais/mercuryservices/authclientid}" to "\${awsps:/inttra2/prod/ais/mercuryservices/authclientsecret}")
)
/**
 * Definitions end.
 */

tasks.register("do") {
    doLast {
        Environment.values().forEach { env ->
            val apiTargetConfig = if (env == Environment.BBTEST) "$apiConfigDir/sample.yaml" else "$apiConfigDir/${env.dir()}/config.yaml"
            createApiConfig(apiTargetConfig, env)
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

class SwaggerEnabled(val env: Environment) : ConfigSpec() {
    val swaggerEnabled by optional (env.swaggerEnabled)
}


class FileStorageConfig(val env: Environment, val bucketName: String) : ConfigSpec("fileStorageConfig") {
    val bucket by lazy { env.awsS3Prefix + bucketName }
}


fun createApiConfig(targetConfig: String, env: Environment) {
    val config = Config {
        addSpec(ServerSpec("/ais"))
        addSpec(LoggingSpec("INFO"))
        addSpec(JerseyClientSpec)
        addSpec(SecurityResources(env))
        addSpec(NetworkServiceConfig(env))
        addSpec(AuthServiceConfig(env))
        addSpec(CachingConfigs())
        addSpec(FileStorageConfig(env, "ais-workspace"))
        addSpec(SwaggerEnabled(env))
        addSpec(DatadogSpec(env, "odysseus-api"))
    }
    config.toYaml.toFile(targetConfig)
}