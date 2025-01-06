package com.inttra.mercury.booking.util;

import jakarta.validation.ClockProvider;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.metadata.ConstraintDescriptor;
import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;
import org.hibernate.validator.internal.engine.path.PathImpl;
import org.hibernate.validator.messageinterpolation.ExpressionLanguageFeatureLevel;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DoubleLengthValidatorTest {

    DoubleLengthValidator.Validator validator;
    DoubleLengthValidator doubleLengthValidator;
    ConstraintValidatorContext context;
    @BeforeEach
    public void setUp() {
        doubleLengthValidator = mock(DoubleLengthValidator.class);
        validator = new DoubleLengthValidator.Validator();
        when(doubleLengthValidator.message()).thenReturn("testMessage");
        context = new ConstraintValidatorContextImpl(mock(ClockProvider.class), mock(PathImpl.class), mock(ConstraintDescriptor.class), mock(Object.class), mock(ExpressionLanguageFeatureLevel.class)
                , mock(ExpressionLanguageFeatureLevel.class));
    }

    @Test
    public void testDoubleLengthGreater() {

        when(doubleLengthValidator.max()).thenReturn(5);

        validator.initialize(doubleLengthValidator);

        boolean result = validator.isValid(Double.parseDouble("12345678"),context);

        Assertions.assertFalse(result);

    }


    @Test
    public void testDoubleLengthLesser() {

        when(doubleLengthValidator.max()).thenReturn(15);

        validator.initialize(doubleLengthValidator);

        boolean result = validator.isValid(Double.parseDouble("12345678"),context);

        Assertions.assertTrue(result);

    }


}
