package com.inttra.mercury.booking.model.request.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class LocationValidations {

    static final String ERROR_200037 = "200037";
    private static final MessageSupport messages = new MessageSupport("LocationValidations");

    public List<ValidationError> checkForLocationDates(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {

        //One of Earliest Departure at Place of Receipt or Latest Delivery Date at Place of Delivery or Vessel and Voyage must be provided

        Location placeOfReceiptDate = getSpecifiedLocation(bookingRequestContract.getTransactionLocations(), LocationType.PlaceOfReceipt);
        LocationDate earliestDepartureDate = getSpecifiedLocationDate(placeOfReceiptDate, LocationDateType.EarliestDepartureDate);

        if(earliestDepartureDate != null && earliestDepartureDate.getDateFormat() != null && !Strings.isNullOrEmpty(earliestDepartureDate.getDateValue())) {
            return Collections.emptyList();
        }

        Location placeOfDelivery  = getSpecifiedLocation(bookingRequestContract.getTransactionLocations(), LocationType.PlaceOfDelivery);
        LocationDate latestDeliverydate = getSpecifiedLocationDate(placeOfDelivery, LocationDateType.LatestDeliveryDate);

        if(latestDeliverydate != null && latestDeliverydate.getDateFormat() != null && !Strings.isNullOrEmpty(latestDeliverydate.getDateValue())) {
            return Collections.emptyList();
        }

        if(bookingRequestContract.getTransportLegs().stream().anyMatch(leg ->
            TransportStageType.MainCarriage.equals(leg.getStage()) &&
                (!Strings.isNullOrEmpty(leg.getVesselName()) || !Strings.isNullOrEmpty(leg.getLloydsCode()))
                && !Strings.isNullOrEmpty(leg.getConveyanceNumber()))) {
            return Collections.emptyList();
        }

        return Arrays.asList(ValidationError.builder(messages, ERROR_200037).build());

    }

    private Location getSpecifiedLocation(List<Location> locationList, LocationType locationType) {
        if(locationList != null && !locationList.isEmpty()) {
            return locationList.stream().filter(x -> locationType.equals(x.getLocationType())).findFirst().orElse(null);
        }
        return null;
    }

    private LocationDate getSpecifiedLocationDate(Location location, LocationDateType locationDateType) {
        if(location != null && location.getLocationDates() != null && !location.getLocationDates().isEmpty() && locationDateType != null) {
            return location.getLocationDates().stream().filter(x -> locationDateType.equals(x.getType())).findFirst().orElse(null);
        }
        return null;
    }
}
