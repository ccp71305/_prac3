package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.carrierrule.model.RuleParameters;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.util.CollectionSupport;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Various optional validations that may be configured on a per-carrier basis.
 * An OV must have the following method signature:
 * 
 * @ValidationRuleInfo(ruleName = "myMethodName")
 * public List<ValidationError<T>> myMethodName(CarrierRuleParams params, T contract, ValidationContext context);
 * 
 * The 'ruleName' property of the ValidationRuleInfo annotation determines how this
 * rule is referenced via the ConfigurationService.
 *
 */
@SuppressWarnings("unchecked")
public class OptionalValidations {

	static final String ERROR_201202 = "201202";
	
	static final String ERROR_201229 = "201229";
	
	static final String ERROR_201228 = "201228";
	
	static final String ERROR_201232 = "201232";
	
	static final String ERROR_201233 = "201233";
	
	static final String ERROR_201236 = "201236";
	
	static final String ERROR_200617 = "200617";
	
	static final String ERROR_201999 = "201999";
	
	static final String ERROR_201227 = "201227";
	
	static final String ERROR_233176 = "233176";
	
	static final String ERROR_233177 = "233177";

	static final String ERROR_233178 = "233178";

	static final String ERROR_233179 = "233179";

	static final String ERROR_233180 = "233180";

	static final String ERROR_233181 = "233181";

    static final String ERROR_233182 = "233182";

	static final String ERROR_233183 = "233183";

	public static final String SMBN_RULENAME = "submitterBookingNumberAllowed";

	public static final String SPOT_RATE_BOOKING_ALLOWED = "spotRateBookingAllowed";
	
	public static final String SPECIFIC_CHARGES_REQUIRED_RULE_NAME = "specificChargeTypesRequired";

	static final MessageSupport messages = new MessageSupport("OptionalValidations");
	public static final String SMART_CONTAINER_ALLOWED = "smartContainerAllowed";

	public static final String DGS_NET_WEIGHT_REQUIRED = "dgsNetWeightRequired";

	private ReferenceDataService referenceDataService;
	
	private Clock clock;
	
	@Inject
	public OptionalValidations(ReferenceDataService referenceDataService, Clock clock) {
		this.referenceDataService = referenceDataService;
		this.clock = clock;
	}

    @ValidationRuleInfo(ruleName = SMBN_RULENAME)
	public List<ValidationError<BookingRequestContract>> submitterBookingNumberAllowed(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
        return Collections.emptyList();
        // No validation required here. its a booking specific carrier setting.
    }

	@ValidationRuleInfo(ruleName = SPOT_RATE_BOOKING_ALLOWED)
	public List<ValidationError<BookingRequestContract>> spotRateBookingAllowed(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		return Collections.emptyList();
		// No validation required here. its a booking specific carrier setting.
	}

	@ValidationRuleInfo(ruleName = SMART_CONTAINER_ALLOWED)
	public List<ValidationError<BookingRequestContract>> smartContainerAllowed(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		return Collections.emptyList();
		// No validation required here. its a booker specific carrier setting.
	}


	@ValidationRuleInfo(ruleName = "contractOrTariffNumberRequired")
	public List<ValidationError<BookingRequestContract>> contractOrTariffNumberRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {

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
				List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
				errors.add(ValidationError.builder(messages, ERROR_201202).validationType(validationType).build());
				return errors;
			}
		}

		return Collections.emptyList();

	}

	@ValidationRuleInfo(ruleName = "cargoWeightRequired")
	public List<ValidationError<BookingRequestContract>> cargoWeightRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {

		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();

		if (contract instanceof BookingRequestContract) {

			BookingRequestContract request = (BookingRequestContract)contract;

			List<PackageDetails> packageDetails = request.calcPackageDetails();
			if (packageDetails.size() > 0) {
				for (PackageDetails packageDetail : packageDetails) {
					if (!checkWeight(packageDetail)) {
						errors.add(ValidationError.builder(messages, ERROR_201229).cargoLineNumber(packageDetail.getLineNumber()).validationType(validationType).build());
					}
				}
			} else {
				errors.add(ValidationError.builder(messages, ERROR_201229).cargoLineNumber(0).validationType(validationType).build());
			}
		}

		return errors;

	}

	static boolean checkWeight(PackageDetails packageDetails) {
		boolean ret = true;
		if (packageDetails != null &&
			(packageDetails.getPackageType() == PackageType.OUTER || packageDetails.getPackageType() == PackageType.SINGLELINE)){
			ret = checkWeight(packageDetails.getGoodsGrossWeight());
		}
		return ret;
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

	static boolean checkWeight(Weight weight) {
		return weight != null && !Strings.isNullOrEmpty(weight.getWeightValue());
	}

	@ValidationRuleInfo(ruleName = "hsCodeRequired")
	public List<ValidationError<BookingRequestContract>> hsCodeRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();

		if (contract instanceof BookingRequestContract) {

			BookingRequestContract request = (BookingRequestContract)contract;

			List<PackageDetails> packageDetails = request.calcPackageDetails();
			for (PackageDetails packageDetail : packageDetails) {
				if (!checkHsCode(packageDetail)) {
					errors.add(ValidationError.builder(messages, ERROR_201228).validationType(validationType).cargoLineNumber(packageDetail.getLineNumber()).build());
				}
			}
		}
		return errors;
	}

	static boolean checkHsCode(PackageDetails packageDetail) {
		if (packageDetail.getGoodsClassificationType() != null && !StringUtils.isBlank(packageDetail.getGoodsClassificationValue())) {
			return true;
		} else {
			return false;
		}
	}

	@ValidationRuleInfo(ruleName = "emptyPositioningDateRequiredWithShipFrom")
	public List<ValidationError<BookingRequestContract>> emptyPositioningDateRequiredWithShipFrom(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			assessHaulagePoints(request, errors, x -> x.isShipFrom() && x.calcDate(HaulageDateType.EmptyPositioningDate) == null, ERROR_201232, validationType);
		}
		return errors;
	}
	
	@ValidationRuleInfo(ruleName = "fullPickUpDateTimeRequiredWithShipFrom")
	public List<ValidationError<BookingRequestContract>> fullPickUpDateTimeRequiredWithShipFrom(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			assessHaulagePoints(request, errors, x -> x.isShipFrom() && x.calcDate(HaulageDateType.FullPickUpDateTime) == null, ERROR_201233, validationType);
		}
		return errors;
	}
	
	private void assessHaulagePoints(BookingRequestContract request, List<ValidationError<BookingRequestContract>> errors, Predicate<HaulagePoint> p, String errorCode, String validationType) {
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
								errors.add(ValidationError.builder(messages, errorCode).validationType(validationType).equipmentLineNumber(i + 1).build());
							}
						}
					}
				}
			}
		}
	}
	
	@ValidationRuleInfo(ruleName = "bookingOfficeRequired")
	public List<ValidationError<BookingRequestContract>> bookingOfficeRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			Optional<Location> bookingOffice = request.getTransactionLocations()
					.stream()
					.filter(x -> x.getLocationType() == LocationType.BookingOffice)
					.findFirst();
			if (!bookingOffice.isPresent()) {
				errors.add(ValidationError.builder(messages, ERROR_201236).validationType(validationType).build());
			}
		}
		return errors;
	}

	@ValidationRuleInfo(ruleName = "contractPartyRequired")
	public List<ValidationError<BookingRequestContract>> contractPartyRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract) contract;
			Optional<TransactionParty> contractParty = request.getTransactionParties()
					.stream()
					.filter(x -> x.getPartyRole().equals(PartyRole.ContractParty.name()))
					.findFirst();
			if (!contractParty.isPresent()) {
				errors.add(ValidationError.builder(messages, ERROR_233180).validationType(validationType).build());
			}
		}
		return errors;
	}

	private Set<String> calcReeferAndHybridContainerTypes() {
		return referenceDataService.getContainersByTypeCategory(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER, ContainerType.TYPE_CATEGORY_HYBRID))
				.stream()
				.map(x -> x.getTypeCode())
				.collect(Collectors.toSet());
	}
	
	@ValidationRuleInfo(ruleName = "consistentTemperatureSettingsRequired")
	public List<ValidationError<BookingRequestContract>> consistentTemperatureSettingsRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			Set<String> reeferAndHybridContainerTypes = calcReeferAndHybridContainerTypes();
			BookingRequestContract request = (BookingRequestContract)contract;

			HashSet<Temperature> temperatureHashSet = Optional.ofNullable(request.getEquipments())
					.orElse(Collections.emptyList())
					.stream()
					.filter(x -> x.getEquipmentSizeCode() != null
							&& reeferAndHybridContainerTypes.contains(x.getEquipmentSizeCode().getSizeCodeValue()))
					.map(Equipment::getTemperature).collect(Collectors.toCollection(HashSet::new));

			if (temperatureHashSet.size() >  1) {
				errors.add(ValidationError.builder(messages, ERROR_200617).validationType(validationType).build());
			}
		}
		return errors;
	}
	
	@ValidationRuleInfo(ruleName = "noDecimalsAllowedInTemperatureSettings")
	public List<ValidationError<BookingRequestContract>> noDecimalsAllowedInTemperatureSettings(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			Set<String> reeferAndHybridContainerTypes = calcReeferAndHybridContainerTypes();
			BookingRequestContract request = (BookingRequestContract)contract;
			List<String> equipmentTemperatures = Optional.ofNullable(request.getEquipments())
					.orElse(Collections.emptyList())
					.stream()
					.filter(x -> x.getEquipmentSizeCode() != null && reeferAndHybridContainerTypes.contains(x.getEquipmentSizeCode().getSizeCodeValue()))
					.map(x -> x.getTemperature())
					.filter(x -> x != null)
					.map(x -> x.getValue())
					.filter(x -> x != null)
					.collect(Collectors.toList());
			List<String> flashpoints = Optional.ofNullable(request.getPackageDetails())
					.orElse(Collections.emptyList())
					.stream()
					.flatMap(x -> Optional.ofNullable(x.getDangerousGoods()).orElse(Collections.emptyList()).stream())
					.map(x -> x.getShipmentFlashpoint())
					.filter(x -> x != null)
					.collect(Collectors.toList());
			if (!Stream.concat(equipmentTemperatures.stream(), flashpoints.stream()).allMatch(x -> x.indexOf(".") == -1)) {
				errors.add(ValidationError.builder(messages, ERROR_201999).validationType(validationType).build());
			}
		}
		return errors;
	}
	
	@ValidationRuleInfo(ruleName = "emergencyDangerousGoodsContactRequired")
	public List<ValidationError<BookingRequestContract>> emergencyDangerousGoodsContactRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			for (PackageDetails packageDetail : request.getPackageDetails()) {
				List<DangerousGoods> dangerousGoods = packageDetail.getDangerousGoods();
				if (dangerousGoods != null) {
					for (DangerousGoods dangerousGood : dangerousGoods) {
						Optional<Contact> contact = Optional.ofNullable(dangerousGood.getContacts())
								.orElse(Collections.emptyList())
								.stream()
								.filter(x -> x.getContactType() == ContactType.EmergencyDangerousGoodsContact)
								.findFirst();
						if (!contact.isPresent() || 
							StringUtils.isBlank(contact.get().getName()) ||
							contact.get().getPhones() == null || 
							contact.get().getPhones().isEmpty() || 
							contact.get().getPhones().stream().allMatch(StringUtils::isBlank)) {
							errors.add(ValidationError.builder(messages, ERROR_201227).validationType(validationType).cargoLineNumber(packageDetail.getLineNumber()).build());
						}
					}
				}
			}
		}
		return errors;
	}
	
	@ValidationRuleInfo(ruleName = "basicFreightOriginAndDestinationChargesRequired")
	public List<ValidationError<BookingRequestContract>> basicFreightOriginAndDestinationChargesRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			String countryName = Optional.ofNullable(context.getTransactionLocationAddInfoList())
					.orElse(Collections.emptySet())
					.stream()
					.filter(x -> x.getLocationType() == LocationType.PlaceOfReceipt)
					.findFirst()
					.flatMap(y -> Optional.ofNullable(y.getCountry()))
					.map(z -> z.getStandardName())
					.orElse(null);
			Set<ChargeType> charges = Optional.ofNullable(request.getAllCharges())
					.orElse(Collections.emptyList())
					.stream()
					.map(x -> x.getChargeType())
					.collect(Collectors.toSet());
			if (!(charges.contains(ChargeType.OceanFreight) &&
					charges.contains(ChargeType.OriginTerminalHandling) &&
					charges.contains(ChargeType.DestinationTerminalHandling))) {
				errors.add(ValidationError.builder(messages, ERROR_233176).validationType(validationType).placeOfReceiptCountryName(countryName).build());
			}
		}
		return errors;
	}
	
	@ValidationRuleInfo(ruleName = "departureDatesMustBeInTheFuture")
	public List<ValidationError<BookingRequestContract>> departureDatesMustBeInTheFuture(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		OffsetDateTime now = OffsetDateTime.ofInstant(clock.instant(), ZoneOffset.UTC.normalized());
		if (contract instanceof BookingRequestContract) {
			BookingRequestContract request = (BookingRequestContract)contract;
			List<Leg> legs = request.getTransportLegs();
			if (legs != null) {
				for (Leg leg : legs) {
					Location location = leg.getStartLocation();
					if (location != null && location.getLocationDates() != null) {
						for (LocationDate locationDate : location.getLocationDates()) {
							LocationDateType locationDateType = locationDate.getType();
							if (locationDate != null && locationDate.getLocalDateTime() != null && locationDate.getLocalDateTime().atOffset(ZoneOffset.UTC).isBefore(now) &&
									(locationDateType == LocationDateType.EarliestDepartureDate || locationDateType == LocationDateType.EstimatedDepartureDate)) {
								String invalidFieldName = locationDateType == LocationDateType.EstimatedDepartureDate ? "ETD" : "Earliest Departure Date";
								errors.add(ValidationError.builder(messages, ERROR_233177).validationType(validationType).invalidFieldName(invalidFieldName).build());
							}
						}
					}
				}
			}
			List<Location> locations = request.getTransactionLocations();
			if (locations != null) {
				for (Location location : locations) {
					if (location.getLocationDates() != null) {
						for (LocationDate locationDate : location.getLocationDates()) {
							LocationDateType locationDateType = locationDate.getType();
							if (locationDate != null && locationDate.getLocalDateTime() != null && locationDate.getLocalDateTime().atOffset(ZoneOffset.UTC).isBefore(now) &&
									(locationDateType == LocationDateType.EarliestDepartureDate || locationDateType == LocationDateType.EstimatedDepartureDate)) {
								String invalidFieldName = locationDateType == LocationDateType.EstimatedDepartureDate ? "ETD" : "Earliest Departure Date";
								errors.add(ValidationError.builder(messages, ERROR_233177).validationType(validationType).invalidFieldName(invalidFieldName).build());
							}
						}
					}
				}
			}
		}
		return errors;
	}
	
	@ValidationRuleInfo(ruleName = "transportModeRequiredForPreOrOnCarriageLegs")
	public List<ValidationError<BookingRequestContract>> transportModeRequiredForPreOrOnCarriageLegs(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract) {
			List<Leg> legs = ((BookingRequestContract) contract).getTransportLegs();
			if (legs != null) {
				int count_pre = 1, count_on = 1;
				for (Leg leg : legs) {
					// use the supplied sequence number if present (EDI), 
					// otherwise manage a count 
					String seqNo = leg.getSequenceNumber();
					if (leg.getStage() == TransportStageType.PreCarriage) {
						seqNo = seqNo != null ? seqNo : String.valueOf(count_pre);
						if (leg.getMode() == null) {
							errors.add(ValidationError.builder(messages, ERROR_233178).validationType(validationType).transportsequenceNo(seqNo).build());
						}
						count_pre++;
					}
					else if (leg.getStage() == TransportStageType.OnCarriage) {
						seqNo = seqNo != null ? seqNo : String.valueOf(count_on);
						if (leg.getMode() == null) {
							errors.add(ValidationError.builder(messages, ERROR_233179).validationType(validationType).transportsequenceNo(seqNo).build());
						}
						count_on++;
					}
				}
			}
		}
		return errors;
	}
	
	@ValidationRuleInfo(ruleName = SPECIFIC_CHARGES_REQUIRED_RULE_NAME)
	public List<ValidationError<BookingRequestContract>> specificChargeTypesRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
		if (contract instanceof BookingRequestContract && params != null) {
			BookingRequestContract request = (BookingRequestContract)contract;
			Set<ChargeType> requiredChargeTypes = params.getChargeTypes() != null ? new TreeSet<>(params.getChargeTypes()) : Collections.emptySet();
			if (requiredChargeTypes.contains(ChargeType.AllCharges)) {
				requiredChargeTypes = ChargeType.ALL;
			}
			Set<ChargeType> presentChargeTypes = request.getAllCharges()
					.stream()
					.map(Charge::getChargeType)
					.collect(Collectors.toSet());
			if (!presentChargeTypes.containsAll(requiredChargeTypes)) {
				errors.add(ValidationError.builder(messages, ERROR_233181)
						.requiredValues(requiredChargeTypes.stream()
								.map(ChargeType::getDescription)
								.collect(Collectors.joining(", ")))
						.build());
			}
		}
		return errors;
	}

	@ValidationRuleInfo(ruleName = "dangerousGoodsAndNonDangerousGoodsMustNotBeInSameBooking")
    public List<ValidationError<BookingRequestContract>> dangerousGoodsAndNonDangerousGoodsMustNotBeInSameBooking(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
        List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
        boolean hasDangerousGoods = false;
        boolean hasNonDangerousGoods = false;
        if (contract instanceof BookingRequestContract) {
            BookingRequestContract request = (BookingRequestContract)contract;
            for (PackageDetails packageDetail : request.getPackageDetails()) {
                List<DangerousGoods> dangerousGoods = packageDetail.getDangerousGoods();
                if(dangerousGoods != null && dangerousGoods.size() > 0) {
                    hasDangerousGoods = true;
                }
                else {
                    hasNonDangerousGoods = true;
                }
            }
            if(hasDangerousGoods && hasNonDangerousGoods) {
                errors.add(ValidationError.builder(messages, ERROR_233182).validationType(validationType).build());
            }
        }
        return errors;
    }

    @ValidationRuleInfo(ruleName = "partyAddressRequired")
    public List<ValidationError<BookingRequestContract>> partyAddressRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {
        List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();
        for (TransactionParty party : contract.getTransactionParties()) {
			if (StringUtils.isNotEmpty(party.getPartyName()) &&
					(PartyRole.Forwarder.name().equalsIgnoreCase(party.getPartyRole()) || PartyRole.Shipper.name().equalsIgnoreCase(party.getPartyRole()))) {
                if (party.getAddress() == null ||
                        (StringUtils.isEmpty(party.getAddress().getUnstructuredAddress01()) && StringUtils.isEmpty(party.getAddress().getUnstructuredAddress02()) &&
                                StringUtils.isEmpty(party.getAddress().getUnstructuredAddress03()) && StringUtils.isEmpty(party.getAddress().getUnstructuredAddress04()) &&
                                StringUtils.isEmpty(party.getAddress().getStreet01()))) {
                    errors.add(ValidationError.builder(messages, ERROR_233181).validationType(validationType).requiredValues(party.getPartyRole() + " address").build());
                }
            }
        }
        return errors;
    }


	@ValidationRuleInfo(ruleName = DGS_NET_WEIGHT_REQUIRED)
	public List<ValidationError<BookingRequestContract>> dgsNetWeightRequired(RuleParameters params, Contract contract, ValidationContext context, String validationType) {

		List<ValidationError<BookingRequestContract>> errors = new ArrayList<ValidationError<BookingRequestContract>>();

		if (contract instanceof BookingRequestContract) {

			BookingRequestContract request = (BookingRequestContract)contract;

			List<PackageDetails> packageDetails = request.calcPackageDetails();
			if (packageDetails != null && !packageDetails.isEmpty()) {
				for (PackageDetails packageDetail : packageDetails) {
					//when a cargo has dangerous goods, cargo net weight becomes mandatory when this OV is chosen.
					if (packageDetail!= null && packageDetail.hasDangerousGoods() && packageDetail.getGoodsNetWeight() == null ) {
						errors.add(ValidationError.builder(messages, ERROR_233183).cargoLineNumber(packageDetail.getLineNumber()).validationType(validationType).build());
					}
				}
			}
		}

		return errors;

	}



}
