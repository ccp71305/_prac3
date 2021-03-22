package com.inttra.mercury.vas.validators;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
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
    private static final String CONTAINER_TYPE_IS_INVALID_OR_MISSING = "Container Type '%s' is invalid or missing";
    static final String CONTAINER_QUANTITY_IS_REQUIRED = "Container quantity is required";
    private static final String INVALID_CONTAINER_QUANTITY = "Invalid Container quantity %s";
    private static final String IS_REQUIRED = "%s is required";
    private static final String INVALID_VALUE = "%s has an invalid value %s";
    private static final String DATE_VALUE_IS_INVALID = "Date value '%s' is invalid due to - %s";
    private static final String CONTAINER_IS_REQUIRED = "Minimum of One Container is required";
    private final GeographyClient geographyClient;
    private final ContainerTypeClient containerTypeClient;

    @Inject
    public InttraValueAddedServiceRequestValidatorForHapaglloyd(GeographyClient geographyClient,
                                                                ContainerTypeClient containerTypeClient) {
        this.geographyClient = geographyClient;
        this.containerTypeClient = containerTypeClient;
    }

    @Override
    public void validate(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor) throws WebApplicationException {
        if (inttraValueAddedServiceRequest == null) {
            throw new WebApplicationException("INTTRA VAS Request cannot be null", Response.Status.BAD_REQUEST);
        }

        List<String> errorMessages = new ArrayList<>();
        validateLocation(inttraValueAddedServiceRequest.getPlaceOfReceipt(), PLACE_OF_RECEIPT, errorMessages);
        validateLocation(inttraValueAddedServiceRequest.getPlaceOfDelivery(), PLACE_OF_DELIVERY, errorMessages);
        validateDate(inttraValueAddedServiceRequest.getDepartureDate(), errorMessages);
        validateDate(inttraValueAddedServiceRequest.getLatestDeliveryDate(), errorMessages);
        validateMandatoryRoutingFields(inttraValueAddedServiceRequest, errorMessages);
        validateContainers(inttraValueAddedServiceRequest, errorMessages);

        String errorMessage = errorMessages.stream().filter(Objects::nonNull).collect(Collectors.joining(", "));
        if (errorMessage.length() > 0) {
            throw new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        }
        log.debug("Validate Complete");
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

    void validateLocation(String unlocCode, String fieldName, List<String> errorMessages) {
        if (StringUtils.isNotBlank(unlocCode)) {
            Geography location = geographyClient.getLocationByUncode(unlocCode);
            if (location == null || location.getLocationId() == 0) {
                errorMessages.add(String.format(INVALID_VALUE, fieldName, unlocCode));
            }
        } else {
            errorMessages.add(String.format(IS_REQUIRED, fieldName));
        }
    }

    void validateMandatoryRoutingFields(ValueAddedServiceRequest inttraValueAddedServiceRequest, List<String> errorMessages) {
        if (StringUtils.isBlank(inttraValueAddedServiceRequest.getDepartureDate())
                && StringUtils.isBlank(inttraValueAddedServiceRequest.getLatestDeliveryDate())
                && StringUtils.isBlank(inttraValueAddedServiceRequest.getVoyageNumber())) {
            errorMessages.add(ONE_OF_EARLIEST_DEPARTURE_DATE_LATEST_DELIVERY_DATE_AND_VOYAGE_NUMBER_IS_REQUIRED);
        }
    }

    private void validateContainers(ValueAddedServiceRequest inttraValueAddedServiceRequest, List<String> errorMessages) {
        List<Container> containers = inttraValueAddedServiceRequest.getContainers();

        if (containers == null || containers.size() == 0) {
            errorMessages.add(CONTAINER_IS_REQUIRED);
        } else {
            inttraValueAddedServiceRequest.getContainers()
                    .stream()
                    .filter(Objects::nonNull)
                    .forEach(container -> validateContainer(container, errorMessages));
        }

    }

    private void validateContainer(Container container, List<String> errorMessages) {
        validateContainerType(container, errorMessages);
        validateContainerQuantity(container.getQuantity(), errorMessages);
    }

    void validateContainerType(Container container, List<String> errorMessages) {

        if (StringUtils.isBlank(container.getIsoCode()) ) {
            errorMessages.add(String.format(CONTAINER_TYPE_IS_INVALID_OR_MISSING, container.getIsoCode()));
        } else {
            ContainerType containerType = containerTypeClient.getContainerType(container.getIsoCode());
            if (containerType == null) {
                errorMessages.add(String.format(CONTAINER_TYPE_IS_INVALID_OR_MISSING, container.getIsoCode()));
            } else {
                container.setIsoCode(containerType.getGroupCode());
            }
        }
    }

    void validateContainerQuantity(Integer quantity, List<String> errorMessages) {
        if (quantity == null) {
            errorMessages.add(CONTAINER_QUANTITY_IS_REQUIRED);
        } else if (quantity <= 0) {
            errorMessages.add(String.format(INVALID_CONTAINER_QUANTITY, quantity.toString()));
        }
    }
}
