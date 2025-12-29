package com.inttra.mercury.bl.networkservices;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ServiceCacheTest {

    @Mock
    private LoadingCache<String, Optional<TestValue>> mockCache;

    private ServiceCache<String, TestValue> serviceCache;

    private static final String CACHE_NAME = "TestCache";
    private static final String TEST_KEY = "testKey";

    @Before
    public void setUp() {
        serviceCache = new ServiceCache<>(mockCache, CACHE_NAME);
    }

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange
        LoadingCache<String, Optional<TestValue>> cache = createRealCache();

        // Act
        ServiceCache<String, TestValue> service = new ServiceCache<>(cache, CACHE_NAME);

        // Assert
        assertNotNull(service);
        assertEquals(CACHE_NAME, service.getCacheName());
        assertNotNull(service.getCache());
    }

    @Test
    public void testConstructor_WithDifferentCacheName() {
        // Arrange
        String customCacheName = "CustomCache";
        LoadingCache<String, Optional<TestValue>> cache = createRealCache();

        // Act
        ServiceCache<String, TestValue> service = new ServiceCache<>(cache, customCacheName);

        // Assert
        assertEquals(customCacheName, service.getCacheName());
    }

    @Test
    public void testGetCacheName_ReturnsCorrectName() {
        // Act
        String cacheName = serviceCache.getCacheName();

        // Assert
        assertEquals(CACHE_NAME, cacheName);
    }

    @Test
    public void testGetCache_ReturnsCache() {
        // Act
        LoadingCache<String, Optional<TestValue>> cache = serviceCache.getCache();

        // Assert
        assertNotNull(cache);
        assertSame(mockCache, cache);
    }

    @Test
    public void testGetValue_ReturnsValue_WhenKeyExists() throws ExecutionException {
        // Arrange
        TestValue expectedValue = new TestValue("data");
        when(mockCache.get(TEST_KEY)).thenReturn(Optional.of(expectedValue));

        // Act
        Optional<TestValue> result = serviceCache.getValue(TEST_KEY);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("data", result.get().getData());
        verify(mockCache, times(1)).get(TEST_KEY);
    }

    @Test
    public void testGetValue_ReturnsEmptyOptional_WhenValueNotFound() throws ExecutionException {
        // Arrange
        when(mockCache.get(TEST_KEY)).thenReturn(Optional.empty());

        // Act
        Optional<TestValue> result = serviceCache.getValue(TEST_KEY);

        // Assert
        assertFalse(result.isPresent());
        verify(mockCache, times(1)).get(TEST_KEY);
    }

    @Test(expected = RuntimeException.class)
    public void testGetValue_ThrowsRuntimeException_OnExecutionException() throws ExecutionException {
        // Arrange
        ExecutionException executionException = new ExecutionException("Cache load failed", new Exception("Root cause"));
        when(mockCache.get(TEST_KEY)).thenThrow(executionException);

        // Act
        serviceCache.getValue(TEST_KEY);

        // Should throw RuntimeException
    }

    @Test
    public void testGetValue_WrapsExecutionException() throws ExecutionException {
        // Arrange
        ExecutionException executionException = new ExecutionException("Cache load failed", new Exception("Root cause"));
        when(mockCache.get(TEST_KEY)).thenThrow(executionException);

        // Act & Assert
        try {
            serviceCache.getValue(TEST_KEY);
            fail("Should throw RuntimeException");
        } catch (RuntimeException e) {
            assertEquals("Cannot get value.", e.getMessage());
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof ExecutionException);
        }
    }

    @Test
    public void testGetValue_WithDifferentKey() throws ExecutionException {
        // Arrange
        String differentKey = "differentKey";
        TestValue expectedValue = new TestValue("differentData");
        when(mockCache.get(differentKey)).thenReturn(Optional.of(expectedValue));

        // Act
        Optional<TestValue> result = serviceCache.getValue(differentKey);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("differentData", result.get().getData());
        verify(mockCache).get(differentKey);
    }

    @Test
    public void testGetValue_CalledMultipleTimes() throws ExecutionException {
        // Arrange
        TestValue expectedValue = new TestValue("data");
        when(mockCache.get(TEST_KEY)).thenReturn(Optional.of(expectedValue));

        // Act
        Optional<TestValue> result1 = serviceCache.getValue(TEST_KEY);
        Optional<TestValue> result2 = serviceCache.getValue(TEST_KEY);
        Optional<TestValue> result3 = serviceCache.getValue(TEST_KEY);

        // Assert
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertTrue(result3.isPresent());
        verify(mockCache, times(3)).get(TEST_KEY);
    }

    @Test
    public void testGetValue_WithRealCache() {
        // Arrange
        LoadingCache<String, Optional<TestValue>> realCache = createRealCache();
        ServiceCache<String, TestValue> serviceCacheWithRealCache = new ServiceCache<>(realCache, CACHE_NAME);

        // Act
        Optional<TestValue> result = serviceCacheWithRealCache.getValue(TEST_KEY);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(TEST_KEY + "_value", result.get().getData());
    }

    @Test
    public void testGetValue_WithRealCache_ReturnsEmpty() {
        // Arrange
        LoadingCache<String, Optional<TestValue>> realCache = createCacheThatReturnsEmpty();
        ServiceCache<String, TestValue> serviceCacheWithRealCache = new ServiceCache<>(realCache, CACHE_NAME);

        // Act
        Optional<TestValue> result = serviceCacheWithRealCache.getValue(TEST_KEY);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetValue_WithRealCache_ThrowsException() {
        // Arrange
        LoadingCache<String, Optional<TestValue>> realCache = createCacheThatThrowsException();
        ServiceCache<String, TestValue> serviceCacheWithRealCache = new ServiceCache<>(realCache, CACHE_NAME);

        // Act & Assert
        try {
            serviceCacheWithRealCache.getValue(TEST_KEY);
            fail("Should throw RuntimeException");
        } catch (RuntimeException e) {
            assertEquals("Cannot get value.", e.getMessage());
        }
    }

    @Test
    public void testGetValue_WithNullKey() throws ExecutionException {
        // Arrange
        when(mockCache.get(null)).thenReturn(Optional.empty());

        // Act
        Optional<TestValue> result = serviceCache.getValue(null);

        // Assert
        assertFalse(result.isPresent());
        verify(mockCache).get(null);
    }

    @Test
    public void testGetValue_WithComplexKey() throws ExecutionException {
        // Arrange
        ComplexKey complexKey = new ComplexKey(123, "test");
        ServiceCache<ComplexKey, TestValue> complexKeyCache = new ServiceCache<>(
                (LoadingCache<ComplexKey, Optional<TestValue>>) (Object) mockCache, CACHE_NAME);
        TestValue expectedValue = new TestValue("complexData");
        when(((LoadingCache<ComplexKey, Optional<TestValue>>) (Object) mockCache).get(complexKey))
                .thenReturn(Optional.of(expectedValue));

        // Act
        Optional<TestValue> result = complexKeyCache.getValue(complexKey);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("complexData", result.get().getData());
    }

    @Test
    public void testGetValue_PreservesCauseInException() throws ExecutionException {
        // Arrange
        Exception rootCause = new IllegalStateException("Root error");
        ExecutionException executionException = new ExecutionException("Wrapped error", rootCause);
        when(mockCache.get(TEST_KEY)).thenThrow(executionException);

        // Act & Assert
        try {
            serviceCache.getValue(TEST_KEY);
            fail("Should throw RuntimeException");
        } catch (RuntimeException e) {
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof ExecutionException);
            ExecutionException cause = (ExecutionException) e.getCause();
            assertEquals(rootCause, cause.getCause());
        }
    }

    @Test
    public void testGetValue_WithDifferentValueTypes() throws ExecutionException {
        // Arrange
        LoadingCache<String, Optional<Integer>> intCache = mock(LoadingCache.class);
        ServiceCache<String, Integer> intServiceCache = new ServiceCache<>(intCache, "IntCache");
        when(intCache.get(TEST_KEY)).thenReturn(Optional.of(42));

        // Act
        Optional<Integer> result = intServiceCache.getValue(TEST_KEY);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(42), result.get());
    }

    @Test
    public void testConstructor_WithNullCache() {
        // Arrange & Act
        ServiceCache<String, TestValue> service = new ServiceCache<>(null, CACHE_NAME);

        // Assert
        assertNotNull(service);
        assertEquals(CACHE_NAME, service.getCacheName());
        assertNull(service.getCache());
    }

    @Test
    public void testConstructor_WithNullCacheName() {
        // Arrange & Act
        ServiceCache<String, TestValue> service = new ServiceCache<>(mockCache, null);

        // Assert
        assertNotNull(service);
        assertNull(service.getCacheName());
        assertNotNull(service.getCache());
    }

    @Test
    public void testGetValue_MultipleKeysWithSameCache() throws ExecutionException {
        // Arrange
        String key1 = "key1";
        String key2 = "key2";
        TestValue value1 = new TestValue("value1");
        TestValue value2 = new TestValue("value2");
        when(mockCache.get(key1)).thenReturn(Optional.of(value1));
        when(mockCache.get(key2)).thenReturn(Optional.of(value2));

        // Act
        Optional<TestValue> result1 = serviceCache.getValue(key1);
        Optional<TestValue> result2 = serviceCache.getValue(key2);

        // Assert
        assertTrue(result1.isPresent());
        assertTrue(result2.isPresent());
        assertEquals("value1", result1.get().getData());
        assertEquals("value2", result2.get().getData());
    }

    // =============== HELPER METHODS ===============

    private LoadingCache<String, Optional<TestValue>> createRealCache() {
        return CacheBuilder.newBuilder()
                .maximumSize(100)
                .build(new CacheLoader<String, Optional<TestValue>>() {
                    @Override
                    public Optional<TestValue> load(String key) {
                        return Optional.of(new TestValue(key + "_value"));
                    }
                });
    }

    private LoadingCache<String, Optional<TestValue>> createCacheThatReturnsEmpty() {
        return CacheBuilder.newBuilder()
                .maximumSize(100)
                .build(new CacheLoader<String, Optional<TestValue>>() {
                    @Override
                    public Optional<TestValue> load(String key) {
                        return Optional.empty();
                    }
                });
    }

    private LoadingCache<String, Optional<TestValue>> createCacheThatThrowsException() {
        return CacheBuilder.newBuilder()
                .maximumSize(100)
                .build(new CacheLoader<String, Optional<TestValue>>() {
                    @Override
                    public Optional<TestValue> load(String key) throws Exception {
                        throw new Exception("Cache load failed");
                    }
                });
    }

    // =============== TEST DATA CLASSES ===============

    private static class TestValue {
        private final String data;

        public TestValue(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }
    }

    private static class ComplexKey {
        private final int id;
        private final String name;

        public ComplexKey(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ComplexKey that = (ComplexKey) o;
            return id == that.id && name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return 31 * id + name.hashCode();
        }
    }
}
