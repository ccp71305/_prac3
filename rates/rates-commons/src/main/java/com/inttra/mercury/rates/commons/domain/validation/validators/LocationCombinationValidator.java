package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;

import java.util.Collections;
import java.util.Objects;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

@Singleton
public class LocationCombinationValidator implements Validator<CanonicalRate, Void> {
    private static final String FAILURE_MESSAGE = "Origin & Port of Load cannot be the same as Destination & Port of Discharge";

    @Override
    public Result<Void> validate(CanonicalRate value) {
        boolean isDisjoint = Collections.disjoint(
                Stream.of(value.getOrigin(), value.getPortOfLoad()).filter(Objects::nonNull).collect(toList()),
                Stream.of(value.getPortOfDischarge(), value.getDestination()).filter(Objects::nonNull).collect(toList())
        );
        return isDisjoint ? Result.success() : Result.failure(FAILURE_MESSAGE);
    }
}
