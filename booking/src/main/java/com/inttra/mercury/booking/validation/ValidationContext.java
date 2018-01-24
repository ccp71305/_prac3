package com.inttra.mercury.booking.validation;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ValidationContext {

    private BookingService bookingService;

    private InttraPrincipal actor;

    private Booking booking;

    private Set<Party> resolvedParties = new HashSet<Party>();

    private Set<LocationAdditionalInfo> transactionLocationAddInfoList = new HashSet<LocationAdditionalInfo>();

    private List<ValidationError> validationErrors = new ArrayList<ValidationError>();

    public ValidationContext(
        BookingService bookingService,
        InttraPrincipal actor,
        Booking booking,
        Set<Party> resolvedParties,
        Set<LocationAdditionalInfo> transactionLocationAddInfoList) {
        this.bookingService = bookingService;
        this.actor = actor;
        this.booking = booking;
        this.resolvedParties = resolvedParties;
        this.transactionLocationAddInfoList = transactionLocationAddInfoList;
    }

    public BookingService getBookingService() {
        return bookingService;
    }

    public InttraPrincipal getActor() {
        return actor;
    }

    public Booking getBooking() {
        return booking;
    }

    public Optional<Party> getSingleResolvedPartyOfType(PartyRole pr) {
        return resolvedParties.stream().filter(x -> x.getPartyRole() == pr).findFirst();
    }

    public Party getCarrier() {
        return getSingleResolvedPartyOfType(PartyRole.Carrier).orElse(null);
    }

    public Party getBooker() {
        return getSingleResolvedPartyOfType(PartyRole.Booker).orElse(null);
    }

    public Party getShipper() {
        return getSingleResolvedPartyOfType(PartyRole.Shipper).orElse(null);
    }

    public Party getForwarder() {
        return getSingleResolvedPartyOfType(PartyRole.Forwarder).orElse(null);
    }

    public Set<Party> getResolvedParties() {
    	return resolvedParties;
    }

    public Set<LocationAdditionalInfo> getTransactionLocationAddInfoList(){
        return this.transactionLocationAddInfoList;
    }

    public List<ValidationError> getValidationErrors(){
        return this.validationErrors;
    }

    public void setValidationErrors(List<ValidationError> validationErrors){
        this.validationErrors = validationErrors;
    }
}
