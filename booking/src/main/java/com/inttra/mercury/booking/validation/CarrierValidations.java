package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.util.MessageSupport;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.validation.OptionalValidations.SMBN_RULENAME;

@Singleton
public class CarrierValidations {

    public static final String SMART_CONTAINER_ALLOWED = "smartContainerAllowed";

    public static final String DGS_NET_WEIGHT_REQUIRED = "dgsNetWeightRequired";

    public static final String RORO_ALLOWED = "roroAllowed";

    public static final String BREAKBULK_ALLOWED = "breakbulkAllowed";

    public static final String OOG_WITHIN_CONSTRAINTS = "outOfGaugeWithinConstraints";

    public static final String REQUEST_TO_AMEND_STATE_TRANSITION_NOT_ALLOWED = "requestToAmendStateTransitionNotAllowed";
    public static final String AMEND_TO_AMEND_STATE_TRANSITION_NOT_ALLOWED = "amendToAmendStateTransitionNotAllowed";
    public static final String CONTAINER_TYPE_ROLL_ON_ROLL_OFF = "Roll-On Roll-Off (RORO)";
    public static final String CONTAINER_TYPE_BREAKBULK = "Breakbulk (BRBU)";
    public static final String CONTAINER_CODE_BREAKBULK = "BRBU";
    public static final String CONTAINER_CODE_RORO = "RORO";

    private OptionalValidationsService optionalValidationsService;

    @Inject
    public CarrierValidations(OptionalValidationsService configurationService) {
        this.optionalValidationsService = configurationService;
    }

    static final String ERROR_200118 = "200118";
    static final String ERROR_200068 = "200068";
    static final String ERROR_300001 = "300001";
    static final String ERROR_300002 = "300002";
    static final String ERROR_300003 = "300003";
    static final String ERROR_300004 = "300004";
    static final String ERROR_300005 = "300005";
    static final String ERROR_300006 = "300006";
    static final String ERROR_300007 = "300007";
    static final String ERROR_300008 = "300008";


    private static final MessageSupport messages = new MessageSupport("CarrierValidations");

    public List<ValidationError> bookingMustExist(
            Contract contract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        if (validationContext.getBooking() == null) {
            if (contract.getCarrierReferenceNumber() != null) {
                errors.add(ValidationError.builder(messages, "CV-1").build());
            } else if (contract.getInttraReference() != null) {
                errors.add(ValidationError.builder(messages, "CV-2").build());
            }
        }
        return errors;
    }

    public List<ValidationError> bookingMustNotExist(
            Contract contract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        if (validationContext.getBooking() != null) {
            errors.add(ValidationError.builder(messages, "CV-2").build());
        }
        return errors;
    }

    public List<ValidationError> matchCarrierOnRecord(Contract contract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        boolean calcCarrierMatch = false;
        boolean origCarrierMatch = false;
        TransactionParty resolvedCarrier = validationContext.getResolvedParties().get(PartyRole.Carrier);
        if (resolvedCarrier.getPartyINTTRACompanyId().equals(validationContext.getBooking().calcCarrier().getPartyINTTRACompanyId())) {
            calcCarrierMatch = true;
        }

        if (resolvedCarrier.getPartyINTTRACompanyId().equals(validationContext.getBooking().getDetails().get(0).getCarrierId())) {
            origCarrierMatch = true;
        }

        if (!(origCarrierMatch || calcCarrierMatch)) {
            errors.add(ValidationError.builder(messages, ERROR_200118)
                    .name(resolvedCarrier.getPartyName())
                    .invalidFieldName(validationContext.getBooking().calcCarrier().getPartyName())
                    .build());
        }

        return errors;
    }

    public List<ValidationError> doesCarrierAllowSMBN(BookingRequestContract contract, ValidationContext context) {
        String bookingNumberReference = contract.calcTransactionReferences().stream()
                .filter(Objects::nonNull).filter(reference -> BRReferenceType.BookingNumber.toString().equalsIgnoreCase(reference.calcReferenceType()))
                .map(TransactionReference::getReferenceValue).filter(ref -> ref != null).findFirst().orElse("");
        if (StringUtils.isNotBlank(bookingNumberReference)) {
            List<OptionalValidation> rules = optionalValidationsService.getOptionalValidations(context.getCarrier().getPartyId());
            if (!rules.isEmpty()) {
                List<OptionalValidation> smbnRules = rules.stream().filter(ov -> ov.getRuleName().equalsIgnoreCase(SMBN_RULENAME)).collect(Collectors.toList());
                if (!smbnRules.isEmpty() && smbnRules.stream().anyMatch(x -> context.isActivated(x.getConditions(), x.getConditionOperator(),null))) {
                    return Collections.emptyList();
                }
            }
            return Collections.singletonList(ValidationError.builder(messages, ERROR_200068).name(context.getCarrier().getPartyName()).build());
        }
        return Collections.emptyList();
    }

    public List<ValidationError> smartContainerAllowed(Contract contract, ValidationContext context) {
        boolean isSmartContainer = contract.calcEquipment().stream()
                .map(Equipment::getSpecialServices)
                .filter(Objects::nonNull)
                .anyMatch(SpecialServices::isSmartContainer);
        if (isSmartContainer) {
            List<OptionalValidation> rules = optionalValidationsService.getOptionalValidations(context.getCarrier().getPartyId());
            if (rules == null || rules.isEmpty()) {
                return Collections.singletonList(ValidationError.builder(messages, ERROR_300001).build());
            }

            Optional<OptionalValidation> smartContainerRule = rules.stream().filter(ov -> ov.getRuleName().equalsIgnoreCase(SMART_CONTAINER_ALLOWED)).findFirst();
            if (!smartContainerRule.isPresent() || !context.isActivated(smartContainerRule.get().getConditions(), smartContainerRule.get().getConditionOperator(),null)) {
                return Collections.singletonList(ValidationError.builder(messages, ERROR_300001).build());

            }
        }
        return Collections.emptyList();
    }

    public List<ValidationError> dgsNetWeightRequired(BookingRequestContract contract, ValidationContext context) {

        List<ValidationError> errors = new ArrayList<>();

        List<OptionalValidation> rules = optionalValidationsService.getOptionalValidations(context.getCarrier().getPartyId());

        Optional<OptionalValidation> dgsNetWeightRequiredRule = rules.stream().filter(ov -> ov.getRuleName().equalsIgnoreCase(DGS_NET_WEIGHT_REQUIRED)).findFirst();

        if (dgsNetWeightRequiredRule.isPresent() && ((dgsNetWeightRequiredRule.get().getConditions()==null || dgsNetWeightRequiredRule.get().getConditions().isEmpty())
                || context.isActivated(dgsNetWeightRequiredRule.get().getConditions(),dgsNetWeightRequiredRule.get().getConditionOperator(),null)) ) {

            List<PackageDetails> packageDetails = contract.calcPackageDetails();
            if (packageDetails != null && !packageDetails.isEmpty()) {
                for (PackageDetails packageDetail : packageDetails) {
                    //when a cargo has dangerous goods, cargo net weight becomes mandatory when this OV is chosen.
                    if (packageDetail!= null && packageDetail.hasDangerousGoods() && packageDetail.getGoodsNetWeight() == null ) {
                        errors.add(ValidationError.builder(messages,ERROR_300002)
                                .name(context.getCarrier().getPartyName()).cargoLineNumber(packageDetail.getLineNumber()).build());
                    }
                }
            }
        }
        return errors;
    }

    public List<ValidationError> isRoRoAllowed(Contract contract, ValidationContext context) {
        return validateRoRoBreakbulk(contract.isCargoRoRoIndicator(), contract, context,
                CONTAINER_CODE_RORO, CONTAINER_TYPE_ROLL_ON_ROLL_OFF, ERROR_300003, RORO_ALLOWED);
    }

    public List<ValidationError> isBreakbulkAllowed(Contract contract, ValidationContext context) {
        return validateRoRoBreakbulk(contract.isCargoBreakBulkIndicator(), contract, context,
                CONTAINER_CODE_BREAKBULK, CONTAINER_TYPE_BREAKBULK, ERROR_300004, BREAKBULK_ALLOWED);
    }

    private List<ValidationError> validateRoRoBreakbulk(boolean cargoIndicator, Contract contract,
                                                        ValidationContext context, String containerCode,
                                                        String containerType, String errorCode, String ruleName) {
        
        if (cargoIndicator && ValidationHelper.isActiveCustomerStatus(contract)  && !isOptionalValidationActive(context, ruleName)) {
            return Collections.singletonList(createValidationError(context, errorCode, null, -1));
        }
        int containerIndex = ValidationHelper.findContainerIndex(contract, containerCode);
        if (containerIndex != -1 && !isOptionalValidationActive(context,ruleName)) {
            if(ValidationHelper.isActiveCustomerStatus(contract)) {
                return Collections.singletonList(createValidationError(context, ERROR_300007, containerType, containerIndex + 1));
            }else if (ValidationHelper.isActiveCarrierStatus(contract) && Channel.WEB == contract.getChannel()){
                return Collections.singletonList(createValidationError(context, ERROR_300008, containerType, containerIndex + 1));
            }
        }
        return Collections.emptyList();
    }

    @NotNull
    private boolean isOptionalValidationActive(ValidationContext context, String ruleName) {
        return optionalValidationsService.getOptionalValidations(context.getCarrier().getPartyId()).stream()
                .filter(ov -> ov.getRuleName().equalsIgnoreCase(ruleName))
                .anyMatch(ov -> (ov.getConditions() == null || ov.getConditions().isEmpty())
                        || context.isActivated(ov.getConditions(), ov.getConditionOperator(), null));

    }

    public List<ValidationError> outOfGaugeWithinConstraints(BookingRequestContract contract, ValidationContext context) {
        List<OptionalValidation> rules = optionalValidationsService.getOptionalValidations(context.getCarrier().getPartyId());

        Optional<OptionalValidation> oogDimensionsRule = rules.stream()
                .filter(ov -> ov.getRuleName().equalsIgnoreCase(OOG_WITHIN_CONSTRAINTS)).findFirst();
        if(oogDimensionsRule.isPresent()){
            if (oogDimensionsRule.get().getConditions() == null
                    || oogDimensionsRule.get().getConditions().isEmpty()){
                return Collections.emptyList();
            } else{
                List<Condition> conditions = new ArrayList<>(oogDimensionsRule.get().getConditions());
                Condition channelCondition = context.getCondition(conditions,TargetType.CHANNEL);
                if(channelCondition == null || context.isConditionActivated(channelCondition)){
                    if(channelCondition != null) {
                        conditions.remove(channelCondition);
                    }
                    List<Equipment> equipmentList = ValidationContext.getEquipment(contract);
                    int equipmentLineItemNumber = 0;
                    for(Equipment equipment : equipmentList){
                        ++equipmentLineItemNumber;
                        if(conditions != null && context.isActivated(conditions,oogDimensionsRule.get().getConditionOperator(),equipment)){
                            return Collections.singletonList(ValidationError.builder(messages, ERROR_300005)
                                    .name(context.getCarrier().getPartyName()).equipmentLineNumber(equipmentLineItemNumber)
                                    .requiredValues(ValidationMessageHelper.resolveOOGErrorMessage(oogDimensionsRule,equipment.getEquipmentOutOfGaugeDetails())).build());
                        }
                    }
                }
            }
        }

        return Collections.emptyList();
    }

    public List<ValidationError> isRequestToAmendStateTransitionAllowed(BookingRequestContract contract, ValidationContext context) {

        List<ValidationError> errors = new ArrayList<>();
        BookingState fromState = context.getBooking().calcState();
        BookingState toState = contract.getBookingState();
        if(fromState != null && toState != null
                && BookingState.REQUEST.equals(fromState)
                &&  BookingState.AMEND.equals(toState)) {
            List<OptionalValidation> rules = optionalValidationsService.getOptionalValidations(context.getCarrier().getPartyId());

            Optional<OptionalValidation> rule = rules.stream().filter(ov -> ov.getRuleName().equalsIgnoreCase(REQUEST_TO_AMEND_STATE_TRANSITION_NOT_ALLOWED)).findFirst();

            if (rule.isPresent() && ((rule.get().getConditions() == null || rule.get().getConditions().isEmpty())
                    || context.isActivated(rule.get().getConditions(), rule.get().getConditionOperator(),null))) {
                errors.add(ValidationError.builder(messages, ERROR_300006).name(context.getCarrier().getPartyName()).build());
            }
        }
        return errors;
    }

    public List<ValidationError> isAmendToAmendStateTransitionAllowed(BookingRequestContract contract, ValidationContext context) {

        List<ValidationError> errors = new ArrayList<>();
        BookingState fromState = context.getBooking().calcState();
        BookingState toState = contract.getBookingState();
        if(fromState != null && toState != null
                && BookingState.AMEND.equals(fromState)
                &&  BookingState.AMEND.equals(toState)) {
            List<OptionalValidation> rules = optionalValidationsService.getOptionalValidations(context.getCarrier().getPartyId());

            Optional<OptionalValidation> rule = rules.stream().filter(ov -> ov.getRuleName().equalsIgnoreCase(AMEND_TO_AMEND_STATE_TRANSITION_NOT_ALLOWED)).findFirst();

            if (rule.isPresent() && ((rule.get().getConditions() == null || rule.get().getConditions().isEmpty())
                    || context.isActivated(rule.get().getConditions(), rule.get().getConditionOperator(),null))) {
                errors.add(ValidationError.builder(messages, ERROR_300006).name(context.getCarrier().getPartyName()).build());
            }
        }
        return errors;
    }

    private ValidationError createValidationError(ValidationContext context, String errorCode, String containerType, int lineNumber) {
        return ValidationError.builder(messages, errorCode)
                .name(context.getCarrier().getPartyName())
                .equipmentSizeCodeType(containerType)
                .equipmentLineNumber(lineNumber)
                .build();
    }
}
