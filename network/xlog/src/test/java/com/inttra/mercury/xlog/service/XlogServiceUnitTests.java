package com.inttra.mercury.xlog.service;

import com.inttra.mercury.xlog.model.Xlog;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.model.XlogEvent;
import com.inttra.mercury.xlog.model.XlogRevision;
import com.inttra.mercury.xlog.model.XlogStatus;
import com.inttra.mercury.xlog.model.XlogTransaction;
import com.inttra.mercury.xlog.persistence.XlogDao;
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
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("XlogService - Unit Tests")
class XlogServiceUnitTests {

    @Mock
    private XlogDao xlogDao;

    private XlogService xlogService;

    @BeforeEach
    void setUp() {
        xlogService = new XlogService(xlogDao);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - with valid dao - should initialize successfully")
    void constructor_withValidDao_shouldInitializeSuccessfully() {
        // Act
        XlogService service = new XlogService(xlogDao);

        // Assert
        assertNotNull(service);
    }

    @Test
    @DisplayName("Constructor - with null dao - should not throw")
    void constructor_withNullDao_shouldNotThrow() {
        // Act & Assert
        XlogService service = new XlogService(null);
        assertNotNull(service);
    }

    // ==================== getXlogDetail Tests ====================

    @Test
    @DisplayName("getXlogDetail - with valid xlogId - should return complete detail")
    void getXlogDetail_withValidXlogId_shouldReturnCompleteDetail() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        BigDecimal transactionId = new BigDecimal("100");
        BigDecimal revisionId = new BigDecimal("200");

        Xlog xlog = createXlog(xlogId, transactionId, revisionId);
        XlogTransaction transaction = createXlogTransaction();
        XlogRevision revision = createXlogRevision();

        when(xlogDao.getXlog(xlogId)).thenReturn(xlog);
        when(xlogDao.getXlogEntityListByXlogId(xlogId)).thenReturn(Collections.emptyList());
        when(xlogDao.getXlogAttributelistByXlogId(xlogId)).thenReturn(Collections.emptyList());
        when(xlogDao.getXlogEventListByXlogId(xlogId)).thenReturn(Collections.emptyList());
        when(xlogDao.getXlogTransactionByTransactionId(transactionId)).thenReturn(transaction);
        when(xlogDao.getXlogRevisionByRevisionId(revisionId)).thenReturn(revision);

        // Act
        XlogDetail result = xlogService.getXlogDetail(xlogId);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getXlog());
        assertEquals(xlogId, result.getXlog().getId());
        assertNotNull(result.getXlogTransaction());
        assertNotNull(result.getXlogRevision());
        assertNotNull(result.getXlogStatus());
    }

    @Test
    @DisplayName("getXlogDetail - with null xlogId - should return null")
    void getXlogDetail_withNullXlogId_shouldReturnNull() {
        // Arrange
        when(xlogDao.getXlog(null)).thenReturn(null);

        // Act
        XlogDetail result = xlogService.getXlogDetail(null);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("getXlogDetail - with non-existent xlogId - should return null")
    void getXlogDetail_withNonExistentXlogId_shouldReturnNull() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("99999");
        when(xlogDao.getXlog(xlogId)).thenReturn(null);

        // Act
        XlogDetail result = xlogService.getXlogDetail(xlogId);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("getXlogDetail - with xlog having null transaction id - should not fetch transaction")
    void getXlogDetail_withXlogHavingNullTransactionId_shouldNotFetchTransaction() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        Xlog xlog = createXlog(xlogId, null, null);

        when(xlogDao.getXlog(xlogId)).thenReturn(xlog);
        when(xlogDao.getXlogEntityListByXlogId(xlogId)).thenReturn(Collections.emptyList());
        when(xlogDao.getXlogAttributelistByXlogId(xlogId)).thenReturn(Collections.emptyList());
        when(xlogDao.getXlogEventListByXlogId(xlogId)).thenReturn(Collections.emptyList());

        // Act
        XlogDetail result = xlogService.getXlogDetail(xlogId);

        // Assert
        assertNotNull(result);
        assertNull(result.getXlogTransaction());
        assertNull(result.getXlogRevision());
    }

    @Test
    @DisplayName("getXlogDetail - with events - should fetch event details")
    void getXlogDetail_withEvents_shouldFetchEventDetails() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        BigDecimal eventId = new BigDecimal("500");

        Xlog xlog = createXlog(xlogId, null, null);
        XlogEvent event = XlogEvent.builder()
                .xlogEventId(eventId)
                .xlogId(xlogId)
                .logDate(new Date())
                .eventTypeId(1)
                .eventStatusId(1)
                .detailCount(0)
                .startDate(new Date())
                .endDate(new Date())
                .build();

        when(xlogDao.getXlog(xlogId)).thenReturn(xlog);
        when(xlogDao.getXlogEntityListByXlogId(xlogId)).thenReturn(Collections.emptyList());
        when(xlogDao.getXlogAttributelistByXlogId(xlogId)).thenReturn(Collections.emptyList());
        when(xlogDao.getXlogEventListByXlogId(xlogId)).thenReturn(Collections.singletonList(event));
        when(xlogDao.getXlogEventDetailListByEventId(eventId)).thenReturn(Collections.emptyList());
        when(xlogDao.getXlogEventAttributeListByEventId(eventId)).thenReturn(Collections.emptyList());
        when(xlogDao.getXlogEventArchiveListByEventId(eventId)).thenReturn(Collections.emptyList());

        // Act
        XlogDetail result = xlogService.getXlogDetail(xlogId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getXlogEventList().size());
    }

    // ==================== createXLOG Tests ====================

    @Test
    @DisplayName("createXLOG - with valid xlog detail - should create and return xlog id")
    void createXLOG_withValidXlogDetail_shouldCreateAndReturnXlogId() {
        // Arrange
        BigDecimal expectedXlogId = new BigDecimal("12345");
        BigDecimal transactionId = new BigDecimal("100");
        BigDecimal revisionId = new BigDecimal("200");

        XlogDetail xlogDetail = createValidXlogDetail();
        xlogDetail.getXlog().setServiceId(1);
        xlogDetail.getXlogTransaction().setTransactionId("TXN-123");
        xlogDetail.getXlogRevision().setRevisionId("REV-123");

        XlogTransaction createdTransaction = XlogTransaction.builder()
                .xlogTransactionId(transactionId)
                .transactionId("TXN-123")
                .serviceId(1)
                .createdDate(new Date())
                .build();

        XlogRevision createdRevision = XlogRevision.builder()
                .xlogRevisionId(revisionId)
                .revisionId("REV-123")
                .xlogTransactionId(transactionId)
                .createdDate(new Date())
                .build();

        // First call returns null (not exists), second call returns created object
        when(xlogDao.getXlogTransactionByTransactionId(eq("TXN-123"), eq(1)))
                .thenReturn(null)
                .thenReturn(createdTransaction);
        when(xlogDao.getXlogTransactionSequenceFromDB()).thenReturn(transactionId);

        when(xlogDao.getXlogRevisionByRevisionId(eq("REV-123"), any(BigDecimal.class)))
                .thenReturn(null)
                .thenReturn(createdRevision);
        when(xlogDao.getXlogRevisionSequenceFromDB()).thenReturn(revisionId);

        when(xlogDao.getXlogSequenceFromDB()).thenReturn(expectedXlogId);
        when(xlogDao.getXlogAttributeSequenceFromDB()).thenReturn(new BigDecimal("300"));
        when(xlogDao.getXlogEntitySequenceFromDB()).thenReturn(new BigDecimal("400"));
        when(xlogDao.getXlogEventSequenceFromDB()).thenReturn(new BigDecimal("500"));
        when(xlogDao.getXlogEventDetailSequenceFromDB()).thenReturn(new BigDecimal("600"));
        when(xlogDao.getXlogEventAttributeSequenceFromDB()).thenReturn(new BigDecimal("700"));
        when(xlogDao.getXlogEventArchiveSequenceFromDB()).thenReturn(new BigDecimal("800"));

        // Act
        BigDecimal result = xlogService.createXLOG(xlogDetail);

        // Assert
        assertNotNull(result);
        assertEquals(expectedXlogId, result);
        verify(xlogDao, times(1)).insertXlog(any(Xlog.class));
    }

    @Test
    @DisplayName("createXLOG - with null xlog detail - should handle gracefully")
    void createXLOG_withNullXlogDetail_shouldHandleGracefully() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            xlogService.createXLOG(null);
        });
    }

    @Test
    @DisplayName("createXLOG - with existing transaction - should reuse transaction id")
    void createXLOG_withExistingTransaction_shouldReuseTransactionId() {
        // Arrange
        BigDecimal expectedXlogId = new BigDecimal("12345");
        BigDecimal existingTransactionId = new BigDecimal("999");
        BigDecimal revisionId = new BigDecimal("200");

        XlogDetail xlogDetail = createValidXlogDetail();
        xlogDetail.getXlog().setServiceId(1);
        xlogDetail.getXlogTransaction().setTransactionId("TXN-EXISTING");
        xlogDetail.getXlogRevision().setRevisionId("REV-123");

        XlogTransaction existingTransaction = XlogTransaction.builder()
                .xlogTransactionId(existingTransactionId)
                .transactionId("TXN-EXISTING")
                .serviceId(1)
                .createdDate(new Date())
                .build();

        XlogRevision createdRevision = XlogRevision.builder()
                .xlogRevisionId(revisionId)
                .revisionId("REV-123")
                .xlogTransactionId(existingTransactionId)
                .createdDate(new Date())
                .build();

        when(xlogDao.getXlogTransactionByTransactionId(eq("TXN-EXISTING"), eq(1))).thenReturn(existingTransaction);
        when(xlogDao.getXlogRevisionByRevisionId(eq("REV-123"), eq(existingTransactionId)))
                .thenReturn(null)
                .thenReturn(createdRevision);
        when(xlogDao.getXlogRevisionSequenceFromDB()).thenReturn(revisionId);
        when(xlogDao.getXlogSequenceFromDB()).thenReturn(expectedXlogId);
        when(xlogDao.getXlogAttributeSequenceFromDB()).thenReturn(new BigDecimal("300"));
        when(xlogDao.getXlogEntitySequenceFromDB()).thenReturn(new BigDecimal("400"));

        // Act
        BigDecimal result = xlogService.createXLOG(xlogDetail);

        // Assert
        assertNotNull(result);
        verify(xlogDao, never()).insertXlogTransaction(any(XlogTransaction.class));
    }

    // ==================== updateXLOG Tests ====================

    @Test
    @DisplayName("updateXLOG - with valid xlog detail - should update successfully")
    void updateXLOG_withValidXlogDetail_shouldUpdateSuccessfully() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        BigDecimal transactionId = new BigDecimal("100");
        BigDecimal revisionId = new BigDecimal("200");

        XlogDetail xlogDetail = createValidXlogDetail();
        xlogDetail.getXlog().setId(xlogId);
        xlogDetail.getXlog().setTransactionId(transactionId);
        xlogDetail.getXlog().setRevisionId(revisionId);
        xlogDetail.getXlogTransaction().setTransactionId("TXN-123");
        xlogDetail.getXlogRevision().setRevisionId("REV-123");

        XlogTransaction existingTransaction = createXlogTransaction();
        XlogRevision existingRevision = createXlogRevision();

        when(xlogDao.getXlogTransactionByTransactionId(anyString(), anyInt())).thenReturn(existingTransaction);
        when(xlogDao.getXlogRevisionByRevisionId(anyString(), any(BigDecimal.class))).thenReturn(existingRevision);
        when(xlogDao.getXlogAttributeSequenceFromDB()).thenReturn(new BigDecimal("300"));
        when(xlogDao.getXlogEntitySequenceFromDB()).thenReturn(new BigDecimal("400"));
        when(xlogDao.getXlogEventSequenceFromDB()).thenReturn(new BigDecimal("500"));
        when(xlogDao.getXlogEventDetailSequenceFromDB()).thenReturn(new BigDecimal("600"));
        when(xlogDao.getXlogEventAttributeSequenceFromDB()).thenReturn(new BigDecimal("700"));
        when(xlogDao.getXlogEventArchiveSequenceFromDB()).thenReturn(new BigDecimal("800"));

        // Act
        xlogService.updateXLOG(xlogDetail);

        // Assert
        verify(xlogDao, times(1)).updateXlog(any(Xlog.class));
    }

    @Test
    @DisplayName("updateXLOG - with null xlog detail - should handle gracefully")
    void updateXLOG_withNullXlogDetail_shouldHandleGracefully() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            xlogService.updateXLOG(null);
        });
    }

    @Test
    @DisplayName("createXLOG - with attributes and entities - should insert them")
    void createXLOG_withAttributesAndEntities_shouldInsertThem() {
        // Arrange
        BigDecimal expectedXlogId = new BigDecimal("12345");
        BigDecimal transactionId = new BigDecimal("100");
        BigDecimal revisionId = new BigDecimal("200");

        XlogDetail xlogDetail = createValidXlogDetail();
        xlogDetail.getXlog().setServiceId(1);
        xlogDetail.getXlogTransaction().setTransactionId("TXN-123");
        xlogDetail.getXlogRevision().setRevisionId("REV-123");

        // Add attributes
        xlogDetail.getXlogAttributeList().add(createXlogAttribute());

        // Add entities
        xlogDetail.getXlogEntityList().add(createXlogEntity());

        XlogTransaction createdTransaction = XlogTransaction.builder()
                .xlogTransactionId(transactionId)
                .transactionId("TXN-123")
                .serviceId(1)
                .createdDate(new Date())
                .build();

        XlogRevision createdRevision = XlogRevision.builder()
                .xlogRevisionId(revisionId)
                .revisionId("REV-123")
                .xlogTransactionId(transactionId)
                .createdDate(new Date())
                .build();

        when(xlogDao.getXlogTransactionByTransactionId(eq("TXN-123"), eq(1)))
                .thenReturn(null)
                .thenReturn(createdTransaction);
        when(xlogDao.getXlogTransactionSequenceFromDB()).thenReturn(transactionId);
        when(xlogDao.getXlogRevisionByRevisionId(eq("REV-123"), any(BigDecimal.class)))
                .thenReturn(null)
                .thenReturn(createdRevision);
        when(xlogDao.getXlogRevisionSequenceFromDB()).thenReturn(revisionId);
        when(xlogDao.getXlogSequenceFromDB()).thenReturn(expectedXlogId);
        when(xlogDao.getXlogAttributeSequenceFromDB()).thenReturn(new BigDecimal("300"));
        when(xlogDao.getXlogEntitySequenceFromDB()).thenReturn(new BigDecimal("400"));
        when(xlogDao.getXlogEventSequenceFromDB()).thenReturn(new BigDecimal("500"));
        when(xlogDao.getXlogEventDetailSequenceFromDB()).thenReturn(new BigDecimal("600"));
        when(xlogDao.getXlogEventAttributeSequenceFromDB()).thenReturn(new BigDecimal("700"));
        when(xlogDao.getXlogEventArchiveSequenceFromDB()).thenReturn(new BigDecimal("800"));

        // Act
        BigDecimal result = xlogService.createXLOG(xlogDetail);

        // Assert
        assertNotNull(result);
        verify(xlogDao, times(1)).insertXlogAttribute(any());
        verify(xlogDao, times(1)).insertXlogEntity(any());
    }

    @Test
    @DisplayName("createXLOG - with events including details attributes and archives - should insert them")
    void createXLOG_withEventsIncludingDetailsAttributesAndArchives_shouldInsertThem() {
        // Arrange
        BigDecimal expectedXlogId = new BigDecimal("12345");
        BigDecimal transactionId = new BigDecimal("100");
        BigDecimal revisionId = new BigDecimal("200");

        XlogDetail xlogDetail = createValidXlogDetail();
        xlogDetail.getXlog().setServiceId(1);
        xlogDetail.getXlogTransaction().setTransactionId("TXN-123");
        xlogDetail.getXlogRevision().setRevisionId("REV-123");

        // Add event with details, attributes, and archives
        XlogEvent event = createXlogEvent();
        xlogDetail.getXlogEventList().add(event);

        XlogTransaction createdTransaction = XlogTransaction.builder()
                .xlogTransactionId(transactionId)
                .transactionId("TXN-123")
                .serviceId(1)
                .createdDate(new Date())
                .build();

        XlogRevision createdRevision = XlogRevision.builder()
                .xlogRevisionId(revisionId)
                .revisionId("REV-123")
                .xlogTransactionId(transactionId)
                .createdDate(new Date())
                .build();

        when(xlogDao.getXlogTransactionByTransactionId(eq("TXN-123"), eq(1)))
                .thenReturn(null)
                .thenReturn(createdTransaction);
        when(xlogDao.getXlogTransactionSequenceFromDB()).thenReturn(transactionId);
        when(xlogDao.getXlogRevisionByRevisionId(eq("REV-123"), any(BigDecimal.class)))
                .thenReturn(null)
                .thenReturn(createdRevision);
        when(xlogDao.getXlogRevisionSequenceFromDB()).thenReturn(revisionId);
        when(xlogDao.getXlogSequenceFromDB()).thenReturn(expectedXlogId);
        when(xlogDao.getXlogAttributeSequenceFromDB()).thenReturn(new BigDecimal("300"));
        when(xlogDao.getXlogEntitySequenceFromDB()).thenReturn(new BigDecimal("400"));
        when(xlogDao.getXlogEventSequenceFromDB()).thenReturn(new BigDecimal("500"));
        when(xlogDao.getXlogEventDetailSequenceFromDB()).thenReturn(new BigDecimal("600"));
        when(xlogDao.getXlogEventAttributeSequenceFromDB()).thenReturn(new BigDecimal("700"));
        when(xlogDao.getXlogEventArchiveSequenceFromDB()).thenReturn(new BigDecimal("800"));

        // Act
        BigDecimal result = xlogService.createXLOG(xlogDetail);

        // Assert
        assertNotNull(result);
        verify(xlogDao, times(1)).insertXlogEvent(any());
        verify(xlogDao, times(1)).insertXlogEventDetail(any());
        verify(xlogDao, times(1)).insertXlogEventAttribute(any());
        verify(xlogDao, times(1)).insertXlogEventArchive(any());
    }

    @Test
    @DisplayName("updateXLOG - with existing attribute - should update it")
    void updateXLOG_withExistingAttribute_shouldUpdateIt() {
        // Arrange
        BigDecimal xlogId = new BigDecimal("12345");
        BigDecimal transactionId = new BigDecimal("100");
        BigDecimal revisionId = new BigDecimal("200");

        XlogDetail xlogDetail = createValidXlogDetail();
        xlogDetail.getXlog().setId(xlogId);
        xlogDetail.getXlog().setTransactionId(transactionId);
        xlogDetail.getXlog().setRevisionId(revisionId);
        xlogDetail.getXlogTransaction().setTransactionId("TXN-123");
        xlogDetail.getXlogRevision().setRevisionId("REV-123");

        // Add existing attribute (with ID)
        xlogDetail.getXlogAttributeList().add(createXlogAttributeWithId(new BigDecimal("999")));

        XlogTransaction existingTransaction = createXlogTransaction();
        XlogRevision existingRevision = createXlogRevision();

        when(xlogDao.getXlogTransactionByTransactionId(anyString(), anyInt())).thenReturn(existingTransaction);
        when(xlogDao.getXlogRevisionByRevisionId(anyString(), any(BigDecimal.class))).thenReturn(existingRevision);
        when(xlogDao.getXlogAttributeSequenceFromDB()).thenReturn(new BigDecimal("300"));
        when(xlogDao.getXlogEntitySequenceFromDB()).thenReturn(new BigDecimal("400"));
        when(xlogDao.getXlogEventSequenceFromDB()).thenReturn(new BigDecimal("500"));
        when(xlogDao.getXlogEventDetailSequenceFromDB()).thenReturn(new BigDecimal("600"));
        when(xlogDao.getXlogEventAttributeSequenceFromDB()).thenReturn(new BigDecimal("700"));
        when(xlogDao.getXlogEventArchiveSequenceFromDB()).thenReturn(new BigDecimal("800"));

        // Act
        xlogService.updateXLOG(xlogDetail);

        // Assert
        verify(xlogDao, times(1)).updateXlogAttribute(any());
        verify(xlogDao, never()).insertXlogAttribute(any());
    }

    // ==================== fieldRestrictionCheck Tests ====================

    @Test
    @DisplayName("fieldRestrictionCheck - with oversized string fields - should truncate to max size")
    void fieldRestrictionCheck_withOversizedStringFields_shouldTruncateToMaxSize() {
        // Arrange
        String longName = "A".repeat(100);
        Xlog xlog = Xlog.builder()
                .id(new BigDecimal("1"))
                .logDate(new Date())
                .overallId(new BigDecimal("1"))
                .statusId(1)
                .typeId(1)
                .actorDirectionId(1)
                .actorId(1)
                .interfaceId(1)
                .transactionDirectionId(1)
                .serviceId(1)
                .customerCompanyName(longName)
                .carrierCompanyName(longName)
                .build();

        // Act
        xlogService.fieldRestrictionCheck(xlog);

        // Assert
        assertTrue(xlog.getCustomerCompanyName().length() <= 80);
        assertTrue(xlog.getCarrierCompanyName().length() <= 80);
    }

    @Test
    @DisplayName("fieldRestrictionCheck - with null object - should not throw")
    void fieldRestrictionCheck_withNullObject_shouldNotThrow() {
        // Act & Assert
        xlogService.fieldRestrictionCheck(null);
        // No exception should be thrown
    }

    @Test
    @DisplayName("fieldRestrictionCheck - with valid size fields - should not modify")
    void fieldRestrictionCheck_withValidSizeFields_shouldNotModify() {
        // Arrange
        String validName = "ValidName";
        Xlog xlog = Xlog.builder()
                .id(new BigDecimal("1"))
                .logDate(new Date())
                .overallId(new BigDecimal("1"))
                .statusId(1)
                .typeId(1)
                .actorDirectionId(1)
                .actorId(1)
                .interfaceId(1)
                .transactionDirectionId(1)
                .serviceId(1)
                .customerCompanyName(validName)
                .build();

        // Act
        xlogService.fieldRestrictionCheck(xlog);

        // Assert
        assertEquals(validName, xlog.getCustomerCompanyName());
    }

    // ==================== fieldValidations Tests ====================

    @Test
    @DisplayName("fieldValidations - with null required field - should throw exception")
    void fieldValidations_withNullRequiredField_shouldThrowException() {
        // Arrange
        Xlog xlog = Xlog.builder().build(); // Missing required @NotNull fields

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            xlogService.fieldValidations(xlog);
        });
    }

    @Test
    @DisplayName("fieldValidations - with null object - should not throw")
    void fieldValidations_withNullObject_shouldNotThrow() {
        // Act & Assert
        xlogService.fieldValidations(null);
        // No exception should be thrown
    }

    @Test
    @DisplayName("fieldValidations - with all required fields - should not throw")
    void fieldValidations_withAllRequiredFields_shouldNotThrow() {
        // Arrange
        Xlog xlog = createValidXlog();

        // Act & Assert
        xlogService.fieldValidations(xlog);
        // No exception should be thrown
    }

    // ==================== Helper Methods ====================

    private Xlog createValidXlog() {
        return Xlog.builder()
                .id(new BigDecimal("1"))
                .logDate(new Date())
                .overallId(new BigDecimal("1"))
                .statusId(1)
                .typeId(1)
                .actorDirectionId(1)
                .actorId(1)
                .interfaceId(1)
                .transactionDirectionId(1)
                .serviceId(1)
                .build();
    }

    private Xlog createXlog(BigDecimal xlogId, BigDecimal transactionId, BigDecimal revisionId) {
        return Xlog.builder()
                .id(xlogId)
                .logDate(new Date())
                .overallId(new BigDecimal("1"))
                .transactionId(transactionId)
                .revisionId(revisionId)
                .statusId(1)
                .typeId(1)
                .actorDirectionId(1)
                .actorId(1)
                .interfaceId(1)
                .transactionDirectionId(1)
                .serviceId(1)
                .build();
    }

    private XlogTransaction createXlogTransaction() {
        return XlogTransaction.builder()
                .xlogTransactionId(new BigDecimal("100"))
                .transactionId("TXN-123")
                .serviceId(1)
                .createdDate(new Date())
                .build();
    }

    private XlogRevision createXlogRevision() {
        return XlogRevision.builder()
                .xlogRevisionId(new BigDecimal("200"))
                .revisionId("REV-123")
                .xlogTransactionId(new BigDecimal("100"))
                .createdDate(new Date())
                .build();
    }

    private XlogDetail createValidXlogDetail() {
        Xlog xlog = createValidXlog();
        XlogTransaction transaction = createXlogTransaction();
        XlogRevision revision = createXlogRevision();

        XlogDetail detail = XlogDetail.builder()
                .xlog(xlog)
                .xlogTransaction(transaction)
                .xlogRevision(revision)
                .xlogStatus(XlogStatus.Success)
                .xlogAttributeList(new ArrayList<>())
                .xlogEntityList(new ArrayList<>())
                .xlogEventList(new ArrayList<>())
                .build();

        return detail;
    }

    private com.inttra.mercury.xlog.model.XlogAttribute createXlogAttribute() {
        com.inttra.mercury.xlog.model.XlogAttribute attribute = new com.inttra.mercury.xlog.model.XlogAttribute();
        attribute.setLogDate(new Date());
        attribute.setAttributeTypeId(1);
        attribute.setAttributeValue("testValue");
        return attribute;
    }

    private com.inttra.mercury.xlog.model.XlogAttribute createXlogAttributeWithId(BigDecimal id) {
        com.inttra.mercury.xlog.model.XlogAttribute attribute = new com.inttra.mercury.xlog.model.XlogAttribute();
        attribute.setAttributeId(id);
        attribute.setLogDate(new Date());
        attribute.setXlogId(new BigDecimal("12345"));
        attribute.setAttributeTypeId(1);
        attribute.setAttributeValue("testValue");
        return attribute;
    }

    private com.inttra.mercury.xlog.model.XlogEntity createXlogEntity() {
        com.inttra.mercury.xlog.model.XlogEntity entity = new com.inttra.mercury.xlog.model.XlogEntity();
        entity.setLogDate(new Date());
        entity.setEntityId(123);
        entity.setEntityTypeId(1);
        return entity;
    }

    private XlogEvent createXlogEvent() {
        XlogEvent event = XlogEvent.builder()
                .eventTypeId(1)
                .eventStatusId(1)
                .logDate(new Date())
                .startDate(new Date())
                .endDate(new Date())
                .detailCount(0)
                .build();

        // Add details, attributes, and archives
        event.setXlogEventDetailList(Collections.singletonList(createXlogEventDetail()));
        event.setXlogEventAttributeList(Collections.singletonList(createXlogEventAttribute()));
        event.setXlogEventArchiveList(Collections.singletonList(createXlogEventArchive()));

        return event;
    }

    private com.inttra.mercury.xlog.model.XlogEventDetail createXlogEventDetail() {
        return com.inttra.mercury.xlog.model.XlogEventDetail.builder()
                .xlogDate(new Date())
                .xlogCodeId(new BigDecimal("1"))
                .comments("Test Detail")
                .build();
    }

    private com.inttra.mercury.xlog.model.XlogEventAttribute createXlogEventAttribute() {
        return com.inttra.mercury.xlog.model.XlogEventAttribute.builder()
                .xlogDate(new Date())
                .xlogEventAttributeTypeId(1)
                .value("eventValue")
                .build();
    }

    private com.inttra.mercury.xlog.model.XlogEventArchive createXlogEventArchive() {
        return com.inttra.mercury.xlog.model.XlogEventArchive.builder()
                .xlogDate(new Date())
                .xlogEventArchiveTypeId(1)
                .archiveId(new BigDecimal("1"))
                .archiveSize(100)
                .build();
    }
}
