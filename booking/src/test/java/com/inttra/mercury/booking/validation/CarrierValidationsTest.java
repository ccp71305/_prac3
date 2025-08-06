package com.inttra.mercury.booking.validation;

import com.amazonaws.services.dynamodbv2.xspec.B;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class CarrierValidationsTest {

	private OptionalValidationsService optionalValidationsService;
	private String carrierId;
	private CarrierValidations carrierValidations;
	private ValidationContext validationContext;
	private Contract contract;
	
	@BeforeEach
	public void setUp(){
		optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
		carrierId = TestSupport.genRandomString("CARRIER_");
		carrierValidations = new CarrierValidations(optionalValidationsService);
		validationContext = Mockito.mock(ValidationContext.class);
		when(validationContext.getLocale()).thenCallRealMethod();
		contract = Mockito.mock(Contract.class);
		
	}

	@Test
	public void matchCarrierOnRecord() {

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String swapCarrierId = TestSupport.genRandomString("CARRIER_");
		String swapCarrierName = TestSupport.genRandomString("CARRIER_");

		String newCarrierId = TestSupport.genRandomString("CARRIER_");
		String newCarrierName = TestSupport.genRandomString("CAR_Name");

		ValidationContext validationContext = Mockito.mock(ValidationContext.class);
		TransactionParty newCarrier = new TransactionParty();
		newCarrier.setPartyINTTRACompanyId(newCarrierId);
		Map<PartyRole, TransactionParty> resolvedParties = new HashMap<>();
		resolvedParties.put(PartyRole.Carrier, newCarrier);
		Mockito.when(validationContext.getResolvedParties()).thenReturn(resolvedParties);

		Booking booking = Mockito.mock(Booking.class);
		TransactionParty swapCarrier = new TransactionParty();
		swapCarrier.setPartyINTTRACompanyId(swapCarrierId);
		swapCarrier.setPartyName(swapCarrierName);
		Mockito.when(validationContext.getBooking()).thenReturn(booking);
		Mockito.when(validationContext.getBooking().calcCarrier()).thenReturn(swapCarrier);

		List<BookingDetail> bookingDetails = new ArrayList<>();

		BookingDetail bookingDetail = Mockito.mock(BookingDetail.class);
		bookingDetails.add(bookingDetail);
		Mockito.when(validationContext.getBooking()).thenReturn(booking);
		Mockito.when(validationContext.getBooking().getDetails()).thenReturn(bookingDetails);

		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		Party newCarrier1 = Mockito.mock(Party.class);
		Mockito.when(contract.getCarrier()).thenReturn(newCarrier1);
		Mockito.when(contract.getCarrier().getPartyName()).thenReturn(newCarrierName);

		CarrierValidations carrierValidations = new CarrierValidations(optionalValidationsService);
		List<ValidationError> errors = carrierValidations.matchCarrierOnRecord(contract, validationContext);

		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_200118);
	}

	@Test
	public void doesCarrierAllowSMBN_BookerMatches() {
		BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
		BRReference bookingNumber = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue(TestSupport.genRandomString("BK_NM_")).build();

		OptionalValidation smbnRule1 = OptionalValidation.builder()
				.ruleName(OptionalValidations.SMBN_RULENAME)
				.conditionOperator(ConditionOperator.AND)
				.conditions(Collections.singletonList(Condition.builder()
						.operator(Operator.EQ)
						.targetType(TargetType.BOOKER)
						.valueType(ValueType.INTTRA_COMPANY_ID)
						.values(Collections.singletonList("666666"))
						.build()))
				.build();

		OptionalValidation smbnRule2 = OptionalValidation.builder()
				.ruleName(OptionalValidations.SMBN_RULENAME)
				.conditionOperator(ConditionOperator.AND)
				.conditions(Collections.singletonList(Condition.builder()
						.operator(Operator.EQ)
						.targetType(TargetType.BOOKER)
						.valueType(ValueType.INTTRA_COMPANY_ID)
						.values(Collections.singletonList("666667"))
						.build()))
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();
		TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("666666").partyRole(PartyRole.Booker.toString()).build();

		Mockito.when(requestContract.calcTransactionReferences()).thenReturn(Collections.singletonList(bookingNumber));
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Arrays.asList(smbnRule1, smbnRule2));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);
		Mockito.when(validationContext.getBooker()).thenReturn(booker);
		Mockito.when(validationContext.isActivated(smbnRule1.getConditions(), ConditionOperator.AND,null)).thenReturn(true);
		Mockito.when(validationContext.isActivated(smbnRule2.getConditions(), ConditionOperator.AND,null)).thenReturn(false);

		List<ValidationError> errors = carrierValidations.doesCarrierAllowSMBN(requestContract, validationContext);
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);
	}

	@Test
	public void doesCarrierAllowSMBN_BookerDoesNotMatches() {
		BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
		BRReference bookingNumber = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue(TestSupport.genRandomString("BK_NM_")).build();

		OptionalValidation smbnRule1 = OptionalValidation.builder()
				.ruleName(OptionalValidations.SMBN_RULENAME)
				.conditionOperator(ConditionOperator.AND)
				.conditions(Collections.singletonList(Condition.builder()
						.operator(Operator.EQ)
						.targetType(TargetType.BOOKER)
						.valueType(ValueType.INTTRA_COMPANY_ID)
						.values(Collections.singletonList("666668"))
						.build()))
				.build();

		OptionalValidation smbnRule2 = OptionalValidation.builder()
				.ruleName(OptionalValidations.SMBN_RULENAME)
				.conditionOperator(ConditionOperator.AND)
				.conditions(Collections.singletonList(Condition.builder()
						.operator(Operator.EQ)
						.targetType(TargetType.BOOKER)
						.valueType(ValueType.INTTRA_COMPANY_ID)
						.values(Collections.singletonList("666667"))
						.build()))
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();
		TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("666666").partyRole(PartyRole.Booker.toString()).build();

		Mockito.when(requestContract.calcTransactionReferences()).thenReturn(Collections.singletonList(bookingNumber));
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Arrays.asList(smbnRule1, smbnRule2));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);
		Mockito.when(validationContext.getBooker()).thenReturn(booker);
		Mockito.when(validationContext.isActivated(smbnRule1.getConditions(), ConditionOperator.AND,null)).thenReturn(false);
		Mockito.when(validationContext.isActivated(smbnRule2.getConditions(), ConditionOperator.AND,null)).thenReturn(false);

		List<ValidationError> errors = carrierValidations.doesCarrierAllowSMBN(requestContract, validationContext);
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_200068);
	}

	//NO SMBN configuration
	@Test
	public void doesCarrierAllowSMBN_NoRule() {
		BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
		BRReference bookingNumber = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue(TestSupport.genRandomString("BK_NM_")).build();
		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();

		Mockito.when(requestContract.calcTransactionReferences()).thenReturn(Collections.singletonList(bookingNumber));
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.emptyList());
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.doesCarrierAllowSMBN(requestContract, validationContext);
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_200068);
	}

	@Test
	public void testDGSNetweightRequired_NoDGSHasNetWeight(){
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

			OptionalValidation dgsNetWeightRule = OptionalValidation.builder()
					.ruleName(OptionalValidations.DGS_NET_WEIGHT_REQUIRED)
					.conditionOperator(ConditionOperator.OR)
					.conditions(Collections.emptyList())
					.build();

			TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(dgsNetWeightRule));
			Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

			List<ValidationError> errors = carrierValidations.dgsNetWeightRequired(contract, validationContext);

			Assert.assertEquals(errors.size(), 0);
		}
	}

	@Test
	public void testDGSNetweightRequired_DGSHasNetWeight(){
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

			OptionalValidation dgsNetWeightRule = OptionalValidation.builder()
					.ruleName(OptionalValidations.DGS_NET_WEIGHT_REQUIRED)
					.conditionOperator(ConditionOperator.OR)
					.conditions(Collections.emptyList())
					.build();

			TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(dgsNetWeightRule));
			Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

			List<ValidationError> errors = carrierValidations.dgsNetWeightRequired(contract, validationContext);

			Assert.assertEquals(errors.size(), 0);
		}
	}


	@Test
	public void testDGSNetweightRequired_DGSNoNetWeight(){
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

			DangerousGoods dgs = DangerousGoods.builder().code("XX").emsNumber("YY").emptyUncleanedReceptacle(true).
					shippingName("name").imoCode1("bb").build();

			List<DangerousGoods> dgsList = Arrays.asList(dgs);

			inner1.setDangerousGoods(dgsList);

			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));

			OptionalValidation dgsNetWeightRule = OptionalValidation.builder()
					.ruleName(OptionalValidations.DGS_NET_WEIGHT_REQUIRED)
					.conditionOperator(ConditionOperator.OR)
					.conditions(Collections.emptyList())
					.build();

			TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(dgsNetWeightRule));
			Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

			List<ValidationError> errors = carrierValidations.dgsNetWeightRequired(contract, validationContext);

			Assert.assertTrue(errors.size()>0);
			Assert.assertTrue(errors.get(0).getCode().equals(CarrierValidations.ERROR_300002));

		}
	}


	@Test
	public void testDGSNetweightRequired_NoDGSNoNetWeight(){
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

			OptionalValidation dgsNetWeightRule = OptionalValidation.builder()
					.ruleName(OptionalValidations.DGS_NET_WEIGHT_REQUIRED)
					.conditionOperator(ConditionOperator.OR)
					.conditions(Collections.emptyList())
					.build();

			TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(dgsNetWeightRule));
			Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

			List<ValidationError> errors = carrierValidations.dgsNetWeightRequired(contract, validationContext);

			Assert.assertEquals(errors.size(), 0);
		}
	}

	@Test
	public void testDGSNetweightRequired_DGSNoNetWeightisActivated(){
		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND};


		for(BookingState state : states){
			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			contract.setChannel(Channel.WEB);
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

			DangerousGoods dgs = DangerousGoods.builder().code("XX").emsNumber("YY").emptyUncleanedReceptacle(true).
					shippingName("name").imoCode1("bb").build();

			List<DangerousGoods> dgsList = Arrays.asList(dgs);

			inner1.setDangerousGoods(dgsList);

			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();

			OptionalValidation dgsNetWeightRule = OptionalValidation.builder()
					.ruleName(OptionalValidations.DGS_NET_WEIGHT_REQUIRED)
					.conditionOperator(ConditionOperator.AND)
					.conditions(Collections.singletonList(Condition.builder().targetType(TargetType.CHANNEL)
							.operator(Operator.IN).valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).build()))
					.build();

			validationContext = new ValidationContext(Mockito.mock(InttraPrincipal.class), Mockito.mock(Booking.class),
					new HashSet<>(Collections.singletonList(carrier)),
					null,
					null,
					Channel.WEB, null, null, Mockito.mock(NetworkParticipantService.class));


			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(dgsNetWeightRule));


			List<ValidationError> errors = carrierValidations.dgsNetWeightRequired(contract, validationContext);

			Assert.assertTrue(errors.size()>0);
			Assert.assertTrue(errors.get(0).getCode().equals(CarrierValidations.ERROR_300002));

		}
	}

	@Test
	public void testDGSNetweightRequired_DGSNoNetWeightNotActivated(){
		BookingState[] states = { BookingState.REQUEST, BookingState.AMEND};


		for(BookingState state : states){
			BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
			contract.setChannel(Channel.WEB);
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

			DangerousGoods dgs = DangerousGoods.builder().code("XX").emsNumber("YY").emptyUncleanedReceptacle(true).
					shippingName("name").imoCode1("bb").build();

			List<DangerousGoods> dgsList = Arrays.asList(dgs);

			inner1.setDangerousGoods(dgsList);

			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();

			OptionalValidation dgsNetWeightRule = OptionalValidation.builder()
					.ruleName(OptionalValidations.DGS_NET_WEIGHT_REQUIRED)
					.conditionOperator(ConditionOperator.OR)
					.conditions(Collections.singletonList(Condition.builder().targetType(TargetType.CHANNEL)
							.operator(Operator.IN).valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).build()))
					.build();

			validationContext = new ValidationContext(Mockito.mock(InttraPrincipal.class), Mockito.mock(Booking.class),
					new HashSet<>(Collections.singletonList(carrier)),
					null,
					null,
					Channel.EDI, null, null, Mockito.mock(NetworkParticipantService.class));


			Mockito.when(contract.calcPackageDetails()).thenReturn(CollectionSupport.list(outer1, outer2, inner1));
			Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(dgsNetWeightRule));


			List<ValidationError> errors = carrierValidations.dgsNetWeightRequired(contract, validationContext);

			Assert.assertTrue(errors.size()==0);

		}
	}

	@Test
	public void testRoRoAllowed(){

		BookingRequestContract contract = new BookingRequestContract();

		contract.setCargoRoRoIndicator(true);
		contract.setBookingState(BookingState.REQUEST);

		OptionalValidation roroRule = OptionalValidation.builder()
				.ruleName(CarrierValidations.RORO_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(null)
				.build();
		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();

		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(roroRule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);
	}


	@Test
	public void testBreakBulkAllowed(){

		BookingRequestContract contract = new BookingRequestContract();

		contract.setCargoBreakBulkIndicator(true);
		contract.setBookingState(BookingState.REQUEST);

		OptionalValidation bbRule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(bbRule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isBreakbulkAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);
	}

	@Test
	public void testRoRoNotAllowed(){

		BookingRequestContract contract = new BookingRequestContract();

		contract.setCargoRoRoIndicator(true);
		contract.setBookingState(BookingState.REQUEST);

		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300003);
	}

	@Test
	public void testBbNotAllowed(){

		BookingRequestContract contract = new BookingRequestContract();

		contract.setCargoBreakBulkIndicator(true);
		contract.setBookingState(BookingState.REQUEST);

		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.RORO_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isBreakbulkAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300004);
	}


	@Test
	public void testOOGValid_Greater_Web(){

		BookingRequestContract contract = new BookingRequestContract();
		List<Equipment> equipments = new ArrayList<>();
		equipments.add(	Equipment.builder().equipmentOutOfGaugeDetails(OutOfGaugeDetails.builder()
						.length(Dimension.builder().type(DimensionType.Inch).value(32.5).build())
						.width(Dimension.builder().type(DimensionType.Inch).value(100.0).build())
						.height(Dimension.builder().type(DimensionType.Inch).value(32.5).build()).build())
				.build());
		contract.setEquipments(equipments);
		contract.setChannel(Channel.WEB);
		
		  List<Condition> conditionList = new ArrayList<>();
        conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
                .valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
                .valueType(ValueType.FEET).values(Collections.singletonList("830")).operator(Operator.GREATER_THAN).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
                .valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
                .valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Booking booking = Mockito.mock(Booking.class);
		when(booking.calcCarrier()).thenReturn(carrier);
		when(booking.calcState()).thenReturn(BookingState.REQUEST);
		validationContext = new ValidationContext(null, booking,
				new HashSet<>(Collections.singletonList(carrier)),
				null,
				null,
				Channel.WEB, null, null, null) ;


		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
				.conditionOperator(ConditionOperator.OR)
				.conditions(conditionList)
				.build();

		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));

		List<ValidationError> errors = carrierValidations.outOfGaugeWithinConstraints(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);
	}

	@Test
	public void testOOGInvalid_Greater_Web(){

		BookingRequestContract contract = new BookingRequestContract();
		List<Equipment> equipments = new ArrayList<>();
		equipments.add(	Equipment.builder().equipmentOutOfGaugeDetails(OutOfGaugeDetails.builder()
						.length(Dimension.builder().type(DimensionType.Feet).value(831.0).build())
						.width(Dimension.builder().type(DimensionType.Feet).value(20.0).build())
						.height(Dimension.builder().type(DimensionType.Feet).value(32.5).build()).build())
				.build());
		contract.setEquipments(equipments);
		contract.setChannel(Channel.WEB);

		
		List<Condition> conditionList = new ArrayList<>();
		conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
				.valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
				.valueType(ValueType.FEET).values(Collections.singletonList("830")).operator(Operator.GREATER_THAN).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());


		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
				.conditionOperator(ConditionOperator.OR)
				.conditions(conditionList)
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Booking booking = Mockito.mock(Booking.class);
		when(booking.calcCarrier()).thenReturn(carrier);
		when(booking.calcState()).thenReturn(BookingState.REQUEST);
		validationContext = new ValidationContext(null, booking,
		new HashSet<>(Collections.singletonList(carrier)),
		null,
		null,
		Channel.WEB, null, null, null) ;


		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));

		List<ValidationError> errors = carrierValidations.outOfGaugeWithinConstraints(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300005);
	}

	@Test
	public void testOOGInvalid_Greater_EDI(){

		BookingRequestContract contract = new BookingRequestContract();
		List<Equipment> equipments = new ArrayList<>();
		equipments.add(	Equipment.builder().equipmentOutOfGaugeDetails(OutOfGaugeDetails.builder()
						.length(Dimension.builder().type(DimensionType.Feet).value(90000.0).build())
						.width(Dimension.builder().type(DimensionType.Feet).value(20.0).build())
						.height(Dimension.builder().type(DimensionType.Feet).value(32.5).build()).build())
				.build());
		contract.setEquipments(equipments);
		contract.setChannel(Channel.EDI);


		List<Condition> conditionList = new ArrayList<>();
		conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
				.valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
				.valueType(ValueType.FEET).values(Collections.singletonList("830")).operator(Operator.GREATER_THAN).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());


		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
				.conditionOperator(ConditionOperator.OR)
				.conditions(conditionList)
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Booking booking = Mockito.mock(Booking.class);
		when(booking.calcCarrier()).thenReturn(carrier);
		when(booking.calcState()).thenReturn(BookingState.REQUEST);
		validationContext = new ValidationContext(null, booking,
				new HashSet<>(Collections.singletonList(carrier)),
				null,
				null,
				Channel.EDI, null, null, null) ;


		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));

		List<ValidationError> errors = carrierValidations.outOfGaugeWithinConstraints(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);
	}
	@Test
	public void testOOGInvalid_GreaterThanEquals(){

		BookingRequestContract contract = new BookingRequestContract();
		List<Equipment> equipments = new ArrayList<>();
		equipments.add(	Equipment.builder().equipmentOutOfGaugeDetails(OutOfGaugeDetails.builder()
						.length(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
						.width(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
						.height(Dimension.builder().type(DimensionType.Feet).value(830.0).build()).build())
				.build());
		contract.setEquipments(equipments);
		contract.setChannel(Channel.WEB);


		List<Condition> conditionList = new ArrayList<>();
		conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
				.valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
				.valueType(ValueType.FEET).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN_OR_EQUAL).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN_OR_EQUAL).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN_OR_EQUAL).build());


		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
				.conditionOperator(ConditionOperator.OR)
				.conditions(conditionList)
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Booking booking = Mockito.mock(Booking.class);
		when(booking.calcCarrier()).thenReturn(carrier);
		when(booking.calcState()).thenReturn(BookingState.REQUEST);
		validationContext = new ValidationContext(null, booking,
				new HashSet<>(Collections.singletonList(carrier)),
				null,
				null,
				Channel.WEB, null, null, null) ;


		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));

		List<ValidationError> errors = carrierValidations.outOfGaugeWithinConstraints(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300005);
	}

	@Test
	public void testOOGInvalid_LessThanEquals(){

		BookingRequestContract contract = new BookingRequestContract();
		List<Equipment> equipments = new ArrayList<>();
		equipments.add(	Equipment.builder().equipmentOutOfGaugeDetails(OutOfGaugeDetails.builder()
						.length(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
						.width(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
						.height(Dimension.builder().type(DimensionType.Feet).value(830.0).build()).build())
				.build());
		contract.setEquipments(equipments);
		contract.setChannel(Channel.WEB);


		List<Condition> conditionList = new ArrayList<>();
		conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
				.valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
				.valueType(ValueType.FEET).values(Collections.singletonList("253")).operator(Operator.LESS_THAN_OR_EQUAL).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.LESS_THAN_OR_EQUAL).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.LESS_THAN_OR_EQUAL).build());


		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
				.conditionOperator(ConditionOperator.OR)
				.conditions(conditionList)
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Booking booking = Mockito.mock(Booking.class);
		when(booking.calcCarrier()).thenReturn(carrier);
		when(booking.calcState()).thenReturn(BookingState.REQUEST);
		validationContext = new ValidationContext(null, booking,
				new HashSet<>(Collections.singletonList(carrier)),
				null,
				null,
				Channel.WEB, null, null, null) ;


		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));

		List<ValidationError> errors = carrierValidations.outOfGaugeWithinConstraints(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300005);
	}


	@Test
	public void testOOGInvalid_LessThan(){

		BookingRequestContract contract = new BookingRequestContract();
		List<Equipment> equipments = new ArrayList<>();
		equipments.add(	Equipment.builder().equipmentOutOfGaugeDetails(OutOfGaugeDetails.builder()
						.length(Dimension.builder().type(DimensionType.Feet).value(829.0).build())
						.width(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
						.height(Dimension.builder().type(DimensionType.Feet).value(829.0).build()).build())
				.build());
		contract.setEquipments(equipments);
		contract.setChannel(Channel.WEB);


		List<Condition> conditionList = new ArrayList<>();
		conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
				.valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
				.valueType(ValueType.FEET).values(Collections.singletonList("253")).operator(Operator.LESS_THAN).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.LESS_THAN).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.LESS_THAN).build());


		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
				.conditionOperator(ConditionOperator.OR)
				.conditions(conditionList)
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Booking booking = Mockito.mock(Booking.class);
		when(booking.calcCarrier()).thenReturn(carrier);
		when(booking.calcState()).thenReturn(BookingState.REQUEST);
		validationContext = new ValidationContext(null, booking,
				new HashSet<>(Collections.singletonList(carrier)),
				null,
				null,
				Channel.WEB, null, null, null) ;


		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));

		List<ValidationError> errors = carrierValidations.outOfGaugeWithinConstraints(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300005);
	}

	@Test
	public void testOOGInvalidDataType(){

		BookingRequestContract contract = new BookingRequestContract();
		List<Equipment> equipments = new ArrayList<>();
		equipments.add(	Equipment.builder().equipmentOutOfGaugeDetails(OutOfGaugeDetails.builder()
						.length(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
						.width(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
						.height(Dimension.builder().type(DimensionType.Feet).value(830.0).build()).build())
				.build());
		contract.setEquipments(equipments);
		contract.setChannel(Channel.WEB);


		List<Condition> conditionList = new ArrayList<>();
		conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
				.valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
				.valueType(ValueType.FEET).values(Collections.singletonList("INVALID")).operator(Operator.LESS_THAN_OR_EQUAL).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.LESS_THAN_OR_EQUAL).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
				.valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.LESS_THAN_OR_EQUAL).build());


		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
				.conditionOperator(ConditionOperator.OR)
				.conditions(conditionList)
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Booking booking = Mockito.mock(Booking.class);
		when(booking.calcCarrier()).thenReturn(carrier);
		when(booking.calcState()).thenReturn(BookingState.REQUEST);
		validationContext = new ValidationContext(null, booking,
				new HashSet<>(Collections.singletonList(carrier)),
				null,
				null,
				Channel.WEB, null, null, null) ;


		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));

		List<ValidationError> errors = carrierValidations.outOfGaugeWithinConstraints(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300005);
	}

	@Test
	public void testOOGInvalidDataType_All(){

		BookingRequestContract contract = new BookingRequestContract();
		List<Equipment> equipments = new ArrayList<>();
		equipments.add(	Equipment.builder().equipmentOutOfGaugeDetails(OutOfGaugeDetails.builder()
						.length(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
						.width(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
						.height(Dimension.builder().type(DimensionType.Feet).value(830.0).build()).build())
				.build());
		contract.setEquipments(equipments);
		contract.setChannel(Channel.WEB);


		List<Condition> conditionList = new ArrayList<>();
		conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
				.valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
				.valueType(ValueType.FEET).values(Collections.singletonList("INVALID")).operator(Operator.LESS_THAN_OR_EQUAL).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
				.valueType(ValueType.METER).values(Collections.singletonList("INVALID")).operator(Operator.LESS_THAN_OR_EQUAL).build());
		conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
				.valueType(ValueType.METER).values(Collections.singletonList("INVALID")).operator(Operator.LESS_THAN_OR_EQUAL).build());


		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
				.conditionOperator(ConditionOperator.OR)
				.conditions(conditionList)
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Booking booking = Mockito.mock(Booking.class);
		when(booking.calcCarrier()).thenReturn(carrier);
		when(booking.calcState()).thenReturn(BookingState.REQUEST);
		validationContext = new ValidationContext(null, booking,
				new HashSet<>(Collections.singletonList(carrier)),
				null,
				null,
				Channel.WEB, null, null, null) ;


		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));

		List<ValidationError> errors = carrierValidations.outOfGaugeWithinConstraints(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);
	}

	@Test
	public void testDisallowRequestToAmendTransition() {
		BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
		when(requestContract.getBookingState()).thenReturn(BookingState.AMEND);
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(validationContext.getBooking()).thenReturn(booking);
		Mockito.when(booking.calcState()).thenReturn(BookingState.REQUEST);

		OptionalValidation reqToAmend = OptionalValidation.builder()
				.ruleName(CarrierValidations.REQUEST_TO_AMEND_STATE_TRANSITION_NOT_ALLOWED)
				.conditionOperator(ConditionOperator.AND)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();
		TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("666666").partyRole(PartyRole.Booker.toString()).build();

		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Arrays.asList(reqToAmend));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);
		Mockito.when(validationContext.getBooker()).thenReturn(booker);

		List<ValidationError> errors = carrierValidations.isRequestToAmendStateTransitionAllowed(requestContract, validationContext);
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
	}

	@Test
	public void testDisallowRequestToAmendTransition_Amend() {
		BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
		when(requestContract.getBookingState()).thenReturn(BookingState.AMEND);
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(validationContext.getBooking()).thenReturn(booking);
		Mockito.when(booking.calcState()).thenReturn(BookingState.AMEND);

		OptionalValidation reqToAmend = OptionalValidation.builder()
				.ruleName(CarrierValidations.REQUEST_TO_AMEND_STATE_TRANSITION_NOT_ALLOWED)
				.conditionOperator(ConditionOperator.AND)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();
		TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("666666").partyRole(PartyRole.Booker.toString()).build();

		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Arrays.asList(reqToAmend));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);
		Mockito.when(validationContext.getBooker()).thenReturn(booker);

		List<ValidationError> errors = carrierValidations.isRequestToAmendStateTransitionAllowed(requestContract, validationContext);
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);
	}

	@Test
	public void testDisallowAmendToAmendTransition() {
		BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
		when(requestContract.getBookingState()).thenReturn(BookingState.AMEND);
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(validationContext.getBooking()).thenReturn(booking);
		Mockito.when(booking.calcState()).thenReturn(BookingState.AMEND);

		OptionalValidation reqToAmend = OptionalValidation.builder()
				.ruleName(CarrierValidations.AMEND_TO_AMEND_STATE_TRANSITION_NOT_ALLOWED)
				.conditionOperator(ConditionOperator.AND)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();
		TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("666666").partyRole(PartyRole.Booker.toString()).build();

		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Arrays.asList(reqToAmend));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);
		Mockito.when(validationContext.getBooker()).thenReturn(booker);

		List<ValidationError> errors = carrierValidations.isAmendToAmendStateTransitionAllowed(requestContract, validationContext);
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
	}

	@Test
	public void testDisallowRequestToAmendTransition_Request() {
		BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
		when(requestContract.getBookingState()).thenReturn(BookingState.AMEND);
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(validationContext.getBooking()).thenReturn(booking);
		Mockito.when(booking.calcState()).thenReturn(BookingState.REQUEST);

		OptionalValidation reqToAmend = OptionalValidation.builder()
				.ruleName(CarrierValidations.AMEND_TO_AMEND_STATE_TRANSITION_NOT_ALLOWED)
				.conditionOperator(ConditionOperator.AND)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();
		TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("666666").partyRole(PartyRole.Booker.toString()).build();

		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Arrays.asList(reqToAmend));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);
		Mockito.when(validationContext.getBooker()).thenReturn(booker);

		List<ValidationError> errors = carrierValidations.isAmendToAmendStateTransitionAllowed(requestContract, validationContext);
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);
	}


	@Test
	void testBookingNull_CarrierReferencePresent() {
		Mockito.when(validationContext.getBooking()).thenReturn(null);
		Mockito.when(contract.getCarrierReferenceNumber()).thenReturn("CARRIER_REF");
		Mockito.when(contract.getInttraReference()).thenReturn(null);

		List<ValidationError> errors = carrierValidations.bookingMustExist(contract, validationContext);
		assertEquals(1, errors.size());
		assertEquals("CV-1", errors.get(0).getCode());
	}

	@Test
	void testBookingNull_InttraReferencePresent() {
		Mockito.when(validationContext.getBooking()).thenReturn(null);
		Mockito.when(contract.getCarrierReferenceNumber()).thenReturn(null);
		Mockito.when(contract.getInttraReference()).thenReturn("INTTRA_REF");

		List<ValidationError> errors = carrierValidations.bookingMustExist(contract, validationContext);
		assertEquals(1, errors.size());
		assertEquals("CV-2", errors.get(0).getCode());
	}

	@Test
	void testBookingNull_NoReferences() {
		Mockito.when(validationContext.getBooking()).thenReturn(null);
		Mockito.when(contract.getCarrierReferenceNumber()).thenReturn(null);
		Mockito.when(contract.getInttraReference()).thenReturn(null);

		List<ValidationError> errors = carrierValidations.bookingMustExist(contract, validationContext);
		assertTrue(errors.isEmpty());
	}

	@Test
	void testBookingNotNull() {
		Mockito.when(validationContext.getBooking()).thenReturn(Mockito.mock(Booking.class));

		List<ValidationError> errors = carrierValidations.bookingMustExist(contract, validationContext);
		assertTrue(errors.isEmpty());
	}

	@Test
	void testBookingNotNull_ReturnsError() {
		Mockito.when(validationContext.getBooking()).thenReturn(Mockito.mock(Booking.class));
		List<ValidationError> errors = carrierValidations.bookingMustNotExist(contract, validationContext);
		assertEquals(1, errors.size());
		assertEquals("CV-2", errors.get(0).getCode());
	}

	@Test
	void testBookingNull_ReturnsNoError() {
		Mockito.when(validationContext.getBooking()).thenReturn(null);
		List<ValidationError> errors = carrierValidations.bookingMustNotExist(contract, validationContext);
		assertTrue(errors.isEmpty());
	}

	@Test
	void testSmartContainerAllowed_NoRules() {
		SpecialServices specialServices = new SpecialServices();
		specialServices.setSmartContainer(true);
		Equipment equipment = Equipment.builder()
				.specialServices(specialServices)
				.build();
		when(contract.calcEquipment()).thenReturn(Collections.singletonList(equipment));
		when(optionalValidationsService.getOptionalValidations(any()))
				.thenReturn(Collections.emptyList());
		when(validationContext.getCarrier()).thenReturn(TransactionParty.builder()
						.partyRole(PartyRole.Carrier.toString())
				.partyINTTRACompanyId("12345")
				.build());

		List<ValidationError> errors = carrierValidations.smartContainerAllowed(contract, validationContext);

		assertEquals(1, errors.size());
		assertEquals(CarrierValidations.ERROR_300001, errors.get(0).getCode());
	}

	@Test
	void testSmartContainerAllowed_RuleNotActivated() {
		SpecialServices specialServices = new SpecialServices();
		specialServices.setSmartContainer(true);
		Equipment equipment = Equipment.builder()
				.specialServices(specialServices)
				.build();
		when(contract.calcEquipment()).thenReturn(Collections.singletonList(equipment));

		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.SMART_CONTAINER_ALLOWED)
				.build();
		when(optionalValidationsService.getOptionalValidations(any()))
				.thenReturn(Collections.singletonList(rule));
		when(validationContext.isActivated(rule.getConditions(), rule.getConditionOperator(), null))
				.thenReturn(false);
		when(validationContext.getCarrier()).thenReturn(TransactionParty.builder()
				.partyRole(PartyRole.Carrier.toString())
				.partyINTTRACompanyId("12345")
				.build());
		List<ValidationError> errors = carrierValidations.smartContainerAllowed(contract, validationContext);

		assertEquals(1, errors.size());
		assertEquals(CarrierValidations.ERROR_300001, errors.get(0).getCode());
	}

	@Test
	void testSmartContainerAllowed_RuleActivated() {
		SpecialServices specialServices = new SpecialServices();
		specialServices.setSmartContainer(true);
		Equipment equipment = Equipment.builder()
				.specialServices(specialServices)
				.build();
		when(contract.calcEquipment()).thenReturn(Collections.singletonList(equipment));

		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.SMART_CONTAINER_ALLOWED)
				.build();
		when(optionalValidationsService.getOptionalValidations(any()))
				.thenReturn(Collections.singletonList(rule));
		when(validationContext.isActivated(rule.getConditions(), rule.getConditionOperator(), null))
				.thenReturn(true);
		when(validationContext.getCarrier()).thenReturn(TransactionParty.builder()
				.partyRole(PartyRole.Carrier.toString())
				.partyINTTRACompanyId("12345")
				.build());

		List<ValidationError> errors = carrierValidations.smartContainerAllowed(contract, validationContext);

		assertEquals(0, errors.size());
	}

	@Test
	void testSmartContainerNotUsed() {
		SpecialServices specialServices = new SpecialServices();
		specialServices.setSmartContainer(false);
		Equipment equipment = Equipment.builder()
				.specialServices(specialServices)
				.build();
		when(contract.calcEquipment()).thenReturn(Collections.singletonList(equipment));

		List<ValidationError> errors = carrierValidations.smartContainerAllowed(contract, validationContext);

		assertEquals(0, errors.size());
	}

	@Test
	public void testRoRoIndicatorForConfirm(){

		ConfirmPendingMessage contract = new ConfirmPendingMessage();

		contract.setCargoRoRoIndicator(true);
		contract.setBookingState(BookingState.CONFIRM);

		//roro not enabled
		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);
	}

	@Test
	public void testRoRoIndicatorForCancel(){

		BookingRequestContract contract = new BookingRequestContract();

		contract.setCargoRoRoIndicator(true);
		contract.setBookingState(BookingState.CANCEL);

		//roro not enabled
		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);
	}

	@Test
	public void testRoRoContainerForWebConfirm(){

		ConfirmPendingMessage contract = new ConfirmPendingMessage();

		contract.setCargoRoRoIndicator(true);
		contract.setBookingState(BookingState.CONFIRM);
		contract.setChannel(Channel.WEB);
		Equipment equipment = Equipment.builder()
				.equipmentSizeCode(EquipmentSizeCode.builder().sizeCodeType("ISO").sizeCodeValue("RORO").build())
				.build();
		contract.setEquipments(List.of(equipment));

		//roro not enabled
		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300008);
		
	}

	@Test
	public void testRoRoContainerForEDIConfirm(){

		ConfirmPendingMessage contract = new ConfirmPendingMessage();

		contract.setCargoRoRoIndicator(true);
		contract.setBookingState(BookingState.CONFIRM);
		contract.setChannel(Channel.EDI);
		Equipment equipment = Equipment.builder()
				.equipmentSizeCode(EquipmentSizeCode.builder().sizeCodeType("ISO").sizeCodeValue("RORO").build())
				.build();
		contract.setEquipments(List.of(equipment));

		//roro not enabled
		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);

	}

	@Test
	public void testRoRoContainerForRequest(){

		BookingRequestContract contract = new BookingRequestContract();

		contract.setBookingState(BookingState.REQUEST);
		contract.setChannel(Channel.WEB);
		Equipment equipment = Equipment.builder()
				.equipmentSizeCode(EquipmentSizeCode.builder().sizeCodeType("ISO").sizeCodeValue("RORO").build())
				.build();
		contract.setEquipments(List.of(equipment));

		//roro not enabled
		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300007);

	}

	@Test
	public void testRoRoContainerForAmend(){

		BookingRequestContract contract = new BookingRequestContract();

		contract.setBookingState(BookingState.AMEND);
		Equipment equipment = Equipment.builder()
				.equipmentSizeCode(EquipmentSizeCode.builder().sizeCodeType("ISO").sizeCodeValue("RORO").build())
				.build();
		contract.setEquipments(List.of(equipment));

		//roro not enabled
		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_300007);

	}

	@Test
	public void testRoRoContainerForAmend_OVEnabled(){

		BookingRequestContract contract = new BookingRequestContract();

		contract.setBookingState(BookingState.AMEND);
		Equipment equipment = Equipment.builder()
				.equipmentSizeCode(EquipmentSizeCode.builder().sizeCodeType("ISO").sizeCodeValue("RORO").build())
				.build();
		contract.setEquipments(List.of(equipment));

		//roro not enabled
		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.RORO_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);

	}

	@Test
	public void testRoRoContainerForCancel(){

		BookingRequestContract contract = new BookingRequestContract();

		contract.setBookingState(BookingState.CANCEL);
		Equipment equipment = Equipment.builder()
				.equipmentSizeCode(EquipmentSizeCode.builder().sizeCodeType("ISO").sizeCodeValue("RORO").build())
				.build();
		contract.setEquipments(List.of(equipment));

		//roro not enabled
		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);

	}


	@Test
	public void testRoRoContainerForDecline(){

		ConfirmPendingMessage contract = new ConfirmPendingMessage();

		contract.setCargoRoRoIndicator(true);
		contract.setBookingState(BookingState.DECLINE);
		Equipment equipment = Equipment.builder()
				.equipmentSizeCode(EquipmentSizeCode.builder().sizeCodeType("ISO").sizeCodeValue("RORO").build())
				.build();
		contract.setEquipments(List.of(equipment));

		//roro not enabled
		OptionalValidation rule = OptionalValidation.builder()
				.ruleName(CarrierValidations.BREAKBULK_ALLOWED)
				.conditionOperator(ConditionOperator.OR)
				.conditions(Collections.emptyList())
				.build();

		TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyName1("TEST11").partyRole(PartyRole.Carrier.toString()).build();
		Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.singletonList(rule));
		Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

		List<ValidationError> errors = carrierValidations.isRoRoAllowed(contract, validationContext);

		Assert.assertEquals(errors.size(), 0);
	}
}
