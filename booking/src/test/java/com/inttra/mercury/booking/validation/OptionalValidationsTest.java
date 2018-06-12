package com.inttra.mercury.booking.validation;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.booking.carrierrule.service.ConfigurationService;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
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
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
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

		BookingRequestStateType[] states = { BookingRequestStateType.BookingRequest, BookingRequestStateType.BookingAmendment };

		for (BookingRequestStateType state : states) {

			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);
			Mockito.when(contract.getBookingStateValue()).thenCallRealMethod();

			ValidationContext context = Mockito.mock(ValidationContext.class);

			OptionalValidations optional = new OptionalValidations();

			List<ValidationError<BookingRequestContract>> errors = optional.contractOrTariffNumberRequired(contract, context);

			Assert.assertNotNull(errors);
			Assert.assertEquals(errors.size(), 1);
			Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201202);

		}
		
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
		Assert.assertTrue(OptionalValidations.checkWeight(Optional.of(weight0)));
		
		// no weight value
		Weight weight1 = new Weight();
		Assert.assertFalse(OptionalValidations.checkWeight(Optional.of(weight1)));
		
		// empty
		Assert.assertFalse(OptionalValidations.checkWeight(Optional.empty()));
		
		// null
		Assert.assertFalse(OptionalValidations.checkWeight((Optional<Weight>)null));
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
		
		Assert.assertTrue(OptionalValidations.checkWeight(outerPackage0));
		
		// no weight
		PackageDetails packageDetails1 = new PackageDetails();
		OuterPackage outerPackage1 = new OuterPackage();
		outerPackage1.setPackageDetails(packageDetails1);
		
		Assert.assertFalse(OptionalValidations.checkWeight(outerPackage1));
		
		// no package details
		OuterPackage outerPackage2 = new OuterPackage();
		
		// empty
		Assert.assertFalse(OptionalValidations.checkWeight(outerPackage2));
		
		// null
		Assert.assertFalse(OptionalValidations.checkWeight((OuterPackage)null));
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
		Assert.assertTrue(OptionalValidations.checkWeight(splitGoodsDetails0));

		// no weight value
		SplitGoodsDetails splitGoodsDetails1 = newSplitGoodsDetails(null);
		Assert.assertFalse(OptionalValidations.checkWeight(splitGoodsDetails1));
				
		// empty
		SplitGoodsDetails splitGoodsDetails2 = new SplitGoodsDetails();
		Assert.assertFalse(OptionalValidations.checkWeight(splitGoodsDetails2));

		// null
		Assert.assertFalse(OptionalValidations.checkWeight((SplitGoodsDetails)null));
	}
	
	@Test
	public void testCheckWeightSplitGoodsDetailsList() {

		// all check
		List<SplitGoodsDetails> splitGoodsDetailsList0 = CollectionSupport.list(
				newSplitGoodsDetails(TestSupport.genRandomDouble() * 10000),
				newSplitGoodsDetails(TestSupport.genRandomDouble() * 10000),
				newSplitGoodsDetails(TestSupport.genRandomDouble() * 10000));
		Assert.assertTrue(OptionalValidations.checkWeight(splitGoodsDetailsList0));
		
		// at least one checks
		List<SplitGoodsDetails> splitGoodsDetailsList1 = CollectionSupport.list(
				newSplitGoodsDetails(null),
				newSplitGoodsDetails(TestSupport.genRandomDouble() * 10000),
				newSplitGoodsDetails(null));
		Assert.assertTrue(OptionalValidations.checkWeight(splitGoodsDetailsList1));

		// none check
		List<SplitGoodsDetails> splitGoodsDetailsList2 = CollectionSupport.list(
				newSplitGoodsDetails(null),
				newSplitGoodsDetails(null),
				newSplitGoodsDetails(null));
		Assert.assertFalse(OptionalValidations.checkWeight(splitGoodsDetailsList2));

		// empty
		Assert.assertTrue(OptionalValidations.checkWeight(Collections.emptyList()));

		// null
		Assert.assertTrue(OptionalValidations.checkWeight((List<SplitGoodsDetails>)null));
	}
	
	@Test
	public void testCargoWeightRequired() {
		
		BookingRequestStateType[] states = { BookingRequestStateType.BookingRequest, BookingRequestStateType.BookingAmendment };

		for (BookingRequestStateType state : states) {

			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);
			Mockito.when(contract.getBookingStateValue()).thenCallRealMethod();
			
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
	}
	
	private void createRuleIfNecessary(String ruleName) throws Exception {

		User admin = TestSupport.genRandomUser(1000, "BOOKING_ADMIN");
		
		ConfigurationService configService = getInstance(ConfigurationService.class);
		
		Optional<CarrierRule> rule = configService.getCarrierRules("888999")
				.stream()
				.filter(x -> x.getRuleName().equals(ruleName))
				.findFirst();

		if (!rule.isPresent()) {
			
			configService.createCarrierRule(admin, 
					"888999", 
					ruleName,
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
							.value("1845")
							.build()));
		}
		
	}	
	
	private void deleteRuleIfNecessary(String ruleName) throws Exception {
		
		User admin = TestSupport.genRandomUser(1000, "BOOKING_ADMIN");
		
		ConfigurationService configService = getInstance(ConfigurationService.class);
		
		Optional<CarrierRule> rule = configService.getCarrierRules("888999")
				.stream()
				.filter(x -> x.getRuleName().equals(ruleName))
				.findFirst();

		if (rule.isPresent()) {
			configService.deleteCarrierRule(admin, "888999", rule.get().getRuleId());
		}
		
	}
	
	@Test(groups = {"integration"})
	public void testAmendWithContractOrTariffNumberRequiredValid() throws Exception {
		testAmendValid("contractOrTariffNumberRequired");
	}
	
	@Test(groups = {"integration"})
	public void testAmendWithContractOrTariffNumberRequiredInvalid() throws Exception {
		testAmendInvalid("contractOrTariffNumberRequired", (amend) -> { if (amend.getReferences() != null) { amend.getReferences().forEach(y -> y.setReferenceValue(null)); } } );
	}

	@Test(groups = {"integration"})
	public void testAmendWithHsCodeRequiredValid() throws Exception {
		testAmendValid("hsCodeRequired");
	}
	
	@Test(groups = {"integration"})
	public void testAmendWithHsCodeRequiredInvalid() throws Exception {
		testAmendInvalid("hsCodeRequired", amend -> amend.getCargoLines().forEach(x -> x.getOuterPackage().getPackageDetails().setGoodsClassificationValue(null)));
	}

	@Test(groups = {"integration"})
	public void testAmendWithCargoWeightRequiredValid() throws Exception {
		testAmendValid("cargoWeightRequired");
	}
	
	@Test(groups = {"integration"})
	public void testAmendWithCargoWeightRequiredInvalid() throws Exception {
		testAmendInvalid("cargoWeightRequired", amend -> amend.getCargoLines().forEach(x -> x.getOuterPackage().getPackageDetails().getGoodsGrossWeight().setWeightValue(null)));
	}
	
	@SuppressWarnings("rawtypes")
	private void testAmendInvalid(String ruleName, Consumer<BookingRequestContract> fn) throws Exception {
		
		try {
			
			createRuleIfNecessary(ruleName);
			
			User booker = Mockito.mock(User.class);
			Mockito.when(booker.getCompanyId()).thenReturn(999999);

			BookingService bookingService = getInstance(BookingService.class);

			// valid request; rule is triggered and passes as each cargo line has a weight
			BookingRequestContract req0 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
			req0.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));

			BookingResult res0 = bookingService.request(booker, req0, Channel.WEB, null);
			Assert.assertNotNull(res0);
			Assert.assertEquals(res0.getDisposition(), BookingDisposition.APPLIED);

			ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
			confirm.setInttraReference(res0.getBooking().getInttraReferenceNumber());
			confirm.setCarrierReferenceNumber(req0.getCarrierReferenceNumber());
			bookingService.confirm(booker, confirm, Channel.EDI, null);
			
			BookingRequestContract amend2 = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
			amend2.setInttraReference(res0.getBooking().getInttraReferenceNumber());
			amend2.setCarrierReferenceNumber(req0.getCarrierReferenceNumber());
			fn.accept(amend2);

			try {
				bookingService.amend(booker, amend2, Channel.WEB, null);
				Assert.fail(String.format("Expected validation error for %s", ruleName));
			}
			catch (BookingValidationException e) {
				List<ValidationError> errors = e.getErrors();
				Assert.assertNotNull(errors);
				Assert.assertTrue(errors.size() > 0);
			}

		}
		finally {
			
			deleteRuleIfNecessary(ruleName);
		}


	}

	private void testAmendValid(String ruleName) throws Exception {
		
		try {
			
			createRuleIfNecessary(ruleName);
			
			User booker = Mockito.mock(User.class);
			Mockito.when(booker.getCompanyId()).thenReturn(999999);

			BookingService bookingService = getInstance(BookingService.class);

			// valid request; rule is triggered and passes as each cargo line has a weight
			BookingRequestContract req0 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
			req0.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));

			BookingResult res0 = bookingService.request(booker, req0, Channel.WEB, null);
			Assert.assertNotNull(res0);
			Assert.assertEquals(res0.getDisposition(), BookingDisposition.APPLIED);

			ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
			confirm.setInttraReference(res0.getBooking().getInttraReferenceNumber());
			confirm.setCarrierReferenceNumber(req0.getCarrierReferenceNumber());
			bookingService.confirm(booker, confirm, Channel.EDI, null);
			
			BookingRequestContract amend2 = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
			amend2.setInttraReference(res0.getBooking().getInttraReferenceNumber());
			amend2.setCarrierReferenceNumber(req0.getCarrierReferenceNumber());

			BookingResult res2 = bookingService.amend(booker, amend2, Channel.WEB, null);
			Assert.assertNotNull(res2);
			Assert.assertEquals(res2.getDisposition(), BookingDisposition.APPLIED);
			
		}
		finally {
			
			deleteRuleIfNecessary(ruleName);
		}


	}
	
	@Test(groups = {"integration"})
	public void testRequestWithCargoWeightRequired() throws Exception {
		testRequestValidAndInvalid("cargoWeightRequired", req -> req.getCargoLines().forEach(x -> x.getOuterPackage().getPackageDetails().getGoodsGrossWeight().setWeightValue(null)));
	}		
	
	@Test
	public void testCheckHsCode() {
		
		// Schedule B
		CargoLine cargoLine0 = new CargoLine();

		OuterPackage outerPackage0 = new OuterPackage();
		cargoLine0.setOuterPackage(outerPackage0);
		
		PackageDetails packageDetails0 = new PackageDetails();
		outerPackage0.setPackageDetails(packageDetails0);
		
		packageDetails0.setGoodsClassificationType(GoodsClassificationType.SchedB);
		packageDetails0.setGoodsClassificationValue("SomeValue");
		
		Assert.assertTrue(OptionalValidations.checkHsCode(cargoLine0));
		
		// WCO
		CargoLine cargoLine1 = new CargoLine();

		OuterPackage outerPackage1 = new OuterPackage();
		cargoLine1.setOuterPackage(outerPackage1);
		
		PackageDetails packageDetails1 = new PackageDetails();
		outerPackage1.setPackageDetails(packageDetails1);
		
		packageDetails1.setGoodsClassificationType(GoodsClassificationType.WCO);
		packageDetails1.setGoodsClassificationValue("SomeValue");

		Assert.assertTrue(OptionalValidations.checkHsCode(cargoLine1));

		// type no value
		CargoLine cargoLine2 = new CargoLine();

		OuterPackage outerPackage2 = new OuterPackage();
		cargoLine2.setOuterPackage(outerPackage2);
		
		PackageDetails packageDetails2 = new PackageDetails();
		outerPackage2.setPackageDetails(packageDetails2);
		
		packageDetails2.setGoodsClassificationType(GoodsClassificationType.WCO);

		Assert.assertFalse(OptionalValidations.checkHsCode(cargoLine2));
		
		// value no type
		CargoLine cargoLine3 = new CargoLine();

		OuterPackage outerPackage3 = new OuterPackage();
		cargoLine3.setOuterPackage(outerPackage3);
		
		PackageDetails packageDetails3 = new PackageDetails();
		outerPackage3.setPackageDetails(packageDetails3);
		
		packageDetails3.setGoodsClassificationValue("SomeValue");

		Assert.assertFalse(OptionalValidations.checkHsCode(cargoLine3));

	}
	
	@Test
	public void testHsCodeRequired() {

		BookingRequestStateType[] states = { BookingRequestStateType.BookingRequest, BookingRequestStateType.BookingAmendment };

		for (BookingRequestStateType state : states) {

			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);
			Mockito.when(contract.getBookingStateValue()).thenCallRealMethod();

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

			List<ValidationError<BookingRequestContract>> errors = optional.hsCodeRequired(contract, context);

			Assert.assertNotNull(errors);
			Assert.assertEquals(errors.size(), 1);
			Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201228);

			errors.get(0).calcMessage(contract, context);
			Assert.assertTrue(errors.get(0).getMessage().contains("12345"));

		}
	}

	@Test(groups = {"integration"})
	public void testRequestWithHsCodeRequired() throws Exception {
		testRequestValidAndInvalid("hsCodeRequired", req -> req.getCargoLines().forEach(x -> x.getOuterPackage().getPackageDetails().setGoodsClassificationValue(null)));
	}
	
	@SuppressWarnings("rawtypes")
	private void testRequestValidAndInvalid(String ruleName, Consumer<BookingRequestContract> fn) throws Exception {
		
		try {
			
			createRuleIfNecessary(ruleName);
			
			User booker = Mockito.mock(User.class);
			Mockito.when(booker.getCompanyId()).thenReturn(999999);

			BookingService bookingService = getInstance(BookingService.class);

			// valid request; rule is triggered and passes as each cargo line has a schedule B code
			BookingRequestContract req0 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

			BookingResult res0 = bookingService.request(booker, req0, Channel.WEB, null);
			Assert.assertNotNull(res0);
			Assert.assertEquals(res0.getDisposition(), BookingDisposition.APPLIED);

			// invalid request; rule is triggered and fails
			BookingRequestContract req1 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
			fn.accept(req1);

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
			
			deleteRuleIfNecessary(ruleName);
		}
 
	}

}
