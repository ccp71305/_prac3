package com.inttra.mercury.booking.carrierspotrates.mapping;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.Schedule;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.ScheduleRate;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Bas;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Location;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offer;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Price;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Price_Per_Container;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.ProductOffer;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.RouteScheduleFull;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.RouteSchedulesWithPrice;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.ScheduleDetail;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Surcharge_Per_Container;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Surcharge_Per_Doc;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Transport;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Vessel;
import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MaerskResponseToCanonicalTest {

    private final MaerskResponseToCanonical mapper = new MaerskResponseToCanonical();

    @Test
    void testMap_AllFields() {
        Offers offers = new Offers();
        Offer offer = new Offer();
        ProductOffer productOffer = new ProductOffer();
        productOffer.setBrandScac("MSCU");
        productOffer.setOriginUnLocCode("USNYC");
        productOffer.setOriginDisplayName("New York");
        productOffer.setDestinationUnLocCode("CNSHA");
        productOffer.setDestinationDisplayName("Shanghai");
        productOffer.setValidFromDate("2023-01-01");
        productOffer.setValidToDate("2023-12-31");
        offer.setProductOffer(productOffer);

        RouteScheduleFull routeScheduleFull = new RouteScheduleFull();
        Location fromLocation = new Location();
        fromLocation.setSiteName("New York Port");
        fromLocation.setDate("2023-01-10");
        fromLocation.setTime("10:00");
        Location toLocation = new Location();
        toLocation.setSiteName("Shanghai Port");
        toLocation.setDate("2023-01-20");
        toLocation.setTime("15:00");
        routeScheduleFull.setFromLocation(fromLocation);
        routeScheduleFull.setToLocation(toLocation);
        Vessel vessel = new Vessel();
        vessel.setName("VesselName");
        vessel.setCode("VesselID123");
        routeScheduleFull.setVessel(vessel);
        routeScheduleFull.setVoyageNumber("VY123");
        routeScheduleFull.setTransitTime("2880"); // 2 days

        // ScheduleDetails
        ScheduleDetail maerskDetail = new ScheduleDetail();
        Location sdFrom = new Location();
        sdFrom.setSiteName("A");
        maerskDetail.setFromLocation(sdFrom);
        Location sdTo = new Location();
        sdTo.setSiteName("B");
        maerskDetail.setToLocation(sdTo);
        Transport transport = new Transport();
        Vessel vessel1 = new Vessel();
        vessel1.setName("VesselName1");
        vessel1.setCode("VesselID456");
        transport.setVessel(vessel1);
        transport.setVoyageNumber("VY456");
        maerskDetail.setTransport(transport);
        routeScheduleFull.setScheduleDetails(List.of(maerskDetail));

        // Price
        Price maerskPrice = new Price();
        maerskPrice.setTotal(1000L);
        maerskPrice.setTotalbas(800L);

        // Surcharges per doc
        Surcharge_Per_Doc surchargeDoc = new Surcharge_Per_Doc();
        surchargeDoc.setChargedescription("DOC FEE");
        surchargeDoc.setCurrency("USD");
        surchargeDoc.setRatetype("PER_DOC");
        surchargeDoc.setQty(1);
        surchargeDoc.setAmount(10L);
        surchargeDoc.setAmountusd(10L);
        surchargeDoc.setRate(10L);
        surchargeDoc.setRateusd(10L);
        maerskPrice.setSurcharges_per_doc(List.of(surchargeDoc));

        // Price per container
        Price_Per_Container pricePerContainer = new Price_Per_Container();
        pricePerContainer.setPriceid("PID1");
        pricePerContainer.setContainersizetype("40HC");
        pricePerContainer.setPriceValidFromDate("2023-01-01");
        // Bas
        Bas bas = new Bas();
        bas.setChargedescription("BAS");
        bas.setCurrency("USD");
        bas.setRatetype("BAS");
        bas.setQty(1);
        bas.setAmount(800L);
        bas.setAmountusd(800L);
        bas.setRate(800L);
        bas.setRateusd(800L);
        pricePerContainer.setBas(bas);
        // Surcharges per container
        Surcharge_Per_Container surchargeCont = new Surcharge_Per_Container();
        surchargeCont.setChargedescription("CONT FEE");
        surchargeCont.setCurrency("USD");
        surchargeCont.setRatetype("PER_CONT");
        surchargeCont.setQty(1);
        surchargeCont.setAmount(50L);
        surchargeCont.setAmountusd(50L);
        surchargeCont.setRate(50L);
        surchargeCont.setRateusd(50L);
        pricePerContainer.setSurcharges_per_container(List.of(surchargeCont));
        maerskPrice.setPrices_per_container(List.of(pricePerContainer));

        RouteSchedulesWithPrice routeSchedulesWithPrice = new RouteSchedulesWithPrice();
        routeSchedulesWithPrice.setRouteScheduleFull(routeScheduleFull);
        routeSchedulesWithPrice.setPrice(maerskPrice);

        offer.setRouteSchedulesWithPrices(List.of(routeSchedulesWithPrice));
        offers.setOffers(List.of(offer));

        SpotRates result = mapper.map("SRID1", offers, "http://terms.url");

        assertThat(result.getSpotRateId()).isEqualTo("SRID1");
        assertThat(result.getCarrierScac()).isEqualTo("MSCU");
        assertThat(result.getOriginUnloc()).isEqualTo("USNYC");
        assertThat(result.getOriginDisplayName()).isEqualTo("New York");
        assertThat(result.getDestinationUnloc()).isEqualTo("CNSHA");
        assertThat(result.getDestinationDisplayName()).isEqualTo("Shanghai");
        assertThat(result.getValidFromDate()).isEqualTo(parseDate("2023-01-01"));
        assertThat(result.getValidToDate()).isEqualTo(parseDate("2023-12-31"));
        assertThat(result.getTermsAndConditionsUrl()).isEqualTo("http://terms.url");
        assertThat(result.getScheduleRates()).hasSize(1);
        ScheduleRate sr = result.getScheduleRates().get(0);
        assertThat(sr.getTotalPriceUSD()).isEqualTo(1000l);
        assertThat(sr.getTotalBaseOceanFreightPriceUSD()).isEqualTo(800l);
        assertThat(sr.getPrices()).hasSize(1);
        assertThat(sr.getSchedule().getFromLocation()).isEqualTo("New York Port");
        assertThat(sr.getSchedule().getToLocation()).isEqualTo("Shanghai Port");
        assertThat(sr.getSchedule().getVessel()).isEqualTo("VesselName");
        assertThat(sr.getSchedule().getVoyageNumber()).isEqualTo("VY123");
        assertThat(sr.getSchedule().getTransitTimeInDays()).isEqualTo(2.0);
        assertThat(sr.getSchedule().getScheduleDetails()).hasSize(1);
        assertThat(sr.getSchedule().getScheduleDetails().get(0).getVessel()).isEqualTo("VesselName1");
        assertThat(sr.getPrices().get(0).getPriceId()).isEqualTo("PID1");
        assertThat(sr.getPrices().get(0).getContainerType()).isEqualTo("40HC");
        assertThat(sr.getPrices().get(0).getPriceValidFromDate()).isEqualTo(parseDate("2023-01-01"));
        assertThat(sr.getPrices().get(0).getPriceLineItems()).hasSize(3); // BAS, surcharge per container, surcharge per doc
    }

    @Test
    void testMap_ValidFromDateParseException() {
        Offers offers = new Offers();
        Offer offer = new Offer();
        ProductOffer productOffer = new ProductOffer();
        productOffer.setBrandScac("MSCU");
        productOffer.setOriginUnLocCode("USNYC");
        productOffer.setOriginDisplayName("New York");
        productOffer.setDestinationUnLocCode("CNSHA");
        productOffer.setDestinationDisplayName("Shanghai");
        productOffer.setValidFromDate("bad-date");
        productOffer.setValidToDate("2023-12-31");
        offer.setProductOffer(productOffer);

        RouteScheduleFull routeScheduleFull = new RouteScheduleFull();
        Location fromLocation = new Location();
        fromLocation.setSiteName("New York Port");
        fromLocation.setDate("2023-01-10");
        fromLocation.setTime("10:00");
        Location toLocation = new Location();
        toLocation.setSiteName("Shanghai Port");
        toLocation.setDate("2023-01-20");
        toLocation.setTime("15:00");
        routeScheduleFull.setFromLocation(fromLocation);
        routeScheduleFull.setToLocation(toLocation);
        Vessel vessel = new Vessel();
        vessel.setName("VesselName");
        vessel.setCode("VesselID123");
        routeScheduleFull.setVessel(vessel);
        routeScheduleFull.setVoyageNumber("VY123");
        routeScheduleFull.setTransitTime("2880");
        routeScheduleFull.setScheduleDetails(new ArrayList<>());

        Price maerskPrice = new Price();
        maerskPrice.setTotal(1000L);
        maerskPrice.setTotalbas(800L);
        Price_Per_Container pricePerContainer = new Price_Per_Container();
        pricePerContainer.setPriceid("PID1");
        pricePerContainer.setContainersizetype("40HC");
        pricePerContainer.setPriceValidFromDate("2023-01-01");
        Bas bas = new Bas();
        bas.setChargedescription("BAS");
        bas.setCurrency("USD");
        bas.setRatetype("BAS");
        bas.setQty(1);
        bas.setAmount(800L);
        bas.setAmountusd(800L);
        bas.setRate(800L);
        bas.setRateusd(800L);
        pricePerContainer.setBas(bas);
        pricePerContainer.setSurcharges_per_container(new ArrayList<>());
        maerskPrice.setPrices_per_container(List.of(pricePerContainer));

        RouteSchedulesWithPrice routeSchedulesWithPrice = new RouteSchedulesWithPrice();
        routeSchedulesWithPrice.setRouteScheduleFull(routeScheduleFull);
        routeSchedulesWithPrice.setPrice(maerskPrice);

        offer.setRouteSchedulesWithPrices(List.of(routeSchedulesWithPrice));
        offers.setOffers(List.of(offer));

        SpotRates result = mapper.map("SRID2", offers, "http://terms.url");
        assertThat(result.getValidFromDate()).isNull();
        assertThat(result.getValidToDate()).isEqualTo(parseDate("2023-12-31"));
    }

    @Test
    void testMap_ValidToDateParseException() {
        Offers offers = new Offers();
        Offer offer = new Offer();
        ProductOffer productOffer = new ProductOffer();
        productOffer.setBrandScac("MSCU");
        productOffer.setOriginUnLocCode("USNYC");
        productOffer.setOriginDisplayName("New York");
        productOffer.setDestinationUnLocCode("CNSHA");
        productOffer.setDestinationDisplayName("Shanghai");
        productOffer.setValidFromDate("2023-01-01");
        productOffer.setValidToDate("bad-date");
        offer.setProductOffer(productOffer);

        RouteScheduleFull routeScheduleFull = new RouteScheduleFull();
        Location fromLocation = new Location();
        fromLocation.setSiteName("New York Port");
        fromLocation.setDate("2023-01-10");
        fromLocation.setTime("10:00");
        Location toLocation = new Location();
        toLocation.setSiteName("Shanghai Port");
        toLocation.setDate("2023-01-20");
        toLocation.setTime("15:00");
        routeScheduleFull.setFromLocation(fromLocation);
        routeScheduleFull.setToLocation(toLocation);
        Vessel vessel = new Vessel();
        vessel.setName("VesselName");
        vessel.setCode("VesselID123");
        routeScheduleFull.setVessel(vessel);
        routeScheduleFull.setVoyageNumber("VY123");
        routeScheduleFull.setTransitTime("2880");
        routeScheduleFull.setScheduleDetails(new ArrayList<>());

        Price maerskPrice = new Price();
        maerskPrice.setTotal(1000l);
        maerskPrice.setTotalbas(800l);
        Price_Per_Container pricePerContainer = new Price_Per_Container();
        pricePerContainer.setPriceid("PID1");
        pricePerContainer.setContainersizetype("40HC");
        pricePerContainer.setPriceValidFromDate("2023-01-01");
        Bas bas = new Bas();
        bas.setChargedescription("BAS");
        bas.setCurrency("USD");
        bas.setRatetype("BAS");
        bas.setQty(1);
        bas.setAmount(800l);
        bas.setAmountusd(800l);
        bas.setRate(800l);
        bas.setRateusd(800l);
        pricePerContainer.setBas(bas);
        pricePerContainer.setSurcharges_per_container(new ArrayList<>());
        maerskPrice.setPrices_per_container(List.of(pricePerContainer));

        RouteSchedulesWithPrice routeSchedulesWithPrice = new RouteSchedulesWithPrice();
        routeSchedulesWithPrice.setRouteScheduleFull(routeScheduleFull);
        routeSchedulesWithPrice.setPrice(maerskPrice);

        offer.setRouteSchedulesWithPrices(List.of(routeSchedulesWithPrice));
        offers.setOffers(List.of(offer));

        SpotRates result = mapper.map("SRID3", offers, "http://terms.url");
        assertThat(result.getValidFromDate()).isEqualTo(parseDate("2023-01-01"));
        assertThat(result.getValidToDate()).isNull();
    }

    @Test
    void testMapRouteSchedule_TransitTimeNumberFormatException() {
        RouteScheduleFull routeScheduleFull = new RouteScheduleFull();
        Location fromLocation = new Location();
        fromLocation.setSiteName("A");
        fromLocation.setDate("2023-01-01");
        fromLocation.setTime("10:00");
        Location toLocation = new Location();
        toLocation.setSiteName("B");
        toLocation.setDate("2023-01-02");
        toLocation.setTime("12:00");
        routeScheduleFull.setFromLocation(fromLocation);
        routeScheduleFull.setToLocation(toLocation);
        Vessel vessel = new Vessel();
        vessel.setName("VesselName");
        vessel.setCode("VesselID123");
        routeScheduleFull.setVessel(vessel);
        routeScheduleFull.setVoyageNumber("VY123");
        routeScheduleFull.setTransitTime("not-a-number");
        routeScheduleFull.setScheduleDetails(new ArrayList<>());

        Schedule schedule = invokeMapRouteSchedule(routeScheduleFull);
        assertThat(schedule.getTransitTimeInDays()).isEqualTo(0.0);
    }

    @Test
    void testMapPrices_SurchargePerDocNull() {
        Price maerskPrice = new Price();
        maerskPrice.setSurcharges_per_doc(null);
        Price_Per_Container pricePerContainer = new Price_Per_Container();
        pricePerContainer.setPriceid("PID1");
        pricePerContainer.setContainersizetype("40HC");
        pricePerContainer.setPriceValidFromDate("2023-01-01");
        Bas bas = new Bas();
        bas.setChargedescription("BAS");
        bas.setCurrency("USD");
        bas.setRatetype("BAS");
        bas.setQty(1);
        bas.setAmount(800l);
        bas.setAmountusd(800l);
        bas.setRate(800l);
        bas.setRateusd(800l);
        pricePerContainer.setBas(bas);
        pricePerContainer.setSurcharges_per_container(null);
        maerskPrice.setPrices_per_container(List.of(pricePerContainer));
        maerskPrice.setTotal(1000l);
        maerskPrice.setTotalbas(800l);

        List<com.inttra.mercury.booking.carrierspotrates.model.canonical.Price> prices =
                invokeMapPrices("SRID", maerskPrice);
        assertThat(prices).hasSize(1);
    }

    @Test
    void testMapPrices_PriceValidFromDateParseException() {
        Price maerskPrice = new Price();
        Price_Per_Container pricePerContainer = new Price_Per_Container();
        pricePerContainer.setPriceid("PID1");
        pricePerContainer.setContainersizetype("40HC");
        pricePerContainer.setPriceValidFromDate("bad-date");
        Bas bas = new Bas();
        bas.setChargedescription("BAS");
        bas.setCurrency("USD");
        bas.setRatetype("BAS");
        bas.setQty(1);
        bas.setAmount(800l);
        bas.setAmountusd(800l);
        bas.setRate(800l);
        bas.setRateusd(800l);
        pricePerContainer.setBas(bas);
        pricePerContainer.setSurcharges_per_container(null);
        maerskPrice.setPrices_per_container(List.of(pricePerContainer));
        maerskPrice.setTotal(1000l);
        maerskPrice.setTotalbas(800l);

        List<com.inttra.mercury.booking.carrierspotrates.model.canonical.Price> prices =
                invokeMapPrices("SRID", maerskPrice);
        assertThat(prices).hasSize(1);
        assertThat(prices.get(0).getPriceValidFromDate()).isNull();
    }

    // --- Helpers ---

    private static Date parseDate(String s) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private Schedule invokeMapRouteSchedule(RouteScheduleFull routeScheduleFull) {
        try {
            var m = MaerskResponseToCanonical.class.getDeclaredMethod("mapRouteSchedule",
                    RouteScheduleFull.class);
            m.setAccessible(true);
            return (Schedule) m.invoke(mapper, routeScheduleFull);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private List<com.inttra.mercury.booking.carrierspotrates.model.canonical.Price> invokeMapPrices(
            String spotRateId, Price maerskPrice) {
        try {
            var m = MaerskResponseToCanonical.class.getDeclaredMethod("mapPrices",
                    String.class, Price.class);
            m.setAccessible(true);
            return (List<com.inttra.mercury.booking.carrierspotrates.model.canonical.Price>)
                    m.invoke(mapper, spotRateId, maerskPrice);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}