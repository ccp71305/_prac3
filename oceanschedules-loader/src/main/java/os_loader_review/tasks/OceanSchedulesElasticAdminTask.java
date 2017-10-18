package os_loader_review.tasks;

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
import org.elasticsearch.client.RestClient;
import os_loader_review.config.OceanSchedulesLoaderConfig;
import os_loader_review.utility.ElasticSearchAuthorizationFilter;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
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
    private static String esJsonIndexRequest = "";
    private static String esBaseURL = "";
    private static String esAlias = "";

    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter;

    @Inject
    public OceanSchedulesElasticAdminTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
            ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.elasticSearchAuthorizationFilter = elasticSearchAuthorizationFilter;
    }

    /**
     * Set default values for esBaseURL amd esJsonIndexRequest
     * @throws ConfigurationException
     */
    public void setDefaultValues() throws ConfigurationException {
        setDefaultValueForEsBaseURL();
        setDefaultValueForEsJsonIndexRequest();
        setDefaultValueForEsAlias();
        log.info("Set default values");
    }

    private void setDefaultValueForEsBaseURL() {
        this.esBaseURL = "http://" + oceanSchedulesLoaderConfig.getElasticSearchConfig(). getEs_node();;
    }

    private void setDefaultValueForEsJsonIndexRequest() throws  ConfigurationException {
        try {
            URL resource = OceanSchedulesElasticAdminTask.class.getResource(OS_INDEX_DEF);
            esJsonIndexRequest = new String(Files.readAllBytes(Paths.get(resource.toURI())));
        } catch (IOException | URISyntaxException e) {
            throw new ConfigurationException("Could not create JSON Index Request", e);
        }
    }

    private void setDefaultValueForEsAlias() {
        this.esAlias = ALIAS + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();
    }

    private void validateResponseStatus(Response response, String url) throws HttpResponseException{
        int status = response.getStatusLine().getStatusCode();
        if (status != 200) {
            throw new HttpResponseException(status, "Invalid response code returned from URL -> " + url);
        }
    }

    private Response getAnyResponseWithSignedHeader(String url,
                                                 String method,
                                                 String payload) throws IOException, URISyntaxException, InvalidKeyException, NoSuchAlgorithmException {
        Header[] signedHeaders = elasticSearchAuthorizationFilter.getHeaders(url, method, payload.getBytes());
        return getResponse(url,method,payload ,signedHeaders,false );
    }

    private Response getResponseWithSignedHeader(String url,
                                                 String method,
                                                 String payload) throws IOException, URISyntaxException, InvalidKeyException, NoSuchAlgorithmException {
        Header[] signedHeaders = elasticSearchAuthorizationFilter.getHeaders(url, method, payload.getBytes());
        return getResponse(url,method,payload ,signedHeaders,true );
    }

    private Response getResponseWithoutSignedHeader(String url,
                                                 String method,
                                                 String payload) throws IOException  {
        Header[] headers = new Header[]{new BasicHeader("Accept", "application/json")};
        return getResponse(url,method,payload ,headers,true );
    }

    private Response getResponse(String url,
                                 String method,
                                 String payload,
                                 Header[] headers,
                                 boolean checkResponse) throws IOException {
        try(RestClient client = getElasticRestClient()) {
            log.info("Request URL -> {} , Method -> {}",url, method);
            HttpEntity entity = new NStringEntity(payload, ContentType.APPLICATION_JSON);
            Response response = client.performRequest(method, url, Collections.<String, String>emptyMap(), entity, headers);
            if (checkResponse) {
                validateResponseStatus(response, url);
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
     * @throws URISyntaxException - Thrown when creating signed headers
     * @throws InvalidKeyException - Thrown when creating signed headers
     * @throws NoSuchAlgorithmException - Thrown when creating signed headers
     * @throws JSONException - Thrown when unable to convert response to JSON
     */
    public List<String> getIndicesWithAlias() throws IOException, URISyntaxException, InvalidKeyException, NoSuchAlgorithmException, JSONException {
        log.info("Retrieving all indices with aliases URL -> {}", esAlias);
        Response indexWithAliasResponse = getResponseWithSignedHeader(
                esBaseURL + esAlias,
                "GET",
                "");

        String indicesJsonString = EntityUtils.toString(indexWithAliasResponse.getEntity());
        if (indicesJsonString == null) {
            throw new JSONException("Response entity is NULL. Could not parse entity into JSON string.");
        }
        log.info("Retrieved indices -> {}", indicesJsonString);
        return getIndexListFromJsonString(indicesJsonString);
    }

    private String getIndexNameWithCurrentDate() {
        return "/" +
               oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_base_name() +
               new SimpleDateFormat(DATE_PATTERN).format(new Date());
    }

    /**
     * Create a new Elasticsearch Index by appending the current system date to the base index name
     * @return String containing the name of the new index
     * @throws IOException - Thrown when IO error is raised
     * @throws URISyntaxException - Thrown when creating signed headers
     * @throws InvalidKeyException - Thrown when creating signed headers
     * @throws NoSuchAlgorithmException - Thrown when creating signed headers
     */
    public String createIndexWithCurrentDate() throws IOException, URISyntaxException, InvalidKeyException, NoSuchAlgorithmException {
        String indexName = getIndexNameWithCurrentDate();
        log.info("Creating ES index for current date -> {}", indexName);
        Response response = getAnyResponseWithSignedHeader(
                esBaseURL + indexName,
                "GET",
                "");
        if (response.getStatusLine().getStatusCode() == 200) {
            throw new HttpResponseException(0,"Alias " + indexName + " already exists");
        }
        getResponseWithSignedHeader( esBaseURL + indexName,
                    "PUT",
                    esJsonIndexRequest);
        return indexName;
    }

    /**
     * Remove alias from any previous index and assign it to current index
     * @param indexName - Current index which should have alias
     * @param indicesWithAlias - List of indices with aliases
     */
    public void reassignAliasToIndex(String indexName, List<String> indicesWithAlias) throws IOException , URISyntaxException ,InvalidKeyException ,NoSuchAlgorithmException {
        addAliasToNewIndex(indexName);
        if (indicesWithAlias != null && !indicesWithAlias.isEmpty()) {
            for (String oldIndexNameWithAlias : indicesWithAlias) {
                removeAliasFromOldIndex(oldIndexNameWithAlias);
            }
        }
    }

    private void addAliasToNewIndex(String indexName) throws IOException , URISyntaxException ,InvalidKeyException ,NoSuchAlgorithmException {
        String aliasURL = indexName + esAlias;
        log.info("Assigning alias to index -> {}", aliasURL);
        Response assignResponse = getResponseWithSignedHeader( esBaseURL + aliasURL,
                    "PUT",
                    "");

        String responseEntity = EntityUtils.toString(assignResponse.getEntity());
        if (responseEntity == null) {
            log.warn("Entity response is NULL after attempting to assign alias to current index -> {}", aliasURL);
        } else {
            log.info("Response Entity -> {}", responseEntity);
        }

    }

    private String getOldIndexNameWithAliasURL(String oldIndexNameWithAlias) {
        return "/" + oldIndexNameWithAlias + esAlias;
    }

    private void removeAliasFromOldIndex(String oldIndexNameWithAlias) throws IOException , URISyntaxException ,InvalidKeyException ,NoSuchAlgorithmException {
        // Remove Alias from Old Index
        String oldIndexAliasURL = getOldIndexNameWithAliasURL(oldIndexNameWithAlias);
        log.info("Removing alias from old index with URL -> {}", oldIndexAliasURL);
        Response deleteResponse = getResponseWithSignedHeader( esBaseURL + oldIndexAliasURL,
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
     * @param currentIndex
     */
    public void deleteIndexOlderThan2Days(String currentIndex) throws IOException , URISyntaxException ,InvalidKeyException ,NoSuchAlgorithmException, JSONException {
        List<String> indicesToRemove = getIndicesOlderThanTwoDays(currentIndex);
        if (indicesToRemove != null && !indicesToRemove.isEmpty()) {
            for (String indexToRemove : indicesToRemove) {
                removeIndex(indexToRemove);
            }
        }
    }

    private List<String> getIndicesOlderThanTwoDays(String currentIndex) throws IOException, URISyntaxException, InvalidKeyException, NoSuchAlgorithmException, JSONException {
        log.info("Get list indices  from  -> {}", INDICES_LIST_URL);
        Response indexListResponse = getResponseWithoutSignedHeader( INDICES_LIST_URL,
                "GET",
                "");

        String indicesJsonString = EntityUtils.toString(indexListResponse.getEntity());
        if (indicesJsonString == null) {
            throw new JSONException("Response entity is NULL. Could not parse entity into JSON string.");
        }
        log.info("Successful retrieved indices -> {}", indicesJsonString);

        List<String> indicesToRemove = getIndicesFromJsonString(indicesJsonString,currentIndex);
        filterIndicesOlderThanTwoDays(indicesToRemove);
        return indicesToRemove;
    }

    private List<String> getIndicesFromJsonString(String indicesJsonString, String currentIndex) throws JSONException {
        List<String> indicesToRemove = new ArrayList<>();
        JSONArray jsonArray = new JSONArray(new JSONTokener(indicesJsonString));
        for (int c = 0; c < jsonArray.length(); c++) {
            JSONObject objectInArray = jsonArray.getJSONObject(c);
            String indexName = objectInArray.getString("index");
            if (!StringUtils.isNullOrEmpty(indexName) &&
                    !indexName.substring(0, 1).equals(".") &&
                    !currentIndex.equals(indexName)) {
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
    private void filterIndicesOlderThanTwoDays(List<String> indicesToRemove) {
        if (indicesToRemove.size() <= 2) {
            log.info("2 or less indices are present. Nothing to remove.");
            indicesToRemove.clear();
            return;
        }
        Map<String, String> indicesByDateMap = indicesListToMap(indicesToRemove);
        List<String> indicesByDateKeySet = orderKeysInReverseDateOrder(indicesByDateMap);
        removeFirstTwoKeysFromIndexMap(indicesByDateKeySet,indicesByDateMap);
        log.info("indicesMap -> {}", indicesByDateMap);
        setIndicesToRemoveFromIndexMap(indicesToRemove, indicesByDateMap);
        log.info("indicesToRemove -> {}", indicesToRemove);
    }

    private Map<String, String> indicesListToMap(List<String> indicesToRemove) {
        Map<String, String> indicesByDateMap = new HashMap<>();
        Iterator indicesIterator = indicesToRemove.iterator();
        while (indicesIterator.hasNext()) {
            String nextIndex = indicesIterator.next().toString();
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

    private void removeFirstTwoKeysFromIndexMap(List<String> indicesByDateKeySet, Map<String,String> indicesByDateMap) {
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

    private void setIndicesToRemoveFromIndexMap(List<String> indicesToRemove,Map<String,String> indicesByDateMap) {
        indicesToRemove.clear();
        indicesByDateMap.keySet().forEach((String key) -> {
            indicesToRemove.add(indicesByDateMap.get(key));
        });
    }

    private void removeIndex(String indexToRemove) throws IOException, URISyntaxException, InvalidKeyException, NoSuchAlgorithmException, JSONException {
        String oldIndexURL = "/" + indexToRemove;
        log.info("Removing index with URL -> {} ", oldIndexURL);

        Response deleteResponse = getResponseWithSignedHeader( esBaseURL + oldIndexURL,
                "DELETE",
                "");;
        log.info("Removed index {}, response status -> {}, response entity -> {}",
                    oldIndexURL,
                    deleteResponse.getStatusLine().getStatusCode(),
                    EntityUtils.toString(deleteResponse.getEntity()));
    }

    private RestClient getElasticRestClient() {
        final String node = oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node();
        final int port = Integer.parseInt(oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_port());
        return RestClient
                .builder(new HttpHost(node,port))
                .build();
    }
}
