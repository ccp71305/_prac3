package com.inttra.mercury.oceanschedules.process.loader.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Cat;
import io.searchbox.core.CatResult;
import io.searchbox.indices.CreateIndex;
import io.searchbox.indices.DeleteIndex;
import io.searchbox.indices.IndicesExists;
import io.searchbox.indices.aliases.ModifyAliases;
import io.searchbox.indices.mapping.PutMapping;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;


public class ElasticSearchUtilTest {
    private final String separator = ElasticSearchUtil.INDEX_SEPARATOR;
    private final String scac = "scac";
    private final String indexPrefix = "os_data";
    private final ZonedDateTime processDatetime = ZonedDateTime.of(2022, 1, 1, 1, 1, 1, 1, ZoneId.of("UTC"));
    private final String currentIndexName = indexPrefix + separator + scac + separator + ElasticSearchUtil.INDEX_DATE_TIME_FORMATTER.format(processDatetime);

    private final String key1 = indexPrefix + separator + scac + separator + "20180201123456";
    private final String key2 = indexPrefix + separator + scac + separator + "20180102235959";
    private final String key3 = indexPrefix + separator + scac + separator + "20180202101010";
    private final String key4 = indexPrefix + separator + scac + separator + "20180401111010";
    private final String key5 = indexPrefix + separator + scac + separator + "20180401000000";
    private final String key6 = indexPrefix + separator + scac + separator + "20180451121212";
    private final List<String> keys = new ArrayList<>();

    private final HashSet<Map.Entry<String,JsonElement>> emptyHashSetValues = new HashSet<>();

    @Mocked
    private JestClient jestClient;

    @Mocked
    private JestResult jestResult;

    private HashSet<Map.Entry<String,JsonElement>> hasSetValues = new HashSet<>();
    private ElasticSearchConfig esConfig = new ElasticSearchConfig();
    private ElasticSearchUtil elasticSearchUtil;

    @Before
    public void setUp() throws Exception {
        esConfig.setEsAliasName("osdata");
        esConfig.setEsIndexPrefix(indexPrefix);
        elasticSearchUtil = new ElasticSearchUtil(jestClient, esConfig);
        hasSetValues.add(createMapEntry(key1));
        hasSetValues.add(createMapEntry(key2));
        hasSetValues.add(createMapEntry(key3));
        hasSetValues.add(createMapEntry(key4));
        hasSetValues.add(createMapEntry(key5));
        keys.add(key1);
        keys.add(key2);
        keys.add(key3);
        keys.add(key4);
        keys.add(key5);
    }

    /**
     * test failed createCarrierDatetimeIndex
     */
    @Test
    public void testElasticsearchConnectionFailure() throws Exception {
        String error = "mocked error";
        new Expectations() {{
            jestClient.execute((IndicesExists)any);
            result = new IOException(error);
        }};

        try {
            elasticSearchUtil.createCarrierDatetimeIndex(scac, processDatetime);
        } catch (Exception e) {
            assertEquals(error, e.getMessage());
        }
    }

    /**
     * test index already exists createCarrierDatetimeIndex
     */
    @Test
    public void testCreateCarrierDatetimeIndexExists() throws Exception {
        String indexName = esConfig.getEsIndexPrefix() + "-" + scac + "-" + processDatetime.format(ElasticSearchUtil.INDEX_DATE_TIME_FORMATTER);
        String error = String.format("Index %s already exists", indexName);
        new Expectations() {{
            jestClient.execute((IndicesExists)any);
            result = jestResult;
            jestResult.isSucceeded();
            result = true;
        }};

        try {
            elasticSearchUtil.createCarrierDatetimeIndex(scac, processDatetime);
        } catch (Exception e) {
            assertEquals(error, e.getMessage());
        }
    }

    /**
     * test failed create index
     */
    @Test
    public void testCreateIndexFailed() throws Exception {
        String indexName = esConfig.getEsIndexPrefix() + "-" + scac + "-" + processDatetime.format(ElasticSearchUtil.INDEX_DATE_TIME_FORMATTER);
        String error = String.format("Unable to create index %s", indexName);
        new Expectations() {{
            jestClient.execute((IndicesExists)any);
            result = jestResult;
            jestResult.isSucceeded();
            result = false;
            jestClient.execute((CreateIndex)any);
            result = jestResult;
            jestResult.isSucceeded();
            result = false;
        }};

        try {
            elasticSearchUtil.createCarrierDatetimeIndex(scac, processDatetime);
        } catch (Exception e) {
            assertTrue(e.getMessage().contains(error));
        }
    }

    /**
     * test failed set map
     */
    @Test
    public void testSetMappingFailed() throws Exception {
        String indexName = esConfig.getEsIndexPrefix() + "-" + scac + "-" + processDatetime.format(ElasticSearchUtil.INDEX_DATE_TIME_FORMATTER);
        String error = String.format("Unable to create mapping for index %s", indexName);
        new Expectations() {{
            jestClient.execute((IndicesExists)any);
            result = jestResult;
            jestClient.execute((CreateIndex)any);
            result = jestResult;
            jestClient.execute((IndicesExists)any);
            result = jestResult;
            jestClient.execute((PutMapping)any);
            result = jestResult;
            jestResult.isSucceeded();
            returns(false, true, true, false);
        }};

        try {
            elasticSearchUtil.createCarrierDatetimeIndex(scac, processDatetime);
        } catch (Exception e) {
            assertTrue(e.getMessage().contains(error));
        }
    }

    /**
     * test passed createCarrierDatetimeIndex
     */
    @Test
    public void validCreateCarrierDatetimeIndex() throws Exception {
        String expectedIndex = esConfig.getEsIndexPrefix() + "-" + scac + "-" + processDatetime.format(ElasticSearchUtil.INDEX_DATE_TIME_FORMATTER);
        new Expectations() {{
            jestClient.execute((IndicesExists)any);
            result = jestResult;
            jestClient.execute((CreateIndex)any);
            result = jestResult;
            jestClient.execute((IndicesExists)any);
            result = jestResult;
            jestClient.execute((PutMapping)any);
            result = jestResult;
            jestResult.isSucceeded();
            returns(false, true, true, true);
        }};

        try {
            String indexName = elasticSearchUtil.createCarrierDatetimeIndex(scac, processDatetime);
            assertEquals(expectedIndex, indexName);
        } catch (Exception e) {
            fail("exception should not be thrown");
        }
    }


    /**
     * test List indices failed
     */
    @Test
    public void testDeleteExpiredFailedCatList(@Mocked CatResult catResult) throws Exception {
        String error = "Unable to retrieve list of indices";
        new Expectations() {{
            jestClient.execute((Cat) any);
            result = catResult;
            catResult.isSucceeded();
            result = false;
        }};

        try {
            elasticSearchUtil.deleteExpiredIndices(scac);
        } catch (Exception e) {
            assertTrue(e.getMessage().contains(error));
        }
    }

    /**
     * test no indices found
     */
    @Test
    public void testDeleteExpiredNoIndices(@Mocked CatResult catResult, @Capturing Logger logger) throws Exception {
        new Expectations() {{
            jestClient.execute((Cat) any);
            result = catResult;
            catResult.isSucceeded();
            result = true;
            catResult.getJsonObject();
            result = null;
        }};

        try {
            elasticSearchUtil.deleteExpiredIndices(scac);
        } catch (Exception e) {
            fail("Exception should not be thrown");
        }
        new Verifications() {{
            logger.warn("No Elasticsearch indices found!");
        }};
    }

    /**
     * test failed delete
     */
    @Test
    public void testDeleteExpiredDeleteFailed(@Mocked CatResult catResult) throws Exception {
        String error = "Unable to delete index";
        String response = "{\"result\":[" +
                "{\"health\":\"green\",\"status\":\"open\",\"index\":\"oceanschedulesdata-scac-20180801175800\",\"uuid\":\"OLO8Xd-RQK2V029uBnNtQQ\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"1884\",\"docs.deleted\":\"0\",\"store.size\":\"2mb\",\"pri.store.size\":\"933.2kb\"}," +
                "{}," +
                "{\"health\":\"green\",\"status\":\"open\",\"index\":\"oceanschedulesdata-scac-20190802130645\",\"uuid\":\"PnQsa-uzSPOUtA5zZ3vGwA\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"0\",\"docs.deleted\":\"0\",\"store.size\":\"1.2kb\",\"pri.store.size\":\"650b\"}," +
                "{\"health\":\"green\",\"status\":\"open\",\"index\":\"oceanschedulesdata-scac-20200802130645\",\"uuid\":\"PnQsa-uzSPOUtA5zZ3vGwA\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"0\",\"docs.deleted\":\"0\",\"store.size\":\"1.2kb\",\"pri.store.size\":\"650b\"}," +
                "{\"health\":\"green\",\"status\":\"open\",\"index\":\"oceanschedulesdata-scac-202180802130645\",\"uuid\":\"PnQsa-uzSPOUtA5zZ3vGwA\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"0\",\"docs.deleted\":\"0\",\"store.size\":\"1.2kb\",\"pri.store.size\":\"650b\"}]" +
                "}";
        JsonParser parser = new JsonParser();
        JsonObject jsonResponse = parser.parse(response).getAsJsonObject();
        new Expectations() {{
            jestClient.execute((Cat) any);
            result = catResult;
            catResult.getJsonObject();
            result = jsonResponse;
            catResult.getPathToResult();
            result = "result";
            catResult.isSucceeded();
            returns(true, false);
            catResult.getErrorMessage();
            result = "Non-ignorable";
        }};

        try {
            elasticSearchUtil.deleteExpiredIndices(scac);
        } catch (Exception e) {
            assertTrue(e.getMessage().contains(error));
        }
    }

    private Map.Entry<String, JsonElement> createMapEntry(String key) {
        return new Map.Entry<String, JsonElement>() {
            @Override
            public String getKey() {
                return key;
            }

            @Override
            public JsonElement getValue() {
                return null;
            }

            @Override
            public JsonElement setValue(JsonElement value) {
                return null;
            }
        };
    };

}