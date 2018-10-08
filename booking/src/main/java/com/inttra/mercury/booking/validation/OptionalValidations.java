package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OuterPackage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.util.CollectionSupport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import javax.inject.Inject;

import org.apache.commons.lang3.StringUtils;

public class OptionalValidations {
	
	static final String ERROR_201202 = "201202";
	
	static final String ERROR_201229 = "201229";
	
	static final String ERROR_201228 = "201228";
	
	static final String ERROR_201232 = "201232";
	
	static final String ERROR_201233 = "201233";
	
	static final String ERROR_201236 = "201236";
	
	static final String ERROR_200617 = "200617";
	
	private static final MessageSupport messages = new MessageSupport("OptionalValidations");
	
	private ReferenceDataService referenceDataService;
	
	@Inject
	public OptionalValidations(ReferenceDataService referenceDataService) {
		this.referenceDataService = referenceDataService;
	}
	
	@SuppressWarnings("unchecked")
	@ValidationRuleInfo(ruleName = "contractOrTariffNumberRequired")
	public List<ValidationError<BookingRequestContract>> contractOrTariffNumberRequired(Contract contract, ValidationContext context) {

		// XXX once activation is implemented, ensure this rule is only activated for 
		// requests or amendments to avoid this test
		
		if (contract instanceof BookingRequestContract) {

			BookingRequestContract request = (BookingRequestContract)contract;

			List<BRReference> refs = Optional.of(request)
					.map(BookingRequestContract::getReferences)
					.map(x -> x.stream()
							.filter(y -> y.getReferenceType() == BRReferenceType.ContractNumber || y.getReferenceType() == BRReferenceType.FreightTariffNumber)
							.collect(Collectors.toList()))
					.orElse(Collections.emptyList());

			if (refs.isEmpty() || !ValidationSupport.notNullNotEmpty(refs.get(0).getReferenceValue())) {
				return CollectionSupport.list(ValidationError.builder(messages, ERROR_201202).build());
			}
		}
	
		return Collections.emptyList();

	}
	
	@SuppressWarnings("unchecked")
	@ValidationRuleInfo(ruleName = "cargoWeightRequired")
	public List<ValidationError<BookingRequestContract>> cargoWeightRequired(Contract contract, ValidationContext context) {

		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();

		if (contract instanceof BookingRequestContract) {
			
			BookingRequestContract request = (BookingRequestContract)contract;
			
			List<CargoLine> cargoLines = request.getCargoLines();
			if (cargoLines != null) {
				for (CargoLine cargoLine : cargoLines) {
					if (!checkWeight(cargoLine)) {
						errors.add(ValidationError.builder(messages, ERROR_201229).cargoLineNumber(cargoLine.getLineNumber()).build());
					}
				}
			}
			
		}
		
		return errors;

	}
	
	boolean checkWeight(CargoLine cargoLine) {
		return checkWeight(cargoLine.getOuterPackage()); // XXX inner package and inner-inner package are not implemented yet
	}
	
	static boolean checkWeight(OuterPackage outerPackage) {
		
		Optional<PackageDetails> packageDetails = Optional.ofNullable(outerPackage)
				.map(OuterPackage::getPackageDetails);
		
		return checkWeight(packageDetails.map(PackageDetails::getGoodsGrossWeight)) && 
				checkWeight(packageDetails.map(PackageDetails::getSplitGoodsDetailsList).orElse(Collections.emptyList()));
	}
	
	static boolean checkWeight(List<SplitGoodsDetails> splitGoodsDetailsList) {
		if (splitGoodsDetailsList != null && !splitGoodsDetailsList.isEmpty()) {
			return Optional.of(splitGoodsDetailsList)
					.flatMap(x -> x.stream()
							.map(y -> checkWeight(y))
							.filter(z -> z)
							.findFirst())
					.orElse(false);
		}
		else {
			return true;
		}
	}
	
	static boolean checkWeight(SplitGoodsDetails splitGoodsDetails) {
		return checkWeight(Optional.ofNullable(splitGoodsDetails).map(SplitGoodsDetails::getGrossWeight));
	}
	
	static boolean checkWeight(Equipment equipment) {
		return checkWeight(Optional.ofNullable(equipment).map(Equipment::getNetWeight));
	}
	
	static boolean checkWeight(Optional<Weight> weight) {
		return weight != null && weight.map(x -> x.getWeightValue() != null).orElse(false);
	}
	
	@SuppressWarnings("unchecked")
	@ValidationRuleInfo(ruleName = "hsCodeRequired")
	public List<ValidationError<BookingRequestContract>> hsCodeRequired(Contract contract, ValidationContext context) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();

		if (contract instanceof BookingRequestContract) {
			
			BookingRequestContract request = (BookingRequestContract)contract;
			
			List<CargoLine> cargoLines = request.getCargoLines();
			if (cargoLines != null) {
				for (CargoLine cargoLine : cargoLines) {
					if (!checkHsCode(cargoLine)) {
						errors.add(ValidationError.builder(messages, ERROR_201228).cargoLineNumber(cargoLine.getLineNumber()).build());
					}
				}
			}
			
		}
		
		return errors;
	}
	
	static boolean checkHsCode(CargoLine cargoLine) {
		return checkHsCode(cargoLine.getOuterPackage()); // XXX inner package and inner-inner package are not implemented yet
	}
	
	static boolean checkHsCode(OuterPackage outerPackage) {
		return Optional.ofNullable(outerPackage)
				.map(OuterPackage::getPackageDetails)
				.map(x -> x.getGoodsClassificationType() != null && !StringUtils.isBlank(x.getGoodsClassificationValue()))
				.orElse(false);
	}

	@ValidationRuleInfo(ruleName = "emptyPositioningDateRequiredWithShipFrom")
	public List<ValidationError<BookingRequestContract>> emptyPositioningDateRequiredWithShipFrom(Contract contract, ValidationContext context) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			assessHaulagePoints(request, errors, x -> x.isShipFrom() && x.calcDate(HaulageDateType.EmptyPositioningDate) == null, ERROR_201232);
		}
		return errors;
	}
	
	@ValidationRuleInfo(ruleName = "fullPickUpDateTimeRequiredWithShipFrom")
	public List<ValidationError<BookingRequestContract>> fullPickUpDateTimeRequiredWithShipFrom(Contract contract, ValidationContext context) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			assessHaulagePoints(request, errors, x -> x.isShipFrom() && x.calcDate(HaulageDateType.FullPickUpDateTime) == null, ERROR_201233);
		}
		return errors;
	}
	
	@SuppressWarnings("unchecked")
	private void assessHaulagePoints(BookingRequestContract request, List<ValidationError<BookingRequestContract>> errors, Predicate<HaulagePoint> p, String errorCode) {
		List<Equipment> equipments = request.getEquipments();
		if (equipments != null) {
			for (int i = 0, len = equipments.size(); i < len; i++) {
				Equipment equipment = equipments.get(i);
				EquipmentHaulage haulage = equipment.getHaulage();
				if (haulage != null) {
					List<HaulagePoint> haulagePoints = haulage.getPoints();
					if (haulagePoints != null) {
						for (HaulagePoint haulagePoint : haulagePoints) {
							if (p.test(haulagePoint)) {
								errors.add(ValidationError.builder(messages, errorCode).equipmentLineNumber(i + 1).build());
							}
						}
					}
				}
			}
		}
	}
	
	@ValidationRuleInfo(ruleName = "bookingOfficeRequired")
	@SuppressWarnings("unchecked")
	public List<ValidationError<BookingRequestContract>> bookingOfficeRequired(Contract contract, ValidationContext context) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			Optional<Location> bookingOffice = request.getTransactionLocations()
					.stream()
					.filter(x -> x.getLocationType() == LocationType.BookingOffice)
					.findFirst();
			if (!bookingOffice.isPresent()) {
				errors.add(ValidationError.builder(messages, ERROR_201236).build());
			}
		}
		return errors;
	}

	
	@ValidationRuleInfo(ruleName = "consistentTemperatureSettingsRequired")
	@SuppressWarnings("unchecked")
	public List<ValidationError<BookingRequestContract>> consistentTemperatureSettingsRequired(Contract contract, ValidationContext context) {
		Set<String> reeferAndHybridContainerTypes = referenceDataService.getContainersByTypeCategory(ContainerType.TYPE_CATEGORY_REEFER, ContainerType.TYPE_CATEGORY_HYBRID)
				.stream()
				.map(x -> x.getTypeCode())
				.collect(Collectors.toSet());
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			List<Temperature> temperatures = Optional.ofNullable(request.getEquipments())
					.orElse(Collections.emptyList())
					.stream()
					.filter(x -> x.getEquipmentSizeCode() != null && reeferAndHybridContainerTypes.contains(x.getEquipmentSizeCode().getSizeCodeValue()))
					.map(x -> x.getTemperature())
					.collect(Collectors.toList());
			if (!temperatures.stream().allMatch(x -> x != null && x.equals(temperatures.get(0)))) {
				errors.add(ValidationError.builder(messages, ERROR_200617).build());
			}
		}
		return errors;
	}
}
