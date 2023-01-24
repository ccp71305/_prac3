package com.inttra.mercury.booking.outbound.custom;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

public class EdiCustomizationsTest {

    EdiCustomizations ediCustomizations = new EdiCustomizations();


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
        Equipment equipment = getEquipmentWithFullDropOffHaulagePartyAndPassThroughCode("CarrierCarrier", "0003316033");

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
    public void testHeinekenTerminalCodeMultiMatch_3811(){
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
                                        .passThroughCode("0000003811")
                                        .address(Address.builder()
                                                .unstructuredAddress01("0000003811 160 ZZZ+PSA HNN 913 SCHELDELAAN 601  Q913 ANTWERPEN 2040")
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
        assertThat(mcLocationCountry.getCountryCodeValue()).isEqualTo("0S913");
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("0000003811 160 ZZZ+PSA HNN 913 SCHELDELAAN 601  Q913 ANTWERPEN 2040");

    }

    @Test
    public void testHeinekenTerminalCodeMultiMatch_42184(){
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
                                        .passThroughCode("0000042184")
                                        .address(Address.builder()
                                                .unstructuredAddress01("0000042184 DEDICATED DELTA SOUTH TERMINAL EUROPAWEG 875, 3199 LD MAASVLAKTE ROTTERDAM NETHERLANDS ROTTERDAM 3199")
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
        assertThat(mcLocationCountry.getCountryName()).isEqualTo("0000042184 DEDICATED DELTA SOUTH TERMINAL EUROPAWEG 875, 3199 LD MAASV");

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
}
