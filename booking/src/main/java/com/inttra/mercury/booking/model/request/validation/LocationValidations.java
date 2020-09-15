package com.inttra.mercury.booking.model.request.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class LocationValidations {

    static final String ERROR_200037 = "200037";
    static final String ERROR_200039 = "200039";
    static final String ERROR_200040 = "200040";
    static final String ERROR_200048 = "200048";
    static final String ERROR_221024 = "221024";
    static final String ERROR_221025 = "221025";
    static final String ERROR_215024 = "215024";
    static final String ERROR_215025 = "215025";
    private static final MessageSupport messages = new MessageSupport("LocationValidations");
    private ValidationHelper validationHelper;

    @Inject
    public LocationValidations(ValidationHelper validationHelper) {
        this.validationHelper = validationHelper;
    }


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

    public List<ValidationError> checkForHeaderLocationDateRangeAndFormat(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {

        List<ValidationError> validationErrorList = new ArrayList<>();
        Location placeOfReceipt = getSpecifiedLocation(bookingRequestContract.getTransactionLocations(), LocationType.PlaceOfReceipt);
        LocationDate earliestDepartureDate = getSpecifiedLocationDate(placeOfReceipt, LocationDateType.EarliestDepartureDate);

        //200039: Earliest Departure Date at Place of Receipt must be within 400 days of system date.
        validationErrorList.addAll(validationHelper.checkForDateRange(earliestDepartureDate, messages, ERROR_200039));

        Location placeOfDelivery = getSpecifiedLocation(bookingRequestContract.getTransactionLocations(), LocationType.PlaceOfDelivery);
        LocationDate latestDeliveryDate = getSpecifiedLocationDate(placeOfDelivery, LocationDateType.LatestDeliveryDate);

        //200048: Latest Delivery Date at Place of Delivery must be within 400 days of system date.
        validationErrorList.addAll(validationHelper.checkForDateRange(latestDeliveryDate, messages, ERROR_200048));


        //215024: Time must not be included when the format is 'CCYYMMDD'
        //This applies to Estimated Departure Date and Latest Delivery Date types under 'Place of Receipt' or 'Place Delivery'.
        //215025 : Time must be included when the format is 'CCYYMMDDHHMM'
        // This applies to Estimated Departure Date and Latest Delivery Date types under 'Place of Receipt' or 'Place Delivery'.
        validationErrorList.addAll(checkForDateFormat(earliestDepartureDate, LocationType.PlaceOfReceipt));
        validationErrorList.addAll(checkForDateFormat(latestDeliveryDate, LocationType.PlaceOfDelivery));



        //200040: Latest Delivery Date at Place of Delivery must be later than the Earliest Departure Date at Place of Receipt.
        if(earliestDepartureDate != null && validationHelper.getDateValidations().isValidDateValue(earliestDepartureDate) &&
            latestDeliveryDate != null && validationHelper.getDateValidations().isValidDateValue(latestDeliveryDate)) {
            if(latestDeliveryDate.getLocalDateTime().compareTo(earliestDepartureDate.getLocalDateTime()) <= 0) {
                validationErrorList.add(ValidationError.builder(messages, ERROR_200040).datevalue1(latestDeliveryDate.getDateValue())
                    .datevalue2(earliestDepartureDate.getDateValue()).build());
            }
        }

        //221024: Date Type, Latest Delivery Date, may only be provided with Location Type, Place of Delivery.
        bookingRequestContract.getTransactionLocations().forEach(location -> {
            LocationDate latestDeliveryLocationDate = getSpecifiedLocationDate(location, LocationDateType.LatestDeliveryDate);
            if(latestDeliveryLocationDate != null && !LocationType.PlaceOfDelivery.equals(location.getLocationType())){
                validationErrorList.add(ValidationError.builder(messages, ERROR_221024).datevalue(latestDeliveryLocationDate.getDateValue()).build());
            }
        });


        //221025: Date Type Earliest Departure Date, may only be provided with Location Type Place of Receipt.
        bookingRequestContract.getTransactionLocations().forEach(location -> {
            LocationDate earliestDepartureLocationDate = getSpecifiedLocationDate(location, LocationDateType.EarliestDepartureDate);
            if(earliestDepartureLocationDate != null && !LocationType.PlaceOfReceipt.equals(location.getLocationType())){
                validationErrorList.add(ValidationError.builder(messages, ERROR_221025).datevalue(earliestDepartureLocationDate.getDateValue()).build());
            }
        });


        return validationErrorList;
    }

    private List<ValidationError> checkForDateFormat(LocationDate locationDate, LocationType locationType) {
        if(locationDate != null && locationDate.getDateFormat() != null) {
            if(DateFormat.CCYYMMDD.equals(locationDate.getDateFormat())
                && !validationHelper.getDateValidations().isValidDateValue(locationDate)) {
                return  Arrays.asList(ValidationError.builder(messages, ERROR_215024).locationType(locationType.getDescription())
                .locationDateType(locationDate.getType().getDescription()).datevalue(locationDate.getDateValue()).build());
            }
            else if (DateFormat.CCYYMMDDHHMM.equals(locationDate.getDateFormat())
                && !validationHelper.getDateValidations().isValidDateValue(locationDate)) {
                return  Arrays.asList(ValidationError.builder(messages, ERROR_215025).locationType(locationType.getDescription())
                    .locationDateType(locationDate.getType().getDescription()).datevalue(locationDate.getDateValue()).build());
            }
        }
        return Collections.emptyList();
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
