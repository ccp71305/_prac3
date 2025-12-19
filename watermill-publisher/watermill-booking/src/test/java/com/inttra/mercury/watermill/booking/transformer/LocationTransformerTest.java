package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BCHdrLocationType;
import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction.Location;
import com.e2open.watermill.proto.logistics.LocationDateType;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.watermill.commons.support.Json;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class LocationTransformerTest {
    private final Helper helper = new Helper();

    @Test
    public void shouldMatchLocation() throws Exception {
        ConfirmPendingMessage confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        LocationTransformer locationTransformer = new LocationTransformer();
        locationTransformer.transform(confirmBuilder, confirm.getTransactionLocations());
        List<Location> locations = confirmBuilder.build().getTransactionLocationsList();
        System.out.println(locations);

        Location location = locations.get(1);
        assertEquals(BCHdrLocationType.BC_LOCATION_TYPE_FIRST_US_PORT, location.getLocationType());
        assertEquals("USOAK", location.getLocation().getIdentifierValue());
        assertEquals("OAKLAND, CA", location.getLocation().getCity());
        assertEquals("OAKLAND,CALIFORNIA,UNITED STATES", location.getLocation().getLocationSystemLiteral());
        assertEquals(LocationDateType.ESTIMATED_ARRIVAL_DATE, location.getLocationDates(0).getDateType());
        assertEquals(7, location.getLocationDates(0).getDate().getDay());
    }
}
