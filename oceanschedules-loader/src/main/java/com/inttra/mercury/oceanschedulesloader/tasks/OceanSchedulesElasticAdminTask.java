package com.inttra.mercury.oceanschedulesloader.tasks;


import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.entity.ContentType;
import org.apache.http.nio.entity.NStringEntity;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.client.RestClient;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Scanner;

/**
 *
 */
@Slf4j
public class OceanSchedulesElasticAdminTask {

    private static final String pattern = "yyyyMMdd";
    private static String ES_JSON_INDEX_REQUEST = "";

    public OceanSchedulesElasticAdminTask() throws FileNotFoundException {
        if (Strings.isNullOrEmpty(ES_JSON_INDEX_REQUEST)) {
            initialize();
        }
    }

    private void initialize() throws FileNotFoundException {
        StringBuilder result = new StringBuilder("");

        File file = new File(OceanSchedulesElasticAdminTask.class.getClassLoader().getResource("config/OceanSchedulesElasticIndexDef.json").getFile());

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                result.append(line).append("\n");
            }
            scanner.close();
        } catch (IOException e) {
            throw e;
        }

        ES_JSON_INDEX_REQUEST = result.toString();
    }

    public String createIndex(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) throws IOException {
        RestClient client = getElasticRestClient(oceanSchedulesLoaderConfig);
        HttpEntity entity = new NStringEntity(ES_JSON_INDEX_REQUEST, ContentType.APPLICATION_JSON);

        String indexName = "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_base_name() + new SimpleDateFormat(pattern).format(new Date());

        try {
            Response response = client.performRequest("PUT", indexName, Collections.<String, String>emptyMap(), entity);
            log.info(EntityUtils.toString(response.getEntity()));
        } catch (ResponseException re) {
            log.error(re.getMessage());
            System.exit(1);
        }

        client.close();
        return indexName;
    }

    public void reassignAliasToIndex(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig, String indexName) throws IOException {
        RestClient client = getElasticRestClient(oceanSchedulesLoaderConfig);
        HttpEntity entity = new NStringEntity("", ContentType.APPLICATION_JSON);

        String aliasURL = "/" + indexName + "/_alias/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();
        String oldIndexAliasURL = "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_base_name()
              + new SimpleDateFormat(pattern).format(DateUtils.addDays(new Date(), -1))
              + "/_alias/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias();

        try {
            // Add alias to new index
            Response assignResponse = client.performRequest("PUT", aliasURL, Collections.<String, String>emptyMap(),entity);
            log.info(EntityUtils.toString(assignResponse.getEntity()));
        } catch (ResponseException re) {
            // Not do anything if the alias reassign fails
            log.error(re.getMessage());
        }

        try {
            // Remove alias to old index
            Response deleteResponse = client.performRequest("DELETE", oldIndexAliasURL, Collections.<String, String>emptyMap(),entity);
            log.info(EntityUtils.toString(deleteResponse.getEntity()));
        } catch (ResponseException re) {
            // Not do anything if the alias does not exist
            log.error(re.getMessage());
        }
    }

    public void deleteOldIndex(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) throws IOException {
        RestClient client = getElasticRestClient(oceanSchedulesLoaderConfig);
        HttpEntity entity = new NStringEntity("", ContentType.APPLICATION_JSON);

        String oldIndexURL = "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_base_name()
              + new SimpleDateFormat(pattern).format(DateUtils.addDays(new Date(), -2));

        try {
            Response deleteResponse = client.performRequest("DELETE", oldIndexURL, Collections.<String, String>emptyMap(), entity);
            log.info(EntityUtils.toString(deleteResponse.getEntity()));
        } catch (ResponseException re) {
            // Not do anything when the delete fails (due to index not exists)
            log.error(re.getMessage());
        }

    }

    private RestClient getElasticRestClient(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) {
        return RestClient
              .builder(new HttpHost(oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node(),
                    Integer.parseInt(oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_port())))
              .build();
    }

}
