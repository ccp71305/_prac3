package com.inttra.mercury.blfeed.listener;

import com.inttra.mercury.blfeed.dao.BLDynamoDao;
import com.inttra.mercury.blfeed.model.BLContract;
import com.inttra.mercury.blfeed.model.BLVersion;
import com.inttra.mercury.blfeed.model.Reference;
import com.inttra.mercury.blfeed.model.TransactionParty;
import com.inttra.mercury.blfeed.model.types.CompanyPartyType;
import com.inttra.mercury.blfeed.model.types.ReferenceType;
import com.inttra.mercury.blfeed.model.types.State;
import com.inttra.mercury.blfeed.service.BLFeedService;
import com.inttra.mercury.common.exception.EException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class BLFeedTaskTest {

    @Mock
    private BLFeedService mockBLFeedService;

    @Mock
    private BLDynamoDao mockBLDynamoDao;

    private BLFeedTask blFeedTask;

    private AutoCloseable closeable;

    @BeforeEach
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        blFeedTask = new BLFeedTask(mockBLFeedService, mockBLDynamoDao);
    }

    @org.junit.jupiter.api.AfterEach
    public void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    public void testConstructor_Success() {
        // Act
        BLFeedTask task = new BLFeedTask(mockBLFeedService, mockBLDynamoDao);

        // Assert
        assertNotNull(task);
    }

    @Test
    public void testProcessMessage_WithAdvanceNotificationDraft_Success() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        verify(mockBLFeedService).getBLDetails(message);
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertNotNull(savedVersion);
        assertEquals("INTTRA123", savedVersion.getBlInttraReferenceNumber());
        assertNotNull(savedVersion.getId());
        assertNotNull(savedVersion.getSequenceNumber());
        assertTrue(savedVersion.getSequenceNumber().contains(State.AdvanceNotificationDraft.toString()));
    }

    @Test
    public void testProcessMessage_WithNonDraftState_ExistingVersions() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft_1);

        BLVersion existingVersion = new BLVersion();
        existingVersion.setId("existing-id-123");
        List<BLVersion> existingVersions = Arrays.asList(existingVersion);

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLFeedService.findByInttraReferenceNumber("INTTRA123")).thenReturn(existingVersions);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        verify(mockBLFeedService).findByInttraReferenceNumber("INTTRA123");
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertEquals("existing-id-123", savedVersion.getId());
    }

    @Test
    public void testProcessMessage_WithNonDraftState_NoExistingVersions() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft_1);

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLFeedService.findByInttraReferenceNumber("INTTRA123")).thenReturn(Collections.emptyList());
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        verify(mockBLFeedService).findByInttraReferenceNumber("INTTRA123");
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertNotNull(savedVersion.getId());
        // Should generate a new UUID since no existing versions found
    }

    @Test
    public void testProcessMessage_WithReferences_BLNumber() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        Reference blReference = new Reference();
        blReference.setReferenceType(ReferenceType.BillOfLadingNumber);
        blReference.setReferenceValue("BL-NUM-001");
        mockContract.setReferences(Arrays.asList(blReference));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertEquals("BL-NUM-001", savedVersion.getBlNumber());
    }

    @Test
    public void testProcessMessage_WithReferences_BookingNumber() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        Reference bookingReference = new Reference();
        bookingReference.setReferenceType(ReferenceType.BookingNumber);
        bookingReference.setReferenceValue("BOOK-001");
        mockContract.setReferences(Arrays.asList(bookingReference));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertEquals("BOOK-001", savedVersion.getBookingNumber());
    }

    @Test
    public void testProcessMessage_WithReferences_BothTypes() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        Reference blReference = new Reference();
        blReference.setReferenceType(ReferenceType.BillOfLadingNumber);
        blReference.setReferenceValue("BL-NUM-001");

        Reference bookingReference = new Reference();
        bookingReference.setReferenceType(ReferenceType.BookingNumber);
        bookingReference.setReferenceValue("BOOK-001");

        mockContract.setReferences(Arrays.asList(blReference, bookingReference));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertEquals("BL-NUM-001", savedVersion.getBlNumber());
        assertEquals("BOOK-001", savedVersion.getBookingNumber());
    }

    @Test
    public void testProcessMessage_WithReferences_OtherTypes() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        Reference otherReference = new Reference();
        otherReference.setReferenceType(ReferenceType.PurchaseOrderNumber);
        otherReference.setReferenceValue("PO-001");
        mockContract.setReferences(Arrays.asList(otherReference));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertNull(savedVersion.getBlNumber());
        assertNull(savedVersion.getBookingNumber());
    }

    @Test
    public void testProcessMessage_WithParties_Carrier() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        TransactionParty carrier = new TransactionParty();
        carrier.setPartyRole(CompanyPartyType.Carrier);
        carrier.setPartyINTTRACompanyId("CARR123");
        mockContract.setParties(Arrays.asList(carrier));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertEquals("CARR123", savedVersion.getCarrierId());
    }

    @Test
    public void testProcessMessage_WithParties_Requestor() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        TransactionParty requestor = new TransactionParty();
        requestor.setPartyRole(CompanyPartyType.Requestor);
        requestor.setPartyINTTRACompanyId("REQ123");
        mockContract.setParties(Arrays.asList(requestor));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertEquals("REQ123", savedVersion.getRequestorId());
    }

    @Test
    public void testProcessMessage_WithParties_Shipper() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        TransactionParty shipper = new TransactionParty();
        shipper.setPartyRole(CompanyPartyType.Shipper);
        shipper.setPartyINTTRACompanyId("SHIP123");
        mockContract.setParties(Arrays.asList(shipper));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertEquals("SHIP123", savedVersion.getShipperId());
    }

    @Test
    public void testProcessMessage_WithParties_AllThreeTypes() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        TransactionParty carrier = new TransactionParty();
        carrier.setPartyRole(CompanyPartyType.Carrier);
        carrier.setPartyINTTRACompanyId("CARR123");

        TransactionParty requestor = new TransactionParty();
        requestor.setPartyRole(CompanyPartyType.Requestor);
        requestor.setPartyINTTRACompanyId("REQ123");

        TransactionParty shipper = new TransactionParty();
        shipper.setPartyRole(CompanyPartyType.Shipper);
        shipper.setPartyINTTRACompanyId("SHIP123");

        mockContract.setParties(Arrays.asList(carrier, requestor, shipper));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertEquals("CARR123", savedVersion.getCarrierId());
        assertEquals("REQ123", savedVersion.getRequestorId());
        assertEquals("SHIP123", savedVersion.getShipperId());
    }

    @Test
    public void testProcessMessage_WithParties_OtherTypes() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        TransactionParty consignee = new TransactionParty();
        consignee.setPartyRole(CompanyPartyType.Consignee);
        consignee.setPartyINTTRACompanyId("CONS123");
        mockContract.setParties(Arrays.asList(consignee));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertNull(savedVersion.getCarrierId());
        assertNull(savedVersion.getRequestorId());
        assertNull(savedVersion.getShipperId());
    }

    @Test
    public void testProcessMessage_WithEmptyReferences() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);
        mockContract.setReferences(Collections.emptyList());

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertNull(savedVersion.getBlNumber());
        assertNull(savedVersion.getBookingNumber());
    }

    @Test
    public void testProcessMessage_WithEmptyParties() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);
        mockContract.setParties(Collections.emptyList());

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertNull(savedVersion.getCarrierId());
        assertNull(savedVersion.getRequestorId());
        assertNull(savedVersion.getShipperId());
    }

    @Test
    public void testProcessMessage_VerifiesExpiresOnCalculation() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertNotNull(savedVersion.getExpiresOn());
        // Verify it's approximately 400 days in the future
        long diffInMillis = savedVersion.getExpiresOn().getTime() - new Date().getTime();
        long diffInDays = diffInMillis / (1000 * 60 * 60 * 24);
        assertTrue(diffInDays >= 399 && diffInDays <= 401, "ExpiresOn should be approximately 400 days in the future");
    }

    @Test
    public void testProcessMessage_VerifiesMessageSerialization() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        assertNotNull(savedVersion.getMessage());
        assertTrue(savedVersion.getMessage().contains("INTTRA123"));
    }

    @Test
    public void testProcessMessage_WithException_ThrowsEException() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();

        when(mockBLFeedService.getBLDetails(message)).thenThrow(new RuntimeException("Test exception"));

        // Act & Assert
        assertThrows(EException.class, () -> blFeedTask.processMessage(message, jmsParamMap));

        // Verify no save was attempted
        verify(mockBLDynamoDao, never()).save(any(BLVersion.class));
    }

    @Test
    public void testProcessMessage_WithServiceException_ThrowsEException() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();

        when(mockBLFeedService.getBLDetails(message)).thenThrow(new IllegalArgumentException("Invalid BL"));

        // Act & Assert
        EException exception = assertThrows(EException.class, () -> blFeedTask.processMessage(message, jmsParamMap));
        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
    }

    @Test
    public void testProcessMessage_WithDaoException_ThrowsEException() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        doThrow(new RuntimeException("Save failed")).when(mockBLDynamoDao).save(any(BLVersion.class));

        // Act & Assert
        assertThrows(EException.class, () -> blFeedTask.processMessage(message, jmsParamMap));
    }

    @Test
    public void testProcessMessage_WithNullJmsParamMap() throws Exception {
        // Arrange
        String message = "BL12345";
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, null);

        // Assert
        verify(mockBLDynamoDao).save(any(BLVersion.class));
    }

    @Test
    public void testProcessMessage_DifferentStates() throws Exception {
        // Test various state scenarios
        for (State state : new State[]{State.AdvanceNotificationDraft, State.AdvanceNotificationDraft_1, State.FinalTransmission}) {
            // Arrange
            String message = "BL" + state.ordinal();
            HashMap<String, Object> jmsParamMap = new HashMap<>();
            BLContract mockContract = createMockBLContract(state);

            if (state != State.AdvanceNotificationDraft) {
                when(mockBLFeedService.findByInttraReferenceNumber("INTTRA123")).thenReturn(Collections.emptyList());
            }
            when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
            when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            blFeedTask.processMessage(message, jmsParamMap);

            // Assert
            ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
            verify(mockBLDynamoDao, atLeastOnce()).save(captor.capture());

            BLVersion savedVersion = captor.getValue();
            assertTrue(savedVersion.getSequenceNumber().contains(state.toString()));
        }
    }

    @Test
    public void testProcessMessage_WithMultipleReferencesOfSameType() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        Reference blRef1 = new Reference();
        blRef1.setReferenceType(ReferenceType.BillOfLadingNumber);
        blRef1.setReferenceValue("BL-001");

        Reference blRef2 = new Reference();
        blRef2.setReferenceType(ReferenceType.BillOfLadingNumber);
        blRef2.setReferenceValue("BL-002");

        mockContract.setReferences(Arrays.asList(blRef1, blRef2));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        // Last one should win
        assertEquals("BL-002", savedVersion.getBlNumber());
    }

    @Test
    public void testProcessMessage_WithMultiplePartiesOfSameType() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        TransactionParty carrier1 = new TransactionParty();
        carrier1.setPartyRole(CompanyPartyType.Carrier);
        carrier1.setPartyINTTRACompanyId("CARR001");

        TransactionParty carrier2 = new TransactionParty();
        carrier2.setPartyRole(CompanyPartyType.Carrier);
        carrier2.setPartyINTTRACompanyId("CARR002");

        mockContract.setParties(Arrays.asList(carrier1, carrier2));

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        // Last one should win
        assertEquals("CARR002", savedVersion.getCarrierId());
    }

    @Test
    public void testProcessMessage_VerifiesSequenceNumber() throws Exception {
        // Arrange
        String message = "BL12345";
        HashMap<String, Object> jmsParamMap = new HashMap<>();
        BLContract mockContract = createMockBLContract(State.AdvanceNotificationDraft);

        when(mockBLFeedService.getBLDetails(message)).thenReturn(mockContract);
        when(mockBLDynamoDao.save(any(BLVersion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        blFeedTask.processMessage(message, jmsParamMap);

        // Assert
        ArgumentCaptor<BLVersion> captor = ArgumentCaptor.forClass(BLVersion.class);
        verify(mockBLDynamoDao).save(captor.capture());

        BLVersion savedVersion = captor.getValue();
        // BLVersion constructor should set sequence number
        assertNotNull(savedVersion.getSequenceNumber());
    }

    // Helper methods

    private BLContract createMockBLContract(State state) {
        BLContract contract = new BLContract();
        contract.setState(state);
        contract.setInttraReference("INTTRA123");
        contract.setReferences(new ArrayList<>());
        contract.setParties(new ArrayList<>());
        return contract;
    }
}
