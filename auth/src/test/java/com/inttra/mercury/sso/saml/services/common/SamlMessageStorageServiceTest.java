package com.inttra.mercury.sso.saml.services.common;

import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for SamlMessageStorageService with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class SamlMessageStorageServiceTest {

    @Mock
    private SamlMessageDetailDao samlMessageDetailDao;

    @Mock
    private SamlMessageDetail samlMessageDetail;

    private SamlMessageStorageService samlMessageStorageService;

    @Before
    public void setUp() {
        samlMessageStorageService = new SamlMessageStorageService(samlMessageDetailDao);
    }

    // ========== getSamlMessageDetail Tests ==========

    /**
     * Test getSamlMessageDetail returns message detail.
     */
    @Test
    public void testGetSamlMessageDetail_Success() {
        // Arrange
        String messageId = "msg-123";
        String entityId = "entity-456";
        when(samlMessageDetailDao.getSamlMessageDetail(eq(messageId), eq(entityId))).thenReturn(samlMessageDetail);

        // Act
        SamlMessageDetail result = samlMessageStorageService.getSamlMessageDetail(messageId, entityId);

        // Assert
        Assert.assertEquals(samlMessageDetail, result);
        verify(samlMessageDetailDao, times(1)).getSamlMessageDetail(eq(messageId), eq(entityId));
    }

    /**
     * Test getSamlMessageDetail returns null when not found.
     */
    @Test
    public void testGetSamlMessageDetail_ReturnsNull() {
        // Arrange
        String messageId = "msg-123";
        String entityId = "entity-456";
        when(samlMessageDetailDao.getSamlMessageDetail(eq(messageId), eq(entityId))).thenReturn(null);

        // Act
        SamlMessageDetail result = samlMessageStorageService.getSamlMessageDetail(messageId, entityId);

        // Assert
        Assert.assertNull(result);
        verify(samlMessageDetailDao, times(1)).getSamlMessageDetail(eq(messageId), eq(entityId));
    }

    /**
     * Test getSamlMessageDetail with null message ID.
     */
    @Test
    public void testGetSamlMessageDetail_NullMessageId() {
        // Arrange
        String entityId = "entity-456";
        when(samlMessageDetailDao.getSamlMessageDetail(isNull(), eq(entityId))).thenReturn(null);

        // Act
        SamlMessageDetail result = samlMessageStorageService.getSamlMessageDetail(null, entityId);

        // Assert
        Assert.assertNull(result);
        verify(samlMessageDetailDao, times(1)).getSamlMessageDetail(isNull(), eq(entityId));
    }

    /**
     * Test getSamlMessageDetail with null entity ID.
     */
    @Test
    public void testGetSamlMessageDetail_NullEntityId() {
        // Arrange
        String messageId = "msg-123";
        when(samlMessageDetailDao.getSamlMessageDetail(eq(messageId), isNull())).thenReturn(null);

        // Act
        SamlMessageDetail result = samlMessageStorageService.getSamlMessageDetail(messageId, null);

        // Assert
        Assert.assertNull(result);
        verify(samlMessageDetailDao, times(1)).getSamlMessageDetail(eq(messageId), isNull());
    }

    /**
     * Test getSamlMessageDetail with empty strings.
     */
    @Test
    public void testGetSamlMessageDetail_EmptyStrings() {
        // Arrange
        String messageId = "";
        String entityId = "";
        when(samlMessageDetailDao.getSamlMessageDetail(eq(messageId), eq(entityId))).thenReturn(null);

        // Act
        SamlMessageDetail result = samlMessageStorageService.getSamlMessageDetail(messageId, entityId);

        // Assert
        Assert.assertNull(result);
        verify(samlMessageDetailDao, times(1)).getSamlMessageDetail(eq(messageId), eq(entityId));
    }

    /**
     * Test getSamlMessageDetail delegates correctly.
     */
    @Test
    public void testGetSamlMessageDetail_DelegatesCorrectly() {
        // Arrange
        String messageId = "test-message-id";
        String entityId = "test-entity-id";
        when(samlMessageDetailDao.getSamlMessageDetail(eq(messageId), eq(entityId))).thenReturn(samlMessageDetail);

        // Act
        samlMessageStorageService.getSamlMessageDetail(messageId, entityId);

        // Assert
        verify(samlMessageDetailDao, times(1)).getSamlMessageDetail(eq(messageId), eq(entityId));
    }

    // ========== getAllSamlMessageDetailsForMessageId Tests ==========

    /**
     * Test getAllSamlMessageDetailsForMessageId returns list.
     */
    @Test
    public void testGetAllSamlMessageDetailsForMessageId_Success() {
        // Arrange
        String messageId = "msg-123";
        List<SamlMessageDetail> details = Arrays.asList(samlMessageDetail, samlMessageDetail);
        when(samlMessageDetailDao.getAllSamlMessageDetailForMessageId(eq(messageId))).thenReturn(details);

        // Act
        List<SamlMessageDetail> result = samlMessageStorageService.getAllSamlMessageDetailsForMessageId(messageId);

        // Assert
        Assert.assertEquals(details, result);
        Assert.assertEquals(2, result.size());
        verify(samlMessageDetailDao, times(1)).getAllSamlMessageDetailForMessageId(eq(messageId));
    }

    /**
     * Test getAllSamlMessageDetailsForMessageId returns empty list.
     */
    @Test
    public void testGetAllSamlMessageDetailsForMessageId_EmptyList() {
        // Arrange
        String messageId = "msg-123";
        List<SamlMessageDetail> emptyList = Arrays.asList();
        when(samlMessageDetailDao.getAllSamlMessageDetailForMessageId(eq(messageId))).thenReturn(emptyList);

        // Act
        List<SamlMessageDetail> result = samlMessageStorageService.getAllSamlMessageDetailsForMessageId(messageId);

        // Assert
        Assert.assertEquals(emptyList, result);
        Assert.assertEquals(0, result.size());
        verify(samlMessageDetailDao, times(1)).getAllSamlMessageDetailForMessageId(eq(messageId));
    }

    /**
     * Test getAllSamlMessageDetailsForMessageId returns null.
     */
    @Test
    public void testGetAllSamlMessageDetailsForMessageId_ReturnsNull() {
        // Arrange
        String messageId = "msg-123";
        when(samlMessageDetailDao.getAllSamlMessageDetailForMessageId(eq(messageId))).thenReturn(null);

        // Act
        List<SamlMessageDetail> result = samlMessageStorageService.getAllSamlMessageDetailsForMessageId(messageId);

        // Assert
        Assert.assertNull(result);
        verify(samlMessageDetailDao, times(1)).getAllSamlMessageDetailForMessageId(eq(messageId));
    }

    /**
     * Test getAllSamlMessageDetailsForMessageId with null message ID.
     */
    @Test
    public void testGetAllSamlMessageDetailsForMessageId_NullMessageId() {
        // Arrange
        when(samlMessageDetailDao.getAllSamlMessageDetailForMessageId(isNull())).thenReturn(null);

        // Act
        List<SamlMessageDetail> result = samlMessageStorageService.getAllSamlMessageDetailsForMessageId(null);

        // Assert
        Assert.assertNull(result);
        verify(samlMessageDetailDao, times(1)).getAllSamlMessageDetailForMessageId(isNull());
    }

    /**
     * Test getAllSamlMessageDetailsForMessageId with empty message ID.
     */
    @Test
    public void testGetAllSamlMessageDetailsForMessageId_EmptyMessageId() {
        // Arrange
        String messageId = "";
        when(samlMessageDetailDao.getAllSamlMessageDetailForMessageId(eq(messageId))).thenReturn(null);

        // Act
        List<SamlMessageDetail> result = samlMessageStorageService.getAllSamlMessageDetailsForMessageId(messageId);

        // Assert
        Assert.assertNull(result);
        verify(samlMessageDetailDao, times(1)).getAllSamlMessageDetailForMessageId(eq(messageId));
    }

    // ========== persistSamlMessageDetail Tests ==========

    /**
     * Test persistSamlMessageDetail saves and returns detail.
     */
    @Test
    public void testPersistSamlMessageDetail_Success() {
        // Arrange
        String messageId = "msg-123";
        String entityId = "entity-456";
        String messageType = "AuthnRequest";
        Map<String, String> elements = new HashMap<>();
        elements.put("key1", "value1");
        elements.put("key2", "value2");
        
        when(samlMessageDetailDao.saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), eq(elements)))
                .thenReturn(samlMessageDetail);

        // Act
        SamlMessageDetail result = samlMessageStorageService.persistSamlMessageDetail(messageId, entityId, messageType, elements);

        // Assert
        Assert.assertEquals(samlMessageDetail, result);
        verify(samlMessageDetailDao, times(1)).saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), eq(elements));
    }

    /**
     * Test persistSamlMessageDetail with empty map.
     */
    @Test
    public void testPersistSamlMessageDetail_EmptyMap() {
        // Arrange
        String messageId = "msg-123";
        String entityId = "entity-456";
        String messageType = "AuthnRequest";
        Map<String, String> emptyMap = new HashMap<>();
        
        when(samlMessageDetailDao.saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), eq(emptyMap)))
                .thenReturn(samlMessageDetail);

        // Act
        SamlMessageDetail result = samlMessageStorageService.persistSamlMessageDetail(messageId, entityId, messageType, emptyMap);

        // Assert
        Assert.assertEquals(samlMessageDetail, result);
        verify(samlMessageDetailDao, times(1)).saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), eq(emptyMap));
    }

    /**
     * Test persistSamlMessageDetail with null parameters.
     */
    @Test
    public void testPersistSamlMessageDetail_NullParameters() {
        // Arrange
        when(samlMessageDetailDao.saveSamlMessage(isNull(), isNull(), isNull(), isNull())).thenReturn(null);

        // Act
        SamlMessageDetail result = samlMessageStorageService.persistSamlMessageDetail(null, null, null, null);

        // Assert
        Assert.assertNull(result);
        verify(samlMessageDetailDao, times(1)).saveSamlMessage(isNull(), isNull(), isNull(), isNull());
    }

    /**
     * Test persistSamlMessageDetail with different message types.
     */
    @Test
    public void testPersistSamlMessageDetail_DifferentMessageTypes() {
        // Arrange
        String messageId = "msg-123";
        String entityId = "entity-456";
        Map<String, String> elements = new HashMap<>();
        
        when(samlMessageDetailDao.saveSamlMessage(eq(messageId), eq(entityId), eq("AuthnRequest"), eq(elements)))
                .thenReturn(samlMessageDetail);
        when(samlMessageDetailDao.saveSamlMessage(eq(messageId), eq(entityId), eq("Response"), eq(elements)))
                .thenReturn(samlMessageDetail);

        // Act
        SamlMessageDetail result1 = samlMessageStorageService.persistSamlMessageDetail(messageId, entityId, "AuthnRequest", elements);
        SamlMessageDetail result2 = samlMessageStorageService.persistSamlMessageDetail(messageId, entityId, "Response", elements);

        // Assert
        Assert.assertEquals(samlMessageDetail, result1);
        Assert.assertEquals(samlMessageDetail, result2);
        verify(samlMessageDetailDao, times(1)).saveSamlMessage(eq(messageId), eq(entityId), eq("AuthnRequest"), eq(elements));
        verify(samlMessageDetailDao, times(1)).saveSamlMessage(eq(messageId), eq(entityId), eq("Response"), eq(elements));
    }

    /**
     * Test persistSamlMessageDetail delegates parameters correctly.
     */
    @Test
    public void testPersistSamlMessageDetail_ParameterPropagation() {
        // Arrange
        String messageId = "test-msg-id";
        String entityId = "test-entity-id";
        String messageType = "TestType";
        Map<String, String> elements = new HashMap<>();
        elements.put("testKey", "testValue");
        
        ArgumentCaptor<Map<String, String>> mapCaptor = ArgumentCaptor.forClass(Map.class);
        when(samlMessageDetailDao.saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), anyMap()))
                .thenReturn(samlMessageDetail);

        // Act
        samlMessageStorageService.persistSamlMessageDetail(messageId, entityId, messageType, elements);

        // Assert
        verify(samlMessageDetailDao, times(1)).saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), mapCaptor.capture());
        Map<String, String> capturedMap = mapCaptor.getValue();
        Assert.assertEquals("testValue", capturedMap.get("testKey"));
    }

    /**
     * Test persistSamlMessageDetail with large map.
     */
    @Test
    public void testPersistSamlMessageDetail_LargeMap() {
        // Arrange
        String messageId = "msg-123";
        String entityId = "entity-456";
        String messageType = "AuthnRequest";
        Map<String, String> largeMap = new HashMap<>();
        for (int i = 0; i < 100; i++) {
            largeMap.put("key" + i, "value" + i);
        }
        
        when(samlMessageDetailDao.saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), eq(largeMap)))
                .thenReturn(samlMessageDetail);

        // Act
        SamlMessageDetail result = samlMessageStorageService.persistSamlMessageDetail(messageId, entityId, messageType, largeMap);

        // Assert
        Assert.assertEquals(samlMessageDetail, result);
        verify(samlMessageDetailDao, times(1)).saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), eq(largeMap));
    }

    // ========== Constructor Tests ==========

    /**
     * Test constructor initializes dao.
     */
    @Test
    public void testConstructor_InitializesDao() {
        // Act
        SamlMessageStorageService service = new SamlMessageStorageService(samlMessageDetailDao);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with null dao.
     */
    @Test
    public void testConstructor_NullDao() {
        // Act
        SamlMessageStorageService service = new SamlMessageStorageService(null);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test persistSamlMessageDetail with special characters in values.
     */
    @Test
    public void testPersistSamlMessageDetail_SpecialCharacters() {
        // Arrange
        String messageId = "msg!@#$%";
        String entityId = "entity&*()_+";
        String messageType = "Type<>?/";
        Map<String, String> elements = new HashMap<>();
        elements.put("key!@#", "value$%^");
        
        when(samlMessageDetailDao.saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), eq(elements)))
                .thenReturn(samlMessageDetail);

        // Act
        SamlMessageDetail result = samlMessageStorageService.persistSamlMessageDetail(messageId, entityId, messageType, elements);

        // Assert
        Assert.assertEquals(samlMessageDetail, result);
        verify(samlMessageDetailDao, times(1)).saveSamlMessage(eq(messageId), eq(entityId), eq(messageType), eq(elements));
    }
}
