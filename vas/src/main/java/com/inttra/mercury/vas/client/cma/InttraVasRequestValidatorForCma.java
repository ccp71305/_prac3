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
        StringBuilder sb = new StringBuilder();
        validateScac(inttraVasRequest, sb);
        validatePlaceOfReceipt(inttraVasRequest, sb);
        validatePortOfLoad(inttraVasRequest, sb);
        validatePortOfDischarge(inttraVasRequest, sb);
        validatePlaceOfDelivery(inttraVasRequest, sb);
        validateMovementType(inttraVasRequest, sb);
        validateHaulage(inttraVasRequest, sb);
        validateDepartureDate(inttraVasRequest, sb);
        setLocale(inttraVasRequest, actor);
        validateAndSetContainers(inttraVasRequest, sb);
        if (sb.length() > 0) {
            throw new WebApplicationException(sb.substring(0, sb.length() - 1), Response.Status.BAD_REQUEST);
        }
    }

    private void validateScac(VasRequest vasRequest, StringBuilder sb) {
        if (Strings.isNullOrEmpty(vasRequest.getScacCode())) {
            sb.append(writeLine("SCAC was not provided"));
        } else if (!networkParticipantClient.isScacCodeValid(vasRequest.getScacCode())) {
            sb.append(writeLine(String.format("SCAC value '%s' is invalid", vasRequest.getScacCode())));
        }
    }

    private void validatePlaceOfReceipt(VasRequest vasRequest, StringBuilder sb) {
        validateLocation(vasRequest.getPlaceOfReceipt(), sb, "Place Of Receipt");
    }

    private void validatePortOfLoad(VasRequest vasRequest, StringBuilder sb) {
        validateLocation(vasRequest.getPortOfLoad(), sb, "Port Of Load");
    }

    private void validatePortOfDischarge(VasRequest vasRequest, StringBuilder sb) {
        validateLocation(vasRequest.getPortOfDischarge(), sb,  "Port Of Discharge");
    }

    private void validatePlaceOfDelivery(VasRequest vasRequest, StringBuilder sb) {
        validateLocation(vasRequest.getPlaceOfDelivery(), sb, "Place Of Delivery");
    }

    private void validateLocation(String unlocCode, StringBuilder sb, String fieldName) {
        if (!Strings.isNullOrEmpty(unlocCode) &&
                geographyClient.getLocationByUncode(unlocCode) == null) {
            sb.append(writeLine(String.format("%s has an invalid value '%s'", fieldName, unlocCode)));
        }
    }

    //TODO: Assume booking can send enum values. May need to change if ID values are sent instead
    private void validateMovementType(VasRequest vasRequest, StringBuilder sb) {
        if (vasRequest.getMovementType() != null &&
                !EnumUtils.isValidEnum(MovementType.class, vasRequest.getMovementType())) {
            sb.append(writeLine(String.format("Movement Type value '%s' is invalid", vasRequest.getMovementType())));
        }
    }

    //TODO: Assume booking can send enum values. May need to change if ID values are sent instead
    private void validateHaulage(VasRequest vasRequest, StringBuilder sb) {
        if (vasRequest.getHaulage() != null &&
                !EnumUtils.isValidEnum(Haulage.class, vasRequest.getHaulage())) {
            sb.append(writeLine(String.format("Haulage value '%s' is invalid", vasRequest.getHaulage())));
        }
    }

    private void validateDepartureDate(VasRequest vasRequest, StringBuilder sb) {
        if (vasRequest.getDepartureDate() == null) {
            sb.append(writeLine("Departure Date is required"));
        } else {
            try {
                LocalDate.parse(vasRequest.getDepartureDate(), DEPARTURE_DATE_FORMAT);
            } catch (DateTimeParseException e) {
                sb.append(writeLine(String.format("Departure Date value '%s' is invalid due to - %s", vasRequest.getDepartureDate(), e.getMessage())));
            }
        }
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

    private void validateAndSetContainers(VasRequest vasRequest, StringBuilder sb) {
        List<Container> inttraRequestVasContainers = removeNullContainers(vasRequest.getContainers());
        vasRequest.setContainers(inttraRequestVasContainers);
        if ( inttraRequestVasContainers == null || inttraRequestVasContainers.isEmpty()) {
            sb.append(writeLine("At least one container is required"));
        } else {
            for (int i = 0; i < inttraRequestVasContainers.size(); i++) {
                validateContainerType(inttraRequestVasContainers.get(i), sb, i);
                validateQuantity(inttraRequestVasContainers.get(i), sb, i);
                validateHsCode(inttraRequestVasContainers.get(i), sb, i);
                validateWeight(inttraRequestVasContainers.get(i), sb, i);
                validateVolume(inttraRequestVasContainers.get(i), sb, i);
            }
        }
    }

    private List<Container> removeNullContainers(List<Container> inttraRequestVasContainers) {
        return (inttraRequestVasContainers == null)
                ? null
                : inttraRequestVasContainers.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    private void validateContainerType(Container vasRequestedContainer, StringBuilder sb, int index) {
        if (Strings.isNullOrEmpty(vasRequestedContainer.getIsoCode())) {
            sb.append(writeLine(String.format("Container %d: Missing ISO Container Code", index)));
        } else if (containerTypeClient.getContainerType(vasRequestedContainer.getIsoCode()) == null) {
            sb.append(writeLine(String.format("Container %d: Has invalid Container Type '%s'", index, vasRequestedContainer.getIsoCode())));
        }
    }

    private void validateQuantity(Container vasRequestedContainer, StringBuilder sb, int index) {
        Integer qty = vasRequestedContainer.getQuantity();
        if (qty == null) {
            sb.append(writeLine(String.format("Container %d: A quantity is required", index)));
        } else if (qty <= 0) {
            sb.append(writeLine(String.format("Container %d: Has invalid quantity '%s'", index, qty.toString())));
        }
    }

    private void validateHsCode(Container vasRequestedContainer, StringBuilder sb, int index) {
        if (vasRequestedContainer.getHsCode() != null &&
                hsCodeClient.getHSCode(vasRequestedContainer.getHsCode()) == null) {
            sb.append(writeLine(String.format("Container %d: Has invalid HS Code '%s'", index, vasRequestedContainer.getHsCode())));
        }
    }

    private void validateWeight(Container vasRequestedContainer, StringBuilder sb, int index) {
        if (vasRequestedContainer.getTotalNetWeight() != null) {
            if (vasRequestedContainer.getTotalNetWeight() <= 0) {
                sb.append(writeLine(String.format("Container %d: Has an invalid Weight '%s'", index, vasRequestedContainer.getTotalNetWeight())));
            }
            if (!EnumUtils.isValidEnum(WeightUom.class, vasRequestedContainer.getWeightUom())) {
                sb.append(writeLine(String.format("Container %d: Has invalid Weight UOM '%s'", index, vasRequestedContainer.getWeightUom())));
            }
        }
    }

    private void validateVolume(Container vasRequestedContainer, StringBuilder sb, int index) {
        if (vasRequestedContainer.getTotalVolume() != null) {
            if (vasRequestedContainer.getTotalVolume() <= 0) {
                sb.append(writeLine(String.format("Container %d: Has an invalid volume '%s'", index, vasRequestedContainer.getTotalVolume())));
            }
            if (!EnumUtils.isValidEnum(VolumeUom.class, vasRequestedContainer.getVolumeUom())) {
                sb.append(writeLine(String.format("Container %d: Has invalid Volume UOM '%s'", index, vasRequestedContainer.getVolumeUom())));
            }
        }
    }

}

