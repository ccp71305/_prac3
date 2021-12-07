package com.inttra.mercury.vas.validators;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.constants.MovementType;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.WebApplicationException;
import java.util.*;

/**
 * Validates INTTRA Routing Request to HapagLloyd
 */
public class InttraRoutingRequestValidatorHapagLloyd implements  InttraRoutingRequestValidation {

    private final GeographyClient geographyClient;
    private final ContainerTypeClient containerTypeClient;

    public InttraRoutingRequestValidatorHapagLloyd(GeographyClient geographyClient, ContainerTypeClient containerTypeClient) {
        this.geographyClient = geographyClient;
        this.containerTypeClient = containerTypeClient;
    }

    @Override
    public void validate(RoutingsRequest request, InttraPrincipal actor) throws WebApplicationException {

    }

    private String validateLocation(String locationCode, String fieldName, Boolean isFieldMandary){

        String errorMessage = "";
        if (isFieldMandary && ((null != locationCode && locationCode.trim().length() == 0) ||
                                                                                   StringUtils.isEmpty(locationCode))){
            errorMessage =
                    new StringBuilder().append(fieldName).append(" is Mandatory for Routing Request").toString();
        } else if (null != locationCode){
            if (UNLOC_LENGTH != locationCode.trim().length()) {
                errorMessage =
                        new StringBuilder().append(fieldName).append(" with value :").append(fieldName).
                                append(" is not valid, the length should be ").append(UNLOC_LENGTH).toString();
            }
            else if (StringUtils.containsWhitespace(locationCode)) {
                errorMessage =  new StringBuilder().append(fieldName).append(" with value :").
                        append(fieldName).append(" is not valid, cannot have whitespaces").toString();
            }
        }

        return errorMessage;
    }

    private String validateDate(Date date, String fieldName, Boolean isFieldMandary){
        String errorMesage = "";
        if (isFieldMandary && date == null) {
            errorMesage = new StringBuilder().append(fieldName).append(" is Mandatory").toString();
        } else if (date != null && Calendar.getInstance().getTime().before(date)) {
            errorMesage = new StringBuilder().append(fieldName).append(date.toString()).
                            append(" cannot be in the past").toString();
        }

        return errorMesage;
    }

    private String validateTimeRange(Integer timeRange) {
        String errorMesage = "";
        if (timeRange != null && timeRange.intValue() <= 0) {
            errorMesage = "Invalid Time Range";
        }

        return errorMesage;
    }

    private String validateHaulage(MovementType exportHaulage,String mode) {
        String errorMesage = "";
        if (exportHaulage == null) {
            errorMesage = mode + " Haulage is mandatory";
        }

        return errorMesage;
    }

    private void validateContainer(Container container, List<String> errorMessages) {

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
        if (StringUtils.isEmpty(contractOrTarfiffNumber) ) {
            errorMessage = "Contract/Tariff Number cannot be empty or Null";
        } else if (contractOrTarfiffNumber.trim().length() == 0) {
            errorMessage = "Invalid Contract/Tariff Number";
        }

        return errorMessage;
    }
}
