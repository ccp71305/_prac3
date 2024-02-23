package com.inttra.mercury.vas.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Validates INTTRA Contract Party Request to Carriers
 */
@Slf4j
@Singleton
public class InttraContractPartyRequestValidatorHapagLloyd implements InttraContractPartyRequestValidation {

    @Override
    public void validate(String scacCode, String contractOrTariffNumber, InttraPrincipal actor) throws WebApplicationException {
        List<String> errorMessages = new ArrayList<>();
        errorMessages.add(validateScacCode(scacCode));
        errorMessages.add(isValidContractORTariffNumber(contractOrTariffNumber));
        String errorMessage = errorMessages.stream().filter(Objects::nonNull).collect(Collectors.joining(", "));
        if (errorMessage.length() > 0) {
            throw new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        }
    }

    private String validateScacCode(String scacCode) {
        String errorMessage = null;
        if (StringUtils.isEmpty(scacCode)) {
            errorMessage = "SCAC Code cannot be empty or Null";
        } else if (scacCode.trim().length() != SCAC_CODE_LENGTH) {
            errorMessage = "Invalid SCAC Code length";
        } else if (StringUtils.containsWhitespace(scacCode.trim())) {
            errorMessage = "Invalid SCAC Code";
        }

        return errorMessage;
    }

    private String isValidContractORTariffNumber(String contractOrTarfiffNumber) {
        String errorMessage = null;
        if (StringUtils.isEmpty(contractOrTarfiffNumber)) {
            errorMessage = "Contract/Tariff Number cannot be empty or Null";
        } else if (contractOrTarfiffNumber.trim().length() == 0) {
            errorMessage = "Invalid Contract/Tariff Number";
        }

        return errorMessage;
    }
}
