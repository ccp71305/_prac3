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
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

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

    @Before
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
        Assert.assertEquals(hapagLloydResponse.getRoutings().size(), routingsResponse.getRoutings().size());
        Assert.assertEquals("Unique", routingsResponse.getCarrierUniqueResponseId());
        Assert.assertTrue(routingsResponse.getId().trim().length() > 0);
        AtomicReference<Integer> actualCounter = new AtomicReference<>(0);
        hapagLloydResponse.getRoutings().forEach(expectedRoutingDetail -> {
            RoutingDetail actualRoutingResponse = routingsResponse.getRoutings().get(actualCounter.get());
            Assert.assertEquals(expectedRoutingDetail.getRoutingId().getRequestIdNumber(),
                    actualRoutingResponse.getRoutingId().getRequestIdNumber());
            Assert.assertEquals(expectedRoutingDetail.getRoutingId().getRelativeNumber(),
                    actualRoutingResponse.getRoutingId().getRelativeNumber());
            Assert.assertEquals(expectedRoutingDetail.getStartLocationName(), actualRoutingResponse.getStartLocationName());
            Assert.assertEquals(expectedRoutingDetail.getStartLocationCode(), actualRoutingResponse.getStartLocationCode());
            Assert.assertEquals(expectedRoutingDetail.getEndLocationName(), actualRoutingResponse.getEndLocationName());
            Assert.assertEquals(expectedRoutingDetail.getEndLocationCode(), actualRoutingResponse.getEndLocationCode());
            Assert.assertEquals(expectedRoutingDetail.getNameOfVesselOnMainCarriage(), actualRoutingResponse.getNameOfVesselOnMainCarriage());
            Assert.assertEquals(expectedRoutingDetail.getScheduleVoyageNumberOnMainCarriage(), actualRoutingResponse.getScheduledVoyageNumberOnMainCarriage());
            Assert.assertEquals(expectedRoutingDetail.getServiceOnMainCarriage(), actualRoutingResponse.getServiceOnMainCarriage());
            Assert.assertEquals(ISODateTimeFormat.dateTimeParser().parseDateTime(expectedRoutingDetail.getDepartureDateTime()).toDate(),
                    actualRoutingResponse.getDepartureDateTime());
            Assert.assertEquals(ISODateTimeFormat.dateTimeParser().parseDateTime(expectedRoutingDetail.getArrivalDateTime()).toDate(),
                    actualRoutingResponse.getArrivalDateTime());
            Assert.assertEquals(expectedRoutingDetail.getTransitTime(), actualRoutingResponse.getTransitTime());
            Assert.assertEquals(expectedRoutingDetail.getNumberOfTransshipments(), actualRoutingResponse.getNumberOfTransshipments());
            Assert.assertEquals(expectedRoutingDetail.getAvailabilityStatus(), actualRoutingResponse.getAvailablityStatus());
            Assert.assertEquals(expectedRoutingDetail.getDisplayRestriction(), actualRoutingResponse.getDisplayRestriction());
            Assert.assertEquals(expectedRoutingDetail.getDetails().size(),
                    actualRoutingResponse.getDetails().size());
            AtomicReference<Integer> routingSectionCounter = new AtomicReference<>(0);
            expectedRoutingDetail.getDetails().forEach(expectedRoutingSection -> {

                ScheduleDetail actualScheduleDetails = actualRoutingResponse.getDetails().get(routingSectionCounter.get());
                Assert.assertEquals(expectedRoutingSection.getStartLocationCode(), actualScheduleDetails.getStartLocationCode());
                Assert.assertEquals(expectedRoutingSection.getStartLocationName(), actualScheduleDetails.getStartLocationName());
                Assert.assertEquals(expectedRoutingSection.getEndLocationName(), actualScheduleDetails.getEndLocationName());
                Assert.assertEquals(expectedRoutingSection.getEndLocationCode(), actualScheduleDetails.getEndLocationCode());
                Assert.assertEquals(expectedRoutingSection.getEndLocationCode(), actualScheduleDetails.getEndLocationCode());
                Assert.assertEquals(TransportMode.MaritimeTransport, actualScheduleDetails.getModeOfTransport());
                Assert.assertEquals(ISODateTimeFormat.dateTimeParser().parseDateTime(expectedRoutingSection.getDepartureDateTime()).toDate(), actualScheduleDetails.getDepartureDateTime());
                Assert.assertEquals(ISODateTimeFormat.dateTimeParser().parseDateTime(expectedRoutingSection.getArrivalDateTime()).toDate(), actualScheduleDetails.getArrivalDateTime());
                Assert.assertEquals(expectedRoutingSection.getVoyageNumber(), actualScheduleDetails.getVoyageNumber());
                Assert.assertEquals(expectedRoutingSection.getScheduleVoyageNumber(), actualScheduleDetails.getScheduledVoyageNumber());
                Assert.assertEquals(expectedRoutingSection.getVesselName(), actualScheduleDetails.getVesselName());
                Assert.assertEquals(expectedRoutingSection.getService(), actualScheduleDetails.getService());
                Assert.assertEquals(expectedRoutingSection.getTransitTime(),
                        Integer.valueOf(actualScheduleDetails.getTransitTime()));
                Assert.assertEquals(expectedRoutingSection.getIsMainCarriage(), actualScheduleDetails.getIsMainCarriage());

                routingSectionCounter.getAndSet(routingSectionCounter.get() + 1);
            });

            Assert.assertEquals(expectedRoutingDetail.getRestrictionReasons().size(),
                    actualRoutingResponse.getRestrictionReasons().size());

            AtomicReference<Integer> restrictionCounter = new AtomicReference<>(0);
            expectedRoutingDetail.getRestrictionReasons().forEach(expectedRestrictionReason -> {

                RestrictionReason actualRestrictionReason =
                        actualRoutingResponse.getRestrictionReasons().get(restrictionCounter.get());
                Assert.assertEquals(expectedRestrictionReason.getRestrictionCode(), actualRestrictionReason.getRestrictionCode());
                Assert.assertEquals(expectedRestrictionReason.getRestrictionDescription(),
                        actualRestrictionReason.getRestrictionDescription());
                Assert.assertEquals(expectedRestrictionReason.getOpenTeuForStandardContainer(),
                        actualRestrictionReason.getOpenTeuForStandardContainer());
                Assert.assertEquals(expectedRestrictionReason.getOpenPlugsForActiveReefer(),
                        actualRestrictionReason.getOpenPlugsForActiveReefer());
                Assert.assertEquals(expectedRestrictionReason.getOpenWeightInKgm(),
                        actualRestrictionReason.getOpenWeightInKgm());
                restrictionCounter.getAndSet(restrictionCounter.get() + 1);
            });
            actualCounter.getAndSet(actualCounter.get() + 1);
        });

       AtomicReference<Date> departureDate = new AtomicReference<>();
       Collections.sort(routingsResponse.getRoutings());
        routingsResponse.getRoutings().stream().forEach(routingDetail -> {
            if (departureDate.get() != null) {
                Assert.assertTrue(departureDate.get().before(routingDetail.getDepartureDateTime()));
            }
            departureDate.set(routingDetail.getDepartureDateTime());
        });
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFailedMapping() {
        hapagLloydResponse.getRoutings().get(0).setDepartureDateTime("Dummy");
        responseMapper.mapResponse(hapagLloydResponse, response);
    }
}