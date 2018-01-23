package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class ValidationPlanFactory {

    private CarrierValidations carrierValidations;

    private BookerValidations bookerValidations;

    private PartyValidations partyValidations;

    private HeaderLocationValidations headerLocationValidations;

    @Inject
    public ValidationPlanFactory(
            CarrierValidations carrierValidations,
            BookerValidations bookerValidations,
            PartyValidations partyValidations,
            HeaderLocationValidations headerLocationValidations) {
        this.carrierValidations = carrierValidations;
        this.bookerValidations = bookerValidations;
        this.partyValidations = partyValidations;
        this.headerLocationValidations = headerLocationValidations;
    }

    public ValidationPlan newValidationPlan(Contract contract, ValidationContext context) {

        List<ValidationRule> rules = new ArrayList<>();

        rules.add(ValidationSupport::mustBeJsr303Valid);

        if (contract.getBookingStateValue() == BookingState.REQUEST) {
        	
        	// XXX the party and header location rules all attempt to cast
        	// the Contract to BookingRequestContract and will fail if
        	// a different object type is supplied 
        	
            //party Entity validations -- starts

            rules.add(partyValidations::checkPartyRoleCount);
            rules.add(partyValidations::checkShipperFreightForwarderExists);
            rules.add(partyValidations::checkShipperFreightForwarderPartyId);
            rules.add(partyValidations::checkParties);

            //party Entity validations -- Ends

            //Header Location Validations - starts

            rules.add(headerLocationValidations::comparePlaceOfReceiptPlaceOfDelivery);
            rules.add(headerLocationValidations::checkLocationTypeCount);
            rules.add(headerLocationValidations::placeOfReceiptIsRequired);
            rules.add(headerLocationValidations::placeOfDeliveryIsRequired);

            //Header Location Validations - ends

        	
            rules.add(carrierValidations::bookingMustNotExist);
            rules.add(bookerValidations::carrierReferenceNumberMustBeUnique);
        } else if (contract.getBookingStateValue() == BookingState.AMEND
                || contract.getBookingStateValue() == BookingState.CANCEL) {
            rules.add(carrierValidations::bookingMustExist);
            rules.add(bookerValidations::carrierReferenceNumberMustMatch);
        }

        return new ValidationPlan(rules);
    }
}
