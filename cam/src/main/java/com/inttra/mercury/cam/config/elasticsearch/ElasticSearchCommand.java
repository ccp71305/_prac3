package com.inttra.mercury.cam.config.elasticsearch;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.ElasticSearchConfig;
import com.inttra.mercury.cam.core.service.es.ElasticSearchIndex;
import com.inttra.mercury.elasticsearch.JestClientBuilder;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import io.searchbox.client.JestClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
public class ElasticSearchCommand extends ConfiguredCommand<ContainerAllocationConfig> {
    private static final Clock clock = Clock.systemUTC();

    public ElasticSearchCommand() {
        super("es-update", "Updates elastic search settings");
    }

    @Override
    protected void run(Bootstrap<ContainerAllocationConfig> bootstrap, Namespace namespace, ContainerAllocationConfig appConfig) throws Exception {
        AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
        ElasticSearchConfig elasticSearchServiceConfig = appConfig.getElasticSearchServiceConfig();
        final AWSSigner awsSigner = new AWSSigner(awsCredentialsProvider, elasticSearchServiceConfig.getRegion(),
                elasticSearchServiceConfig.getService(), () -> LocalDateTime.now(clock));
        final AWSSigningRequestInterceptor requestInterceptor =
                new AWSSigningRequestInterceptor(awsSigner);
        JestClient jestClient = new JestClientBuilder(requestInterceptor, elasticSearchServiceConfig.getEndpointUrl()).getJestClient();

        setUpElasticSearch(jestClient);
    }

    @SneakyThrows
    public static void setUpElasticSearch(JestClient jestClient) {
        String customerIndexNameBase = ElasticSearchIndex.CUSTOMER.getIndexName() + "-v" + LocalDate.now(clock).toString();
        log.info("Setting up customer index, base: " + customerIndexNameBase);
        String customerIndexName = EsUtils.pickFreeIndexName(jestClient, customerIndexNameBase);
        log.info("Customer index name: " + customerIndexName);

        String customerSettings = EsUtils.readFromFile("es/customer-settings.json");
        EsUtils.createIndex(jestClient, customerIndexName, customerSettings);

        String customerMapping = EsUtils.readFromFile("es/customer-type-mapping.json");
        EsUtils.putIndexMapping(jestClient, customerIndexName,
                ElasticSearchIndex.CUSTOMER.getIndexType(), customerMapping);

        Optional<String> indexByAliasOpt = EsUtils.getIndexByAlias(jestClient, ElasticSearchIndex.CUSTOMER.getIndexName());
        if (indexByAliasOpt.isPresent()) {
            String indexByAlias = indexByAliasOpt.get();
            EsUtils.swapAliases(jestClient, ElasticSearchIndex.CUSTOMER.getIndexName(), indexByAlias, customerIndexName);
            EsUtils.reindexAsync(jestClient, indexByAlias, customerIndexName);
        } else {
            EsUtils.addAlias(jestClient, customerIndexName, ElasticSearchIndex.CUSTOMER.getIndexName());
        }
    }
}
