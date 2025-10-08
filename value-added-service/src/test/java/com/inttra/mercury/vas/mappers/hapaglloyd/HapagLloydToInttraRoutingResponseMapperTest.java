package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.vas.TestUtil;
import com.inttra.mercury.vas.model.hapaglloyd.routing.HapagLloydRoutingResponse;
import com.inttra.mercury.vas.model.inttra.RestrictionReason;
import com.inttra.mercury.vas.model.inttra.ScheduleDetail;
import com.inttra.mercury.vas.model.inttra.constants.TransportMode;
import com.inttra.mercury.vas.model.inttra.response.RoutingDetail;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import org.joda.time.format.ISODateTimeFormat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.util.Collections;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class HapagLloydToInttraRoutingResponseMapperTest {

    private HapagLloydToInttraRoutingResponseMapper responseMapper;
    private Response response;
    private HapagLloydRoutingResponse hapagLloydResponse;

        @BeforeEach
        public void setUp() {
        responseMapper = new HapagLloydToInttraRoutingResponseMapper();
        hapagLloydResponse = TestUtil.getJsonResource("RoutingResponse.json",
                new TypeReference<>() {
                });
        MultivaluedMap<String, Object> requestParams = new MultivaluedHashMap<>();
        requestParams.putSingle("X-Global-Transaction-ID", "Unique");
        response = mock(Response.class);
        when(response.getHeaders()).thenReturn(requestParams);
    }

    @Test
    public void testSuccessMapping() {

        RoutingsResponse routingsResponse = responseMapper.mapResponse(hapagLloydResponse, response);
        assertEquals(hapagLloydResponse.getRoutings().size(), routingsResponse.getRoutings().size());
        assertEquals("Unique", routingsResponse.getCarrierUniqueResponseId());
        assertTrue(routingsResponse.getId().trim().length() > 0);
        AtomicReference<Integer> actualCounter = new AtomicReference<>(0);
        hapagLloydResponse.getRoutings().forEach(expectedRoutingDetail -> {
            RoutingDetail actualRoutingResponse = routingsResponse.getRoutings().get(actualCounter.get());
            assertEquals(expectedRoutingDetail.getRoutingId().getRequestIdNumber(),
                    actualRoutingResponse.getRoutingId().getRequestIdNumber());
            assertEquals(expectedRoutingDetail.getRoutingId().getRelativeNumber(),
                    actualRoutingResponse.getRoutingId().getRelativeNumber());
            assertEquals(expectedRoutingDetail.getStartLocationName(), actualRoutingResponse.getStartLocationName());
            assertEquals(expectedRoutingDetail.getStartLocationCode(), actualRoutingResponse.getStartLocationCode());
            assertEquals(expectedRoutingDetail.getEndLocationName(), actualRoutingResponse.getEndLocationName());
            assertEquals(expectedRoutingDetail.getEndLocationCode(), actualRoutingResponse.getEndLocationCode());
            assertEquals(expectedRoutingDetail.getNameOfVesselOnMainCarriage(), actualRoutingResponse.getNameOfVesselOnMainCarriage());
            assertEquals(expectedRoutingDetail.getScheduleVoyageNumberOnMainCarriage(), actualRoutingResponse.getScheduledVoyageNumberOnMainCarriage());
            assertEquals(expectedRoutingDetail.getServiceOnMainCarriage(), actualRoutingResponse.getServiceOnMainCarriage());
            assertEquals(ISODateTimeFormat.dateTimeParser().parseDateTime(expectedRoutingDetail.getDepartureDateTime()).toDate(),
                    actualRoutingResponse.getDepartureDateTime());
            assertEquals(ISODateTimeFormat.dateTimeParser().parseDateTime(expectedRoutingDetail.getArrivalDateTime()).toDate(),
                    actualRoutingResponse.getArrivalDateTime());
            assertEquals(expectedRoutingDetail.getTransitTime(), actualRoutingResponse.getTransitTime());
            assertEquals(expectedRoutingDetail.getNumberOfTransshipments(), actualRoutingResponse.getNumberOfTransshipments());
            assertEquals(expectedRoutingDetail.getAvailabilityStatus(), actualRoutingResponse.getAvailablityStatus());
            assertEquals(expectedRoutingDetail.getDisplayRestriction(), actualRoutingResponse.getDisplayRestriction());
            assertEquals(expectedRoutingDetail.getDetails().size(),
                    actualRoutingResponse.getDetails().size());
            AtomicReference<Integer> routingSectionCounter = new AtomicReference<>(0);
            expectedRoutingDetail.getDetails().forEach(expectedRoutingSection -> {

                ScheduleDetail actualScheduleDetails = actualRoutingResponse.getDetails().get(routingSectionCounter.get());
                assertEquals(expectedRoutingSection.getStartLocationCode(), actualScheduleDetails.getStartLocationCode());
                assertEquals(expectedRoutingSection.getStartLocationName(), actualScheduleDetails.getStartLocationName());
                assertEquals(expectedRoutingSection.getEndLocationName(), actualScheduleDetails.getEndLocationName());
                assertEquals(expectedRoutingSection.getEndLocationCode(), actualScheduleDetails.getEndLocationCode());
                assertEquals(expectedRoutingSection.getEndLocationCode(), actualScheduleDetails.getEndLocationCode());
                assertEquals(TransportMode.MaritimeTransport, actualScheduleDetails.getModeOfTransport());
                assertEquals(ISODateTimeFormat.dateTimeParser().parseDateTime(expectedRoutingSection.getDepartureDateTime()).toDate(), actualScheduleDetails.getDepartureDateTime());
                assertEquals(ISODateTimeFormat.dateTimeParser().parseDateTime(expectedRoutingSection.getArrivalDateTime()).toDate(), actualScheduleDetails.getArrivalDateTime());
                assertEquals(expectedRoutingSection.getVoyageNumber(), actualScheduleDetails.getVoyageNumber());
                assertEquals(expectedRoutingSection.getScheduleVoyageNumber(), actualScheduleDetails.getScheduledVoyageNumber());
                assertEquals(expectedRoutingSection.getVesselName(), actualScheduleDetails.getVesselName());
                assertEquals(expectedRoutingSection.getService(), actualScheduleDetails.getService());
                assertEquals(expectedRoutingSection.getTransitTime(),
                        Integer.valueOf(actualScheduleDetails.getTransitTime()));
                assertEquals(expectedRoutingSection.getIsMainCarriage(), actualScheduleDetails.getIsMainCarriage());

                routingSectionCounter.getAndSet(routingSectionCounter.get() + 1);
            });

            assertEquals(expectedRoutingDetail.getRestrictionReasons().size(),
                    actualRoutingResponse.getRestrictionReasons().size());

            AtomicReference<Integer> restrictionCounter = new AtomicReference<>(0);
            expectedRoutingDetail.getRestrictionReasons().forEach(expectedRestrictionReason -> {

                RestrictionReason actualRestrictionReason =
                        actualRoutingResponse.getRestrictionReasons().get(restrictionCounter.get());
                assertEquals(expectedRestrictionReason.getRestrictionCode(), actualRestrictionReason.getRestrictionCode());
                assertEquals(expectedRestrictionReason.getRestrictionDescription(),
                        actualRestrictionReason.getRestrictionDescription());
                assertEquals(expectedRestrictionReason.getOpenTeuForStandardContainer(),
                        actualRestrictionReason.getOpenTeuForStandardContainer());
                assertEquals(expectedRestrictionReason.getOpenPlugsForActiveReefer(),
                        actualRestrictionReason.getOpenPlugsForActiveReefer());
                assertEquals(expectedRestrictionReason.getOpenWeightInKgm(),
                        actualRestrictionReason.getOpenWeightInKgm());
                restrictionCounter.getAndSet(restrictionCounter.get() + 1);
            });
            actualCounter.getAndSet(actualCounter.get() + 1);
        });

       AtomicReference<Date> departureDate = new AtomicReference<>();
       Collections.sort(routingsResponse.getRoutings());
        routingsResponse.getRoutings().stream().forEach(routingDetail -> {
            if (departureDate.get() != null) {
                assertTrue(departureDate.get().before(routingDetail.getDepartureDateTime()));
            }
            departureDate.set(routingDetail.getDepartureDateTime());
        });
    }

        @Test
        public void testFailedMapping() {
                hapagLloydResponse.getRoutings().get(0).setDepartureDateTime("Dummy");
                assertThrows(IllegalArgumentException.class, () -> responseMapper.mapResponse(hapagLloydResponse, response));
        }
}