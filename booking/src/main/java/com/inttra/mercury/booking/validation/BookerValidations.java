package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.util.MessageSupport;
import org.apache.commons.lang3.StringUtils;

import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BookerValidations {

    static final String ERROR_200069 = "200069";
	static final String ERROR_200065 = "200065";
	static final String ERROR_206809 = "206809";
	static final String ERROR_000200 = "000200";
    private static final String ERROR_666660 = "666660";
	
    private static final MessageSupport messages = new MessageSupport("BookerValidations");
    public static final String SHIPMENT_ID = "shipmentId";

    private BookingLocator bookingLocator;

    @Inject
    public BookerValidations(BookingLocator bookingLocator) {
        this.bookingLocator = bookingLocator;
    }

    // 200069 -- carrier reference number in the received messages must match
    // the one in the booking
    public List<ValidationError> carrierReferenceNumberMustMatch(
        BookingRequestContract contract, ValidationContext context) {

        List<ValidationError> errors = new ArrayList<ValidationError>();

        Booking booking = context.getBooking();

        String inputCarrierReferenceNumber = contract.getCarrierReferenceNumber();
        String bookingCarrierReferenceNumber = booking.getCarrierReferenceNumber();

        if (StringUtils.isNotBlank(inputCarrierReferenceNumber)) {
            if (StringUtils.isNotBlank(bookingCarrierReferenceNumber)
                    && inputCarrierReferenceNumber.equals(bookingCarrierReferenceNumber)) {
                // ok
            } else {
                errors.add(ValidationError.builder(messages, ERROR_200069).build());
            }
        }
        
        return errors;
    }
    
    public List<ValidationError> rejectIfNonInttra(
            Contract contract, ValidationContext context) {
    	List<ValidationError> errors = new ArrayList<ValidationError>();
    	Booking booking = context.getBooking();
    	if (booking != null && booking.isNonInttraBooking()) {
    		errors.add(ValidationError.builder(messages, ERROR_000200).build());
    	}
    	return errors;
    }

    // 200065 -- carrier reference number must be unique
    public List<ValidationError> carrierReferenceNumberMustBeUnique(
        Contract contract, ValidationContext context) throws Exception {
        List<ValidationError> errors = new ArrayList<ValidationError>();
        String carrierBookingNumberReference = contract.calcTransactionReferences().stream()
            .filter(Objects::nonNull).filter(reference -> BRReferenceType.BookingNumber.toString().equals(reference.calcReferenceType()))
            .map(reference -> reference.getReferenceValue()).filter(ref-> ref != null).findFirst().orElse("");
        if (!Strings.isNullOrEmpty(carrierBookingNumberReference)) {
            List<Booking> bookings = bookingLocator.findActiveBookingsByCarrierIdAndCarrierReferenceNumber(context.getCarrier().getPartyId(),
                carrierBookingNumberReference);
            if (bookings != null && !bookings.isEmpty()) {
                errors.add(ValidationError.builder(messages, ERROR_200065).identifierValue(carrierBookingNumberReference).name(context.getCarrier().getPartyName()).build());
            }
        }
        return errors;
    }

    public List<ValidationError> checkForBookerParty(Contract contract, ValidationContext context) {
        List<ValidationError> errorList = new ArrayList<>();

        if((contract.getBookingStateValue().isCarrierStatus() || 
            contract.getBookingStateValue() == BookingState.AMEND) && context.getBooking() != null) {
            BookingDetail latestCustomerBookingDetail = context.getBooking().getLatestCustomerBookingDetail();
            if(latestCustomerBookingDetail != null && context.getBooker() != null) {
                if(!context.getBooker().getPartyId().equals(latestCustomerBookingDetail.getBookerId())) {
                    errorList.add(ValidationError.builder(messages, ERROR_206809)
                        .identifierValue(Strings.nullToEmpty(latestCustomerBookingDetail.getBookerName())).build());
                }
            }
        }

        return errorList;
    }

    public List<ValidationError> checkShipmentIdExists(Contract contract, ValidationContext context) {
        List<ValidationError> errorList = new ArrayList<>();

        if(contract.getChannel().equals(Channel.EDI) && StringUtils.isBlank(contract.getShipmentId())) {
            errorList.add(ValidationError.builder(messages, ERROR_666660)
                    .invalidFieldName(SHIPMENT_ID).build());
        }

        return errorList;
    }
}
