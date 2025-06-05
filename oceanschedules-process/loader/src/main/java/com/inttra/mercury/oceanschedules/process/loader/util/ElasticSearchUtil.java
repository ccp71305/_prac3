package com.inttra.mercury.oceanschedules.process.loader.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.model.IndexDetail;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Cat;
import io.searchbox.core.CatResult;
import io.searchbox.core.Ping;
import io.searchbox.indices.CreateIndex;
import io.searchbox.indices.DeleteIndex;
import io.searchbox.indices.IndicesExists;
import io.searchbox.indices.aliases.AddAliasMapping;
import io.searchbox.indices.aliases.AliasExists;
import io.searchbox.indices.aliases.ModifyAliases;
import io.searchbox.indices.aliases.RemoveAliasMapping;
import io.searchbox.indices.mapping.PutMapping;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

@Slf4j
public class ElasticSearchUtil {
    public static final String AWS_SERVICE_NAME = "es";
    public static final Integer DEFAULT_PORT = 80;
    public static final Integer DEFAULT_NUMBER_OF_SHARDS = 3;
    public static final Integer DEFAULT_NUMBER_OF_REPLICAS = 1;
    public static final String OCEANSCHEDULES_ALIAS_NAME = "oceanschedulesdata";
    public static final String OCEANSCHEDULES_INDEX_PREFIX = "oceanschedulesdata";
    public static final String OCEANSCHEDULES_RESOURCE_TYPE = "oceanschedules";
    public static final Integer READ_TIMEOUT_MILLS = 3000;
    public static final Integer COUNT_TIMEOUT_MILLS = 3000;
    public static final String INDEX_SEPARATOR = "-";
    public static final String INDEX_DATE_FORMAT = "yyyyMMddHHmmss";
    public static final DateTimeFormatter INDEX_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(INDEX_DATE_FORMAT);
    public static final String OS_PRE_FETCH = "os-pre-fetch";
    private static final String OS_INDEX_RESOURCE_FILENAME = "OceanSchedulesElasticIndexDef.json";
    private static final Integer SLEEP_TIMEOUT = 3000;
    private static final int VALID_INDEX_COUNT = 3;
    private static final String IGNORABLE_FAILURE = "Cannot delete indices that are being snapshotted";

    private final JestClient jestClient;
    private final ElasticSearchConfig elasticSearchConfig;

    private static final ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();

    public static final String INDEX_PREFIX= "os-pre-fetch-";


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

    private String createIndexName(String scac, String processDatetime) {
        return (elasticSearchConfig.getEsIndexPrefix() +
                INDEX_SEPARATOR +
                scac +
                INDEX_SEPARATOR +
                processDatetime).toLowerCase();
    }

    /**
     * Finds all index names which contain the given filter
     * @param filter - Substring to be found within an index name
     * @return Returns a list of index names containing the provided filter
     * @throws IOException - If request is not successful
     */
    private List<String> getMatchingIndices(String filter) throws IOException {
        CatResult result = jestClient.execute(new Cat.IndicesBuilder().build());
        List<String> carrierDateIndices = new ArrayList<>();
        if (!result.isSucceeded()) {
            throw new IOException(String.format("Unable to retrieve list of indices due to %s - with error message %s, and error code %s", result.getJsonString(), result.getErrorMessage(), result.getResponseCode()));
        } else if (result.getJsonObject() == null || result.getJsonObject().entrySet().size() == 0) {
            log.warn("No Elasticsearch indices found!");
            return carrierDateIndices;
        }
        filter = filter.toLowerCase();
        String[][] indicesArray = getPlainText(result);
        for (String[] elements : indicesArray) {
            if (elements.length > 2 && !Strings.isNullOrEmpty(elements[2]) && elements[2].contains(filter)) {
                carrierDateIndices.add(elements[2]);
            }
        }
        return carrierDateIndices;
    }

    /**
     * Replaces CatResult.getPlainText() to avoid null objects in response payload
     */
    private String[][] getPlainText(CatResult catResult) {
        JsonObject jsonObject = catResult.getJsonObject();
        String resultPath = catResult.getPathToResult();
        if (jsonObject != null && resultPath != null && jsonObject.has(resultPath) && jsonObject.get(resultPath).isJsonArray()) {
            JsonArray esResultRows = jsonObject.get(resultPath).getAsJsonArray();
            if (!esResultRows.isJsonNull() && esResultRows.size() > 0 && !esResultRows.get(0).isJsonNull() && esResultRows.get(0).isJsonObject()) {
                List<Map.Entry<String, JsonElement>> fieldsInFirstResponseRow = Lists.newArrayList(esResultRows.get(0).getAsJsonObject().entrySet());
                String[][] result = new String[esResultRows.size() + 1][fieldsInFirstResponseRow.size()];
                for(int i = 0; i < fieldsInFirstResponseRow.size(); i++) {
                    result[0][i] = fieldsInFirstResponseRow.get(i).getKey();
                }

                int rowNum = 1;
                for(JsonElement row: esResultRows) {
                    JsonObject currentObj = row.getAsJsonObject();
                    for (int colId = 0; colId < fieldsInFirstResponseRow.size(); colId++) {
                        JsonElement currentElement = currentObj.get(result[0][colId]);
                        if (currentElement != null && !currentElement.isJsonNull()) {
                            result[rowNum][colId] = currentObj.get(result[0][colId]).getAsString();
                        }
                    }
                    rowNum++;
                }
                return result;
            }
        }

        return new String[0][0];
    }

    private void sortByAscendingOrder(List<String> list) {
        list.sort(Comparator.naturalOrder());
    }

    private void createIndex(String indexName) throws IOException {
        JestResult result = jestClient.execute(new CreateIndex.Builder(indexName).build());
        if (!result.isSucceeded()) {
            throw new IOException(String.format("Unable to create index %s due to %s - with error message %s, and error code %s", indexName, result.getJsonString(), result.getErrorMessage(), result.getResponseCode()));
        }
    }

    private boolean indexExists(String indexName) throws IOException {
        JestResult exists = jestClient.execute(new IndicesExists.Builder(indexName).build());
        return exists.isSucceeded();
    }

    private void waitUntilActive(String indexName, int sleepTimeout) throws IOException, InterruptedException {
        int count = 0;
        do {
            if (indexExists(indexName)) {
                break;
            } else {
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
        JestResult mappingResult = jestClient.execute(new PutMapping.Builder(indexName,
                elasticSearchConfig.getEsResourceType(),
                getIndexMapping(OS_INDEX_RESOURCE_FILENAME)).build());
        if (!mappingResult.isSucceeded()) {
            throw new IOException(String.format("Unable to create mapping for index %s due to %s - with error message %s, and error code %s", indexName, mappingResult.getJsonString(), mappingResult.getErrorMessage(), mappingResult.getResponseCode()));
        }
        log.info(String.format("Set mapping for %s", indexName));
    }

    /**
     * Create index for Carrier
     * Index names are in the format of scac-datetime
     *
     * @param scac - SCAC Code
     * @param processDatetime - Datetime when oceanschedules port-pairs are uploaded
     * @return The name of the index which was created
     * @throws IOException - If index already exists
     * @throws InterruptedException - If interrupt is thrown while waiting for index to be created
     */
    public String createCarrierDatetimeIndex(String scac, ZonedDateTime processDatetime) throws IOException, InterruptedException {
        String processDatetimeAsString = INDEX_DATE_TIME_FORMATTER.format(processDatetime);
        String indexName = createIndexName(scac, processDatetimeAsString);

        if (indexExists(indexName)) {
            throw new IOException(String.format("Index %s already exists", indexName));
        }

        createIndex(indexName);
        waitUntilActive(indexName, SLEEP_TIMEOUT);
        log.info("Created index {}", indexName);

        setOSMappingToIndex(indexName);
        return indexName;
    }

    private List<String> getExpiredIndices(String scac) throws IOException {
        List<String> indicesToDelete = new ArrayList<>();
        List<String> scacIndices = getMatchingIndices(INDEX_SEPARATOR + scac + INDEX_SEPARATOR);
        List<String> existingPrefetchIndices= scacIndices.stream().filter(index->index.contains("os-pre-fetch")).toList();
        scacIndices.removeAll(existingPrefetchIndices);
        sortByAscendingOrder(scacIndices);
        int limit = scacIndices.size();
        if ( limit > VALID_INDEX_COUNT) {
            limit -= VALID_INDEX_COUNT;
            for (int i = 0; i < limit; i++) {
                indicesToDelete.add(scacIndices.get(i));
            }
        }
        indicesToDelete.addAll(existingPrefetchIndices);
        return indicesToDelete;
    }

    /**
     * Delete indices that have expired.
     *
     * @param scac                - SCAC Code
     * @throws IOException - If an index cannot be deleted
     */
    public void deleteExpiredIndices(String scac, ZonedDateTime processDate) throws IOException {
        List<String> indicesToDelete = getExpiredIndices(scac);
        for (String indexName : indicesToDelete) {
            deleteIndex(indexName);
        }
    }

    /**
     * Delete specified index
     *
     * @param indexName - Index to be deleted
     * @throws IOException - If delete was not successful
     */
    public void deleteIndex(String indexName) throws IOException {
        JestResult deleteResult = jestClient.execute(new DeleteIndex.Builder(indexName).build());
        if (deleteResult.isSucceeded()) {
            log.info("Deleted expired index {}", indexName);
        } else {
            if (deleteResult.getErrorMessage().contains(IGNORABLE_FAILURE)) {
                log.warn("Ignorable failure was reached {}, DID NOT DELETE INDEX {}", IGNORABLE_FAILURE, indexName);
            } else {
                throw new IOException(String.format("Unable to delete index %s due to %s - with error message %s, and error code %s", indexName, deleteResult.getJsonString(), deleteResult.getErrorMessage(), deleteResult.getResponseCode()));
            }
        }
    }

    /**
     * Determines if an alias is assigned to an index
     * @param alias: Alias name to be checked
     * @param indexName: Name of index to be checked
     * @throws IOException - if assigning or removing an alias fails
     */
    private boolean isAliasAssignedToIndex(String alias, String indexName) throws IOException {
        AliasExists aliasExists = new AliasExists.Builder().addIndex(indexName).alias(alias).build();
        JestResult aliasResult = jestClient.execute(aliasExists);
        return aliasResult.isSucceeded();
    }

    /**
     * Removes the alias name from each index with the list of indices
     *
     * @param alias                   Alias name to be removed
     * @param indices                 List of indices
     * @param existingPrefetchIndices
     * @throws IOException - if removing an alias fails
     */
    private void removeAliasFromIndices(String alias, List<String> indices, List<String> existingPrefetchIndices) throws IOException {
       List<String> indicesToRemoveAlias = new ArrayList<>();
        indicesToRemoveAlias.addAll(indices);
        indicesToRemoveAlias.addAll(existingPrefetchIndices);
        for(String indexName : indicesToRemoveAlias) {
            if (isAliasAssignedToIndex(alias, indexName)) {
                ModifyAliases modifyAliases = new ModifyAliases.Builder(new RemoveAliasMapping.Builder(indexName, alias).build()).build();
                JestResult aliasResult = jestClient.execute(modifyAliases);
                if (!aliasResult.isSucceeded()) {
                    throw new IOException(String.format("Unable to remove alias %s from index %s, due to %s - with error message %s, and error code %s", alias, indexName, aliasResult.getJsonString(), aliasResult.getErrorMessage(), aliasResult.getResponseCode()));
                }
                log.info("Removed alias from {}", indexName);
            } else {
                log.info("No alias for {}", indexName);
            }
        }
    }

    private void assignAlias(String alias, String indexName) throws IOException {
        ModifyAliases modifyAliases = new ModifyAliases.Builder(new AddAliasMapping.Builder((indexName), alias).build()).build();
        JestResult aliasResult = jestClient.execute(modifyAliases);
        if (!aliasResult.isSucceeded()) {
            throw new IOException(String.format("Unable to add alias %s to index %s, due to %s - with error message %s, and error code %s", alias, indexName, aliasResult.getJsonString(), aliasResult.getErrorMessage(), aliasResult.getResponseCode()));
        }
        log.info("Added alias {} to {}", alias, indexName);
    }

    /**
     * Assign alias to latest carrier index
     *
     * @param scac                - SCAC Code
     * @throws IOException - If assignment of alias to latest index failed
     */
    public void assignAliasToMostRecentIndex(String scac, ZonedDateTime processDateTime) throws IOException {
       log.info("Assigning alias to most recent index");
        String alias = elasticSearchConfig.getEsAliasName();
        List<String> scacIndices = getMatchingIndices(INDEX_SEPARATOR + scac + INDEX_SEPARATOR);
        log.info("Scac indices {}", scacIndices);
        if (scacIndices != null && scacIndices.size() > 0) {
           List<String> existingPrefetchIndices= scacIndices.stream().filter(index->index.contains("os-pre-fetch")).toList();
            scacIndices.removeAll(existingPrefetchIndices);
            sortByAscendingOrder(scacIndices);
            String lastIndexName = scacIndices.remove(scacIndices.size() - 1);
            removeAliasFromIndices(alias, scacIndices,existingPrefetchIndices);
            assignAlias(alias, lastIndexName);
        }
    }



    public List<IndexDetail> getPreFetchIndexes(String scac) throws IOException {
        final Ping pingAction = new Ping.Builder().build();
            Cat action = new Cat.IndicesBuilder().setParameter("h", "health,status,index,uuid,pri,rep,docs.count,docs.deleted,store.size,pri.store.size,creation.date.string")
                    .setParameter("format", "json")
                    .build();
            JestResult result = jestClient.execute(action);
            String indexDetailString = result.getJsonString();
            try {
                List<IndexDetail> indexDetails = OBJECT_MAPPER.readValue(indexDetailString, new TypeReference<List<IndexDetail>>() {
                });
                if (indexDetails != null && indexDetails.size() > 0) {
                    return indexDetails.stream().filter(x -> x.getIndex().startsWith(INDEX_PREFIX+scac.toLowerCase())).collect(Collectors.toList());
                } else {
                    return Collections.emptyList();
                }
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }

    }

    public static String getPrefetchIndexName(String scac, ZonedDateTime processDateTime) {

        ZonedDateTime prefetchIndexDate = processDateTime.minusDays(1);
        String prefetchIndexDateString = prefetchIndexDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String prefetchIndexName = ElasticSearchUtil.INDEX_PREFIX + scac.toLowerCase() + "-" + prefetchIndexDateString;
        log.info("Prefetch Index name for scac {} is {}  ", scac, prefetchIndexName);
        return prefetchIndexName;

    }

}

