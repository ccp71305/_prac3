package com.inttra.mercury.oceanschedules.process.loader.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.CatResult;
import io.searchbox.indices.aliases.ModifyAliases;
import io.searchbox.indices.mapping.PutMapping;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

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


@RunWith(JMockit.class)
public class ElasticSearchUtilTest {
    private final String separator = ElasticSearchUtil.INDEX_SEPARATOR;
    private final String scac = "scac";
    private final String indexPrefix = "os_data";
    private final ZonedDateTime processDatetime = ZonedDateTime.now(ZoneId.of("UTC"));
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
     * test createIndexName - returns valid index name
     */
    @Test
    public void testCreateIndexName() {
        String scac = "scac";
        String processDate = "processDate";
        String expectedResult = (indexPrefix + separator +
                scac + separator  +
                processDate).toLowerCase();

        String actualResult = Deencapsulation.invoke(elasticSearchUtil,
                "createIndexName", scac, processDate);
        assertEquals(expectedResult, actualResult);
    }

    /**
     * test getPlainText - All indices are valid
     */
    @Test
    public void testGetPlainTextAllValidIndices(@Mocked CatResult catResult) {
        String response = "{\"result\":[{\"health\":\"green\",\"status\":\"open\",\"index\":\"oceanschedulesdata-epir-20180801175800\",\"uuid\":\"OLO8Xd-RQK2V029uBnNtQQ\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"1884\",\"docs.deleted\":\"0\",\"store.size\":\"2mb\",\"pri.store.size\":\"933.2kb\"},{\"health\":\"green\",\"status\":\"open\",\"index\":\"oceanschedulesdata-gosu-20180801163256\",\"uuid\":\"3KkCQhd1Sdi9fot5XEfQ8g\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"55710\",\"docs.deleted\":\"0\",\"store.size\":\"39.6mb\",\"pri.store.size\":\"19.7mb\"},{\"health\":\"green\",\"status\":\"open\",\"index\":\"oceanschedulesdata-wecc-20180802130645\",\"uuid\":\"PnQsa-uzSPOUtA5zZ3vGwA\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"0\",\"docs.deleted\":\"0\",\"store.size\":\"1.2kb\",\"pri.store.size\":\"650b\"}]}";
        JsonParser parser = new JsonParser();
        JsonObject jsonResponse = parser.parse(response).getAsJsonObject();
        new Expectations() {{
            catResult.getJsonObject();
            result = jsonResponse;
            catResult.getPathToResult();
            result = "result";
        }};

        String[][] actualResult = Deencapsulation.invoke(elasticSearchUtil,
                "getPlainText",
                new Class<?>[] { CatResult.class },
                catResult);
        assertEquals(4, actualResult.length);
        assertNotNull(actualResult[1][2]);
        assertNotNull(actualResult[2][2]);
        assertNotNull(actualResult[3][2]);
    }

    /**
     * test getPlainText - One index is null
     */
    @Test
    public void testGetPlainTextOneNullInex(@Mocked CatResult catResult) {
        String response = "{\"result\":[{\"health\":\"green\",\"status\":\"open\",\"index\":\"oceanschedulesdata-epir-20180801175800\",\"uuid\":\"OLO8Xd-RQK2V029uBnNtQQ\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"1884\",\"docs.deleted\":\"0\",\"store.size\":\"2mb\",\"pri.store.size\":\"933.2kb\"},{},{\"health\":\"green\",\"status\":\"open\",\"index\":\"oceanschedulesdata-wecc-20180802130645\",\"uuid\":\"PnQsa-uzSPOUtA5zZ3vGwA\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"0\",\"docs.deleted\":\"0\",\"store.size\":\"1.2kb\",\"pri.store.size\":\"650b\"}]}";
        JsonParser parser = new JsonParser();
        JsonObject jsonResponse = parser.parse(response).getAsJsonObject();
        new Expectations() {{
            catResult.getJsonObject();
            result = jsonResponse;
            catResult.getPathToResult();
            result = "result";
        }};

        String[][] actualResult = Deencapsulation.invoke(elasticSearchUtil,
                "getPlainText",
                new Class<?>[] { CatResult.class },
                catResult);
        assertEquals(4, actualResult.length);
        assertNotNull(actualResult[1][2]);
        assertNull(actualResult[2][2]);
        assertNotNull(actualResult[3][2]);
    }

    /**
     * test getMatchingIndices - found
     */
    @Test
    public void getMatchingIndicesFound(@Mocked CatResult catResult) throws IOException {
        String response = "{\"result\":[{\"health\":\"green\",\"status\":\"open\",\"index\":\"" + key1 + "\",\"uuid\":\"OLO8Xd-RQK2V029uBnNtQQ\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"1884\",\"docs.deleted\":\"0\",\"store.size\":\"2mb\",\"pri.store.size\":\"933.2kb\"},{\"health\":\"green\",\"status\":\"open\",\"index\":\"" + key2 + "\",\"uuid\":\"3KkCQhd1Sdi9fot5XEfQ8g\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"55710\",\"docs.deleted\":\"0\",\"store.size\":\"39.6mb\",\"pri.store.size\":\"19.7mb\"},{\"health\":\"green\",\"status\":\"open\",\"index\":\"" + key3 + "\",\"uuid\":\"PnQsa-uzSPOUtA5zZ3vGwA\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"0\",\"docs.deleted\":\"0\",\"store.size\":\"1.2kb\",\"pri.store.size\":\"650b\"}]}";
        JsonParser parser = new JsonParser();
        JsonObject jsonResponse = parser.parse(response).getAsJsonObject();

        int expectedResult = 1;
        new Expectations() {{
            jestClient.execute((Action)any);
            result = catResult;
            catResult.isSucceeded();
            result = true;
            catResult.getJsonObject();
            result = jsonResponse;
            catResult.getPathToResult();
            result = "result";
        }};

        List<String> actualResult = Deencapsulation.invoke(elasticSearchUtil,
                "getMatchingIndices",
                new Class<?>[] { String.class },
                key2);
        assertEquals(expectedResult, actualResult.size());
    }

    /**
     * test getMatchingIndices - not found
     */
    @Test
    public void getMatchingIndicesNotFound(@Mocked CatResult catResult) throws IOException {
        String response = "{\"result\":[{\"health\":\"green\",\"status\":\"open\",\"index\":\"" + key1 + "\",\"uuid\":\"OLO8Xd-RQK2V029uBnNtQQ\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"1884\",\"docs.deleted\":\"0\",\"store.size\":\"2mb\",\"pri.store.size\":\"933.2kb\"},{\"health\":\"green\",\"status\":\"open\",\"index\":\"" + key2 + "\",\"uuid\":\"3KkCQhd1Sdi9fot5XEfQ8g\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"55710\",\"docs.deleted\":\"0\",\"store.size\":\"39.6mb\",\"pri.store.size\":\"19.7mb\"},{\"health\":\"green\",\"status\":\"open\",\"index\":\"" + key3 + "\",\"uuid\":\"PnQsa-uzSPOUtA5zZ3vGwA\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"0\",\"docs.deleted\":\"0\",\"store.size\":\"1.2kb\",\"pri.store.size\":\"650b\"}]}";
        JsonParser parser = new JsonParser();
        JsonObject jsonResponse = parser.parse(response).getAsJsonObject();

        int expectedResult = 0;
        new Expectations() {{
            jestClient.execute((Action)any);
            result = catResult;
            catResult.isSucceeded();
            result = true;
            catResult.getJsonObject();
            result = jsonResponse;
            catResult.getPathToResult();
            result = "result";
        }};

        List<String> actualResult = Deencapsulation.invoke(elasticSearchUtil,
                "getMatchingIndices",
                new Class<?>[] { String.class },
                key4);
        assertEquals(expectedResult, actualResult.size());
    }

    /**
     * test getMatchingIndices - found, with null response
     */
    @Test
    public void getMatchingIndicesFoundWithNullIndex(@Mocked CatResult catResult) throws IOException {
        String response = "{\"result\":[{\"health\":\"green\",\"status\":\"open\",\"index\":\"" + key1 + "\",\"uuid\":\"OLO8Xd-RQK2V029uBnNtQQ\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"1884\",\"docs.deleted\":\"0\",\"store.size\":\"2mb\",\"pri.store.size\":\"933.2kb\"},{},{\"health\":\"green\",\"status\":\"open\",\"index\":\"" + key3 + "\",\"uuid\":\"PnQsa-uzSPOUtA5zZ3vGwA\",\"pri\":\"5\",\"rep\":\"1\",\"docs.count\":\"0\",\"docs.deleted\":\"0\",\"store.size\":\"1.2kb\",\"pri.store.size\":\"650b\"}]}";
        JsonParser parser = new JsonParser();
        JsonObject jsonResponse = parser.parse(response).getAsJsonObject();

        int expectedResult = 1;
        new Expectations() {{
            jestClient.execute((Action)any);
            result = catResult;
            catResult.isSucceeded();
            result = true;
            catResult.getJsonObject();
            result = jsonResponse;
            catResult.getPathToResult();
            result = "result";
        }};

        List<String> actualResult = Deencapsulation.invoke(elasticSearchUtil,
                "getMatchingIndices",
                new Class<?>[] { String.class },
                key3);
        assertEquals(expectedResult, actualResult.size());
    }

    /**
     * test sortByAscendingOrder - Sorts as expected
     */
    @Test
    public void sortByAscendingOrderSortsAsExpected() {
        Deencapsulation.invoke(elasticSearchUtil
                ,"sortByAscendingOrder"
                , keys);
        assertEquals(key2, keys.get(0));
    }

    /**
     * test createIndex - Fail
     */
    @Test(expected = IOException.class)
    public void createIndexFailed() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = false;
        }};
        Deencapsulation.invoke(elasticSearchUtil
                ,"createIndex"
                , scac);

    }

    /**
     * test createIndex - Passed
     */
    @Test
    public void createIndexPassed() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};
        Deencapsulation.invoke(elasticSearchUtil
                ,"createIndex"
                , scac);

    }

    /**
     * test indexExists - True
     */
    @Test
    public void indexExistsTrue() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};
        boolean expectedValue = Deencapsulation.invoke(elasticSearchUtil
                ,"indexExists"
                , "indexName");
        assertTrue(expectedValue);
    }

    /**
     * test waitUntilActive - delayed
     */
    @Test(expected = IOException.class)
    public void waitUntilActiveDelayed() {
        int sleepTimeout = 1;
        String indexName = "indexName";
        new Expectations() {{
            jestResult.isSucceeded();
            result = false;
        }};
        Deencapsulation.invoke(elasticSearchUtil
                ,"waitUntilActive"
                , indexName
                , sleepTimeout);
    }


    /**
     * test waitUntilActive - passed
     */
    @Test
    public void waitUntilActivePassed() {
        int sleepTimeout = 1;
        String indexName = "indexName";
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};
        Deencapsulation.invoke(elasticSearchUtil
                ,"waitUntilActive"
                , indexName
                , sleepTimeout);
    }

    /**
     * test setOSMappingToIndex - passed
     */
    @Test
    public void setOSMappingToIndexPassed(@Mocked PutMapping putMapping) {
        String indexName = "scac";
        String json = "json";
        new MockUp<ElasticSearchUtil>() {
            @Mock
            String getIndexMapping(String resourceName) throws IOException {
                return json;
            }
        };

        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};
        Deencapsulation.invoke(elasticSearchUtil
                ,"setOSMappingToIndex"
                , indexName);
    }

    /**
     * test createCarrierDatetimeIndex - index already exists
     */
    @Test(expected = IOException.class)
    public void createCarrierDatetimeIndexIndexExists(@Mocked PutMapping putMapping) {
        new MockUp<ElasticSearchUtil>() {
            @Mock
            void setOSMappingToIndex(String indexName) throws IOException {}

            @Mock
            boolean indexExists(String indexName) throws IOException {
                return true;
            }

            @Mock
            void createIndex(String indexName) throws IOException {}

            @Mock
            void waitUntilActive(String indexName, int sleepTimeout) throws IOException, InterruptedException {}

        };

        String actualIndexName =  Deencapsulation.invoke(elasticSearchUtil
                ,"createCarrierDatetimeIndex"
                , scac
                , processDatetime);
        assertEquals(currentIndexName, actualIndexName);
    }

    /**
     * test createCarrierDatetimeIndex - create passed
     */
    @Test
    public void createCarrierDatetimeIndexPassed(@Mocked PutMapping putMapping) {
        new MockUp<ElasticSearchUtil>() {
            @Mock
            void setOSMappingToIndex(String indexName) throws IOException {}

            @Mock
            boolean indexExists(String indexName) throws IOException {
                return false;
            }

            @Mock
            void createIndex(String indexName) throws IOException {}

            @Mock
            void waitUntilActive(String indexName, int sleepTimeout) throws IOException, InterruptedException {}

        };
        String actualIndexName =  Deencapsulation.invoke(elasticSearchUtil
                ,"createCarrierDatetimeIndex"
                , scac
                , processDatetime);
        assertEquals(currentIndexName, actualIndexName);
    }

    /**
     * test getExpiredIndices - passed
     */
    @Test
    public void getExpiredIndicesPassed() {
        new MockUp<ElasticSearchUtil>() {
            @Mock
            List<String> getMatchingIndices(String filter) throws IOException {
                return keys;
            }
        };
        int indexCount = Deencapsulation.getField(ElasticSearchUtil.class, "VALID_INDEX_COUNT");
        int expectedSize = keys.size() - indexCount;

        List<String> expired = Deencapsulation.invoke(elasticSearchUtil
                ,"getExpiredIndices"
                , scac);
        assertEquals(expectedSize, expired.size());
    }

    /**
     * test deleteExpiredIndices - Fail
     */
    @Test(expected = IOException.class)
    public void deleteExpiredIndicesFailed() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
            result = true;
            result = false;
            jestResult.getErrorMessage();
            result = "Mocked error";
        }};

        new MockUp<ElasticSearchUtil>() {
            @Mock
            List<String> getExpiredIndices(String filter) throws IOException {
                return keys;
            }
        };

        Deencapsulation.invoke(elasticSearchUtil
                ,"deleteExpiredIndices"
                , scac);

        new Verifications() {{
            jestResult.isSucceeded(); times = 3;
        }};
    }

    /**
     * test deleteExpiredIndices - Passed
     */
    @Test
    public void deleteExpiredIndicesPassed() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};

        new MockUp<ElasticSearchUtil>() {
            @Mock
            List<String> getExpiredIndices(String filter) throws IOException {
                return keys;
            }
        };

        Deencapsulation.invoke(elasticSearchUtil
                ,"deleteExpiredIndices"
                , scac);

        new Verifications() {{
            jestResult.isSucceeded(); times = keys.size();
        }};
    }

    /**
     * test delete index - Fail
     */
    @Test(expected = IOException.class)
    public void deleteIndexFailed() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = false;
            jestResult.getErrorMessage();
            result = "Mocked error";
        }};

        Deencapsulation.invoke(elasticSearchUtil
                ,"deleteIndex"
                , scac);

        new Verifications() {{
            jestResult.isSucceeded(); times = 1;
        }};
    }

    /**
     * test delete index - ignorable Fail
     */
    @Test
    public void deleteIndexIgnorableFailure() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = false;
            jestResult.getErrorMessage();
            result = "Cannot delete indices that are being snapshotted";
        }};

        Deencapsulation.invoke(elasticSearchUtil
                ,"deleteIndex"
                , scac);

        new Verifications() {{
            jestResult.isSucceeded(); times = 1;
        }};
    }

    /**
     * test delete index - Pass
     */
    @Test
    public void deleteIndexPassed() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};

        Deencapsulation.invoke(elasticSearchUtil
                ,"deleteIndex"
                , scac);

        new Verifications() {{
            jestResult.isSucceeded(); times = 1;
        }};
    }

    /**
     * test removeAliasFromIndices - Passed
     */
    @Test
    public void removeAliasFromIndices(@Mocked ModifyAliases modifyAliases) {
        int size = keys.size();
        String alias = "alias";
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};

        Deencapsulation.invoke(elasticSearchUtil
                ,"removeAliasFromIndices"
                , alias
                , keys);

        new Verifications() {{
            jestResult.isSucceeded(); times = size * 2;
        }};
    }

    /**
     *
     * test removeAliasFromIndices - Failed
     */
    @Test(expected = IOException.class)
    public void removeAliasFromIndicesFailed(@Mocked ModifyAliases modifyAliases) {
        String alias = "alias";
        int size = keys.size();
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
            result = false;
        }};

        Deencapsulation.invoke(elasticSearchUtil
                ,"removeAliasFromIndices"
                , alias
                , keys);

        new Verifications() {{
            jestResult.isSucceeded(); times = 2;
        }};
    }

    /**
     * test assignAlias - Failed
     */
    @Test(expected = IOException.class)
    public void assignAliasFailed(@Mocked ModifyAliases modifyAliases) {
        String alias = "alias";
        String indexName = "index";
        new Expectations() {{
            jestResult.isSucceeded();
            result = false;
        }};

        Deencapsulation.invoke(elasticSearchUtil
                ,"assignAlias"
                , alias
                , indexName);

    }

    /**
     * test assignAlias - Passed
     */
    @Test
    public void assignAliasPassed(@Mocked ModifyAliases modifyAliases) {
        String alias = "alias";
        String indexName = "index";
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};

        Deencapsulation.invoke(elasticSearchUtil
                ,"assignAlias"
                , alias
                , indexName);
    }

    /**
     * test assignAliasToMostRecentIndex - Passed
     */
    @Test
    public void assignAliasToMostRecentIndexPassed() {
        esConfig.setEsAliasName("alias");
        String indexName = "index";
        new MockUp<ElasticSearchUtil>() {
            @Mock
            List<String> getMatchingIndices(String filter) throws IOException {
                return keys;
            }

            @Mock
            void removeAliasFromIndices(String alias, List<String> indices) throws IOException {}

            @Mock
            void assignAlias(String alias, String indexName) throws IOException {}
        };

        Deencapsulation.invoke(elasticSearchUtil
                ,"assignAliasToMostRecentIndex"
                , indexName);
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