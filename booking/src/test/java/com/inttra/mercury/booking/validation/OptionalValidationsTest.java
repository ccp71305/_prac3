package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OuterPackage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.util.CollectionSupport;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OptionalValidationsTest {

	@Test
	public void testContractOrTariffNumberRequired() {

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		
		BookingRequestStateType[] states = { BookingRequestStateType.BookingRequest, BookingRequestStateType.BookingAmendment };

		for (BookingRequestStateType state : states) {

			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			Mockito.when(contract.getBookingState()).thenReturn(state);
			Mockito.when(contract.getBookingStateValue()).thenCallRealMethod();

			ValidationContext context = Mockito.mock(ValidationContext.class);

			OptionalValidations optional = new OptionalValidations(referenceDataService);

			List<ValidationError<BookingRequestContract>> errors = optional.contractOrTariffNumberRequired(contract, context);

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
		
		OptionalValidations optional = new OptionalValidations(referenceDataService);
		
		List<ValidationError<BookingRequestContract>> errors = optional.contractOrTariffNumberRequired(contract, context);
		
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
		
		OptionalValidations optional = new OptionalValidations(referenceDataService);
		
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
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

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

			OptionalValidations optional = new OptionalValidations(referenceDataService);

			List<ValidationError<BookingRequestContract>> errors = optional.cargoWeightRequired(contract, context);

			Assert.assertNotNull(errors);
			Assert.assertEquals(errors.size(), 1);
			Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_201229);

			errors.get(0).calcMessage(contract, context);
			Assert.assertTrue(errors.get(0).getMessage().contains("12345"));
		
		}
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

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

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

			OptionalValidations optional = new OptionalValidations(referenceDataService);

			List<ValidationError<BookingRequestContract>> errors = optional.hsCodeRequired(contract, context);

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
		contract.setBookingState(BookingRequestStateType.BookingRequest);
		contract.setEquipments(CollectionSupport.list(equipment0));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService);

		List<ValidationError<BookingRequestContract>> errors = optional.emptyPositioningDateRequiredWithShipFrom(contract, context);

		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());
	}

	@Test
	public void testFullPickUpDateTimeRequiredWithShipFromValid() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		Equipment equipment0 = newEquipmentWithHaulagePoint(
				CollectionSupport.list(new HaulageDate(LocalDateTime.now(), HaulageDateType.FullPickUpDateTime)));
		
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingRequestStateType.BookingRequest);
		contract.setEquipments(CollectionSupport.list(equipment0));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService);

		List<ValidationError<BookingRequestContract>> errors = optional.fullPickUpDateTimeRequiredWithShipFrom(contract, context);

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
		contract.setBookingState(BookingRequestStateType.BookingRequest);
		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService);

		List<ValidationError<BookingRequestContract>> errors = optional.emptyPositioningDateRequiredWithShipFrom(contract, context);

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
		contract.setBookingState(BookingRequestStateType.BookingRequest);
		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService);

		List<ValidationError<BookingRequestContract>> errors = optional.fullPickUpDateTimeRequiredWithShipFrom(contract, context);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 2);
		Assert.assertTrue(errors.stream().allMatch(x -> x.getCode().equals(OptionalValidations.ERROR_201233)));
	}
	
	@Test
	public void testBookingOfficeRequiredValid() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingRequestStateType.BookingRequest);
		contract.setTransactionLocations(CollectionSupport.list(TestSupport.genRandomLocation(LocationType.BookingOffice)));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService);

		List<ValidationError<BookingRequestContract>> errors = optional.bookingOfficeRequired(contract, context);

		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());

	}

	@Test
	public void testBookingOfficeRequiredInvalid() {
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingRequestStateType.BookingRequest);
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService);

		List<ValidationError<BookingRequestContract>> errors = optional.bookingOfficeRequired(contract, context);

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
				Mockito.eq(ContainerType.TYPE_CATEGORY_REEFER), 
				Mockito.eq(ContainerType.TYPE_CATEGORY_HYBRID)))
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
		contract.setBookingState(BookingRequestStateType.BookingRequest);

		contract.setEquipments(CollectionSupport.list(equipment0, equipment1, equipment2));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService);

		List<ValidationError<BookingRequestContract>> errors = optional.consistentTemperatureSettingsRequired(contract, context);

		Assert.assertNotNull(errors);
		Assert.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void testConsistentTemperatureSettingsRequiredInvalid() {

		String reeferTypeCode = TestSupport.genRandomString("REEFER_");
		String hybridTypeCode = TestSupport.genRandomString("HYBRID_");

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
		Mockito.when(referenceDataService.getContainersByTypeCategory(
				Mockito.eq(ContainerType.TYPE_CATEGORY_REEFER), 
				Mockito.eq(ContainerType.TYPE_CATEGORY_HYBRID)))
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
		contract.setBookingState(BookingRequestStateType.BookingRequest);

		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService);

		List<ValidationError<BookingRequestContract>> errors = optional.consistentTemperatureSettingsRequired(contract, context);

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
				Mockito.eq(ContainerType.TYPE_CATEGORY_REEFER), 
				Mockito.eq(ContainerType.TYPE_CATEGORY_HYBRID)))
				.thenReturn(CollectionSupport.list(
						ContainerType.builder().typeCode(reeferTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build(),
						ContainerType.builder().typeCode(hybridTypeCode).typeCategory(ContainerType.TYPE_CATEGORY_HYBRID).build()));

		Equipment equipment0 = new Equipment();
		equipment0.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(reeferTypeCode).build());
		
		Equipment equipment1 = new Equipment();
		equipment1.setEquipmentSizeCode(EquipmentSizeCode.builder().sizeCodeValue(hybridTypeCode).build());
		equipment1.setTemperature(new Temperature(TemperatureType.CEL, "125.0"));

		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingRequestStateType.BookingRequest);

		contract.setEquipments(CollectionSupport.list(equipment0, equipment1));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getLocale()).thenReturn(Locale.getDefault());

		OptionalValidations optional = new OptionalValidations(referenceDataService);

		List<ValidationError<BookingRequestContract>> errors = optional.consistentTemperatureSettingsRequired(contract, context);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), OptionalValidations.ERROR_200617);
	}

}
