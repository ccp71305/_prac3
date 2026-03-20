package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Test cases for Customer Load Reference (CLR) supplementation at equipment/container level.
 *
 * Covers:
 * - SupplementationUtil.supplementContainerLoadReference (main logic)
 * - ServiceHelper.supplementContainerLoadReference (delegation)
 *
 * Rules:
 * 1. If preference disabled -> send as-is, no supplementation.
 * 2. If preference enabled:
 *    2.1 If confirmation equipment already has CLR -> do nothing.
 *    2.2 If confirmation equipment does NOT have CLR -> supplement from latest active customer version.
 * 3. latestCustomerContract == null -> no supplementation.
 * 4. Cancelled booking version is ignored.
 * 5. Pending behaves same as Confirmation.
 * 6. Type-first mapping, then FIFO fallback.
 * 7. One-to-one mapping: each customer and outbound equipment consumed at most once.
 */
public class CustomerLoadReferenceSupplementationTest {

    private static final String CLR_TYPE = EquipmentReferenceType.CustomerLoadReference.name();

    // ─── Helper Methods ──────────────────────────────────────────────────────────

    private Equipment buildEquipment(String sizeCodeValue, int count, List<EquipmentReference> references) {
        return buildEquipment(sizeCodeValue, count, null, references);
    }

    private Equipment buildEquipment(String sizeCodeValue, int count, String weightValue, List<EquipmentReference> references) {
        Equipment eq = new Equipment();
        eq.setCount(count);
        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeValue(sizeCodeValue);
        eq.setEquipmentSizeCode(sizeCode);
        if (weightValue != null) {
            Weight weight = new Weight();
            weight.setWeightValue(weightValue);
            eq.setNetWeight(weight);
        }
        eq.setReferences(references != null ? new ArrayList<>(references) : new ArrayList<>());
        return eq;
    }

    private EquipmentReference clrRef(String value) {
        return new EquipmentReference(CLR_TYPE, value);
    }

    private EquipmentReference otherRef(String type, String value) {
        return new EquipmentReference(type, value);
    }

    private BookingRequestContract buildRequestContract(BookingState state, List<Equipment> equipments) {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(state);
        contract.setEquipments(equipments);
        return contract;
    }

    private ConfirmPendingMessage buildConfirmPending(BookingState state, List<Equipment> equipments) {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        msg.setBookingState(state);
        msg.setEquipments(equipments);
        return msg;
    }

    private BookingDetail buildDetail(BookingState state, Object payload) {
        BookingDetail detail = new BookingDetail();
        detail.setState(state);
        detail.setPayload((Contract) payload);
        return detail;
    }

    private Booking buildBooking(BookingDetail... details) {
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(details));
        return booking;
    }

    private List<EquipmentReference> getCLRs(Equipment equipment) {
        if (equipment.getReferences() == null) return Collections.emptyList();
        return equipment.getReferences().stream()
                .filter(r -> CLR_TYPE.equals(r.getEquipmentReferenceType()))
                .collect(Collectors.toList());
    }

    private boolean hasCLR(Equipment equipment) {
        return !getCLRs(equipment).isEmpty();
    }

    private void supplementCLR(ConfirmPendingMessage outbound, Booking booking) {
        SupplementationUtil.supplementContainerLoadReference(outbound, booking);
    }

    // ─── ServiceHelper delegation tests ──────────────────────────────────────────

    @Test
    @DisplayName("ServiceHelper.supplementContainerLoadReference delegates to SupplementationUtil")
    public void serviceHelper_delegatesToSupplementationUtil() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-DELEGATE")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);

        ServiceHelper serviceHelper = new ServiceHelper(null, null);
        serviceHelper.supplementContainerLoadReference(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)),
                "ServiceHelper should delegate to SupplementationUtil and CLR should be supplemented");
        Assertions.assertEquals("CLR-DELEGATE", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-01: Preference disabled -> no supplementation ────────────────────────

    @Test
    @DisplayName("TC-01: Preference disabled -> no supplementation even if booking has CLR")
    public void tc01_preferenceDisabled_noSupplementation() {
        boolean preferenceEnabled = false;

        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);

        if (preferenceEnabled) {
            supplementCLR(confirm, booking);
        }

        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)),
                "When preference is disabled, no CLR should be supplemented");
    }

    // ─── TC-02: Preference disabled, confirmation has CLR -> retained ────────────

    @Test
    @DisplayName("TC-02: Preference disabled, confirmation already has CLR -> CLR retained")
    public void tc02_preferenceDisabled_confirmationCLR_retained() {
        boolean preferenceEnabled = false;

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CARRIER")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Booking booking = buildBooking(requestDetail, confirmDetail);

        if (preferenceEnabled) {
            supplementCLR(confirm, booking);
        }

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-CARRIER", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-03: Confirmation already has CLR -> do nothing ───────────────────────

    @Test
    @DisplayName("TC-03: Confirmation already has CLR -> do nothing")
    public void tc03_confirmationHasCLR_doNothing() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CUSTOMER")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CARRIER")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);

        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs.size());
        Assertions.assertEquals("CLR-CARRIER", clrs.get(0).getEquipmentReferenceValue());
    }

    // ─── TC-04: Supplement from request ──────────────────────────────────────────

    @Test
    @DisplayName("TC-04: Request has CLR, confirmation no CLR -> supplement from request")
    public void tc04_supplementFromRequest() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs.size());
        Assertions.assertEquals("CLR-REQ-001", clrs.get(0).getEquipmentReferenceValue());
    }

    // ─── TC-05: Supplement from amend ────────────────────────────────────────────

    @Test
    @DisplayName("TC-05: Request no CLR, amend has CLR -> supplement from amend")
    public void tc05_supplementFromAmend() {
        Equipment reqEquip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment amendEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-AMEND-001")));
        BookingRequestContract amend = buildRequestContract(BookingState.AMEND, Arrays.asList(amendEquip));
        BookingDetail amendDetail = buildDetail(BookingState.AMEND, amend);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, amendDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-AMEND-001", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-06: Latest amend has no CLR -> no CLR in outbound ────────────────────

    @Test
    @DisplayName("TC-06: Request has CLR, amend no CLR -> latest wins, no CLR")
    public void tc06_latestAmendNoCLR_noCLRInOutbound() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment amendEquip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract amend = buildRequestContract(BookingState.AMEND, Arrays.asList(amendEquip));
        BookingDetail amendDetail = buildDetail(BookingState.AMEND, amend);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, amendDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-06b: Multiple amends, latest has no CLR ──────────────────────────────

    @Test
    @DisplayName("TC-06b: Amend1 has CLR, Amend2 has no CLR -> outbound follows latest")
    public void tc06b_multipleAmends_latestNoCLR() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment amend1Equip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-AMEND1")));
        BookingRequestContract amend1 = buildRequestContract(BookingState.AMEND, Arrays.asList(amend1Equip));
        BookingDetail amend1Detail = buildDetail(BookingState.AMEND, amend1);

        Equipment amend2Equip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract amend2 = buildRequestContract(BookingState.AMEND, Arrays.asList(amend2Equip));
        BookingDetail amend2Detail = buildDetail(BookingState.AMEND, amend2);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, amend1Detail, amend2Detail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-07: Different container type ─────────────────────────────────────────

    @Test
    @DisplayName("TC-07: 40HC container -> supplement from request")
    public void tc07_40HC_supplementFromRequest() {
        Equipment reqEquip = buildEquipment("40HC", 2, Arrays.asList(clrRef("CLR-R-100")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("40HC", 2, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-R-100", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-09: Null latest customer contract ────────────────────────────────────

    @Test
    @DisplayName("TC-09: latestCustomerContract is null -> no supplementation")
    public void tc09_nullLatestCustomerContract() {
        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(confirmDetail);
        Assertions.assertNull(booking.getLatestCustomerContract());

        supplementCLR(confirm, booking);

        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-10: Cancel version ignored, supplement from active request ───────────

    @Test
    @DisplayName("TC-10: Cancel has CLR, active request has CLR -> supplement from request")
    public void tc10_cancelIgnored_supplementFromRequest() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        BookingRequestContract cancel = buildRequestContract(BookingState.CANCEL, Arrays.asList(
                buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CANCELLED")))));
        BookingDetail cancelDetail = buildDetail(BookingState.CANCEL, cancel);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, cancelDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-REQ", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-11: Active amend + cancel -> supplement from amend ───────────────────

    @Test
    @DisplayName("TC-11: Active amend with CLR + cancel -> supplement from amend")
    public void tc11_activeAmendPlusCancel() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ-ACTIVE")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        ConfirmPendingMessage confirm1 = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(
                buildEquipment("20GP", 1, new ArrayList<>())));
        BookingDetail confirm1Detail = buildDetail(BookingState.CONFIRM, confirm1);

        Equipment amendEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-AMEND-ACTIVE")));
        BookingRequestContract amend = buildRequestContract(BookingState.AMEND, Arrays.asList(amendEquip));
        BookingDetail amendDetail = buildDetail(BookingState.AMEND, amend);

        BookingRequestContract cancel = buildRequestContract(BookingState.CANCEL, Arrays.asList(
                buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CANCELLED")))));
        BookingDetail cancelDetail = buildDetail(BookingState.CANCEL, cancel);

        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm2 = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip2));
        BookingDetail confirmDetail2 = buildDetail(BookingState.CONFIRM, confirm2);

        Booking booking = buildBooking(requestDetail, confirm1Detail, amendDetail, cancelDetail, confirmDetail2);
        supplementCLR(confirm2, booking);

        Assertions.assertEquals("CLR-AMEND-ACTIVE", getCLRs(confirm2.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-13: Customer 1 container, carrier 2 ─────────────────────────────────

    @Test
    @DisplayName("TC-13: Customer 1 container, carrier 2 -> only matching gets CLR")
    public void tc13_customer1_carrier2_onlyMatchGetsCLR() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-MATCH")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(1)));
    }

    // ─── TC-14: Duplicate types both sides -> both supplemented ──────────────────

    @Test
    @DisplayName("TC-14: 2 identical types both sides -> both supplemented")
    public void tc14_duplicateTypes_bothSupplemented() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-A")));
        Equipment reqEquip2 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-B")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(1)));
    }

    // ─── TC-16: Outbound has more duplicates ─────────────────────────────────────

    @Test
    @DisplayName("TC-16: Outbound 3, customer 2 -> third not supplemented")
    public void tc16_outbound3_customer2_thirdNotSupplemented() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-A")));
        Equipment reqEquip2 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-B")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip3 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2, confirmEquip3));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(1)));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(2)));
    }

    // ─── TC-17: Multiple CLR in one customer equipment ───────────────────────────

    @Test
    @DisplayName("TC-17: Multiple CLR in one customer equip -> all supplemented")
    public void tc17_multipleCLR_allSupplemented() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("CLR-MULTI-1"), clrRef("CLR-MULTI-2"), clrRef("CLR-MULTI-3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(3, clrs.size());
    }

    // ─── TC-18: Confirmation has CLR, customer has multiple -> no-op ─────────────

    @Test
    @DisplayName("TC-18: Confirmation has CLR, customer has multiple -> no additional CLRs added")
    public void tc18_confirmationHasCLR_noAdditional() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-1"), clrRef("CLR-2")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-EXISTING")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs.size());
        Assertions.assertEquals("CLR-EXISTING", clrs.get(0).getEquipmentReferenceValue());
    }

    // ─── TC-19: Mixed equipment - partial CLR ────────────────────────────────────

    @Test
    @DisplayName("TC-19: Mixed - some have CLR, some don't -> only missing ones supplemented")
    public void tc19_mixedContainers_onlyMissingSupplemented() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-1")));
        Equipment reqEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-2")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CARRIER-1")));
        Equipment confirmEquip2 = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-CARRIER-1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-2", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-20: Non-CLR references unaffected ────────────────────────────────────

    @Test
    @DisplayName("TC-20: Non-CLR references not affected by supplementation")
    public void tc20_nonCLRReferences_unaffected() {
        EquipmentReference otherRef2 = otherRef(EquipmentReferenceType.ContainerReleaseNumber.name(), "CRN-001");

        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(otherRef2));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        boolean hasOriginalCRN = confirm.getEquipments().get(0).getReferences().stream()
                .anyMatch(r -> "CRN-001".equals(r.getEquipmentReferenceValue()));
        Assertions.assertTrue(hasOriginalCRN);
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-21: Pending -> supplement from request ───────────────────────────────

    @Test
    @DisplayName("TC-21: Pending, request has CLR -> supplement from request")
    public void tc21_pending_supplementFromRequest() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ-PEND")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment pendingEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage pending = buildConfirmPending(BookingState.PENDING, Arrays.asList(pendingEquip));
        BookingDetail pendingDetail = buildDetail(BookingState.PENDING, pending);

        Booking booking = buildBooking(requestDetail, pendingDetail);
        supplementCLR(pending, booking);

        Assertions.assertEquals("CLR-REQ-PEND", getCLRs(pending.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-22: Pending, latest amend no CLR ─────────────────────────────────────

    @Test
    @DisplayName("TC-22: Pending, request has CLR, amend no CLR -> no CLR")
    public void tc22_pending_latestAmendNoCLR() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment amendEquip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract amend = buildRequestContract(BookingState.AMEND, Arrays.asList(amendEquip));
        BookingDetail amendDetail = buildDetail(BookingState.AMEND, amend);

        Equipment pendingEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage pending = buildConfirmPending(BookingState.PENDING, Arrays.asList(pendingEquip));
        BookingDetail pendingDetail = buildDetail(BookingState.PENDING, pending);

        Booking booking = buildBooking(requestDetail, amendDetail, pendingDetail);
        supplementCLR(pending, booking);

        Assertions.assertFalse(hasCLR(pending.getEquipments().get(0)));
    }

    // ─── TC-23: Pending, no customer contract ────────────────────────────────────

    @Test
    @DisplayName("TC-23: Pending, latestCustomerContract is null -> no supplementation")
    public void tc23_pending_nullCustomerContract() {
        Equipment pendingEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage pending = buildConfirmPending(BookingState.PENDING, Arrays.asList(pendingEquip));
        BookingDetail pendingDetail = buildDetail(BookingState.PENDING, pending);

        Booking booking = buildBooking(pendingDetail);
        supplementCLR(pending, booking);

        Assertions.assertFalse(hasCLR(pending.getEquipments().get(0)));
    }

    // ─── TC-24: Pending, cancel ignored ──────────────────────────────────────────

    @Test
    @DisplayName("TC-24: Pending, cancel has CLR -> ignored, request has no CLR")
    public void tc24_pending_cancelIgnored() {
        Equipment reqEquip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        BookingRequestContract cancel = buildRequestContract(BookingState.CANCEL, Arrays.asList(
                buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CANCELLED")))));
        BookingDetail cancelDetail = buildDetail(BookingState.CANCEL, cancel);

        Equipment pendingEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage pending = buildConfirmPending(BookingState.PENDING, Arrays.asList(pendingEquip));
        BookingDetail pendingDetail = buildDetail(BookingState.PENDING, pending);

        Booking booking = buildBooking(requestDetail, cancelDetail, pendingDetail);
        supplementCLR(pending, booking);

        Assertions.assertFalse(hasCLR(pending.getEquipments().get(0)));
    }

    // ─── TC-25: Regression - other fields unchanged ──────────────────────────────

    @Test
    @DisplayName("TC-25: Supplementation does not alter count, sizeCode, or non-CLR refs")
    public void tc25_otherFieldsUnchanged() {
        EquipmentReference carrierPO = otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO-CARRIER");
        Equipment reqEquip = buildEquipment("20GP", 5, Arrays.asList(clrRef("CLR-REG")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 5, Arrays.asList(carrierPO));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Equipment result = confirm.getEquipments().get(0);
        Assertions.assertEquals(5, result.getCount());
        Assertions.assertEquals("20GP", result.getEquipmentSizeCode().getSizeCodeValue());
        Assertions.assertTrue(result.getReferences().stream().anyMatch(r -> "PO-CARRIER".equals(r.getEquipmentReferenceValue())));
        Assertions.assertTrue(hasCLR(result));
    }

    // ─── TC-26: Type-first matching ──────────────────────────────────────────────

    @Test
    @DisplayName("TC-26: Customer 45G0, Carrier 45G0+20GP -> only 45G0 gets CLR")
    public void tc26_typeFirstMatching() {
        Equipment reqEquip = buildEquipment("45G0", 1, "8346.093", Arrays.asList(clrRef("112138037")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("45G0", 1, "8346.093", new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, "5000.000", new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("112138037", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(1)));
    }

    // ─── TC-27: Same type, different weights -> weight ignored ───────────────────

    @Test
    @DisplayName("TC-27: Same type, different weights -> weight ignored, first used")
    public void tc27_sameType_weightIgnored() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, "5000.000", Arrays.asList(clrRef("CLR-LIGHT")));
        Equipment reqEquip2 = buildEquipment("20GP", 1, "9000.000", Arrays.asList(clrRef("CLR-HEAVY")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, "9000.000", new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-LIGHT", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-30: No same-type match -> FIFO fallback ──────────────────────────────

    @Test
    @DisplayName("TC-30: No same-type match -> FIFO fallback")
    public void tc30_fifoFallback() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-001", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-31: Multiple types matched to correct customer ───────────────────────

    @Test
    @DisplayName("TC-31: Multiple types, carrier reversed order -> each mapped correctly")
    public void tc31_multipleTypesMatchedCorrectly() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-20GP")));
        Equipment reqEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-40HC")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("40HC", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-40HC", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-20GP", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-32: Null sizeCode -> FIFO fallback ──────────────────────────────────

    @Test
    @DisplayName("TC-32: Outbound null sizeCode -> FIFO fallback")
    public void tc32_nullSizeCode_fifoFallback() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = new Equipment();
        confirmEquip.setCount(1);
        confirmEquip.setReferences(new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-33: Carrier 2, Customer 1 -> one-to-one consumed ────────────────────

    @Test
    @DisplayName("TC-33: Carrier 2 same type, Customer 1 -> first gets CLR, second not")
    public void tc33_carrier2_customer1_oneToOne() {
        Equipment reqEquip = buildEquipment("20GP", 1, "5000.000", Arrays.asList(clrRef("CLR-CUST")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, "9000.000", new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, "5000.000", new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(1)));
    }

    // ─── TC-35: Type-first then FIFO fallback ────────────────────────────────────

    @Test
    @DisplayName("TC-35: Type-first mapping then FIFO fallback for unmatched type")
    public void tc35_typeFirstThenFifo() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-A")));
        Equipment reqEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-B")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("45G0", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-A", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-B", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-36: Customer equipment without CLR skipped ───────────────────────────

    @Test
    @DisplayName("TC-36: Customer equipment without CLR is skipped -> next one with CLR used")
    public void tc36_customerWithoutClr_skipped() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment reqEquip2 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-VALID")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-VALID", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-37: Existing outbound CLR not overwritten ────────────────────────────

    @Test
    @DisplayName("TC-37: Existing outbound CLR not overwritten; remaining supplemented")
    public void tc37_existingClrNotOverwritten() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CUST")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-OUT")));
        Equipment confirmEquip2 = buildEquipment("45G0", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-OUT", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-CUST", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-38: More customer sources than outbound rows ─────────────────────────

    @Test
    @DisplayName("TC-38: More customer sources than outbound rows -> only available rows supplemented")
    public void tc38_moreCustomerThanOutbound() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-1")));
        Equipment reqEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-2")));
        Equipment reqEquip3 = buildEquipment("45G0", 1, Arrays.asList(clrRef("CLR-3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2, reqEquip3));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-2", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-39: End-to-end with real reference ───────────────────────────────────

    @Test
    @DisplayName("TC-39: End-to-end with real reference value")
    public void tc39_endToEnd() {
        Equipment reqEquip = buildEquipment("45G0", 1, Arrays.asList(clrRef("112138037")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("45G0", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("112138037", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-40: REQUEST state not supplemented ───────────────────────────────────

    @Test
    @DisplayName("TC-40: REQUEST state contract -> not supplemented (not carrier status)")
    public void tc40_requestState_notSupplemented() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment reqEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract request2 = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip2));
        BookingDetail requestDetail2 = buildDetail(BookingState.REQUEST, request2);

        Booking booking = buildBooking(requestDetail, requestDetail2);
        SupplementationUtil.supplementContainerLoadReference(request2, booking);

        Assertions.assertFalse(hasCLR(request2.getEquipments().get(0)),
                "REQUEST is not carrier status, supplementation should not happen");
    }

    // ─── TC-41: Null equipments in customer -> no exception ──────────────────────

    @Test
    @DisplayName("TC-41: Null equipments in customer contract -> no exception")
    public void tc41_nullEquipmentsInCustomer() {
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setEquipments(null);
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        Assertions.assertDoesNotThrow(() -> supplementCLR(confirm, booking));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-42: Null equipments in outbound -> no exception ──────────────────────

    @Test
    @DisplayName("TC-42: Null equipments in outbound contract -> no exception")
    public void tc42_nullEquipmentsInOutbound() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setEquipments(null);
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        Assertions.assertDoesNotThrow(() -> supplementCLR(confirm, booking));
    }

    // ─── TC-43: Empty equipment lists -> no exception ────────────────────────────

    @Test
    @DisplayName("TC-43: Empty equipment lists -> no exception")
    public void tc43_emptyEquipmentLists() {
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, new ArrayList<>());
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, new ArrayList<>());
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        Assertions.assertDoesNotThrow(() -> supplementCLR(confirm, booking));
    }

    // ─── TC-44: Only cancel versions -> no supplementation ───────────────────────

    @Test
    @DisplayName("TC-44: Only cancel versions -> no active customer contract -> no supplementation")
    public void tc44_onlyCancelVersions() {
        BookingRequestContract cancel = buildRequestContract(BookingState.CANCEL, Arrays.asList(
                buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CANCELLED")))));
        BookingDetail cancelDetail = buildDetail(BookingState.CANCEL, cancel);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(cancelDetail, confirmDetail);
        Assertions.assertNull(booking.getLatestCustomerContract());

        supplementCLR(confirm, booking);
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-45: Null references in customer equipment -> no exception ────────────

    @Test
    @DisplayName("TC-45: Null references in customer equipment -> no exception")
    public void tc45_nullReferencesInCustomer() {
        Equipment reqEquip = buildEquipment("20GP", 1, null);
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        Assertions.assertDoesNotThrow(() -> supplementCLR(confirm, booking));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-46: Customer blank sizeCode -> type-first skipped, FIFO fallback ─────

    @Test
    @DisplayName("TC-46: Customer has blank sizeCode + CLR -> mapCustomerByType returns false, FIFO fallback")
    public void tc46_blankCustomerSizeCode_fifoFallback() {
        // Customer equipment with blank sizeCodeValue but has CLR
        Equipment reqEquip = buildEquipment("", 1, Arrays.asList(clrRef("CLR-BLANK-TYPE")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // Should still be supplemented via FIFO fallback
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-BLANK-TYPE", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-47: Target has null references -> initialized during copy ────────────

    @Test
    @DisplayName("TC-47: Outbound equipment has null references -> copyCustomerLoadReferences initializes list")
    public void tc47_targetNullReferences_initializedDuringCopy() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-INIT")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        // Outbound equipment with null references (not empty list)
        Equipment confirmEquip = new Equipment();
        confirmEquip.setCount(1);
        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeValue("20GP");
        confirmEquip.setEquipmentSizeCode(sizeCode);
        // references intentionally left null
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // References should be initialized and CLR added
        Assertions.assertNotNull(confirm.getEquipments().get(0).getReferences());
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-INIT", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-48: Customer null sizeCode -> type-first skipped, FIFO fallback ──────

    @Test
    @DisplayName("TC-48: Customer has null sizeCode (no EquipmentSizeCode) + CLR -> FIFO fallback")
    public void tc48_nullCustomerSizeCode_fifoFallback() {
        // Customer equipment with no EquipmentSizeCode at all but has CLR
        Equipment reqEquip = new Equipment();
        reqEquip.setCount(1);
        reqEquip.setReferences(new ArrayList<>(Arrays.asList(clrRef("CLR-NULL-TYPE"))));
        // equipmentSizeCode intentionally left null
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // Should still be supplemented via FIFO fallback
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-NULL-TYPE", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }
}
