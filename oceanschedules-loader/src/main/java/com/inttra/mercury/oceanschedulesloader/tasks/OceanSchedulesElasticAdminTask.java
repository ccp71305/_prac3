package com.inttra.mercury.oceanschedulesloader.tasks;

import com.amazonaws.util.StringUtils;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.utility.ElasticSearchAuthorizationFilter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.entity.ContentType;
import org.apache.http.message.BasicHeader;
import org.apache.http.nio.entity.NStringEntity;
import org.apache.http.util.EntityUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONObject;
import org.codehaus.jettison.json.JSONTokener;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestClient;

/**
 *
 */
@Slf4j
public class OceanSchedulesElasticAdminTask {

    private static final String DATE_PATTERN = "yyyyMMdd";
    private static String esJsonIndexRequest = "";
    private static String esBaseURL = "";

    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter;

    @Inject
    public OceanSchedulesElasticAdminTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
            ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter) throws
            FileNotFoundException {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.elasticSearchAuthorizationFilter = elasticSearchAuthorizationFilter;
        this.esBaseURL = "http://" + oceanSchedulesLoaderConfig.getElasticSearchConfig().
                getEs_node();
        if (Strings.isNullOrEmpty(esJsonIndexRequest)) {
            initialize();
        }
    }

    private void initialize() throws FileNotFoundException {
        StringBuilder result = new StringBuilder("");
        InputStream inputStream = OceanSchedulesElasticAdminTask.class.getResourceAsStream(
                "/config/OceanSchedulesElasticIndexDef.json");
        try (Scanner scanner = new Scanner(inputStream)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                result.append(line).append("\n");
            }
            scanner.close();
        } catch (Exception e) {
            throw e;
        }
        esJsonIndexRequest = result.toString();
    }

    public String createIndex() throws IOException {
        HttpEntity entity = new NStringEntity(esJsonIndexRequest, ContentType.APPLICATION_JSON);
        String indexName = "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().
                getEs_index_base_name() + new SimpleDateFormat(DATE_PATTERN).format(new Date());
        try (RestClient client = getElasticRestClient()) {
            Header[] signedHeaders = elasticSearchAuthorizationFilter.getHeaders(esBaseURL +
                    indexName, "PUT", esJsonIndexRequest.getBytes());
            Response response = client.performRequest("PUT", indexName, Collections.
                    <String, String>emptyMap(), entity, signedHeaders);
            log.info(EntityUtils.toString(response.getEntity()));
        } catch (Exception re) {
            log.error(re.getMessage());
            System.exit(1);
        }
        return indexName;
    }

    public List<String> getIndicesWithAlias() throws IOException {
        HttpEntity entity = new NStringEntity("", ContentType.APPLICATION_JSON);
        String es_index_alias = oceanSchedulesLoaderConfig.getElasticSearchConfig().
                getEs_index_alias();
        String indicesWithAliasURL = "/_alias/" + es_index_alias;
        log.info("Retrieving all indices with configured alias " + es_index_alias);
        log.info("Alias URL -> GET " + indicesWithAliasURL);
        List<String> indiceNamesWithAlias = new ArrayList<>();
        try (RestClient client = getElasticRestClient()) {
            Header[] signedHeaders = elasticSearchAuthorizationFilter.getHeaders(esBaseURL +
                    indicesWithAliasURL, "GET", "".getBytes());
            Response indexWithAliasResponse = client.performRequest("GET", indicesWithAliasURL,
                    Collections.<String, String>emptyMap(), entity, signedHeaders);
            if (200 == indexWithAliasResponse.getStatusLine().getStatusCode()) {
                String indicesJsonString = EntityUtils.toString(indexWithAliasResponse.getEntity());
                log.info("Successful GET indices with configured alias response -> " +
                        indicesJsonString);
                JSONObject jsonObject = new JSONObject(new JSONTokener(indicesJsonString));
                Iterator jsonIterator = jsonObject.keys();
                while (jsonIterator.hasNext()) {
                    indiceNamesWithAlias.add(jsonIterator.next().toString());
                }
            } else {
                log.info("Non 200 response code received from Alias URL -> " + EntityUtils.toString(
                        entity));
            }
        } catch (Exception re) {
            // Not do anything if the alias reassign fails
            log.error(re.getMessage());
        }
        log.info("Found the following indices with configured alias -> " + indiceNamesWithAlias);
        return indiceNamesWithAlias;
    }

    public void reassignAliasToIndex(String indexName, List<String> indicesWithAlias) throws
            IOException {
        try (RestClient client = getElasticRestClient()) {
            HttpEntity entity = new NStringEntity("", ContentType.APPLICATION_JSON);
            addAliasToNewIndex(indexName, client, entity);
            if (indicesWithAlias != null && !indicesWithAlias.isEmpty()) {
                for (String indice : indicesWithAlias) {
                    removeAliasFromOldIndex(client, entity, indice);
                }
            }
        }

    }

    private void removeAliasFromOldIndex(RestClient client, HttpEntity entity,
            String oldAliasIndexName) {
        // Remove Alias from Old Index
        String oldIndexAliasURL = "/" + oldAliasIndexName +
                "/_alias/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().
                        getEs_index_alias();
        log.info("Removing alias from old index with URL -> " + oldIndexAliasURL);
        String responseEntity = null;
        try {
            Header[] signedHeadersOld = elasticSearchAuthorizationFilter.getHeaders(esBaseURL +
                    oldIndexAliasURL, "DELETE", "".getBytes());
            Response deleteResponse = client.performRequest("DELETE", oldIndexAliasURL, Collections.
                    <String, String>emptyMap(), entity, signedHeadersOld);
            responseEntity = EntityUtils.toString(deleteResponse.getEntity());
        } catch (Exception ex) {
            log.info("Remove alias exception -> " + ex.getMessage());
        }
        if (responseEntity != null) {
            log.info("Remove alias response -> " + responseEntity);
        }
    }

    private void addAliasToNewIndex(String indexName, RestClient client, HttpEntity entity) {
        // Add alias to new index
        String aliasURL = indexName + "/_alias/" + oceanSchedulesLoaderConfig.
                getElasticSearchConfig().getEs_index_alias();
        log.info("Adding alias to the new Indice with URL -> " + aliasURL);
        String responseEntity = null;
        try {
            Header[] signedHeadersNew = elasticSearchAuthorizationFilter.getHeaders(esBaseURL +
                    aliasURL, "PUT", "".getBytes());
            Response assignResponse = client.performRequest("PUT", aliasURL, Collections.
                    <String, String>emptyMap(), entity, signedHeadersNew);
            responseEntity = EntityUtils.toString(assignResponse.getEntity());
        } catch (Exception ex) {
            log.info("Add alias exception -> " + ex.getMessage());
        }
        if (responseEntity != null) {
            log.info("Add alias response -> " + responseEntity);
        }
    }

    public void deleteOldIndex(String currentIndex) throws IOException {
        try (RestClient client = getElasticRestClient()) {
            HttpEntity entity = new NStringEntity("", ContentType.APPLICATION_JSON);
            log.info("Retrieving old indices to remove.");
            List<String> indicesToRemove = getOldIndicesToRemove(entity, currentIndex);
            if (indicesToRemove != null && !indicesToRemove.isEmpty()) {
                for (String indiceToRemove : indicesToRemove) {
                    removeIndice(client, entity, indiceToRemove);
                }
            }
        }
    }

    private void removeIndice(RestClient client, HttpEntity entity, String indiceToRemove) {
        String oldIndexURL = "/" + indiceToRemove;
        log.info("Removing indice with URL -> " + oldIndexURL);
        String deleteEntity = null;
        Response deleteResponse = null;
        try {
            Header[] signedHeaders = elasticSearchAuthorizationFilter.getHeaders(esBaseURL +
                    oldIndexURL, "DELETE", "".getBytes());
            deleteResponse = client.performRequest("DELETE", oldIndexURL, Collections.
                    <String, String>emptyMap(), entity, signedHeaders);
            deleteEntity = EntityUtils.toString(deleteResponse.getEntity());
        } catch (Exception re) {
            // Not do anything when the delete fails (due to index not exists)
            log.error(re.getMessage());
        }
        if (deleteEntity != null) {
            log.info("Response entity = " + deleteEntity);
        }
        if (deleteResponse != null) {
            log.info("Response status code = " + deleteResponse.getStatusLine().getStatusCode());
        }
    }

    private RestClient getElasticRestClient() {
        return RestClient
                .builder(new HttpHost(oceanSchedulesLoaderConfig.getElasticSearchConfig().
                        getEs_node(),
                        Integer.parseInt(oceanSchedulesLoaderConfig.getElasticSearchConfig().
                                getEs_port())))
                .build();
    }

    private List<String> getOldIndicesToRemove(HttpEntity entity,
            String currentIndex) throws
            IOException {
        RestClient client = getElasticRestClient();
        List<String> indicesToRemove = new ArrayList<>();
        String indiceListURL = "/_cat/indices";
        log.info("Calling indice list URL -> " + indiceListURL);
        try {
            Response indiceListResponse = client.performRequest("GET", indiceListURL, Collections.
                    <String, String>emptyMap(), entity,
                    new Header[]{new BasicHeader("Accept", "application/json")});
            if (200 == indiceListResponse.getStatusLine().getStatusCode()) {
                String indicesJsonString = EntityUtils.toString(indiceListResponse.getEntity());
                log.info("getIndicesWithAlias() response -> " + indicesJsonString);
                JSONArray jsonArray = new JSONArray(new JSONTokener(indicesJsonString));
                for (int c = 0; c < jsonArray.length(); c++) {
                    JSONObject objectInArray = jsonArray.getJSONObject(c);
                    String indexName = objectInArray.getString("index");
                    if (!StringUtils.isNullOrEmpty(indexName) &&
                            !indexName.startsWith(Pattern.quote(".")) &&
                            !currentIndex.equals(indexName)) {
                        indicesToRemove.add(indexName);
                    }
                }
            } else {
                log.info("Non 200 response code received from indice list URL -> " +
                        indiceListResponse.getStatusLine() + ", " + EntityUtils.
                        toString(indiceListResponse.getEntity()));
            }
            filterOlderThanTwoIndicesByDate(indicesToRemove);
        } catch (Exception re) {
            // Not do anything if the alias reassign fails
            log.error(re.getMessage());
        } finally {
            client.close();
        }
        return indicesToRemove;
    }

    private void filterOlderThanTwoIndicesByDate(List<String> indicesToRemove) {
        log.info("Filtering out indices to remove.");
        if (indicesToRemove != null) {
            if (indicesToRemove.size() <= 2) {
                log.info("2 or less indices are present. Nothing to remove.");
                indicesToRemove.clear();
            } else {
                Map<String, String> indicesByDateMap = new HashMap<>();
                Iterator indiceIterator = indicesToRemove.iterator();
                while (indiceIterator.hasNext()) {
                    String nextIndice = indiceIterator.next().toString();
                    String datePart = nextIndice.replaceAll("[^0-9]", "");
                    indicesByDateMap.put(datePart, nextIndice);
                }
                List<String> indiceByDateKeySet = Lists.newArrayList(indicesByDateMap.keySet());
                indiceByDateKeySet = Ordering.natural().sortedCopy(indiceByDateKeySet);
                Collections.reverse(indiceByDateKeySet);
                log.info("indice date keySet in descending order -> " + indiceByDateKeySet);
                Iterator indiceByDateKeySetIterator = indiceByDateKeySet.iterator();
                int count = 0;
                while (indiceByDateKeySetIterator.hasNext()) {
                    String nextIndice = indiceByDateKeySetIterator.next().toString();
                    if (count < 2) {
                        indicesByDateMap.remove(nextIndice);
                    }
                    count = count + 1;
                }
                log.info("indicesMap to be removed" + indicesByDateMap);
                indicesToRemove.clear();
                indicesByDateMap.keySet().forEach((String key) -> {
                    indicesToRemove.add(indicesByDateMap.get(key));
                });
            }
        }
        log.info("indicesToRemove -> " + indicesToRemove);
    }

}
