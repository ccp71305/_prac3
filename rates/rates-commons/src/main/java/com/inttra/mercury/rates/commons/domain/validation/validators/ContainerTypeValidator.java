package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerType;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerTypeNotFoundException;

import javax.inject.Inject;

import static org.apache.commons.lang3.StringUtils.isEmpty;

public class ContainerTypeValidator implements Validator<String, ContainerType> {
    private final ContainerTypeClient containerTypeClient;

    @Inject
    public ContainerTypeValidator(ContainerTypeClient containerTypeClient) {
        this.containerTypeClient = containerTypeClient;
    }

    @Override
    public Result<ContainerType> validate(String value) {
        if (isEmpty(value)) {
            return Result.failure("Container type cannot be blank");
        }

        try {
            ContainerType containerType = containerTypeClient.getContainerType(value);
            return Result.success(containerType);
        } catch (ContainerTypeNotFoundException e) {
            return Result.failure("Cannot resolve container type: " + value);
        }
    }
}
