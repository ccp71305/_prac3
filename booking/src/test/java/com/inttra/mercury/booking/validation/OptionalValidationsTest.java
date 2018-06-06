package com.inttra.mercury.booking.validation;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.booking.carrierrule.service.ConfigurationService;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Condition;
import com.inttra.mercury.booking.model.ConditionOperator;
import com.inttra.mercury.booking.model.ConditionTarget;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OuterPackage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.util.CollectionSupport;

public class OptionalValidationsTest extends AbstractIntegrationTest {

	@Test
	public void testContractOrTariffNumberRequired() {

		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		OptionalValidations optional = new OptionalValidations();
		
		List<ValidationError<BookingRequestContract>> errors = optional.contractOrTariffNumberRequired(contract, context);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201202);
		
	}
	
	@Test
	public void testContractOrTariffNumberRequiredMissingReferenceValue() {

		BRReference ref = new BRReference();
		ref.setReferenceType(BRReferenceType.ContractNumber);
		
		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		Mockito.when(contract.getReferences()).thenReturn(CollectionSupport.list(ref));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		OptionalValidations optional = new OptionalValidations();
		
		List<ValidationError<BookingRequestContract>> errors = optional.contractOrTariffNumberRequired(contract, context);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201202);

	}
	
	@Test
	public void testContractOrTariffNumberRequiredBothPresent() {
		
		BRReference ref1 = new BRReference();
		ref1.setReferenceType(BRReferenceType.ContractNumber);
		ref1.setReferenceValue(TestSupport.genRandomString("CONTRACT_NUMBER_"));

		BRReference ref2 = new BRReference();
		ref2.setReferenceType(BRReferenceType.FreightTariffNumber);
		ref2.setReferenceValue(TestSupport.genRandomString("FREIGHT_TARIFF_NUMBER_"));
		
		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		Mockito.when(contract.getReferences()).thenReturn(CollectionSupport.list(ref1, ref2));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		OptionalValidations optional = new OptionalValidations();
		
		List<ValidationError<BookingRequestContract>> errors = optional.contractOrTariffNumberRequired(contract, context);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);


	}
	
	@Test
	public void testCheckWeight() {

		// weight with all properties
		Weight weight0 = new Weight();
		weight0.setWeightType(WeightType.KGM);
		weight0.setWeightValue("0.0");
		Assert.assertTrue(OptionalValidations.check(Optional.of(weight0)));
		
		// no weight value
		Weight weight1 = new Weight();
		Assert.assertFalse(OptionalValidations.check(Optional.of(weight1)));
		
		// empty
		Assert.assertFalse(OptionalValidations.check(Optional.empty()));
		
		// null
		Assert.assertFalse(OptionalValidations.check((Optional<Weight>)null));
	}
	
	@Test
	public void testCheckWeightOuterPackage() {
		
		// outer package with package details and weight
		Weight goodsGrossWeight = new Weight();
		goodsGrossWeight.setWeightType(WeightType.KGM);
		goodsGrossWeight.setWeightValue("0.0");

		PackageDetails packageDetails0 = new PackageDetails();
		packageDetails0.setGoodsGrossWeight(goodsGrossWeight);
		
		OuterPackage outerPackage0 = new OuterPackage();
		outerPackage0.setPackageDetails(packageDetails0);
		
		Assert.assertTrue(OptionalValidations.check(outerPackage0));
		
		// no weight
		PackageDetails packageDetails1 = new PackageDetails();
		OuterPackage outerPackage1 = new OuterPackage();
		outerPackage1.setPackageDetails(packageDetails1);
		
		Assert.assertFalse(OptionalValidations.check(outerPackage1));
		
		// no package details
		OuterPackage outerPackage2 = new OuterPackage();
		
		// empty
		Assert.assertFalse(OptionalValidations.check(outerPackage2));
		
		// null
		Assert.assertFalse(OptionalValidations.check((OuterPackage)null));
	}
	
	private SplitGoodsDetails newSplitGoodsDetails(Double weight) {
		Weight grossWeight0 = new Weight();
		grossWeight0.setWeightType(WeightType.KGM);
		grossWeight0.setWeightValue(weight != null ? weight.toString() : null);
		
		SplitGoodsDetails splitGoodsDetails0 = new SplitGoodsDetails();
		splitGoodsDetails0.setGrossWeight(grossWeight0);
		
		return splitGoodsDetails0;
	}
	
	@Test
	public void testCheckWeightSplitGoodsDetails() {
		// split goods details with weight
		SplitGoodsDetails splitGoodsDetails0 = newSplitGoodsDetails(TestSupport.genRandomDouble() * 10000);
		Assert.assertTrue(OptionalValidations.check(splitGoodsDetails0));

		// no weight value
		SplitGoodsDetails splitGoodsDetails1 = newSplitGoodsDetails(null);
		Assert.assertFalse(OptionalValidations.check(splitGoodsDetails1));
				
		// empty
		SplitGoodsDetails splitGoodsDetails2 = new SplitGoodsDetails();
		Assert.assertFalse(OptionalValidations.check(splitGoodsDetails2));

		// null
		Assert.assertFalse(OptionalValidations.check((SplitGoodsDetails)null));
	}
	
	@Test
	public void testCheckWeightSplitGoodsDetailsList() {

		// all check
		List<SplitGoodsDetails> splitGoodsDetailsList0 = CollectionSupport.list(
				newSplitGoodsDetails(TestSupport.genRandomDouble() * 10000),
				newSplitGoodsDetails(TestSupport.genRandomDouble() * 10000),
				newSplitGoodsDetails(TestSupport.genRandomDouble() * 10000));
		Assert.assertTrue(OptionalValidations.check(splitGoodsDetailsList0));
		
		// at least one checks
		List<SplitGoodsDetails> splitGoodsDetailsList1 = CollectionSupport.list(
				newSplitGoodsDetails(null),
				newSplitGoodsDetails(TestSupport.genRandomDouble() * 10000),
				newSplitGoodsDetails(null));
		Assert.assertTrue(OptionalValidations.check(splitGoodsDetailsList1));

		// none check
		List<SplitGoodsDetails> splitGoodsDetailsList2 = CollectionSupport.list(
				newSplitGoodsDetails(null),
				newSplitGoodsDetails(null),
				newSplitGoodsDetails(null));
		Assert.assertFalse(OptionalValidations.check(splitGoodsDetailsList2));

		// empty
		Assert.assertTrue(OptionalValidations.check(Collections.emptyList()));

		// null
		Assert.assertTrue(OptionalValidations.check((List<SplitGoodsDetails>)null));
	}
	
	@Test
	public void testCargoWeightRequired() {
		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		CargoLine cargoLine = new CargoLine();
		cargoLine.setLineNumber(12345);
		OuterPackage outerPackage = new OuterPackage();
		cargoLine.setOuterPackage(outerPackage);
		PackageDetails packageDetails = new PackageDetails();
		outerPackage.setPackageDetails(packageDetails);
		Mockito.when(contract.getCargoLines()).thenReturn(CollectionSupport.list(cargoLine));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		
		OptionalValidations optional = new OptionalValidations();
		
		List<ValidationError<BookingRequestContract>> errors = optional.cargoWeightRequired(contract, context);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201229);

		errors.get(0).calcMessage(contract, context);
		Assert.assertTrue(errors.get(0).getMessage().contains("12345"));
	}
	
	private void createCargoWeightRequiredRuleIfNecessary() throws Exception {

		User admin = TestSupport.genRandomUser(1000, "BOOKING_ADMIN");
		
		ConfigurationService configService = getInstance(ConfigurationService.class);
		
		Optional<CarrierRule> rule = configService.getCarrierRules("888999")
				.stream()
				.filter(x -> x.getRuleName().equals("cargoWeightRequired"))
				.findFirst();

		if (!rule.isPresent()) {
			
			configService.createCarrierRule(admin, 
					"888999", 
					"cargoWeightRequired", 
					CollectionSupport.list(
							Condition.builder()
							.target(ConditionTarget.CHANNEL)
							.operator(ConditionOperator.IN)
							.value(String.valueOf(Channel.WEB))
							.build(),
							Condition.builder()
							.target(ConditionTarget.PLACE_OF_RECEIPT_COUNTRY_ID)
							.operator(ConditionOperator.IN)
							.value("1844")
							.build()));
		}
		
	}	
	
	private void deleteCargoWeightRequiredRuleIfNecessary() throws Exception {
		
		User admin = TestSupport.genRandomUser(1000, "BOOKING_ADMIN");
		
		ConfigurationService configService = getInstance(ConfigurationService.class);
		
		Optional<CarrierRule> rule = configService.getCarrierRules("888999")
				.stream()
				.filter(x -> x.getRuleName().equals("cargoWeightRequired"))
				.findFirst();

		if (rule.isPresent()) {
			configService.deleteCarrierRule(admin, "888999", rule.get().getRuleId());
		}
		
	}
	
	@Test(groups = {"integration"})
	public void testRequestWithCheckWeight() throws Exception {
		
		try {
			
			createCargoWeightRequiredRuleIfNecessary();
			
			User booker = Mockito.mock(User.class);
			Mockito.when(booker.getCompanyId()).thenReturn(999999);

			BookingService bookingService = getInstance(BookingService.class);

			// valid request; rule is triggered and passes as each cargo line has a weight
			BookingRequestContract req0 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

			BookingResult res0 = bookingService.request(booker, req0, Channel.WEB, null);
			Assert.assertNotNull(res0);
			Assert.assertEquals(res0.getDisposition(), BookingDisposition.APPLIED);

			// invalid request; rule is triggered and fails
			BookingRequestContract req1 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
			req1.getCargoLines().forEach(x -> x.getOuterPackage().getPackageDetails().getGoodsGrossWeight().setWeightValue(null));

			try {
				bookingService.request(booker, req1, Channel.WEB, null);
				Assert.fail();
			}
			catch (BookingValidationException e) {
				List<ValidationError> errors = e.getErrors();
				Assert.assertNotNull(errors);
				Assert.assertEquals(errors.size(), 2);
			}

		}
		finally {
			
			deleteCargoWeightRequiredRuleIfNecessary();
		}
 
	}
	
}
