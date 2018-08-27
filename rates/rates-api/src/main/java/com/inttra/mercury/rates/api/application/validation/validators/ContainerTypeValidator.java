package com.inttra.mercury.rates.api.application.validation.validators;

import com.inttra.mercury.rates.api.application.validation.Result;
import com.inttra.mercury.rates.api.application.validation.Validator;
import com.inttra.mercury.rates.api.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.api.infrastructure.external.ContainerType;

import javax.inject.Inject;
import java.util.Optional;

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

        Optional<ContainerType> containerType = containerTypeClient.getContainerType(value);


        return containerType.map(Result::success).
                orElse(Result.failure("Cannot resolve container type: " + value));
    }
}
