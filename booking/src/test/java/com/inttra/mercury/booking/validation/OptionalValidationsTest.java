package com.inttra.mercury.booking.validation;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.ModuleType;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.RuleParameters;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationServiceCacheImpl;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsServiceImpl;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.util.CollectionSupport;
import io.dropwizard.setup.Environment;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class OptionalValidationsTest {
	public static final String CARRIER_COMPANY_ID = "800000";

	@Test
	public void testContractOrTariffNumberRequired() {

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		
		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND };

		for (BookingState state : states) {

			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);
			Mockito.when(contract.getBookingStateValue()).thenCallRealMethod();

			ValidationContext context = Mockito.mock(ValidationContext.class);

			OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

			List<ValidationError<BookingRequestContract>> errors = optional.contractOrTariffNumberRequired(null, contract, context, null);

			Assert.assertNotNull(errors);
			Assert.assertEquals(errors.size(), 1);
			Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201202);

		}
		
	}
	
	@Test
	public void testContractOrTariffNumberRequiredMissingReferenceValue() {

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		
		BRReference ref = new BRReference();
		ref.setReferenceType(BRReferenceType.ContractNumber);
		
		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		Mockito.when(contract.getReferences()).thenReturn(CollectionSupport.list(ref));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());
		
		List<ValidationError<BookingRequestContract>> errors = optional.contractOrTariffNumberRequired(null, contract, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201202);

	}
	
	@Test
	public void testContractOrTariffNumberRequiredBothPresent() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		BRReference ref1 = new BRReference();
		ref1.setReferenceType(BRReferenceType.ContractNumber);
		ref1.setReferenceValue(TestSupport.genRandomString("CONTRACT_NUMBER_"));

		BRReference ref2 = new BRReference();
		ref2.setReferenceType(BRReferenceType.FreightTariffNumber);
		ref2.setReferenceValue(TestSupport.genRandomString("FREIGHT_TARIFF_NUMBER_"));
		
		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		Mockito.when(contract.getReferences()).thenReturn(CollectionSupport.list(ref1, ref2));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());
		
		List<ValidationError<BookingRequestContract>> errors = optional.contractOrTariffNumberRequired(null, contract, context, null);
		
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
		goodsGrossWeight.setWeightValue("10.0");

		PackageDetails packageDetails0 = new PackageDetails();
		packageDetails0.setPackageType(PackageType.OUTER);
		packageDetails0.setGoodsGrossWeight(goodsGrossWeight);
		
		Assert.assertTrue(OptionalValidations.checkWeight(packageDetails0));
		
		// PackageType.SINGLELINE
		packageDetails0.setPackageType(PackageType.SINGLELINE);
		Assert.assertTrue(OptionalValidations.checkWeight(packageDetails0));
		
		// empty weight
		goodsGrossWeight.setWeightValue("");
		Assert.assertFalse(OptionalValidations.checkWeight(packageDetails0));
		
		// no weight
		PackageDetails packageDetails1 = new PackageDetails();
		packageDetails1.setPackageType(PackageType.OUTER);
		
		Assert.assertFalse(OptionalValidations.checkWeight(packageDetails1));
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
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND };

		for (BookingState state : states) {

			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);
			Mockito.when(contract.getBookingStateValue()).thenCallRealMethod();

			PackageDetails packageDetails = new PackageDetails();
			packageDetails.setPackageType(PackageType.OUTER);
			packageDetails.setLineNumber(12345);
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(packageDetails));

			ValidationContext context = Mockito.mock(ValidationContext.class);
			Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

			OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

			List<ValidationError<BookingRequestContract>> errors = optional.cargoWeightRequired(null, contract, context, null);

			Assert.assertNotNull(errors);
			Assert.assertEquals(errors.size(), 1);
			Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201229);

			errors.get(0).calcMessage(contract, context);
			Assert.assertTrue(errors.get(0).getMessage().contains("12345"));
		
		}
	}

	@Test
	public void testCargoWeightRequiredWarning() {

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND };

		for (BookingState state : states) {

			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);
			Mockito.when(contract.getBookingStateValue()).thenCallRealMethod();

			PackageDetails packageDetails = new PackageDetails();
			packageDetails.setPackageType(PackageType.OUTER);
			packageDetails.setLineNumber(12345);
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(packageDetails));

			ValidationContext context = Mockito.mock(ValidationContext.class);
			Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

			OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

			List<ValidationError<BookingRequestContract>> errors = optional.cargoWeightRequired(null, contract, context, ValidationType.WARNING.getValidationType());

			Assert.assertNotNull(errors);
			Assert.assertEquals(errors.size(), 1);
			Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201229);
			Assert.assertTrue(errors.get(0).getValidationType().equalsIgnoreCase(ValidationType.WARNING.getValidationType()));
		}
	}

	@Test
	public void testCheckHsCode() {
		
		// Schedule B
		
		PackageDetails packageDetails0 = new PackageDetails();
		
		packageDetails0.setGoodsClassificationType(GoodsClassificationType.SchedB);
		packageDetails0.setGoodsClassificationValue("SomeValue");
		
		Assert.assertTrue(OptionalValidations.checkHsCode(packageDetails0));
		
		// WCO

		PackageDetails packageDetails1 = new PackageDetails();

		packageDetails1.setGoodsClassificationType(GoodsClassificationType.WCO);
		packageDetails1.setGoodsClassificationValue("SomeValue");

		Assert.assertTrue(OptionalValidations.checkHsCode(packageDetails1));

		// type no value
		
		PackageDetails packageDetails2 = new PackageDetails();
		packageDetails2.setGoodsClassificationType(GoodsClassificationType.WCO);

		Assert.assertFalse(OptionalValidations.checkHsCode(packageDetails2));
		
		// value no type
		PackageDetails packageDetails3 = new PackageDetails();
		packageDetails3.setGoodsClassificationValue("SomeValue");

		Assert.assertFalse(OptionalValidations.checkHsCode(packageDetails3));

	}
	
	@Test
	public void testHsCodeRequired() {

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND };

		for (BookingState state : states) {

			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);
			Mockito.when(contract.getBookingStateValue()).thenCallRealMethod();

			PackageDetails packageDetails = new PackageDetails();
			packageDetails.setLineNumber(12345);
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(packageDetails));

			ValidationContext context = Mockito.mock(ValidationContext.class);
			Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

			OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

			List<ValidationError<BookingRequestContract>> errors = optional.hsCodeRequired(null, contract, context, null);

			Assert.assertNotNull(errors);
			Assert.assertEquals(errors.size(), 1);
			Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201228);

			errors.get(0).calcMessage(contract, context);
			Assert.assertTrue(errors.get(0).getMessage().contains("12345"));

		}
	}

	private Equipment newEquipmentWithHaulagePoint(List<HaulageDate> haulageDates) {
		Equipment equipment0 = new Equipment();
		EquipmentHaulage haulage0 = new EquipmentHaulage();
		HaulagePoint point0 = new HaulagePoint(
				TransactionParty.builder().partyRole(String.valueOf(PartyRole.ShipFrom)).build(),
				haulageDates);
		haulage0.setPoints(CollectionSupport.list(point0));
		equipment0.setHaulage(haulage0);
		return equipment0;
	}
	
	@Test
	public void testEmptyPositioningDateRequiredWithShipFromValid() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		Equipment equipment0 = newEquipmentWithHaulagePoint(
				CollectionSupport.list(new HaulageDate(LocalDateTime.now(), HaulageDateType.EmptyPositioningDate)));
		
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setEquipments(CollectionSupport.list(equipment0));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.emptyPositioningDateRequiredWithShipFrom(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());
	}

	@Test
	public void testFullPickUpDateTimeRequiredWithShipFromValid() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		Equipment equipment0 = newEquipmentWithHaulagePoint(
				CollectionSupport.list(new HaulageDate(LocalDateTime.now(), HaulageDateType.FullPickUpDateTime)));
		
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setEquipments(CollectionSupport.list(equipment0));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.fullPickUpDateTimeRequiredWithShipFrom(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());
	}

	@Test
	public void testEmptyPositioningDateRequiredWithShipFromInvalid() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		Equipment equipment0 = newEquipmentWithHaulagePoint(Collections.emptyList());

		Equipment equipment1 = newEquipmentWithHaulagePoint(
				CollectionSupport.list(new HaulageDate(LocalDateTime.now(), HaulageDateType.EmptyPickupDate)));

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.emptyPositioningDateRequiredWithShipFrom(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 2);
		Assert.assertTrue(errors.stream().allMatch(x -> x.getCode().equals(OptionalValidations.ERROR_201232)));
	}

	@Test
	public void testFullPickUpDateTimeRequiredWithShipFromInvalid() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		Equipment equipment0 = newEquipmentWithHaulagePoint(Collections.emptyList());

		Equipment equipment1 = newEquipmentWithHaulagePoint(
				CollectionSupport.list(new HaulageDate(LocalDateTime.now(), HaulageDateType.EmptyPickupDate)));

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.fullPickUpDateTimeRequiredWithShipFrom(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 2);
		Assert.assertTrue(errors.stream().allMatch(x -> x.getCode().equals(OptionalValidations.ERROR_201233)));
	}
	
	@Test
	public void testBookingOfficeRequiredValid() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setTransactionLocations(CollectionSupport.list(TestSupport.genRandomLocation(LocationType.BookingOffice)));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.bookingOfficeRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());

	}

	@Test
	public void testContractPartyRequiredValid() {

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setParties(CollectionSupport.list(TransactionParty.builder()
				.partyRole(PartyRole.ContractParty.name())
				.partyINTTRACompanyId("999999")
				.build()));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.contractPartyRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());

	}


	@Test
	public void testBookingOfficeRequiredInvalid() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.bookingOfficeRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertTrue(errors.stream().allMatch(x -> x.getCode().equals(OptionalValidations.ERROR_201236)));

	}

	@Test
	public void testConsistentTemperatureSettingsRequired() {

		String reeferTypeCode = TestSupport.genRandomString("REEFER_");
		String hybridTypeCode = TestSupport.genRandomString("HYBRID_");
		String notControlledTypeCode = TestSupport.genRandomString("NOT_CONTROLLED_");

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		Mockito.when(referenceDataService.getContainersByTypeCategory(
				Mockito.eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER, 
				ContainerType.TYPE_CATEGORY_HYBRID))))
				.thenReturn(CollectionSupport.list(
						ContainerType.builder().typeCode(reeferTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build(),
						ContainerType.builder().typeCode(hybridTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_HYBRID).build()));

		Equipment equipment0 = new Equipment();
		equipment0.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());
		equipment0.setTemperature(new Temperature(TemperatureType.CEL, "34.0"));
		
		Equipment equipment1 = new Equipment();
		equipment1.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(hybridTypeCode).build());
		equipment1.setTemperature(new Temperature(TemperatureType.CEL, "34.0"));

		Equipment equipment2 = new Equipment();
		equipment2.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(notControlledTypeCode).build());
		equipment2.setTemperature(new Temperature(TemperatureType.CEL, "999.0"));

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);

		contract.setEquipments(CollectionSupport.list(equipment0, equipment1, equipment2));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.consistentTemperatureSettingsRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());
	}

	@Test
	public void testConsistentTemperatureSettingsRequiredOneNonActive() {

		String reeferTypeCode = TestSupport.genRandomString("REEFER_");
		String hybridTypeCode = TestSupport.genRandomString("HYBRID_");
		String notControlledTypeCode = TestSupport.genRandomString("NOT_CONTROLLED_");

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		Mockito.when(referenceDataService.getContainersByTypeCategory(
				Mockito.eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER,
				ContainerType.TYPE_CATEGORY_HYBRID))))
				.thenReturn(CollectionSupport.list(
						ContainerType.builder().typeCode(reeferTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build(),
						ContainerType.builder().typeCode(hybridTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_HYBRID).build()));

		Equipment equipment0 = new Equipment();
		equipment0.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());
		equipment0.setTemperature(new Temperature(TemperatureType.CEL, "34.0"));

		Equipment equipment1 = new Equipment();
		equipment1.setNonActiveReefer(true);
		equipment1.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(hybridTypeCode).build());

		Equipment equipment2 = new Equipment();
		equipment2.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());
		equipment2.setTemperature(new Temperature(TemperatureType.CEL, "34.0"));

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);

		contract.setEquipments(CollectionSupport.list(equipment0, equipment1, equipment2));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.consistentTemperatureSettingsRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_200617);
	}
	
	@Test
	public void testConsistentTemperatureSettingsRequiredInvalid() {

		String reeferTypeCode = TestSupport.genRandomString("REEFER_");
		String hybridTypeCode = TestSupport.genRandomString("HYBRID_");

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		Mockito.when(referenceDataService.getContainersByTypeCategory(
				Mockito.eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER, 
				ContainerType.TYPE_CATEGORY_HYBRID))))
				.thenReturn(CollectionSupport.list(
						ContainerType.builder().typeCode(reeferTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build(),
						ContainerType.builder().typeCode(hybridTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_HYBRID).build()));

		Equipment equipment0 = new Equipment();
		equipment0.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());
		equipment0.setTemperature(new Temperature(TemperatureType.CEL, "34.0"));
		
		Equipment equipment1 = new Equipment();
		equipment1.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(hybridTypeCode).build());
		equipment1.setTemperature(new Temperature(TemperatureType.CEL, "125.0"));

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);

		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.consistentTemperatureSettingsRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_200617);
	}
	
	@Test
	public void testConsistentTemperatureSettingsRequiredInvalidOneNull() {
		
		String reeferTypeCode = TestSupport.genRandomString("REEFER_");
		String hybridTypeCode = TestSupport.genRandomString("HYBRID_");

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		Mockito.when(referenceDataService.getContainersByTypeCategory(
				Mockito.eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER, 
				ContainerType.TYPE_CATEGORY_HYBRID))))
				.thenReturn(CollectionSupport.list(
						ContainerType.builder().typeCode(reeferTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build(),
						ContainerType.builder().typeCode(hybridTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_HYBRID).build()));

		Equipment equipment0 = new Equipment();
		equipment0.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());
		
		Equipment equipment1 = new Equipment();
		equipment1.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(hybridTypeCode).build());
		equipment1.setTemperature(new Temperature(TemperatureType.CEL, "125.0"));

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);

		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.consistentTemperatureSettingsRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_200617);
	}

	@Test
	public void testConsistentTemperatureSettingsRequiredValidOneNOP() {

		String reeferTypeCode = TestSupport.genRandomString("REEFER_");
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		Mockito.when(referenceDataService.getContainersByTypeCategory(
				Mockito.eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER,
						ContainerType.TYPE_CATEGORY_HYBRID))))
				.thenReturn(CollectionSupport.list(
						ContainerType.builder().typeCode(reeferTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build()));

		Equipment equipment0 = new Equipment();
		equipment0.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);

		contract.setEquipments(CollectionSupport.list(equipment0));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.consistentTemperatureSettingsRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);
	}

	@Test
	public void testConsistentTemperatureSettingsRequiredValidMultipleNOP() {

		String reeferTypeCode = TestSupport.genRandomString("REEFER_");
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		Mockito.when(referenceDataService.getContainersByTypeCategory(
				Mockito.eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER,
						ContainerType.TYPE_CATEGORY_HYBRID))))
				.thenReturn(CollectionSupport.list(
						ContainerType.builder().typeCode(reeferTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build()));

		Equipment equipment0 = new Equipment();
		equipment0.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());

		Equipment equipment1 = new Equipment();
		equipment0.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);

		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.consistentTemperatureSettingsRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);
	}

	@Test
	public void testNoDecimalsAllowedInTemperatureSettingsEquipment() {
		
		String reeferTypeCode = TestSupport.genRandomString("REEFER_");
		String hybridTypeCode = TestSupport.genRandomString("HYBRID_");

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		Mockito.when(referenceDataService.getContainersByTypeCategory(
				Mockito.eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER, 
				ContainerType.TYPE_CATEGORY_HYBRID))))
				.thenReturn(CollectionSupport.list(
						ContainerType.builder().typeCode(reeferTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build(),
						ContainerType.builder().typeCode(hybridTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_HYBRID).build()));

		Equipment equipment0 = new Equipment();
		equipment0.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());
		
		Equipment equipment1 = new Equipment();
		equipment1.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(hybridTypeCode).build());
		equipment1.setTemperature(new Temperature(TemperatureType.CEL, "125.0"));
		
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService, Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.noDecimalsAllowedInTemperatureSettings(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201999);

	}

	@Test
	public void testNoDecimalsAllowedInTemperatureSettingsDangerousGoods() {
		
		DangerousGoods danger0 = new DangerousGoods();
		danger0.setShipmentFlashpoint("212");
		
		PackageDetails package0 = new PackageDetails();
		package0.setDangerousGoods(CollectionSupport.list(danger0));

		DangerousGoods danger1 = new DangerousGoods();
		danger1.setShipmentFlashpoint("315.0");
		
		PackageDetails package1 = new PackageDetails();
		package1.setDangerousGoods(CollectionSupport.list(danger1));

		List<PackageDetails> packageDetails = CollectionSupport.list(package0, package1);
		
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setPackageDetails(packageDetails);
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.noDecimalsAllowedInTemperatureSettings(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201999);
	}
	
	@Test
	public void testEmergencyDangerousGoodsContactRequired() {
		
		// name, phone -- OK
		PackageDetails packageDetails0 = new PackageDetails();
		DangerousGoods dangerousGoods0 = new DangerousGoods();
		dangerousGoods0.setContacts(CollectionSupport.list(Contact.builder()
				.name(TestSupport.genRandomString("CONTACT_"))
				.contactType(ContactType.EmergencyDangerousGoodsContact)
				.phones(CollectionSupport.list(TestSupport.genRandomString("PHONE_")))
				.build()));
		packageDetails0.setDangerousGoods(CollectionSupport.list(dangerousGoods0));
		packageDetails0.setLineNumber(1);
		
		// no name, phone
		PackageDetails packageDetails1 = new PackageDetails();
		DangerousGoods dangerousGoods1 = new DangerousGoods();
		dangerousGoods1.setContacts(CollectionSupport.list(Contact.builder()
				.contactType(ContactType.EmergencyDangerousGoodsContact)
				.phones(CollectionSupport.list(TestSupport.genRandomString("PHONE_")))
				.build()));
		packageDetails1.setDangerousGoods(CollectionSupport.list(dangerousGoods1));
		packageDetails1.setLineNumber(2);
		
		// name, no phone
		PackageDetails packageDetails2 = new PackageDetails();
		DangerousGoods dangerousGoods2 = new DangerousGoods();
		dangerousGoods2.setContacts(CollectionSupport.list(Contact.builder()
				.name(TestSupport.genRandomString("CONTACT_"))
				.contactType(ContactType.EmergencyDangerousGoodsContact)
				.build()));
		packageDetails2.setDangerousGoods(CollectionSupport.list(dangerousGoods2));
		packageDetails2.setLineNumber(3);

		// no name, no phone
		PackageDetails packageDetails3 = new PackageDetails();
		DangerousGoods dangerousGoods3 = new DangerousGoods();
		packageDetails3.setDangerousGoods(CollectionSupport.list(dangerousGoods3));
		packageDetails3.setLineNumber(4);

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setPackageDetails(CollectionSupport.list(packageDetails0, packageDetails1, packageDetails2, packageDetails3));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		
		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.emergencyDangerousGoodsContactRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 3);

		errors.forEach(x -> x.calcMessage(contract, context));
		
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201227);
		Assert.assertTrue(errors.get(0).getMessage().endsWith("cargo item number 2."));
		
		Assert.assertEquals(errors.get(1).getCode(), OptionalValidations.ERROR_201227);
		Assert.assertTrue(errors.get(1).getMessage().endsWith("cargo item number 3."));

		Assert.assertEquals(errors.get(2).getCode(), OptionalValidations.ERROR_201227);
		Assert.assertTrue(errors.get(2).getMessage().endsWith("cargo item number 4."));

	}
	
	@Test
	public void testLocalizedResources() {
		List<Locale> locales = CollectionSupport.list(
				new Locale("es"), new Locale("fr"), new Locale("ja"), new Locale("pt", "br"),
				new Locale("tr"), new Locale("zh", "cn"), new Locale("zh", "tw"));
		List<String> messageKeys = CollectionSupport.list(
				OptionalValidations.ERROR_200617, OptionalValidations.ERROR_201202, OptionalValidations.ERROR_201227,
				OptionalValidations.ERROR_201228, OptionalValidations.ERROR_201229, OptionalValidations.ERROR_201232,
				OptionalValidations.ERROR_201233, OptionalValidations.ERROR_201236, OptionalValidations.ERROR_201999);
		for (String messageKey : messageKeys) {
			String defaultMessage = OptionalValidations.messages.getString(messageKey);
			for (Locale locale : locales) {
				String message = OptionalValidations.messages.getString(messageKey, locale);
				Assert.assertNotNull(message);
				// test that it isn't picking up an english bundle for the supported languages
				Assert.assertNotEquals(message, defaultMessage, String.format("%s in %s", messageKey, locale));
			}
		}
	}

	@Test
	public void testBasicFreightOriginAndDestinationChargesRequiredAllPresent() {

		BookingRequestContract reqGood = new BookingRequestContract();
		
		List<Charge> charges = CollectionSupport.list(Charge.builder().chargeType(ChargeType.OceanFreight).build(),
				Charge.builder().chargeType(ChargeType.OriginTerminalHandling).build(),
				Charge.builder().chargeType(ChargeType.DestinationTerminalHandling).build());
		
		reqGood.addTransactionParty(TransactionParty.builder().charges(charges).build());
		reqGood.addTransactionLocation(Location.builder().country(Country.builder().countryName("Brazil").build()).build());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		List<ValidationError<BookingRequestContract>> errors = optional.basicFreightOriginAndDestinationChargesRequired(null, reqGood, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void testBasicFreightOriginAndDestinationChargesRequiredOneMissing() {

		BookingRequestContract reqBad = new BookingRequestContract();
		
		TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyName1("MSC").build();
		
		List<Charge> charges = CollectionSupport.list(Charge.builder().chargeType(ChargeType.OceanFreight).build(),
				Charge.builder().chargeType(ChargeType.DestinationTerminalHandling).build());
		
		reqBad.addTransactionParty(TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyName1("ROSE CONTAINER").charges(charges).build());
		reqBad.addTransactionLocation(Location.builder().locationType(LocationType.PlaceOfReceipt).country(Country.builder().countryName("Brazil").build()).build());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		Mockito.when(context.getCarrier()).thenReturn(carrier);
		Mockito.when(context.getTransactionLocationAddInfoList()).thenReturn(
				CollectionSupport.set(LocationAdditionalInfo.builder()
						.locationType(LocationType.PlaceOfReceipt)
						.country(com.inttra.mercury.booking.networkservices.geography.model.Country.builder().standardName("Brazil").build())
						.build()));

		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		List<ValidationError<BookingRequestContract>> errors = optional.basicFreightOriginAndDestinationChargesRequired(null, reqBad, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_233176);
		errors.get(0).calcMessage(reqBad, context);
		Assert.assertTrue(errors.get(0).getMessage().contains("Brazil"));
		Assert.assertTrue(errors.get(0).getMessage().contains("MSC"));
	}

	@Test
	public void testDepartureDatesMustBeInTheFutureNoDates() {

		BookingRequestContract request = new BookingRequestContract();

		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);

		List<ValidationError<BookingRequestContract>> errors = optional.departureDatesMustBeInTheFuture(null, request, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());
		
	}
		
	@Test
	public void testDepartureDatesMustBeInTheFutureAllValid() {
		
		BookingRequestContract request = new BookingRequestContract();
		
		OffsetDateTime now = OffsetDateTime.now();
		
		List<Leg> legs = CollectionSupport.list(
				Leg.builder()
				.stage(TransportStageType.PreCarriage)
				.startLocation(Location.builder()
						.locationDates(CollectionSupport.list(
								new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(10).toLocalDateTime()),
								new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(10).toLocalDateTime())
								))
						.build())
				.build(),
				Leg.builder()
				.stage(TransportStageType.OnCarriage)
				.startLocation(Location.builder()
						.locationDates(CollectionSupport.list(
								new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(12).toLocalDateTime()),
								new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(12).toLocalDateTime())
								))
						.build())
				.build(),
				Leg.builder()
				.stage(TransportStageType.MainCarriage)
				.startLocation(Location.builder()
						.locationDates(CollectionSupport.list(
								new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(18).toLocalDateTime()),
								new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(18).toLocalDateTime())
								))
						.build())
				.build());
				
		request.setTransportLegs(legs);
				
		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);

		List<ValidationError<BookingRequestContract>> errors = optional.departureDatesMustBeInTheFuture(null, request, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());

	}
	
	@Test
	public void testDepartureDatesMustBeInTheFuture() {

		BookingRequestContract request = new BookingRequestContract();

		TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyName1("MSC").build();

		OffsetDateTime now = OffsetDateTime.now();
		
		List<Leg> legs = CollectionSupport.list(
				Leg.builder()
				.stage(TransportStageType.PreCarriage)
				.startLocation(Location.builder()
						.locationDates(CollectionSupport.list(
								new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(10).toLocalDateTime()),
								new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(10).toLocalDateTime())
								))
						.build())
				.build(),
				Leg.builder()
				.stage(TransportStageType.OnCarriage)
				.startLocation(Location.builder()
						.locationDates(CollectionSupport.list(
								new LocationDate(LocationDateType.EstimatedDepartureDate, now.toLocalDateTime())))
						.build())
				.build(),
				Leg.builder()
				.stage(TransportStageType.MainCarriage)
				.startLocation(Location.builder()
						.locationDates(CollectionSupport.list(
								new LocationDate(LocationDateType.EstimatedDepartureDate, now.plusDays(18).toLocalDateTime()),
								new LocationDate(LocationDateType.EarliestDepartureDate, now.plusDays(18).toLocalDateTime())
								))
						.build())
				.build());
				
		request.setTransportLegs(legs);
		
		Location placeOfReceipt = Location.builder()
				.locationType(LocationType.PlaceOfReceipt)
				.locationDates(CollectionSupport.list(
						new LocationDate(LocationDateType.EarliestDepartureDate, now.toLocalDateTime())))
				.build();
				
		request.setTransactionLocations(CollectionSupport.list(placeOfReceipt));
		
		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		Mockito.when(context.getCarrier()).thenReturn(carrier);

		List<ValidationError<BookingRequestContract>> errors = optional.departureDatesMustBeInTheFuture(null, request, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 2);
		Assert.assertTrue(errors.stream().allMatch(x -> OptionalValidations.ERROR_233177.equals(x.getCode())));

		errors.get(0).calcMessage(request, context);
		Assert.assertTrue(errors.get(0).getMessage().contains("MSC"));
		Assert.assertTrue(errors.get(0).getMessage().contains("ETD"));

		errors.get(1).calcMessage(request, context);
		Assert.assertTrue(errors.get(1).getMessage().contains("MSC"));
		Assert.assertTrue(errors.get(1).getMessage().contains("Earliest Departure Date"));

	}
	
	
	@Test
	public void testTransportModeRequiredForPreOrOnCarriageLegs() {
		
		BookingRequestContract request = new BookingRequestContract();

		TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyName1("MSC").build();

		OffsetDateTime now = OffsetDateTime.now();
		
		List<Leg> legs = CollectionSupport.list(
				Leg.builder()
				.stage(TransportStageType.PreCarriage)
				.mode(TransportModeType.RailTransport)
				.sequenceNumber("1")
				.build(),
				Leg.builder()
				.stage(TransportStageType.PreCarriage) // omit sequence number for this one
				.build(),
				Leg.builder()
				.stage(TransportStageType.OnCarriage)
				.build(),
				Leg.builder()
				.stage(TransportStageType.OnCarriage)
				.mode(TransportModeType.MaritimeTransport)
				.sequenceNumber("4")
				.build(),
				Leg.builder()
				.stage(TransportStageType.MainCarriage)
				.sequenceNumber("5")
				.build());
				
		request.setTransportLegs(legs);

		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		Mockito.when(context.getCarrier()).thenReturn(carrier);

		List<ValidationError<BookingRequestContract>> errors = optional.transportModeRequiredForPreOrOnCarriageLegs(null, request, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 2);

		errors.get(0).calcMessage(request, context);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_233178);
		Assert.assertEquals(errors.get(0).getMessage(), "MSC requires you to provide Transport Mode for Pre Carriage leg 2.");
		
		errors.get(1).calcMessage(request, context);
		Assert.assertEquals(errors.get(1).getCode(), OptionalValidations.ERROR_233179);
		Assert.assertEquals(errors.get(1).getMessage(), "MSC requires you to provide Transport Mode for On Carriage leg 1.");

	}
	
	@Test
	public void testSpecificChargeTypesRequiredSomeMissing() throws Exception {
		
		BookingRequestContract request = new BookingRequestContract();

		TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyName1("MSC").build();

		TransactionParty booker = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyName1("Beluga").build();
		booker.setCharges(CollectionSupport.list(Charge.builder().chargeType(ChargeType.OceanFreight).build()));

		request.addTransactionParty(carrier);
		request.addTransactionParty(booker);
		
		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		Mockito.when(context.getCarrier()).thenReturn(carrier);
		Mockito.when(context.getBooker()).thenReturn(booker);

		RuleParameters params = new RuleParameters();
		params.setChargeTypes(CollectionSupport.list(ChargeType.OceanFreight, ChargeType.OriginTerminalHandling, ChargeType.DestinationTerminalHandling));
		
		List<ValidationError<BookingRequestContract>> errors = optional.specificChargeTypesRequired(params, request, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		
		errors.get(0).calcMessage(request, context);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_233181);
		Assert.assertEquals(errors.get(0).getMessage(), "MSC requires you to provide Basic Freight, Destination Port Charges, Origin Port Charges.");

	}

	@Test
	public void testSpecificChargeTypesRequiredAllPresent() throws Exception {
		
		BookingRequestContract request = new BookingRequestContract();

		TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyName1("MSC").build();

		TransactionParty booker = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyName1("Beluga").build();
		booker.setCharges(CollectionSupport.list(
				Charge.builder().chargeType(ChargeType.OceanFreight).build(),
				Charge.builder().chargeType(ChargeType.OriginTerminalHandling).build(),
				Charge.builder().chargeType(ChargeType.DestinationTerminalHandling).build()
				));
		
		request.addTransactionParty(carrier);
		request.addTransactionParty(booker);
		
		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		Mockito.when(context.getCarrier()).thenReturn(carrier);
		Mockito.when(context.getBooker()).thenReturn(booker);

		RuleParameters params = new RuleParameters();
		params.setChargeTypes(CollectionSupport.list(ChargeType.OceanFreight, ChargeType.OriginTerminalHandling, ChargeType.DestinationTerminalHandling));
		
		List<ValidationError<BookingRequestContract>> errors = optional.specificChargeTypesRequired(params, request, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);
		
	}
	
	@Test
	public void testSpecificChargeTypesRequiredHandleAllChargesTypeSomeMissing() throws Exception {
		
		BookingRequestContract request = new BookingRequestContract();

		TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyName1("MSC").build();

		TransactionParty booker = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyName1("Beluga").build();
		booker.setCharges(CollectionSupport.list(
				Charge.builder().chargeType(ChargeType.OceanFreight).build(),
				Charge.builder().chargeType(ChargeType.OriginTerminalHandling).build(),
				Charge.builder().chargeType(ChargeType.DestinationTerminalHandling).build()
				));
		
		request.addTransactionParty(carrier);
		request.addTransactionParty(booker);
		
		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		Mockito.when(context.getCarrier()).thenReturn(carrier);
		Mockito.when(context.getBooker()).thenReturn(booker);

		RuleParameters params = new RuleParameters();
		params.setChargeTypes(CollectionSupport.list(ChargeType.AllCharges));
		
		List<ValidationError<BookingRequestContract>> errors = optional.specificChargeTypesRequired(params, request, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		
		errors.get(0).calcMessage(request, context);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_233181);
		Assert.assertEquals(errors.get(0).getMessage(), "MSC requires you to provide Additional Charges, Basic Freight, Destination Haulage Charges, Destination Port Charges, Origin Haulage Charges, Origin Port Charges.");
		
	}

	@Test
	public void testSpecificChargeTypesRequiredHandleAllChargesTypeAllPresent() throws Exception {
		
		BookingRequestContract request = new BookingRequestContract();

		TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyName1("MSC").build();

		TransactionParty booker = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyName1("Beluga").build();
		booker.setCharges(CollectionSupport.list(
				Charge.builder().chargeType(ChargeType.OceanFreight).build(),
				Charge.builder().chargeType(ChargeType.OriginTerminalHandling).build(),
				Charge.builder().chargeType(ChargeType.DestinationTerminalHandling).build(),
				Charge.builder().chargeType(ChargeType.OriginHaulage).build(),
				Charge.builder().chargeType(ChargeType.DestinationHaulage).build(),
				Charge.builder().chargeType(ChargeType.Additional).build()
				));
		
		request.addTransactionParty(carrier);
		request.addTransactionParty(booker);
		
		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		Mockito.when(context.getCarrier()).thenReturn(carrier);
		Mockito.when(context.getBooker()).thenReturn(booker);

		RuleParameters params = new RuleParameters();
		params.setChargeTypes(CollectionSupport.list(ChargeType.AllCharges));
		
		List<ValidationError<BookingRequestContract>> errors = optional.specificChargeTypesRequired(params, request, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);
		
	}

	@Test
	public void testSpecificChargeTypesRequiredButNoneConfigured() throws Exception {
		
		BookingRequestContract request = new BookingRequestContract();

		TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyName1("MSC").build();

		TransactionParty booker = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyName1("Beluga").build();
		booker.setCharges(CollectionSupport.list(
				Charge.builder().chargeType(ChargeType.OceanFreight).build(),
				Charge.builder().chargeType(ChargeType.OriginTerminalHandling).build(),
				Charge.builder().chargeType(ChargeType.Additional).build()
				));
		
		request.addTransactionParty(carrier);
		request.addTransactionParty(booker);
		
		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
		Mockito.when(context.getCarrier()).thenReturn(carrier);
		Mockito.when(context.getBooker()).thenReturn(booker);

		RuleParameters params = new RuleParameters();
		params.setChargeTypes(Collections.emptyList());
		
		List<ValidationError<BookingRequestContract>> errors = optional.specificChargeTypesRequired(params, request, context, null);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);
		
	}

	@Test
	public void testDangerousGoodsAndNonDangerousGoodsMustNotBeInSameBooking() {

		PackageDetails packageDetails0 = new PackageDetails();
		DangerousGoods dangerousGoods0 = new DangerousGoods();
		packageDetails0.setDangerousGoods(CollectionSupport.list(dangerousGoods0));

		PackageDetails packageDetails1 = new PackageDetails();

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setPackageDetails(CollectionSupport.list(packageDetails0, packageDetails1));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.dangerousGoodsAndNonDangerousGoodsMustNotBeInSameBooking(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);

		errors.forEach(x -> x.calcMessage(contract, context));

		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_233182);
		Assert.assertTrue(errors.get(0).getMessage().endsWith("all DG Cargos or All non-DG Cargos in a Booking."));

	}

	@Test
	public void validatePartyAddressWithOutAddress() {

		Address address = Address.builder().postalCode("1234").build();
		TransactionParty party = TransactionParty.builder()
				.partyRole(PartyRole.Shipper.name())
				.partyName1("MSC")
				.address(address)
				.build();
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setParties(CollectionSupport.list(party));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getCarrier()).thenReturn(party);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.partyAddressRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);

		errors.forEach(x -> x.calcMessage(contract, context));

		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_233181);
		Assert.assertEquals(errors.get(0).getMessage(),"MSC requires you to provide Shipper address.");

	}

	@Test
	public void validatePartyAddressWithAddress() {
		Address address = Address.builder().unstructuredAddress01("Big Street").build();
		TransactionParty party = TransactionParty.builder()
				.partyRole(PartyRole.Shipper.name())
				.partyName1("MSC")
				.address(address)
				.build();
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		contract.setParties(CollectionSupport.list(party));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getCarrier()).thenReturn(party);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(Mockito.mock(ReferenceDataService.class), Clock.systemUTC());

		List<ValidationError<BookingRequestContract>> errors = optional.partyAddressRequired(null, contract, context, null);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);
	}
	
	@Test
	public void testInnerPackageEmptyWeightShouldNotFail(){
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND};
		
		for(BookingState state : states){
			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);
			
			Weight goodsGrossWeight = new Weight();
			goodsGrossWeight.setWeightType(WeightType.KGM);
			goodsGrossWeight.setWeightValue("10.0");
			
			// 1st outer package weight
			PackageDetails outer1 = PackageDetails.builder()
				.packageType(PackageType.OUTER)
				.lineNumber(1)
				.typeCode(PackageTypeCodeType.EDI.name())
				.typeValue("CT")
				.goodsGrossWeight(goodsGrossWeight).build();
			
			// 2nd outer pack. has inner package. outer pack has weight
			PackageDetails outer2 = PackageDetails.builder()
				.packageType(PackageType.OUTER)
				.lineNumber(2)
				.typeCode(PackageTypeCodeType.EDI.name())
				.typeValue("CT")
				.goodsGrossWeight(goodsGrossWeight).build();
			
			// inner package having same line number as 2nd outer package.
			PackageDetails inner1 = PackageDetails.builder()
				.packageType(PackageType.INNER)
				.lineNumber(2)
				.inTypeCode(PackageTypeCodeType.EDI.name())
				.inTypeValue("BG")
				.inCount(3402)
				.goodsGrossWeight(goodsGrossWeight).build();
			
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			
			ValidationContext context = Mockito.mock(ValidationContext.class);
			Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
			
			OptionalValidations ov = new OptionalValidations(referenceDataService, Clock.systemUTC());
			
			List<ValidationError<BookingRequestContract>> warnings = ov.cargoWeightRequired(null, contract, context, ValidationType.WARNING.getValidationType());
			// no warnings, outer packs have weight assigned
			assertThat(warnings).isEmpty();
			
			// removing weight from Inner Pack does not matter
			inner1.setGoodsGrossWeight(null);
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			warnings = ov.cargoWeightRequired(null, contract, context, ValidationType.WARNING.getValidationType());
			// no warnings, inner pack not having weight is permissible
			assertThat(warnings.isEmpty());
			
			// problem if outer pack does not have weight
			outer2.setGoodsGrossWeight(null);
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			warnings = ov.cargoWeightRequired(null, contract, context, ValidationType.WARNING.getValidationType());
			// one warning for the outer pack not having assigned weight
			assertThat(warnings.size()).isEqualTo(1);
			assertThat(warnings.get(0).getCode()).isEqualTo(OptionalValidations.ERROR_201229);
			assertThat(warnings.get(0).getCargoLineNumber()).isEqualTo(2);
		}
		
	}
	
	@Test
	public void testOVCache() {
		
		Environment environment = Mockito.mock(Environment.class);
		when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));
		List<OptionalValidation> ovList = new ArrayList<>();
		OptionalValidation ov = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache").build();
		ovList.add(ov);
		
		OptionalValidationsServiceImpl ovServiceImpl = Mockito.mock(OptionalValidationsServiceImpl.class);
		when(ovServiceImpl.getOptionalValidations("800000")).thenReturn((ovList));
		
		ServiceCache<String, List<OptionalValidation>> ovCache = new LocalCacheModule(environment).provideOVCache(ovServiceImpl);
		
		OptionalValidationServiceCacheImpl cachingService = new OptionalValidationServiceCacheImpl(ovCache);
		
		// 1st call, no entry in cache, goes to Network
		List<OptionalValidation> result = cachingService.getOptionalValidations(CARRIER_COMPANY_ID);
		assertThat(result).isNotNull();
		assertThat(result.get(0)).isEqualTo(ov);
		assertThat(result.get(0).getRuleName()).isSameAs("testOVCache");
		verify(ovServiceImpl, times(1)).getOptionalValidations(CARRIER_COMPANY_ID);
		
		// Call again. This time served from Cache
		result = cachingService.getOptionalValidations(CARRIER_COMPANY_ID);
		assertThat(result).isNotNull();
		assertThat(result.get(0)).isEqualTo(ov);
		assertThat(result.get(0).getRuleName()).isSameAs("testOVCache");
		
		verifyNoMoreInteractions(ovServiceImpl);
		
	}
	
	@Test
	public void testGetOVListFromCache(){
		
		Environment environment = Mockito.mock(Environment.class);
		when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));
		List<OptionalValidation> ovList = new ArrayList<>();
		OptionalValidation ov1 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-1").build();
		OptionalValidation ov2 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-2").build();
		ovList.add(ov1);
		ovList.add(ov2);
		
		OptionalValidationsServiceImpl ovServiceImpl = Mockito.mock(OptionalValidationsServiceImpl.class);
		when(ovServiceImpl.getOptionalValidations(CARRIER_COMPANY_ID)).thenReturn((ovList));		
		
		ServiceCache<String, List<OptionalValidation>> ovCache = new LocalCacheModule(environment).provideOVCache(ovServiceImpl);
		
		OptionalValidationServiceCacheImpl cachingService = new OptionalValidationServiceCacheImpl(ovCache);
		
		Set<String> ruleNames = cachingService.listOptionalValidations(CARRIER_COMPANY_ID); 
		assertThat(ruleNames).isNotNull();
		assertThat(ruleNames).isNotEmpty();
		assertThat(ruleNames.size()).isEqualTo(2);
		verify(ovServiceImpl, times(1)).getOptionalValidations(CARRIER_COMPANY_ID);
	}
	
	@Test
	public void testEmptyListOVFromCache(){
		
		Environment environment = Mockito.mock(Environment.class);
		when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));
		List<OptionalValidation> ovList = new ArrayList<>();
		
		OptionalValidationsServiceImpl ovServiceImpl = Mockito.mock(OptionalValidationsServiceImpl.class);
		when(ovServiceImpl.getOptionalValidations(CARRIER_COMPANY_ID)).thenReturn((ovList));
		
		ServiceCache<String, List<OptionalValidation>> ovCache = new LocalCacheModule(environment).provideOVCache(ovServiceImpl);
		
		OptionalValidationServiceCacheImpl cachingService = new OptionalValidationServiceCacheImpl(ovCache);
		
		Set<String> ruleNames = cachingService.listOptionalValidations(CARRIER_COMPANY_ID);
		assertThat(ruleNames).isNotNull();
		assertThat(ruleNames).isEmpty();
		verify(ovServiceImpl, times(1)).getOptionalValidations(CARRIER_COMPANY_ID);
	}

	@Test
	public void testDGSNetweightRequired_NoDGSHasNetWeight(){
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND};

		for(BookingState state : states){
			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);

			Weight cargoNetWeight = new Weight();
			cargoNetWeight.setWeightType(WeightType.KGM);
			cargoNetWeight.setWeightValue("23.0");

			// 1st outer package weight
			PackageDetails outer1 = PackageDetails.builder()
					.packageType(PackageType.OUTER)
					.lineNumber(1)
					.typeCode(PackageTypeCodeType.EDI.name())
					.typeValue("CT")
					.goodsNetWeight(cargoNetWeight).build();

			// 2nd outer pack. has inner package. outer pack has weight
			PackageDetails outer2 = PackageDetails.builder()
					.packageType(PackageType.OUTER)
					.lineNumber(2)
					.typeCode(PackageTypeCodeType.EDI.name())
					.typeValue("CT")
					.goodsNetWeight(cargoNetWeight).build();

			// inner package having same line number as 2nd outer package.
			PackageDetails inner1 = PackageDetails.builder()
					.packageType(PackageType.INNER)
					.lineNumber(2)
					.inTypeCode(PackageTypeCodeType.EDI.name())
					.inTypeValue("BG")
					.inCount(3402)
					.goodsNetWeight(cargoNetWeight).build();

			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));

			ValidationContext context = Mockito.mock(ValidationContext.class);
			Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

			OptionalValidations ov = new OptionalValidations(referenceDataService, Clock.systemUTC());

			List<ValidationError<BookingRequestContract>> errors = ov.dgsNetWeightRequired(null, contract, context, ValidationType.WARNING.getValidationType());

			assertThat(errors).isEmpty();
		}
	}

	@Test
	public void testDGSNetweightRequired_DGSHasNetWeight(){
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND};

		for(BookingState state : states){
			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);

			Weight cargoNetWeight = new Weight();
			cargoNetWeight.setWeightType(WeightType.KGM);
			cargoNetWeight.setWeightValue("23.0");

			// 1st outer package weight
			PackageDetails outer1 = PackageDetails.builder()
					.packageType(PackageType.OUTER)
					.lineNumber(1)
					.typeCode(PackageTypeCodeType.EDI.name())
					.typeValue("CT")
					.goodsNetWeight(cargoNetWeight).build();

			// 2nd outer pack. has inner package. outer pack has weight
			PackageDetails outer2 = PackageDetails.builder()
					.packageType(PackageType.OUTER)
					.lineNumber(2)
					.typeCode(PackageTypeCodeType.EDI.name())
					.typeValue("CT")
					.goodsNetWeight(cargoNetWeight).build();

			// inner package having same line number as 2nd outer package.
			PackageDetails inner1 = PackageDetails.builder()
					.packageType(PackageType.INNER)
					.lineNumber(2)
					.inTypeCode(PackageTypeCodeType.EDI.name())
					.inTypeValue("BG")
					.inCount(3402)
					.goodsNetWeight(cargoNetWeight).build();

			DangerousGoods dgs = DangerousGoods.builder().code("XX").emsNumber("YY").emptyUncleanedReceptacle(true).
					shippingName("name").imoCode1("bb").build();

			List<DangerousGoods> dgsList = Arrays.asList(dgs);

			inner1.setDangerousGoods(dgsList);

			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));

			ValidationContext context = Mockito.mock(ValidationContext.class);
			Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

			OptionalValidations ov = new OptionalValidations(referenceDataService, Clock.systemUTC());

			List<ValidationError<BookingRequestContract>> errors = ov.dgsNetWeightRequired(null, contract, context, ValidationType.WARNING.getValidationType());

			assertThat(errors).isEmpty();
		}
	}


	@Test
	public void testDGSNetweightRequired_DGSNoNetWeight(){
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND};


		for(BookingState state : states){
			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);

			TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyName1("TEST11").build();

			contract.addTransactionParty(carrier);

			Weight cargoNetWeight = new Weight();
			cargoNetWeight.setWeightType(WeightType.KGM);
			cargoNetWeight.setWeightValue("23.0");

			// 1st outer package weight
			PackageDetails outer1 = PackageDetails.builder()
					.packageType(PackageType.OUTER)
					.lineNumber(1)
					.typeCode(PackageTypeCodeType.EDI.name())
					.typeValue("CT")
					.goodsNetWeight(cargoNetWeight).build();

			// 2nd outer pack. has inner package. outer pack has weight
			PackageDetails outer2 = PackageDetails.builder()
					.packageType(PackageType.OUTER)
					.lineNumber(2)
					.typeCode(PackageTypeCodeType.EDI.name())
					.typeValue("CT")
					.goodsNetWeight(cargoNetWeight).build();

			// inner package having same line number as 2nd outer package.
			PackageDetails inner1 = PackageDetails.builder()
					.packageType(PackageType.INNER)
					.lineNumber(2)
					.inTypeCode(PackageTypeCodeType.EDI.name())
					.inTypeValue("BG")
					.inCount(3402)
					.build();

			DangerousGoods dgs = DangerousGoods.builder().code("XX").emsNumber("YY").emptyUncleanedReceptacle(true).
					shippingName("name").imoCode1("bb").build();

			List<DangerousGoods> dgsList = Arrays.asList(dgs);

			inner1.setDangerousGoods(dgsList);

			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));


			ValidationContext context = Mockito.mock(ValidationContext.class);
			Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());
			Mockito.when(context.getCarrier()).thenReturn(carrier);

			OptionalValidations ov = new OptionalValidations(referenceDataService, Clock.systemUTC());
			List<ValidationError<BookingRequestContract>> errors = ov.dgsNetWeightRequired(null, contract, context, ValidationType.WARNING.getValidationType());

			assertThat(errors).isNotEmpty();
			assertThat(errors.get(0).getCode()).isEqualTo(OptionalValidations.ERROR_233183);
			errors.get(0).calcMessage(contract, context);
			Assert.assertTrue(errors.get(0).getMessage().contains("TEST11"));

		}
	}


	@Test
	public void testDGSNetweightRequired_NoDGSNoNetWeight(){
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND};

		for(BookingState state : states){
			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);

			Weight cargoNetWeight = new Weight();
			cargoNetWeight.setWeightType(WeightType.KGM);
			cargoNetWeight.setWeightValue("23.0");

			// 1st outer package weight
			PackageDetails outer1 = PackageDetails.builder()
					.packageType(PackageType.OUTER)
					.lineNumber(1)
					.typeCode(PackageTypeCodeType.EDI.name())
					.typeValue("CT")
					.goodsNetWeight(cargoNetWeight).build();

			// 2nd outer pack. has inner package. outer pack has weight
			PackageDetails outer2 = PackageDetails.builder()
					.packageType(PackageType.OUTER)
					.lineNumber(2)
					.typeCode(PackageTypeCodeType.EDI.name())
					.typeValue("CT")
					.goodsNetWeight(cargoNetWeight).build();

			// inner package having same line number as 2nd outer package.
			PackageDetails inner1 = PackageDetails.builder()
					.packageType(PackageType.INNER)
					.lineNumber(2)
					.inTypeCode(PackageTypeCodeType.EDI.name())
					.inTypeValue("BG")
					.inCount(3402)
					.build();


			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));

			ValidationContext context = Mockito.mock(ValidationContext.class);
			Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());


			OptionalValidations ov = new OptionalValidations(referenceDataService, Clock.systemUTC());

			List<ValidationError<BookingRequestContract>> errors = ov.dgsNetWeightRequired(null, contract, context, ValidationType.WARNING.getValidationType());

			assertThat(errors).isEmpty();

		}
	}
}
