package com.inttra.mercury.shippinginstruction.elasticsearch;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.shippinginstruction.config.ESConfiguration;
import com.inttra.mercury.shippinginstruction.config.SIApplicationConfig;
import io.dropwizard.core.cli.ConfiguredCommand;
import io.dropwizard.core.setup.Bootstrap;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Count;
import io.searchbox.core.CountResult;
import io.searchbox.indices.IndicesExists;
import io.searchbox.indices.aliases.AddAliasMapping;
import io.searchbox.indices.aliases.ModifyAliases;
import io.searchbox.indices.mapping.PutMapping;
import io.searchbox.indices.reindex.Reindex;
import net.sourceforge.argparse4j.inf.Namespace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.Scanner;

/*
Copy the shipping-instruction-1.0.jar & config.yaml(env specific) to Jenkins/bridge server.
Step 1 : java -jar -Dcommand=create_index  shipping-instruction-1.0.jar  re-index config.yaml
Step 2 : java -jar -Dcommand=copy_index  shipping-instruction-1.0.jar  re-index config.yaml
Step 3 : java -jar -Dcommand=delete_index  shipping-instruction-1.0.jar  re-index config.yaml
Step 4 : java -jar -Dcommand=alias_index  shipping-instruction-1.0.jar  re-index config.yaml
 */

public class ReIndexSI extends ConfiguredCommand<SIApplicationConfig> {

    private static final Logger logger = LoggerFactory.getLogger(CreateIndex.class);

    public ReIndexSI() {
        super("re-index", "Reindex SI Elasticsearch index");
    }

    @Override
    protected void run(Bootstrap<SIApplicationConfig> bootstrap, Namespace namespace,
                       SIApplicationConfig siConfig) throws Exception {

        Properties properties = System.getProperties();
        String command = (String) properties.get("command");
        if ("create_index".equals(command)) {
            createIndex(bootstrap, namespace, siConfig);
        } else if ("copy_index".equals(command)) {
            copyIndex(bootstrap, namespace, siConfig);
        } else if ("validate_index".equals(command)) {
            validateIndex(bootstrap, namespace, siConfig);
        } else if ("delete_index".equals(command)) {
            deleteIndex(bootstrap, namespace, siConfig);
        } else if ("alias_index".equals(command)) {
            aliasIndex(bootstrap, namespace, siConfig);
        } else {
            throw new Exception("Invalid command");
        }
    }

    protected void createIndex(Bootstrap<SIApplicationConfig> bootstrap, Namespace namespace,
                               SIApplicationConfig siConfig) throws Exception {
        ESConfiguration elasticConfig = siConfig.getSiElasticSearch();
        String indexName = siConfig.getReindexESConfiguration().getTargetIndex();

        JestClient client = JestModule.newClient(elasticConfig);

        JestResult exists = client.execute(new IndicesExists.Builder(indexName).build());
        if (exists.isSucceeded()) {
            logger.info(String.format("Index %s already exists", indexName));
        } else {

            String settingsJson = String.format(getResourceAsString("elasticsearch/settings.json"),
                    elasticConfig.getNumberOfShards(),
                    elasticConfig.getNumberOfReplicas());

            JestResult createResult = client.execute(new io.searchbox.indices.CreateIndex.Builder(indexName).settings(settingsJson).build());

            if (!createResult.isSucceeded()) {
                throw new Exception(String.format("Unable to create index: %s", createResult.getErrorMessage()));
            }

            int count = 0;
            do {
                // give Elasticsearch a few seconds to process the create request before defining the mapping

                JestResult waitUntilCreated = client.execute(new IndicesExists.Builder(indexName).build());
                if (waitUntilCreated.isSucceeded()) {
                    break;
                } else {
                    logger.info(String.format("Waiting for index %s to be created ...", indexName));
                    Thread.sleep(3000);
                    count++;
                }

                if (count > 5) {
                    throw new Exception("Failed to create index after 5 tries");
                }

            }
            while (true);

            logger.info(String.format("Created index %s", indexName));
        }

        String mappingJson = getResourceAsString("elasticsearch/mappings.json");

        JestResult mappingResult = client.execute(new PutMapping.Builder(indexName,
                ElasticsearchSupport.MAPPING_NAME,
                mappingJson).build());

        if (!mappingResult.isSucceeded()) {
            throw new Exception(String.format("Unable to create mapping: %s", mappingResult.getErrorMessage()));
        }

        logger.info(String.format("Created mapping %s", ElasticsearchSupport.MAPPING_NAME));
    }

    protected boolean validateIndex(Bootstrap<SIApplicationConfig> bootstrap, Namespace namespace,
                                    SIApplicationConfig siConfig) throws Exception {
        ESConfiguration elasticConfig = siConfig.getSiElasticSearch();
        JestClient client = JestModule.newClient(elasticConfig);

        //validate
        CountResult sourceCount = client.execute(new Count.Builder()
                .addIndex(siConfig.getReindexESConfiguration().getSourceIndex()).build());
        CountResult targetCount = client.execute(new Count.Builder()
                .addIndex(siConfig.getReindexESConfiguration().getTargetIndex()).build());

        logger.info(String.format("Index %s count : %s ", siConfig.getReindexESConfiguration().getSourceIndex(), sourceCount.getCount()));
        logger.info(String.format("Index %s count : %s ", siConfig.getReindexESConfiguration().getTargetIndex(), targetCount.getCount()));

        if (sourceCount.getCount().intValue() == targetCount.getCount().intValue()) {
            logger.info("Validation successful !");
            return true;
        } else {
            logger.info("Validation failed !");
            return false;
        }
    }

    protected void copyIndex(Bootstrap<SIApplicationConfig> bootstrap, Namespace namespace,
                             SIApplicationConfig siConfig) throws Exception {
        ESConfiguration elasticConfig = siConfig.getSiElasticSearch();

        long start = System.currentTimeMillis();
        JestClient client = JestModule.newClient(elasticConfig);

        //copy to index
        ImmutableMap<String, Object> source = ImmutableMap.of("index", siConfig.getReindexESConfiguration().getSourceIndex());
        ImmutableMap<String, Object> dest = ImmutableMap.of("index", siConfig.getReindexESConfiguration().getTargetIndex());
        Reindex reIndexES = new Reindex.Builder(source, dest).waitForCompletion(false).build();
        JestResult result = client.execute(reIndexES);
        if (!result.isSucceeded()) {
            throw new Exception(String.format("Unable to load index: %s", result.getErrorMessage()));
        }
        logger.info(String.format("Request submitted (waitForCompletion=false) for reindex - Source Index :%s to Target Index :%s ",
                siConfig.getReindexESConfiguration().getSourceIndex(),
                siConfig.getReindexESConfiguration().getTargetIndex()));

        while (!validateIndex(bootstrap, namespace, siConfig)) {
            logger.info("Check after 10 seconds");
            Thread.sleep(10000);
        }

        logger.info(String.format("Reindex successful index : %s", siConfig.getReindexESConfiguration().getTargetIndex()));
        logger.info("ReIndex Time taken(ms) :" + (System.currentTimeMillis() - start));
    }

    protected void deleteIndex(Bootstrap<SIApplicationConfig> bootstrap, Namespace namespace,
                               SIApplicationConfig siConfig) throws Exception {
        ESConfiguration elasticConfig = siConfig.getSiElasticSearch();
        JestClient client = JestModule.newClient(elasticConfig);

        //delete index
        JestResult result = client.execute(new io.searchbox.indices.DeleteIndex.Builder(siConfig.getReindexESConfiguration().getSourceIndex()).build());
        if (!result.isSucceeded()) {
            throw new Exception(String.format("Unable to delete index: %s", result.getErrorMessage()));
        }
        logger.info(String.format("Deleted index %s", siConfig.getReindexESConfiguration().getSourceIndex()));
    }

    protected void aliasIndex(Bootstrap<SIApplicationConfig> bootstrap, Namespace namespace,
                              SIApplicationConfig siConfig) throws Exception {
        ESConfiguration elasticConfig = siConfig.getSiElasticSearch();
        JestClient client = JestModule.newClient(elasticConfig);

        //alias
        JestResult result = client.execute(new ModifyAliases.Builder(
                new AddAliasMapping.Builder(siConfig.getReindexESConfiguration().getTargetIndex(),
                        siConfig.getReindexESConfiguration().getAlias()).build()).build());

        if (!result.isSucceeded()) {
            throw new Exception(String.format("Unable to create alias: %s", result.getErrorMessage()));
        }
        logger.info(String.format("Alias %s mapped to %s", siConfig.getReindexESConfiguration().getAlias()
                , siConfig.getReindexESConfiguration().getTargetIndex()));
    }

    @SuppressWarnings("resource")
    private String getResourceAsString(String resource) throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }
}
