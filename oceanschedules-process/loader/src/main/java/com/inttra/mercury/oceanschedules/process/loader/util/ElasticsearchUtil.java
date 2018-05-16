package com.inttra.mercury.oceanschedules.process.loader.util;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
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
public class ElasticsearchUtil {
    public static final String AWS_SERVICE_NAME = "es";
    private static final String OS_INDEX_DEF = "/config/OceanSchedulesElasticIndexDef.json";
    private static final Integer SLEEP_TIMEOUT = 3000;
    private static final int NUMBER_OF_SHARDS = 3;
    private static final int NUMBER_OF_REPLICAS = 1;
    private static final String INDEX_SETTINGS =
            String.format("{\"settings\":{\"number_of_shards\":%d, \"number_of_replicas\":%d}}", NUMBER_OF_SHARDS, NUMBER_OF_REPLICAS);
    private static final String INDEX_SEPARATOR = "-";
    private static final String INDEX_TYPE = "Oceanschedules";
    private static final int VALID_INDEX_COUNT = 3;
    private static final String OCEAN_SCHEDULES_ALIAS = "oceanschedules_data";
    private final JestClient jestClient;

    @Inject
    public ElasticsearchUtil(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    private String getMapping() throws IOException {
        try {
            StringBuilder result = new StringBuilder("");
            try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(OS_INDEX_DEF)) {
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
        return scac + INDEX_SEPARATOR + processDate;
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
     * Assumes index name has the following format:
     *  scac-date-counter
     *  where:
     *  1. scac-date are the same for all elements in the array
     *  2. scac is the carrier scac code
     *  3. date is the date which data was uploaded to elastic search
     *  4. counter is a count of uploads to Elasticsearch within that
     **/
    private int getLastCounterFromCarrierIndices(List<String> carrierDateIndices) {
        if (carrierDateIndices != null && carrierDateIndices.size() > 0) {
            sortByAscendingOrder(carrierDateIndices);
            String lastIndexName = carrierDateIndices.get(carrierDateIndices.size() - 1);
            String[] flds = lastIndexName.split(INDEX_SEPARATOR, -1);
            if (flds.length > 2) {
                return Integer.parseInt(flds[2]);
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
     * Index names are in the format of scac-date-counter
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
        JestResult create = jestClient.execute(new io.searchbox.indices.CreateIndex.Builder(indexName).settings(INDEX_SETTINGS).build());
        if (!create.isSucceeded()) {
            throw new IOException(String.format("Unable to create index: %s due to %s", indexName, create.getErrorMessage()));
        }
    }

    private void waitUntilActive(String indexName) throws IOException, InterruptedException {
        int count = 0;
        do {
            // give Elasticsearch a few seconds to process the create request before defining the mapping
            JestResult waitUntilCreated = jestClient.execute(new IndicesExists.Builder(indexName).build());
            if (waitUntilCreated.isSucceeded()) {
                break;
            }
            else {
                log.info(String.format("Waiting for index %s to be created ...", indexName));
                Thread.sleep(SLEEP_TIMEOUT);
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
                INDEX_TYPE,
                getMapping()).build());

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
            waitUntilActive(indexName);
            log.info(String.format("Created index %s", indexName));
        }

        setOSMappingToIndex(indexName);
        log.info(String.format("Created mapping %s", INDEX_TYPE));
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

    private void removeAlias(List<String> indices, int limit) throws IOException {
        for (int i = 0; i < limit; i++) {
            String indexName = indices.get(i);
            ModifyAliases modifyAliases = new ModifyAliases.Builder(new RemoveAliasMapping.Builder(indexName, OCEAN_SCHEDULES_ALIAS).build()).build();
            JestResult aliasResult = jestClient.execute(modifyAliases);
            if (!aliasResult.isSucceeded()) {
                throw new IOException(String.format("Unable to remove alias %s from index %s, due to %s", OCEAN_SCHEDULES_ALIAS, indexName, aliasResult.getErrorMessage()));
            }
        }
    }

    private void assignAlias(String indexName) throws IOException {
        ModifyAliases modifyAliases = new ModifyAliases.Builder(new AddAliasMapping.Builder((indexName), OCEAN_SCHEDULES_ALIAS).build()).build();
        JestResult aliasResult = jestClient.execute(modifyAliases);
        if (!aliasResult.isSucceeded()) {
            throw new IOException(String.format("Unable to add alias %s to index %s, due to %s", OCEAN_SCHEDULES_ALIAS, indexName, aliasResult.getErrorMessage()));
        }
    }

    /**
     * Assign alias to latest carrier index
     *
     * @param scac - SCAC Code
     * @throws IOException
     */
    public void assignAliasToMostRecentIndex(String scac) throws IOException {
        List<String> scacIndices = getMatchingIndices(scac);
        int size;
        if (scacIndices != null && ((size = scacIndices.size()) > 0) ) {
            size -= 1;
            removeAlias(scacIndices, size);
            assignAlias(scacIndices.get(size));
        }
    }

}
