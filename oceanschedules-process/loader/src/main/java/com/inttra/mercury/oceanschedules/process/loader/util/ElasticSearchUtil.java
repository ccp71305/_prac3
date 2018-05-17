package com.inttra.mercury.oceanschedules.process.loader.util;

import com.google.common.base.Strings;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.DeleteIndex;
import io.searchbox.indices.IndicesExists;
import io.searchbox.indices.aliases.AddAliasMapping;
import io.searchbox.indices.aliases.GetAliases;
import io.searchbox.indices.aliases.ModifyAliases;
import io.searchbox.indices.aliases.RemoveAliasMapping;
import io.searchbox.indices.mapping.PutMapping;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

@Slf4j
public class ElasticSearchUtil {
    public static final String AWS_SERVICE_NAME = "es";
    public static final Integer DEFAULT_PORT = 80;
    public static final Integer DEFAULT_NUMBER_OF_SHARDS = 3;
    public static final Integer DEFAULT_NUMBER_OF_REPLICAS = 1;
    public static final String OCEANSCHEDULES_ALIAS_NAME = "oceanschedulesdata";
    public static final String OCEANSCHEDULES_INDEX_PREFIX = "oceanschedulesdata";
    public static final String OCEANSCHEDULES_RESOURCE_FOR_SPARK = "oceanschedules";
    public static final String INDEX_SEPARATOR = "-";
    private static final String OS_INDEX_RESOURCE_FILENAME = "/config/OceanSchedulesElasticIndexDef.json";
    private static final Integer SLEEP_TIMEOUT = 3000;
    private static final String INDEX_SETTINGS_PATTERN = "{\"settings\":{\"number_of_shards\":%d, \"number_of_replicas\":%d}}";
    private static final int COUNTER_POSITION_WITHIN_INDEX = 3;
    private static final int VALID_INDEX_COUNT = 3;

    private final JestClient jestClient;
    private final ElasticSearchConfig elasticSearchConfig;

    @Inject
    public ElasticSearchUtil(JestClient jestClient,
                             ElasticSearchConfig elasticSearchConfig) {
        this.jestClient = jestClient;
        this.elasticSearchConfig = elasticSearchConfig;
    }

    private String getIndexMapping(String resourceFileName) throws IOException {
        try {
            StringBuilder result = new StringBuilder();
            try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourceFileName)) {
                try (Scanner scanner = new Scanner(inputStream)) {
                    while (scanner.hasNextLine()) {
                        String line = scanner.nextLine();
                        result.append(line).append("\n");
                    }
                }
            }
            return result.toString();
        } catch (IOException e) {
            throw new IOException("Could not get JSON Index Map", e);
        }
    }

    private String createIndexName(String scac, String processDate) {
        return elasticSearchConfig.getEsIndexPrefix() +
                INDEX_SEPARATOR +
                scac +
                INDEX_SEPARATOR +
                processDate;
    }

    private Set<Map.Entry<String,JsonElement>> getAllAliases() throws IOException {
        JestResult aliasResult = jestClient.execute(new GetAliases.Builder().build());
        if (!aliasResult.isSucceeded()) {
            throw new IOException(String.format("Unable to retrieve aliases %s", aliasResult.getErrorMessage()));
        } else if (aliasResult.getJsonObject() == null || aliasResult.getJsonObject().entrySet().size() == 0) {
            log.warn("No Elasticsearch indices found!");
        } else if (aliasResult.isSucceeded()) {
            return aliasResult.getJsonObject().entrySet();
        }
        return new HashSet<>();
    }


    private List<String> getMatchingIndices(String filter) throws IOException {
        Set<Map.Entry<String,JsonElement>> entries = getAllAliases();
        List<String> carrierDateIndices = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : entries) {
            if (entry.getKey().contains(filter)) {
                carrierDateIndices.add(entry.getKey());
            }
        }
        return carrierDateIndices;
    }

    /**
     * Returns the last counter used within a Carrier Index
     *
     * Assumes index name has the following format: prefix-scac-date-counter
     *  where:
     *  1. prefix = Some text identifying all similar indices (e.g. os-data)
     *  2. scac = the carrier scac code
     *  3. date = the date which data was uploaded to elastic search
     *  4. counter = a sequence counter incrementing for each  upload to Elasticsearch
     **/
    private int getLastCounterFromCarrierIndices(List<String> carrierDateIndices) {
        if (carrierDateIndices != null && carrierDateIndices.size() > 0) {
            sortByAscendingOrder(carrierDateIndices);
            String lastIndexName = carrierDateIndices.get(carrierDateIndices.size() - 1);
            String[] flds = lastIndexName.split(INDEX_SEPARATOR, -1);
            if (flds.length > COUNTER_POSITION_WITHIN_INDEX) {
                return Integer.parseInt(flds[COUNTER_POSITION_WITHIN_INDEX]);
            }
        }
        return 0;
    }

    private void sortByAscendingOrder(List<String> list) {
        sortList(list, Comparator.naturalOrder());
    }

    private void sortList(List<String> list, Comparator comparator) {
        list.sort(comparator);
    }

    /**
     * Get the next valid Elasticsearch Index Name for Ocean Schedules
     * Index name format os prefix-scac-date-counter
     * Where counter represents the number of times the index was loaded for a given day
     *
     * @param scac - SCAC Code
     * @param processDate - Date which oceanschedules port-pairs are uploaded
     * @return - Next higher counter, starting with 1
     * @throws IOException
     */
    public String getNextCarrierDateIndex(String scac, String processDate) throws IOException {
        String indexName = createIndexName(scac, processDate);
        List<String> carrierDateIndices = getMatchingIndices(indexName);
        int lastCounter = getLastCounterFromCarrierIndices(carrierDateIndices);
        return indexName + INDEX_SEPARATOR + String.valueOf(++lastCounter);
    }

    private void createIndex(String indexName) throws IOException {
        String indexSettings = String.format(INDEX_SETTINGS_PATTERN, elasticSearchConfig.getNumberOfShards(), elasticSearchConfig.getNumberOfReplicas());
        JestResult create = jestClient.execute(new io.searchbox.indices.CreateIndex.Builder(indexName).settings(indexSettings).build());
        if (!create.isSucceeded()) {
            throw new IOException(String.format("Unable to create index: %s due to %s", indexName, create.getErrorMessage()));
        }
    }

    private void waitUntilActive(String indexName, int sleepTimeout) throws IOException, InterruptedException {
        int count = 0;
        do {
            // give Elasticsearch a few seconds to process the create request before defining the mapping
            JestResult waitUntilCreated = jestClient.execute(new IndicesExists.Builder(indexName).build());
            if (waitUntilCreated.isSucceeded()) {
                break;
            }
            else {
                log.info(String.format("Waiting for index %s to be created ...", indexName));
                Thread.sleep(sleepTimeout);
                count++;
            }

            if (count > 5) {
                throw new IOException("Failed to create index after 5 tries");
            }

        }
        while (true);
    }

    private void setOSMappingToIndex(String indexName) throws IOException {
        JestResult mapping = jestClient.execute(new PutMapping.Builder(indexName,
                elasticSearchConfig.getEsAliasName(),
                getIndexMapping(OS_INDEX_RESOURCE_FILENAME)).build());

        if (!mapping.isSucceeded()) {
            throw new IOException(String.format("Unable to create mapping: for index %s, with error %s", indexName, mapping.getErrorMessage()));
        }
    }

    /**
     * Create index for the next valid Carrier Index Name
     * Index names are in the format of scac-date-counter
     * Where counter represents the number of times the index was loaded for a given day
     *
     * @param scac - SCAC Code
     * @param processDate - Date which oceanschedules port-pairs are uploaded
     * @return String - Name of index which was created
     * @throws IOException
     * @throws InterruptedException
     */
    public String createNextCarrierDateIndex(String scac, String processDate) throws IOException, InterruptedException {
        String indexName = getNextCarrierDateIndex(scac, processDate);
        JestResult exists = jestClient.execute(new IndicesExists.Builder(indexName).build());
        if (exists.isSucceeded()) {
            log.info("Index {} already exists", indexName);
        } else {
            createIndex(indexName);
            waitUntilActive(indexName, SLEEP_TIMEOUT);
            log.info(String.format("Created index %s", indexName));
        }

        setOSMappingToIndex(indexName);
        log.info(String.format("Created mapping for %s", elasticSearchConfig.getEsAliasName()));
        return indexName;
    }

    private List<String> getExpiredIndices(String scac) throws IOException {
        List<String> indicesToDelete = new ArrayList<>();
        List<String> scacIndices = getMatchingIndices(scac);
        sortByAscendingOrder(scacIndices);
        int limit = 0;
        if (scacIndices != null && ((limit = scacIndices.size()) > VALID_INDEX_COUNT) ) {
            limit -= VALID_INDEX_COUNT;
            for (int i = 0; i < limit; i++) {
                indicesToDelete.add(scacIndices.get(i));
            }
        }
        return indicesToDelete;
    }

    /**
     * Delete indices that have expired.
     *
     * @param scac - SCAC Code
     * @throws IOException
     */
    public void deleteExpiredIndices(String scac) throws IOException {
        List<String> indicesToDelete = getExpiredIndices(scac);
        for (String indexName : indicesToDelete) {
            JestResult deleteResult = jestClient.execute(new DeleteIndex.Builder(indexName).build());
            if (!deleteResult.isSucceeded()) {
                throw new IOException(String.format("Unable to delete index %s, due to %s", indexName, deleteResult.getErrorMessage()));
            }
        }
    }

    private void removeAlias(String alias, List<String> indices, int limit) throws IOException {
        for (int i = 0; i < limit; i++) {
            String indexName = indices.get(i);
            ModifyAliases modifyAliases = new ModifyAliases.Builder(new RemoveAliasMapping.Builder(indexName, alias).build()).build();
            JestResult aliasResult = jestClient.execute(modifyAliases);
            if (!aliasResult.isSucceeded()) {
                throw new IOException(String.format("Unable to remove alias %s from index %s, due to %s", alias, indexName, aliasResult.getErrorMessage()));
            }
        }
    }

    private void assignAlias(String alias, String indexName) throws IOException {
        ModifyAliases modifyAliases = new ModifyAliases.Builder(new AddAliasMapping.Builder((indexName), alias).build()).build();
        JestResult aliasResult = jestClient.execute(modifyAliases);
        if (!aliasResult.isSucceeded()) {
            throw new IOException(String.format("Unable to add alias %s to index %s, due to %s", alias, indexName, aliasResult.getErrorMessage()));
        }
    }

    /**
     * Assign alias to latest carrier index
     *
     * @param scac - SCAC Code
     * @throws IOException
     */
    public void assignAliasToMostRecentIndex(String scac) throws IOException {
        String alias = elasticSearchConfig.getEsAliasName();
        List<String> scacIndices = getMatchingIndices(scac);
        int size;
        if (scacIndices != null && ((size = scacIndices.size()) > 0) ) {
            size -= 1;
            removeAlias(alias, scacIndices, size);
            assignAlias(alias, scacIndices.get(size));
        }
    }

}
