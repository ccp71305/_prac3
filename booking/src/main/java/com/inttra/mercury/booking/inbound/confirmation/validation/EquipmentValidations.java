package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class EquipmentValidations {

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private static final MessageSupport haulageLocationTypes = new MessageSupport("HaulageLocationType");
    private static final MessageSupport referenceMessages = new MessageSupport("ReferenceValidations");

    private final List<HaulageDateType> dateTypeListForValidation = Arrays.asList(HaulageDateType.EstimatedDoorDeliveryDate,
        HaulageDateType.EarliestDropOffDate, HaulageDateType.ClosingDate, HaulageDateType.EmptyPositioningDate,
        HaulageDateType.FullPickUpDateTime, HaulageDateType.EmptyPickupDate, HaulageDateType.StopOffPositioningDate);

    final List<HaulageDateValidationParams> haulageDateValidationParamsList = getHaulageDateValidationParams();

    static final String ERROR_215170 = "215170";
    static final String ERROR_215171 = "215171";
    static final String ERROR_215180 = "215180";
    static final String ERROR_215294 = "215294";
    static final String ERROR_215295 = "215295";
    static final String ERROR_215343 = "215343";
    static final String ERROR_215289 = "215289";
    static final String ERROR_215291 = "215291";
    static final String ERROR_224139 = "224139";
    static final String ERROR_224141 = "224141";
    static final String ERROR_224143 = "224143";
    static final String ERROR_224145 = "224145";
    static final String ERROR_224147 = "224147";
    private static final String ERROR_999990 = "999990";

    private ReferenceDataService referenceDataService;
    private ValidationHelper validationHelper;

    @Inject
    public EquipmentValidations(ReferenceDataService referenceDataService, ValidationHelper validationHelper) {
        this.referenceDataService = referenceDataService;
        this.validationHelper = validationHelper;
    }

    public List<ValidationError> equipmentNumberDuplicateCheck(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {

        List<ValidationError> errors = new ArrayList<>();
        HashMap<String, String> containerNumbers = new HashMap<>();
        List<Equipment> equipmentList = confirmPendingMessage.calcEquipment();

        for (int i = 0; i < equipmentList.size(); i++) {
            if (StringUtils.isNotBlank(equipmentList.get(i).getIdentifierValue())) {
                if (containerNumbers.containsKey(equipmentList.get(i).getIdentifierValue())) {
                    errors.add(ValidationError.builder(messages, ERROR_215170)
                            .identifierValue(equipmentList.get(i).getIdentifierValue())
                            .actualLength(i + 1)
                            .equipmentSizeCodeType(equipmentList.get(i).getEquipmentSizeCode() != null ? equipmentList.get(i).getEquipmentSizeCode().getSizeCodeValue() : "")
                            .build());
                } else {
                    containerNumbers.put(equipmentList.get(i).getIdentifierValue(), "1");
                }
            }
        }

        return errors;
    }

    public List<ValidationError> checkEquipmentCodes(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        confirmPendingMessage.calcEquipment().forEach(equipment -> {
            if(equipment.getEquipmentSizeCode() != null) {
                if(!referenceDataService.getContainerGroupType(equipment.getEquipmentSizeCode().getSizeCodeValue()).isPresent()) {
                    validationErrorList.add(ValidationError.builder(messages, ERROR_215171)
                    .identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue())
                        .actualLength(confirmPendingMessage.calcEquipment().indexOf(equipment) + 1).build());
                }
            }
        });
        return  validationErrorList;
    }

    public List<ValidationError> checkForContainerNetWeight(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        for (int index = 0; index < confirmPendingMessage.calcEquipment().size(); index++) {
            Equipment equipment = confirmPendingMessage.calcEquipment().get(index);
            if(equipment != null && equipment.getNetWeight() != null) {
                String weightValue = equipment.getNetWeight().getWeightValue();
                if(!Strings.isNullOrEmpty(weightValue)) {
                    if(!(validationHelper.checkForPositiveWholeNumber(weightValue) || validationHelper.checkForThreeDecimalPoint(weightValue))) {
                        validationErrorList.add(ValidationError.builder(messages, ERROR_215180)
                            .identifierValue(weightValue).actualLength(index + 1)
                            .equipmentSizeCodeType(Optional.ofNullable(equipment)
                                .map(Equipment::getEquipmentSizeCode).map(EquipmentSizeCode::getSizeCodeValue)
                                .orElse(""))
                            .build());
                    }
                }
            }
        }
        return  validationErrorList;
    }

    public List<ValidationError> checkForHaulageDate(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        for (int index = 0; index < confirmPendingMessage.calcEquipment().size(); index++) {
            Equipment equipment = confirmPendingMessage.calcEquipment().get(index);
            String equipmentSizeCode = Optional.ofNullable(equipment).map(Equipment::getEquipmentSizeCode).map(EquipmentSizeCode::getSizeCodeValue).orElse("");
            int equipmentNumber = index + 1;
            if(equipment != null && equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
                equipment.getHaulage().getPoints().stream().filter(Objects::nonNull).forEach(haulagePoint -> {
                    validationErrorList.addAll(checkHaulageDateForSubcontractorParty(haulagePoint, equipmentSizeCode, equipmentNumber));
                    validationErrorList.addAll(checkHaulageDateFormat(haulagePoint, equipmentSizeCode, equipmentNumber));
                    validationErrorList.addAll(checkHaulageDateForPartyType(haulagePoint, equipmentSizeCode, equipmentNumber));
                });
            }
        }
        return  validationErrorList;
    }

    private List<ValidationError> checkHaulageDateForPartyType(HaulagePoint haulagePoint, String equipmentSizeCode,
                                                               int equipmentNumber) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        if(haulagePoint != null && haulagePoint.getDates() != null &&
            haulagePoint.getHaulageParty() != null && haulagePoint.getHaulageParty().calcPartyRole() != null) {
            PartyRole partyRole = haulagePoint.getHaulageParty().calcPartyRole();
            for (HaulageDate haulageDate : haulagePoint.getDates()) {
                Optional<HaulageDateValidationParams> haulageDateValidationParams = haulageDateValidationParamsList.stream()
                    .filter(params -> params.haulageDateType.equals(haulageDate.getDateType())).findFirst();
                if(haulageDateValidationParams.isPresent() && !haulageDateValidationParams.get().isPartyInAcceptedList(partyRole)) {
                    validationErrorList.add(ValidationError.builder(messages, haulageDateValidationParams.get().errorCode)
                        .equipmentSizeCodeType(equipmentSizeCode).actualLength(equipmentNumber).build());
                }
            }
        }
        return validationErrorList;
    }



    private List<ValidationError> checkHaulageDateForSubcontractorParty(HaulagePoint haulagePoint,
                                                                        String equipmentSizeCode,
                                                                        int equipmentNumber) {
        TransactionParty haulageParty = haulagePoint != null && haulagePoint.getHaulageParty() !=null ? haulagePoint.getHaulageParty() : null;
        if(haulageParty !=null && PartyRole.ReeferSubcontractor.equals(haulageParty.calcPartyRole()) &&
            haulagePoint.getDates() != null && haulagePoint.getDates().size() > 0) {
            return Arrays.asList(ValidationError.builder(messages, ERROR_215343)
                .actualLength(equipmentNumber)
                .equipmentSizeCodeType(equipmentSizeCode)
                .build());
        }
        return Collections.emptyList();
    }

    private List<ValidationError> checkHaulageDateFormat(HaulagePoint haulagePoint,
                                                   String equipmentSizeCode, int equipmentNumber) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        if(haulagePoint != null && haulagePoint.getHaulageParty() != null && haulagePoint.getHaulageParty().calcPartyRole() != null) {
            PartyRole partyRole = haulagePoint.getHaulageParty().calcPartyRole();
            haulagePoint.getDates().stream().filter(Objects::nonNull).forEach(haulageDate -> {
                if(dateTypeListForValidation.contains(haulageDate.getDateType()) &&
                    haulageDate.getDateFormat() != null && !Strings.isNullOrEmpty(haulageDate.getDateValue())) {
                    if(DateFormat.CCYYMMDD.equals(haulageDate.getDateFormat()) && !validationHelper.getDateValidations().isValidDateValue(haulageDate)) {
                        validationErrorList.add(ValidationError.builder(messages, ERROR_215294)
                            .locationDateType(haulageDate.getDateType().getDescription())
                            .datevalue(haulageDate.getDateValue())
                            .locationType(getHaulageLocationTypeDescription(partyRole.toString()))
                            .actualLength(equipmentNumber)
                            .equipmentSizeCodeType(equipmentSizeCode)
                            .build());
                    }
                    else if(DateFormat.CCYYMMDDHHMM.equals(haulageDate.getDateFormat()) && !validationHelper.getDateValidations().isValidDateValue(haulageDate)) {
                        validationErrorList.add(ValidationError.builder(messages, ERROR_215295)
                            .locationDateType(haulageDate.getDateType().getDescription())
                            .datevalue(haulageDate.getDateValue())
                            .locationType(getHaulageLocationTypeDescription(partyRole.toString()))
                            .actualLength(equipmentNumber)
                            .equipmentSizeCodeType(equipmentSizeCode)
                            .build());
                    }
                }
            });
        }

        return validationErrorList;
    }


    private String getHaulageLocationTypeDescription(String locationType) {
        return haulageLocationTypes.getString(locationType, Locale.getDefault(), "");
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    private class HaulageDateValidationParams {
        private HaulageDateType haulageDateType;
        private List<PartyRole> acceptedPartyRoleList;
        private String errorCode;

        private boolean isPartyInAcceptedList(PartyRole partyRole) {
            return acceptedPartyRoleList.contains(partyRole);
        }
    }

    private List<HaulageDateValidationParams> getHaulageDateValidationParams() {
        List<HaulageDateValidationParams> haulageDateValidationParamsList = new ArrayList<>();

        //ERROR:215289 Date type Empty Positioning Date at Ship From Location may only be provided for party type Ship From.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.EmptyPositioningDate,
            Arrays.asList(PartyRole.ShipFromDoor), ERROR_215289 ));

        // ERROR:215291 Date type Full Pick Up Date, may only be provided for party type
        // Ship From or party type Intermediate Export Stop Off location.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.FullPickUpDateTime,
            Arrays.asList(PartyRole.ShipFromDoor, PartyRole.IntermediateStopOff), ERROR_215291));

        //ERROR:224139 Date type Stop Off Positioning Date may only be provided for Party Type Intermediate Export Stop Off Point Party.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.StopOffPositioningDate,
            Arrays.asList(PartyRole.IntermediateStopOff), ERROR_224139));

        //ERROR:224141 Date Type Estimated Door Delivery Date, may only be provided for Party Type Ship To.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.EstimatedDoorDeliveryDate,
            Arrays.asList(PartyRole.ShipToDoor), ERROR_224141));

        //ERROR:224143 Date Type Empty Pick Up Date may only be provided for Party Type Empty Pick Up Location Party.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.EmptyPickupDate,
            Arrays.asList(PartyRole.EmptyPickUp), ERROR_224143));

        //ERROR:224145 Date Type Earliest Drop Off Date may only be provided for Party Type Full Drop Off Location.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.EarliestDropOffDate,
            Arrays.asList(PartyRole.FullDropOFF), ERROR_224145));

        //ERROR:224147 Date Type Closing Date may only be provided for Party Type Full Drop Off Location.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.ClosingDate,
            Arrays.asList(PartyRole.FullDropOFF), ERROR_224147));

        return haulageDateValidationParamsList;
    }

    public List<ValidationError> checkReferenceLength(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        confirmPendingMessage.calcEquipment().stream().forEach(equipment -> {
            if(equipment.getReferences() != null){
                equipment.getReferences().stream().forEach(reference -> {
                    switch (reference.getEquipmentReferenceType().toString()) {
                        case "UniqueConsignmentNumber":
                        case "CanadianCargoControlNumber":
                            if (StringUtils.isNotBlank(reference.getEquipmentReferenceValue()) && reference.getEquipmentReferenceValue().length() > 45) {
                                errors.add(ValidationError.builder(referenceMessages, ERROR_999990)
                                        .name(EquipmentReferenceType.valueOf(reference.getEquipmentReferenceType()).getDescription())
                                        .actualLength(45)
                                        .identifierValue(reference.getEquipmentReferenceValue().substring(0, 25))
                                        .build());
                            }
                            break;
                        default:
                            if (StringUtils.isNotBlank(reference.getEquipmentReferenceValue()) && reference.getEquipmentReferenceValue().length() > 35) {
                                errors.add(ValidationError.builder(referenceMessages, ERROR_999990)
                                        .name(EquipmentReferenceType.valueOf(reference.getEquipmentReferenceType()).getDescription())
                                        .actualLength(35)
                                        .identifierValue(reference.getEquipmentReferenceValue().substring(0, 25))
                                        .build());
                            }
                            break;

                    }
                });
            }
        });

        return errors;
    }
}
