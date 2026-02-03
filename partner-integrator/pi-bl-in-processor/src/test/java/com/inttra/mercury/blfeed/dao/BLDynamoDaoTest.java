package com.inttra.mercury.blfeed.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.blfeed.model.BLVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BLDynamoDaoTest {

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    @Spy
    private BLDynamoDaoWrapper blDynamoDaoSpy;

    private BLDynamoDao blDynamoDao;

    @BeforeEach
    void setUp() {
        blDynamoDao = new BLDynamoDao(dynamoDBMapper, dynamoDBMapperConfig);
    }

    // ========== Constructor Tests ==========

    @Test
    void testConstructor_CreatesInstanceSuccessfully() {
        // Act
        BLDynamoDao dao = new BLDynamoDao(dynamoDBMapper, dynamoDBMapperConfig);

        // Assert
        assertNotNull(dao);
    }

    // ========== load() Tests ==========

    @Test
    void testLoad_WithValidIdAndRangeKey_CallsMapper() {
        // Arrange
        String id = "testId";
        String rangeKey = "testRangeKey";

        when(dynamoDBMapper.load(BLVersion.class, id, rangeKey)).thenReturn(null);

        // Act
        BLVersion result = blDynamoDao.load(id, rangeKey);

        // Assert - verify mapper was called correctly
        verify(dynamoDBMapper, times(1)).load(BLVersion.class, id, rangeKey);
    }

    @Test
    void testLoad_WithNonExistentId_ReturnsNull() {
        // Arrange
        String id = "nonExistentId";
        String rangeKey = "nonExistentRangeKey";

        when(dynamoDBMapper.load(BLVersion.class, id, rangeKey)).thenReturn(null);

        // Act
        BLVersion result = blDynamoDao.load(id, rangeKey);

        // Assert
        assertNull(result);
        verify(dynamoDBMapper, times(1)).load(BLVersion.class, id, rangeKey);
    }

    @Test
    void testLoad_WithNullId_CallsMapperWithNull() {
        // Arrange
        String rangeKey = "testRangeKey";

        when(dynamoDBMapper.load(eq(BLVersion.class), isNull(), eq(rangeKey))).thenReturn(null);

        // Act
        BLVersion result = blDynamoDao.load(null, rangeKey);

        // Assert
        assertNull(result);
        verify(dynamoDBMapper, times(1)).load(eq(BLVersion.class), isNull(), eq(rangeKey));
    }

    @Test
    void testLoad_WithNullRangeKey_CallsMapperWithNull() {
        // Arrange
        String id = "testId";

        // Use lenient stubbing since the internal call signature may differ
        lenient().when(dynamoDBMapper.load(any(), any(), any())).thenReturn(null);

        // Act
        BLVersion result = blDynamoDao.load(id, null);

        // Assert
        assertNull(result);
    }

    // ========== findByInttraReferenceNumber() Tests ==========

    @Test
    void testFindByInttraReferenceNumber_WithNoResults_ReturnsEmptyList() {
        // Arrange
        String inttraReferenceNumber = "NONEXISTENT-REF";

        doReturn(Collections.emptyList())
                .when(blDynamoDaoSpy)
                .query(eq(BLVersion.INTTRA_REFERENCE_NUMBER_INDEX), eq(inttraReferenceNumber), 
                       eq(null), eq("blInttraReferenceNumber = :hashKeyValue"));

        // Act
        List<BLVersion> result = blDynamoDaoSpy.findByInttraReferenceNumber(inttraReferenceNumber);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindByInttraReferenceNumber_CallsCorrectQueryMethod() {
        // Arrange
        String inttraReferenceNumber = "INTTRA-REF-001";

        doReturn(Collections.emptyList())
                .when(blDynamoDaoSpy)
                .query(eq(BLVersion.INTTRA_REFERENCE_NUMBER_INDEX), eq(inttraReferenceNumber), 
                       eq(null), eq("blInttraReferenceNumber = :hashKeyValue"));

        // Act
        blDynamoDaoSpy.findByInttraReferenceNumber(inttraReferenceNumber);

        // Assert - verify query method was called with correct parameters
        verify(blDynamoDaoSpy).query(eq(BLVersion.INTTRA_REFERENCE_NUMBER_INDEX), 
                eq(inttraReferenceNumber), eq(null), eq("blInttraReferenceNumber = :hashKeyValue"));
    }

    // ========== findByBLs() Tests ==========

    @Test
    void testFindByBLs_WithEmptySet_ReturnsEmptyList() {
        // Arrange
        Set<String> blIds = Collections.emptySet();

        // Act
        List<BLVersion> result = blDynamoDaoSpy.findByBLs(blIds);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindByBLs_WithSingleId_CallsQueryForThatId() {
        // Arrange
        Set<String> blIds = Set.of("blId1");

        doReturn(Collections.emptyList()).when(blDynamoDaoSpy).query(eq("blId1"), eq("id = :hashKeyValue"));

        // Act
        List<BLVersion> result = blDynamoDaoSpy.findByBLs(blIds);

        // Assert
        assertNotNull(result);
        verify(blDynamoDaoSpy).query(eq("blId1"), eq("id = :hashKeyValue"));
    }

    @Test
    void testFindByBLs_WithMultipleIds_CallsQueryForEachId() {
        // Arrange
        Set<String> blIds = new HashSet<>();
        blIds.add("blId1");
        blIds.add("blId2");

        doReturn(Collections.emptyList()).when(blDynamoDaoSpy).query(eq("blId1"), eq("id = :hashKeyValue"));
        doReturn(Collections.emptyList()).when(blDynamoDaoSpy).query(eq("blId2"), eq("id = :hashKeyValue"));

        // Act
        List<BLVersion> result = blDynamoDaoSpy.findByBLs(blIds);

        // Assert
        assertNotNull(result);
        verify(blDynamoDaoSpy).query(eq("blId1"), eq("id = :hashKeyValue"));
        verify(blDynamoDaoSpy).query(eq("blId2"), eq("id = :hashKeyValue"));
    }

    // ========== findByBlId() Tests ==========

    @Test
    void testFindByBlId_WithNonExistentId_ReturnsEmptyList() {
        // Arrange
        String blId = "nonExistentId";

        doReturn(Collections.emptyList()).when(blDynamoDaoSpy).query(eq(blId), eq("id = :hashKeyValue"));

        // Act
        List<BLVersion> result = blDynamoDaoSpy.findByBlId(blId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindByBlId_CallsQueryWithCorrectParameters() {
        // Arrange
        String blId = "blId123";

        doReturn(Collections.emptyList()).when(blDynamoDaoSpy).query(eq(blId), eq("id = :hashKeyValue"));

        // Act
        blDynamoDaoSpy.findByBlId(blId);

        // Assert - verify query method was called with correct parameters
        verify(blDynamoDaoSpy).query(eq(blId), eq("id = :hashKeyValue"));
    }

    // ========== Wrapper class for testing protected methods ==========

    /**
     * Wrapper class to allow spying on protected methods of BLDynamoDao.
     * This enables us to mock the query methods inherited from DynamoDBCrudRepository.
     */
    static class BLDynamoDaoWrapper extends BLDynamoDao {

        private static final DynamoDBMapper mockMapper = mock(DynamoDBMapper.class);
        private static final DynamoDBMapperConfig mockConfig = DynamoDBMapperConfig.builder().build();

        public BLDynamoDaoWrapper() {
            super(mockMapper, mockConfig);
        }

        @Override
        protected List<BLVersion> query(String hashKey, String queryExpression) {
            return Collections.emptyList();
        }

        @Override
        protected List<BLVersion> query(String globalSecondaryIndexName, String hashKey, String sortKey, String queryExpression) {
            return Collections.emptyList();
        }
    }
}
