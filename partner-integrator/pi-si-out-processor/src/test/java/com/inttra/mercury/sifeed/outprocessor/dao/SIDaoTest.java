package com.inttra.mercury.sifeed.outprocessor.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SIDaoTest {

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private SIDao siDao;

    private static final String TEST_ID = "test-id-123";
    private static final String TEST_RANGE_KEY = "test-range-key-456";

    @BeforeEach
    void setUp() {
        siDao = new SIDao(dynamoDBMapper, dynamoDBMapperConfig);
    }

    @Test
    void testConstructor_WithValidParameters_CreatesInstance() {
        // Arrange & Act
        SIDao dao = new SIDao(dynamoDBMapper, dynamoDBMapperConfig);

        // Assert
        assertNotNull(dao);
    }

    @Test
    void testLoad_WithValidParameters_ReturnsSIVersion() {
        // Arrange
        SIVersion expectedSIVersion = mock(SIVersion.class);
        when(dynamoDBMapper.load(SIVersion.class, TEST_ID, TEST_RANGE_KEY))
                .thenReturn(expectedSIVersion);

        // Act
        SIVersion result = siDao.load(TEST_ID, TEST_RANGE_KEY);

        // Assert
        assertNotNull(result);
        assertEquals(expectedSIVersion, result);
        verify(dynamoDBMapper).load(SIVersion.class, TEST_ID, TEST_RANGE_KEY);
    }

    @Test
    void testLoad_WhenNotFound_ReturnsNull() {
        // Arrange
        when(dynamoDBMapper.load(SIVersion.class, TEST_ID, TEST_RANGE_KEY))
                .thenReturn(null);

        // Act
        SIVersion result = siDao.load(TEST_ID, TEST_RANGE_KEY);

        // Assert
        assertNull(result);
        verify(dynamoDBMapper).load(SIVersion.class, TEST_ID, TEST_RANGE_KEY);
    }

    @Test
    void testLoad_WithEmptyId_InvokesDynamoDBMapper() {
        // Arrange
        String emptyId = "";
        SIVersion expectedSIVersion = mock(SIVersion.class);
        when(dynamoDBMapper.load(SIVersion.class, emptyId, TEST_RANGE_KEY))
                .thenReturn(expectedSIVersion);

        // Act
        SIVersion result = siDao.load(emptyId, TEST_RANGE_KEY);

        // Assert
        assertNotNull(result);
        assertEquals(expectedSIVersion, result);
        verify(dynamoDBMapper).load(SIVersion.class, emptyId, TEST_RANGE_KEY);
    }

    @Test
    void testLoad_WithEmptyRangeKey_InvokesDynamoDBMapper() {
        // Arrange
        String emptyRangeKey = "";
        SIVersion expectedSIVersion = mock(SIVersion.class);
        when(dynamoDBMapper.load(SIVersion.class, TEST_ID, emptyRangeKey))
                .thenReturn(expectedSIVersion);

        // Act
        SIVersion result = siDao.load(TEST_ID, emptyRangeKey);

        // Assert
        assertNotNull(result);
        assertEquals(expectedSIVersion, result);
        verify(dynamoDBMapper).load(SIVersion.class, TEST_ID, emptyRangeKey);
    }

    @Test
    void testLoad_DynamoDBMapperThrowsException_PropagatesException() {
        // Arrange
        RuntimeException expectedException = new RuntimeException("DynamoDB error");
        when(dynamoDBMapper.load(SIVersion.class, TEST_ID, TEST_RANGE_KEY))
                .thenThrow(expectedException);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            siDao.load(TEST_ID, TEST_RANGE_KEY);
        });

        assertEquals(expectedException, exception);
        verify(dynamoDBMapper).load(SIVersion.class, TEST_ID, TEST_RANGE_KEY);
    }

    @Test
    void testLoad_WithDifferentIds_CallsDynamoDBMapperCorrectly() {
        // Arrange
        String id1 = "id-1";
        String id2 = "id-2";
        String rangeKey1 = "range-1";
        String rangeKey2 = "range-2";

        SIVersion siVersion1 = mock(SIVersion.class);
        SIVersion siVersion2 = mock(SIVersion.class);

        doReturn(siVersion1).when(dynamoDBMapper).load(SIVersion.class, id1, rangeKey1);
        doReturn(siVersion2).when(dynamoDBMapper).load(SIVersion.class, id2, rangeKey2);

        // Act
        SIVersion result1 = siDao.load(id1, rangeKey1);
        SIVersion result2 = siDao.load(id2, rangeKey2);

        // Assert
        assertEquals(siVersion1, result1);
        assertEquals(siVersion2, result2);
        verify(dynamoDBMapper).load(SIVersion.class, id1, rangeKey1);
        verify(dynamoDBMapper).load(SIVersion.class, id2, rangeKey2);
    }

    @Test
    void testLoad_MultipleCallsWithSameParameters_CallsDynamoDBMapperEachTime() {
        // Arrange
        SIVersion expectedSIVersion = mock(SIVersion.class);
        when(dynamoDBMapper.load(SIVersion.class, TEST_ID, TEST_RANGE_KEY))
                .thenReturn(expectedSIVersion);

        // Act
        SIVersion result1 = siDao.load(TEST_ID, TEST_RANGE_KEY);
        SIVersion result2 = siDao.load(TEST_ID, TEST_RANGE_KEY);
        SIVersion result3 = siDao.load(TEST_ID, TEST_RANGE_KEY);

        // Assert
        assertEquals(expectedSIVersion, result1);
        assertEquals(expectedSIVersion, result2);
        assertEquals(expectedSIVersion, result3);
        verify(dynamoDBMapper, times(3)).load(SIVersion.class, TEST_ID, TEST_RANGE_KEY);
    }

    @Test
    void testLoad_WithSpecialCharactersInId_InvokesDynamoDBMapper() {
        // Arrange
        String specialId = "id-with-!@#$%^&*()";
        SIVersion expectedSIVersion = mock(SIVersion.class);
        when(dynamoDBMapper.load(SIVersion.class, specialId, TEST_RANGE_KEY))
                .thenReturn(expectedSIVersion);

        // Act
        SIVersion result = siDao.load(specialId, TEST_RANGE_KEY);

        // Assert
        assertNotNull(result);
        assertEquals(expectedSIVersion, result);
        verify(dynamoDBMapper).load(SIVersion.class, specialId, TEST_RANGE_KEY);
    }

    @Test
    void testLoad_WithLongId_InvokesDynamoDBMapper() {
        // Arrange
        String longId = "a".repeat(1000);
        String longRangeKey = "b".repeat(1000);
        SIVersion expectedSIVersion = mock(SIVersion.class);
        when(dynamoDBMapper.load(SIVersion.class, longId, longRangeKey))
                .thenReturn(expectedSIVersion);

        // Act
        SIVersion result = siDao.load(longId, longRangeKey);

        // Assert
        assertNotNull(result);
        assertEquals(expectedSIVersion, result);
        verify(dynamoDBMapper).load(SIVersion.class, longId, longRangeKey);
    }

    @Test
    void testLoad_UsesCorrectClassType() {
        // Arrange
        SIVersion expectedSIVersion = mock(SIVersion.class);
        when(dynamoDBMapper.load(eq(SIVersion.class), anyString(), anyString()))
                .thenReturn(expectedSIVersion);

        // Act
        SIVersion result = siDao.load(TEST_ID, TEST_RANGE_KEY);

        // Assert
        assertNotNull(result);
        verify(dynamoDBMapper).load(eq(SIVersion.class), eq(TEST_ID), eq(TEST_RANGE_KEY));
    }

    @Test
    void testLoad_WithWhitespaceId_InvokesDynamoDBMapper() {
        // Arrange
        String whitespaceId = "  id with spaces  ";
        String whitespaceRangeKey = "  range with spaces  ";
        SIVersion expectedSIVersion = mock(SIVersion.class);
        when(dynamoDBMapper.load(SIVersion.class, whitespaceId, whitespaceRangeKey))
                .thenReturn(expectedSIVersion);

        // Act
        SIVersion result = siDao.load(whitespaceId, whitespaceRangeKey);

        // Assert
        assertNotNull(result);
        assertEquals(expectedSIVersion, result);
        verify(dynamoDBMapper).load(SIVersion.class, whitespaceId, whitespaceRangeKey);
    }
}
