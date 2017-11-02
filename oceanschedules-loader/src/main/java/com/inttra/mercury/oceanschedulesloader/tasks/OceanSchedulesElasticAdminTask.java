package com.inttra.mercury.oceanschedulesloader.tasks;

import com.amazonaws.util.StringUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.client.HttpResponseException;
import org.apache.http.entity.ContentType;
import org.apache.http.message.BasicHeader;
import org.apache.http.nio.entity.NStringEntity;
import org.apache.http.util.EntityUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.codehaus.jettison.json.JSONTokener;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.client.RestClient;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.utility.ElasticSearchAuthorizationFilter;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * This class will manage the Elastic Search Tasks
 * - Create new index
 * - Delete indexes older than two days
 * - Reassign aliases
 * This class assumes the all configuration objects are not null
 * and all their required fields are "valid" (not null or empty)
 */
@Slf4j
public class OceanSchedulesElasticAdminTask {

    private static final String OS_INDEX_DEF = "/config/OceanSchedulesElasticIndexDef.json";
    private static final String DATE_PATTERN = "yyyyMMdd";
    private static final String ALIAS = "/_alias/";
    private static final String INDICES_LIST_URL = "/_cat/indices";
    private static final Header[] UNSIGNED_HEADERS = new Header[]{new BasicHeader("Accept", "application/json")};
    private static String esJsonIndexRequest = "";
    private static String esBaseURL = "";
    private static String esAlias = "";

    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter;

    @Inject
    public OceanSchedulesElasticAdminTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                                          ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.elasticSearchAuthorizationFilter = elasticSearchAuthorizationFilter;
    }

    /**
     * Set default values for esBaseURL amd esJsonIndexRequest
     * @throws ConfigurationException - Throw configuration exception when unable to set default values
     */
    public void setDefaultValues() throws ConfigurationException {
        setDefaultValueForEsBaseURL();
        setDefaultValueForEsJsonIndexRequest();
        setDefaultValueForEsAlias();
        log.info("Set default values");
    }

    private void setDefaultValueForEsBaseURL() {
        esBaseURL = "http://" + oceanSchedulesLoaderConfig.getElasticSearchConfig(). getEs_node();
    }

    private void setDefaultValueForEsJsonIndexRequest() throws  ConfigurationException {
        try {
            StringBuilder result = new StringBuilder("");
            try (InputStream inputStream = OceanSchedulesElasticAdminTask.class.getResourceAsStream(OS_INDEX_DEF)) {
                try (Scanner scanner = new Scanner(inputStream)) {
                    while (scanner.hasNextLine()) {
                        String line = scanner.nextLine();
                        result.append(line).append("\n");
                    }
                }
            }
            esJsonIndexRequest = result.toString();

            //URL resource = OceanSchedulesElasticAdminTask.class.getResource(OS_INDEX_DEF);
            //esJsonIndexRequest = new String(Files.readAllBytes(Paths.get(resource.toURI())));
        } catch (IOException e) {
            throw new ConfigurationException("Could not create JSON Index Request", e);
        }
    }

    private void setDefaultValueForEsAlias() {
        esAlias = ALIAS + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();
    }

    private void validateResponseStatus(Response response, String uri) throws HttpResponseException{
        int status = response.getStatusLine().getStatusCode();
        if (status != 200) {
            throw new HttpResponseException(status, "Invalid response code returned from URL -> " + uri);
        }
    }

    private Response getAnyResponseWithSignedHeader(String uri,
                                                    String method,
                                                    String payload) throws IOException, InvalidKeyException, NoSuchAlgorithmException {
        String url = esBaseURL + uri;
        Header[] signedHeaders;
        if (oceanSchedulesLoaderConfig.getElasticSearchConfig().getRequires_authorization()) {
            signedHeaders = elasticSearchAuthorizationFilter.getHeaders(url, method, payload.getBytes());
        } else {
            signedHeaders = UNSIGNED_HEADERS;
        }
        return getResponse(uri, method, payload, signedHeaders, false );
    }

    private Response getResponseWithSignedHeader(String uri,
                                                 String method,
                                                 String payload) throws IOException, InvalidKeyException, NoSuchAlgorithmException {
        String url = esBaseURL + uri;
        Header[] signedHeaders;
        if (oceanSchedulesLoaderConfig.getElasticSearchConfig().getRequires_authorization()) {
            signedHeaders = elasticSearchAuthorizationFilter.getHeaders(url, method, payload.getBytes());
        } else {
            signedHeaders = UNSIGNED_HEADERS;
        }
        return getResponse(uri, method, payload, signedHeaders, true );
    }

    private Response getResponseWithoutSignedHeader(String uri,
                                                    String method,
                                                    String payload) throws IOException  {
        Header[] headers = UNSIGNED_HEADERS;
        return getResponse(uri, method, payload, headers, true );
    }

    private Response getResponse(String uri,
                                 String method,
                                 String payload,
                                 Header[] headers,
                                 boolean checkResponse) throws IOException {
        try(RestClient client = getElasticRestClient()) {
            log.info("Request URL -> {} , Method -> {}", uri, method);
            HttpEntity entity = new NStringEntity(payload, ContentType.APPLICATION_JSON);
            Response response = null;
            try {
                response = client.performRequest(method, uri, Collections.emptyMap(), entity, headers);
            } catch (ResponseException e) {
                throw new IOException("Request to '" + uri + "' with method '" + method + "' caused a null response",e);
            }
            if (checkResponse) {
                validateResponseStatus(response, uri);
            }
            return response;
        }
    }

    private List<String> getIndexListFromJsonString(String indicesJsonString) throws JSONException {
        List<String> indicesNamesWithAlias = new ArrayList<>();
        JSONObject jsonObject = new JSONObject(new JSONTokener(indicesJsonString));
        Iterator jsonIterator = jsonObject.keys();
        while (jsonIterator.hasNext()) {
            indicesNamesWithAlias.add(jsonIterator.next().toString());
        }
        log.info("Converted JSON to List of ES indices -> {}", indicesNamesWithAlias);
        return indicesNamesWithAlias;
    }

    /**
     * Create a list of ES indices with alias name from ES Configuration Object
     * @return List containing the names of ES indices with aliases
     * @throws IOException - Thrown when IO error is raised
     * @throws InvalidKeyException - Thrown when creating signed headers
     * @throws NoSuchAlgorithmException - Thrown when creating signed headers
     * @throws JSONException - Thrown when unable to convert response to JSON
     */
    public List<String> getIndicesWithAlias() throws IOException, InvalidKeyException, NoSuchAlgorithmException, JSONException {
        log.info("Retrieving all indices with aliases URL -> {}", esAlias);
        Response indexWithAliasResponse = getResponseWithSignedHeader(
                esAlias,
                "GET",
                "");

        String indicesJsonString = EntityUtils.toString(indexWithAliasResponse.getEntity());
        if (indicesJsonString == null) {
            throw new JSONException("Response entity is NULL. Could not parse entity into JSON string.");
        }
        log.info("Retrieved indices -> {}", indicesJsonString);
        return getIndexListFromJsonString(indicesJsonString);
    }

    /**
     * Create a new Elasticsearch Index by appending the current system date to the base index name
     * @return String containing the name of the new index
     * @throws IOException - Thrown when IO error is raised
     * @throws InvalidKeyException - Thrown when creating signed headers
     * @throws NoSuchAlgorithmException - Thrown when creating signed headers
     */
    public String createIndexWithCurrentDate() throws IOException, InvalidKeyException, NoSuchAlgorithmException {
        String indexName = "/" +
                oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_base_name() +
                new SimpleDateFormat(DATE_PATTERN).format(new Date());
        log.info("Creating ES index for current date -> {}", indexName);
        // NOTE: Adding an index that already exists will raise an error
        // AND checking for an index name that doesn't exist will throw an exception
        // So removed code to check for existing index name.
        getResponseWithSignedHeader( indexName,
                "PUT",
                esJsonIndexRequest);
        return indexName;
    }

    /**
     * Remove alias from any previous index and assign it to current index
     * @param indexName - Current index which should have alias
     * @param indicesWithAlias - List of indices with aliases
     */
    public void reassignAliasToIndex(String indexName, List<String> indicesWithAlias) throws IOException, InvalidKeyException, NoSuchAlgorithmException {
        addAliasToNewIndex(indexName);
        if (indicesWithAlias != null && !indicesWithAlias.isEmpty()) {
            for (String oldIndexNameWithAlias : indicesWithAlias) {
                removeAliasFromOldIndex(oldIndexNameWithAlias);
            }
        }
    }

    private void addAliasToNewIndex(String indexName) throws IOException, InvalidKeyException, NoSuchAlgorithmException {
        String aliasURL = indexName + esAlias;
        log.info("Assigning alias to index -> {}", aliasURL);
        Response assignResponse = getResponseWithSignedHeader( aliasURL,
                "PUT",
                "");

        String responseEntity = EntityUtils.toString(assignResponse.getEntity());
        if (responseEntity == null) {
            log.warn("Entity response is NULL after attempting to assign alias to current index -> {}", aliasURL);
        } else {
            log.info("Response Entity -> {}", responseEntity);
        }

    }

    private void removeAliasFromOldIndex(String oldIndexNameWithAlias) throws IOException, InvalidKeyException, NoSuchAlgorithmException {
        String oldIndexAliasURL = "/" + oldIndexNameWithAlias + esAlias;
        log.info("Removing alias from old index with URL -> {}", oldIndexAliasURL);
        Response deleteResponse = getResponseWithSignedHeader( oldIndexAliasURL,
                "DELETE",
                "");
        String responseEntity = EntityUtils.toString(deleteResponse.getEntity());
        if (responseEntity == null) {
            log.warn("Entity response is NULL after attempting to assing alias to current index -> {}", oldIndexAliasURL);
        } else {
            log.info("Response Entity -> {}", responseEntity);
        }
    }

    /**
     * Delete indexes older than 2 days from current index
     * @param currentIndex - Index which was just created (with current system date)
     */
    public void deleteIndexOlderThan2Days(String currentIndex) throws IOException, InvalidKeyException, NoSuchAlgorithmException, JSONException {
        List<String> indicesToRemove = getIndicesOlderThanTwoDays(currentIndex);
        if (indicesToRemove != null && !indicesToRemove.isEmpty()) {
            for (String indexToRemove : indicesToRemove) {
                removeIndex(indexToRemove);
            }
        }
    }

    private List<String> getIndicesOlderThanTwoDays(String currentIndex) throws IOException, JSONException {
        log.info("Get list indices  from  -> {}", INDICES_LIST_URL);
        Response indexListResponse = getResponseWithoutSignedHeader( INDICES_LIST_URL,
                "GET",
                "");

        String indicesJsonString = EntityUtils.toString(indexListResponse.getEntity());
        if (indicesJsonString == null) {
            throw new JSONException("Response entity is NULL. Could not parse entity into JSON string.");
        }
        log.info("Successful retrieved indices -> {}", indicesJsonString);

        List<String> indicesToRemove = getIndicesFromJsonString(indicesJsonString, currentIndex);
        filterUnwantedIndices(indicesToRemove);
        return indicesToRemove;
    }

    /**
     * This method will:
     * - Convert a string (containing a JSON structure) into a JSON Array
     * - Get an ES Index Name from each JSON Object within the JSON Array
     * - Add the ES Index Name to a List, ONLY IF
     *   - The name is not null
     *   - The name doesn't start with a '.'
     *   - The name doesn't match the current ES index (newly created index with today's date)
     * @param indicesJsonString - String containing JSON structure which represents a list of ES indices
     * @param currentIndex - Newly created ES index with today's date
     * @return - A list containing all "valid" (as defined above) ES index names
     * @throws JSONException - Thrown when there is an invalid JSON structure
     */
    private List<String> getIndicesFromJsonString(String indicesJsonString, String currentIndex) throws JSONException {
        final String es_alias = oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();
        // remove slash from current index, if it exists
        String fixedCurrentIndex = currentIndex;
        if (currentIndex.charAt(0) == '/') {
            fixedCurrentIndex = currentIndex.substring(1);
        }
        List<String> indicesToRemove = new ArrayList<>();
        JSONArray jsonArray = new JSONArray(new JSONTokener(indicesJsonString));
        for (int c = 0; c < jsonArray.length(); c++) {
            JSONObject objectInArray = jsonArray.getJSONObject(c);
            String indexName = objectInArray.getString("index");
            if (!StringUtils.isNullOrEmpty(indexName) &&
                    !indexName.substring(0, 1).equals(".") &&
                    !indexName.equalsIgnoreCase(fixedCurrentIndex) &&
                    indexName.contains(es_alias)) {
                indicesToRemove.add(indexName);
            }
        }
        log.info("Indices list -> {}", indicesToRemove);
        return  indicesToRemove;
    }

    /**
     * Assuming index names are dates in YYYYMMDD format, this method
     * will order the list of index names in descending date order and
     * then remove the first two indexes from the list.
     * Any remaining index will be removed from Elasticsearch
     * @param indicesToRemove - List of all indexes except for the currentIndex
     *                        and any index starting with '.'
     */
    private void filterUnwantedIndices(List<String> indicesToRemove) {
        if (indicesToRemove.size() <= 2) {
            log.info("2 or less indices are present. Nothing to remove.");
            indicesToRemove.clear();
            return;
        }
        Map<String, String> indicesByDateMap = indicesListToMap(indicesToRemove);
        List<String> indicesByDateKeySet = orderKeysInReverseDateOrder(indicesByDateMap);
        removeFirstTwoKeysFromIndexMap(indicesByDateKeySet, indicesByDateMap);
        log.info("indicesMap -> {}", indicesByDateMap);
        setIndicesToRemoveFromIndexMap(indicesToRemove, indicesByDateMap);
        log.info("indicesToRemove -> {}", indicesToRemove);
    }

    private Map<String, String> indicesListToMap(List<String> indicesToRemove) {
        Map<String, String> indicesByDateMap = new HashMap<>();
        for (Object indexToRemove : indicesToRemove) {
            String nextIndex = indexToRemove.toString();
            String datePart = nextIndex.replaceAll("[^0-9]", "");
            indicesByDateMap.put(datePart, nextIndex);
        }
        return indicesByDateMap;
    }

    private  List<String> orderKeysInReverseDateOrder(Map<String, String> indicesByDateMap) {
        List<String> indicesByDateKeySet = Lists.newArrayList(indicesByDateMap.keySet());
        indicesByDateKeySet = Ordering.natural().sortedCopy(indicesByDateKeySet);
        Collections.reverse(indicesByDateKeySet);
        log.info("indices date keySet in descending order -> {}", indicesByDateKeySet);
        return indicesByDateKeySet;
    }

    private void removeFirstTwoKeysFromIndexMap(List<String> indicesByDateKeySet, Map<String, String> indicesByDateMap) {
        Iterator indicesByDateKeySetIterator = indicesByDateKeySet.iterator();
        int count = 0;
        while (indicesByDateKeySetIterator.hasNext()) {
            String nextIndice = indicesByDateKeySetIterator.next().toString();
            if (count < 2) {
                indicesByDateMap.remove(nextIndice);
            }
            count = count + 1;
        }
    }

    private void setIndicesToRemoveFromIndexMap(List<String> indicesToRemove, Map<String, String> indicesByDateMap) {
        indicesToRemove.clear();
        for (String key : indicesByDateMap.keySet()) {
            indicesToRemove.add(indicesByDateMap.get(key));
        }
    }

    private void removeIndex(String indexToRemove) throws IOException, InvalidKeyException, NoSuchAlgorithmException {
        String oldIndexURL = "/" + indexToRemove;
        log.info("Removing index with URL -> {} ", oldIndexURL);

        Response deleteResponse = getResponseWithSignedHeader( oldIndexURL,
                "DELETE",
                "");
        log.info("Removed index {}, response status -> {}, response entity -> {}",
                oldIndexURL,
                deleteResponse.getStatusLine().getStatusCode(),
                EntityUtils.toString(deleteResponse.getEntity()));
    }

    private RestClient getElasticRestClient() {
        final String node = oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node();
        final int port = Integer.parseInt(oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_port());
        return RestClient
                .builder(new HttpHost(node, port))
                .build();
    }
}
