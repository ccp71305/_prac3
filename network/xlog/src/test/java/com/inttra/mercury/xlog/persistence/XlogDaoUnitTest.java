package com.inttra.mercury.xlog.persistence;

import com.inttra.mercury.xlog.model.Xlog;
import com.inttra.mercury.xlog.model.XlogAttribute;
import com.inttra.mercury.xlog.model.XlogEntity;
import com.inttra.mercury.xlog.model.XlogEvent;
import com.inttra.mercury.xlog.model.XlogEventArchive;
import com.inttra.mercury.xlog.model.XlogEventAttribute;
import com.inttra.mercury.xlog.model.XlogEventDetail;
import com.inttra.mercury.xlog.model.XlogRevision;
import com.inttra.mercury.xlog.model.XlogTransaction;
import com.inttra.mercury.xlog.persistence.mapper.XlogMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("XlogDao - Unit Tests")
class XlogDaoUnitTest {

    @Mock
    private XlogMapper xlogMapper;

    private XlogDao xlogDao;

    @BeforeEach
    void setUp() {
        xlogDao = new XlogDao(xlogMapper);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid mapper - should initialize successfully")
    void constructor_withValidMapper_shouldInitializeSuccessfully() {
        // Act
        XlogDao dao = new XlogDao(xlogMapper);

        // Assert
        assertNotNull(dao);
    }

    @Test
    @DisplayName("Constructor - with null mapper - should not throw")
    void constructor_withNullMapper_shouldNotThrow() {
        // Act & Assert
        XlogDao dao = new XlogDao(null);
        assertNotNull(dao);
    }

    // ==================== getXlog Tests ====================

    @Test
    @DisplayName("getXlog - with valid xlogId - should return xlog")
    void getXlog_withValidXlogId_shouldReturnXlog() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        Xlog expectedXlog = new Xlog();
        expectedXlog.setId(xlogId);
        when(xlogMapper.getXlog(xlogId)).thenReturn(expectedXlog);

        // Act
        Xlog result = xlogDao.getXlog(xlogId);

        // Assert
        assertNotNull(result);
        assertEquals(xlogId, result.getId());
        verify(xlogMapper, times(1)).getXlog(xlogId);
    }

    @Test
    @DisplayName("getXlog - with non-existent xlogId - should return null")
    void getXlog_withNonExistentXlogId_shouldReturnNull() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("99999");
        when(xlogMapper.getXlog(xlogId)).thenReturn(null);

        // Act
        Xlog result = xlogDao.getXlog(xlogId);

        // Assert
        assertNull(result);
        verify(xlogMapper, times(1)).getXlog(xlogId);
    }

    // ==================== getXlogEntityListByXlogId Tests ====================

    @Test
    @DisplayName("getXlogEntityListByXlogId - with valid xlogId - should return entity list")
    void getXlogEntityListByXlogId_withValidXlogId_shouldReturnEntityList() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        List<XlogEntity> expectedEntities = new ArrayList<>();
        expectedEntities.add(new XlogEntity());
        expectedEntities.add(new XlogEntity());
        when(xlogMapper.getXlogEntitiesByXlogId(xlogId)).thenReturn(expectedEntities);

        // Act
        List<XlogEntity> result = xlogDao.getXlogEntityListByXlogId(xlogId);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(xlogMapper, times(1)).getXlogEntitiesByXlogId(xlogId);
    }

    @Test
    @DisplayName("getXlogEntityListByXlogId - with no entities - should return empty list")
    void getXlogEntityListByXlogId_withNoEntities_shouldReturnEmptyList() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        when(xlogMapper.getXlogEntitiesByXlogId(xlogId)).thenReturn(Collections.emptyList());

        // Act
        List<XlogEntity> result = xlogDao.getXlogEntityListByXlogId(xlogId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(xlogMapper, times(1)).getXlogEntitiesByXlogId(xlogId);
    }

    // ==================== getXlogAttributelistByXlogId Tests ====================

    @Test
    @DisplayName("getXlogAttributelistByXlogId - with valid xlogId - should return attribute list")
    void getXlogAttributelistByXlogId_withValidXlogId_shouldReturnAttributeList() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        List<XlogAttribute> expectedAttributes = new ArrayList<>();
        expectedAttributes.add(new XlogAttribute());
        when(xlogMapper.getXlogAttributeByXlogId(xlogId)).thenReturn(expectedAttributes);

        // Act
        List<XlogAttribute> result = xlogDao.getXlogAttributelistByXlogId(xlogId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(xlogMapper, times(1)).getXlogAttributeByXlogId(xlogId);
    }

    @Test
    @DisplayName("getXlogAttributelistByXlogId - with no attributes - should return empty list")
    void getXlogAttributelistByXlogId_withNoAttributes_shouldReturnEmptyList() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        when(xlogMapper.getXlogAttributeByXlogId(xlogId)).thenReturn(Collections.emptyList());

        // Act
        List<XlogAttribute> result = xlogDao.getXlogAttributelistByXlogId(xlogId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(xlogMapper, times(1)).getXlogAttributeByXlogId(xlogId);
    }

    // ==================== getXlogEventListByXlogId Tests ====================

    @Test
    @DisplayName("getXlogEventListByXlogId - with valid xlogId - should return event list")
    void getXlogEventListByXlogId_withValidXlogId_shouldReturnEventList() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        List<XlogEvent> expectedEvents = new ArrayList<>();
        expectedEvents.add(new XlogEvent());
        expectedEvents.add(new XlogEvent());
        expectedEvents.add(new XlogEvent());
        when(xlogMapper.getXlogEventByXlogId(xlogId)).thenReturn(expectedEvents);

        // Act
        List<XlogEvent> result = xlogDao.getXlogEventListByXlogId(xlogId);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(xlogMapper, times(1)).getXlogEventByXlogId(xlogId);
    }

    // ==================== getXlogTransactionByTransactionId Tests ====================

    @Test
    @DisplayName("getXlogTransactionByTransactionId - with valid transactionId - should return transaction")
    void getXlogTransactionByTransactionId_withValidTransactionId_shouldReturnTransaction() {
        // Arrange
        BigDecimal transactionId = new BigDecimal("67890");
        XlogTransaction expectedTransaction = new XlogTransaction();
        expectedTransaction.setXlogTransactionId(transactionId);
        when(xlogMapper.getXlogTransactionById(transactionId)).thenReturn(expectedTransaction);

        // Act
        XlogTransaction result = xlogDao.getXlogTransactionByTransactionId(transactionId);

        // Assert
        assertNotNull(result);
        assertEquals(transactionId, result.getXlogTransactionId());
        verify(xlogMapper, times(1)).getXlogTransactionById(transactionId);
    }

    @Test
    @DisplayName("getXlogTransactionByTransactionId - with non-existent transactionId - should return null")
    void getXlogTransactionByTransactionId_withNonExistentTransactionId_shouldReturnNull() {
        // Arrange
        BigDecimal transactionId = new BigDecimal("99999");
        when(xlogMapper.getXlogTransactionById(transactionId)).thenReturn(null);

        // Act
        XlogTransaction result = xlogDao.getXlogTransactionByTransactionId(transactionId);

        // Assert
        assertNull(result);
        verify(xlogMapper, times(1)).getXlogTransactionById(transactionId);
    }

    // ==================== getXlogRevisionByRevisionId Tests ====================

    @Test
    @DisplayName("getXlogRevisionByRevisionId - with valid revisionId - should return revision")
    void getXlogRevisionByRevisionId_withValidRevisionId_shouldReturnRevision() {
        // Arrange
        BigDecimal revisionId = new BigDecimal("11111");
        XlogRevision expectedRevision = new XlogRevision();
        expectedRevision.setXlogRevisionId(revisionId);
        when(xlogMapper.getXlogRevisionById(revisionId)).thenReturn(expectedRevision);

        // Act
        XlogRevision result = xlogDao.getXlogRevisionByRevisionId(revisionId);

        // Assert
        assertNotNull(result);
        assertEquals(revisionId, result.getXlogRevisionId());
        verify(xlogMapper, times(1)).getXlogRevisionById(revisionId);
    }

    // ==================== getXlogEvent Tests ====================

    @Test
    @DisplayName("getXlogEvent - with valid eventId - should return event")
    void getXlogEvent_withValidEventId_shouldReturnEvent() {
        // Arrange
        BigDecimal eventId = new BigDecimal("22222");
        XlogEvent expectedEvent = new XlogEvent();
        expectedEvent.setXlogEventId(eventId);
        when(xlogMapper.getXlogEventByXlogEventId(eventId)).thenReturn(expectedEvent);

        // Act
        XlogEvent result = xlogDao.getXlogEvent(eventId);

        // Assert
        assertNotNull(result);
        assertEquals(eventId, result.getXlogEventId());
        verify(xlogMapper, times(1)).getXlogEventByXlogEventId(eventId);
    }

    // ==================== Sequence Tests ====================

    @Test
    @DisplayName("getXlogSequenceFromDB - should return sequence value")
    void getXlogSequenceFromDB_shouldReturnSequenceValue() {
        // Arrange
        BigDecimal expectedSequence = new BigDecimal("100");
        when(xlogMapper.getXlogSequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = xlogDao.getXlogSequenceFromDB();

        // Assert
        assertNotNull(result);
        assertEquals(expectedSequence, result);
        verify(xlogMapper, times(1)).getXlogSequenceFromDB();
    }

    @Test
    @DisplayName("getXlogTransactionSequenceFromDB - should return sequence value")
    void getXlogTransactionSequenceFromDB_shouldReturnSequenceValue() {
        // Arrange
        BigDecimal expectedSequence = new BigDecimal("200");
        when(xlogMapper.getXlogTransactionSequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = xlogDao.getXlogTransactionSequenceFromDB();

        // Assert
        assertEquals(expectedSequence, result);
        verify(xlogMapper, times(1)).getXlogTransactionSequenceFromDB();
    }

    @Test
    @DisplayName("getXlogRevisionSequenceFromDB - should return sequence value")
    void getXlogRevisionSequenceFromDB_shouldReturnSequenceValue() {
        // Arrange
        BigDecimal expectedSequence = new BigDecimal("300");
        when(xlogMapper.getXlogRevisionSequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = xlogDao.getXlogRevisionSequenceFromDB();

        // Assert
        assertEquals(expectedSequence, result);
        verify(xlogMapper, times(1)).getXlogRevisionSequenceFromDB();
    }

    @Test
    @DisplayName("getXlogAttributeSequenceFromDB - should return sequence value")
    void getXlogAttributeSequenceFromDB_shouldReturnSequenceValue() {
        // Arrange
        BigDecimal expectedSequence = new BigDecimal("400");
        when(xlogMapper.getXlogAttributeSequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = xlogDao.getXlogAttributeSequenceFromDB();

        // Assert
        assertEquals(expectedSequence, result);
        verify(xlogMapper, times(1)).getXlogAttributeSequenceFromDB();
    }

    @Test
    @DisplayName("getXlogEntitySequenceFromDB - should return sequence value")
    void getXlogEntitySequenceFromDB_shouldReturnSequenceValue() {
        // Arrange
        BigDecimal expectedSequence = new BigDecimal("500");
        when(xlogMapper.getXlogEntitySequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = xlogDao.getXlogEntitySequenceFromDB();

        // Assert
        assertEquals(expectedSequence, result);
        verify(xlogMapper, times(1)).getXlogEntitySequenceFromDB();
    }

    @Test
    @DisplayName("getXlogEventDetailSequenceFromDB - should return sequence value")
    void getXlogEventDetailSequenceFromDB_shouldReturnSequenceValue() {
        // Arrange
        BigDecimal expectedSequence = new BigDecimal("600");
        when(xlogMapper.getXlogEventDetailSequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = xlogDao.getXlogEventDetailSequenceFromDB();

        // Assert
        assertEquals(expectedSequence, result);
        verify(xlogMapper, times(1)).getXlogEventDetailSequenceFromDB();
    }

    @Test
    @DisplayName("getXlogEventAttributeSequenceFromDB - should return sequence value")
    void getXlogEventAttributeSequenceFromDB_shouldReturnSequenceValue() {
        // Arrange
        BigDecimal expectedSequence = new BigDecimal("700");
        when(xlogMapper.getXlogEventAttributeSequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = xlogDao.getXlogEventAttributeSequenceFromDB();

        // Assert
        assertEquals(expectedSequence, result);
        verify(xlogMapper, times(1)).getXlogEventAttributeSequenceFromDB();
    }

    @Test
    @DisplayName("getXlogEventArchiveSequenceFromDB - should return sequence value")
    void getXlogEventArchiveSequenceFromDB_shouldReturnSequenceValue() {
        // Arrange
        BigDecimal expectedSequence = new BigDecimal("800");
        when(xlogMapper.getXlogEventArchiveSequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = xlogDao.getXlogEventArchiveSequenceFromDB();

        // Assert
        assertEquals(expectedSequence, result);
        verify(xlogMapper, times(1)).getXlogEventArchiveSequenceFromDB();
    }

    @Test
    @DisplayName("getXlogEventSequenceFromDB - should return sequence value")
    void getXlogEventSequenceFromDB_shouldReturnSequenceValue() {
        // Arrange
        BigDecimal expectedSequence = new BigDecimal("900");
        when(xlogMapper.getXlogEventSequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = xlogDao.getXlogEventSequenceFromDB();

        // Assert
        assertEquals(expectedSequence, result);
        verify(xlogMapper, times(1)).getXlogEventSequenceFromDB();
    }

    // ==================== getXlogTransactionByTransactionId (String, int) Tests ====================

    @Test
    @DisplayName("getXlogTransactionByTransactionId - with transactionId and serviceCode - should return transaction")
    void getXlogTransactionByTransactionId_withTransactionIdAndServiceCode_shouldReturnTransaction() {
        // Arrange
        String transactionId = "TXN-123";
        int serviceCode = 1;
        XlogTransaction expectedTransaction = new XlogTransaction();
        when(xlogMapper.getXlogTransactionByTransactionId(transactionId, serviceCode)).thenReturn(expectedTransaction);

        // Act
        XlogTransaction result = xlogDao.getXlogTransactionByTransactionId(transactionId, serviceCode);

        // Assert
        assertNotNull(result);
        verify(xlogMapper, times(1)).getXlogTransactionByTransactionId(transactionId, serviceCode);
    }

    @Test
    @DisplayName("getXlogTransactionByTransactionId - with null transactionId - should delegate to mapper")
    void getXlogTransactionByTransactionId_withNullTransactionId_shouldDelegateToMapper() {
        // Arrange
        int serviceCode = 1;
        when(xlogMapper.getXlogTransactionByTransactionId(null, serviceCode)).thenReturn(null);

        // Act
        XlogTransaction result = xlogDao.getXlogTransactionByTransactionId(null, serviceCode);

        // Assert
        assertNull(result);
        verify(xlogMapper, times(1)).getXlogTransactionByTransactionId(null, serviceCode);
    }

    // ==================== insertXlogTransaction Tests ====================

    @Test
    @DisplayName("insertXlogTransaction - with valid transaction - should insert successfully")
    void insertXlogTransaction_withValidTransaction_shouldInsertSuccessfully() {
        // Arrange
        XlogTransaction transaction = new XlogTransaction();
        transaction.setXlogTransactionId(new BigDecimal("12345"));

        // Act
        xlogDao.insertXlogTransaction(transaction);

        // Assert
        verify(xlogMapper, times(1)).insertXlogTransaction(transaction);
    }

    // ==================== getXlogRevisionByRevisionId (String, BigDecimal) Tests ====================

    @Test
    @DisplayName("getXlogRevisionByRevisionId - with revisionId and transactionId having results - should return first revision")
    void getXlogRevisionByRevisionId_withRevisionIdAndTransactionIdHavingResults_shouldReturnFirstRevision() {
        // Arrange
        String revisionId = "REV-123";
        BigDecimal transactionId = new BigDecimal("67890");
        List<XlogRevision> revisions = new ArrayList<>();
        XlogRevision revision1 = new XlogRevision();
        revision1.setXlogRevisionId(new BigDecimal("1"));
        XlogRevision revision2 = new XlogRevision();
        revision2.setXlogRevisionId(new BigDecimal("2"));
        revisions.add(revision1);
        revisions.add(revision2);
        when(xlogMapper.getXlogRevisionsByRevisionId(revisionId, transactionId)).thenReturn(revisions);

        // Act
        XlogRevision result = xlogDao.getXlogRevisionByRevisionId(revisionId, transactionId);

        // Assert
        assertNotNull(result);
        assertEquals(new BigDecimal("1"), result.getXlogRevisionId());
        verify(xlogMapper, times(1)).getXlogRevisionsByRevisionId(revisionId, transactionId);
    }

    @Test
    @DisplayName("getXlogRevisionByRevisionId - with empty list - should return null")
    void getXlogRevisionByRevisionId_withEmptyList_shouldReturnNull() {
        // Arrange
        String revisionId = "REV-123";
        BigDecimal transactionId = new BigDecimal("67890");
        when(xlogMapper.getXlogRevisionsByRevisionId(revisionId, transactionId)).thenReturn(Collections.emptyList());

        // Act
        XlogRevision result = xlogDao.getXlogRevisionByRevisionId(revisionId, transactionId);

        // Assert
        assertNull(result);
        verify(xlogMapper, times(1)).getXlogRevisionsByRevisionId(revisionId, transactionId);
    }

    @Test
    @DisplayName("getXlogRevisionByRevisionId - with null list - should return null")
    void getXlogRevisionByRevisionId_withNullList_shouldReturnNull() {
        // Arrange
        String revisionId = "REV-123";
        BigDecimal transactionId = new BigDecimal("67890");
        when(xlogMapper.getXlogRevisionsByRevisionId(revisionId, transactionId)).thenReturn(null);

        // Act
        XlogRevision result = xlogDao.getXlogRevisionByRevisionId(revisionId, transactionId);

        // Assert
        assertNull(result);
        verify(xlogMapper, times(1)).getXlogRevisionsByRevisionId(revisionId, transactionId);
    }

    // ==================== insertXlogRevision Tests ====================

    @Test
    @DisplayName("insertXlogRevision - with valid revision - should insert successfully")
    void insertXlogRevision_withValidRevision_shouldInsertSuccessfully() {
        // Arrange
        XlogRevision revision = new XlogRevision();
        revision.setXlogRevisionId(new BigDecimal("11111"));

        // Act
        xlogDao.insertXlogRevision(revision);

        // Assert
        verify(xlogMapper, times(1)).insertXlogRevision(revision);
    }

    // ==================== updateXlog Tests ====================

    @Test
    @DisplayName("updateXlog - with valid xlog - should update successfully")
    void updateXlog_withValidXlog_shouldUpdateSuccessfully() {
        // Arrange
        Xlog xlog = new Xlog();
        xlog.setId(new BigDecimal("12345"));

        // Act
        xlogDao.updateXlog(xlog);

        // Assert
        verify(xlogMapper, times(1)).updateXlog(xlog);
    }

    // ==================== insertXlog Tests ====================

    @Test
    @DisplayName("insertXlog - with valid xlog - should insert successfully")
    void insertXlog_withValidXlog_shouldInsertSuccessfully() {
        // Arrange
        Xlog xlog = new Xlog();
        xlog.setId(new BigDecimal("12345"));

        // Act
        xlogDao.insertXlog(xlog);

        // Assert
        verify(xlogMapper, times(1)).insertXlog(xlog);
    }

    // ==================== insertXlogAttribute Tests ====================

    @Test
    @DisplayName("insertXlogAttribute - with valid attribute - should insert successfully")
    void insertXlogAttribute_withValidAttribute_shouldInsertSuccessfully() {
        // Arrange
        XlogAttribute attribute = new XlogAttribute();

        // Act
        xlogDao.insertXlogAttribute(attribute);

        // Assert
        verify(xlogMapper, times(1)).insertXlogAttribute(attribute);
    }

    // ==================== updateXlogAttribute Tests ====================

    @Test
    @DisplayName("updateXlogAttribute - with valid attribute - should update successfully")
    void updateXlogAttribute_withValidAttribute_shouldUpdateSuccessfully() {
        // Arrange
        XlogAttribute attribute = new XlogAttribute();

        // Act
        xlogDao.updateXlogAttribute(attribute);

        // Assert
        verify(xlogMapper, times(1)).updateXlogAttribute(attribute);
    }

    // ==================== insertXlogEntity Tests ====================

    @Test
    @DisplayName("insertXlogEntity - with valid entity - should insert successfully")
    void insertXlogEntity_withValidEntity_shouldInsertSuccessfully() {
        // Arrange
        XlogEntity entity = new XlogEntity();

        // Act
        xlogDao.insertXlogEntity(entity);

        // Assert
        verify(xlogMapper, times(1)).insertXlogEntity(entity);
    }

    // ==================== insertXlogEvent Tests ====================

    @Test
    @DisplayName("insertXlogEvent - with valid event - should insert successfully")
    void insertXlogEvent_withValidEvent_shouldInsertSuccessfully() {
        // Arrange
        XlogEvent event = new XlogEvent();

        // Act
        xlogDao.insertXlogEvent(event);

        // Assert
        verify(xlogMapper, times(1)).insertXlogEvent(event);
    }

    // ==================== getXlogEventDetailListByEventId Tests ====================

    @Test
    @DisplayName("getXlogEventDetailListByEventId - with valid eventId - should return detail list")
    void getXlogEventDetailListByEventId_withValidEventId_shouldReturnDetailList() {
        // Arrange
        BigDecimal eventId = new BigDecimal("22222");
        List<XlogEventDetail> expectedDetails = new ArrayList<>();
        expectedDetails.add(new XlogEventDetail());
        when(xlogMapper.getXlogEventDetailListByEventId(eventId)).thenReturn(expectedDetails);

        // Act
        List<XlogEventDetail> result = xlogDao.getXlogEventDetailListByEventId(eventId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(xlogMapper, times(1)).getXlogEventDetailListByEventId(eventId);
    }

    // ==================== insertXlogEventDetail Tests ====================

    @Test
    @DisplayName("insertXlogEventDetail - with valid detail - should insert successfully")
    void insertXlogEventDetail_withValidDetail_shouldInsertSuccessfully() {
        // Arrange
        XlogEventDetail detail = new XlogEventDetail();

        // Act
        xlogDao.insertXlogEventDetail(detail);

        // Assert
        verify(xlogMapper, times(1)).insertXlogEventDetail(detail);
    }

    // ==================== getXlogEventAttributeListByEventId Tests ====================

    @Test
    @DisplayName("getXlogEventAttributeListByEventId - with valid eventId - should return attribute list")
    void getXlogEventAttributeListByEventId_withValidEventId_shouldReturnAttributeList() {
        // Arrange
        BigDecimal eventId = new BigDecimal("22222");
        List<XlogEventAttribute> expectedAttributes = new ArrayList<>();
        expectedAttributes.add(new XlogEventAttribute());
        expectedAttributes.add(new XlogEventAttribute());
        when(xlogMapper.getXlogEventAttributeListByEventId(eventId)).thenReturn(expectedAttributes);

        // Act
        List<XlogEventAttribute> result = xlogDao.getXlogEventAttributeListByEventId(eventId);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(xlogMapper, times(1)).getXlogEventAttributeListByEventId(eventId);
    }

    // ==================== insertXlogEventAttribute Tests ====================

    @Test
    @DisplayName("insertXlogEventAttribute - with valid attribute - should insert successfully")
    void insertXlogEventAttribute_withValidAttribute_shouldInsertSuccessfully() {
        // Arrange
        XlogEventAttribute attribute = new XlogEventAttribute();

        // Act
        xlogDao.insertXlogEventAttribute(attribute);

        // Assert
        verify(xlogMapper, times(1)).insertXlogEventAttribute(attribute);
    }

    // ==================== getXlogEventArchiveListByEventId Tests ====================

    @Test
    @DisplayName("getXlogEventArchiveListByEventId - with valid eventId - should return archive list")
    void getXlogEventArchiveListByEventId_withValidEventId_shouldReturnArchiveList() {
        // Arrange
        BigDecimal eventId = new BigDecimal("22222");
        List<XlogEventArchive> expectedArchives = new ArrayList<>();
        expectedArchives.add(new XlogEventArchive());
        when(xlogMapper.getXlogEventArchiveListByEventId(eventId)).thenReturn(expectedArchives);

        // Act
        List<XlogEventArchive> result = xlogDao.getXlogEventArchiveListByEventId(eventId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(xlogMapper, times(1)).getXlogEventArchiveListByEventId(eventId);
    }

    // ==================== insertXlogEventArchive Tests ====================

    @Test
    @DisplayName("insertXlogEventArchive - with valid archive - should insert successfully")
    void insertXlogEventArchive_withValidArchive_shouldInsertSuccessfully() {
        // Arrange
        XlogEventArchive archive = new XlogEventArchive();

        // Act
        xlogDao.insertXlogEventArchive(archive);

        // Assert
        verify(xlogMapper, times(1)).insertXlogEventArchive(archive);
    }
}
