package com.inttra.mercury.vas.validators;

import com.google.inject.Inject;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import com.inttra.mercury.vas.networkservices.geography.model.Geography;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class LocationValidator {

    private static final String INVALID_VALUE = "%s has an invalid value %s";
    private static final String IS_REQUIRED = "%s is Required";

    private final GeographyClient geographyClient;

    @Inject
    public LocationValidator(GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
    }

    public void validateLocation(String unlocCode, String fieldName, List<String> errorMessages) {
        if (StringUtils.isNotBlank(unlocCode)) {
            Geography location = geographyClient.getLocationByUncode(unlocCode);
            if (location == null || location.getLocationId() == 0) {
                errorMessages.add(String.format(INVALID_VALUE, fieldName, unlocCode));
            }
        } else {
            errorMessages.add(String.format(IS_REQUIRED, fieldName));
        }
    }
}
