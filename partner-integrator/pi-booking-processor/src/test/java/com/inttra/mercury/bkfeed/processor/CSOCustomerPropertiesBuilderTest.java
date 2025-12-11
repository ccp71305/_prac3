package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CContactVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.BLDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ChargeType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ControlTotalsType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.DocumentType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.RequestedDocumentsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.shared.v1.LocationTypeValues;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingStatusTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PaymentTermValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIChargeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISOServiceTypeValues;

/**
 * Unit tests for CSOCustomerPropertiesBuilder class
 * Tests all methods to achieve full Sonar coverage
 */
class CSOCustomerPropertiesBuilderTest {

    private CSOCustomerPropertiesBuilder builder;
    private PIBRPropertiesType piBRPropertiesType;
    private PropertiesType bkHarmPropertiesType;
    private CBookingVO bookingVO;

    @BeforeEach
    void setUp() {
        builder = new CSOCustomerPropertiesBuilder();
        piBRPropertiesType = new PIBRPropertiesType();
        bkHarmPropertiesType = new PropertiesType();
        bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
    }

    // Tests for populateProperties method

    @Test
    void testPopulateProperties_SetsBRTypeToShippingOrderRequest() {
        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertEquals(PIBRTypeValues.SHIPPING_ORDER_REQUEST, piBRPropertiesType.getBRType());
    }

    // Tests for populateTransactionState method

    @Test
    void testPopulateTransactionState_WithNullMessageState_DoesNotSetTransactionState() {
        bkHarmPropertiesType.setMessageState(null);

        builder.populateTransactionState(piBRPropertiesType, bkHarmPropertiesType);

        assertNull(piBRPropertiesType.getBRTransactionState());
    }

    @Test
    void testPopulateTransactionState_WithBookingRequest_SetsBookingRequest() {
        bkHarmPropertiesType.setMessageState("BookingRequest");

        builder.populateTransactionState(piBRPropertiesType, bkHarmPropertiesType);

        assertEquals(PIBRMessageStateTypeValues.BOOKING_REQUEST, piBRPropertiesType.getBRTransactionState());
    }

    @Test
    void testPopulateTransactionState_WithRequest_SetsBookingRequest() {
        bkHarmPropertiesType.setMessageState("Request");

        builder.populateTransactionState(piBRPropertiesType, bkHarmPropertiesType);

        assertEquals(PIBRMessageStateTypeValues.BOOKING_REQUEST, piBRPropertiesType.getBRTransactionState());
    }

    @Test
    void testPopulateTransactionState_WithBookingAmendment_SetsBookingAmendment() {
        bkHarmPropertiesType.setMessageState("BookingAmendment");

        builder.populateTransactionState(piBRPropertiesType, bkHarmPropertiesType);

        assertEquals(PIBRMessageStateTypeValues.BOOKING_AMENDMENT, piBRPropertiesType.getBRTransactionState());
    }

    @Test
    void testPopulateTransactionState_WithAmendment_SetsBookingAmendment() {
        bkHarmPropertiesType.setMessageState("Amendment");

        builder.populateTransactionState(piBRPropertiesType, bkHarmPropertiesType);

        assertEquals(PIBRMessageStateTypeValues.BOOKING_AMENDMENT, piBRPropertiesType.getBRTransactionState());
    }

    @Test
    void testPopulateTransactionState_WithBookingCancellation_SetsBookingCancellation() {
        bkHarmPropertiesType.setMessageState("BookingCancellation");

        builder.populateTransactionState(piBRPropertiesType, bkHarmPropertiesType);

        assertEquals(PIBRMessageStateTypeValues.BOOKING_CANCELLATION, piBRPropertiesType.getBRTransactionState());
    }

    @Test
    void testPopulateTransactionState_WithCancellation_SetsBookingCancellation() {
        bkHarmPropertiesType.setMessageState("Cancellation");

        builder.populateTransactionState(piBRPropertiesType, bkHarmPropertiesType);

        assertEquals(PIBRMessageStateTypeValues.BOOKING_CANCELLATION, piBRPropertiesType.getBRTransactionState());
    }

    @Test
    void testPopulateTransactionState_WithUnknownState_DoesNotSetTransactionState() {
        bkHarmPropertiesType.setMessageState("UnknownState");

        builder.populateTransactionState(piBRPropertiesType, bkHarmPropertiesType);

        assertNull(piBRPropertiesType.getBRTransactionState());
    }

    // Tests for populateTransactionContact method

    @Test
    void testPopulateTransactionContact_WithNullTransactionContact_DoesNotSetContact() {
        bookingVO.setTransactionContact(null);

        builder.populateTransactionContact(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNull(piBRPropertiesType.getBRTransactionContact());
    }

    @Test
    void testPopulateTransactionContact_WithEmptyContactName_SetsContact() {
        CContactVO contactVO = new CContactVO();
        contactVO.setContactName("");
        bookingVO.setTransactionContact(contactVO);

        builder.populateTransactionContact(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        // Contact is still set because CBKFeedUtil.isEmpty checks the object itself, not individual fields
        assertNotNull(piBRPropertiesType.getBRTransactionContact());
    }

    @Test
    void testPopulateTransactionContact_WithValidContactName_SetsContact() {
        CContactVO contactVO = new CContactVO();
        contactVO.setContactName("John Doe");
        bookingVO.setTransactionContact(contactVO);

        builder.populateTransactionContact(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getBRTransactionContact());
        assertEquals(PIContactTypeValues.INFORMATION_CONTACT, piBRPropertiesType.getBRTransactionContact().getType());
        assertEquals("John Doe", piBRPropertiesType.getBRTransactionContact().getName());
    }

    @Test
    void testPopulateTransactionContact_WithLongContactName_TruncatesTo35Characters() {
        CContactVO contactVO = new CContactVO();
        contactVO.setContactName("This is a very long contact name that exceeds thirty five characters");
        bookingVO.setTransactionContact(contactVO);

        builder.populateTransactionContact(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getBRTransactionContact());
        assertEquals(35, piBRPropertiesType.getBRTransactionContact().getName().length());
    }

    @Test
    void testPopulateTransactionContact_WithEmailPhoneFax_SetsCommunicationDetails() {
        CContactVO contactVO = new CContactVO();
        contactVO.setContactName("John Doe");
        contactVO.setEmail(new ArrayList<>(List.of("john@example.com")));
        contactVO.setPhone(new ArrayList<>(List.of("123-456-7890")));
        contactVO.setFax(new ArrayList<>(List.of("098-765-4321")));
        bookingVO.setTransactionContact(contactVO);

        builder.populateTransactionContact(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getBRTransactionContact());
        assertNotNull(piBRPropertiesType.getBRTransactionContact().getCommunicationDetails());
        assertEquals(1, piBRPropertiesType.getBRTransactionContact().getCommunicationDetails().getEmail().size());
        assertEquals(1, piBRPropertiesType.getBRTransactionContact().getCommunicationDetails().getPhone().size());
        assertEquals(1, piBRPropertiesType.getBRTransactionContact().getCommunicationDetails().getFax().size());
    }

    @Test
    void testPopulateTransactionContact_WithOnlyEmail_SetsCommunicationDetails() {
        CContactVO contactVO = new CContactVO();
        contactVO.setContactName("John Doe");
        contactVO.setEmail(new ArrayList<>(List.of("john@example.com")));
        bookingVO.setTransactionContact(contactVO);

        builder.populateTransactionContact(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getBRTransactionContact());
        assertNotNull(piBRPropertiesType.getBRTransactionContact().getCommunicationDetails());
        assertEquals(1, piBRPropertiesType.getBRTransactionContact().getCommunicationDetails().getEmail().size());
    }

    @Test
    void testPopulateTransactionContact_WithOnlyPhone_SetsCommunicationDetails() {
        CContactVO contactVO = new CContactVO();
        contactVO.setContactName("John Doe");
        contactVO.setPhone(new ArrayList<>(List.of("123-456-7890")));
        bookingVO.setTransactionContact(contactVO);

        builder.populateTransactionContact(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getBRTransactionContact());
        assertNotNull(piBRPropertiesType.getBRTransactionContact().getCommunicationDetails());
        assertEquals(1, piBRPropertiesType.getBRTransactionContact().getCommunicationDetails().getPhone().size());
    }

    @Test
    void testPopulateTransactionContact_WithOnlyFax_SetsCommunicationDetails() {
        CContactVO contactVO = new CContactVO();
        contactVO.setContactName("John Doe");
        contactVO.setFax(new ArrayList<>(List.of("098-765-4321")));
        bookingVO.setTransactionContact(contactVO);

        builder.populateTransactionContact(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getBRTransactionContact());
        assertNotNull(piBRPropertiesType.getBRTransactionContact().getCommunicationDetails());
        assertEquals(1, piBRPropertiesType.getBRTransactionContact().getCommunicationDetails().getFax().size());
    }

    // Tests for populatePropertiesComments method

    @Test
    void testPopulatePropertiesComments_WithNullComments_DoesNotSetComments() {
        bkHarmPropertiesType.setComments(null);

        builder.populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);

        assertNull(piBRPropertiesType.getComments());
    }

    @Test
    void testPopulatePropertiesComments_WithEmptyCommentList_DoesNotSetComments() {
        CommentsType commentsType = new CommentsType();
        bkHarmPropertiesType.setComments(commentsType);

        builder.populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);

        assertNull(piBRPropertiesType.getComments());
    }

    @Test
    void testPopulatePropertiesComments_WithGeneralComments_SetsGeneralComments() {
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType comment = new StringAttributeTypeType();
        comment.setType("GeneralComments");
        comment.setValue("This is a general comment");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        builder.populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);

        assertNotNull(piBRPropertiesType.getComments());
        assertEquals(1, piBRPropertiesType.getComments().getComment().size());
        assertEquals(PIBRHdrCommentTypeValues.GENERAL_COMMENTS, 
                piBRPropertiesType.getComments().getComment().get(0).getType());
        assertEquals("This is a general comment", 
                piBRPropertiesType.getComments().getComment().get(0).getValue());
    }

    @Test
    void testPopulatePropertiesComments_WithRoutingInstructions_SetsRoutingInstructions() {
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType comment = new StringAttributeTypeType();
        comment.setType("RoutingInstructions");
        comment.setValue("Route via port X");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        builder.populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);

        assertNotNull(piBRPropertiesType.getComments());
        assertEquals(1, piBRPropertiesType.getComments().getComment().size());
        assertEquals(PIBRHdrCommentTypeValues.ROUTING_INSTRUCTIONS, 
                piBRPropertiesType.getComments().getComment().get(0).getType());
        assertEquals("Route via port X", 
                piBRPropertiesType.getComments().getComment().get(0).getValue());
    }

    @Test
    void testPopulatePropertiesComments_WithMultipleGeneralComments_ConcatenatesWithSpace() {
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType comment1 = new StringAttributeTypeType();
        comment1.setType("GeneralComments");
        comment1.setValue("First comment");
        StringAttributeTypeType comment2 = new StringAttributeTypeType();
        comment2.setType("GeneralComments");
        comment2.setValue("Second comment");
        commentsType.getComment().add(comment1);
        commentsType.getComment().add(comment2);
        bkHarmPropertiesType.setComments(commentsType);

        builder.populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);

        assertNotNull(piBRPropertiesType.getComments());
        assertEquals(1, piBRPropertiesType.getComments().getComment().size());
        assertEquals("First comment Second comment", 
                piBRPropertiesType.getComments().getComment().get(0).getValue());
    }

    @Test
    void testPopulatePropertiesComments_WithBothTypes_SetsBothComments() {
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType comment1 = new StringAttributeTypeType();
        comment1.setType("GeneralComments");
        comment1.setValue("General comment");
        StringAttributeTypeType comment2 = new StringAttributeTypeType();
        comment2.setType("RoutingInstructions");
        comment2.setValue("Routing instruction");
        commentsType.getComment().add(comment1);
        commentsType.getComment().add(comment2);
        bkHarmPropertiesType.setComments(commentsType);

        builder.populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);

        assertNotNull(piBRPropertiesType.getComments());
        assertEquals(2, piBRPropertiesType.getComments().getComment().size());
    }

    @Test
    void testPopulatePropertiesComments_WithNullCommentType_SkipsComment() {
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType comment = new StringAttributeTypeType();
        comment.setType(null);
        comment.setValue("Comment value");
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        builder.populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);

        assertNull(piBRPropertiesType.getComments());
    }

    @Test
    void testPopulatePropertiesComments_WithNullCommentValue_SkipsComment() {
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType comment = new StringAttributeTypeType();
        comment.setType("GeneralComments");
        comment.setValue(null);
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        builder.populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);

        assertNull(piBRPropertiesType.getComments());
    }

    @Test
    void testPopulatePropertiesComments_WithVeryLongComment_TruncatesTo3072Characters() {
        CommentsType commentsType = new CommentsType();
        StringAttributeTypeType comment = new StringAttributeTypeType();
        comment.setType("GeneralComments");
        StringBuilder longComment = new StringBuilder();
        for (int i = 0; i < 400; i++) {
            longComment.append("1234567890");
        }
        comment.setValue(longComment.toString());
        commentsType.getComment().add(comment);
        bkHarmPropertiesType.setComments(commentsType);

        builder.populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);

        assertNotNull(piBRPropertiesType.getComments());
        assertTrue(piBRPropertiesType.getComments().getComment().get(0).getValue().length() <= 3072);
    }

    // Tests for populatePropertiesLocationDate method

    @Test
    void testPopulatePropertiesLocationDate_WithNullDates_DoesNotSetLocationDate() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();

        builder.populatePropertiesLocationDate(piBRHdrLocationType, locationDetailsType);

        assertNull(piBRHdrLocationType.getLocationDate());
    }

    @Test
    void testPopulatePropertiesLocationDate_WithBLReleaseDate_SetsLocationDate() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        DateType dateType = new DateType();
        dateType.setType("BLReleaseDate");
        dateType.setValue("20231215");
        dateType.setFormat("CCYYMMDD");
        locationDetailsType.getDate().add(dateType);

        builder.populatePropertiesLocationDate(piBRHdrLocationType, locationDetailsType);

        assertNotNull(piBRHdrLocationType.getLocationDate());
        assertEquals(PIBRHdrLocDateTypeValues.BL_RELEASE_DATE, piBRHdrLocationType.getLocationDate().getType());
        assertEquals("20231215", piBRHdrLocationType.getLocationDate().getValue());
        assertEquals(PIDateFormatValues.CCYYMMDD, piBRHdrLocationType.getLocationDate().getFormat());
    }

    @Test
    void testPopulatePropertiesLocationDate_WithCCYYMMDDHHMM_SetsCorrectFormat() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        DateType dateType = new DateType();
        dateType.setType("BLReleaseDate");
        dateType.setValue("202312151430");
        dateType.setFormat("CCYYMMDDHHMM");
        locationDetailsType.getDate().add(dateType);

        builder.populatePropertiesLocationDate(piBRHdrLocationType, locationDetailsType);

        assertNotNull(piBRHdrLocationType.getLocationDate());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMM, piBRHdrLocationType.getLocationDate().getFormat());
    }

    @Test
    void testPopulatePropertiesLocationDate_WithCCYYMMDDHHMMSS_SetsCorrectFormat() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        DateType dateType = new DateType();
        dateType.setType("BLReleaseDate");
        dateType.setValue("20231215143045");
        dateType.setFormat("CCYYMMDDHHMMSS");
        locationDetailsType.getDate().add(dateType);

        builder.populatePropertiesLocationDate(piBRHdrLocationType, locationDetailsType);

        assertNotNull(piBRHdrLocationType.getLocationDate());
        assertEquals(PIDateFormatValues.CCYYMMDDHHMMSS, piBRHdrLocationType.getLocationDate().getFormat());
    }

    @Test
    void testPopulatePropertiesLocationDate_WithNonBLReleaseDateType_DoesNotSetLocationDate() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        DateType dateType = new DateType();
        dateType.setType("SomeOtherDateType");
        dateType.setValue("20231215");
        dateType.setFormat("CCYYMMDD");
        locationDetailsType.getDate().add(dateType);

        builder.populatePropertiesLocationDate(piBRHdrLocationType, locationDetailsType);

        assertNull(piBRHdrLocationType.getLocationDate());
    }

    @Test
    void testPopulatePropertiesLocationDate_WithUnsupportedFormat_DoesNotSetLocationDate() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        DateType dateType = new DateType();
        dateType.setType("BLReleaseDate");
        dateType.setValue("2023-12-15");
        dateType.setFormat("YYYY-MM-DD");
        locationDetailsType.getDate().add(dateType);

        builder.populatePropertiesLocationDate(piBRHdrLocationType, locationDetailsType);

        assertNull(piBRHdrLocationType.getLocationDate());
    }

    @Test
    void testPopulatePropertiesLocationDate_WithNullType_DoesNotSetLocationDate() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationDetailsType locationDetailsType = new LocationDetailsType();
        DateType dateType = new DateType();
        dateType.setType(null);
        dateType.setValue("20231215");
        dateType.setFormat("CCYYMMDD");
        locationDetailsType.getDate().add(dateType);

        builder.populatePropertiesLocationDate(piBRHdrLocationType, locationDetailsType);

        assertNull(piBRHdrLocationType.getLocationDate());
    }

    // Tests for populatePaymentTerm method

    @Test
    void testPopulatePaymentTerm_WithThirdPartyToPay_SetsThirdPartyToPay() {
        PIBRChargeType pibrChargeType = new PIBRChargeType();
        ChargeType chargeType = new ChargeType();
        chargeType.setFreightTerm("ThirdPartyToPay");

        builder.populatePaymentTerm(pibrChargeType, chargeType);

        assertEquals(PaymentTermValues.THIRD_PARTY_TO_PAY, pibrChargeType.getPaymentTerm());
    }

    // Tests for populateChargeType method

    @Test
    void testPopulateChargeType_WithAllCharges_SetsAllCharges() {
        PIBRChargeType pibrChargeType = new PIBRChargeType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType("AllCharges");

        builder.populateChargeType(pibrChargeType, chargeType);

        assertEquals(PIChargeTypeValues.ALL_CHARGES, pibrChargeType.getChargeType());
    }

    @Test
    void testPopulateChargeType_WithNullChargeType_DoesNotSetChargeType() {
        PIBRChargeType pibrChargeType = new PIBRChargeType();
        ChargeType chargeType = new ChargeType();
        chargeType.setChargeType(null);

        builder.populateChargeType(pibrChargeType, chargeType);

        assertNull(pibrChargeType.getChargeType());
    }

    // Tests for populatePropertiesLocationType method

    @Test
    void testPopulatePropertiesLocationType_WithBLReleaseOffice_SetsBLReleaseOffice() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationType locationType = new LocationType();
        locationType.setType(LocationTypeValues.BL_RELEASE_OFFICE.value());

        builder.populatePropertiesLocationType(piBRHdrLocationType, locationType);

        assertEquals(PIBRHdrLocationTypeValues.BL_RELEASE_OFFICE, piBRHdrLocationType.getLocationType());
    }

    @Test
    void testPopulatePropertiesLocationType_WithGoodsOrigin_SetsGoodsOrigin() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationType locationType = new LocationType();
        locationType.setType(LocationTypeValues.GOODS_ORIGIN.value());

        builder.populatePropertiesLocationType(piBRHdrLocationType, locationType);

        assertEquals(PIBRHdrLocationTypeValues.GOODS_ORIGIN, piBRHdrLocationType.getLocationType());
    }

    @Test
    void testPopulatePropertiesLocationType_WithPlaceOfPayment_SetsPlaceOfPayment() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();
        LocationType locationType = new LocationType();
        locationType.setType(LocationTypeValues.PLACE_OF_PAYMENT.value());

        builder.populatePropertiesLocationType(piBRHdrLocationType, locationType);

        assertEquals(PIBRHdrLocationTypeValues.PLACE_OF_PAYMENT, piBRHdrLocationType.getLocationType());
    }

    @Test
    void testPopulatePropertiesLocationType_WithNullLocationType_DoesNotSetLocationType() {
        PIBRHdrLocationType piBRHdrLocationType = new PIBRHdrLocationType();

        builder.populatePropertiesLocationType(piBRHdrLocationType, null);

        assertNull(piBRHdrLocationType.getLocationType());
    }

    // Tests for populateControlTotals method (tested via populateProperties)

    @Test
    void testPopulateControlTotals_WithNullControlTotals_DoesNotSetControlTotals() {
        bkHarmPropertiesType.setControlTotals(null);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNull(piBRPropertiesType.getControlTotals());
    }

    @Test
    void testPopulateControlTotals_WithValidEquipmentCount_SetsEquipmentCount() {
        ControlTotalsType controlTotals = new ControlTotalsType();
        controlTotals.setTotalEquipmentCount("10");
        bkHarmPropertiesType.setControlTotals(controlTotals);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getControlTotals());
        assertEquals(10L, piBRPropertiesType.getControlTotals().getTotalEquipmentCount());
    }

    @Test
    void testPopulateControlTotals_WithValidPackageCount_SetsPackageCount() {
        ControlTotalsType controlTotals = new ControlTotalsType();
        controlTotals.setTotalPackageCount("25");
        bkHarmPropertiesType.setControlTotals(controlTotals);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getControlTotals());
        assertEquals(25L, piBRPropertiesType.getControlTotals().getTotalPackageCount());
    }

    @Test
    void testPopulateControlTotals_WithGrossVolume_SetsGrossVolume() {
        ControlTotalsType controlTotals = new ControlTotalsType();
        MeasurementType volume = new MeasurementType();
        volume.setValue("100");
        volume.setUOM("MTQ"); // Supported UOM for volume
        controlTotals.setTotalGrossVolume(volume);
        bkHarmPropertiesType.setControlTotals(controlTotals);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getControlTotals());
        assertNotNull(piBRPropertiesType.getControlTotals().getTotalGrossVolume());
    }

    @Test
    void testPopulateControlTotals_WithGrossWeight_SetsGrossWeight() {
        ControlTotalsType controlTotals = new ControlTotalsType();
        MeasurementType weight = new MeasurementType();
        weight.setValue("1000");
        weight.setUOM("KGM");
        controlTotals.setTotalGrossWeight(weight);
        bkHarmPropertiesType.setControlTotals(controlTotals);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getControlTotals());
        assertNotNull(piBRPropertiesType.getControlTotals().getTotalGrossWeight());
    }

    @Test
    void testPopulateControlTotals_WithAllValues_SetsAllControlTotals() {
        ControlTotalsType controlTotals = new ControlTotalsType();
        controlTotals.setTotalEquipmentCount("10");
        controlTotals.setTotalPackageCount("25");
        MeasurementType volume = new MeasurementType();
        volume.setValue("100");
        volume.setUOM("MTQ"); // Supported UOM for volume
        controlTotals.setTotalGrossVolume(volume);
        MeasurementType weight = new MeasurementType();
        weight.setValue("1000");
        weight.setUOM("KGM"); // Supported UOM for weight
        controlTotals.setTotalGrossWeight(weight);
        bkHarmPropertiesType.setControlTotals(controlTotals);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(piBRPropertiesType.getControlTotals());
        assertEquals(10L, piBRPropertiesType.getControlTotals().getTotalEquipmentCount());
        assertEquals(25L, piBRPropertiesType.getControlTotals().getTotalPackageCount());
        assertNotNull(piBRPropertiesType.getControlTotals().getTotalGrossVolume());
        assertNotNull(piBRPropertiesType.getControlTotals().getTotalGrossWeight());
    }

    @Test
    void testPopulateControlTotals_WithInvalidEquipmentCount_HandlesNumberFormatException() {
        ControlTotalsType controlTotals = new ControlTotalsType();
        controlTotals.setTotalEquipmentCount("invalid");
        bkHarmPropertiesType.setControlTotals(controlTotals);

        assertDoesNotThrow(() -> builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO));
    }

    // Tests for populateServiceType method (tested via populateProperties)

    @Test
    void testPopulateServiceType_WithNullServiceType_DoesNotSetServiceType() {
        bkHarmPropertiesType.setServiceType(null);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNull(piBRPropertiesType.getServiceType());
    }

    @Test
    void testPopulateServiceType_WithFCLFCL_SetsFCLFCL() {
        bkHarmPropertiesType.setServiceType("FCLFCL");

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertEquals(PISOServiceTypeValues.FCLFCL, piBRPropertiesType.getServiceType());
    }

    @Test
    void testPopulateServiceType_WithLCLLCL_SetsLCLLCL() {
        bkHarmPropertiesType.setServiceType("LCLLCL");

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertEquals(PISOServiceTypeValues.LCLLCL, piBRPropertiesType.getServiceType());
    }

    @Test
    void testPopulateServiceType_WithUnknownServiceType_DoesNotSetServiceType() {
        bkHarmPropertiesType.setServiceType("UnknownService");

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNull(piBRPropertiesType.getServiceType());
    }

    // Tests for populateRequestedDocuments method (tested via populateProperties)

    @Test
    void testPopulateRequestedDocuments_WithNullBLDetails_DoesNotSetDocuments() {
        bkHarmPropertiesType.setBLDetails(null);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNull(bookingVO.getPartyRequestedDocument());
    }

    @Test
    void testPopulateRequestedDocuments_WithNullRequestedDocuments_DoesNotSetDocuments() {
        BLDetailsType blDetails = new BLDetailsType();
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNull(bookingVO.getPartyRequestedDocument());
    }

    @Test
    void testPopulateRequestedDocuments_WithEmptyDocumentList_DoesNotSetDocuments() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNull(bookingVO.getPartyRequestedDocument());
    }

    @Test
    void testPopulateRequestedDocuments_WithFreightedBLStatus_SetsFreightedStatus() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setBLStatus("Freighted");
        PartyType party = new PartyType();
        party.setRole("Shipper");
        doc.getRequestorCompany().add(party);
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertTrue(bookingVO.getPartyRequestedDocument().containsKey("Shipper"));
        assertEquals(BillOfLadingStatusTypeValues.FREIGHTED, 
                bookingVO.getPartyRequestedDocument().get("Shipper").get(0).getBLStatus());
    }

    @Test
    void testPopulateRequestedDocuments_WithNotFreightedBLStatus_SetsNotFreightedStatus() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setBLStatus("NotFreighted");
        PartyType party = new PartyType();
        party.setRole("Consignee");
        doc.getRequestorCompany().add(party);
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertEquals(BillOfLadingStatusTypeValues.NOT_FREIGHTED, 
                bookingVO.getPartyRequestedDocument().get("Consignee").get(0).getBLStatus());
    }

    @Test
    void testPopulateRequestedDocuments_WithBillOfLadingOriginal_SetsBLOriginalType() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setBLType("BillOfLadingOriginal");
        PartyType party = new PartyType();
        party.setRole("Shipper");
        doc.getRequestorCompany().add(party);
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertEquals(BillOfLadingTypeValues.BILL_OF_LADING_ORIGINAL, 
                bookingVO.getPartyRequestedDocument().get("Shipper").get(0).getBLType());
    }

    @Test
    void testPopulateRequestedDocuments_WithBillOfLadingCopy_SetsBLCopyType() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setBLType("BillOfLadingCopy");
        PartyType party = new PartyType();
        party.setRole("Shipper");
        doc.getRequestorCompany().add(party);
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertEquals(BillOfLadingTypeValues.BILL_OF_LADING_COPY, 
                bookingVO.getPartyRequestedDocument().get("Shipper").get(0).getBLType());
    }

    @Test
    void testPopulateRequestedDocuments_WithSeaWayBill_SetsSeaWayBillType() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setBLType("SeaWayBill");
        PartyType party = new PartyType();
        party.setRole("Shipper");
        doc.getRequestorCompany().add(party);
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertEquals(BillOfLadingTypeValues.SEA_WAY_BILL, 
                bookingVO.getPartyRequestedDocument().get("Shipper").get(0).getBLType());
    }

    @Test
    void testPopulateRequestedDocuments_WithHouseBillNumber_SetsHouseBillNumber() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setHouseBillNumber("HBL12345");
        PartyType party = new PartyType();
        party.setRole("Shipper");
        doc.getRequestorCompany().add(party);
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertEquals("HBL12345", bookingVO.getPartyRequestedDocument().get("Shipper").get(0).getHouseBillNumber());
    }

    @Test
    void testPopulateRequestedDocuments_WithQuantity_SetsQuantity() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setQuantity("5");
        PartyType party = new PartyType();
        party.setRole("Shipper");
        doc.getRequestorCompany().add(party);
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertEquals(5, bookingVO.getPartyRequestedDocument().get("Shipper").get(0).getQuantity());
    }

    @Test
    void testPopulateRequestedDocuments_WithInvalidQuantity_HandlesNumberFormatException() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setQuantity("invalid");
        PartyType party = new PartyType();
        party.setRole("Shipper");
        doc.getRequestorCompany().add(party);
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        assertDoesNotThrow(() -> builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO));
    }

    @Test
    void testPopulateRequestedDocuments_WithMultipleParties_AddsToSameRole() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        
        DocumentType doc1 = new DocumentType();
        doc1.setQuantity("2");
        PartyType party1 = new PartyType();
        party1.setRole("Shipper");
        doc1.getRequestorCompany().add(party1);
        
        DocumentType doc2 = new DocumentType();
        doc2.setQuantity("3");
        PartyType party2 = new PartyType();
        party2.setRole("Shipper");
        doc2.getRequestorCompany().add(party2);
        
        requestedDocs.getDocument().add(doc1);
        requestedDocs.getDocument().add(doc2);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertEquals(2, bookingVO.getPartyRequestedDocument().get("Shipper").size());
    }

    @Test
    void testPopulateRequestedDocuments_WithEmptyRequestorCompany_CreatesEmptyMap() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setQuantity("2");
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        // An empty HashMap is created even when requestor company is empty
        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertTrue(bookingVO.getPartyRequestedDocument().isEmpty());
    }

    @Test
    void testPopulateRequestedDocuments_WithEmptyPartyRole_CreatesEmptyMap() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        DocumentType doc = new DocumentType();
        doc.setQuantity("2");
        PartyType party = new PartyType();
        party.setRole("");
        doc.getRequestorCompany().add(party);
        requestedDocs.getDocument().add(doc);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        // An empty HashMap is created even when party role is empty
        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertTrue(bookingVO.getPartyRequestedDocument().isEmpty());
    }

    @Test
    void testPopulateRequestedDocuments_WithMultipleDifferentRoles_GroupsByRole() {
        BLDetailsType blDetails = new BLDetailsType();
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        
        DocumentType doc1 = new DocumentType();
        doc1.setQuantity("2");
        PartyType party1 = new PartyType();
        party1.setRole("Shipper");
        doc1.getRequestorCompany().add(party1);
        
        DocumentType doc2 = new DocumentType();
        doc2.setQuantity("3");
        PartyType party2 = new PartyType();
        party2.setRole("Consignee");
        doc2.getRequestorCompany().add(party2);
        
        requestedDocs.getDocument().add(doc1);
        requestedDocs.getDocument().add(doc2);
        blDetails.setRequestedDocuments(requestedDocs);
        bkHarmPropertiesType.setBLDetails(blDetails);

        builder.populateProperties(piBRPropertiesType, bkHarmPropertiesType, bookingVO);

        assertNotNull(bookingVO.getPartyRequestedDocument());
        assertEquals(2, bookingVO.getPartyRequestedDocument().size());
        assertTrue(bookingVO.getPartyRequestedDocument().containsKey("Shipper"));
        assertTrue(bookingVO.getPartyRequestedDocument().containsKey("Consignee"));
    }
}

