package com.inttra.mercury.booking.validation;

import java.util.List;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ValidationSupportTest {

    @Test
    public void testJsr303NotNull() throws Exception {

        ValidationContext validationContext = Mockito.mock(ValidationContext.class);

        ValidationRule rule = ValidationSupport::mustBeJsr303Valid;

        TestNotNull contract = new TestNotNull();

        List<ValidationError> errors = rule.apply(contract, validationContext);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getKey(), "javax.validation.constraints.NotNull.message");
        Assert.assertTrue(errors.get(0).getMessage().endsWith("may not be null"));
    }

    @Test
    public void testJsr303Size() throws Exception {

        ValidationContext validationContext = Mockito.mock(ValidationContext.class);

        ValidationRule rule = ValidationSupport::mustBeJsr303Valid;

        TestSize contractTooShort = new TestSize();
        contractTooShort.setSize("ab");

        List<ValidationError> errorsTooShort = rule.apply(contractTooShort, validationContext);

        Assert.assertNotNull(errorsTooShort);
        Assert.assertEquals(errorsTooShort.size(), 1);
        Assert.assertEquals(
            errorsTooShort.get(0).getKey(), "javax.validation.constraints.Size.message");
        Assert.assertTrue(errorsTooShort.get(0).getMessage().endsWith("between 5 and 10"));

        TestSize contractTooLong = new TestSize();
        contractTooLong.setSize("abcdefghijk");

        List<ValidationError> errorsTooLong = rule.apply(contractTooLong, validationContext);

        Assert.assertNotNull(errorsTooLong);
        Assert.assertEquals(errorsTooLong.size(), 1);
        Assert.assertEquals(errorsTooLong.get(0).getKey(), "javax.validation.constraints.Size.message");
        Assert.assertTrue(errorsTooLong.get(0).getMessage().endsWith("between 5 and 10"));
    }

    @Test
    public void testMinMax() throws Exception {

        ValidationContext validationContext = Mockito.mock(ValidationContext.class);

        ValidationRule rule = ValidationSupport::mustBeJsr303Valid;

        TestMinMax contractTooSmall = new TestMinMax();

        List<ValidationError> errorsTooSmall = rule.apply(contractTooSmall, validationContext);

        Assert.assertNotNull(errorsTooSmall);
        Assert.assertEquals(errorsTooSmall.size(), 1);
        Assert.assertEquals(errorsTooSmall.get(0).getKey(), "javax.validation.constraints.Min.message");
        Assert.assertTrue(errorsTooSmall.get(0).getMessage().endsWith("must be at least 10"));

        TestMinMax contractTooLarge = new TestMinMax();
        contractTooLarge.setMinMax(2000);

        List<ValidationError> errorsTooLarge = rule.apply(contractTooLarge, validationContext);

        Assert.assertNotNull(errorsTooLarge);
        Assert.assertEquals(errorsTooLarge.size(), 1);
        Assert.assertEquals(errorsTooLarge.get(0).getKey(), "javax.validation.constraints.Max.message");
        Assert.assertTrue(errorsTooLarge.get(0).getMessage().endsWith("must be no more than 20"));
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static final class TestNotNull extends TestContract {

        @NotNull private String notNull;
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static final class TestSize extends TestContract {
        @Size(min = 5, max = 10)
        private String size;
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static final class TestMinMax extends TestContract {

        @Min(10)
        @Max(20)
        private int minMax;
    }
}
