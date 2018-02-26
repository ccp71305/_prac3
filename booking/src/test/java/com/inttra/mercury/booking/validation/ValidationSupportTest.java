package com.inttra.mercury.booking.validation;

import java.util.List;

import javax.validation.ConstraintViolation;
import javax.validation.Payload;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

public class ValidationSupportTest {

    @Test
    public void testJsr303NotNull() throws Exception {

        ValidationContext validationContext = Mockito.mock(ValidationContext.class);
        Mockito.when(validationContext.getLocale()).thenCallRealMethod();

        ValidationRule rule = ValidationSupport::mustBeJsr303Valid;

        TestNotNull contract = new TestNotNull();

        List<ValidationError> errors = rule.apply(contract, validationContext);
        errors.forEach(x -> x.calcMessage(contract, validationContext));

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), "javax.validation.constraints.NotNull.message");
        Assert.assertTrue(errors.get(0).getMessage().endsWith("may not be null"));
    }

    @Test
    public void testJsr303Size() throws Exception {

        ValidationContext validationContext = Mockito.mock(ValidationContext.class);
        Mockito.when(validationContext.getLocale()).thenCallRealMethod();

        ValidationRule rule = ValidationSupport::mustBeJsr303Valid;

        TestSize contractTooShort = new TestSize();
        contractTooShort.setSize("ab");

        List<ValidationError> errorsTooShort = rule.apply(contractTooShort, validationContext);
        errorsTooShort.forEach(x -> x.calcMessage(contractTooShort, validationContext));

        Assert.assertNotNull(errorsTooShort);
        Assert.assertEquals(errorsTooShort.size(), 1);
        Assert.assertEquals(
            errorsTooShort.get(0).getCode(), "javax.validation.constraints.Size.message");
        Assert.assertTrue(errorsTooShort.get(0).getMessage().endsWith("between 5 and 10"));

        TestSize contractTooLong = new TestSize();
        contractTooLong.setSize("abcdefghijk");

        List<ValidationError> errorsTooLong = rule.apply(contractTooLong, validationContext);
        errorsTooLong.forEach(x -> x.calcMessage(contractTooLong, validationContext));

        Assert.assertNotNull(errorsTooLong);
        Assert.assertEquals(errorsTooLong.size(), 1);
        Assert.assertEquals(errorsTooLong.get(0).getCode(), "javax.validation.constraints.Size.message");
        Assert.assertTrue(errorsTooLong.get(0).getMessage().endsWith("between 5 and 10"));
    }

    @Test
    public void testMinMax() throws Exception {

        ValidationContext validationContext = Mockito.mock(ValidationContext.class);
        Mockito.when(validationContext.getLocale()).thenCallRealMethod();

        ValidationRule rule = ValidationSupport::mustBeJsr303Valid;

        TestMinMax contractTooSmall = new TestMinMax();

        List<ValidationError> errorsTooSmall = rule.apply(contractTooSmall, validationContext);
        errorsTooSmall.forEach(x -> x.calcMessage(contractTooSmall, validationContext));

        Assert.assertNotNull(errorsTooSmall);
        Assert.assertEquals(errorsTooSmall.size(), 1);
        Assert.assertEquals(errorsTooSmall.get(0).getCode(), "javax.validation.constraints.Min.message");
        Assert.assertTrue(errorsTooSmall.get(0).getMessage().endsWith("must be at least 10"));

        TestMinMax contractTooLarge = new TestMinMax();
        contractTooLarge.setMinMax(2000);

        List<ValidationError> errorsTooLarge = rule.apply(contractTooLarge, validationContext);
        errorsTooLarge.forEach(x -> x.calcMessage(contractTooLarge, validationContext));

        Assert.assertNotNull(errorsTooLarge);
        Assert.assertEquals(errorsTooLarge.size(), 1);
        Assert.assertEquals(errorsTooLarge.get(0).getCode(), "javax.validation.constraints.Max.message");
        Assert.assertTrue(errorsTooLarge.get(0).getMessage().endsWith("must be no more than 20"));
    }
    
    @Test
    public void testNested() throws Exception {
    	
        ValidationContext validationContext = Mockito.mock(ValidationContext.class);
        Mockito.when(validationContext.getLocale()).thenCallRealMethod();

        ValidationRule rule = ValidationSupport::mustBeJsr303Valid;

        Address addressInvalid = new Address();
        addressInvalid.setCity(TestSupport.genRandomString("CITY_", 99)); // exceeds 35 char max
        addressInvalid.setCountry(new Country(CountryCodeType.ISO.toString(), "AD",TestSupport.genRandomString("COUNTRY_", 99))); // exceeds 70 char max
        
        TestNested contractInvalid = new TestNested(addressInvalid);
        
        List<ValidationError> errorsInvalid = rule.apply(contractInvalid, validationContext);
        errorsInvalid.forEach(x -> x.calcMessage(contractInvalid, validationContext));

        Assert.assertNotNull(errorsInvalid);
        Assert.assertEquals(errorsInvalid.size(), 2);
        
        // order of validation errors is not guaranteed
        for (int i = 0, len = errorsInvalid.size(); i < len; i++) {
        	if (errorsInvalid.get(i).getMessage().contains("country")) {
                Assert.assertEquals(errorsInvalid.get(i).getCode(), "javax.validation.constraints.Size.message");
                Assert.assertTrue(errorsInvalid.get(i).getMessage().endsWith("must be between 0 and 70"));
        	}
        	else if (errorsInvalid.get(i).getMessage().contains("city")) {
                Assert.assertEquals(errorsInvalid.get(i).getCode(), "javax.validation.constraints.Size.message");
                Assert.assertTrue(errorsInvalid.get(i).getMessage().endsWith("must be between 0 and 35"));
        	}
        	else {
        		Assert.fail(String.format("Unexpected ValidationError: %s", errorsInvalid.get(i)));
        	}
        }

    }
    
    @Test
    public void testJsr303WithMessageGeneratorPayload() throws Exception {
    
        ValidationContext validationContext = Mockito.mock(ValidationContext.class);
        Mockito.when(validationContext.getLocale()).thenCallRealMethod();
        
        ValidationRule rule = ValidationSupport::mustBeJsr303Valid;
        
        TestMessageGeneratorPayload invalid = new TestMessageGeneratorPayload(TestSupport.genRandomString("RANDOM_", 10));

        List<ValidationError> errorsInvalid = rule.apply(invalid, validationContext);
        errorsInvalid.forEach(x -> x.calcMessage(invalid, validationContext));

        Assert.assertNotNull(errorsInvalid);
        Assert.assertEquals(errorsInvalid.size(), 1);
        Assert.assertEquals(errorsInvalid.get(0).getMessage(), "TestMessageGenerator");

    }
    
    @Test
    public void testJsr303WithNonMessageGeneratorPayloadIsIgnored() throws Exception {

        ValidationContext validationContext = Mockito.mock(ValidationContext.class);
        Mockito.when(validationContext.getLocale()).thenCallRealMethod();
        
        ValidationRule rule = ValidationSupport::mustBeJsr303Valid;
        
        TestOtherPayload invalid = new TestOtherPayload(TestSupport.genRandomString("RANDOM_", 10));

        List<ValidationError> errorsInvalid = rule.apply(invalid, validationContext);
        errorsInvalid.forEach(x -> x.calcMessage(invalid, validationContext));

        Assert.assertNotNull(errorsInvalid);
        Assert.assertEquals(errorsInvalid.size(), 1);
        Assert.assertTrue(errorsInvalid.get(0).getMessage().endsWith("must be no more than 10"));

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
    
    @Data
    @EqualsAndHashCode(callSuper = true)
    @AllArgsConstructor
    private static final class TestNested extends TestContract {
    	
    	@Valid
    	private Address address;
    }
    
    @Data
    @EqualsAndHashCode(callSuper = true)
    @AllArgsConstructor
    private static final class TestMessageGeneratorPayload extends TestContract {
    	
    	@Max(value = 10, message = "12345", payload = TestMessageGenerator.class)
    	private String value;
    }
    
    @Data
    @EqualsAndHashCode(callSuper = true)
    @AllArgsConstructor
    private static final class TestOtherPayload extends TestContract {
    	
    	@Max(value = 10, payload = OtherPayload.class)
    	private String value;
    }
    
    public static final class TestMessageGenerator implements MessageGenerator {

		@Override
		public String generateMessage(Contract contract, ValidationContext context, ConstraintViolation<?> constraintViolation) {
			return "TestMessageGenerator";
		}
    }
    
    public static final class OtherPayload implements Payload {
    	
    }
}
