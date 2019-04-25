package com.inttra.mercury.booking.validation;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.booking.carrierrule.model.CarrierRuleParameters;
import com.inttra.mercury.booking.carrierrule.service.ConfigurationService;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Condition;
import com.inttra.mercury.booking.model.ConditionOperator;
import com.inttra.mercury.booking.model.ConditionTarget;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PaymentTermType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.util.CollectionSupport;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OptionalValidationsIntegrationTest extends AbstractIntegrationTest {
	
	private static final Logger logger = LoggerFactory.getLogger(OptionalValidationsIntegrationTest.class);

	private CarrierRule createRuleIfNecessary(String ruleName) throws Exception {

		List<Condition> conditions = CollectionSupport.list(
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
				.build());
		
		return createRuleIfNecessary(ruleName, conditions, null);
	}

	private CarrierRule createRuleIfNecessary(String ruleName, CarrierRuleParameters params) throws Exception {
		return createRuleIfNecessary(ruleName, null, params);
	}

	private CarrierRule createRuleIfNecessary(String ruleName, List<Condition> conditions, CarrierRuleParameters params) throws Exception {

		User admin = TestSupport.genRandomUser(1000, "BOOKING_ADMIN");
		
		ConfigurationService configService = getInstance(ConfigurationService.class);
		
		Optional<CarrierRule> rule = configService.getCarrierRules("888999")
				.stream()
				.filter(x -> x.getRuleName().equals(ruleName) && x.getConditions().equals(conditions))
				.findFirst();

		if (!rule.isPresent()) {
			
			rule = Optional.of(configService.createCarrierRule(admin, 
					"888999", 
					ruleName,
					conditions,
					params));
		}
		
		return rule.get();
		
	}	
	
	private void deleteRuleIfNecessary(CarrierRule rule) throws Exception {
		
		if (rule != null) {

			User admin = TestSupport.genRandomUser(1000, "BOOKING_ADMIN");

			ConfigurationService configService = getInstance(ConfigurationService.class);

			configService.deleteCarrierRule(admin, "888999", rule.getRuleId());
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
		testAmendInvalid("hsCodeRequired", amend -> amend.calcPackageDetails().forEach(x -> x.setGoodsClassificationValue(null)));
	}

	@Test(groups = {"integration"})
	public void testAmendWithCargoWeightRequiredValid() throws Exception {
		testAmendValid("cargoWeightRequired");
	}
	
	@Test(groups = {"integration"})
	public void testAmendWithCargoWeightRequiredInvalid() throws Exception {
		testAmendInvalid("cargoWeightRequired", amend -> amend.calcPackageDetails().forEach(x -> x.getGoodsGrossWeight().setWeightValue(null)));
	}

	@SuppressWarnings("rawtypes")
	private void testAmendInvalid(String ruleName, Consumer<BookingRequestContract> fn) throws Exception {
		
		CarrierRule rule = null;
		try {
			
			rule = createRuleIfNecessary(ruleName);
			
			User booker = Mockito.mock(User.class);
			Mockito.when(booker.getCompanyId()).thenReturn(999999);

			BookingService bookingService = getInstance(BookingService.class);

			// valid request; rule is triggered and passes as each cargo line has a weight
			BookingRequestContract req0 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
			req0.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));
			req0.setChannel(Channel.WEB);
			BookingResult res0 = bookingService.request(booker, req0, null);
			Assert.assertNotNull(res0);
			Assert.assertEquals(res0.getDisposition(), BookingDisposition.APPLIED);

			ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
			confirm.setInttraReference(res0.getBooking().getInttraReferenceNumber());
			confirm.setCarrierReferenceNumber(req0.getCarrierReferenceNumber());
			confirm.setChannel(Channel.EDI);
			bookingService.confirm(booker, confirm, null);
			
			BookingRequestContract amend2 = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
			amend2.setInttraReference(res0.getBooking().getInttraReferenceNumber());
			amend2.setCarrierReferenceNumber(req0.getCarrierReferenceNumber());
			fn.accept(amend2);
			amend2.setChannel(Channel.WEB);

			try {
				bookingService.amend(booker, amend2, null);
				Assert.fail(String.format("Expected validation error for %s", ruleName));
			}
			catch (BookingValidationException e) {
				List<ValidationError> errors = e.getErrors();
				Assert.assertNotNull(errors);
				Assert.assertTrue(errors.size() > 0);
			}

		}
		finally {
			deleteRuleIfNecessary(rule);
		}


	}

	private void testAmendValid(String ruleName) throws Exception {
		
		CarrierRule rule = null;
		
		try {
			
			rule = createRuleIfNecessary(ruleName);
			
			User booker = Mockito.mock(User.class);
			Mockito.when(booker.getCompanyId()).thenReturn(999999);

			BookingService bookingService = getInstance(BookingService.class);

			// valid request; rule is triggered and passes as each cargo line has a weight
			BookingRequestContract req0 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
			req0.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));
			req0.setChannel(Channel.WEB);
			BookingResult res0 = bookingService.request(booker, req0, null);
			Assert.assertNotNull(res0);
			Assert.assertEquals(res0.getDisposition(), BookingDisposition.APPLIED);

			ConfirmPendingMessage confirm = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
			confirm.setInttraReference(res0.getBooking().getInttraReferenceNumber());
			confirm.setCarrierReferenceNumber(req0.getCarrierReferenceNumber());
			confirm.setChannel(Channel.EDI);
			bookingService.confirm(booker, confirm, null);
			
			BookingRequestContract amend2 = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
			amend2.setInttraReference(res0.getBooking().getInttraReferenceNumber());
			amend2.setCarrierReferenceNumber(req0.getCarrierReferenceNumber());
			amend2.setChannel(Channel.WEB);
			BookingResult res2 = bookingService.amend(booker, amend2, null);
			Assert.assertNotNull(res2);
			Assert.assertEquals(res2.getDisposition(), BookingDisposition.APPLIED);
			
		}
		finally {
			
			deleteRuleIfNecessary(rule);
		}


	}
	
	@Test(groups = {"integration"})
	public void testRequestWithCargoWeightRequired() throws Exception {
		testRequestValidAndInvalid("cargoWeightRequired", req -> req.calcPackageDetails().forEach(x -> x.getGoodsGrossWeight().setWeightValue(null)));
	}		

	@Test(groups = {"integration"})
	public void testRequestWithHsCodeRequired() throws Exception {
		testRequestValidAndInvalid("hsCodeRequired", req -> req.calcPackageDetails().forEach(x -> x.setGoodsClassificationValue(null)));
	}
	
	@Test(groups = {"integration"})
	public void testRequestWithFullPickUpDateTimeRequiredWithShipFromInvalid() throws Exception {
		testRequestValidAndInvalid("fullPickUpDateTimeRequiredWithShipFrom", 
				req -> req.getEquipments()
				.forEach(x -> x.getHaulage().getPoints().forEach(y -> { if (y.isShipFrom()) { y.setDates(null); }})));
	}

	@Test(groups = {"integration"})
	public void testRequestWithEmptyPositioningDateRequiredWithShipFromInvalid() throws Exception {
		testRequestValidAndInvalid("emptyPositioningDateRequiredWithShipFrom", 
				req -> req.getEquipments()
				.forEach(x -> x.getHaulage().getPoints().forEach(y -> { if (y.isShipFrom()) { y.setDates(null); }})));
	}

	@Test(groups = {"integration"})
	public void testRequestWithBookingOfficeRequired() throws Exception {
		testRequestValidAndInvalid("bookingOfficeRequired", 
				req -> req.getTransactionLocations().removeIf(x -> x.getLocationType() == LocationType.BookingOffice));
	}
	
	@Test(groups = {"integration"})
	public void testRequestWithNoDecimalsAllowedInTemperatureSettings() throws Exception {
		testRequestValidAndInvalid("noDecimalsAllowedInTemperatureSettings", 
				req -> {
					req.getEquipments().forEach(x -> { x.getEquipmentSizeCode().setSizeCodeValue("22KD"); x.setTemperature(new Temperature(TemperatureType.CEL, "123.999")); });
				},
				req -> {
					req.getEquipments().forEach(x -> x.setTemperature(new Temperature(TemperatureType.FAH, "072")));
				});
	}

	@Test(groups = {"integration"})
	public void testRequestWithConsistentTemperatureSettingsRequiredValidAndInvalid() throws Exception {
		testRequestValidAndInvalid("consistentTemperatureSettingsRequired", 
				request -> request.getEquipments().forEach(x -> { x.getEquipmentSizeCode().setSizeCodeValue("22KD"); x.setTemperature(TestSupport.genRandomTemperature()); }));
	}

	private void testRequestValidAndInvalid(String ruleName, Consumer<BookingRequestContract> invalidFn) throws Exception {
		testRequestValidAndInvalid(ruleName, invalidFn, x -> {});
	}

	@Test(groups = {"integration"})
	public void testRequestWithEmergencyDangerousGoodsContactRequired() throws Exception {
		testRequestValidAndInvalid("emergencyDangerousGoodsContactRequired", 
				request -> {
					PackageDetails packageDetails0 = request.getPackageDetails().get(0);
					DangerousGoods dangerousGoods0 = new DangerousGoods();
					packageDetails0.setDangerousGoods(CollectionSupport.list(dangerousGoods0));
				});
	}
	
	@Test(groups = { "integration" })
	public void testRequestWithBasicFreightOriginAndDestinationChargesRequired() throws Exception {
		testRequestValidAndInvalid("basicFreightOriginAndDestinationChargesRequired",
				request -> {}, // no changes required, request is missing charges
				request -> {
					Optional<TransactionParty> shipper = request.getSinglePartyOfType(PartyRole.Shipper);
					shipper.ifPresent(x -> x.getCharges().add(Charge.builder().paymentTerm(PaymentTermType.Collect).chargeType(ChargeType.OriginTerminalHandling).build()));
					shipper.ifPresent(x -> x.getCharges().add(Charge.builder().paymentTerm(PaymentTermType.Collect).chargeType(ChargeType.DestinationTerminalHandling).build()));
					shipper.ifPresent(x -> x.getCharges().add(Charge.builder().paymentTerm(PaymentTermType.Collect).chargeType(ChargeType.OceanFreight).build()));
				});
	}

	@Test(groups = { "integration" })
	public void testRequestWithDepartureDatesMustBeInTheFuture() throws Exception {
		testRequestValidAndInvalid("departureDatesMustBeInTheFuture",
				request -> {
					OffsetDateTime now = OffsetDateTime.now();
					for (Leg leg : request.getTransportLegs()) {
						if (leg.getStage() == TransportStageType.MainCarriage) {
							Location startLocation = leg.getStartLocation();
							if (startLocation == null) {
								startLocation = Location.builder().locationType(LocationType.PlaceOfDelivery).build();
								leg.setStartLocation(startLocation);
							}
							List<LocationDate> locationDates = CollectionSupport.list(
									new LocationDate(LocationDateType.EstimatedDepartureDate, now.minusDays(18).toLocalDateTime()));
							startLocation.setLocationDates(locationDates);
						}
					}
					for (Location location : request.getTransactionLocations()) {
						if (location.getLocationType() == LocationType.PlaceOfReceipt) {
							location.setLocationDates(CollectionSupport.list(
									new LocationDate(LocationDateType.EarliestDepartureDate, now.minusDays(18).toLocalDateTime())));
						}
					}
				}, 
				request -> {
					OffsetDateTime now = OffsetDateTime.now();
					for (Leg leg : request.getTransportLegs()) {
						Location startLocation = leg.getStartLocation();
						if (startLocation != null) {
							startLocation.setLocationDates(null);
						}
					}
					for (Location location : request.getTransactionLocations()) {
						if (location.getLocationType() == LocationType.PlaceOfReceipt) {
							location.setLocationDates(CollectionSupport.list(
									new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(1).toLocalDateTime())));
						}
						if (location.getLocationType() == LocationType.PlaceOfDelivery) {
							location.setLocationDates(CollectionSupport.list(
									new LocationDate(LocationDateType.LatestDeliveryDate, now.plusDays(2).toLocalDateTime())));
						}
					}

				});
	}

	private void testRequestValidAndInvalid(String ruleName, Consumer<BookingRequestContract> invalidFn, Consumer<BookingRequestContract> validFn) throws Exception {
		testRequestValidAndInvalid(ruleName, invalidFn, validFn, null);
	}

	@SuppressWarnings("rawtypes")
	private void testRequestValidAndInvalid(String ruleName, Consumer<BookingRequestContract> invalidFn, Consumer<BookingRequestContract> validFn, CarrierRuleParameters params) throws Exception {
		
		CarrierRule rule = null;
		
		try {
			
			rule = createRuleIfNecessary(ruleName, params);
			
			User booker = Mockito.mock(User.class);
			Mockito.when(booker.getCompanyId()).thenReturn(999999);

			BookingService bookingService = getInstance(BookingService.class);

			// valid request; use the supplied function to modify the 
			// request so that rule is triggered and passes 
			BookingRequestContract req0 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
			validFn.accept(req0);
			req0.setChannel(Channel.WEB);
			
			try {
				BookingResult res0 = bookingService.request(booker, req0, null);
				Assert.assertNotNull(res0);
				Assert.assertEquals(res0.getDisposition(), BookingDisposition.APPLIED);
			}
			catch (BookingValidationException e) {
				Assert.fail(e.getErrors().stream().map(x -> x.getMessage()).collect(Collectors.joining(",")));
			}


			// invalid request; use the supplied function to
			// deform the request so that the rule is triggered and fails.  
			BookingRequestContract req1 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
			invalidFn.accept(req1);
			req1.setChannel(Channel.WEB);

			try {
				bookingService.request(booker, req1, null);
				Assert.fail();
			}
			catch (BookingValidationException e) {
				logger.info(String.format("Received expected error(s) for rule %s: %s", ruleName, e.getErrors().stream().map(x -> x.getCode()).collect(Collectors.joining(","))));
				List<ValidationError> errors = e.getErrors();
				Assert.assertNotNull(errors);
				Assert.assertFalse(errors.isEmpty());
			}

		}
		finally {
			
			deleteRuleIfNecessary(rule);
		}
 
	}
	
	@Test(groups = "integration")
	public void testRuleWithNoConditionsFiresAlways() throws Exception {
		CarrierRule rule = null;
		try {

			rule = createRuleIfNecessary("hsCodeRequired", Collections.emptyList(), null);
			
			User booker = Mockito.mock(User.class);
			Mockito.when(booker.getCompanyId()).thenReturn(999994);

			BookingService bookingService = getInstance(BookingService.class);

			
			// invalid request; use the supplied function to
			// deform the request so that the rule is triggered and fails.  
			BookingRequestContract req1 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
			req1.setChannel(Channel.WEB);
			req1.calcPackageDetails().forEach(x -> x.setGoodsClassificationValue(null));
			
			try {
				bookingService.request(booker, req1, null);
				Assert.fail();
			}
			catch (BookingValidationException e) {
				logger.info(String.format("Received expected error(s) for rule %s: %s", "hsCodeRequired", e.getErrors().stream().map(x -> x.getCode()).collect(Collectors.joining(","))));
				List<ValidationError> errors = e.getErrors();
				Assert.assertNotNull(errors);
				Assert.assertFalse(errors.isEmpty());
				Assert.assertTrue(errors.stream().filter(x -> OptionalValidations.ERROR_201228.equals(x.getCode())).findFirst().isPresent());
			}

		}
		finally {
			deleteRuleIfNecessary(rule);
		}
	}

	@Test(groups = { "integration" })
	public void testTransportModeRequiredForPreOrOnCarriageLegs() throws Exception {
		testRequestValidAndInvalid("transportModeRequiredForPreOrOnCarriageLegs",
				request -> {}, // request.json is already missing a mode on the pre-carriage leg
				request -> {
					for (Leg leg : request.getTransportLegs()) {
						if (leg.getStage() == TransportStageType.PreCarriage) {
							leg.setMode(TransportModeType.InlandWaterTransport);
						}
					}
				});
	}

	@Test(groups = { "integration" })
	public void testRequestWithSpecificChargesRequired() throws Exception {
		testRequestValidAndInvalid("specificChargeTypesRequired",
				request -> {}, // no changes required, request is missing charges
				request -> {
					Optional<TransactionParty> shipper = request.getSinglePartyOfType(PartyRole.Booker);
					shipper.ifPresent(x -> x.getCharges().add(Charge.builder().paymentTerm(PaymentTermType.Collect).chargeType(ChargeType.OriginTerminalHandling).build()));
					shipper.ifPresent(x -> x.getCharges().add(Charge.builder().paymentTerm(PaymentTermType.Collect).chargeType(ChargeType.DestinationTerminalHandling).build()));
					shipper.ifPresent(x -> x.getCharges().add(Charge.builder().paymentTerm(PaymentTermType.Collect).chargeType(ChargeType.OceanFreight).build()));
				},
				CarrierRuleParameters.builder().chargeTypes(CollectionSupport.list(ChargeType.OceanFreight, ChargeType.OriginTerminalHandling, ChargeType.DestinationTerminalHandling)).build());
	}

}
