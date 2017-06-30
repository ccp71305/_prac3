package com.inttra.mercury.oceanschedulesloader.tasks;


import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import com.inttra.mercury.oceanschedulesloader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.utility.ElasticSearchAuthorizationFilter;
import com.inttra.mercury.oceanschedulesloader.utility.ElasticSearchRequestSigner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateUtils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.entity.ContentType;
import org.apache.http.nio.entity.NStringEntity;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.Scanner;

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
    public OceanSchedulesElasticAdminTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig, ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter) throws FileNotFoundException {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.elasticSearchAuthorizationFilter = elasticSearchAuthorizationFilter;
        this.esBaseURL = "http://" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node();
        if (Strings.isNullOrEmpty(esJsonIndexRequest)) {
            initialize();
        }
    }

    private void initialize() throws FileNotFoundException {
        StringBuilder result = new StringBuilder("");
        InputStream inputStream = OceanSchedulesElasticAdminTask.class.getResourceAsStream("/config/OceanSchedulesElasticIndexDef.json");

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
        RestClient client = getElasticRestClient();
        HttpEntity entity = new NStringEntity(esJsonIndexRequest, ContentType.APPLICATION_JSON);
        String indexName = "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_base_name() + new SimpleDateFormat(DATE_PATTERN).format(new Date());

        try {
            Header[] signedHeaders = elasticSearchAuthorizationFilter.getHeaders(esBaseURL + indexName, "PUT", esJsonIndexRequest.getBytes());
            Response response = client.performRequest("PUT", indexName, Collections.<String, String>emptyMap(), entity, signedHeaders);
            log.info(EntityUtils.toString(response.getEntity()));
        } catch (Exception re) {
            log.error(re.getMessage());
            System.exit(1);
        } finally {
            client.close();
        }
        return indexName;
    }

    public void reassignAliasToIndex(String indexName) throws IOException {
        RestClient client = getElasticRestClient();
        HttpEntity entity = new NStringEntity("", ContentType.APPLICATION_JSON);

        String aliasURL = "/" + indexName + "/_alias/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();
        String oldIndexAliasURL = "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_base_name()
              + new SimpleDateFormat(DATE_PATTERN).format(DateUtils.addDays(new Date(), -1))
              + "/_alias/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();

        try {
            // Add alias to new index
            Header[] signedHeadersNew = elasticSearchAuthorizationFilter.getHeaders(esBaseURL + aliasURL, "PUT", "".getBytes());
            Response assignResponse = client.performRequest("PUT", aliasURL, Collections.<String, String>emptyMap(), entity, signedHeadersNew);
            log.info(EntityUtils.toString(assignResponse.getEntity()));

            // Remove Alias from Old Index
            Header[] signedHeadersOld = elasticSearchAuthorizationFilter.getHeaders(esBaseURL + oldIndexAliasURL, "DELETE", "".getBytes());
            Response deleteResponse = client.performRequest("DELETE", oldIndexAliasURL, Collections.<String, String>emptyMap(), entity, signedHeadersOld);
            log.info(EntityUtils.toString(deleteResponse.getEntity()));
        } catch (Exception re) {
            // Not do anything if the alias reassign fails
            log.error(re.getMessage());
        } finally {
            client.close();
        }
    }

    public void deleteOldIndex() throws IOException {
        RestClient client = getElasticRestClient();
        HttpEntity entity = new NStringEntity("", ContentType.APPLICATION_JSON);

        String oldIndexURL = "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_base_name()
              + new SimpleDateFormat(DATE_PATTERN).format(DateUtils.addDays(new Date(), -2));

        try {
            Header[] signedHeaders = elasticSearchAuthorizationFilter.getHeaders(esBaseURL + oldIndexURL, "DELETE", "".getBytes());
            Response deleteResponse = client.performRequest("DELETE", oldIndexURL, Collections.<String, String>emptyMap(), entity);
            log.info(EntityUtils.toString(deleteResponse.getEntity()));
        } catch (Exception re) {
            // Not do anything when the delete fails (due to index not exists)
            log.error(re.getMessage());
        } finally {
            client.close();
        }

    }

    private RestClient getElasticRestClient() {
        return RestClient
              .builder(new HttpHost(oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node(),
                    Integer.parseInt(oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_port())))
              .build();
    }



}
