package com.inttra.mercury.visibility.common.model.constraints;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Collection;

@Slf4j
public class StringCollectionPatternValidator implements ConstraintValidator<StringCollectionPattern, Object> {
    int max;
    String message;

    @Override
    public void initialize(final StringCollectionPattern stringListPattern) {
        this.max = stringListPattern.max();
        this.message = stringListPattern.message();
    }

    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext ctx) {
        if (obj != null) {
            log.debug("object type is {} with value of {}", obj.getClass(), obj );
            Collection<String> items = (Collection<String>) obj;
            String error = items.stream()
                    .filter(item -> {
                            if (StringUtils.isNotBlank(item) && item.length() > max) {
                                ((ConstraintValidatorContextImpl)ctx).addExpressionVariable("invalidValue", item);
                                return true;
                            }
                            return false;
                        })
                        .findFirst()
                        .orElse(null);
            return (error == null);
        }
        return true;
    }
}

