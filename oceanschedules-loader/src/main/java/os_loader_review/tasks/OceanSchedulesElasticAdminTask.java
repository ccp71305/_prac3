package os_loader_review.tasks;

import com.amazonaws.util.StringUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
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
 */
@Slf4j
public class OceanSchedulesElasticAdminTask {

    private static final String OS_INDEX_DEF = "/config/OceanSchedulesElasticIndexDef.json";
    private static final String DATE_PATTERN = "yyyyMMdd";
    private static final String ALIAS = "/_alias/";
    private static String esJsonIndexRequest = "";
    private static String esBaseURL = "";

    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter;

    @Inject
    public OceanSchedulesElasticAdminTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
            ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.elasticSearchAuthorizationFilter = elasticSearchAuthorizationFilter;
        if (!setDefaultValueForEsBaseURL() || !setDefaultValueForEsJsonIndexRequest() ) {
            throw new RuntimeException("Could not initialize Ocean Schedules Elastic Admin Task");
        }
    }

    private boolean setDefaultValueForEsBaseURL() {
        if (oceanSchedulesLoaderConfig == null ||
                oceanSchedulesLoaderConfig.getElasticSearchConfig() == null ) {
            log.error("Missing Elasticsearch configuration file");
            return false;
        }
        String node = oceanSchedulesLoaderConfig.getElasticSearchConfig(). getEs_node();
        this.esBaseURL = "http://" + node;
        return true;
    }

    private boolean setDefaultValueForEsJsonIndexRequest() {
        try {
            URL resource = OceanSchedulesElasticAdminTask.class.getResource(OS_INDEX_DEF);
            esJsonIndexRequest = new String(Files.readAllBytes(Paths.get(resource.toURI())));
        } catch (IOException | URISyntaxException e) {
            log.error("Error while reading Ocean Schedules Elasticsearch Index Definition File {}", OS_INDEX_DEF, e );
            return false;
        }
        return true;
    }

    private Response getResponseWithSignedHeader(String url,
                                                 String method,
                                                 String payload) {
        try(RestClient client = getElasticRestClient()) {
            HttpEntity entity = new NStringEntity(payload, ContentType.APPLICATION_JSON);
            Header[] signedHeaders = elasticSearchAuthorizationFilter.getHeaders(url, method, payload.getBytes());
            Response response = client.performRequest(method, url, Collections.<String, String>emptyMap(), entity, signedHeaders);
            client.close();
            return response;
        } catch (IOException | URISyntaxException |InvalidKeyException|NoSuchAlgorithmException e) {
            log.error("Failed sending request to URL {}", url, e);
        }
        return null;
    }

    private boolean isResponseInvalid(Response response, String url, String method) {
        if (response == null) {
            log.error("NULL response after calling URL {}, with method {}", url, method);
            return true;
        }
        int status = response.getStatusLine().getStatusCode();
        if (status != 200) {
            log.error("Request to URL {} returned non 200 response code {}",
                    url,
                    status);
            return true;
        }
        return false;
    }

    private Response getResponseWithoutSignedHeader(String url,
                                                 String method,
                                                 String payload) {
        Response response = null;
        try {
            HttpEntity entity = new NStringEntity(payload, ContentType.APPLICATION_JSON);
            RestClient client = getElasticRestClient();
            Header[] header = new Header[]{new BasicHeader("Accept", "application/json")};
            response = client.performRequest(method, url, Collections.<String, String>emptyMap(), entity, header);
            client.close();
        } catch (IOException  e) {
            log.error("Failed sending request to URL {}", url, e);
        }
        if (isResponseInvalid(response, url,method)) {
            response = null;
        }
        return response;
    }


    /**
     * Create list of ES indices with configured alias
     * @return List containing the names of ES indices or null (on exception)
     */
    public List<String> getIndicesWithAlias()  {
        String es_index_alias = oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();
        String indicesWithAliasURL = ALIAS + es_index_alias;
        log.info("Retrieving all indices with configured alias ()", es_index_alias);
        log.info("Alias URL -> GET ()", indicesWithAliasURL);

        List<String> indicesNamesWithAlias = null;
        try {
            Response indexWithAliasResponse = getResponseWithSignedHeader( esBaseURL + indicesWithAliasURL,
                    "GET",
                    "");
            if (indexWithAliasResponse != null) {
                String indicesJsonString = EntityUtils.toString(indexWithAliasResponse.getEntity());
                if (indicesJsonString != null) {
                    indicesNamesWithAlias = new ArrayList<>();
                    log.info("Successful GET indices with configured alias response -> {}", indicesJsonString);
                    JSONObject jsonObject = new JSONObject(new JSONTokener(indicesJsonString));
                    Iterator jsonIterator = jsonObject.keys();
                    while (jsonIterator.hasNext()) {
                        indicesNamesWithAlias.add(jsonIterator.next().toString());
                    }
                    log.info("Found the following indices with configured alias -> {}", indicesNamesWithAlias);
                } else {
                    log.warn("Entity response is NULL when getting list of indices from URL -> {}", indicesNamesWithAlias);
                }
            }
        } catch (IOException | JSONException e) {
            log.error("Error while getting Elasticsearch indices",e);
            indicesNamesWithAlias = null;
        }
        return indicesNamesWithAlias;
    }

    /**
     * Create a new Elasticsearch Index with the current system date appended to default index name
     * @return String containing the name of the new index or null (on exception)
     */
    public String createIndexWithCurrentDate() {
        String indexName = "/" +
                oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_base_name() +
                new SimpleDateFormat(DATE_PATTERN).format(new Date());

        try {
            Response createResponse = getResponseWithSignedHeader( esBaseURL + indexName,
                    "PUT",
                    esJsonIndexRequest);
            if (createResponse != null) {
                log.info("Created Elasticsearch index {}, response entity -> {}", indexName, EntityUtils.toString(createResponse.getEntity()));
            } else {
                log.warn("Index with current date WAS NOT created, URL -> {}", indexName);
                indexName = null;
            }
        }catch (IOException e) {
            log.error("Error while creating Elasticsearch index {} ", indexName, e);
            indexName = null;
        }
        return indexName;
    }


    /**
     * Remove alias from any previous index and assign it to current index
     * @param indexName - Current index which should have alias
     * @param indicesWithAlias - List of indices with aliases
     */
    public void reassignAliasToIndex(String indexName, List<String> indicesWithAlias) {
        if (!addAliasToNewIndex(indexName)) {
            return;
        }
        if (indicesWithAlias != null && !indicesWithAlias.isEmpty()) {
            for (String index : indicesWithAlias) {
                removeAliasFromOldIndex(index);
            }
        }
    }

    private boolean addAliasToNewIndex(String indexName) {
        String aliasURL = indexName + ALIAS + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();
        log.info("Assigning alias to index with URL -> {}", aliasURL);
        try {
            Response assignResponse = getResponseWithSignedHeader( esBaseURL + aliasURL,
                    "PUT",
                    "");
            if (assignResponse != null) {
                String responseEntity = EntityUtils.toString(assignResponse.getEntity());
                if (responseEntity != null) {
                    log.info("Assigned alias, response entity -> {}", responseEntity);
                    return true;
                }
                log.warn("Entity response is NULL when assigning alias with URL -> {}", aliasURL);
            }
        }catch (Exception e) {
            log.error("Error while assigning alias with URL -> ", aliasURL, e);
        }
        return false;
    }

    private void removeAliasFromOldIndex(String oldAliasIndexName) {
        // Remove Alias from Old Index
        String oldIndexAliasURL = "/" +
                oldAliasIndexName +
                ALIAS +
                oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();
        log.info("Removing alias from old index with URL -> {}", oldIndexAliasURL);
        try {
            Response deleteResponse = getResponseWithSignedHeader( esBaseURL + oldIndexAliasURL,
                    "DELETE",
                    "");
            if (deleteResponse != null) {
                String responseEntity = EntityUtils.toString(deleteResponse.getEntity());
                if (responseEntity != null) {
                    log.info("Removed alias, entity response  -> {}", responseEntity);
                } else {
                    log.warn("Entity response is NULL when removing alias from URL -> {}", oldIndexAliasURL);
                }
            }
        } catch (Exception e) {
            log.error("Error while removing alias from URL -> {}", oldIndexAliasURL, e);
        }
    }


    /**
     * Delete indexes older than 2 days from current index
     * @param currentIndex
     */
    public void deleteIndexOlderThan2Days(String currentIndex) {
        log.info("Retrieving old indices to remove.");
        List<String> indicesToRemove = getOldIndicesToRemove(currentIndex);
        if (indicesToRemove != null && !indicesToRemove.isEmpty()) {
            for (String indexToRemove : indicesToRemove) {
                removeIndex(indexToRemove);
            }
        }
    }

    private List<String> getOldIndicesToRemove(String currentIndex)  {
        List<String> indicesToRemove = null;
        String indiceListURL = "/_cat/indices";
        log.info("Calling index list URL -> " + indiceListURL);
        try {
            Response indexListResponse = getResponseWithoutSignedHeader( indiceListURL,
                    "GET",
                    "");
            if (indexListResponse != null) {
                String indicesJsonString = EntityUtils.toString(indexListResponse.getEntity());
                if (indicesJsonString != null) {
                    indicesToRemove = new ArrayList<>();
                    log.info("URL {}, response -> {}", indiceListURL, indicesJsonString);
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
                    filterIndicesOlderThanTwoDays(indicesToRemove);
                } else {
                    log.warn("Entity response is NULL when listing indices from URL -> {}", indiceListURL);
                }
            }
        } catch (IOException | JSONException e) {
            log.error("Error occurred while retrieving/parsing index list",e);
            indicesToRemove = null;
        }
        return indicesToRemove;
    }

    private void filterIndicesOlderThanTwoDays(List<String> indicesToRemove) {
        log.info("Filtering out indices to remove.");
        if (indicesToRemove == null) {
            log.info("Nothing to remove (List of Indices is NULL)");
            return;
        }
        if (indicesToRemove.size() <= 2) {
            log.info("2 or less indices are present. Nothing to remove.");
            indicesToRemove.clear();
            return;
        }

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
        log.info("indice date keySet in descending order -> {}", indiceByDateKeySet);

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
        log.info("indicesToRemove -> " + indicesToRemove);
    }


    private void removeIndex(String indexToRemove) {
        String oldIndexURL = "/" + indexToRemove;
        log.info("Removing index with URL -> {} ", oldIndexURL);
        try {
            Response deleteResponse = getResponseWithSignedHeader( esBaseURL + oldIndexURL,
                    "DELETE",
                    "");;
            if (deleteResponse != null) {
                log.info("Remove index {} response status -> {} , response entity -> {}",
                        oldIndexURL,
                        deleteResponse.getStatusLine().getStatusCode(),
                        EntityUtils.toString(deleteResponse.getEntity()));
            }
        } catch (IOException e) {
            log.error("Error occurred while removing index {}",oldIndexURL, e);
        }
    }

    private RestClient getElasticRestClient() {
        final String node = oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node();
        final int port = Integer.parseInt(oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_port());
        return RestClient
                .builder(new HttpHost(node,port))
                .build();
    }



}
