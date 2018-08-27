package com.inttra.mercury.rates.api.bb;

import com.github.tomakehurst.wiremock.common.ConsoleNotifier;
import com.github.tomakehurst.wiremock.common.SingleRootFileSource;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit.WireMockRule;
import com.github.tomakehurst.wiremock.standalone.JsonFileMappingsSource;
import com.inttra.mercury.rates.api.RatesApplication;
import com.inttra.mercury.rates.api.bb.utils.SocketUtils;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesApplicationConfig;
import io.dropwizard.testing.ConfigOverride;
import io.dropwizard.testing.junit.DropwizardAppRule;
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
    private static final String BB_TEST_ROOT = "src/test/java/com/inttra/mercury/rates/api/bb";
    private LocalDynamoDBServerRule dynamoDbServerRule;
    private final int appPort = SocketUtils.findFreePort();
    private final int adminPort = SocketUtils.findFreePort();
    private final String appUrl = LOCALHOST + appPort;
    private final String appAdminUrl = LOCALHOST + adminPort;
    private final RuleChain ruleChain;
    private final WireMockConfiguration wireMockOptions;

    public BlackBoxRule(String wireMockSubdirectory) {
        wireMockOptions = wireMockConfig()
                .mappingSource(new JsonFileMappingsSource(
                        new SingleRootFileSource(BB_TEST_ROOT)
                                .child(wireMockSubdirectory)))
                .notifier(new ConsoleNotifier(true))
                .port(SocketUtils.findFreePort());

        ruleChain = RuleChain.outerRule(new WireMockRule(wireMockOptions))
                .around(dynamoDbServerRule = getDynamoDbServerRule())
                .around(createAppRule());

    }

    @Override
    public Statement apply(Statement base, Description description) {
        return ruleChain.apply(base, description);
    }

    private DropwizardAppRule<RatesApplicationConfig> createAppRule() {
        final String wireMockEndpoint = LOCALHOST + wireMockOptions.portNumber();
        log.info("Endpoint info DynamoDB: " + dynamoDbServerRule.getServiceEndpoint());
        log.info("Endpoint info WireMock: " + wireMockEndpoint);
        log.info("Endpoint info app: " + appUrl);
        log.info("Endpoint info admin app: " + appAdminUrl);

        return new DropwizardAppRule<>(RatesApplication.class, "conf/apptest.yaml", Optional.empty(),
                ConfigOverride.config("dynamoDbOptions.tablesPrefix", TABLE_PREFIX),
                ConfigOverride.config("dynamoDbOptions.serviceEndpoint", dynamoDbServerRule.getServiceEndpoint()),
                ConfigOverride.config("dynamoDbOptions.signingRegion", dynamoDbServerRule.getSigningRegion()),
                ConfigOverride.config("securityResources.oauthTokenValidationUri", wireMockEndpoint + "/auth/validate"),
                ConfigOverride.config("securityResources.userInfoUri", wireMockEndpoint + "/auth/validate-user"),
                ConfigOverride.config("securityResources.userPrincipalUri", wireMockEndpoint + "/auth/principal"),
                ConfigOverride.config("server.applicationConnectors[0].port", String.valueOf(appPort)),
                ConfigOverride.config("server.adminConnectors[0].port", String.valueOf(adminPort)),
                ConfigOverride.config("serviceDefinitions[0].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[1].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[2].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[3].uri", wireMockEndpoint),
                ConfigOverride.config("serviceDefinitions[4].uri", wireMockEndpoint));
    }

    private LocalDynamoDBServerRule getDynamoDbServerRule() {
        return new LocalDynamoDBServerRule();
    }

    public String getAppUrl() {
        return appUrl;
    }
}
