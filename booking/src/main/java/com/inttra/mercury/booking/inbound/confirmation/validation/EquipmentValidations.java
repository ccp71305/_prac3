package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;

public class EquipmentValidations {

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private static final MessageSupport haulageLocationTypes = new MessageSupport("HaulageLocationType");

    private final List<HaulageDateType> dateTypeListForValidation = Arrays.asList(HaulageDateType.EstimatedDoorDeliveryDate,
        HaulageDateType.EarliestDropOffDate, HaulageDateType.ClosingDate, HaulageDateType.EmptyPositioningDate,
        HaulageDateType.FullPickUpDateTime, HaulageDateType.EmptyPickupDate, HaulageDateType.StopOffPositioningDate);

    static final String ERROR_215170 = "215170";
    static final String ERROR_215171 = "215171";
    static final String ERROR_215180 = "215180";
    static final String ERROR_215294 = "215294";
    static final String ERROR_215295 = "215295";
    static final String ERROR_215343 = "215343";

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
            Equipment equipment = confirmPendingMessage.calcEquipment().get(0);
            String equipmentSizeCode = Optional.ofNullable(equipment).map(Equipment::getEquipmentSizeCode).map(EquipmentSizeCode::getSizeCodeValue).orElse("");
            int equipmentNumber = index + 1;
            if(equipment != null && equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
                equipment.getHaulage().getPoints().stream().filter(Objects::nonNull).forEach(haulagePoint -> {
                    validationErrorList.addAll(checkHaulageDateForSubcontractorParty(haulagePoint, equipmentSizeCode, equipmentNumber));
                    validationErrorList.addAll(checkHaulageDateFormat(haulagePoint, equipmentSizeCode, equipmentNumber));
                });
            }
        }
        return  validationErrorList;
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
}
