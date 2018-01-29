package com.inttra.mercury.cam.config.elasticsearch;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.google.common.base.Charsets;
import com.google.common.collect.ImmutableMap;
import com.google.common.io.Resources;
import com.google.gson.JsonObject;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.ElasticSearchConfig;
import com.inttra.mercury.cam.core.service.es.ElasticSearchIndex;
import com.inttra.mercury.elasticsearch.JestClientBuilder;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import io.searchbox.action.GenericResultAbstractAction;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.CreateIndex;
import io.searchbox.indices.aliases.GetAliases;
import io.searchbox.indices.mapping.PutMapping;
import io.searchbox.indices.reindex.Reindex;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.xcontent.XContentType;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
public class ElasticSearchCommand extends ConfiguredCommand<ContainerAllocationConfig> {
    private final Clock clock = Clock.systemUTC();
    private JestClient jestClient;
    private String customerIndexName;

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
        jestClient = new JestClientBuilder(requestInterceptor, elasticSearchServiceConfig.getEndpointUrl()).getJestClient();
        customerIndexName = ElasticSearchIndex.CUSTOMER.getIndexName() + "-v" + LocalDate.now(clock).toString();

        resetElasticSearch();
    }

    private void resetElasticSearch() throws IOException {
        customerIndexName = pickFreeIndexName(customerIndexName);
        log.info("Customer index name: " + customerIndexName);

        createCustomerIndex();
        putCustomerMapping();

        reindex(ElasticSearchIndex.CUSTOMER.getIndexName(), customerIndexName);
    }

    private void reindex(String sourceIndex, String destIndex) {
        log.info("Reindexing " + sourceIndex + " -> " + destIndex);
        ImmutableMap<String, Object> source = ImmutableMap.of("index", sourceIndex);
        ImmutableMap<String, Object> dest = ImmutableMap.of("index", destIndex);
        Reindex reindex1 = new Reindex.Builder(source, dest)
                .waitForCompletion(true)
                .script(ImmutableMap.of(
                        "lang", "painless",
                        "inline", "ctx._id = ctx._source['customerKey']"
                ))
                .build();
        jestExecute(reindex1);
        log.info("Done reindexing " + sourceIndex + " -> " + destIndex);
    }

    private String pickFreeIndexName(String indexName) {
        int version = 1;
        while (getIndexByName(indexName) != null) {
            indexName = indexName + "-" + version;
        }
        return indexName;
    }

    private JsonObject getIndexByName(String indexName) {
        GetAliases getAliases = new GetAliases.Builder().build();
        JestResult result = jestExecute(getAliases);
        JsonObject index = result.getJsonObject().getAsJsonObject(indexName);
        log.info("Index exists: " + index);
        return index;
    }

    private void putCustomerMapping() {
        log.info("Create mapping");
        String mapping = getMappingStr();
        PutMapping putMapping = new PutMapping.Builder(customerIndexName,
                ElasticSearchIndex.CUSTOMER.getIndexType(),
                mapping).build();
        JestResult mappingResult = jestExecute(putMapping);
        log.info("Mapping created." + mappingResult.isSucceeded());
    }

    private void createCustomerIndex() throws IOException {
        log.info("Creating index");
        String settings = Resources.toString(Resources.getResource("es/customer-settings.json"), Charsets.UTF_8);
        CreateIndex createIndex = new CreateIndex.Builder(customerIndexName)
                .settings(Settings.builder().loadFromSource(settings, XContentType.JSON).build().getAsMap())
                .build();
        JestResult createIndexResult = jestExecute(createIndex);
        log.info("Index created: " + createIndexResult.isSucceeded());
    }

    private String getMappingStr() {
        try {
            return Resources.toString(Resources.getResource("es/customer-type-mapping.json"), Charsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private JestResult jestExecute(GenericResultAbstractAction action) {
        try {
            JestResult execute = jestClient.execute(action);
            if (!execute.isSucceeded()) {
                throw new RuntimeException("Jest op is not successful: " + execute.getErrorMessage());
            }
            return execute;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
