package com.inttra.mercury.booking.carrierspotrates.service;

import com.inttra.mercury.booking.carrierspotrates.dao.SpotRatesDao;
import com.inttra.mercury.booking.carrierspotrates.mapping.MaerskResponseToCanonical;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Bas;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Location;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offer;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Price_Per_Container;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.ProductOffer;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.RouteScheduleFull;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.RouteSchedulesWithPrice;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.ScheduleDetail;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Surcharge_Per_Doc;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Vessel;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.SpotRateCarrierConfig;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.util.IdGenerator;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

class MaerskApiClientTest {

    private MaerskApiClient client;
    private MaerskResponseToCanonical maerskResponseToCanonical;
    private SpotRatesDao spotRatesDao;
    private Client httpClient;
    private IdGenerator idGenerator;
    private ReferenceDataService referenceDataService;
    private BookingConfig bookingConfig;
    WebTarget target ;
    Invocation.Builder invocationBuilder;

    @BeforeEach
    void setUp() throws IOException {
        maerskResponseToCanonical = mock(MaerskResponseToCanonical.class);
        spotRatesDao = mock(SpotRatesDao.class);
        httpClient = mock(Client.class);
        target = mock(WebTarget.class);
        when(httpClient.target(anyString())).thenReturn(target);
        invocationBuilder = mock(Invocation.Builder.class);
        when(target.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), any())).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        idGenerator = mock(IdGenerator.class);
        referenceDataService = mock(ReferenceDataService.class);
        bookingConfig = mock(BookingConfig.class);

        client = spy(new MaerskApiClient(maerskResponseToCanonical, spotRatesDao, httpClient, idGenerator, bookingConfig, referenceDataService));
    }

    @Test
    void testGetSpotRates_Success() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        String spotRatesUrl = "http://test.com/spotRates";
        String containerTypesUrl = "http://test.com/containerTypes";

        when(carrierConfig.getContainerTypesURL()).thenReturn(containerTypesUrl);
        when(carrierConfig.getSpotRatesURL()).thenReturn(spotRatesUrl);
        when(carrierConfig.getAuthToken()).thenReturn("authToken");
        when(idGenerator.getUniqueId(anyLong(), anyString())).thenReturn("spotRateId");

        Container container = new Container();
        container.setCount(1);
        container.setIsoCode("20GP");

        when(maerskResponseToCanonical.map(anyString(), any(), anyString())).thenReturn(SpotRates.
                builder()
                .spotRateId("spotRateId")
                .carrierScac("carrierScac")
                .originUnloc("origin")
                .originDisplayName("Origin Display")
                .destinationUnloc("destination")
                .destinationDisplayName("Destination Display")
                .validFromDate(new java.util.Date())
                .validToDate(new java.util.Date())
                .build());

        ContainerType containerType = new ContainerType();
        containerType.setId(1);
        containerType.setGroupCode("20GP");

        com.inttra.mercury.booking.carrierspotrates.model.maersk.Container containerTypeCache = new com.inttra.mercury.booking.carrierspotrates.model.maersk.Container();
        containerTypeCache.setName("20GP");
        containerTypeCache.setGroupCode("20GP");
        containerTypeCache.setType("20GP");
        containerTypeCache.setIso("ransom");
        doReturn(Optional.of(List.of(containerTypeCache))).when(client).get(eq(containerTypesUrl), any());
        
        doReturn(Optional.of( getOffers())).when(client).get(eq("http://test.com/spotRates/brand/carrierScac/departuredate/2023-01-01?includeContainerInfo=true&containers=1x20GP&originUnLocCode=origin&destinationUnLocCode=destination"), any());
        when(referenceDataService.getContainerGroupType(anyString())).thenReturn(Optional.of(containerType));
        SpotRates result = client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(container), "origin", "destination", "en", mock(Audit.class));
        assertThat(result).isNotNull();
    }

    @Test
    void testGetSpotRates_IllegalArgumentException() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        String spotRatesUrl = "http://test.com/spotRates";
        String containerTypesUrl = "http://test.com/containerTypes";

        when(carrierConfig.getContainerTypesURL()).thenReturn(containerTypesUrl);
        when(carrierConfig.getSpotRatesURL()).thenReturn(spotRatesUrl);
        when(carrierConfig.getAuthToken()).thenReturn("authToken");
        when(idGenerator.getUniqueId(anyLong(), anyString())).thenReturn("spotRateId");

        Container container = new Container();
        container.setCount(1);
        container.setIsoCode("20GP");

        when(maerskResponseToCanonical.map(anyString(), any(), anyString())).thenReturn(SpotRates.
                builder()
                .spotRateId("spotRateId")
                .carrierScac("carrierScac")
                .originUnloc("origin")
                .originDisplayName("Origin Display")
                .destinationUnloc("destination")
                .destinationDisplayName("Destination Display")
                .validFromDate(new java.util.Date())
                .validToDate(new java.util.Date())
                .build());

        com.inttra.mercury.booking.carrierspotrates.model.maersk.Container containerType = new com.inttra.mercury.booking.carrierspotrates.model.maersk.Container();
        containerType.setName("20GP");
        containerType.setGroupCode("20GP");
        containerType.setType("20GP");
        containerType.setIso("20GP");
        doReturn(Optional.of(List.of())).when(client).get(eq(containerTypesUrl), any());
        doReturn(Optional.of( getOffers())).when(client).get(eq("http://test.com/spotRates/brand/carrierScac/departuredate/2023-01-01?includeContainerInfo=true&containers=1x20GP&originUnLocCode=origin&destinationUnLocCode=destination"), any());
        // when(referenceDataService.getContainerGroupType(anyString())).thenReturn(Optional.of(containerType));
        SpotRates result = client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(container), "origin", "destination", "en", mock(Audit.class));
        assertThat(result).isNull();
    }

    @Test
    void testGetSpotRates_Success_ContainerCache() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        String spotRatesUrl = "http://test.com/spotRates";
        String containerTypesUrl = "http://test.com/containerTypes";

        when(carrierConfig.getContainerTypesURL()).thenReturn(containerTypesUrl);
        when(carrierConfig.getSpotRatesURL()).thenReturn(spotRatesUrl);
        when(carrierConfig.getAuthToken()).thenReturn("authToken");
        when(idGenerator.getUniqueId(anyLong(), anyString())).thenReturn("spotRateId");

        Container container = new Container();
        container.setCount(1);
        container.setIsoCode("20GP");

        when(maerskResponseToCanonical.map(anyString(), any(), anyString())).thenReturn(SpotRates.
                builder()
                .spotRateId("spotRateId")
                .carrierScac("carrierScac")
                .originUnloc("origin")
                .originDisplayName("Origin Display")
                .destinationUnloc("destination")
                .destinationDisplayName("Destination Display")
                .validFromDate(new java.util.Date())
                .validToDate(new java.util.Date())
                .build());

        com.inttra.mercury.booking.carrierspotrates.model.maersk.Container containerType = new com.inttra.mercury.booking.carrierspotrates.model.maersk.Container();
        containerType.setName("20GP");
        containerType.setGroupCode("20GP");
        containerType.setType("20GP");
        containerType.setIso("20GP");
        doReturn(Optional.of(List.of(containerType))).when(client).get(eq(containerTypesUrl), any());
        doReturn(Optional.of( getOffers())).when(client).get(eq("http://test.com/spotRates/brand/carrierScac/departuredate/2023-01-01?includeContainerInfo=true&containers=1x20GP&originUnLocCode=origin&destinationUnLocCode=destination"), any());
        // when(referenceDataService.getContainerGroupType(anyString())).thenReturn(Optional.of(containerType));
        SpotRates result = client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(container), "origin", "destination", "en", mock(Audit.class));
        assertThat(result).isNotNull();
    }

    @Test
    void testGetSpotRates_NullServiceUri() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        when(carrierConfig.getSpotRatesURL()).thenReturn(null);

        SpotRates result = client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(), "origin", "destination", "en", mock(Audit.class));
        assertThat(result).isNull();
    }

    @Test
    void testGetSpotRates_NullAuthToken() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        when(carrierConfig.getSpotRatesURL()).thenReturn("http://test.com");
        when(carrierConfig.getAuthToken()).thenReturn(null);

        SpotRates result = client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(), "origin", "destination", "en", mock(Audit.class));
        assertThat(result).isNull();
    }


    @Test
    void testGetSpotRates_ExceptionHandling() {
        SpotRateCarrierConfig carrierConfig = mock(SpotRateCarrierConfig.class);
        when(carrierConfig.getSpotRatesURL()).thenReturn("http://test.com");
        when(carrierConfig.getAuthToken()).thenReturn("authToken");
        doThrow(new RuntimeException("Test Exception")).when(client).get(anyString(), any());

        assertThrows(RuntimeException.class, () -> {
            client.getSpotRates("inttraCompanyId", "carrierScac", carrierConfig, "2023-01-01", List.of(), "origin", "destination", "en", mock(Audit.class));
        });
    }

    private Offers getOffers(){
        ProductOffer productOffer = new ProductOffer();
        productOffer.setBrandScac("carrierScac");
        productOffer.setOriginUnLocCode("origin");
        productOffer.setOriginDisplayName("Origin Display");
        productOffer.setDestinationUnLocCode("destination");
        productOffer.setDestinationDisplayName("Destination Display");
        productOffer.setValidFromDate("2023-01-01");
        productOffer.setValidToDate("2023-12-31");
        RouteSchedulesWithPrice routeSchedulesWithPrice = new RouteSchedulesWithPrice();
        RouteScheduleFull routeScheduleFull = new RouteScheduleFull();
        Location fromLocation = new Location();
        fromLocation.setSiteName("Origin");
        fromLocation.setDate("2023-01-01");
        fromLocation.setTime("00:00");
        Location toLocation = new Location();
        toLocation.setSiteName("Destination");
        toLocation.setDate("2023-01-02");
        toLocation.setTime("00:00");
        routeScheduleFull.setProductId("productId");
        routeScheduleFull.setFromLocation(fromLocation);
        routeScheduleFull.setToLocation(toLocation);
        Vessel vessel = new Vessel();
        vessel.setName("Vessel Name");
        routeScheduleFull.setVessel(vessel);
        routeScheduleFull.setVoyageNumber("Voyage123");
        routeScheduleFull.setTransitTime("2880"); // 2 days in minutes
        ScheduleDetail scheduleDetail = new ScheduleDetail();
        scheduleDetail.setFromLocation(fromLocation);
        scheduleDetail.setToLocation(toLocation);
        scheduleDetail.setTransport(new com.inttra.mercury.booking.carrierspotrates.model.maersk.Transport());
        scheduleDetail.getTransport().setVessel(vessel);
        scheduleDetail.getTransport().setVoyageNumber("Voyage123");
        routeScheduleFull.setScheduleDetails(List.of(scheduleDetail));
        routeSchedulesWithPrice.setRouteScheduleFull(routeScheduleFull);
        routeSchedulesWithPrice.setPrice(new com.inttra.mercury.booking.carrierspotrates.model.maersk.Price());
        routeSchedulesWithPrice.getPrice().setTotal(1000L);
        routeSchedulesWithPrice.getPrice().setTotalbas(800L);
        Surcharge_Per_Doc surchargePerDoc = new Surcharge_Per_Doc();
        surchargePerDoc.setChargedescription("Doc Charge");
        surchargePerDoc.setCurrency("USD");
        surchargePerDoc.setRatetype("Type1");
        surchargePerDoc.setQty(1);
        surchargePerDoc.setAmount(50L);
        surchargePerDoc.setAmountusd(50L);
        surchargePerDoc.setRate(50L);
        surchargePerDoc.setRateusd(50L);
        Price_Per_Container pricePerContainer = new Price_Per_Container();
        pricePerContainer.setPriceid("priceId1");
        pricePerContainer.setContainersizetype("20GP");
        pricePerContainer.setPriceValidFromDate("2023-01-01");
        pricePerContainer.setBas(new Bas());
        pricePerContainer.getBas().setChargedescription("Base Charge");
        pricePerContainer.getBas().setCurrency("USD");
        pricePerContainer.getBas().setRatetype("Type1");
        pricePerContainer.getBas().setQty(1);
        pricePerContainer.getBas().setAmount(800L);
        pricePerContainer.getBas().setAmountusd(800L);
        pricePerContainer.getBas().setRate(800L);
        pricePerContainer.getBas().setRateusd(800L);
        routeSchedulesWithPrice.getPrice().setPrices_per_container(List.of(pricePerContainer));
        routeSchedulesWithPrice.getPrice().setSurcharges_per_doc(List.of(surchargePerDoc));

        return  Offers.builder()
                .offers(List.of(
                        Offer.builder()
                                .productOffer(productOffer)
                                .routeSchedulesWithPrices(List.of(routeSchedulesWithPrice))
                                .build())).build();
    }

}