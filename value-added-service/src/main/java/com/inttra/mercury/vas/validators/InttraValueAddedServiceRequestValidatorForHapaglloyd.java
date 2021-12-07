package com.inttra.mercury.vas.validators;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import com.inttra.mercury.vas.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class InttraValueAddedServiceRequestValidatorForHapaglloyd implements InttraValueAddedServiceRequestValidation {

    private final static DateTimeFormatter DEPARTURE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String PLACE_OF_RECEIPT = "Place Of Receipt";
    static final String PLACE_OF_DELIVERY = "Place Of Delivery";
    static final String ONE_OF_EARLIEST_DEPARTURE_DATE_LATEST_DELIVERY_DATE_AND_VOYAGE_NUMBER_IS_REQUIRED = "One of EarliestDepartureDate, latestDeliveryDate and voyageNumber is required";
    private static final String DATE_VALUE_IS_INVALID = "Date value '%s' is invalid due to - %s";
    private final LocationValidator locationValidator;
    private final ContainerValidator containerValidator;

    @Inject
    public InttraValueAddedServiceRequestValidatorForHapaglloyd(LocationValidator locationValidator,
                                                                ContainerValidator containerValidator) {
       this.locationValidator = locationValidator;
       this.containerValidator = containerValidator;
    }

    @Override
    public void validate(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor) throws WebApplicationException {
        if (inttraValueAddedServiceRequest == null) {
            throw new WebApplicationException("INTTRA VAS Request cannot be null", Response.Status.BAD_REQUEST);
        }

        List<String> errorMessages = new ArrayList<>();
        validateLocation(inttraValueAddedServiceRequest.getPlaceOfReceipt(), PLACE_OF_RECEIPT,
                errorMessages);
        validateLocation(inttraValueAddedServiceRequest.getPlaceOfDelivery(), PLACE_OF_DELIVERY,
                errorMessages);
        validateDate(inttraValueAddedServiceRequest.getDepartureDate(), errorMessages);
        validateDate(inttraValueAddedServiceRequest.getLatestDeliveryDate(), errorMessages);
        validateMandatoryRoutingFields(inttraValueAddedServiceRequest, errorMessages);
        validateContainers(inttraValueAddedServiceRequest, errorMessages);

        String errorMessage = errorMessages.stream().filter(Objects::nonNull).collect(Collectors.joining(", "));
        if (errorMessage.length() > 0) {
            throw new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        }
    }

    void validateDate(String date, List<String> errorMessages) {
        if (StringUtils.isNotBlank(date)) {
            try {
                LocalDate.parse(date, DEPARTURE_DATE_FORMAT);
            } catch (DateTimeParseException e) {
                errorMessages.add(String.format(DATE_VALUE_IS_INVALID, date, e.getMessage()));
            }
        }
    }

    void validateMandatoryRoutingFields(ValueAddedServiceRequest inttraValueAddedServiceRequest, List<String> errorMessages) {
        if (StringUtils.isBlank(inttraValueAddedServiceRequest.getDepartureDate())
                && StringUtils.isBlank(inttraValueAddedServiceRequest.getLatestDeliveryDate())
                && StringUtils.isBlank(inttraValueAddedServiceRequest.getVoyageNumber())) {
            errorMessages.add(ONE_OF_EARLIEST_DEPARTURE_DATE_LATEST_DELIVERY_DATE_AND_VOYAGE_NUMBER_IS_REQUIRED);
        }
    }

     void validateContainers(ValueAddedServiceRequest inttraValueAddedServiceRequest, List<String> errorMessages) {
        if (null != inttraValueAddedServiceRequest) {
            containerValidator.validateContainers(inttraValueAddedServiceRequest.getContainers(), errorMessages);
        }
        else {
            errorMessages.add("Invalid Request Structure");
        }
    }

    void validateLocation(String unlocCode, String fieldName, List<String> errorMessages) {
        locationValidator.validateLocation(unlocCode, fieldName,
                errorMessages);
    }
}
