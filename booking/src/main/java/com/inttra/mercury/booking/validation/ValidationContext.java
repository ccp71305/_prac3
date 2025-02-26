package com.inttra.mercury.booking.validation;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.util.CollectionSupport;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Only Getters and Adders */
@NoArgsConstructor
public class ValidationContext {

	private static final Logger logger = LoggerFactory.getLogger(ValidationContext.class);

	@Getter
	private InttraPrincipal actor;

	@Getter
	@Setter
	private Booking booking;

	@Getter
	private Map<PartyRole, TransactionParty> resolvedParties = new HashMap<>();

	@Getter
	private Map<PartyRole, TransactionParty> nonCodedParties = new HashMap<>();

	@Getter
	private Set<LocationAdditionalInfo> transactionLocationAddInfoList = new HashSet<>();

	@Getter
	private List<ValidationRule> validationRules = new ArrayList<>();

	@Getter
	private List<ValidationError> validationErrors = new ArrayList<>();

	@Getter
	private Channel channel;

	@Getter
	@Setter
	private Set<ContainerType> containerTypeSet = new HashSet<>();

	@Getter
	@Setter
	private Set<PackageType> packageTypeSet = new HashSet<>();

	private NetworkParticipantService networkParticipantService;


	public ValidationContext(final InttraPrincipal actor, final Booking booking,
							 final Set<TransactionParty> resolvedParties,
							 final Set<TransactionParty> nonCodedParties,
							 final Set<LocationAdditionalInfo> transactionLocationAddInfoList,
							 final Channel channel, final Set<PackageType> packageTypeSet, final Set<ContainerType> containerTypeSet, final NetworkParticipantService networkParticipantService) {
		this.actor = actor;
		this.booking = booking;
		this.resolvedParties = Optional.ofNullable(resolvedParties).orElse(Collections.emptySet())
				.stream().collect(Collectors.toMap(Party::calcPartyRole, p -> p, (p1, p2) -> p1));
		this.nonCodedParties = Optional.ofNullable(nonCodedParties).orElse(Collections.emptySet())
				.stream().collect(Collectors.toMap(Party::calcPartyRole, p -> p, (p1, p2) -> p1));
		this.transactionLocationAddInfoList = transactionLocationAddInfoList;
		this.channel = channel;
		this.packageTypeSet = packageTypeSet;
		this.containerTypeSet = containerTypeSet;
		this.networkParticipantService = networkParticipantService;
	}

	public Party getCarrier() {

		if (booking != null && booking.calcState() == BookingState.REQUEST) {
			// The the first carrier response or shipper cancel will return current resolved parties
			return resolvedParties.getOrDefault(PartyRole.Carrier, null);
		} else {
			// Otherwise, return calcCarrier which returns first carrier's or first request's resolved party
			return Optional.ofNullable(booking)
					.map(b -> b.calcCarrier())
					.orElse(resolvedParties.getOrDefault(PartyRole.Carrier, null));
		}
	}

	public Party getBooker() {
		return resolvedParties.getOrDefault(PartyRole.Booker, null);
	}

	public Party getShipper(Contract contract) {
		return getResolvedPartyOrFallback(PartyRole.Shipper, contract);
	}

	public Party getForwarder(Contract contract) {
		return getResolvedPartyOrFallback(PartyRole.Forwarder, contract);
	}

	/**
	 * Return a resolved party of the supplied role, or attempt to find one from
	 * the contract.
	 */
	Party getResolvedPartyOrFallback(PartyRole partyRole, Contract contract) {
		TransactionParty party = resolvedParties.getOrDefault(partyRole, null);
		if (party != null) {
			return party;
		}
		else {
			return contract.getParty(partyRole);
		}
	}

	public Party getConsignee(Contract contract) {
		return getResolvedPartyOrFallback(PartyRole.Consignee, contract);
	}

	public Party getContractParty(Contract contract) {
		return getResolvedPartyOrFallback(PartyRole.ContractParty, contract);
	}

	public void addValidationRule(ValidationRule validationRule) {
		validationRules.add(validationRule);
	}

	public void addAllValidationError(List<ValidationError> validationErrors) {
		this.validationErrors.addAll(validationErrors);
	}

	public void addValidationError(ValidationError validationError) {
		this.validationErrors.add(validationError);
	}

	public boolean hasValidationError() {
		return !this.validationErrors.isEmpty() && validationErrors.stream().filter(o -> o != null && o.getValidationType() != null).anyMatch(o -> o.getValidationType().equalsIgnoreCase(ValidationType.ERROR.getValidationType()));
	}

	private boolean isActivated(List<Condition> conditions) {
		return conditions == null
				? true
						: conditions.stream().map(this::isActivated).reduce(true, (a, b) -> a && b);
	}

	public boolean isActivated(List<Condition> conditions, ConditionOperator conditionOperator) {
		// base case - no special conditions
		if (conditions == null) {
			return true;
		} else {
			if (ConditionOperator.AND.equals(conditionOperator)) {
				for (Condition condition : conditions) {
					if (!isActivated(condition)) {
						return false;
					}
				}
				return true;
			} else if (ConditionOperator.OR.equals(conditionOperator)) {
				for (Condition condition : conditions) {
					if (isActivated(condition)) {
						return true;
					}
				}
				return false;
			} else {
				// if Operator is null or not configured properly- ignore rule conditions
				return false;
			}
		}
	}

	private boolean isActivated(Condition condition) {
		TargetType targetType = condition.getTargetType();
		ValueType valueType = condition.getValueType();
		Set<LocationAdditionalInfo> addInfo = getTransactionLocationAddInfoList();
		switch (targetType) {
			case BOOKER:
				Party booker = getBooker();
				if (booker != null && valueType.equals(ValueType.INTTRA_COMPANY_ID)) {
					return test(condition.getOperator(),
							CollectionSupport.set(booker.getPartyId()),
							condition.getValues());
				} else if (booker != null && valueType.equals(ValueType.GLOBAL_PARENT_ID)) {
					Optional<NetworkParticipant> networkParticipantOptional = networkParticipantService.getByInttraCompanyId(booker.getPartyId());
					if (networkParticipantOptional.isPresent()) {
						Integer globalParentId = 0;
						if (networkParticipantOptional.get().getGlobalParentId() != null) {
							globalParentId = networkParticipantOptional.get().getGlobalParentId();
						}
						return test(condition.getOperator(),
								CollectionSupport.set(Integer.toString(globalParentId)),
								condition.getValues());
					} else {
						return false;
					}
				} else {
					return false;
				}
			case PLACE_OF_RECEIPT:
				if (valueType.equals(ValueType.COUNTRY_CODE)) {
					if (addInfo != null) {
						Set<String> countryCodes =
								addInfo
										.stream()
										.filter(x -> x.getCountry() != null && LocationType.PlaceOfReceipt == x.getLocationType())
										.map(x -> String.valueOf(x.getCountryISO2Code().orElseGet(null)))
										.filter(Objects::nonNull)
										.collect(Collectors.toSet());
						return test(condition.getOperator(), countryCodes, condition.getValues());
					} else {
						return false;
					}
				} else if (valueType.equals(ValueType.UNLOC)) {
					if (addInfo != null) {
						Set<String> locationCodes =
								addInfo
										.stream()
										.filter(x -> x.getGeography() != null && LocationType.PlaceOfReceipt == x.getLocationType())
										.map(x -> String.valueOf(x.getGeography().getUnLocode()))
										.filter(Objects::nonNull)
										.collect(Collectors.toSet());
						return test(condition.getOperator(), locationCodes, condition.getValues());
					} else {
						return false;
					}
				}
			case CHANNEL:
				if (channel != null) {
					return test(
							condition.getOperator(),
							CollectionSupport.set(String.valueOf(channel)),
							condition.getValues());
				} else {
					return false;
				}
			case PLACE_OF_DELIVERY:
				if (valueType.equals(ValueType.COUNTRY_CODE)) {
					if (addInfo != null) {
						Set<String> countryCodes =
								addInfo
										.stream()
										.filter(x -> x.getCountry() != null && LocationType.PlaceOfDelivery == x.getLocationType())
										.map(x -> String.valueOf(x.getCountryISO2Code().orElseGet(null)))
										.filter(Objects::nonNull)
										.collect(Collectors.toSet());
						return test(condition.getOperator(), countryCodes, condition.getValues());
					} else {
						return false;
					}
				} else if (valueType.equals(ValueType.UNLOC)) {
					if (addInfo != null) {
						Set<String> locationCodes =
								addInfo
										.stream()
										.filter(x -> x.getGeography() != null && LocationType.PlaceOfDelivery == x.getLocationType())
										.map(x -> String.valueOf(x.getGeography().getUnLocode()))
										.filter(Objects::nonNull)
										.collect(Collectors.toSet());
						return test(condition.getOperator(), locationCodes, condition.getValues());
					} else {
						return false;
					}
				}
			case BOOKERS_LOCATION:
			case SUBMITTER_LOCATION:
				return true; // TODO - to be implemented in case if any conditions ar to be defined on these two targetTypes. for now defaulting to true.
			case OOG_HEIGHT:
			case OOG_WIDTH:
			case OOG_LENGTH:
				return true;
			default:
				throw new IllegalArgumentException(String.format("Unknown target %s", targetType));
		}
	}


	private static List<Equipment> getEquipment(Contract contract) {
		List<Equipment> equipments = null;
		BookingRequestContract bookingRequestContract = null;
		ConfirmPendingMessage confirmPendingMessage = null;
		if(contract instanceof BookingRequestContract){
			bookingRequestContract = (BookingRequestContract) contract;
			equipments = bookingRequestContract.getEquipments();
		}else if(contract instanceof ConfirmPendingMessage){
			confirmPendingMessage = (ConfirmPendingMessage) contract;
			equipments = confirmPendingMessage.getEquipments();
		}
		return equipments;
	}

	private boolean isOOGActivated(Condition condition, OutOfGaugeDetails outOfGaugeDetails) {
		TargetType dimType = condition.getTargetType();
		ValueType valueType = condition.getValueType();
		boolean result = false;
		switch (dimType) {
			case OOG_HEIGHT:
			case OOG_WIDTH:
			case OOG_LENGTH:
				Dimension dimension = null;
				if (dimType == TargetType.OOG_LENGTH) {
					dimension = outOfGaugeDetails.getLength();
				} else if (dimType == TargetType.OOG_WIDTH) {
					dimension = outOfGaugeDetails.getWidth();
				} else if (dimType == TargetType.OOG_HEIGHT) {
					dimension = outOfGaugeDetails.getHeight();
				}
				if (dimension != null && dimension.getType() != null
						&& dimension.getValue() != null) {
					Double convertedIput = dimension.getValue();
					if (valueType.equals(ValueType.FEET)) {
						convertedIput = ValidationHelper.convertToFeet(dimension.getType(), dimension.getValue());
					} else if (valueType.equals(ValueType.METER)) {
						convertedIput = ValidationHelper.convertToMetre(dimension.getType(), dimension.getValue());
					}

					result = test(condition.getOperator(), CollectionSupport.set(convertedIput), condition.getValues());
				}
				break;
			default:
				result = true;

		}
		return result;
	}

	static final boolean test(Operator op, Set<?> actual, List<?> configuredRuleList) {
		Set<?> configured = new HashSet<>(configuredRuleList);
		actual.remove(null);
		configured.remove(null);
		boolean result;
		if (actual.isEmpty() || configured.isEmpty()) {
			result = false;
		} else if (op == Operator.IN) {
			result = !Collections.disjoint(actual, configured);
		} else if(op == Operator.LESS_THAN_OR_EQUAL){
			try {
				Double input = Double.parseDouble(actual.iterator().next().toString());
				Double expected = Double.parseDouble(configured.iterator().next().toString());
				if(input <= expected){
					result = true;
				}else{
					result = false;
				}
			}catch (Exception e){
				result = false;
			}
		} else if(op == Operator.GREATER_THAN_OR_EQUAL){
			try {
				Double input = Double.parseDouble(actual.iterator().next().toString());
				Double expected = Double.parseDouble(configured.iterator().next().toString());
				if(input >= expected){
					result = true;
				}else{
					result = false;
				}
			}catch (Exception e){
				result = false;
			}

		}else if(op == Operator.LESS_THAN){
			try {
				Double input = Double.parseDouble(actual.iterator().next().toString());
				Double expected = Double.parseDouble(configured.iterator().next().toString());
				if(input < expected){
					result = true;
				}else{
					result = false;
				}
			}catch (Exception e){
				result = false;
			}

		}else if(op == Operator.GREATER_THAN){
			try {
				Double input = Double.parseDouble(actual.iterator().next().toString());
				Double expected = Double.parseDouble(configured.iterator().next().toString());
				if(input > expected){
					result = true;
				}else{
					result = false;
				}
			}catch (Exception e){
				result = false;
			}

		}else if (op == Operator.EQ){
			result = actual.equals(configured);
		}else {
			result = Collections.disjoint(actual, configured);
		}
		return result;
	}

	public Locale getLocale() {
		if (actor instanceof User) {
			User user = (User)actor;
			String preferredLanguage = user.getPreferredLanguage();
			if (StringUtils.isNotBlank(preferredLanguage)) {
				// auth represents this as lang_country formatted string, e.g. fr_FR
				String[] parts = preferredLanguage.split("_", 2);
				if (parts.length == 1) {
					return new Locale(parts[0]);
				}
				else {
					return new Locale(parts[0], parts[1]);
				}
			}
			else {
				return Locale.getDefault();
			}
		}
		else {
			return Locale.getDefault();
		}
	}

	public boolean isConditionActivated(Condition condition) {
		if(condition != null){
			return isActivated(condition);
		}else{
			return false;
		}
	}

	public Condition getCondition(List<Condition> conditions,TargetType targetType) {
		return conditions.stream().filter(cond -> cond !=null
				&& cond.getTargetType() != null && cond.getTargetType() == targetType).findFirst().orElse(null);
	}

	//requires custom handling
	public Map<String,OutOfGaugeDetails> evaluateOOGConditions(List<Condition> conditions, ConditionOperator conditionOperator,Contract contract) {
		Map<String,OutOfGaugeDetails> result = new HashMap<>();
		if (conditions == null) {
			result = null;
		} else {
			List<Equipment> equipments = getEquipment(contract);
			Integer equipmentLineNumber = 0;
			for (Equipment equipment : equipments) {
				++equipmentLineNumber;
				if (equipment != null && equipment.getEquipmentOutOfGaugeDetails() != null) {
					OutOfGaugeDetails outOfGaugeDetails = equipment.getEquipmentOutOfGaugeDetails();
					if (ConditionOperator.AND.equals(conditionOperator)) {
						for (Condition condition : conditions) {
							if (!isOOGActivated(condition, outOfGaugeDetails)) {
								return null;
							}
						}
						result.put(equipmentLineNumber.toString(),outOfGaugeDetails);
						return result;
					} else if (ConditionOperator.OR.equals(conditionOperator)) {
						for (Condition condition : conditions) {
							if (isOOGActivated(condition, outOfGaugeDetails)) {
								result.put(equipmentLineNumber.toString(),outOfGaugeDetails);
								return result;
							}
						}
					} else {
						// if Operator is null or not configured properly- ignore rule conditions
						result = null;
					}
				}
			}
		}
		return result;
	}

}
