package com.inttra.mercury.oceanschedules.process.loader.util;

import com.google.gson.JsonElement;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;


@RunWith(JMockit.class)
public class ElasticSearchUtilTest {
    private final String separator = ElasticSearchUtil.INDEX_SEPARATOR;
    private final String scac = "scac";
    private final String indexPrefix = "os_data";

    private final String key1 = indexPrefix + separator + scac + separator + "20180201" + separator + "1";
    private final String key2 = indexPrefix + separator + scac + separator + "20180102" + separator + "1";
    private final String key3 = indexPrefix + separator + scac + separator + "20180202" + separator + "1";
    private final String key4 = indexPrefix + separator + scac + separator + "20180401" + separator + "2";
    private final String key5 = indexPrefix + separator + scac + separator + "20180401" + separator + "1";
    private final String key6 = indexPrefix + separator + scac + separator + "20180451" + separator + "1";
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
        String expectedResult = indexPrefix + separator +
                scac + separator  +
                processDate;

        String actualResult = Deencapsulation.invoke(elasticSearchUtil,
                "createIndexName", scac, processDate);
        assertEquals(expectedResult, actualResult);
    }

    /**
     * test getAllAliases - Unsuccessful execution
     */
    @Test(expected = IOException.class)
    public void getNextCarrierDateIndexIOError() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = false;
        }};
        Deencapsulation.invoke(elasticSearchUtil, "getAllAliases");
    }

    /**
     * test getAllAliases - Null Response execution
     */
    @Test
    public void getNextCarrierDateIndexNullResponse() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
            jestResult.getJsonObject();
            result = null;
        }};
        HashSet set = Deencapsulation.invoke(elasticSearchUtil, "getAllAliases");
        assertEquals(0,set.size());
    }

    /**
     * test getAllAliases - No aliases found
     */
    @Test
    public void getNextCarrierDateIndexNoAliases() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
            jestResult.getJsonObject();
            result = emptyHashSetValues;
        }};
        HashSet set = Deencapsulation.invoke(elasticSearchUtil, "getAllAliases");
        assertEquals(0,set.size());
    }

    /**
     * test getMatchingIndices - found
     */
    @Test
    public void getMatchingIndicesFound() {
        int expectedResult = 1;
       new MockUp<ElasticSearchUtil>() {
            @Mock
            Set<Map.Entry<String,JsonElement>> getAllAliases() throws IOException {
                return hasSetValues;
            }
        };

        List<String> actualResult = Deencapsulation.invoke(elasticSearchUtil
                ,"getMatchingIndices"
                , key4);
        assertEquals(expectedResult, actualResult.size());
    }

    /**
     * test getLastCounterFromCarrierIndices - no aliases found
     */
    @Test
    public void getLastCounterFromCarrierIndicesNoAliases() {
        int expectedResult = 0;
        int actualResult = Deencapsulation.invoke(elasticSearchUtil
                ,"getLastCounterFromCarrierIndices"
                , new ArrayList<String>());
        assertEquals(expectedResult, actualResult);
    }

    /**
     * test getLastCounterFromCarrierIndices - latest entry found
     */
    @Test
    public void getLastCounterFromCarrierIndicesAllScacAliases() {
        int expectedResult = 2;
        int actualResult = Deencapsulation.invoke(elasticSearchUtil
                ,"getLastCounterFromCarrierIndices"
                , keys);
        assertEquals(expectedResult, actualResult);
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
     * test getNextCarrierDateIndex - counter is 3
     */
    @Test
    public void getNextCarrierDateIndexThirdCount() {
        String processDate = "20180401";
        String expectedResult = indexPrefix + separator + scac + separator + processDate + separator + "3";
        new MockUp<ElasticSearchUtil>() {

            @Mock
            Set<Map.Entry<String,JsonElement>> getAllAliases() throws IOException {
                return hasSetValues;
            }
        };

        String actualResult = Deencapsulation.invoke(elasticSearchUtil
                ,"getNextCarrierDateIndex"
                , scac
                , processDate);

        assertEquals(expectedResult, actualResult);
    }

    /**
     * test getNextCarrierDateIndex - new count (1)
     */
    @Test
    public void getNextCarrierDateIndexFirstCount() {
        String processDate = "20180501";
        String expectedResult = indexPrefix + separator + scac + separator + processDate + separator + "1";
        new MockUp<ElasticSearchUtil>() {
            @Mock
            Set<Map.Entry<String,JsonElement>> getAllAliases() throws IOException {
                return hasSetValues;
            }
        };

        String actualResult = Deencapsulation.invoke(elasticSearchUtil
                ,"getNextCarrierDateIndex"
                , scac
                , processDate);

        assertEquals(expectedResult, actualResult);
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
     * test createNextCarrierDateIndex - passed
     */
    @Test
    public void createNextCarrierDateIndexPassed(@Mocked PutMapping putMapping) {
        String scac = "scac";
        String processDate = "20180451";
        String expectedIndexName = indexPrefix + separator + scac + separator + processDate + separator + "1";
        new MockUp<ElasticSearchUtil>() {
            @Mock
            String getNextCarrierDateIndex(String scac, String processDate) throws IOException {
                return key6;
            }
            @Mock
            void setOSMappingToIndex(String indexName) throws IOException {}

            @Mock
            void createIndex(String indexName) throws IOException {}

            @Mock
            void waitUntilActive(String indexName) throws IOException, InterruptedException {}

        };

        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};
       String actualIndexName =  Deencapsulation.invoke(elasticSearchUtil
                                    ,"createNextCarrierDateIndex"
                                    , scac
                                    , processDate);
        assertEquals(expectedIndexName, actualIndexName);
    }

    /**
     * test createNextCarrierDateIndex - create passed
     */
    @Test
    public void createNextCarrierDateIndexCreatePassed(@Mocked PutMapping putMapping) {
        String scac = "scac";
        String processDate = "20180451";
        String expectedIndexName = indexPrefix + separator +  scac + separator + processDate + separator + "1";
        new MockUp<ElasticSearchUtil>() {
            @Mock
            String getNextCarrierDateIndex(String scac, String processDate) throws IOException {
                return key6;
            }

            @Mock
            void setOSMappingToIndex(String indexName) throws IOException {}

            @Mock
            void createIndex(String indexName) throws IOException {}

            @Mock
            void waitUntilActive(String indexName) throws IOException, InterruptedException {}

        };

        new Expectations() {{
            jestResult.isSucceeded();
            result = false;
            result = true;
        }};
        String actualIndexName =  Deencapsulation.invoke(elasticSearchUtil
                ,"createNextCarrierDateIndex"
                , scac
                , processDate);
        assertEquals(expectedIndexName, actualIndexName);
    }

    /**
     * test getExpiredIndices - passed
     */
    @Test
    public void getExpiredIndicesPassed() {
        String filter = "20180401";
        new MockUp<ElasticSearchUtil>() {
            @Mock
            List<String> getMatchingIndices(String filter) throws IOException {
                return keys;
            }
        };

        List<String> expired = Deencapsulation.invoke(elasticSearchUtil
                ,"getExpiredIndices"
                , filter);
        assertEquals(2, expired.size());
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
     * test removeAlias - Passed
     */
    @Test
    public void removeAliasPassed(@Mocked ModifyAliases modifyAliases) {
        int size = keys.size() - 1;
        String alias = "alias";
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};

        Deencapsulation.invoke(elasticSearchUtil
                ,"removeAlias"
                , alias
                , keys
                , size);

        new Verifications() {{
            jestResult.isSucceeded(); times = size;
        }};
    }

    /**
     *
     * test removeAlias - Failed
     */
    @Test(expected = IOException.class)
    public void removeAliasFailed(@Mocked ModifyAliases modifyAliases) {
        String alias = "alias";
        int size = keys.size() - 1;
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
            result = false;
        }};

        Deencapsulation.invoke(elasticSearchUtil
                ,"removeAlias"
                , alias
                , keys
                , size);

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
            void removeAlias(String alias, List<String> indices, int limit) throws IOException {}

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