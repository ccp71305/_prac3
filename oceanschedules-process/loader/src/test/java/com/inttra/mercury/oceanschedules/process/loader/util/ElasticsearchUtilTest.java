package com.inttra.mercury.oceanschedules.process.loader.util;

import com.google.gson.JsonElement;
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
public class ElasticsearchUtilTest {
    private final String scac = "scac";
    private final String key1 = scac + "-20180201-1";
    private final String key2 = scac + "-20180102-1";
    private final String key3 = scac + "-20180202-1";
    private final String key4 = scac + "-20180401-2";
    private final String key5 = scac + "-20180401-1";
    private final String key6 = scac + "-20180451-1";
    private final List<String> keys = new ArrayList<>();


    private final HashSet<Map.Entry<String,JsonElement>> emptyHashSetValues = new HashSet<>();

    @Mocked
    private JestClient jestClient;

    @Mocked
    private JestResult jestResult;

    private HashSet<Map.Entry<String,JsonElement>> hasSetValues = new HashSet<>();
    private ElasticsearchUtil elasticsearchUtil;

    @Before
    public void setUp() throws Exception {
        elasticsearchUtil  = new ElasticsearchUtil(jestClient);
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
        String expectedResult = scac +
                Deencapsulation.getField(elasticsearchUtil,"INDEX_SEPARATOR") +
                processDate;

        String actualResult = Deencapsulation.invoke(elasticsearchUtil,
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
        Deencapsulation.invoke(elasticsearchUtil, "getAllAliases");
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
        HashSet set = Deencapsulation.invoke(elasticsearchUtil, "getAllAliases");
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
        HashSet set = Deencapsulation.invoke(elasticsearchUtil, "getAllAliases");
        assertEquals(0,set.size());
    }

    /**
     * test getMatchingIndices - found
     */
    @Test
    public void getMatchingIndicesFound() {
        int expectedResult = 1;
       new MockUp<ElasticsearchUtil>() {
            @Mock
            Set<Map.Entry<String,JsonElement>> getAllAliases() throws IOException {
                return hasSetValues;
            }
        };

        List<String> actualResult = Deencapsulation.invoke(elasticsearchUtil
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
        int actualResult = Deencapsulation.invoke(elasticsearchUtil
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
        int actualResult = Deencapsulation.invoke(elasticsearchUtil
                ,"getLastCounterFromCarrierIndices"
                , keys);
        assertEquals(expectedResult, actualResult);
    }

    /**
     * test sortByAscendingOrder - Sorts as expected
     */
    @Test
    public void sortByAscendingOrderSortsAsExpected() {
        Deencapsulation.invoke(elasticsearchUtil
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
        String expectedResult = scac + "-" + processDate + "-3";
        new MockUp<ElasticsearchUtil>() {
            @Mock
            Set<Map.Entry<String,JsonElement>> getAllAliases() throws IOException {
                return hasSetValues;
            }
        };

        String actualResult = Deencapsulation.invoke(elasticsearchUtil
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
        String expectedResult = scac + "-" + processDate + "-1";
        new MockUp<ElasticsearchUtil>() {
            @Mock
            Set<Map.Entry<String,JsonElement>> getAllAliases() throws IOException {
                return hasSetValues;
            }
        };

        String actualResult = Deencapsulation.invoke(elasticsearchUtil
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
        Deencapsulation.invoke(elasticsearchUtil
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
        Deencapsulation.invoke(elasticsearchUtil
                ,"createIndex"
                , scac);

    }

    /**
     * test waitUntilActive - delayed
     */
    @Test(expected = IOException.class)
    public void waitUntilActiveDelayed() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = false;
        }};
        Deencapsulation.invoke(elasticsearchUtil
                ,"waitUntilActive"
                , scac);
    }


    /**
     * test waitUntilActive - passed
     */
    @Test
    public void waitUntilActivePassed() {
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};
        Deencapsulation.invoke(elasticsearchUtil
                ,"waitUntilActive"
                , scac);
    }

    /**
     * test setOSMappingToIndex - passed
     */
    @Test
    public void setOSMappingToIndexPassed(@Mocked PutMapping putMapping) {
        String indexName = "scac";
        String json = "json";
        new MockUp<ElasticsearchUtil>() {
            @Mock
            String getMapping() throws IOException {
                return json;
            }
        };

        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};
        Deencapsulation.invoke(elasticsearchUtil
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
        String expectedIndexName = scac + "-" + processDate + "-1";
        new MockUp<ElasticsearchUtil>() {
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
       String actualIndexName =  Deencapsulation.invoke(elasticsearchUtil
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
        String expectedIndexName = scac + "-" + processDate + "-1";
        new MockUp<ElasticsearchUtil>() {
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
        String actualIndexName =  Deencapsulation.invoke(elasticsearchUtil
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
        new MockUp<ElasticsearchUtil>() {
            @Mock
            List<String> getMatchingIndices(String filter) throws IOException {
                return keys;
            }
        };

        List<String> expired = Deencapsulation.invoke(elasticsearchUtil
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

        new MockUp<ElasticsearchUtil>() {
            @Mock
            List<String> getExpiredIndices(String filter) throws IOException {
                return keys;
            }
        };

        Deencapsulation.invoke(elasticsearchUtil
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

        new MockUp<ElasticsearchUtil>() {
            @Mock
            List<String> getExpiredIndices(String filter) throws IOException {
                return keys;
            }
        };

        Deencapsulation.invoke(elasticsearchUtil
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
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};

        Deencapsulation.invoke(elasticsearchUtil
                ,"removeAlias"
                , keys
                , size);

        new Verifications() {{
            jestResult.isSucceeded(); times = size;
        }};
    }

    /**
     * test removeAlias - Failed
     */
    @Test(expected = IOException.class)
    public void removeAliasFailed(@Mocked ModifyAliases modifyAliases) {
        int size = keys.size() - 1;
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
            result = false;
        }};

        Deencapsulation.invoke(elasticsearchUtil
                ,"removeAlias"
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
        String indexName = "index";
        new Expectations() {{
            jestResult.isSucceeded();
            result = false;
        }};

        Deencapsulation.invoke(elasticsearchUtil
                ,"assignAlias"
                , indexName);

    }

    /**
     * test assignAlias - Passed
     */
    @Test
    public void assignAliasPassed(@Mocked ModifyAliases modifyAliases) {
        String indexName = "index";
        new Expectations() {{
            jestResult.isSucceeded();
            result = true;
        }};

        Deencapsulation.invoke(elasticsearchUtil
                ,"assignAlias"
                , indexName);
    }

    /**
     * test assignAliasToMostRecentIndex - Passed
     */
    @Test
    public void assignAliasToMostRecentIndexPassed() {
        String indexName = "index";
        new MockUp<ElasticsearchUtil>() {
            @Mock
            List<String> getMatchingIndices(String filter) throws IOException {
                return keys;
            }

            @Mock
            void removeAlias(List<String> indices, int limit) throws IOException {}

            @Mock
            void assignAlias(String indexName) throws IOException {}
        };

        Deencapsulation.invoke(elasticsearchUtil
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