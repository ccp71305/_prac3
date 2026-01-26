package com.inttra.mercury.utils;

import java.util.Set;

import org.apache.poi.ss.formula.functions.T;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

/*
    * Base class for network model objects providing common functionality.
 */
public class NetworkObject<T> {

    /**
     * Validates this object using Jakarta Bean Validation.
     * @return Set of constraint violations, if any.
     */
    public Set<ConstraintViolation<T>> validate() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
         return validator.validate((T) this);
    }

}
