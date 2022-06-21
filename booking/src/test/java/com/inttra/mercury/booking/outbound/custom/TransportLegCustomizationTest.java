package com.inttra.mercury.booking.outbound.custom;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.util.JsonSupport;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

public class TransportLegCustomizationTest {

    EdiCustomizations ediCustomizations = new EdiCustomizations();
    ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();

    @BeforeMethod
    public void setup() {
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);
    }

    @Test
    public void testSingleMainCarriage() {
        Leg preCarriage = Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .mode(TransportModeType.Rail_RoadTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("A")
                                .countryCodeValue("A")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("B")
                                .countryCodeValue("B")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        Leg mainCarriage = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .mode(TransportModeType.MaritimeTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("B")
                                .countryCodeValue("B")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("C")
                                .countryCodeValue("C")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        confirmPendingMessage.setTransportLegs(Arrays.asList(preCarriage, mainCarriage));

        ediCustomizations.performTransportCustomizations(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().size(), 1);
        Leg carriage = confirmPendingMessage.getTransportLegs().stream().findFirst().get();
        Assert.assertTrue(TransportStageType.MainCarriage.equals(carriage.getStage()));
        Assert.assertEquals(carriage.getStartLocation().getCountry().getCountryCodeValue(), "B");
        Assert.assertEquals(carriage.getEndLocation().getCountry().getCountryCodeValue(), "C");
    }

    @Test
    public void testAllMaritimeLegs() {
        Leg preCarriage = Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .mode(TransportModeType.MaritimeTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("A")
                                .countryCodeValue("A")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("B")
                                .countryCodeValue("B")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .vesselName("ABCD")
                .serviceName("XYZ")
                .conveyanceNumber("PQR")
                .carrierScac("HLCU")
                .build();
        Leg mainCarriage = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .mode(TransportModeType.MaritimeTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("B")
                                .countryCodeValue("B")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("C")
                                .countryCodeValue("C")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        Leg onCarriage = Leg.builder()
                .stage(TransportStageType.OnCarriage)
                .mode(TransportModeType.MaritimeTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("C")
                                .countryCodeValue("C")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("D")
                                .countryCodeValue("D")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        confirmPendingMessage.setTransportLegs(Arrays.asList(preCarriage, mainCarriage,onCarriage));

        ediCustomizations.performTransportCustomizations(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().size(), 1);
        Leg carriage = confirmPendingMessage.getTransportLegs().stream().findFirst().get();
        Assert.assertTrue(TransportStageType.MainCarriage.equals(carriage.getStage()));
        Assert.assertEquals(carriage.getStartLocation().getCountry().getCountryCodeValue(), "A");
        Assert.assertEquals(carriage.getEndLocation().getCountry().getCountryCodeValue(), "D");
        Assert.assertEquals(carriage.getConveyanceNumber(),"PQR");
        Assert.assertEquals(carriage.getVesselName(),"ABCD");
        Assert.assertEquals(carriage.getServiceName(),"XYZ");
        Assert.assertEquals(carriage.getCarrierScac(),"HLCU");

    }

    @Test
    public void testMultipleMaritimeLegs() {
        Leg preCarriage = Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .mode(TransportModeType.Rail_RoadTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("A")
                                .countryCodeValue("A")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("B")
                                .countryCodeValue("B")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        Leg mainCarriage = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .mode(TransportModeType.MaritimeTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("B")
                                .countryCodeValue("B")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("C")
                                .countryCodeValue("C")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();

        Leg onCarriage = Leg.builder()
                .stage(TransportStageType.OnCarriage)
                .mode(TransportModeType.MaritimeTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("C")
                                .countryCodeValue("C")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("D")
                                .countryCodeValue("D")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        confirmPendingMessage.setTransportLegs(Arrays.asList(preCarriage, mainCarriage, onCarriage));
        ediCustomizations.performTransportCustomizations(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());
        Leg carriage = confirmPendingMessage.getTransportLegs().stream().findFirst().get();
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().size(),1);
        Assert.assertTrue(TransportStageType.MainCarriage.equals(carriage.getStage()));
        Assert.assertEquals(carriage.getStartLocation().getCountry().getCountryCodeValue(),"B");
        Assert.assertEquals(carriage.getEndLocation().getCountry().getCountryCodeValue(),"D");
    }

    @Test
    public void testNoMaritimeLegs() {
        Leg preCarriage = Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .mode(TransportModeType.Rail_RoadTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("A")
                                .countryCodeValue("A")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("B")
                                .countryCodeValue("B")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        Leg onCarriage = Leg.builder()
                .stage(TransportStageType.OnCarriage)
                .mode(TransportModeType.InLandWaterTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("C")
                                .countryCodeValue("C")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("D")
                                .countryCodeValue("D")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        confirmPendingMessage.setTransportLegs(Arrays.asList(preCarriage, onCarriage));
        ediCustomizations.performTransportCustomizations(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());
        Assert.assertTrue(confirmPendingMessage.getTransportLegs().size() == 1);
        Leg carriage = confirmPendingMessage.getTransportLegs().stream().findFirst().get();
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().size(),1);
        Assert.assertTrue(TransportStageType.MainCarriage.equals(carriage.getStage()));
        Assert.assertEquals(carriage.getStartLocation().getCountry().getCountryCodeValue(),"C");
        Assert.assertEquals(carriage.getEndLocation().getCountry().getCountryCodeValue(),"D");
    }

    @Test
    public void testMixOfMaritimeAndInLandWaterLegs() {
        Leg preCarriage = Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .mode(TransportModeType.InLandWaterTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("A")
                                .countryCodeValue("A")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("B")
                                .countryCodeValue("B")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .vesselName("ABCD")
                .serviceName("XYZ")
                .conveyanceNumber("PQR")
                .carrierScac("HLCU")
                .build();

        Leg mainCarriage = Leg.builder()
                .stage(TransportStageType.MainCarriage)
                .mode(TransportModeType.MaritimeTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("C")
                                .countryCodeValue("C")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("D")
                                .countryCodeValue("D")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();

        Leg onCarriage = Leg.builder()
                .stage(TransportStageType.OnCarriage)
                .mode(TransportModeType.InLandWaterTransport)
                .startLocation(Location.builder()
                        .locationType(LocationType.PlaceOfLoad)
                        .country(Country.builder()
                                .countryName("E")
                                .countryCodeValue("E")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .endLocation(Location.builder()
                        .locationType(LocationType.PlaceOfDelivery)
                        .country(Country.builder()
                                .countryName("F")
                                .countryCodeValue("F")
                                .countryCodeType(CountryCodeType.ISO)
                                .build())
                        .build())
                .build();
        confirmPendingMessage.setTransportLegs(Arrays.asList(preCarriage, mainCarriage, onCarriage));
        ediCustomizations.performTransportCustomizations(confirmPendingMessage, null, Collections.emptyList(), Collections.emptyList());
        Assert.assertTrue(confirmPendingMessage.getTransportLegs().size() == 1);
        Leg carriage = confirmPendingMessage.getTransportLegs().stream().findFirst().get();
        Assert.assertEquals(confirmPendingMessage.getTransportLegs().size(),1);
        Assert.assertTrue(TransportStageType.MainCarriage.equals(carriage.getStage()));
        Assert.assertEquals(carriage.getStartLocation().getCountry().getCountryCodeValue(),"A");
        Assert.assertEquals(carriage.getEndLocation().getCountry().getCountryCodeValue(),"F");
        Assert.assertEquals(carriage.getConveyanceNumber(),"PQR");
        Assert.assertEquals(carriage.getVesselName(),"ABCD");
        Assert.assertEquals(carriage.getServiceName(),"XYZ");
        Assert.assertEquals(carriage.getCarrierScac(),"HLCU");
    }
}
