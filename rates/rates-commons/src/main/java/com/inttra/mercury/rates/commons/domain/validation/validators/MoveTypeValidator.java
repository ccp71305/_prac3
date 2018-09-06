package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
@Singleton
public class MoveTypeValidator implements Validator<String, MoveType> {
    @Override
    public Result<MoveType> validate(String moveType) {
        if (isBlank(moveType)) {
            return Result.failure("Move type cannot be empty");
        }

        try {
            MoveType moveTypeEnum = MoveType.valueOf(moveType);
            return Result.success(moveTypeEnum);
        } catch (IllegalArgumentException e) {
            log.error("Cannot parse move type", e);
            return Result.failure("Invalid move type " + moveType
                    + ". Possible values: " + Arrays.toString(MoveType.values()));
        }
    }
}
