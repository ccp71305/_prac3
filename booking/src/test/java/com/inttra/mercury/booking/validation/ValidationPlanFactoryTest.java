package com.inttra.mercury.booking.validation;


import com.inttra.mercury.booking.carrierrule.model.RuleParameters;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.inbound.confirmation.validation.CargoValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.EquipmentValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.HeaderLocationValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.LegValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.ReferenceValidations;
import com.inttra.mercury.booking.inbound.decline.validation.CommentValidations;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.util.CollectionSupport;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import javax.validation.constraints.NotNull;
import java.time.Clock;
import java.util.List;
import java.util.Set;

public class ValidationPlanFactoryTest {

    @Test
    public void testJsr303RuleIsAlwaysPresent() throws Exception {

        CarrierValidations carrierValidations = Mockito.mock(CarrierValidations.class);
        BookerValidations bookerValidations = Mockito.mock(BookerValidations.class);
		com.inttra.mercury.booking.validation.PartyValidations partyValidations =
				Mockito.mock(com.inttra.mercury.booking.validation.PartyValidations.class);
        com.inttra.mercury.booking.validation.HeaderLocationValidations headerLocationValidations =
				Mockito.mock(com.inttra.mercury.booking.validation.HeaderLocationValidations.class);
		com.inttra.mercury.booking.inbound.confirmation.validation.HeaderLocationValidations confirmPendingHeaderLocationValidations =
				Mockito.mock(HeaderLocationValidations.class);
		com.inttra.mercury.booking.inbound.confirmation.validation.PartyValidations confirmPendingPartyValidations =
				Mockito.mock(com.inttra.mercury.booking.inbound.confirmation.validation.PartyValidations.class);
        OptionalValidations optionalValidations = Mockito.mock(OptionalValidations.class);
        OptionalValidationsService optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
        RequestLegValidations requestLegValidations = Mockito.mock(RequestLegValidations.class);
        ReferenceValidations confirmPendingReferenceValidations =
            Mockito.mock(ReferenceValidations.class);
        LegValidations confirmPendingLegValidations = Mockito.mock(LegValidations.class);
        CommentValidations declineCommentValidations = Mockito.mock(CommentValidations.class);
		EquipmentValidations equipmentValidations =  Mockito.mock(EquipmentValidations.class);
		CargoValidations cargoValidations = Mockito.mock(CargoValidations.class);


        ValidationPlanFactory factory = ValidationPlanFactory.builder().carrierValidations(carrierValidations)
            .bookerValidations(bookerValidations).partyValidations(partyValidations)
            .headerLocationValidations(headerLocationValidations).confirmPendingHeaderLocationValidations(confirmPendingHeaderLocationValidations)
            .confirmPendingPartyValidations(confirmPendingPartyValidations).optionalValidations(optionalValidations)
            .optionalValidationsService(optionalValidationsService).requestLegValidations(requestLegValidations)
            .confirmPendingReferenceValidations(confirmPendingReferenceValidations)
            .confirmPendingLegValidations(confirmPendingLegValidations).declineCommentValidations(declineCommentValidations)
            .confirmPendingEquipmentValidations(equipmentValidations).confirmPendingCargoValidations(cargoValidations).build();

        TestJsr303Rule input = new TestJsr303Rule();
        ValidationContext context = new ValidationContext();

        // create a validation plan for an object that will fail on a JSR-303 validation
        // to verify that it is always added by the factory as the first rule

        ValidationPlan vp = factory.newValidationPlan(input, context);

        List<ValidationRule> rules = vp.getRules();

        Assert.assertNotNull(rules);
		vp.execute(input, context);
		List<ValidationError> errors = context.getValidationErrors();

        Assert.assertNotNull(errors);
        Assert.assertTrue(errors.size() > 0);
        Assert.assertEquals(errors.get(0).getMessage(), "The value of fail may not be null. Details: fail");
        Assert.assertEquals(errors.get(0).getKey(), "javax.validation.constraints.NotNull");
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static final class TestJsr303Rule extends TestContract {
        @NotNull private String fail;
    }
    
    @Test
    public void testGetOptionalValidationRuleNames() {

    	CarrierValidations carrierValidations = Mockito.mock(CarrierValidations.class);
    	BookerValidations bookerValidations = Mockito.mock(BookerValidations.class);
    	PartyValidations partyValidations = Mockito.mock(PartyValidations.class);
    	com.inttra.mercury.booking.validation.HeaderLocationValidations headerLocationValidations = Mockito.mock(com.inttra.mercury.booking.validation.HeaderLocationValidations.class);
		com.inttra.mercury.booking.inbound.confirmation.validation.HeaderLocationValidations confirmPendingHeaderLocationValidations =
				Mockito.mock(HeaderLocationValidations.class);
		com.inttra.mercury.booking.inbound.confirmation.validation.PartyValidations confirmPendingPartyValidations =
				Mockito.mock(com.inttra.mercury.booking.inbound.confirmation.validation.PartyValidations.class);
    	OptionalValidationsService optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
    	RequestLegValidations requestLegValidations = Mockito.mock(RequestLegValidations.class);
        ReferenceValidations confirmPendingReferenceValidations = Mockito.mock(ReferenceValidations.class);
        LegValidations confirmPendingLegValidations = Mockito.mock(LegValidations.class);
        CommentValidations declineCommentValidations = Mockito.mock(CommentValidations.class);
		EquipmentValidations equipmentValidations =  Mockito.mock(EquipmentValidations.class);
		CargoValidations cargoValidations = Mockito.mock(CargoValidations.class);
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
    	
    	OptionalValidations optionalValidations = new OptionalValidations(referenceDataService, Clock.systemUTC()) {
    		@ValidationRuleInfo(ruleName = "testLookupValidationRule")
			public List<ValidationError> testLookupValidationRule(RuleParameters params, Contract contract, ValidationContext context) {
    			return CollectionSupport.list(ValidationError.builder(Mockito.mock(MessageSupport.class), "code").build());
    		}
    	};

    	ValidationPlanFactory factory = ValidationPlanFactory.builder().carrierValidations(carrierValidations)
            .bookerValidations(bookerValidations).partyValidations(partyValidations)
            .headerLocationValidations(headerLocationValidations).confirmPendingHeaderLocationValidations(confirmPendingHeaderLocationValidations)
            .confirmPendingPartyValidations(confirmPendingPartyValidations).optionalValidations(optionalValidations)
            .optionalValidationsService(optionalValidationsService).requestLegValidations(requestLegValidations)
            .confirmPendingReferenceValidations(confirmPendingReferenceValidations)
            .confirmPendingLegValidations(confirmPendingLegValidations).declineCommentValidations(declineCommentValidations)
            .confirmPendingEquipmentValidations(equipmentValidations).confirmPendingCargoValidations(cargoValidations).build();
    	
    	Set<String> ruleNames = factory.getOptionalValidationRuleNames();
    	
    	Assert.assertNotNull(ruleNames);
    	Assert.assertEquals(ruleNames.size(), 21);
    	Assert.assertTrue(ruleNames.contains("contractOrTariffNumberRequired"));
    	Assert.assertTrue(ruleNames.contains("testLookupValidationRule"));
    	Assert.assertTrue(ruleNames.contains("cargoWeightRequired"));
    	Assert.assertTrue(ruleNames.contains("hsCodeRequired"));
    	Assert.assertTrue(ruleNames.contains("emptyPositioningDateRequiredWithShipFrom"));
    	Assert.assertTrue(ruleNames.contains("fullPickUpDateTimeRequiredWithShipFrom"));
    	Assert.assertTrue(ruleNames.contains("bookingOfficeRequired"));
    	Assert.assertTrue(ruleNames.contains("consistentTemperatureSettingsRequired"));
    	Assert.assertTrue(ruleNames.contains("noDecimalsAllowedInTemperatureSettings"));
    	Assert.assertTrue(ruleNames.contains("emergencyDangerousGoodsContactRequired"));
        Assert.assertTrue(ruleNames.contains(OptionalValidations.SMBN_RULENAME));
        Assert.assertTrue(ruleNames.contains("basicFreightOriginAndDestinationChargesRequired"));
        Assert.assertTrue(ruleNames.contains("departureDatesMustBeInTheFuture"));
        Assert.assertTrue(ruleNames.contains("transportModeRequiredForPreOrOnCarriageLegs"));
        Assert.assertTrue(ruleNames.contains("contractPartyRequired"));
        Assert.assertTrue(ruleNames.contains("specificChargeTypesRequired"));
		Assert.assertTrue(ruleNames.contains("dangerousGoodsAndNonDangerousGoodsMustNotBeInSameBooking"));
		Assert.assertTrue(ruleNames.contains(OptionalValidations.SPOT_RATE_BOOKING_ALLOWED));
		Assert.assertTrue(ruleNames.contains(OptionalValidations.SMART_CONTAINER_ALLOWED));
		Assert.assertTrue(ruleNames.contains("partyAddressRequired"));
		Assert.assertTrue(ruleNames.contains(OptionalValidations.DGS_NET_WEIGHT_REQUIRED));
    }
    
    @Test
    public void testGetOptionalValidationRuleMethodNames() {

    	CarrierValidations carrierValidations = Mockito.mock(CarrierValidations.class);
    	BookerValidations bookerValidations = Mockito.mock(BookerValidations.class);
		com.inttra.mercury.booking.validation.PartyValidations partyValidations =
				Mockito.mock(PartyValidations.class);
    	com.inttra.mercury.booking.validation.HeaderLocationValidations headerLocationValidations =
				Mockito.mock(com.inttra.mercury.booking.validation.HeaderLocationValidations.class);
		com.inttra.mercury.booking.inbound.confirmation.validation.HeaderLocationValidations confirmPendingHeaderLocationValidations =
				Mockito.mock(HeaderLocationValidations.class);
		com.inttra.mercury.booking.inbound.confirmation.validation.PartyValidations confirmPendingPartyValidations =
				Mockito.mock(com.inttra.mercury.booking.inbound.confirmation.validation.PartyValidations.class);
    	OptionalValidationsService optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
    	RequestLegValidations requestLegValidations = Mockito.mock(RequestLegValidations.class);
    	ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
    	
    	OptionalValidations optionalValidations = new OptionalValidations(referenceDataService, Clock.systemUTC()) {
    		@ValidationRuleInfo(ruleName = "testLookupValidationRule")
			public List<ValidationError> testLookupValidationRule(Contract contract, ValidationContext context) {
    			return CollectionSupport.list(ValidationError.builder(Mockito.mock(MessageSupport.class), "code").build());
    		}
    	};
        ReferenceValidations confirmPendingReferenceValidations = Mockito.mock(ReferenceValidations.class);
        LegValidations confirmPendingLegValidations = Mockito.mock(LegValidations.class);
        CommentValidations declineCommentValidations = Mockito.mock(CommentValidations.class);
		EquipmentValidations equipmentValidations =  Mockito.mock(EquipmentValidations.class);
		CargoValidations cargoValidations = Mockito.mock(CargoValidations.class);


    	ValidationPlanFactory factory = ValidationPlanFactory.builder().carrierValidations(carrierValidations)
            .bookerValidations(bookerValidations).partyValidations(partyValidations)
            .headerLocationValidations(headerLocationValidations).confirmPendingHeaderLocationValidations(confirmPendingHeaderLocationValidations)
            .confirmPendingPartyValidations(confirmPendingPartyValidations).optionalValidations(optionalValidations)
            .optionalValidationsService(optionalValidationsService).requestLegValidations(requestLegValidations)
            .confirmPendingReferenceValidations(confirmPendingReferenceValidations)
            .confirmPendingLegValidations(confirmPendingLegValidations).declineCommentValidations(declineCommentValidations)
            .confirmPendingEquipmentValidations(equipmentValidations).confirmPendingCargoValidations(cargoValidations).build();

    	Set<String> ruleNames = factory.getOptionalValidationRuleNames();

    	for (String ruleName : ruleNames) {
    		String methodName = factory.getOptionalValidationRuleMethodName(ruleName);
    		Assert.assertNotNull(methodName);
    		Assert.assertEquals(methodName, ruleName);
    	}

    }
    
    @Test
    public void testLookupValidationRule() throws Throwable {
    	
    	Object target = new Object() {
    		@SuppressWarnings("unused")
			public List<ValidationError> testLookupValidationRule(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
    			return CollectionSupport.list(ValidationError.builder(Mockito.mock(MessageSupport.class), "code").build());
    		}
    	};
    	
    	ValidationRule rule = ValidationPlanFactory.lookupValidationRule(target, "testLookupValidationRule", null, null);
    	
    	Assert.assertNotNull(rule);
    	
    	List<ValidationError> errors = rule.apply(null, null);
    	Assert.assertNotNull(errors);
    	Assert.assertEquals(errors.size(), 1);
    	Assert.assertEquals(errors.get(0).getCode(), "code");
    }
    
    @Test(expectedExceptions = NoSuchMethodException.class)
    public void testLookupValidationRuleNonExistentMethod() throws Exception {

    	Object target = new Object();
    	
    	ValidationPlanFactory.lookupValidationRule(target, "testLookupValidationRule", null, null);
    	
    }
    
    @Test(expectedExceptions = NoSuchMethodException.class)
    public void testLookupValidationRuleWrongSignature() throws Exception {
    	
    	Object target = new Object() {
    		@SuppressWarnings("unused")
			public List<ValidationError> testLookupValidationRule(String s) {
    			return CollectionSupport.list(ValidationError.builder(Mockito.mock(MessageSupport.class), "code").build());
    		}
    	};
    	
    	ValidationPlanFactory.lookupValidationRule(target, "testLookupValidationRule", null, null);
    	
    }
    
    @Test(expectedExceptions = IllegalAccessException.class)
    public void testLookupValidationRuleNotPublic() throws Exception {
    	
    	Object target = new Object() {
    		@SuppressWarnings("unused")
			private List<ValidationError> testLookupValidationRule(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
    			return CollectionSupport.list(ValidationError.builder(Mockito.mock(MessageSupport.class), "code").build());
    		}
    	};
    	
    	ValidationPlanFactory.lookupValidationRule(target, "testLookupValidationRule", null, null);
    	
    }

}
