package com.inttra.mercury.booking.validation;

import java.util.List;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ValidationPlanFactoryTest {

    @Test
    public void testJsr303RuleIsAlwaysPresent() throws Exception {

        CarrierValidations carrierValidations = Mockito.mock(CarrierValidations.class);
        BookerValidations bookerValidations = Mockito.mock(BookerValidations.class);
        PartyValidations partyValidations = Mockito.mock(PartyValidations.class);
        HeaderLocationValidations headerLocationValidations = Mockito.mock(HeaderLocationValidations.class);

        ValidationPlanFactory factory =
            new ValidationPlanFactory(carrierValidations, bookerValidations, partyValidations, headerLocationValidations);

        TestJsr303Rule input = new TestJsr303Rule();
        ValidationContext context = Mockito.mock(ValidationContext.class);

        // create a validation plan for an object that will fail on a JSR-303 validation
        // to verify that it is always added by the factory as the first rule

        ValidationPlan vp = factory.newValidationPlan(input, context);

        List<ValidationRule> rules = vp.getRules();

        Assert.assertNotNull(rules);
        Assert.assertEquals(rules.size(), 9);

        List<ValidationError> errors = vp.apply(input, context);

        Assert.assertNotNull(errors);
        Assert.assertTrue(errors.size() > 0);
        Assert.assertEquals(errors.get(0).getMessage(), "fail may not be null");
        Assert.assertEquals(errors.get(0).getKey(), "javax.validation.constraints.NotNull.message");
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static final class TestJsr303Rule extends TestContract {
        @NotNull private String fail;
    }
}
