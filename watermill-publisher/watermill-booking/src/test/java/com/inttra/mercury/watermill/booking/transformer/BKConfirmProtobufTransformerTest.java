package com.inttra.mercury.watermill.booking.transformer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.e2open.watermill.proto.logistics.BookingConfirmationChangeEvent;
import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.BookingParties;
import com.e2open.watermill.proto.logistics.BookingState;
import com.e2open.watermill.proto.logistics.PendingReasonType;
import com.e2open.watermill.proto.logistics.SplitReasonType;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.Split;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.confirmation.types.SplitReason;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ManifestFilerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.watermill.booking.model.BookingStateModel;
import com.inttra.mercury.watermill.booking.model.WatermillBookingDetail;
import com.inttra.mercury.watermill.commons.support.Json;

@ExtendWith(MockitoExtension.class)
public class BKConfirmProtobufTransformerTest {
    private final Helper helper = new Helper();
    private BKConfirmProtobufTransformer bkConfirmProtobufTransformer;
    private ConfirmPendingMessage confirm;

    List<TransactionParty> notificationParties;

    @BeforeEach
    public void setUp() throws Exception {
        LocationTransformer locationTransformer = new LocationTransformer();
        CarriageTransformer carriageTransformer = new CarriageTransformer(locationTransformer);
        EquipmentTransformer equipmentTransformer = new EquipmentTransformer();
        CargoTransformer cargoTransformer = new CargoTransformer();
        PartyTransformer partyTransformer = new PartyTransformer();
        bkConfirmProtobufTransformer = new BKConfirmProtobufTransformer(cargoTransformer,
                equipmentTransformer, locationTransformer, carriageTransformer, partyTransformer);
        confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        notificationParties = Arrays.asList(TransactionParty.builder().partyRole(PartyRole.MainNotifyParty.toString()).partyINTTRACompanyId("12345").build(),
                TransactionParty.builder().partyRole(PartyRole.MessageRecipient.toString()).partyINTTRACompanyId("56789").build());

    }

    @Test
    public void shouldMatchBookingState() {
        BookingConfirmationChangeEvent transaction = bkConfirmProtobufTransformer.transform(confirm, notificationParties, null);
        assertEquals(BookingState.BOOKING_STATE_CONFIRM, transaction.getUpserts(0).getTransaction().getBookingState());
    }

    @Test
    public void shouldMatchBookingStateConfirm() throws Exception {
        BookingStateModel bookingStateModel = Json.fromJsonString(helper.getFileContents("confirm.json"), BookingStateModel.class);
        assertEquals(true, bookingStateModel.getBookingStateValue().isCarrierStatus());
    }

    @Test
    public void shouldMatchBookingStateRequest() throws Exception {
        BookingRequestContract bookingRequestContract=null;
        WatermillBookingDetail bookingDetail = Json.fromJsonString(helper.getFileContents("request.json"), WatermillBookingDetail.class);
        if(bookingDetail.getState().equals(com.inttra.mercury.booking.model.BookingState.REQUEST)){
             bookingRequestContract = (BookingRequestContract) bookingDetail.getPayload();
        }
        assertEquals(false, bookingRequestContract.getBookingState().isCarrierStatus());
    }

    @Test
    public void shouldMatchPrimaryKey() {
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setInttraReference("InttraReference");
        BookingConfirmationChangeEvent transaction = bkConfirmProtobufTransformer.transform(confirmPendingMessage, notificationParties, null);
        assertEquals("InttraReference", transaction.getUpserts(0).getPrimaryKey());
    }

    @Test
    public void shouldMatchBookingAccessParties() {
        BookingConfirmationChangeEvent transaction = bkConfirmProtobufTransformer.transform(confirm, notificationParties, null);
        BookingParties bookingParties = transaction.getUpserts(0).getTransaction().getPartiesWithAccess();
        assertEquals("100", bookingParties.getBooker());
        assertEquals("101", bookingParties.getCarrier());
        assertEquals("102", bookingParties.getShipper());
        assertEquals("103", bookingParties.getConsignee());
        assertEquals("12345", bookingParties.getMainNotifyParty());
        assertEquals("104", bookingParties.getBookingOffice());
        assertEquals("106", bookingParties.getContractParty());
    }

    @Test
    public void shouldMatchReferences() {
        BookingConfirmationChangeEvent transaction = bkConfirmProtobufTransformer.transform(confirm, notificationParties, null);
        List<BookingConfirmationTransaction.Reference> references = transaction.getUpserts(0).getTransaction().getReferencesList();
        assertEquals(5, references.size());
    }

    @Test
    public void shouldTransformWithNullBookingResponseType() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setBookingResponseType(null);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        assertNotNull(event);
        assertEquals(1, event.getUpsertsCount());
    }

    @Test
    public void shouldTransformWithBookingResponseTypePending() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setBookingResponseType(BookingResponseType.Pending);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        assertNotNull(event);
        assertEquals(BookingState.BOOKING_STATE_CONFIRM, event.getUpserts(0).getTransaction().getBookingState());
    }

    @Test
    public void shouldTransformWithCarrierReferenceNumber() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setCarrierReferenceNumber("CARR-REF-123");
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals("CARR-REF-123", transaction.getCarrierReferenceNumber());
    }

    @Test
    public void shouldTransformWithAllDateFields() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        Date messageDate = createDate("20240115", DateFormat.CCYYMMDD);
        Date creationDate = createDate("20240110", DateFormat.CCYYMMDD);
        Date vgmDueDate = createDate("20240120", DateFormat.CCYYMMDD);
        Date siDueDate = createDate("20240118", DateFormat.CCYYMMDD);
        
        message.setMessageDate(messageDate);
        message.setCreationDate(creationDate);
        message.setVgmDueDate(vgmDueDate);
        message.setSiDueDate(siDueDate);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertNotNull(transaction.getMessageDate());
        assertEquals(2024, transaction.getMessageDate().getYear());
        assertEquals(1, transaction.getMessageDate().getMonth());
        assertEquals(15, transaction.getMessageDate().getDay());
        assertNotNull(transaction.getCreationDate());
        assertEquals(2024, transaction.getCreationDate().getYear());
        assertEquals(1, transaction.getCreationDate().getMonth());
        assertEquals(10, transaction.getCreationDate().getDay());
        assertNotNull(transaction.getVgmDueDate());
        assertEquals(2024, transaction.getVgmDueDate().getYear());
        assertEquals(1, transaction.getVgmDueDate().getMonth());
        assertEquals(20, transaction.getVgmDueDate().getDay());
        assertNotNull(transaction.getSiDueDate());
        assertEquals(2024, transaction.getSiDueDate().getYear());
        assertEquals(1, transaction.getSiDueDate().getMonth());
        assertEquals(18, transaction.getSiDueDate().getDay());
    }

    @Test
    public void shouldTransformWithNullDates() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setMessageDate(null);
        message.setCreationDate(null);
        message.setVgmDueDate(null);
        message.setSiDueDate(null);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertNotNull(transaction.getMessageDate());
        assertNotNull(transaction.getCreationDate());
        assertNotNull(transaction.getVgmDueDate());
        assertNotNull(transaction.getSiDueDate());
    }

    @Test
    public void shouldTransformWithTransactionContact() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        Contact contact = new Contact();
        contact.setName("John Doe");
        contact.setPhones(List.of("555-1234"));
        contact.setEmails(List.of("john.doe@example.com"));
        message.setTransactionContact(contact);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertNotNull(transaction.getTransactionContact());
        assertEquals("John Doe", transaction.getTransactionContact().getName());
        assertEquals("555-1234", transaction.getTransactionContact().getPhones(0));
        assertEquals("john.doe@example.com", transaction.getTransactionContact().getEmails(0));
    }

    @Test
    public void shouldFilterNullAndBlankGeneralComments() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        List<String> comments = Arrays.asList("Valid comment", null, "", "   ", "Another valid");
        message.setGeneralComments(comments);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(2, transaction.getGeneralCommentsCount());
        assertEquals("Valid comment", transaction.getGeneralComments(0));
        assertEquals("Another valid", transaction.getGeneralComments(1));
    }

    @Test
    public void shouldHandleNullGeneralComments() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setGeneralComments(null);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(0, transaction.getGeneralCommentsCount());
    }

    @Test
    public void shouldFilterNullEntriesInCarrierCommoditySummary() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        List<String> summary = Arrays.asList("Commodity1", null, "Commodity2", null);
        message.setCarrierCommoditySummary(summary);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(2, transaction.getCarrierCommoditySummaryCount());
    }

    @Test
    public void shouldFilterNullEntriesInCarrierHazardousSummary() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        List<String> summary = Arrays.asList("Hazard1", null, "Hazard2");
        message.setCarrierHazardousSummary(summary);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(2, transaction.getCarrierHazardousSummaryCount());
    }

    @Test
    public void shouldFilterNullEntriesInVesselRateOfExchange() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        List<String> rates = Arrays.asList("Rate1", null, "Rate2");
        message.setVesselRateOfExchange(rates);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(2, transaction.getVesselRateOfExchangeCount());
    }

    @Test
    public void shouldFilterNullEntriesInCarrierTermsAndConditions() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        List<String> terms = Arrays.asList("Term1", null, "Term2");
        message.setCarrierTermsAndConditions(terms);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(2, transaction.getCarrierTermsAndConditionsCount());
    }

    @Test
    public void shouldFilterNullEntriesInCarrierReasonForChange() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        List<String> reasons = Arrays.asList("Reason1", null, "Reason2");
        message.setCarrierReasonForChange(reasons);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(2, transaction.getCarrierReasonForChangeCount());
    }

    @Test
    public void shouldTransformReferencesWithIssueDates() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        BCReference reference1 = new BCReference();
        reference1.setReferenceType(BCReferenceType.BillOfLadingNumber);
        reference1.setReferenceValue("REF-001");
        reference1.setDateFormat(DateFormat.CCYYMMDD);
        reference1.setIssueDate("20240115");
        
        message.setReferences(Collections.singletonList(reference1));
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(1, transaction.getReferencesCount());
        assertNotNull(transaction.getReferences(0).getIssueDate());
        assertEquals(2024, transaction.getReferences(0).getIssueDate().getYear());
        assertEquals(1, transaction.getReferences(0).getIssueDate().getMonth());
        assertEquals(15, transaction.getReferences(0).getIssueDate().getDay());
    }

    @Test
    public void shouldTransformReferencesWithExpiryDates() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        BCReference reference1 = new BCReference();
        reference1.setReferenceType(BCReferenceType.CanadianCargoControlNumber);
        reference1.setReferenceValue("REF-002");
        reference1.setDateFormat(DateFormat.CCYYMMDD);
        reference1.setExpiryDate("20240215");
        
        message.setReferences(Collections.singletonList(reference1));
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(1, transaction.getReferencesCount());
        assertNotNull(transaction.getReferences(0).getExpiryDate());
        assertEquals(2024, transaction.getReferences(0).getExpiryDate().getYear());
        assertEquals(2, transaction.getReferences(0).getExpiryDate().getMonth());
        assertEquals(15, transaction.getReferences(0).getExpiryDate().getDay());
    }

    @Test
    public void shouldFilterReferencesWithNullTypeOrValue() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        BCReference validRef = new BCReference();
        validRef.setReferenceType(BCReferenceType.ContainerReleaseNumber);
        validRef.setReferenceValue("REF-003");
        
        BCReference nullTypeRef = new BCReference();
        nullTypeRef.setReferenceType(null);
        nullTypeRef.setReferenceValue("REF-004");
        
        BCReference nullValueRef = new BCReference();
        nullValueRef.setReferenceType(BCReferenceType.CarrierSourceBookingNumber);
        nullValueRef.setReferenceValue(null);
        
        message.setReferences(Arrays.asList(validRef, nullTypeRef, nullValueRef));
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(1, transaction.getReferencesCount());
        assertEquals("REF-003", transaction.getReferences(0).getReferenceValue());
    }

    @Test
    public void shouldTransformAcknowledgedCharges() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        BCCharge charge1 = new BCCharge();
        charge1.setChargeType(ChargeType.Additional);
        
        BCCharge charge2 = new BCCharge();
        charge2.setChargeType(ChargeType.DestinationHaulage);
        
        message.setAcknowledgedCharges(Arrays.asList(charge1, charge2));
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(2, transaction.getAcknowledgedChargesCount());
        assertEquals(com.e2open.watermill.proto.logistics.ChargeType.CHARGE_TYPE_ADDITIONAL, transaction.getAcknowledgedCharges(0).getChargeType());
    }

    @Test
    public void shouldHandleNullAcknowledgedCharges() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setAcknowledgedCharges(null);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(0, transaction.getAcknowledgedChargesCount());
    }

    @Test
    public void shouldTransformManifestFiler() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        ManifestFiler filer = new ManifestFiler();
        filer.setFilerID("FILER123");
        filer.setFiler(ManifestFilerType.NotCarrier);
        message.setComplianceDetails(filer);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertNotNull(transaction.getComplianceDetails());
        assertEquals("FILER123", transaction.getComplianceDetails().getFilerId());
    }

    @Test
    public void shouldHandleNullManifestFiler() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setComplianceDetails(null);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertFalse(transaction.hasComplianceDetails());
    }

    @Test
    public void shouldTransformSplitWithSplitIndicatorTrue() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        Split split = new Split();
        split.setSplitReason(List.of(SplitReason.ContainersRolled));
        split.setComments("Comments");
        split.setDescription("SplitDescription");
        message.setSplitDetails(split);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals("CONTAINERS_ROLLED", transaction.getSplitDetails().getSplitReason(0).getSplitReasonType().name());
        assertEquals("Comments", transaction.getSplitDetails().getSplitSpecifics());
        assertEquals("SplitDescription", transaction.getSplitDetails().getSplitDescription());
    }

    @Test
    public void shouldTransformSplitWithSplitIndicatorFalse() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        Split split = new Split();
        message.setSplitDetails(split);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertTrue(transaction.getSplitDetails().getSplitReasonList().isEmpty());
    }

    @Test
    public void shouldTransformSplitWithMultipleReasons() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        Split split = new Split();
        split.setSplitReason(List.of(SplitReason.Documentation));
        message.setSplitDetails(split);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals("DOCUMENTATION", transaction.getSplitDetails().getSplitReason(0).getSplitReasonType().name());
    }

    @Test
    public void shouldHandleNullSplit() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setSplitDetails(null);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertFalse(transaction.hasSplitDetails());
    }

    @Test
    public void shouldTransformWithChannel() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setChannel(Channel.API);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(com.e2open.watermill.proto.logistics.Channel.CHANNEL_API, transaction.getChannel());
    }

    @Test
    public void shouldTransformWithMoveType() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setMoveType(MoveType.DoorToDoor);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(com.e2open.watermill.proto.logistics.MoveType.MOVE_TYPE_DOOR_TO_DOOR, transaction.getMoveType());
    }

    @Test
    public void shouldTransformWithServiceType() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setServiceType(ServiceType.FCL);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(com.e2open.watermill.proto.logistics.ServiceType.SERVICE_TYPE_FCL, transaction.getServiceType());
    }

    @Test
    public void shouldTransformWithPendingReasonAndDescription() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        message.setBookingResponseType(BookingResponseType.Pending);
        message.setPendingReason(List.of(BCPendingReasonType.ChargeVerification));
        message.setPendingDescription("Booking details not found in system");
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(PendingReasonType.BC_PENDING_REASON_TYPE_CHARGE_VERIFICATION, transaction.getPendingReason(0));
        assertEquals("Booking details not found in system", transaction.getPendingDescription());
    }

    @Test
    public void shouldTransformMultiVersionPartiesWithAllPartyRoles() {
        // Test Booker
        testMultiVersionPartyRole(PartyRole.Booker, "booker");
        
        // Test Carrier
        testMultiVersionPartyRole(PartyRole.Carrier, "carrier");
        
        // Test Shipper
        testMultiVersionPartyRole(PartyRole.Shipper, "shipper");
        
        // Test Consignee
        testMultiVersionPartyRole(PartyRole.Consignee, "consignee");
        
        // Test MessageRecipient
        testMultiVersionPartyRole(PartyRole.MessageRecipient, "messageRecipient");
        
        // Test MainNotifyParty
        testMultiVersionPartyRole(PartyRole.MainNotifyParty, "mainNotifyParty");
        
        // Test FreightPayer
        testMultiVersionPartyRole(PartyRole.FreightPayer, "freightPayer");
        
        // Test BookingOffice
        testMultiVersionPartyRole(PartyRole.BookingOffice, "bookingOffice");
        
        // Test ContractParty
        testMultiVersionPartyRole(PartyRole.ContractParty, "contractParty");
        
        // Test FirstAdditionalNotifyParty
        testMultiVersionPartyRole(PartyRole.FirstAdditionalNotifyParty, "firstAdditionalNotifyParty");
        
        // Test Forwarder
        testMultiVersionPartyRole(PartyRole.Forwarder, "forwarder");
        
        // Test SecondAdditionalNotifyParty
        testMultiVersionPartyRole(PartyRole.SecondAdditionalNotifyParty, "secondAdditionalNotifyParty");
    }

    @Test
    public void shouldTransformWithEnrichedAttributes() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        
        MultiVersionAttributes multiVersion = new MultiVersionAttributes();
        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put("Booker", Arrays.asList(TransactionParty.builder().partyINTTRACompanyId("12345").build()));
        partyMap.put("Carrier", Arrays.asList(TransactionParty.builder().partyINTTRACompanyId("67890").build()));
        multiVersion.setPartyMap(partyMap);
        enrichedAttributes.setMultiVersionAttributes(multiVersion);
        
        WatermillBookingDetail bookingDetail = new WatermillBookingDetail();
        bookingDetail.setEnrichedAttributes(enrichedAttributes);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, bookingDetail);
        
        assertNotNull(event);
        assertEquals(1, event.getUpsertsCount());
    }

    @Test
    public void shouldTransformWithNullEnrichedAttributes() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        assertNotNull(event);
        assertEquals(1, event.getUpsertsCount());
    }

    @Test
    public void shouldTransformWithLegsLocationsAndPackageDetails() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        
        // Add legs
        Leg leg = new Leg();
        leg.setVesselName("Test Vessel");
        leg.setConveyanceNumber("VOY123");
        
        // Add locations
        Location location = new Location();
        location.setCity("Singapore Port");
        location.setCountry(Country.builder().countryCodeValue("US")
        .countryCodeType(CountryCodeType.ISO).build());

        leg.setStartLocation(location);
        leg.setEndLocation(location);
        message.setTransportLegs(Collections.singletonList(leg));
        
        // Add package details
        PackageDetails packageDetail = new PackageDetails();
        packageDetail.setCount(10);
        message.setPackageDetails(Collections.singletonList(packageDetail));
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(1, transaction.getCarriageCount());
        assertNotNull( transaction.getCarriage(0).getEndLocation());
        assertEquals(1, transaction.getCargoCount());
    }

    @Test
    public void shouldTransformWithEquipments() {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        
        Equipment equipment = new Equipment();
        equipment.setCount(2);
        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeValue("20");
        equipment.setEquipmentSizeCode(sizeCode);
        message.setEquipments(Collections.singletonList(equipment));
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, notificationParties, null);
        
        BookingConfirmationTransaction transaction = event.getUpserts(0).getTransaction();
        assertEquals(1, transaction.getEquipmentsCount());
    }

    // Helper methods

    private ConfirmPendingMessage createMinimalConfirmMessage() {
        ConfirmPendingMessage message = new ConfirmPendingMessage();
        message.setInttraReference("TEST-REF-001");
        message.setBookingState(com.inttra.mercury.booking.model.BookingState.CONFIRM);
        message.setBookingResponseType(BookingResponseType.Accepted);
        return message;
    }

    private Date createDate(String value, DateFormat format) {
        Date date = new Date();
        date.setDateValue(value);
        date.setDateFormat(format);
        return date;
    }

    private void testMultiVersionPartyRole(PartyRole role, String expectedKey) {
        ConfirmPendingMessage message = createMinimalConfirmMessage();
        TransactionParty party = new TransactionParty();
        party.setRole(role);
        party.setPartyName("Test Party");
        message.setParties(Collections.singletonList(party));
        
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        MultiVersionAttributes multiVersion = new MultiVersionAttributes();
        Map<String, List<TransactionParty>> partyMap = new HashMap<>();
        partyMap.put(expectedKey, Arrays.asList(party));
        multiVersion.setPartyMap(partyMap);
        enrichedAttributes.setMultiVersionAttributes(multiVersion);
        
        WatermillBookingDetail bookingDetail = new WatermillBookingDetail();
        bookingDetail.setEnrichedAttributes(enrichedAttributes);
        
        BookingConfirmationChangeEvent event = bkConfirmProtobufTransformer.transform(message, Collections.emptyList(), bookingDetail);
        
        assertNotNull(event);
        assertThat(event.getUpsertsCount()).isGreaterThan(0);
    }
}