package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.*;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import java.util.List;
import java.util.Set;

import static org.testng.Assert.*;

public class BookingRequestContractTest {

    private Validator validator;
    private MessageSupport messages;
    private Contract contract;

    @BeforeMethod
    public void setUp() throws Exception {
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
        messages = new MessageSupport("ValidationSupport");
        contract = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
    }

    @Test
    public void testCompleteJson() throws Exception{
        Set<ConstraintViolation<Contract>> violations
                = validator.validate(contract);
        Assert.assertEquals(1, violations.size());
/*        Assert.assertEquals("must be min 10",
                violations.iterator().next().getMessage());*/
    }

    @AfterMethod
    public void tearDown() throws Exception {}
}