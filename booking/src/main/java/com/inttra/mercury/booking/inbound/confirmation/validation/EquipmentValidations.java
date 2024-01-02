package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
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
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class EquipmentValidations {

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private static final MessageSupport referenceMessages = new MessageSupport("ReferenceValidations");

    private static final String REEFER = "Reefer";
    private static final String HYBRID = "Hybrid";

    private final List<HaulageDateType> dateTypeListForValidation = Arrays.asList(HaulageDateType.EstimatedDoorDeliveryDate,
        HaulageDateType.EarliestDropOffDate, HaulageDateType.ClosingDate, HaulageDateType.EmptyPositioningDate,
        HaulageDateType.FullPickUpDateTime, HaulageDateType.EmptyPickupDate, HaulageDateType.StopOffPositioningDate);

    private  final List<HaulageDateValidationParams> haulageDateValidationParamsList = getHaulageDateValidationParams();

    private static final String ERROR_215170 = "215170";
    private static final String ERROR_215171 = "215171";
    private static final String ERROR_215180 = "215180";
    private static final String ERROR_215343 = "215343";
    private static final String ERROR_215289 = "215289";
    private static final String ERROR_215291 = "215291";
    private static final String ERROR_224139 = "224139";
    private static final String ERROR_224141 = "224141";
    private static final String ERROR_224143 = "224143";
    private static final String ERROR_224145 = "224145";
    private static final String ERROR_224147 = "224147";
    private static final String ERROR_999990 = "999990";
    private static final String ERROR_206763 = "206763";
    private static final String ERROR_206590 = "206590";
    private static final String ERROR_200614 = "200614";
    private static final String ERROR_200615 = "200615";
    private static final String ERROR_215235 = "215235";
    private static final String ERROR_200616 = "200616";
    private static final String ERROR_215184 = "215184";
    private static final String ERROR_666666 = "666666";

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
                    if (validationErrorList.size() == 0  && validationHelper.checkForDecimalPointWithZeroDigit(weightValue)) {
                        equipment.getNetWeight().setWeightValue("0".concat(weightValue));
                    }
                }
            }
        }
        return  validationErrorList;
    }

    public List<ValidationError> checkForHaulageArrangementcode(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        Set<String> haulageArrangementCodeSet = confirmPendingMessage.calcEquipment().stream().map(x -> {
            return Optional.ofNullable(x.getHaulage()).map(EquipmentHaulage::getArrangement).orElse("");}).collect(Collectors.toSet());
        if(haulageArrangementCodeSet.size() > 1) {
            validationErrorList.add(ValidationError.builder(messages, ERROR_206590).build());
        }
        return validationErrorList;
    }

    public List<ValidationError> checkForHaulageDate(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        for (int index = 0; index < confirmPendingMessage.calcEquipment().size(); index++) {
            Equipment equipment = confirmPendingMessage.calcEquipment().get(index);
            String equipmentSizeCode = Optional.ofNullable(equipment).map(Equipment::getEquipmentSizeCode).map(EquipmentSizeCode::getSizeCodeValue).orElse("");
            int equipmentIndex = index + 1;

            if (equipment != null && equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
                equipment.getHaulage().getPoints().stream().filter(Objects::nonNull).forEach(haulagePoint -> {
                    validationErrorList.addAll(checkHaulageDateForSubcontractorParty(haulagePoint, equipmentSizeCode, equipmentIndex));

                    validationErrorList.addAll(haulagePoint.checkHaulageDate(dateTypeListForValidation,
                            haulagePoint, equipmentSizeCode, equipment.getIdentifierValue(), equipmentIndex, validationHelper));

                    validationErrorList.addAll(checkHaulageDateForPartyType(haulagePoint, equipmentSizeCode, equipmentIndex));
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

    public List<ValidationError> checkForNumberOfContainers(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> errorList = new ArrayList<>();
        for (int index = 0; index < confirmPendingMessage.calcEquipment().size(); index++) {
            Equipment equipment = confirmPendingMessage.calcEquipment().get(index);
            if (equipment != null && !Strings.isNullOrEmpty(equipment.getIdentifierValue()) && equipment.getCount() != 1) {
                errorList.add(ValidationError.builder(messages, ERROR_206763).invalidFieldValue(String.valueOf(equipment.getCount()))
                    .actualLength(index + 1).equipmentSizeCodeType(Optional.ofNullable(equipment)
                        .map(Equipment::getEquipmentSizeCode).map(EquipmentSizeCode::getSizeCodeValue)
                        .orElse("")).identifierValue(equipment.getIdentifierValue()).build());
            }
        }
        return errorList;
    }

    public List<ValidationError> checkForMaxContainerCount(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> errorList = new ArrayList<>();
        int containerCount = confirmPendingMessage.calcEquipment().size();
        if(containerCount > 999) {
            errorList.add(ValidationError.builder(messages, ERROR_666666).build());
        }
        return errorList;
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
            Arrays.asList(PartyRole.ShipFrom), ERROR_215289 ));

        // ERROR:215291 Date type Full Pick Up Date, may only be provided for party type
        // Ship From or party type Intermediate Export Stop Off location.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.FullPickUpDateTime,
            Arrays.asList(PartyRole.ShipFrom, PartyRole.IntermediateStopOff), ERROR_215291));

        //ERROR:224139 Date type Stop Off Positioning Date may only be provided for Party Type Intermediate Export Stop Off Point Party.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.StopOffPositioningDate,
            Arrays.asList(PartyRole.IntermediateStopOff), ERROR_224139));

        //ERROR:224141 Date Type Estimated Door Delivery Date, may only be provided for Party Type Ship To.
        haulageDateValidationParamsList.add(new HaulageDateValidationParams(HaulageDateType.EstimatedDoorDeliveryDate,
            Arrays.asList(PartyRole.ShipTo), ERROR_224141));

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

    //TODO - need to refacthis entire class to merge all the validations into one single loop, instead of multiple loops
    public List<ValidationError> reeferValidations(ConfirmPendingMessage confirmPendingMessage, ValidationContext context){
        List<ValidationError> errors = new ArrayList<>();
        confirmPendingMessage.calcEquipment().forEach(equipment -> {
            String equipmentSizeCode = equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "";
            ;
            if (StringUtils.isNotBlank(equipmentSizeCode)) {
                Optional<ContainerType> containerType = referenceDataService.getContainerGroupType(equipmentSizeCode);
                if (containerType.isPresent()) {
                    if (containerType.get().getTypeCategory().equals(REEFER)
                            || containerType.get().getTypeCategory().equals(HYBRID)) {
                        if (containerType.get().getTypeCategory().equals(REEFER)) {
                            reeferContainerMustHaveTempOrNar(equipment, errors);
                        }
                        activeReeferFlagsWithoutTemperature(equipment, errors);
                        reeferContainerWithTempAndNar(equipment, errors);
                        reeferSettingDecimalCheck(equipment, errors);
                    } else {
                        nonControlledContainerWithTempOrNar(equipment, errors);
                    }
                }
            }
        });
        return  errors;

    }

    //200614 - A temperature setting or non-operating designation is required for a reefer container.
    private void reeferContainerMustHaveTempOrNar(Equipment equipment, List<ValidationError> errors){
        if(equipment.getTemperature() == null && !equipment.isNonActiveReefer()){
            errors.add(ValidationError.builder(messages, ERROR_200614).identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue()).build());
        }
    }

    //200615 - A temperature setting or non-operating designation cannot be provided for a container that is not a reefer or hybrid.
    private void nonControlledContainerWithTempOrNar(Equipment equipment, List<ValidationError> errors){
        if(equipment.getTemperature() != null || equipment.isNonActiveReefer()){
            errors.add(ValidationError.builder(messages, ERROR_200615).identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue()).build());
        }
    }

    //215235 - Temperature variance details cannot be provided for equipment without an active temperature setting.
    private void activeReeferFlagsWithoutTemperature(Equipment equipment, List<ValidationError> errors) {
        if (equipment.getReeferHandling() != null && equipment.getTemperature() == null) {
            if (org.apache.commons.lang.StringUtils.isNotBlank(equipment.getReeferHandling().getTemperatureVariance())
                    || equipment.getReeferHandling().isHumidity()
                    || org.apache.commons.lang.StringUtils.isNotBlank(equipment.getReeferHandling().getComments())
                    || equipment.getReeferHandling().isVentClosed()) {
                errors.add(ValidationError.builder(messages, ERROR_215235).identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue()).build());
            }
        }
    }

    //200616 - A temperature setting cannot be provided for a non-operating reefer.
    private void reeferContainerWithTempAndNar(Equipment equipment, List<ValidationError> errors){
        if(equipment.getTemperature() != null && equipment.isNonActiveReefer()){
            errors.add(ValidationError.builder(messages, ERROR_200616).identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue()).build());
        }
    }

    private void reeferSettingDecimalCheck(Equipment equipment, List<ValidationError> errors){

        if(equipment.getAirFlow() != null && equipment.getAirFlow().getValue() != null){
            if(!(validationHelper.checkForPositiveWholeNumber(equipment.getAirFlow().getValue().toString())
                    || validationHelper.checkForTwoDecimalPoint(equipment.getAirFlow().getValue().toString()))) {
                errors.add(ValidationError.builder(messages, ERROR_215184)
                        .identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue())
                        .build());
            }

        }
        if(equipment.getAtmosphere() != null){
            Atmosphere humidity = equipment.getAtmosphere()
                    .stream()
                    .filter(x -> x.getGasType()
                            .equals(GasType.HUMIDITY))
                    .findFirst()
                    .orElse(null);

            if (humidity != null && humidity.getSettingValue() != null) {
                if (!(validationHelper.checkForPositiveWholeNumber(humidity.getSettingValue())
                        || validationHelper.checkForTwoDecimalPoint(humidity.getSettingValue()))) {
                    errors.add(ValidationError.builder(messages, ERROR_215184)
                            .identifierValue(equipment.getEquipmentSizeCode().getSizeCodeValue())
                            .build());
                }
            }
        }
    }
}
