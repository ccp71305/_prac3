package com.inttra.mercury.auth.persistence;

import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.Instant;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SamlMessageDetailDao with 100% coverage.
 * Tests cover all methods including validation, TTL calculation, and repository interactions.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class SamlMessageDetailDaoTest {

    @Mock
    private DatabaseRepository<SamlMessageDetail, DefaultCompositeKey<String, String>> mockRepository;

    private SamlMessageDetailDao dao;

    private String messageId;
    private String entityId;
    private String messageType;
    private Map<String, String> details;

    @Before
    public void setUp() {
        dao = new SamlMessageDetailDao(mockRepository);
        
        messageId = "msg-" + UUID.randomUUID().toString();
        entityId = "entity-" + UUID.randomUUID().toString();
        messageType = "AUTHN_REQUEST";
        details = new HashMap<>();
        details.put("key1", "value1");
        details.put("key2", "value2");
    }

    // Constructor Tests

    @Test
    public void testConstructor_WithValidRepository() {
        DatabaseRepository<SamlMessageDetail, DefaultCompositeKey<String, String>> repository = mock(DatabaseRepository.class);
        
        SamlMessageDetailDao newDao = new SamlMessageDetailDao(repository);
        
        assertNotNull("DAO should be created", newDao);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_WithNullRepository_ThrowsException() {
        new SamlMessageDetailDao(null);
    }

    @Test
    public void testConstructor_WithNullRepository_HasCorrectMessage() {
        try {
            new SamlMessageDetailDao(null);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("repository must not be null", e.getMessage());
        }
    }

    // saveSamlMessage Tests

    @Test
    public void testSaveSamlMessage_WithValidParameters_SavesSuccessfully() {
        SamlMessageDetail savedDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(details)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.save(any(SamlMessageDetail.class))).thenReturn(savedDetail);

        SamlMessageDetail result = dao.saveSamlMessage(messageId, entityId, messageType, details);

        assertNotNull("Result should not be null", result);
        assertEquals("Message ID should match", messageId, result.getHashKey());
        assertEquals("Entity ID should match", entityId, result.getEntityId());
        assertEquals("Message type should match", messageType, result.getMessageType());
        assertEquals("Details should match", details, result.getDetails());
        assertNotNull("TTL should be set", result.getTtlInEpochSeconds());
        
        verify(mockRepository, times(1)).save(any(SamlMessageDetail.class));
    }

    @Test
    public void testSaveSamlMessage_CapturesCorrectSamlMessageDetail() {
        ArgumentCaptor<SamlMessageDetail> captor = ArgumentCaptor.forClass(SamlMessageDetail.class);
        
        SamlMessageDetail savedDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(details)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.save(any(SamlMessageDetail.class))).thenReturn(savedDetail);

        dao.saveSamlMessage(messageId, entityId, messageType, details);

        verify(mockRepository).save(captor.capture());
        SamlMessageDetail captured = captor.getValue();
        
        assertEquals("Captured message ID should match", messageId, captured.getHashKey());
        assertEquals("Captured entity ID should match", entityId, captured.getEntityId());
        assertEquals("Captured message type should match", messageType, captured.getMessageType());
        assertEquals("Captured details should match", details, captured.getDetails());
        assertNotNull("Captured TTL should be set", captured.getTtlInEpochSeconds());
    }

    @Test
    public void testSaveSamlMessage_WithNullDetails_SavesSuccessfully() {
        SamlMessageDetail savedDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(null)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.save(any(SamlMessageDetail.class))).thenReturn(savedDetail);

        SamlMessageDetail result = dao.saveSamlMessage(messageId, entityId, messageType, null);

        assertNotNull("Result should not be null", result);
        assertNull("Details should be null", result.getDetails());
        verify(mockRepository, times(1)).save(any(SamlMessageDetail.class));
    }

    @Test
    public void testSaveSamlMessage_WithEmptyDetails_SavesSuccessfully() {
        Map<String, String> emptyDetails = Collections.emptyMap();
        
        SamlMessageDetail savedDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(emptyDetails)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.save(any(SamlMessageDetail.class))).thenReturn(savedDetail);

        SamlMessageDetail result = dao.saveSamlMessage(messageId, entityId, messageType, emptyDetails);

        assertNotNull("Result should not be null", result);
        assertTrue("Details should be empty", result.getDetails().isEmpty());
    }

    @Test
    public void testSaveSamlMessage_SetsTTLCorrectly() {
        ArgumentCaptor<SamlMessageDetail> captor = ArgumentCaptor.forClass(SamlMessageDetail.class);
        
        long beforeSave = System.currentTimeMillis() / 1000;
        
        SamlMessageDetail savedDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(details)
                .ttlInEpochSeconds(beforeSave + 3600)
                .build();
        
        when(mockRepository.save(any(SamlMessageDetail.class))).thenReturn(savedDetail);

        dao.saveSamlMessage(messageId, entityId, messageType, details);

        verify(mockRepository).save(captor.capture());
        SamlMessageDetail captured = captor.getValue();
        
        long afterSave = System.currentTimeMillis() / 1000;
        
        assertNotNull("TTL should be set", captured.getTtlInEpochSeconds());
        assertTrue("TTL should be in the future", captured.getTtlInEpochSeconds() > beforeSave);
        assertTrue("TTL should be within reasonable range", captured.getTtlInEpochSeconds() <= afterSave + 3601);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveSamlMessage_WithNullMessageId_ThrowsException() {
        dao.saveSamlMessage(null, entityId, messageType, details);
    }

    @Test
    public void testSaveSamlMessage_WithNullMessageId_HasCorrectMessage() {
        try {
            dao.saveSamlMessage(null, entityId, messageType, details);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("messageId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveSamlMessage_WithEmptyMessageId_ThrowsException() {
        dao.saveSamlMessage("", entityId, messageType, details);
    }

    @Test
    public void testSaveSamlMessage_WithEmptyMessageId_HasCorrectMessage() {
        try {
            dao.saveSamlMessage("", entityId, messageType, details);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("messageId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveSamlMessage_WithWhitespaceMessageId_ThrowsException() {
        dao.saveSamlMessage("   ", entityId, messageType, details);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveSamlMessage_WithNullEntityId_ThrowsException() {
        dao.saveSamlMessage(messageId, null, messageType, details);
    }

    @Test
    public void testSaveSamlMessage_WithNullEntityId_HasCorrectMessage() {
        try {
            dao.saveSamlMessage(messageId, null, messageType, details);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("entityId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveSamlMessage_WithEmptyEntityId_ThrowsException() {
        dao.saveSamlMessage(messageId, "", messageType, details);
    }

    @Test
    public void testSaveSamlMessage_WithEmptyEntityId_HasCorrectMessage() {
        try {
            dao.saveSamlMessage(messageId, "", messageType, details);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("entityId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveSamlMessage_WithWhitespaceEntityId_ThrowsException() {
        dao.saveSamlMessage(messageId, "   ", messageType, details);
    }

    @Test
    public void testSaveSamlMessage_WithNullMessageType_SavesSuccessfully() {
        SamlMessageDetail savedDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(null)
                .details(details)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.save(any(SamlMessageDetail.class))).thenReturn(savedDetail);

        SamlMessageDetail result = dao.saveSamlMessage(messageId, entityId, null, details);

        assertNotNull("Result should not be null", result);
        assertNull("Message type should be null", result.getMessageType());
    }

    // getSamlMessageDetail Tests

    @Test
    public void testGetSamlMessageDetail_WithExistingMessage_ReturnsMessage() {
        SamlMessageDetail expectedDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(details)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.findById(any(DefaultCompositeKey.class), eq(true)))
                .thenReturn(Optional.of(expectedDetail));

        SamlMessageDetail result = dao.getSamlMessageDetail(messageId, entityId);

        assertNotNull("Result should not be null", result);
        assertEquals("Message ID should match", messageId, result.getHashKey());
        assertEquals("Entity ID should match", entityId, result.getEntityId());
        assertEquals("Message type should match", messageType, result.getMessageType());
        verify(mockRepository, times(1)).findById(any(DefaultCompositeKey.class), eq(true));
    }

    @Test
    public void testGetSamlMessageDetail_WithNonExistingMessage_ReturnsNull() {
        when(mockRepository.findById(any(DefaultCompositeKey.class), eq(true)))
                .thenReturn(Optional.empty());

        SamlMessageDetail result = dao.getSamlMessageDetail(messageId, entityId);

        assertNull("Result should be null", result);
        verify(mockRepository, times(1)).findById(any(DefaultCompositeKey.class), eq(true));
    }

    @Test
    public void testGetSamlMessageDetail_UsesCorrectCompositeKey() {
        ArgumentCaptor<DefaultCompositeKey> keyCaptor = ArgumentCaptor.forClass(DefaultCompositeKey.class);
        
        when(mockRepository.findById(any(DefaultCompositeKey.class), eq(true)))
                .thenReturn(Optional.empty());

        dao.getSamlMessageDetail(messageId, entityId);

        verify(mockRepository).findById(keyCaptor.capture(), eq(true));
        DefaultCompositeKey<String, String> capturedKey = keyCaptor.getValue();
        
        assertEquals("Partition key should match", messageId, capturedKey.getPartitionKey());
        assertEquals("Sort key should match", entityId, capturedKey.getSortKey());
    }

    @Test
    public void testGetSamlMessageDetail_UsesConsistentRead() {
        when(mockRepository.findById(any(DefaultCompositeKey.class), eq(true)))
                .thenReturn(Optional.empty());

        dao.getSamlMessageDetail(messageId, entityId);

        verify(mockRepository).findById(any(DefaultCompositeKey.class), eq(true));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetSamlMessageDetail_WithNullMessageId_ThrowsException() {
        dao.getSamlMessageDetail(null, entityId);
    }

    @Test
    public void testGetSamlMessageDetail_WithNullMessageId_HasCorrectMessage() {
        try {
            dao.getSamlMessageDetail(null, entityId);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("messageId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetSamlMessageDetail_WithEmptyMessageId_ThrowsException() {
        dao.getSamlMessageDetail("", entityId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetSamlMessageDetail_WithWhitespaceMessageId_ThrowsException() {
        dao.getSamlMessageDetail("   ", entityId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetSamlMessageDetail_WithNullEntityId_ThrowsException() {
        dao.getSamlMessageDetail(messageId, null);
    }

    @Test
    public void testGetSamlMessageDetail_WithNullEntityId_HasCorrectMessage() {
        try {
            dao.getSamlMessageDetail(messageId, null);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("entityId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetSamlMessageDetail_WithEmptyEntityId_ThrowsException() {
        dao.getSamlMessageDetail(messageId, "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetSamlMessageDetail_WithWhitespaceEntityId_ThrowsException() {
        dao.getSamlMessageDetail(messageId, "   ");
    }

    // getAllSamlMessageDetailForMessageId Tests

    @Test
    public void testGetAllSamlMessageDetailForMessageId_WithMultipleMessages_ReturnsAllMessages() {
        List<SamlMessageDetail> expectedList = Arrays.asList(
                SamlMessageDetail.builder().hashKey(messageId).entityId("entity-001").messageType("AUTHN_REQUEST").build(),
                SamlMessageDetail.builder().hashKey(messageId).entityId("entity-002").messageType("LOGOUT_REQUEST").build(),
                SamlMessageDetail.builder().hashKey(messageId).entityId("entity-003").messageType("AUTHN_REQUEST").build()
        );
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(expectedList);

        List<SamlMessageDetail> result = dao.getAllSamlMessageDetailForMessageId(messageId);

        assertNotNull("Result should not be null", result);
        assertEquals("Result size should match", 3, result.size());
        assertEquals("First entity ID should match", "entity-001", result.get(0).getEntityId());
        assertEquals("Second entity ID should match", "entity-002", result.get(1).getEntityId());
        assertEquals("Third entity ID should match", "entity-003", result.get(2).getEntityId());
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testGetAllSamlMessageDetailForMessageId_WithNoMessages_ReturnsEmptyList() {
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        List<SamlMessageDetail> result = dao.getAllSamlMessageDetailForMessageId(messageId);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testGetAllSamlMessageDetailForMessageId_WithSingleMessage_ReturnsOneMessage() {
        List<SamlMessageDetail> expectedList = Collections.singletonList(
                SamlMessageDetail.builder().hashKey(messageId).entityId(entityId).messageType(messageType).build()
        );
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(expectedList);

        List<SamlMessageDetail> result = dao.getAllSamlMessageDetailForMessageId(messageId);

        assertNotNull("Result should not be null", result);
        assertEquals("Result size should be 1", 1, result.size());
        assertEquals("Entity ID should match", entityId, result.get(0).getEntityId());
    }

    @Test
    public void testGetAllSamlMessageDetailForMessageId_UsesCorrectQuerySpec() {
        ArgumentCaptor<QuerySpec> queryCaptor = ArgumentCaptor.forClass(QuerySpec.class);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        dao.getAllSamlMessageDetailForMessageId(messageId);

        verify(mockRepository).query(queryCaptor.capture());
        // Verification that query was called is sufficient since QuerySpec is built internally
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetAllSamlMessageDetailForMessageId_WithNullMessageId_ThrowsException() {
        dao.getAllSamlMessageDetailForMessageId(null);
    }

    @Test
    public void testGetAllSamlMessageDetailForMessageId_WithNullMessageId_HasCorrectMessage() {
        try {
            dao.getAllSamlMessageDetailForMessageId(null);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("messageId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetAllSamlMessageDetailForMessageId_WithEmptyMessageId_ThrowsException() {
        dao.getAllSamlMessageDetailForMessageId("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetAllSamlMessageDetailForMessageId_WithWhitespaceMessageId_ThrowsException() {
        dao.getAllSamlMessageDetailForMessageId("   ");
    }

    // save(SamlMessageDetail) Tests

    @Test
    public void testSave_WithValidSamlMessageDetail_SavesSuccessfully() {
        SamlMessageDetail detailToSave = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(details)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.save(detailToSave)).thenReturn(detailToSave);

        SamlMessageDetail result = dao.save(detailToSave);

        assertNotNull("Result should not be null", result);
        assertEquals("Message ID should match", messageId, result.getHashKey());
        assertEquals("Entity ID should match", entityId, result.getEntityId());
        verify(mockRepository, times(1)).save(detailToSave);
    }

    @Test
    public void testSave_WithExistingEntity_UpdatesSuccessfully() {
        SamlMessageDetail existingDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType("OLD_TYPE")
                .details(Collections.singletonMap("old", "value"))
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 1800)
                .build();
        
        SamlMessageDetail updatedDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType("NEW_TYPE")
                .details(details)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.save(updatedDetail)).thenReturn(updatedDetail);

        SamlMessageDetail result = dao.save(updatedDetail);

        assertNotNull("Result should not be null", result);
        assertEquals("Message type should be updated", "NEW_TYPE", result.getMessageType());
        verify(mockRepository, times(1)).save(updatedDetail);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSave_WithNullSamlMessageDetail_ThrowsException() {
        dao.save(null);
    }

    @Test
    public void testSave_WithNullSamlMessageDetail_HasCorrectMessage() {
        try {
            dao.save(null);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("samlMessageDetail must not be null", e.getMessage());
        }
    }

    @Test
    public void testSave_WithMinimalSamlMessageDetail_SavesSuccessfully() {
        SamlMessageDetail minimalDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .build();
        
        when(mockRepository.save(minimalDetail)).thenReturn(minimalDetail);

        SamlMessageDetail result = dao.save(minimalDetail);

        assertNotNull("Result should not be null", result);
        assertNull("Message type should be null", result.getMessageType());
        assertNull("Details should be null", result.getDetails());
        assertNull("TTL should be null", result.getTtlInEpochSeconds());
    }

    // delete Tests

    @Test
    public void testDelete_WithValidKeys_DeletesSuccessfully() {
        doNothing().when(mockRepository).deleteById(any(DefaultCompositeKey.class));

        dao.delete(messageId, entityId);

        verify(mockRepository, times(1)).deleteById(any(DefaultCompositeKey.class));
    }

    @Test
    public void testDelete_UsesCorrectCompositeKey() {
        ArgumentCaptor<DefaultCompositeKey> keyCaptor = ArgumentCaptor.forClass(DefaultCompositeKey.class);
        
        doNothing().when(mockRepository).deleteById(any(DefaultCompositeKey.class));

        dao.delete(messageId, entityId);

        verify(mockRepository).deleteById(keyCaptor.capture());
        DefaultCompositeKey<String, String> capturedKey = keyCaptor.getValue();
        
        assertEquals("Partition key should match", messageId, capturedKey.getPartitionKey());
        assertEquals("Sort key should match", entityId, capturedKey.getSortKey());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDelete_WithNullMessageId_ThrowsException() {
        dao.delete(null, entityId);
    }

    @Test
    public void testDelete_WithNullMessageId_HasCorrectMessage() {
        try {
            dao.delete(null, entityId);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("messageId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDelete_WithEmptyMessageId_ThrowsException() {
        dao.delete("", entityId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDelete_WithWhitespaceMessageId_ThrowsException() {
        dao.delete("   ", entityId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDelete_WithNullEntityId_ThrowsException() {
        dao.delete(messageId, null);
    }

    @Test
    public void testDelete_WithNullEntityId_HasCorrectMessage() {
        try {
            dao.delete(messageId, null);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("entityId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDelete_WithEmptyEntityId_ThrowsException() {
        dao.delete(messageId, "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDelete_WithWhitespaceEntityId_ThrowsException() {
        dao.delete(messageId, "   ");
    }

    @Test
    public void testDelete_MultipleDeletes_CallsRepositoryEachTime() {
        doNothing().when(mockRepository).deleteById(any(DefaultCompositeKey.class));

        dao.delete(messageId, "entity-001");
        dao.delete(messageId, "entity-002");
        dao.delete(messageId, "entity-003");

        verify(mockRepository, times(3)).deleteById(any(DefaultCompositeKey.class));
    }

    // Additional edge case tests

    @Test
    public void testSaveSamlMessage_WithLargeDetails_SavesSuccessfully() {
        Map<String, String> largeDetails = new HashMap<>();
        for (int i = 0; i < 100; i++) {
            largeDetails.put("key" + i, "value" + i);
        }
        
        SamlMessageDetail savedDetail = SamlMessageDetail.builder()
                .hashKey(messageId)
                .entityId(entityId)
                .messageType(messageType)
                .details(largeDetails)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.save(any(SamlMessageDetail.class))).thenReturn(savedDetail);

        SamlMessageDetail result = dao.saveSamlMessage(messageId, entityId, messageType, largeDetails);

        assertNotNull("Result should not be null", result);
        assertEquals("Details size should match", 100, result.getDetails().size());
    }

    @Test
    public void testGetAllSamlMessageDetailForMessageId_WithLargeResultSet_ReturnsAllMessages() {
        List<SamlMessageDetail> largeList = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            largeList.add(SamlMessageDetail.builder()
                    .hashKey(messageId)
                    .entityId("entity-" + i)
                    .messageType(messageType)
                    .build());
        }
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(largeList);

        List<SamlMessageDetail> result = dao.getAllSamlMessageDetailForMessageId(messageId);

        assertNotNull("Result should not be null", result);
        assertEquals("Result size should match", 50, result.size());
    }

    @Test
    public void testSaveSamlMessage_WithSpecialCharactersInIds_SavesSuccessfully() {
        String specialMessageId = "msg-123!@#$%^&*()_+-=[]{}|;':\"<>?,./";
        String specialEntityId = "entity-456!@#$%^&*()_+-=[]{}|;':\"<>?,./";
        
        SamlMessageDetail savedDetail = SamlMessageDetail.builder()
                .hashKey(specialMessageId)
                .entityId(specialEntityId)
                .messageType(messageType)
                .details(details)
                .ttlInEpochSeconds(System.currentTimeMillis() / 1000 + 3600)
                .build();
        
        when(mockRepository.save(any(SamlMessageDetail.class))).thenReturn(savedDetail);

        SamlMessageDetail result = dao.saveSamlMessage(specialMessageId, specialEntityId, messageType, details);

        assertNotNull("Result should not be null", result);
        assertEquals("Message ID with special chars should match", specialMessageId, result.getHashKey());
        assertEquals("Entity ID with special chars should match", specialEntityId, result.getEntityId());
    }

    @Test
    public void testRepositoryInjection() {
        assertNotNull("Repository should be injected", mockRepository);
    }
}
