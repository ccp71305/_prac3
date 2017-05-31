package com.inttra.mercury.oceanschedulesloader.tasks;


import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.entity.ContentType;
import org.apache.http.nio.entity.NStringEntity;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestClient;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Scanner;

/**
 *
 */
public class OceanSchedulesElasticAdminTask {

    private static final String pattern = "yyyyMMdd";
    private static String ES_JSON_INDEX_REQUEST = "";

    private void initialize() {
        StringBuilder result = new StringBuilder("");

        ClassLoader classLoader = OceanSchedulesElasticAdminTask.class.getClassLoader();
        File file = new File(classLoader.getResource("/config/OceanSchedulesElasticIndexDef.json").getFile());

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                result.append(line).append("\n");
            }
            scanner.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        ES_JSON_INDEX_REQUEST = result.toString();
    }



    public void createIndex(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) throws IOException {

        if (Strings.isNullOrEmpty(ES_JSON_INDEX_REQUEST)) {
            initialize();
        }

        RestClient client = getElasticRestClient(oceanSchedulesLoaderConfig);

        HttpEntity entity = new NStringEntity(ES_JSON_INDEX_REQUEST, ContentType.APPLICATION_JSON);

        Response response = client.performRequest("PUT", "/oceanschedulessparkload" + new SimpleDateFormat(pattern).format(new Date()),
              Collections.<String, String>emptyMap(),
              entity);
        System.out.println(EntityUtils.toString(response.getEntity()));
        client.close();
    }

    private RestClient getElasticRestClient(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) {
        return RestClient
              .builder(new HttpHost(oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node(),
                    Integer.parseInt(oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_port())))
              .build();
    }

}
