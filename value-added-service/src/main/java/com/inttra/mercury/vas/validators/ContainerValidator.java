package com.inttra.mercury.vas.validators;

import com.google.inject.Inject;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

public class ContainerValidator {

    public static final String CONTAINER_TYPE_IS_INVALID_OR_MISSING = "Container Type '%s' is invalid or missing";
    public static final String CONTAINER_QUANTITY_IS_REQUIRED = "Container quantity is required";
    public static final String INVALID_CONTAINER_QUANTITY = "Invalid Container quantity %s";
    public static final String CONTAINER_IS_REQUIRED = "Minimum of One Container is required";
    private final ContainerTypeClient containerTypeClient;

    @Inject
    public ContainerValidator(ContainerTypeClient containerTypeClient) {
        this.containerTypeClient = containerTypeClient;
    }

    public void validateContainers(List<Container> containers, List<String> errorMessages) {
        if (containers == null || containers.size() == 0) {
            errorMessages.add(CONTAINER_IS_REQUIRED);
        } else {
            containers.stream()
                    .filter(Objects::nonNull)
                    .forEach(container -> validateContainer(container, errorMessages));
        }
    }

    public void validateContainer(Container container, List<String> errorMessages) {
        validateContainerType(container.getIsoCode(), errorMessages);
        validateContainerQuantity(container.getQuantity(), errorMessages);
    }

    private void validateContainerType(String isoCode, List<String> errorMessages) {
        if (StringUtils.isBlank(isoCode) || containerTypeClient.getContainerType(isoCode) == null) {
            errorMessages.add(String.format(CONTAINER_TYPE_IS_INVALID_OR_MISSING, isoCode));
        }
    }

    private void validateContainerQuantity(Integer quantity, List<String> errorMessages) {
        if (quantity == null) {
            errorMessages.add(CONTAINER_QUANTITY_IS_REQUIRED);
        } else if (quantity <= 0) {
            errorMessages.add(String.format(INVALID_CONTAINER_QUANTITY, quantity));
        }
    }
}
