package com.inttra.mercury.booking.validation;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Only Getters and Adders
 */
@NoArgsConstructor
public class ValidationContext {

    @Getter
    private InttraPrincipal actor;

    @Getter
    private Booking booking;

    private Map<PartyRole, Party> resolvedParties= new HashMap<>();

    @Getter
    private Set<LocationAdditionalInfo> transactionLocationAddInfoList = new HashSet<>();

    @Getter
    @Setter
    private List<ValidationError> validationErrors = new ArrayList<ValidationError>();

    public ValidationContext(final InttraPrincipal actor,
                             final Booking booking,
                             final Set<Party> resolvedParties,
                             final Set<LocationAdditionalInfo> transactionLocationAddInfoList) {
        this.actor = actor;
        this.booking = booking;
        this.resolvedParties = Optional.ofNullable(resolvedParties)
                .orElse(Collections.emptySet())
                .stream()
                .collect(Collectors.toMap(Party::getPartyRole, p -> p));
        this.transactionLocationAddInfoList = transactionLocationAddInfoList;
    }

    public Party getCarrier() {
        return resolvedParties.getOrDefault(PartyRole.Carrier,null);
    }

    public Party getBooker() {
        return resolvedParties.getOrDefault(PartyRole.Booker,null);
    }

    public Party getShipper() {
        return resolvedParties.getOrDefault(PartyRole.Shipper,null);
    }

    public Party getForwarder() {
        return resolvedParties.getOrDefault(PartyRole.Forwarder,null);
    }

    public void addAllValidationError(List<ValidationError> validationErrors) {
        this.validationErrors.addAll(validationErrors);
    }

    public void addValidationError(ValidationError validationError) {
        this.validationErrors.add(validationError);
    }

    public boolean hasValidationError() {
        return !this.validationErrors.isEmpty();
    }

}
