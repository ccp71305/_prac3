package com.inttra.mercury.booking.outbound.custom;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.outbound.services.PartyNameAddressFormatter;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class EdiCustomizationsTest {

    EdiCustomizations ediCustomizations = new EdiCustomizations();

    PartyNameAddressFormatter partyNameAddressFormatter = new PartyNameAddressFormatter();


    @Test
    public void testDiageoCustomization() {
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        BCReference shipmentID = BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue("000TestShipMentID").build();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);
        confirmPendingMessage.setReferences(Collections.singletonList(shipmentID));

        Assert.assertFalse(ediCustomizations.diageoCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList()));


        ConfirmPendingMessage confirmPendingMessage1 = new ConfirmPendingMessage();
        BCReference shipmentID2 = BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue("TestShipMentID").build();
        confirmPendingMessage1.setBookingState(BookingState.CONFIRM);
        confirmPendingMessage1.setReferences(Collections.singletonList(shipmentID2));

        Assert.assertTrue(ediCustomizations.diageoCustomization(confirmPendingMessage1, null, Collections.emptyList(), Collections.emptyList()));
    }

    @Test
    public void testHeinekenCustomization() {
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("HLCU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("USA")
                                .countryCodeValue("USA")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        Leg mainCarriage2 = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("CAN")
                                .countryCodeValue("CAN")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage, mainCarriage2));

        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .passThroughCode("325400")
                                        .build())
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));
        ediCustomizations.heinekenCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        Country firstStartLocationCountry = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        Assert.assertNotNull(firstStartLocationCountry);
        Assert.assertEquals(firstStartLocationCountry.getCountryCodeValue(), "00HAN");
    }

    @Test
    public void testDiageoCustomizationWithNoShipmentId() {
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        BCReference shipmentID = BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue(null).build();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);
        confirmPendingMessage.setReferences(Collections.singletonList(shipmentID));

        Assert.assertFalse(ediCustomizations.diageoOBConfirmSuppress(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList()));
    }

    @Test
    public void testDiageoCustomizationWithShipmentId() {
        // For Diageo DIAGEOSAS EDI shipment id not starting with '000' is not acceptable
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        BCReference shipmentID = BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue("DoesNotStartWith000").build();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);
        confirmPendingMessage.setReferences(Collections.singletonList(shipmentID));

        Assert.assertFalse(ediCustomizations.diageoOBConfirmSuppress(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList()));
    }

    @Test
    public void testDiageoCustomizationWithValidShipmentId() {
        // For Diageo DIAGEOSAS EDI shipment id starting with '000' is OK
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        BCReference shipmentID = BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue("000ShipmentId").build();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);
        confirmPendingMessage.setReferences(Collections.singletonList(shipmentID));

        Assert.assertTrue(ediCustomizations.diageoOBConfirmSuppress(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList()));
    }

    @Test
    public void testDiageoCustomizationWithInvalidState() {
        BookingRequestContract confirmPendingMessage = new BookingRequestContract();
        BRReference shipmentID = BRReference.builder().referenceType(BRReferenceType.ShipmentID).referenceValue(null).build();
        confirmPendingMessage.setBookingState(BookingState.REQUEST);
        confirmPendingMessage.setReferences(Collections.singletonList(shipmentID));

        Assert.assertTrue(ediCustomizations.diageoOBConfirmSuppress(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList()));
    }

     @Test
    public void testDiageoCustomizationWithInactiveState() {
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        BCReference shipmentID = BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue(null).build();
        confirmPendingMessage.setBookingState(BookingState.DECLINE);
        confirmPendingMessage.setReferences(Collections.singletonList(shipmentID));

        Assert.assertFalse(ediCustomizations.diageoOBConfirmSuppress(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList()));
    }

     @Test
    public void testSendOneCutOffDateInactiveState() {
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.DECLINE);

        LocationDate date = new LocationDate();
        date.setType(LocationDateType.ClosingDate);
        date.setDateFormat(DateFormat.CCYYMMDDHHMM);
        date.setDateValue("202108241122");

        Leg leg0 = Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .mode(TransportModeType.Rail_RoadTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .locationDates(Collections.singletonList(date))
                        .build())
                .build();

        Leg leg1 = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .mode(TransportModeType.MaritimeTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .locationDates(Collections.singletonList(date))
                        .build())
                .build();
        Leg leg2 = Leg.builder()
                .stage(TransportStageType.OnCarriage)
                .mode(TransportModeType.InLandWaterTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .locationDates(Collections.singletonList(date))
                        .build())
                .build();

        Leg leg3 = Leg.builder()
                .stage(TransportStageType.OnCarriage)
                .mode(TransportModeType.InlandWaterTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .locationDates(Collections.singletonList(date))
                        .build())
                .build();

        confirmPendingMessage.setTransportLegs(Arrays.asList(leg0, leg1, leg2, leg3));

        ediCustomizations.sendOneCutOffDate(confirmPendingMessage);

        Assert.assertEquals(confirmPendingMessage.getTransportLegs().size(), 4);
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().get(0).getStartLocation().getLocationDates().size(), 1);
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().get(1).getStartLocation().getLocationDates().size(), 1);
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().get(2).getStartLocation().getLocationDates().size(), 1);
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().get(3).getStartLocation().getLocationDates().size(), 1);
    }

    @Test
    public void testSendOneCutOffDate() {
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        LocationDate date = new LocationDate();
        date.setType(LocationDateType.ClosingDate);
        date.setDateFormat(DateFormat.CCYYMMDDHHMM);
        date.setDateValue("202108241122");

        Leg leg0 = Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .mode(TransportModeType.Rail_RoadTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .locationDates(Collections.singletonList(date))
                        .build())
                .build();

        Leg leg1 = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .mode(TransportModeType.MaritimeTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .locationDates(Collections.singletonList(date))
                        .build())
                .build();
        Leg leg2 = Leg.builder()
                .stage(TransportStageType.OnCarriage)
                .mode(TransportModeType.InLandWaterTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .locationDates(Collections.singletonList(date))
                        .build())
                .build();

        Leg leg3 = Leg.builder()
                .stage(TransportStageType.OnCarriage)
                .mode(TransportModeType.InlandWaterTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .locationDates(Collections.singletonList(date))
                        .build())
                .build();

        confirmPendingMessage.setTransportLegs(Arrays.asList(leg0, leg1, leg2, leg3));

        ediCustomizations.sendOneCutOffDate(confirmPendingMessage);

        Assert.assertEquals(confirmPendingMessage.getTransportLegs().size(), 4);
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().get(0).getStartLocation().getLocationDates().size(), 0);
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().get(1).getStartLocation().getLocationDates().size(), 1);
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().get(2).getStartLocation().getLocationDates().size(), 0);
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().get(3).getStartLocation().getLocationDates().size(), 0);
    }

    @Test
    public void testHeinekenTerminalCodeMapping_CMDU_PassThrough(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("CMDU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        // Full Drop Off HP with passthrough code 0003316033
        Equipment equipment = getEquipmentWithFullDropOffHaulagePartyAndPassThroughCode("CarrierCarrier", "BEANRD730");

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.heinekenCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        Country firstStartLocationCountry = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(firstStartLocationCountry).isNotNull();
        assertThat(firstStartLocationCountry.getCountryCodeValue()).isEqualTo("00730");
        assertThat(firstStartLocationCountry.getCountryName()).isEqualTo("Antwerp Container Terminal Q730 Antwerpsebaan 57 2040 Antwerpen BE");
    }

    @Test
    public void testHeinekenTerminalCodeMultiMatch_(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("CMDU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        // Full Drop Off with passthrough code 0000003811
        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("MPET 1718")
                                        .passThroughCode("BEANRD718")
                                        .address(Address.builder()
                                                .unstructuredAddress01("SINT ANTONIUSWEG")
                                                .unstructuredAddress02("KAAI 1718")
                                                .unstructuredAddress04("ANTWERPEN")
                                                .postalCode("9130")
                                                .build())
                                        .build())
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.heinekenCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        Country mcLocationCountry = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(mcLocationCountry).isNotNull();
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo("01718");
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("MPET 1718 SINT ANTONIUSWEG KAAI 1718 ANTWERPEN 9130");

    }

    @Test
    public void testHeinekenTerminalCodeMultiMatch_NLRTMDDDE(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("CMDU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        // Full Drop Off with passthrough code 0000003811
        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .passThroughCode("NLRTMDDDE")
                                        .partyName1("DEDICATED DELTA SOUTH TERMINAL")
                                        .address(Address.builder()
                                                .unstructuredAddress01("EUROPAWEG 875,")
                                                .unstructuredAddress02("3199 LD MAASVLAKTE ROTTERDAM")
                                                .unstructuredAddress03("NETHERLANDS")
                                                .unstructuredAddress04("ROTTERDAM")
                                                .postalCode("3199")
                                                .build())
                                        .build())
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.heinekenCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        Country mcLocationCountry = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(mcLocationCountry).isNotNull();
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo("00DDE");
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("DEDICATED DELTA SOUTH TERMINAL EUROPAWEG 875, 3199 LD MAASVLAKTE ROTTE");

    }

    @Test
    public void testHeinekenTerminalCode_EGLV(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("EGLV")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        // Full Drop Off with passthrough code 0000003811
        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("EUROMAX TERMINAL ROTTERDAM")
                                        .address(Address.builder()
                                                .unstructuredAddress01("MAASVLAKTEWEG 951")
                                                .postalCode("3199 LZ")
                                                .build())
                                        .build())
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.heinekenCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        Country mcLocationCountry = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(mcLocationCountry).isNotNull();
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo("00EMX");
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("EUROMAX TERMINAL ROTTERDAM MAASVLAKTEWEG 951 3199 LZ");

    }


    @Test
    public void testHeinekenTerminalCodeMSCU_noPassthroughMapping(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MSCU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        // Full Drop Off with passthrough code 0000003811
        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .passThroughCode("350607")
                                        .partyName1("HUTCHISON PORTS DELTA II")
                                        /*.address(Address.builder()
                                                .unstructuredAddress01("HPD II")
                                                .unstructuredAddress02("COLORADOWEG 50")
                                                .unstructuredAddress03("3199 LA MAASVLAKTE RT")
                                                .unstructuredAddress04("NETHERLANDS")
                                                .build())*/
                                        .build())
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.heinekenCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        Country mcLocationCountry = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(mcLocationCountry).isNotNull();
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo("0APME");
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("HUTCHISON PORTS DELTA II");

    }

     @Test
    public void testConvertToConfirmNotCarrStatus(){
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        ediCustomizations.convertToConfirm(contract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(contract.getBookingState()).isEqualTo(BookingState.REQUEST);
    }

     @Test
    public void testConvertToConfirmNullState(){
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(null);
        contract.setBookingResponseType(BookingResponseType.ConditionallyAccepted);

        ediCustomizations.convertToConfirm(contract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(contract.getBookingResponseType()).isEqualTo(BookingResponseType.ConditionallyAccepted);
    }

     @Test
    public void testConvertToConfirmWrongState(){
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.REQUEST);//invalid condition
        contract.setBookingResponseType(BookingResponseType.ConditionallyAccepted);

        ediCustomizations.convertToConfirm(contract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(contract.getBookingResponseType()).isEqualTo(BookingResponseType.ConditionallyAccepted);
    }


    @Test
    public void testConvertToConfirm(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingResponseType(BookingResponseType.ConditionallyAccepted);
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        ediCustomizations.convertToConfirm(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        assertThat(confirmPendingMessage.getBookingResponseType()).isNotNull();
        assertThat(confirmPendingMessage.getBookingResponseType()).isEqualTo(BookingResponseType.Accepted);
    }

    @Test
    public void testConvertToConfirmDiffRespType(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingResponseType(BookingResponseType.Pending);
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        ediCustomizations.convertToConfirm(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        assertThat(confirmPendingMessage.getBookingResponseType()).isNotNull();
        assertThat(confirmPendingMessage.getBookingResponseType()).isEqualTo(BookingResponseType.Pending);
    }

    @Test
    public void testMultiMainCarriageOnlyCustomization(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "SINGAPORE", "SG");
        Leg mainCarriage3 = getLeg(TransportStageType.MainCarriage, "INDIA", "IN");
        Leg mainCarriage4 = getLeg(TransportStageType.MainCarriage, "AUSTRALIA", "AU");

        bookingRequestContract.setTransportLegs(new LinkedList<>(Arrays.asList(mainCarriage1, mainCarriage2,mainCarriage3,mainCarriage4)));

        ediCustomizations.transportLegCustomization(bookingRequestContract, null, Collections.emptyList(), Collections.emptyList());

        int size = bookingRequestContract.getTransportLegs().size();

        assertThat(bookingRequestContract.getTransportLegs()).isNotNull();
        assertThat(size).isEqualTo(2);
        assertThat(bookingRequestContract.getTransportLegs().get(0).getStartLocation().getCountry().getCountryName()).isEqualTo("USA");
        assertThat(bookingRequestContract.getTransportLegs().get(1).getStartLocation().getCountry().getCountryName()).isEqualTo("AUSTRALIA");
    }

    @Test
    public void testTwoMainCarriageOnlyCustomization(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "SINGAPORE", "SG");

        bookingRequestContract.setTransportLegs(new LinkedList<>(Arrays.asList(mainCarriage1, mainCarriage2)));

        ediCustomizations.transportLegCustomization(bookingRequestContract, null, Collections.emptyList(), Collections.emptyList());

        int size = bookingRequestContract.getTransportLegs().size();

        assertThat(bookingRequestContract.getTransportLegs()).isNotNull();
        assertThat(size).isEqualTo(2);
        assertThat(bookingRequestContract.getTransportLegs().get(0).getStartLocation().getCountry().getCountryName()).isEqualTo("USA");
        assertThat(bookingRequestContract.getTransportLegs().get(1).getStartLocation().getCountry().getCountryName()).isEqualTo("SINGAPORE");
    }


    @Test
    public void testTransportLegCustomization(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        Leg carriage0 = getLeg(TransportStageType.PreCarriage, "USA", "USA");
        Leg carriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg carriage2 = getLeg(TransportStageType.PreCarriage, "INDIA", "IN");
        Leg carriage3 = getLeg(TransportStageType.MainCarriage, "SINGAPORE", "SG");
        Leg carriage4 = getLeg(TransportStageType.OnCarriage, "CANADA", "CA");
        Leg carriage5 = getLeg(TransportStageType.MainCarriage, "AUSTRALIA", "AU");
        Leg carriage6 = getLeg(TransportStageType.OnCarriage, "INDIA", "IN");
        bookingRequestContract.setTransportLegs(new LinkedList<>(Arrays.asList(carriage0,carriage1, carriage2,carriage3,carriage4,carriage5,carriage6)));

        ediCustomizations.transportLegCustomization(bookingRequestContract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(bookingRequestContract.getTransportLegs()).isNotNull();
        assertThat(bookingRequestContract.getTransportLegs().size()).isEqualTo(6);
        List<Leg> mcLegs = bookingRequestContract.getTransportLegs().stream().filter(leg-> leg.getStage()==TransportStageType.MainCarriage).collect(Collectors.toList());

        assertThat(mcLegs).isNotNull();
        assertThat(mcLegs).isNotEmpty();
        assertThat(mcLegs.size()).isEqualTo(2);
        assertThat(mcLegs.get(0).getStartLocation().getCountry().getCountryName()).isEqualTo("USA");
        assertThat(mcLegs.get(1).getStartLocation().getCountry().getCountryName()).isEqualTo("AUSTRALIA");
    }

    @Test
    public void testNoMainCarriageTransportLegCustomization(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        Leg carriage1 = getLeg(TransportStageType.PreCarriage, "INDIA", "IN");
        Leg carriage2 = getLeg(TransportStageType.OnCarriage, "CANADA", "CA");

        bookingRequestContract.setTransportLegs(new LinkedList<>(Arrays.asList(carriage1, carriage2)));

        ediCustomizations.transportLegCustomization(bookingRequestContract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(bookingRequestContract.getTransportLegs()).isNotNull();
        assertThat(bookingRequestContract.getTransportLegs().size()).isEqualTo(2);
        List<Leg> mcLegs = bookingRequestContract.getTransportLegs().stream().filter(leg-> leg.getStage()==TransportStageType.MainCarriage).collect(Collectors.toList());
        assertThat(mcLegs).isEmpty();
    }

    @Test
    public void testOneMainCarriageTransportLegCustomization(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        Leg carriage2 = getLeg(TransportStageType.PreCarriage, "INDIA", "IN");
        Leg carriage3 = getLeg(TransportStageType.MainCarriage, "SINGAPORE", "SG");
        Leg carriage4 = getLeg(TransportStageType.OnCarriage, "CANADA", "CA");

        bookingRequestContract.setTransportLegs(new LinkedList<>(Arrays.asList(carriage2,carriage3,carriage4)));

        ediCustomizations.transportLegCustomization(bookingRequestContract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(bookingRequestContract.getTransportLegs()).isNotNull();
        assertThat(bookingRequestContract.getTransportLegs().size()).isEqualTo(3);
        List<Leg> mcLegs = bookingRequestContract.getTransportLegs().stream().filter(leg-> leg.getStage()==TransportStageType.MainCarriage).collect(Collectors.toList());

        assertThat(mcLegs).isNotNull();
        assertThat(mcLegs).isNotEmpty();
        assertThat(mcLegs.size()).isEqualTo(1);
        assertThat(mcLegs.get(0).getStartLocation().getCountry().getCountryName()).isEqualTo("SINGAPORE");
    }


    @Test
    public void testBookingState(){
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);

        Leg carriage2 = getLeg(TransportStageType.PreCarriage, "INDIA", "IN");
        Leg carriage3 = getLeg(TransportStageType.MainCarriage, "SINGAPORE", "SG");
        Leg carriage4 = getLeg(TransportStageType.MainCarriage, "CANADA", "CA");
        Leg carriage5 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg carriage6 = getLeg(TransportStageType.OnCarriage, "CANADA", "CA");

        contract.setTransportLegs(new LinkedList<>(Arrays.asList(carriage2,carriage3,carriage4,carriage5,carriage6)));

        ediCustomizations.transportLegCustomization(contract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(contract.getTransportLegs()).isNotNull();
        assertThat(contract.getTransportLegs().size()).isEqualTo(5);
        List<Leg> mcLegs = contract.getTransportLegs().stream().filter(leg-> leg.getStage()==TransportStageType.MainCarriage).collect(Collectors.toList());

        assertThat(mcLegs).isNotNull();
        assertThat(mcLegs).isNotEmpty();
        assertThat(mcLegs.size()).isEqualTo(3);
        assertThat(mcLegs.get(0).getStartLocation().getCountry().getCountryName()).isEqualTo("SINGAPORE");
    }


    @Test
    public void testEGLVAddressWithPostalCode(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("EGLV")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        // Full Drop Off with passthrough code 0000003811
        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("EUROMAX TERMINAL ROTTERDAM")
                                        .address(Address.builder()
                                                .unstructuredAddress01("MAASVLAKTEWEG 951")
                                                .postalCode("3199 LZ")
                                                .build())
                                        .build())
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.heinekenCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        Country mcLocationCountry = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(mcLocationCountry).isNotNull();
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo("00EMX");
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("EUROMAX TERMINAL ROTTERDAM MAASVLAKTEWEG 951 3199 LZ");

    }

    @Test
    public void testHDMUAddressTrim(){

        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("HDMU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        // Full Drop Off with passthrough code 0000003811
        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("ECT DELTA TERMINAL")
                                        .address(Address.builder()
                                                .unstructuredAddress01("EUROPAWEG 875 -3199 LD ROTTERDAM (M")
                                                .unstructuredAddress02("3000 HJ ROTTERDAM")
                                                .build())
                                        .build())
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.heinekenCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        Country mcLocationCountry = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(mcLocationCountry).isNotNull();
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo("00DDE");
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("ECT DELTA TERMINAL EUROPAWEG 875 -3199 LD ROTTERDAM (M 3000 HJ ROTTERD");

    }

    @Test
    public void testAddressFormatting(){

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId("802442").build());
        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("CMDU")
                .build();

        confirm.setParties(Collections.singletonList(carrier));

        TransactionParty haulageParty = TransactionParty.builder()
                .partyRole(PartyRole.FullDropOFF.toString())
                .partyName1("ECT DELTA DDN")
                .passThroughCode("0000042184")
                .address(Address.builder()
                        .unstructuredAddress01("EUROPAWEG 875,")
                        .unstructuredAddress02("3199 LD MAASVLAKTE ROTTERDAM")
                        .unstructuredAddress03("YYYY")
                        .unstructuredAddress04("XXXX")
                        .postalCode("3199 LD")
                        .build())
                .build();

        HaulageDate haulageDate = new HaulageDate("20201029", DateFormat.CCYYMMDD, HaulageDateType.EmptyPickupDate);
        HaulagePoint haulagePoint = HaulagePoint.builder().haulageParty(haulageParty).dates(Arrays.asList(haulageDate)).build();
        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder().points(Arrays.asList(haulagePoint)).build())
                .build();
        confirm.setEquipments(Arrays.asList(equipment));

        partyNameAddressFormatter.formatPartyAddressGeneralComments(confirm);
        Assert.assertTrue(haulageParty.getAddress().getUnstructuredAddress01().equals("EUROPAWEG 875, 3199 LD MAASVLAKTE"));


        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirm.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        ediCustomizations.heinekenCustomization(confirm,null,null,null);

        Country mcLocationCountry = confirm.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(mcLocationCountry).isNotNull();
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo(null);
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("ECT DELTA DDN EUROPAWEG 875, 3199 LD MAASVLAKTE ROTTERDAM YYYY XXXX 31");


    }


    @Test
    public void testAddressFormattingStrInput() throws IOException {

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.addTransactionParty(TransactionParty.builder().partyRole(String.valueOf(PartyRole.Booker)).partyINTTRACompanyId("802442").build());
        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("HLCU")
                .build();

        confirm.setParties(Collections.singletonList(carrier));

     /*   TransactionParty haulageParty = TransactionParty.builder()
                .partyRole(PartyRole.FullDropOFF.toString())
                .partyName1("ECT DELTA DDN")
                .passThroughCode("0000042184")
                .address(Address.builder()
                        .unstructuredAddress01("EUROPAWEG 875,")
                        .unstructuredAddress02("3199 LD MAASVLAKTE ROTTERDAM")
                        .unstructuredAddress03("YYYY")
                        .unstructuredAddress04("XXXX")
                        .postalCode("3199 LD")
                        .build())
                .build();*/

        String json = "{" +
                "\"partyName1\": \"UNIPORT MULTIPURPOSE TERMINALS BV\"," +
                "\"passThroughCode\": \"XXXXXX\"," +
                "\"address\": {" +
                "\"unstructuredAddress01\": \"ZALTBOMMELSTRAAT 10\"," +
                "\"unstructuredAddress02\": \"WAALHAVEN PIER 7\"," +
                "\"unstructuredAddress03\": \"ROTTERDAM\"" +
                "}," +
                "\"partyRole\": \"FullDropOFF\"" +
                "}";
        ObjectMapper mapper = new ObjectMapper();
        TransactionParty haulageParty = mapper.readValue(json, TransactionParty.class);

        HaulageDate haulageDate = new HaulageDate("20201029", DateFormat.CCYYMMDD, HaulageDateType.EmptyPickupDate);
        HaulagePoint haulagePoint = HaulagePoint.builder().haulageParty(haulageParty).dates(Arrays.asList(haulageDate)).build();
        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder().points(Arrays.asList(haulagePoint)).build())
                .build();
        confirm.setEquipments(Arrays.asList(equipment));

        partyNameAddressFormatter.formatPartyAddressGeneralComments(confirm);
        Assert.assertTrue(haulageParty.getAddress().getUnstructuredAddress01().equals("ZALTBOMMELSTRAAT 10 WAALHAVEN PIER "));


        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirm.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        ediCustomizations.heinekenCustomization(confirm, null, null, null);

        Country mcLocationCountry = confirm.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(mcLocationCountry).isNotNull();
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo("00HAN");
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("UNIPORT MULTIPURPOSE TERMINALS BV ZALTBOMMELSTRAAT 10 WAALHAVEN PIER  ");

    }

    private Equipment getEquipmentWithFullDropOffHaulagePartyAndPassThroughCode(String haulageArrangement, String passThroughCode) {
        return Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement(haulageArrangement)
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .passThroughCode(passThroughCode)
                                        .build())
                                .build()))
                        .build())
                .build();
    }

    private Leg getLeg(TransportStageType transportStageType, String countryName, String countryCode) {
        return Leg.builder()
                .stage(transportStageType)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName(countryName)
                                .countryCodeValue(countryCode)
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
    }


    @Test
    public void testMainCarriageCustomization(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        Leg carriage0 = getLeg(TransportStageType.PreCarriage, "USA", "USA");
        Leg carriage1 = buildCarriage(TransportStageType.MainCarriage, "USA", "USA","INDIA","IN");
        Leg carriage2 = getLeg(TransportStageType.PreCarriage, "INDIA", "IN");
        Leg carriage3 = buildCarriage(TransportStageType.MainCarriage, "SINGAPORE", "SG","USA","USA");
        Leg carriage4 = getLeg(TransportStageType.OnCarriage, "CANADA", "CA");
        Leg carriage5 = buildCarriage(TransportStageType.MainCarriage, "INDIA","IN","AUSTRALIA", "AU");
        Leg carriage6 = getLeg(TransportStageType.OnCarriage, "INDIA", "IN");
        bookingRequestContract.setTransportLegs(new LinkedList<>(Arrays.asList(carriage0,carriage1, carriage2,carriage3,carriage4,carriage5,carriage6)));

        ediCustomizations.mainCarriageCustomization(bookingRequestContract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(bookingRequestContract.getTransportLegs()).isNotNull();
        assertThat(bookingRequestContract.getTransportLegs().size()).isEqualTo(5);
        List<Leg> mcLegs = bookingRequestContract.getTransportLegs().stream().filter(leg-> leg.getStage()==TransportStageType.MainCarriage).collect(Collectors.toList());

        assertThat(mcLegs).isNotNull();
        assertThat(mcLegs).isNotEmpty();
        assertThat(mcLegs.size()).isEqualTo(1);
        assertThat(mcLegs.get(0).getStartLocation().getCountry().getCountryName()).isEqualTo("USA");
        assertThat(mcLegs.get(0).getEndLocation().getCountry().getCountryName()).isEqualTo("AUSTRALIA");
    }


    @Test
    public void testSingleMainCarriageCustomization(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        Leg carriage0 = getLeg(TransportStageType.PreCarriage, "USA", "USA");
        Leg carriage1 = buildCarriage(TransportStageType.MainCarriage, "USA", "USA","INDIA","IN");
        Leg carriage2 = getLeg(TransportStageType.PreCarriage, "INDIA", "IN");
        Leg carriage4 = getLeg(TransportStageType.OnCarriage, "CANADA", "CA");
        Leg carriage6 = getLeg(TransportStageType.OnCarriage, "INDIA", "IN");
        bookingRequestContract.setTransportLegs(new LinkedList<>(Arrays.asList(carriage0,carriage1, carriage2,carriage4,carriage6)));

        ediCustomizations.mainCarriageCustomization(bookingRequestContract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(bookingRequestContract.getTransportLegs()).isNotNull();
        assertThat(bookingRequestContract.getTransportLegs().size()).isEqualTo(5);
        List<Leg> mcLegs = bookingRequestContract.getTransportLegs().stream().filter(leg-> leg.getStage()==TransportStageType.MainCarriage).collect(Collectors.toList());

        assertThat(mcLegs).isNotNull();
        assertThat(mcLegs).isNotEmpty();
        assertThat(mcLegs.size()).isEqualTo(1);
        assertThat(mcLegs.get(0).getStartLocation().getCountry().getCountryName()).isEqualTo("USA");
        assertThat(mcLegs.get(0).getEndLocation().getCountry().getCountryName()).isEqualTo("INDIA");
    }

    @Test
    public void testNoMainCarriageCustomization(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        Leg carriage0 = getLeg(TransportStageType.PreCarriage, "USA", "USA");
       // Leg carriage1 = buildCarriage(TransportStageType.MainCarriage, "USA", "USA","INDIA","IN");
        Leg carriage2 = getLeg(TransportStageType.PreCarriage, "INDIA", "IN");
        Leg carriage4 = getLeg(TransportStageType.OnCarriage, "CANADA", "CA");
        Leg carriage6 = getLeg(TransportStageType.OnCarriage, "INDIA", "IN");
        bookingRequestContract.setTransportLegs(new LinkedList<>(Arrays.asList(carriage0, carriage2,carriage4,carriage6)));

        ediCustomizations.mainCarriageCustomization(bookingRequestContract, null, Collections.emptyList(), Collections.emptyList());

        assertThat(bookingRequestContract.getTransportLegs()).isNotNull();
        assertThat(bookingRequestContract.getTransportLegs().size()).isEqualTo(4);
        List<Leg> mcLegs = bookingRequestContract.getTransportLegs().stream().filter(leg-> leg.getStage()==TransportStageType.MainCarriage).collect(Collectors.toList());

        assertThat(mcLegs.size()).isEqualTo(0);
    }

    private Leg buildCarriage(TransportStageType transportStageType, String startCountryName, String startCountryCode,String endCoutryName,String endCountryCode) {
        return Leg.builder()
                .stage(transportStageType)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName(startCountryName)
                                .countryCodeValue(startCountryCode)
                                .countryCodeType(CountryCodeType.ISO)
                                .build()).build())

                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDischarge)
                        .country(Country.builder()
                                .countryName(endCoutryName)
                                .countryCodeValue(endCountryCode)
                                .countryCodeType(CountryCodeType.ISO)
                                .build()).build())
                .build();
    }


    @Test
    public void testHeinekenNoSCACMapping(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MOLU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        // Full Drop Off with passthrough code 0000003811
        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("ABCD CARRIER COMPANY")
                                        .address(Address.builder()
                                                .unstructuredAddress01("ABCD ADDR1")
                                                .unstructuredAddress02("ABCD ADDR2")
                                                .street01("ABCD STRT1")
                                                .postalCode("1234 NY")
                                                .build())
                                        .build())
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.heinekenCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        Country mcLocationCountry = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .map(Location::getCountry)
                .orElse(null);

        assertThat(mcLocationCountry).isNotNull();
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo(null);
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("ABCD CARRIER COMPANY ABCD ADDR1 ABCD ADDR2 ABCD STRT1 1234 NY");

    }


    @Test
    public void testClosingDateCustomization(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MOLU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("ABCD CARRIER COMPANY")
                                        .address(Address.builder()
                                                .unstructuredAddress01("ABCD ADDR1")
                                                .unstructuredAddress02("ABCD ADDR2")
                                                .street01("ABCD STRT1")
                                                .postalCode("1234 NY")
                                                .build())
                                        .build())
                                        .dates(Collections.singletonList(new HaulageDate("20230714", DateFormat.CCYYMMDD,HaulageDateType.ClosingDate)))
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.closingDateCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

       Location mc1StartLocation = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage))
                .findFirst()
                .map(TransportLeg::getStartLocation)
                .orElse(null);

        assertThat(mc1StartLocation).isNotNull();
        assertThat(mc1StartLocation.getLocationDates()).isNotNull();
        assertThat(mc1StartLocation.getLocationDates().stream().filter(locationDate->locationDate.getType() == LocationDateType.ClosingDate).findFirst().isPresent()).isTrue();
        assertThat(mc1StartLocation.getLocationDates().stream().filter(locationDate->locationDate.getType() == LocationDateType.ClosingDate).findFirst().get().getDateValue().equals("20230714")).isTrue();
        assertThat(mc1StartLocation.getLocationDates().stream().filter(locationDate->locationDate.getType() == LocationDateType.ClosingDate).findFirst().get().getDateFormat() == DateFormat.CCYYMMDD).isTrue();


    }


    @Test
    public void testMCClosingDateExists(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MOLU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");

        mainCarriage2.getStartLocation().setLocationDates(Collections.singletonList(new LocationDate(LocationDateType.ClosingDate,"20230715231433",DateFormat.CCYYMMDDHHMMSS)));

        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("ABCD CARRIER COMPANY")
                                        .address(Address.builder()
                                                .unstructuredAddress01("ABCD ADDR1")
                                                .unstructuredAddress02("ABCD ADDR2")
                                                .street01("ABCD STRT1")
                                                .postalCode("1234 NY")
                                                .build())
                                        .build())
                                .dates(Collections.singletonList(new HaulageDate("20230714", DateFormat.CCYYMMDD,HaulageDateType.ClosingDate)))
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.closingDateCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        List<TransportLeg> mcLegs = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage)).collect(Collectors.toList());

        List<LocationDate> closingDates = new ArrayList<>();


        for(TransportLeg leg: mcLegs) {
            if(leg.getStartLocation().getLocationDates()!=null){
                closingDates.addAll(leg.getStartLocation().getLocationDates());
            }

        }


        assertThat(closingDates).isNotNull();
        assertThat(closingDates.size() == 1).isTrue();
        assertThat(closingDates.stream().filter(dt->dt.getType()==LocationDateType.ClosingDate).findAny().isPresent()).isTrue();
        assertThat(closingDates.get(0).getDateValue().equals("20230715231433")).isTrue();
        assertThat(closingDates.get(0).getDateFormat() == DateFormat.CCYYMMDDHHMMSS).isTrue();

    }


    @Test
    public void testNoClosingDateExists(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MOLU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");


        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("ABCD CARRIER COMPANY")
                                        .address(Address.builder()
                                                .unstructuredAddress01("ABCD ADDR1")
                                                .unstructuredAddress02("ABCD ADDR2")
                                                .street01("ABCD STRT1")
                                                .postalCode("1234 NY")
                                                .build())
                                        .build())
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Collections.singletonList(equipment));

        ediCustomizations.closingDateCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        List<TransportLeg> mcLegs = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage)).collect(Collectors.toList());

        List<LocationDate> closingDates = new ArrayList<>();


        for(TransportLeg leg: mcLegs) {
            if(leg.getStartLocation().getLocationDates()!=null){
                closingDates.addAll(leg.getStartLocation().getLocationDates());
            }

        }


        assertThat(closingDates.size()==0).isTrue();

    }

    @Test
    public void testMultiClosingDateExists(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MOLU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");


        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("ABCD CARRIER COMPANY")
                                        .address(Address.builder()
                                                .unstructuredAddress01("ABCD ADDR1")
                                                .unstructuredAddress02("ABCD ADDR2")
                                                .street01("ABCD STRT1")
                                                .postalCode("1234 NY")
                                                .build())
                                        .build())
                                .dates(Collections.singletonList(new HaulageDate("20230714", DateFormat.CCYYMMDD,HaulageDateType.ClosingDate)))
                                .build()))
                        .build())
                .build();

        Equipment equipment2 = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("EFGH CARRIER COMPANY")
                                        .address(Address.builder()
                                                .unstructuredAddress01("EFGH ADDR1")
                                                .unstructuredAddress02("EFGH ADDR2")
                                                .street01("EFGH STRT1")
                                                .postalCode("5678 NY")
                                                .build())
                                        .build())
                                .dates(Collections.singletonList(new HaulageDate("20230711", DateFormat.CCYYMMDD,HaulageDateType.ClosingDate)))
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Arrays.asList(equipment,equipment2));

        ediCustomizations.closingDateCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        List<TransportLeg> mcLegs = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage)).collect(Collectors.toList());

        List<LocationDate> closingDates = new ArrayList<>();


        for(TransportLeg leg: mcLegs) {
            if(leg.getStartLocation().getLocationDates()!=null){
                closingDates.addAll(leg.getStartLocation().getLocationDates());
            }

        }


        assertThat(closingDates).isNotNull();
        Assert.assertTrue(closingDates.size() == 1);
        assertThat(closingDates.stream().filter(dt->dt.getType()==LocationDateType.ClosingDate).findAny().isPresent()).isTrue();
        assertThat(closingDates.get(0).getDateValue().equals("20230714")).isTrue();
        assertThat(closingDates.get(0).getDateFormat() == DateFormat.CCYYMMDD).isTrue();

    }

    @Test
    public void testSecondEquipClosingDateExists(){
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MOLU")
                .build();

        confirmPendingMessage.setParties(Collections.singletonList(carrier));

        Leg mainCarriage1 = getLeg(TransportStageType.MainCarriage, "USA", "USA");
        Leg mainCarriage2 = getLeg(TransportStageType.MainCarriage, "CAN", "CAN");


        confirmPendingMessage.setTransportLegs(Arrays.asList(mainCarriage1, mainCarriage2));

        Equipment equipment = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("ABCD CARRIER COMPANY")
                                        .address(Address.builder()
                                                .unstructuredAddress01("ABCD ADDR1")
                                                .unstructuredAddress02("ABCD ADDR2")
                                                .street01("ABCD STRT1")
                                                .postalCode("1234 NY")
                                                .build())
                                        .build())
                                .build()))
                        .build())
                .build();

        Equipment equipment2 = Equipment.builder()
                .haulage(EquipmentHaulage.builder()
                        .arrangement("CarrierCarrier")
                        .points(Collections.singletonList(HaulagePoint.builder()
                                .haulageParty(TransactionParty.builder()
                                        .partyRole(PartyRole.FullDropOFF.toString())
                                        .partyName1("EFGH CARRIER COMPANY")
                                        .address(Address.builder()
                                                .unstructuredAddress01("EFGH ADDR1")
                                                .unstructuredAddress02("EFGH ADDR2")
                                                .street01("EFGH STRT1")
                                                .postalCode("5678 NY")
                                                .build())
                                        .build())
                                .dates(Collections.singletonList(new HaulageDate("20230711", DateFormat.CCYYMMDD,HaulageDateType.ClosingDate)))
                                .build()))
                        .build())
                .build();

        confirmPendingMessage.setEquipments(Arrays.asList(equipment,equipment2));

        ediCustomizations.closingDateCustomization(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());

        List<TransportLeg> mcLegs = confirmPendingMessage.calcTrasnportLegs().stream()
                .filter(f -> f.getStage().equals(TransportStageType.MainCarriage)).collect(Collectors.toList());

        List<LocationDate> closingDates = new ArrayList<>();


        for(TransportLeg leg: mcLegs) {
            if(leg.getStartLocation().getLocationDates()!=null){
                closingDates.addAll(leg.getStartLocation().getLocationDates());
            }

        }


        assertThat(closingDates).isNotNull();
        Assert.assertTrue(closingDates.size() == 1);
        assertThat(closingDates.stream().filter(dt->dt.getType()==LocationDateType.ClosingDate).findAny().isPresent()).isTrue();
        assertThat(closingDates.get(0).getDateValue().equals("20230711")).isTrue();
        assertThat(closingDates.get(0).getDateFormat() == DateFormat.CCYYMMDD).isTrue();

    }

    @Test
    public void testBookingOfficeCustomizationOverwrite(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MOLU")
                .build();

        bookingRequestContract.setParties(Collections.singletonList(carrier));
        Location l1 = Location.builder().locationType(LocationType.PlaceOfReceipt)
                .country(Country.builder().countryCodeType(CountryCodeType.ISO).countryCodeValue("US").countryName("UNITED STATES").build())
                .city("New York")
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("USNYC").build();

        Location l2 = Location.builder().locationType(LocationType.BookingOffice)
                .country(Country.builder().countryCodeType(CountryCodeType.ISO).countryCodeValue("US").countryName("UNITED STATES").build())
                .city("New York")
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("USNYC").build();

        List<Location> locs = new ArrayList<>();
        locs.add(l1);
        locs.add(l2);

        bookingRequestContract.setTransactionLocations(locs);

        ediCustomizations.bookingOfficeCustomization(bookingRequestContract,null,Collections.emptyList(), Collections.emptyList());

        Location bookingOff = bookingRequestContract.getTransactionLocations().stream().filter(loc->loc.getLocationType()==LocationType.BookingOffice).findFirst().orElse(null);


        assertThat(bookingOff).isNotNull();
        Assert.assertTrue(bookingOff.getCountry().getCountryCodeValue().equalsIgnoreCase("GB"));
        Assert.assertTrue(bookingOff.getCountry().getCountryCodeType()==CountryCodeType.ISO);
        Assert.assertTrue(bookingOff.getCountry().getCountryName().equalsIgnoreCase("UNITED KINGDOM"));
        Assert.assertTrue(bookingOff.getIdentifierValue().equalsIgnoreCase("GBLIB"));
        Assert.assertTrue(bookingOff.getIdentifierType()==LocationIdentifierType.UNLOC);
        Assert.assertTrue(bookingOff.getCity().equalsIgnoreCase("Liverpool Bay Terminal"));

        Location plor = bookingRequestContract.getTransactionLocations().stream().filter(loc->loc.getLocationType()==LocationType.PlaceOfReceipt).findFirst().orElse(null);

        assertThat(plor).isNotNull();
        Assert.assertTrue(plor.getCountry().getCountryCodeValue().equalsIgnoreCase("US"));
        Assert.assertTrue(plor.getCountry().getCountryCodeType()==CountryCodeType.ISO);
        Assert.assertTrue(plor.getCountry().getCountryName().equalsIgnoreCase("UNITED STATES"));
        Assert.assertTrue(plor.getIdentifierValue().equalsIgnoreCase("USNYC"));
        Assert.assertTrue(plor.getIdentifierType()==LocationIdentifierType.UNLOC);
        Assert.assertTrue(plor.getCity().equalsIgnoreCase("NEW YORK"));

    }


    @Test
    public void testBookingOfficeCustomizationOverwriteAlias(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MOLU")
                .build();

        bookingRequestContract.setParties(Collections.singletonList(carrier));
        Location l1 = Location.builder().locationType(LocationType.PlaceOfReceipt)
                .country(Country.builder().countryCodeType(CountryCodeType.ISO).countryCodeValue("US").countryName("UNITED STATES").build())
                .city("New York")
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("USNYC").build();

        Location l2 = Location.builder().locationType(LocationType.BookingOffice)
                .country(Country.builder().countryCodeType(CountryCodeType.ISO).countryCodeValue("US").countryName("UNITED STATES").build())
                .city("New York")
                .identifierType(LocationIdentifierType.PartnerAlias)
                .identifierValue("GBLIB").build();

        List<Location> locs = new ArrayList<>();
        locs.add(l1);
        locs.add(l2);

        bookingRequestContract.setTransactionLocations(locs);

        ediCustomizations.bookingOfficeCustomization(bookingRequestContract,null,Collections.emptyList(), Collections.emptyList());

        Location bookingOff = bookingRequestContract.getTransactionLocations().stream().filter(loc->loc.getLocationType()==LocationType.BookingOffice).findFirst().orElse(null);


        assertThat(bookingOff).isNotNull();
        Assert.assertTrue(bookingOff.getCountry().getCountryCodeValue().equalsIgnoreCase("GB"));
        Assert.assertTrue(bookingOff.getCountry().getCountryCodeType()==CountryCodeType.ISO);
        Assert.assertTrue(bookingOff.getCountry().getCountryName().equalsIgnoreCase("UNITED KINGDOM"));
        Assert.assertTrue(bookingOff.getIdentifierValue().equalsIgnoreCase("GBLIB"));
        Assert.assertTrue(bookingOff.getIdentifierType()==LocationIdentifierType.UNLOC);
        Assert.assertTrue(bookingOff.getCity().equalsIgnoreCase("Liverpool Bay Terminal"));

        Location plor = bookingRequestContract.getTransactionLocations().stream().filter(loc->loc.getLocationType()==LocationType.PlaceOfReceipt).findFirst().orElse(null);

        assertThat(plor).isNotNull();
        Assert.assertTrue(plor.getCountry().getCountryCodeValue().equalsIgnoreCase("US"));
        Assert.assertTrue(plor.getCountry().getCountryCodeType()==CountryCodeType.ISO);
        Assert.assertTrue(plor.getCountry().getCountryName().equalsIgnoreCase("UNITED STATES"));
        Assert.assertTrue(plor.getIdentifierValue().equalsIgnoreCase("USNYC"));
        Assert.assertTrue(plor.getIdentifierType()==LocationIdentifierType.UNLOC);
        Assert.assertTrue(plor.getCity().equalsIgnoreCase("NEW YORK"));

    }

    @Test
    public void testBookingOfficeCustomizationSupplement(){
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyResolvedAlias("MOLU")
                .build();

        bookingRequestContract.setParties(Collections.singletonList(carrier));
        Location l1 = Location.builder().locationType(LocationType.PlaceOfReceipt)
                .country(Country.builder().countryCodeType(CountryCodeType.ISO).countryCodeValue("US").countryName("UNITED STATES").build())
                .city("New York")
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("USNYC").build();

        List<Location> locs = new ArrayList<>();
        locs.add(l1);

        bookingRequestContract.setTransactionLocations(locs);

        ediCustomizations.bookingOfficeCustomization(bookingRequestContract,null,Collections.emptyList(), Collections.emptyList());

        Location bookingOff = bookingRequestContract.getTransactionLocations().stream().filter(loc->loc.getLocationType()==LocationType.BookingOffice).findFirst().orElse(null);


        assertThat(bookingOff).isNotNull();
        Assert.assertTrue(bookingOff.getCountry().getCountryCodeValue().equalsIgnoreCase("GB"));
        Assert.assertTrue(bookingOff.getCountry().getCountryCodeType()==CountryCodeType.ISO);
        Assert.assertTrue(bookingOff.getCountry().getCountryName().equalsIgnoreCase("UNITED KINGDOM"));
        Assert.assertTrue(bookingOff.getIdentifierValue().equalsIgnoreCase("GBLIB"));
        Assert.assertTrue(bookingOff.getIdentifierType()==LocationIdentifierType.UNLOC);
        Assert.assertTrue(bookingOff.getCity().equalsIgnoreCase("Liverpool Bay Terminal"));

        Location plor = bookingRequestContract.getTransactionLocations().stream().filter(loc->loc.getLocationType()==LocationType.PlaceOfReceipt).findFirst().orElse(null);

        assertThat(plor).isNotNull();
        Assert.assertTrue(plor.getCountry().getCountryCodeValue().equalsIgnoreCase("US"));
        Assert.assertTrue(plor.getCountry().getCountryCodeType()==CountryCodeType.ISO);
        Assert.assertTrue(plor.getCountry().getCountryName().equalsIgnoreCase("UNITED STATES"));
        Assert.assertTrue(plor.getIdentifierValue().equalsIgnoreCase("USNYC"));
        Assert.assertTrue(plor.getIdentifierType()==LocationIdentifierType.UNLOC);
        Assert.assertTrue(plor.getCity().equalsIgnoreCase("NEW YORK"));

    }

   

    

}
