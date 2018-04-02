package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@NoArgsConstructor
public class HeaderLocationValidations {
	static final String ERROR_215020 = "215020";
	static final String ERROR_224075 = "224075";
	static final String ERROR_215023 = "215023";
	private static final MessageSupport messages = new MessageSupport("LocationValidations");

    public List<ValidationError> executeHeaderLocationRules(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        //To do - Other International languages
        if (confirmPendingMessage == null
                || context == null
                || confirmPendingMessage.getTransactionLocations() == null
                || confirmPendingMessage.getTransactionLocations().isEmpty()
                ) {
            return errors;
        }
        validateResolvedLocationIdentifiers(confirmPendingMessage, errors, context);
        return errors;
    }
    private void validateResolvedLocationIdentifiers(ConfirmPendingMessage confirmPendingMessage, List<ValidationError> errors, ValidationContext context) {
        Set<LocationType> validSet =
                new HashSet<LocationType>
                (Arrays.asList(
                        LocationType.FirstForeignPortOfAcceptance,
                        LocationType.FinalPortForAMSDocumentation,
                        LocationType.FirstUSPort,
                        LocationType.LastNonUSPort));

        for (Location location : confirmPendingMessage.getTransactionLocations()) {
            if (validSet.contains(location.getLocationType())) {
                if (!Strings.isNullOrEmpty(location.getIdentifierValue()) && !location.isResolvedLocation(location, context)) {
                    String errorKey = location.getIdentifierType() == LocationIdentifierType.UNLOC ? ERROR_215020 : ERROR_224075;
                    errors.add(ValidationError.builder(messages, errorKey)
                            .locationType(location.getLocationType().getDescription())
                            .identifierValue(location.getIdentifierValue())
                            .build());
                }
                if (location.getCountry() != null && !location.isResolvedCountry(location, context)) {
                    String errorKey = ERROR_215023;
                    errors.add(ValidationError.builder(messages, errorKey)
                            .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                            .identifierValue((location.getCountry() == null || location.getCountry().getCountryCodeValue() == null) ? "" : location.getCountry().getCountryCodeValue())
                            .build());
                }
            }
        }
    }
}