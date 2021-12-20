package com.inttra.mercury.vas.validators;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.constants.MovementType;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Validates INTTRA Routing Request to HapagLloyd
 */
@Singleton
@Slf4j
public class InttraRoutingRequestValidatorHapagLloyd implements InttraRoutingRequestValidation {

    public static final String ORIGIN = "Origin";
    public static final String DESTINATION = "Destination";
    public static final String EARLIEST_DEPARTURE = "Earliest Departure";
    public static final String LATEST_ARRIVAL = "Latest Arrival";
    public static final String EXPORT_HAULAGE = "Export Haulage";
    public static final String IMPORT_HAULAGE = "Import Haulage";
    public static final String DELIMITER_COMMA = ", ";
    public static final String INVALID_TIME_RANGE = "Invalid Time Range";
    public static final String SCAC_CODE_CANNOT_BE_EMPTY_OR_NULL = "SCAC Code cannot be empty or Null";
    public static final String INVALID_SCAC_CODE_LENGTH = "Invalid SCAC Code length";
    public static final String INVALID_SCAC_CODE = "Invalid SCAC Code";
    public static final String DIRECT_ROUTES_IS_REQUIRED = "DirectRoutes is Required";
    public static final String HAZARDOUS_CARGO_INFORMATION_IS_REQUIRED = "Hazardous Cargo information is Required";
    public static final String OUT_OF_GAUGE_INFORMATION_IS_REQUIRED = "Out of Gauge information is Required";
    public static final String REEFER_INFORMATION_IS_REQUIRED = "Reefer information is Required";
    public static final String CONTRACT_PARTY_IDENTIFICATOR_IS_REQUIRED = "Contract Party Identificator is Required";
    public static final String CONTRACT_PARTY_IDENTIFICATOR_NAME_IS_REQUIRED = "Contract Party Identificator Name is " +
            "Required";
    public static final String CONTRACT_PARTY_IDENTIFICATOR_SUPPLEMENT_IS_REQUIRED = "Contract Party Identificator " +
            "Supplement is Required";
    public static final String INVALID_PARTY_IDENTIFICATOR = "Invalid Party Identificator";

    private final ContainerValidator containerValidator;
    private final LocationValidator locationValidator;
    private final DateValidator dateValidator;

    @Inject
    public InttraRoutingRequestValidatorHapagLloyd(ContainerValidator containerValidator,
                                                   LocationValidator locationValidator, DateValidator dateValidator) {
        this.containerValidator = containerValidator;
        this.locationValidator = locationValidator;
        this.dateValidator = dateValidator;
    }

    @Override
    public void validate(RoutingsRequest request, InttraPrincipal actor) throws WebApplicationException {
        if (null != request) {

            List<String> validationErrors = new ArrayList<>();
            validateRoutingsRequest(request, validationErrors);
            String errorMessage = validationErrors.stream().filter(Objects::nonNull).collect(Collectors.joining(DELIMITER_COMMA));
            if (errorMessage.length() > 0) {
                log.error("Input is invalid :" + errorMessage);
                throw new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
            }
        } else {
            throw new WebApplicationException("Invalid Routing Request, request cannot be null");
        }
    }

    void validateRoutingsRequest(RoutingsRequest request, List<String> validationErrors) {

        validateScacCode(request.getScacCode(), validationErrors);
        validatePartyIdentificator(request.getContractPartyIdentificator(), validationErrors);
        locationValidator.validateLocation(request.getOrigin(), ORIGIN, validationErrors);
        locationValidator.validateLocation(request.getDestination(), DESTINATION, validationErrors);
        dateValidator.validateDate(request.getEarliestDeparture(), EARLIEST_DEPARTURE, validationErrors);
        dateValidator.validateDate(request.getLatestArrival(), LATEST_ARRIVAL, validationErrors);
        validateTimeRange(request.getTimeRange(), validationErrors);
        validateHaulage(request.getExportHaulage(), EXPORT_HAULAGE, validationErrors);
        validateHaulage(request.getImportHaulage(), IMPORT_HAULAGE, validationErrors);
        validateDirectRoutes(request.getOnlyDirectRoutes(), validationErrors);
        validateIsHazardous(request.getIsHazardous(), validationErrors);
        validateReefer(request.getIsReefer(), validationErrors);
        validateIsOutOfGauge(request.getIsOutOfGauge(), validationErrors);
        containerValidator.validateContainers(request.getContainerDetails(), validationErrors);
    }

    private void validateHaulage(MovementType haulage, String fieldName, List<String> validationErrors) {
        if (haulage == null) {
            validationErrors.add(fieldName + " is Required");
        }
    }

    private void validateDirectRoutes(Boolean isDirectRoute, List<String> validationErrors) {
        if (isDirectRoute == null) {
            validationErrors.add(DIRECT_ROUTES_IS_REQUIRED);
        }
    }

    private void validateIsHazardous(Boolean isHazardous, List<String> validationErrors) {
        if (isHazardous == null) {
            validationErrors.add(HAZARDOUS_CARGO_INFORMATION_IS_REQUIRED);
        }
    }

    private void validateReefer(Boolean isReefer, List<String> validationErrors) {
        if (isReefer == null) {
            validationErrors.add(REEFER_INFORMATION_IS_REQUIRED);
        }
    }

    private void validateIsOutOfGauge(Boolean isOutOfGauge, List<String> validationErrors) {
        if (isOutOfGauge == null) {
            validationErrors.add(OUT_OF_GAUGE_INFORMATION_IS_REQUIRED);
        }
    }

    private void validateTimeRange(Integer timeRange, List<String> validationErrors) {
        if (timeRange != null && timeRange.intValue() <= 0) {
            validationErrors.add(INVALID_TIME_RANGE);
        }
    }

    private void validatePartyIdentificator(String identificator, List<String> validationErrors) {
        if (null == identificator || identificator.trim().length() == 0) {
            validationErrors.add(CONTRACT_PARTY_IDENTIFICATOR_IS_REQUIRED);
        } else {
            String[] tokens = identificator.split("-");
            if (tokens.length == 2) {
                if (null == tokens[0] || (null != tokens[0] && StringUtils.isEmpty(tokens[0].trim()))) {
                    validationErrors.add(CONTRACT_PARTY_IDENTIFICATOR_NAME_IS_REQUIRED);
                }

                if (null == tokens[1] || (null != tokens[1] && StringUtils.isEmpty(tokens[1].trim()))) {
                    validationErrors.add(CONTRACT_PARTY_IDENTIFICATOR_SUPPLEMENT_IS_REQUIRED);
                }
            } else {
                validationErrors.add(INVALID_PARTY_IDENTIFICATOR);
            }
        }
    }

    private void validateScacCode(String scacCode, List<String> validationErrors) {
        if (StringUtils.isEmpty(scacCode)) {
            validationErrors.add(SCAC_CODE_CANNOT_BE_EMPTY_OR_NULL);
        } else if (scacCode.trim().length() != SCAC_CODE_LENGTH) {
            validationErrors.add(INVALID_SCAC_CODE_LENGTH);
        } else if (StringUtils.containsWhitespace(scacCode.trim())) {
            validationErrors.add(INVALID_SCAC_CODE);
        }
    }
}
