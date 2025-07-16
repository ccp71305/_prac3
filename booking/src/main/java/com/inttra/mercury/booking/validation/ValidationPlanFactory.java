package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.RuleParameters;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.validation.CargoValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.EquipmentValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.HeaderValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.LegValidations;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.inbound.decline.validation.CommentValidations;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.validation.LocationValidations;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Singleton
@Builder
@Slf4j
public class ValidationPlanFactory {

	public static final String INTTRA_COMPANY_ID = "1000";

	private CarrierValidations carrierValidations;

	private BookerValidations bookerValidations;

	private InttraValidations inttraValidations;

	private PartyValidations partyValidations;

	private com.inttra.mercury.booking.validation.HeaderLocationValidations headerLocationValidations;

	private com.inttra.mercury.booking.inbound.confirmation.validation.HeaderLocationValidations confirmPendingHeaderLocationValidations;

	private com.inttra.mercury.booking.inbound.confirmation.validation.PartyValidations confirmPendingPartyValidations;

	private OptionalValidations optionalValidations;

	private OptionalValidationsService optionalValidationsService;

	private static final ConcurrentMap<ValidationRuleCacheKey, ValidationRule> optionalValidationRuleCache = new ConcurrentHashMap<>();

	private RequestLegValidations requestLegValidations;

	private com.inttra.mercury.booking.inbound.confirmation.validation.ReferenceValidations confirmPendingReferenceValidations;

	private com.inttra.mercury.booking.validation.ReferenceValidations requestAmendReferenceValidations;

	private LegValidations confirmPendingLegValidations;

	private CommentValidations declineCommentValidations;

	private EquipmentValidations confirmPendingEquipmentValidations;

	private CargoValidations confirmPendingCargoValidations;

	private HeaderValidations confirmPendingHeaderValidations;

	private com.inttra.mercury.booking.inbound.decline.validation.HeaderValidations declineHeaderValidations;

	private com.inttra.mercury.booking.model.request.validation.EquipmentValidations requestAmendEquipmentValidations;

	private com.inttra.mercury.booking.model.request.validation.CargoValidations requestAmendCargoValidations;

	private LocationValidations requestAmendLocationValidations;
	
	private DimensionValidations dimensionValidations;

	private MoveTypeValidations moveTypeValidations;
	
	private RequestAmendDocumentValidations requestAmendDocumentValidations;

	@Inject
	public ValidationPlanFactory(
			CarrierValidations carrierValidations,
			BookerValidations bookerValidations,
			InttraValidations inttraValidations,
			PartyValidations partyValidations,
			com.inttra.mercury.booking.validation.HeaderLocationValidations headerLocationValidations,
			com.inttra.mercury.booking.inbound.confirmation.validation.HeaderLocationValidations confirmPendingHeaderLocationValidations,
			com.inttra.mercury.booking.inbound.confirmation.validation.PartyValidations confirmPendingPartyValidations,
			OptionalValidations optionalValidations,
			OptionalValidationsService optionalValidationsService,
			RequestLegValidations requestLegValidations,
			com.inttra.mercury.booking.inbound.confirmation.validation.ReferenceValidations confirmPendingReferenceValidations,
			com.inttra.mercury.booking.validation.ReferenceValidations requestAmendReferenceValidations,
			LegValidations confirmPendingLegValidations,
			CommentValidations declineCommentValidations,
			EquipmentValidations confirmPendingEquipmentValidations,
			CargoValidations confirmPendingCargoValidations,
			HeaderValidations confirmPendingHeaderValidations,
			com.inttra.mercury.booking.inbound.decline.validation.HeaderValidations declineHeaderValidations,
			com.inttra.mercury.booking.model.request.validation.EquipmentValidations requestAmendEquipmentValidations,
			com.inttra.mercury.booking.model.request.validation.CargoValidations requestAmendCargoValidations,
			LocationValidations requestAmendLocationValidations,
			DimensionValidations dimensionValidations,
			MoveTypeValidations moveTypeValidations, 
			RequestAmendDocumentValidations requestAmendDocumentValidations) {

		this.carrierValidations = carrierValidations;
		this.bookerValidations = bookerValidations;
		this.inttraValidations = inttraValidations;
		this.partyValidations = partyValidations;
		this.headerLocationValidations = headerLocationValidations;
		this.confirmPendingHeaderLocationValidations = confirmPendingHeaderLocationValidations;
		this.confirmPendingPartyValidations = confirmPendingPartyValidations;
		this.optionalValidations = optionalValidations;
		this.optionalValidationsService = optionalValidationsService;
		this.requestLegValidations = requestLegValidations;
		this.confirmPendingReferenceValidations = confirmPendingReferenceValidations;
		this.requestAmendReferenceValidations = requestAmendReferenceValidations;
		this.confirmPendingLegValidations = confirmPendingLegValidations;
		this.declineCommentValidations = declineCommentValidations;
		this.confirmPendingEquipmentValidations = confirmPendingEquipmentValidations;
		this.confirmPendingCargoValidations = confirmPendingCargoValidations;
		this.confirmPendingHeaderValidations = confirmPendingHeaderValidations;
		this.declineHeaderValidations = declineHeaderValidations;
		this.requestAmendEquipmentValidations = requestAmendEquipmentValidations;
		this.requestAmendCargoValidations = requestAmendCargoValidations;
		this.requestAmendLocationValidations = requestAmendLocationValidations;
		this.dimensionValidations = dimensionValidations;
		this.moveTypeValidations = moveTypeValidations;
		this.requestAmendDocumentValidations = requestAmendDocumentValidations;
	}

	public ValidationPlan newValidationPlan(Contract contract, ValidationContext context) {
		List<ValidationRule<Contract>> rules = new ArrayList<>();
		rules.add(ValidationSupport::mustBeJsr303Valid);
		return new ValidationPlan(rules);
	}

	public ValidationPlan newValidationPlan(CancelMessage cancelMessage, ValidationContext context) {
		List<ValidationRule<CancelMessage>> rules = new ArrayList<>();
		rules.add(ValidationSupport::mustBeJsr303Valid);
		rules.add(partyValidations::checkPartyRoleCountForCancel);
		rules.add(carrierValidations::bookingMustExist);
		rules.add(partyValidations::checkParties);
		rules.add(partyValidations::checkForContactMaxOccurance);
		rules.add(carrierValidations::matchCarrierOnRecord);
		rules.add(carrierValidations::smartContainerAllowed);
		rules.add(bookerValidations::rejectIfNonInttra);
		return new ValidationPlan(rules);
	}

	public ValidationPlan newValidationPlan(BookingRequestContract bookingRequestContract, ValidationContext context) {
		List<ValidationRule<BookingRequestContract>> rules = new ArrayList<>();
		rules.add(ValidationSupport::mustBeJsr303Valid);
		// XXX the party and header location rules all attempt to cast
		// the Contract to BookingRequestContract and will fail if
		// a different object type is supplied
		rules.add(dimensionValidations::validateDimensions);
		rules.add(moveTypeValidations::checkMoveTypeExists);
		rules.add(partyValidations::checkParties);
		rules.add(partyValidations::checkPartyRoleCountForRequestAmend);
		rules.add(partyValidations::checkForContactMaxOccurance);
		rules.add(headerLocationValidations::executeHeaderLocationRules);
		rules.add(partyValidations::checkShipperFreightForwarderExists); // TODO why under ValidationPlan, Refactor, should be handled during PartyResolution for main booking parties : C, B, S/F
		rules.add(partyValidations::checkShipperFreightForwarderPartyId); // TODO same as above

		rules.add(requestLegValidations::executeRequestLegRules);
		rules.add(requestAmendReferenceValidations::checkNotBothExistContractNumberTarrifNumber);
		rules.add(requestAmendLocationValidations::checkForLocationDates);
		rules.add(requestAmendLocationValidations::checkForHeaderLocationDateRangeAndFormat);
		rules.add(partyValidations::checkForCharges);
		rules.add(requestAmendReferenceValidations::checkReferenceLength);
		rules.add(partyValidations::checkForHaulageParties);
		rules.add(carrierValidations::smartContainerAllowed);
		rules.add(inttraValidations::isBookingFromOrToSanctionedCountry);
		rules.add(carrierValidations::dgsNetWeightRequired);
		rules.add(carrierValidations::isRoRoAllowed);
		rules.add(carrierValidations::isBreakbulkAllowed);
		rules.add(carrierValidations::outOfGaugeWithinConstraints);

		if (bookingRequestContract.getBookingStateValue() == BookingState.REQUEST) {
			rules.add(bookerValidations::carrierReferenceNumberMustBeUnique);
			rules.add(requestAmendEquipmentValidations::checkEquipmentCount);
			rules.add(requestAmendCargoValidations::checkCargoCount);
			rules.add(carrierValidations::doesCarrierAllowSMBN);
			rules.add(bookerValidations::checkShipmentIdExists);

		} else if (bookingRequestContract.getBookingStateValue() == BookingState.AMEND) {
			rules.add(bookerValidations::carrierReferenceNumberMustMatch);
			rules.add(carrierValidations::matchCarrierOnRecord);
			rules.add(bookerValidations::rejectIfNonInttra);
			rules.add(bookerValidations::checkForBookerParty);
			rules.add(carrierValidations::isRequestToAmendStateTransitionAllowed);//ION-9971
			rules.add(carrierValidations::isAmendToAmendStateTransitionAllowed);//ION-9971
		}
		addOVRules(context, rules);
		rules.add(requestAmendEquipmentValidations::executeEquipmentValidations);
		rules.add(requestAmendCargoValidations::executeCargoValidations);
		rules.add(requestAmendDocumentValidations::validateNumberOfSeaWayBills);

		return new ValidationPlan(rules);
	}

	private void addOVRules(ValidationContext context, List<ValidationRule<BookingRequestContract>> rules) {
		rules.addAll(calcCarrierRules(context)
				.stream()
				.map(x -> getOptionalValidationRule(x.getRuleName(), x.getRuleParameters(), x.getValidationType()))
				.filter(Objects::nonNull)
				.collect(Collectors.toList()));
		rules.addAll(calcInttraOVRules(context)
				.stream()
				.map(x -> getOptionalValidationRule(x.getRuleName(), x.getRuleParameters(), x.getValidationType()))
				.filter(Objects::nonNull)
				.collect(Collectors.toList()));
	}

	public ValidationPlan newValidationPlan(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
		List<ValidationRule<ConfirmPendingMessage>> rules = new ArrayList<>();
		rules.add(ValidationSupport::mustBeJsr303Valid);
		rules.add(carrierValidations::isBreakbulkAllowed);
		rules.add(carrierValidations::isRoRoAllowed);
		rules.add(confirmPendingEquipmentValidations::checkForMaxContainerCount);
		rules.add(confirmPendingHeaderLocationValidations::executeHeaderLocationRules);
		rules.add(confirmPendingPartyValidations::executeConfirmPendingPartyValidations);
		rules.add(confirmPendingReferenceValidations::checkReferenceLength);
		rules.add(confirmPendingEquipmentValidations::equipmentNumberDuplicateCheck);
		rules.add(confirmPendingCargoValidations::executeCargoValidations);
		rules.add(confirmPendingEquipmentValidations::checkEquipmentCodes);
		// This validation is needed to ensure CBN should be provided,
		// irrespective of whether booking locator uses inttraRef  or CBN to find booking
		if(BookingState.CONFIRM.equals(confirmPendingMessage.getBookingState())) {
			rules.add(confirmPendingReferenceValidations::carrierBookingNumberMustExist);
		}

        /* bookerValidations::carrierReferenceNumberMustBeUnique handles one specific use case.
		  1. CONFIRM/Pending (C/P), both INTTRA and NON INTTRA, comes in with OCBN1 and gets saved with INTTRAREF1
		  2. C/P comes in with SPLIT , INTTRAREF1 and OCBN1 as Booking Number instead of Carrier Source Booking Number
		  3. This is expected to fail, because, we cannot create new booking witn new INTTRAREF2 since OCBN1 is alreadr assigned to INTTRAREF1.
		  4. remaining all OCBN unique checks are handled by confirmPendingReferenceValidations::carrierReferenceNumberMustBeUnique
		*/
		if(confirmPendingMessage.isSplit()) {
			rules.add(bookerValidations::carrierReferenceNumberMustBeUnique);
		} else {
			rules.add(confirmPendingReferenceValidations::carrierReferenceNumberMustBeUnique);
		}
		rules.add(confirmPendingLegValidations::checkTransportLeg);
		rules.add(confirmPendingHeaderValidations::checkForMessageDate);
		rules.add(confirmPendingHeaderValidations::mustExistCreationDate);
		rules.add(confirmPendingHeaderValidations::checkForSIDocumentDate);
		rules.add(confirmPendingHeaderValidations::checkForVGMCutOffDate);
		rules.add(confirmPendingEquipmentValidations::checkForContainerNetWeight);
		rules.add(confirmPendingEquipmentValidations::checkForHaulageDate);
		rules.add(confirmPendingEquipmentValidations::checkReferenceLength);
		rules.add(confirmPendingHeaderValidations::checkResponseType);
		rules.add(confirmPendingHeaderValidations::checkCOMForCTA);
		rules.add(bookerValidations::checkForBookerParty);
		rules.add(confirmPendingEquipmentValidations::checkForNumberOfContainers);
		rules.add(confirmPendingEquipmentValidations::checkForHaulageArrangementcode);
		rules.add(partyValidations::checkForContactMaxOccurance);
		rules.add(partyValidations::checkForHaulageParties);
		rules.add(confirmPendingEquipmentValidations::reeferValidations);

		return new ValidationPlan(rules);
	}

	//added separate validation plan for decline/pending
	public ValidationPlan newValidationPlan(DeclineReplaceMessage declineReplaceMessage, ValidationContext validationContext)	{
		List<ValidationRule<DeclineReplaceMessage>> rules = new ArrayList<>();
		rules.add(ValidationSupport::mustBeJsr303Valid);
		rules.add(declineCommentValidations::carrierCommentsMustExist);
		rules.add(declineHeaderValidations::checkForMessageDate);
		rules.add(declineHeaderValidations::mustExistCreationDate);
		rules.add(declineHeaderValidations::checkCOMForCTA);
		rules.add(bookerValidations::checkForBookerParty);
		rules.add(partyValidations::checkForContactMaxOccurance);
		return new ValidationPlan(rules);
	}

	public List<OptionalValidation> calcCarrierRules(ValidationContext context) {
		List<OptionalValidation> activatedRules = new ArrayList<>();
		Party carrier = context.getCarrier();
		if (carrier != null && carrier.getPartyId() != null) {
			List<OptionalValidation> optionalValidations = optionalValidationsService.getOptionalValidations(carrier.getPartyId());
			if (optionalValidations != null) {
				for (OptionalValidation optionalValidation : optionalValidations) {
					if (context.isActivated(optionalValidation.getConditions(), optionalValidation.getConditionOperator(),null)) {
						activatedRules.add(optionalValidation);
					}
				}
			}
		}
		return activatedRules;
	}

	public List<OptionalValidation> calcInttraOVRules(ValidationContext context) {
		List<OptionalValidation> activatedRules = new ArrayList<>();
		// Add Inttra Company Id owned OV's.
		List<OptionalValidation> optionalValidationsForInttra = optionalValidationsService.getOptionalValidations(INTTRA_COMPANY_ID);
		if (optionalValidationsForInttra != null) {
			for (OptionalValidation optionalValidation : optionalValidationsForInttra) {
				if (context.isActivated(optionalValidation.getConditions(), optionalValidation.getConditionOperator(),null)) {
					activatedRules.add(optionalValidation);
				}
			}
		}
		return activatedRules;
	}

	public Set<String> getOptionalValidationRuleNames() {
		return Arrays.stream(optionalValidations.getClass().getMethods())
				.flatMap(x -> Arrays.stream(x.getAnnotationsByType(ValidationRuleInfo.class)))
				.map(x -> x.ruleName())
				.collect(Collectors.toSet());
	}

	String getOptionalValidationRuleMethodName(String ruleName) {
		return Arrays.stream(optionalValidations.getClass().getMethods())
				.filter(x -> Arrays.stream(x.getAnnotationsByType(ValidationRuleInfo.class))
						.anyMatch(y -> y.ruleName().equals(ruleName)))
				.findFirst()
				.map(Method::getName)
				.orElseThrow(() -> new IllegalArgumentException(String.format("Unable to resolve optional rule: %s", ruleName)));
	}

	/**
	 * Get an optional validation rule, returning null if lookup fails.
	 */
	ValidationRule<BookingRequestContract> getOptionalValidationRule(String ruleName, RuleParameters params, String validationType) {
		return optionalValidationRuleCache.computeIfAbsent(new ValidationRuleCacheKey(ruleName, params, validationType), x -> {
			try {
				return lookupValidationRule(optionalValidations, getOptionalValidationRuleMethodName(x.getRuleName()), params, validationType);
			}
			catch (Exception e) {
				log.error(ruleName + " not Found", e);
				return null;
			}
		});
	}

	/**
	 * Given an instance and method name, return a ValidationRule that invokes that method. The
	 * specified method must conform to the ValidationRule functional interface.
	 */
	static final ValidationRule<BookingRequestContract> lookupValidationRule(Object target, String methodName, RuleParameters params, String validationType) throws NoSuchMethodException, IllegalAccessException {
		final Class<?> returnType = List.class;
		final Class<?>[] paramTypes = new Class[] { RuleParameters.class, Contract.class, ValidationContext.class, String.class };
		MethodHandles.Lookup lookup = MethodHandles.lookup().in(target.getClass());
		MethodHandle mh = lookup.findVirtual(target.getClass(), methodName, MethodType.methodType(returnType, paramTypes));
		return (c, ctx) -> {
			try {
				return (List<ValidationError>)mh.invoke(target, params, c, ctx, validationType);
			}
			catch (Throwable t) {
				throw new RuntimeException(t);
			}
		};
	}

	@AllArgsConstructor
	@Data
	static final class ValidationRuleCacheKey {
		private String ruleName;
		private RuleParameters params;
		private String validationType;
	}

}
