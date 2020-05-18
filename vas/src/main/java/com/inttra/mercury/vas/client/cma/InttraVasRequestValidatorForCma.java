package com.inttra.mercury.vas.client.cma;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.vas.client.InttraVasRequestValidation;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.VasRequest;
import com.inttra.mercury.vas.model.inttra.constants.Haulage;
import com.inttra.mercury.vas.model.inttra.constants.Locale;
import com.inttra.mercury.vas.model.inttra.constants.MovementType;
import com.inttra.mercury.vas.model.inttra.constants.VolumeUom;
import com.inttra.mercury.vas.model.inttra.constants.WeightUom;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import com.inttra.mercury.vas.networkservices.hscode.HSCodeClient;
import com.inttra.mercury.vas.networkservices.participant.NetworkParticipantClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Validate INTTRA VAS Request
 */
@Slf4j
@Singleton
public class InttraVasRequestValidatorForCma implements InttraVasRequestValidation {
    private final static DateTimeFormatter DEPARTURE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final NetworkParticipantClient networkParticipantClient;
    private final GeographyClient geographyClient;
    private final ContainerTypeClient containerTypeClient;
    private final HSCodeClient hsCodeClient;

    @Inject
    public InttraVasRequestValidatorForCma(NetworkParticipantClient networkParticipantClient,
                                           GeographyClient geographyClient,
                                           ContainerTypeClient containerTypeClient,
                                           HSCodeClient hsCodeClient) {
        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
        this.containerTypeClient = containerTypeClient;
        this.hsCodeClient = hsCodeClient;
    }

    /**
     * Ensure each field passes the defined validations
     * Validates all fields. Exception will include all failed validations
     * @param inttraVasRequest INTTRA's Value Added Service Request
     * @param actor INTTRA entity submitting request
     * @throws WebApplicationException When any validation fails
     */
    public void validate(VasRequest inttraVasRequest, InttraPrincipal actor)  throws WebApplicationException {
        if (inttraVasRequest == null) {
            throw new WebApplicationException("INTTRA VAS Request cannot be null", Response.Status.BAD_REQUEST);
        }
        setLocale(inttraVasRequest, actor);

        List<String> errorMessages = new ArrayList<>();
        errorMessages.add(validateScac(inttraVasRequest));
        errorMessages.add(validatePlaceOfReceipt(inttraVasRequest));
        errorMessages.add(validatePortOfLoad(inttraVasRequest));
        errorMessages.add(validatePortOfDischarge(inttraVasRequest));
        errorMessages.add(validatePlaceOfDelivery(inttraVasRequest));
        errorMessages.add(validateMovementType(inttraVasRequest));
        errorMessages.add(validateHaulage(inttraVasRequest));
        errorMessages.add(validateDepartureDate(inttraVasRequest));
        errorMessages.addAll(validateAndSetContainers(inttraVasRequest));
        String errorMessage = errorMessages.stream().filter(Objects::nonNull).collect(Collectors.joining("\n"));
        if (errorMessage.length() > 0) {
            throw new WebApplicationException(errorMessage, Response.Status.BAD_REQUEST);
        }
    }

    private String validateScac(VasRequest vasRequest) {
        if (Strings.isNullOrEmpty(vasRequest.getScacCode())) {
            return "SCAC was not provided";
        } else if (!networkParticipantClient.isScacCodeValid(vasRequest.getScacCode())) {
            return String.format("SCAC value '%s' is invalid", vasRequest.getScacCode());
        }
        return null;
    }

    private String validatePlaceOfReceipt(VasRequest vasRequest) {
        return validateLocation(vasRequest.getPlaceOfReceipt(), "Place Of Receipt");
    }

    private String validatePortOfLoad(VasRequest vasRequest) {
        return validateLocation(vasRequest.getPortOfLoad(), "Port Of Load");
    }

    private String validatePortOfDischarge(VasRequest vasRequest) {
        return validateLocation(vasRequest.getPortOfDischarge(), "Port Of Discharge");
    }

    private String validatePlaceOfDelivery(VasRequest vasRequest) {
        return validateLocation(vasRequest.getPlaceOfDelivery(), "Place Of Delivery");
    }

    private String validateLocation(String unlocCode, String fieldName) {
        return (!Strings.isNullOrEmpty(unlocCode) &&
                geographyClient.getLocationByUncode(unlocCode) == null)
                ? String.format("%s has an invalid value '%s'", fieldName, unlocCode)
                : null;
    }

    //TODO: Assume booking can send enum values. May need to change if ID values are sent instead
    private String validateMovementType(VasRequest vasRequest) {
        return (vasRequest.getMovementType() != null &&
                !EnumUtils.isValidEnum(MovementType.class, vasRequest.getMovementType()))
                ? String.format("Movement Type value '%s' is invalid", vasRequest.getMovementType())
                : null;
    }

    //TODO: Assume booking can send enum values. May need to change if ID values are sent instead
    private String validateHaulage(VasRequest vasRequest) {
        return (vasRequest.getHaulage() != null &&
                !EnumUtils.isValidEnum(Haulage.class, vasRequest.getHaulage()))
                ? String.format("Haulage value '%s' is invalid", vasRequest.getHaulage())
                : null;
    }

    private String validateDepartureDate(VasRequest vasRequest) {
        if (vasRequest.getDepartureDate() == null) {
            return "Departure Date is required";
        } else {
            try {
                LocalDate.parse(vasRequest.getDepartureDate(), DEPARTURE_DATE_FORMAT);
            } catch (DateTimeParseException e) {
                return String.format("Departure Date value '%s' is invalid due to - %s", vasRequest.getDepartureDate(), e.getMessage());
            }
        }
        return null;
    }

    private void setLocale(VasRequest vasRequest, InttraPrincipal actor) {
        Locale locale = null;
        if (actor instanceof User) {
            locale = Locale.getByValue(((User) actor).getPreferredLanguage());
        }
        if (locale == null) {
            locale = Locale.EN;
        }
        vasRequest.setLocale(locale.name());
    }

    private List<String> validateAndSetContainers(VasRequest vasRequest) {
        List<Container> inttraRequestVasContainers = removeNullContainers(vasRequest.getContainers());
        vasRequest.setContainers(inttraRequestVasContainers);
        if ( inttraRequestVasContainers == null || inttraRequestVasContainers.isEmpty()) {
            return List.of("At least one container is required");
        }
        List<String> containerErrorMessages = new ArrayList<>();
        for (int i = 0; i < inttraRequestVasContainers.size(); i++) {
            containerErrorMessages.add(createContainerErrorMessage(i, validateContainerType(inttraRequestVasContainers.get(i))));
            containerErrorMessages.add(createContainerErrorMessage(i, validateContainerQuantity(inttraRequestVasContainers.get(i))));
            containerErrorMessages.add(createContainerErrorMessage(i, validateContainerHsCode(inttraRequestVasContainers.get(i))));
            containerErrorMessages.add(createContainerErrorMessage(i, validateContainerTotalNetWeight(inttraRequestVasContainers.get(i))));
            containerErrorMessages.add(createContainerErrorMessage(i, validateContainerTotalNetWeightUom(inttraRequestVasContainers.get(i))));
            containerErrorMessages.add(createContainerErrorMessage(i, validateContainerTotalVolume(inttraRequestVasContainers.get(i))));
            containerErrorMessages.add(createContainerErrorMessage(i, validateContainerTotalVolumeUom(inttraRequestVasContainers.get(i))));
        }
        return containerErrorMessages;
    }

    private List<Container> removeNullContainers(List<Container> inttraRequestVasContainers) {
        return (inttraRequestVasContainers == null)
                ? null
                : inttraRequestVasContainers.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    private String createContainerErrorMessage(int index, String containerErrorMessage) {
        return (containerErrorMessage != null)
                ? String.format("Container %d: %s", index+1, containerErrorMessage)
                : null;
    }

    private String validateContainerType(Container vasRequestedContainer) {
        if (Strings.isNullOrEmpty(vasRequestedContainer.getIsoCode())) {
            return "Missing ISO Container Code";
        } else if (containerTypeClient.getContainerType(vasRequestedContainer.getIsoCode()) == null) {
            return String.format("Has invalid Container Type '%s'", vasRequestedContainer.getIsoCode());
        }
        return null;
    }

    private String validateContainerQuantity(Container vasRequestedContainer) {
        Integer qty = vasRequestedContainer.getQuantity();
        if (qty == null) {
            return "A quantity is required";
        } else if (qty <= 0) {
            return String.format("Has invalid quantity '%s'", qty.toString());
        }
        return null;
    }

    private String validateContainerHsCode(Container vasRequestedContainer) {
        return (vasRequestedContainer.getHsCode() != null &&
                hsCodeClient.getHSCode(vasRequestedContainer.getHsCode()) == null)
                ? String.format("Has invalid HS Code '%s'", vasRequestedContainer.getHsCode())
                : null;
   }

    private String validateContainerTotalNetWeight(Container vasRequestedContainer) {
        return (vasRequestedContainer.getTotalNetWeight() != null
                && vasRequestedContainer.getTotalNetWeight() <= 0)
                ? String.format("Has an invalid Total Net Weight '%s'", vasRequestedContainer.getTotalNetWeight())
                : null;
    }

    private String validateContainerTotalNetWeightUom(Container vasRequestedContainer) {
        return (vasRequestedContainer.getTotalNetWeight() != null
                && !EnumUtils.isValidEnum(WeightUom.class, vasRequestedContainer.getTotalNetWeightUom()))
                ? String.format("Has invalid Total Net Weight UOM '%s'", vasRequestedContainer.getTotalNetWeightUom())
                : null;
    }

    private String validateContainerTotalVolume(Container vasRequestedContainer) {
        return (vasRequestedContainer.getTotalVolume() != null
                && vasRequestedContainer.getTotalVolume() <= 0)
                ? String.format("Has an invalid Total Volume '%s'", vasRequestedContainer.getTotalVolume())
                : null;
    }

    private String validateContainerTotalVolumeUom(Container vasRequestedContainer) {
        return (vasRequestedContainer.getTotalVolume() != null
                && !EnumUtils.isValidEnum(VolumeUom.class, vasRequestedContainer.getTotalVolumeUom()))
                ? String.format("Has invalid Total Volume UOM '%s'", vasRequestedContainer.getTotalVolumeUom())
                : null;
    }
}

