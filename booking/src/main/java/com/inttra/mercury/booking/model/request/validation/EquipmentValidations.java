package com.inttra.mercury.booking.model.request.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class EquipmentValidations {

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private ValidationHelper validationHelper;
    private ReferenceDataService referenceDataService;

    static final String ERROR_215175 = "215175";
    static final String ERROR_215171 = "215171";

    @Inject
    public EquipmentValidations(ReferenceDataService referenceDataService, ValidationHelper validationHelper) {
        this.referenceDataService = referenceDataService;
        this.validationHelper = validationHelper;
    }

    public List<ValidationError> checkForEquipmentCount(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        for(int index = 0; index < bookingRequestContract.calcEquipment().size(); index++){
            Equipment equipment = bookingRequestContract.calcEquipment().get(index);
            if(equipment != null) {
                String equipmentSizeCode = getEquipmentSizeCodeValue(equipment);
                if(!validationHelper.checkForPositiveWholeNumber(equipment.getCount())) {
                    return Arrays.asList(ValidationError.builder(messages, ERROR_215175)
                        .identifierValue(equipment.getCount()).actualLength(index + 1)
                        .equipmentSizeCodeType(equipmentSizeCode).build());
                }
            }
        }
        return Collections.emptyList();
    }


    public List<ValidationError> checkForEquipmentSizeCode(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        for(int index = 0; index < bookingRequestContract.calcEquipment().size(); index++){
            Equipment equipment = bookingRequestContract.calcEquipment().get(index);
            if(equipment != null) {
                String equipmentSizeCode = getEquipmentSizeCodeValue(equipment);
                if(!referenceDataService.getContainerGroupType(equipmentSizeCode).isPresent()) {
                    return Arrays.asList(ValidationError.builder(messages, ERROR_215171)
                        .identifierValue(equipmentSizeCode)
                        .actualLength(index + 1).build());
                }
            }
        }
        return Collections.emptyList();
    }

    private String getEquipmentSizeCodeValue(Equipment equipment){
        return equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "";
    }
}
