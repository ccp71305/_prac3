package bb;

import com.github.tomakehurst.wiremock.common.ConsoleNotifier;
import com.github.tomakehurst.wiremock.common.SingleRootFileSource;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit.WireMockRule;
import com.github.tomakehurst.wiremock.standalone.JsonFileMappingsSource;
import com.inttra.atlantida.rules.FileBasedClockRule;
import com.inttra.mercury.cam.ContainerAllocationApplication;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.config.ddbmigrations.DynamoTableCommand;
import com.inttra.mercury.cam.config.elasticsearch.ElasticSearchCommand;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBServerRule;
import com.inttra.mercury.cam.core.service.es.ElasticSearchNodeRule;
import io.dropwizard.testing.ConfigOverride;
import io.dropwizard.testing.junit.DropwizardAppRule;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.junit.rules.RuleChain;
import org.junit.rules.TestRule;
import org.junit.runner.Description;
import org.junit.runners.model.Statement;

import java.util.Optional;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

@Slf4j
public class BlackBoxRule implements TestRule {
    private static final String TABLE_PREFIX = "test_";
    private static final String LOCALHOST = "http://127.0.0.1:";
    private static final String BB_TEST_ROOT = "src/test/java/bb";
    public static final String ES_ROOT = "/es";
    private LocalDynamoDBServerRule dynamoDbServerRule;
    private ElasticSearchNodeRule elasticSearchNodeRule;
    private final int appPort = SocketUtils.findFreePort();
    private final int adminPort = SocketUtils.findFreePort();
    private final String appUrl = LOCALHOST + appPort;
    private final String appAdminUrl = LOCALHOST + adminPort;

    public final RuleChain ruleChain;
    private final WireMockConfiguration wireMockOptions;
    private final boolean runElasticSearchServer;

    private final FileBasedClockRule clockRule = new FileBasedClockRule("2018-04-09T10:15:30.00Z");

    /**
     * Does not spin up the ES server
     */
    public BlackBoxRule(String wireMockSubdirectory) {
        this(wireMockSubdirectory, false);
    }

    /**
     * @param wireMockSubdirectory - directory path starting after `src/test/java/bb`,
     *                             e.g. /bookingnotice/wiremock for stubs
     */
    public BlackBoxRule(String wireMockSubdirectory, boolean runElasticSearchServer) {
        this.runElasticSearchServer = runElasticSearchServer;
        wireMockOptions = wireMockConfig()
                .mappingSource(new JsonFileMappingsSource(
                        new SingleRootFileSource(BB_TEST_ROOT)
                                .child(wireMockSubdirectory)))
                .notifier(new ConsoleNotifier(true))
                .port(SocketUtils.findFreePort());

        if (runElasticSearchServer) {
            ruleChain = RuleChain.outerRule(new WireMockRule(wireMockOptions))
                    .around(dynamoDbServerRule = getDynamoDbServerRule())
                    .around(elasticSearchNodeRule = createElasticSearchRule())
                    .around(clockRule)
                    .around(createAppRule(clockRule.getFileName()));
        } else {
            ruleChain = RuleChain.outerRule(new WireMockRule(wireMockOptions))
                    .around(dynamoDbServerRule = getDynamoDbServerRule())
                    .around(clockRule)
                    .around(createAppRule(clockRule.getFileName()));
        }
    }

    @Override
    public Statement apply(Statement base, Description description) {
        return ruleChain.apply(base, description);
    }

    private ElasticSearchNodeRule createElasticSearchRule() {
        return new ElasticSearchNodeRule().addAction(ElasticSearchCommand::setUpElasticSearch);
    }

    private DropwizardAppRule<ContainerAllocationConfig> createAppRule(String clockFilePath) {
        final String wireMockEndpoint = LOCALHOST + wireMockOptions.portNumber();
        log.info("Endpoint info DynamoDB: " + dynamoDbServerRule.getServiceEndpoint());
        if (runElasticSearchServer) {
            log.info("Endpoint info ElasticSearch: " + elasticSearchNodeRule.getServerUri());
        } else {
            log.info("Using wiremock to mock ElasticSearch");
        }
        log.info("Endpoint info WireMock: " + wireMockEndpoint);
        log.info("Endpoint info app: " + appUrl);
        log.info("Endpoint info admin app: " + appAdminUrl);

        return new DropwizardAppRule<>(ContainerAllocationApplication.class, "conf/apptest.yaml", Optional.empty(),
                ConfigOverride.config("dynamoDBPrefix", TABLE_PREFIX),
                ConfigOverride.config("testingConfig.serviceEndpoint", dynamoDbServerRule.getServiceEndpoint()),
                ConfigOverride.config("testingConfig.signingRegion", dynamoDbServerRule.getSigningRegion()),
                ConfigOverride.config("testingConfig.clockFilePath", clockFilePath),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", wireMockEndpoint + "/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", wireMockEndpoint + "/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", wireMockEndpoint + "/auth/principal"),
                ConfigOverride.config("elasticSearchServiceConfig.endpointUrl", runElasticSearchServer ? elasticSearchNodeRule.getServerUri() : wireMockEndpoint + ES_ROOT),
                ConfigOverride.config("server.applicationConnectors[0].port", String.valueOf(appPort)),
                ConfigOverride.config("server.adminConnectors[0].port", String.valueOf(adminPort)),
                ConfigOverride.config("serviceDefinitions[0].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[1].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[2].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[3].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint));
    }

    private LocalDynamoDBServerRule getDynamoDbServerRule() {
        return new LocalDynamoDBServerRule((dynamoDb) ->
                DynamoTableCommand.createResources(new DynamoDbConfig(dynamoDb, TABLE_PREFIX)));
    }

    public String getAppUrl() {
        return appUrl;
    }

    public FileBasedClockRule getClockRule() {
        return clockRule;
    }
}
