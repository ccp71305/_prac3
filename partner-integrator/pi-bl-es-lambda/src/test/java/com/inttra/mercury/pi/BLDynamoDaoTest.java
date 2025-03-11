package com.inttra.mercury.pi;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.pi.dao.BLDynamoDao;
import com.inttra.mercury.pi.model.BLVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class BLDynamoDaoTest {

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Spy
    private BLDynamoDaoTest.BLDynamoDaoWrapper blDynamoDao;

    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    private BLDynamoDao dao;


    @BeforeEach
    void setUp() {
        dao = new BLDynamoDao(dynamoDBMapper, dynamoDBMapperConfig);

    }

    @Test
    void testLoad() {
        String id = "testId";
        String rangeKey = "testRangeKey";
        BLVersion expectedBLVersion = new BLVersion();
        expectedBLVersion.setId(id);

        when(dynamoDBMapper.load(BLVersion.class, id, rangeKey)).thenReturn(expectedBLVersion);

        BLVersion result = dao.load(id, rangeKey);

        assertNotNull(result);
        assertEquals(expectedBLVersion.getId(), result.getId());
        verify(dynamoDBMapper, times(1)).load(BLVersion.class, id, rangeKey);
    }

    @Test
    void testFindByInttraReferenceNumber() {
        String inttraReferenceNumber = "inttraRef123";
        String inttraReferenceNumber1 = "intttraRef123";
        BLVersion blVersion = new BLVersion();
        blVersion.setBlInttraReferenceNumber(inttraReferenceNumber);
        blVersion.setId("blId123");
        BLVersion blVersion1 = new BLVersion();
        blVersion1.setBlInttraReferenceNumber(inttraReferenceNumber1);
        blVersion1.setId("blId2123");

        doReturn(List.of(blVersion, blVersion1)).when(blDynamoDao).query(eq(BLVersion.INTTRA_REFERENCE_NUMBER_INDEX), eq(inttraReferenceNumber), eq(null), eq("blInttraReferenceNumber = :hashKeyValue"));
        doReturn(List.of(blVersion, blVersion1)).when(blDynamoDao).query(any(String.class), any(String.class));

        List<BLVersion> result = blDynamoDao.findByInttraReferenceNumber(inttraReferenceNumber);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("blId123", result.get(0).getId());
        assertEquals("blId2123", result.get(1).getId());
    }

    @Test
    void testFindByBlId() {
        String id = "blId123";
        String inttraReferenceNumber1 = "intttraRef123";
        BLVersion blVersion = new BLVersion();
        blVersion.setId("blId123");
        BLVersion blVersion1 = new BLVersion();
        blVersion1.setBlInttraReferenceNumber(inttraReferenceNumber1);
        blVersion1.setId("blId2123");

        doReturn(List.of(blVersion, blVersion1)).when(blDynamoDao).query(any(String.class), any(String.class));

        List<BLVersion> result = blDynamoDao.findByBlId(id);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("blId123", result.get(0).getId());
        assertEquals(id, result.get(0).getId());
    }

    @Test
    void testFindByBLs() {
        Set<String> blIds = Set.of("blId123", "blId456");
        BLVersion blVersion1 = new BLVersion();
        blVersion1.setId("blId123");

        BLVersion blVersion2 = new BLVersion();
        blVersion2.setId("blId456");
        doReturn(List.of(blVersion1, blVersion2)).when(blDynamoDao).query(any(String.class), any(String.class));

        List<BLVersion> result = blDynamoDao.findByBLs(blIds);

        assertNotNull(result);
        assertEquals(4, result.size());
        assertTrue(result.stream().anyMatch(blVersion -> blVersion.getId().equals("blId123")));
        assertTrue(result.stream().anyMatch(blVersion -> blVersion.getId().equals("blId456")));
    }

    private static class BLDynamoDaoWrapper extends BLDynamoDao {

        @Mock
        static DynamoDBMapper dynamoDBMapper;

        public BLDynamoDaoWrapper() {
            super(dynamoDBMapper, DynamoDBMapperConfig.builder().build());
        }

        public BLDynamoDaoWrapper(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
            super(dynamoDBMapper, dynamoDBMapperConfig);
        }

        @Override
        protected List<BLVersion> query(String id, String queryExpression) {
            return Collections.emptyList();
        }

        @Override
        protected List<BLVersion> query(String hashKey, String queryExpression, String something, String somethingelse) {
            return Collections.emptyList();
        }
    }
}
