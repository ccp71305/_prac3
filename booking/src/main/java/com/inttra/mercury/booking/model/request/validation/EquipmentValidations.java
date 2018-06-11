package com.inttra.mercury.booking.model.request.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class EquipmentValidations {

    private static final MessageSupport messages = new MessageSupport("EquipmentValidations");
    private ValidationHelper validationHelper;
    private ReferenceDataService referenceDataService;

    static final String ERROR_215171 = "215171";
    static final String ERROR_200800 = "200800";
    static final String ERROR_200801 = "200801";

    @Inject
    public EquipmentValidations(ReferenceDataService referenceDataService, ValidationHelper validationHelper) {
        this.referenceDataService = referenceDataService;
        this.validationHelper = validationHelper;
    }

    public List<ValidationError> checkForEquipmentSizeCode(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();

        for(int index = 0; index < bookingRequestContract.calcEquipment().size(); index++){
            Equipment equipment = bookingRequestContract.calcEquipment().get(index);
            if(equipment != null) {
                String equipmentSizeCode = getEquipmentSizeCodeValue(equipment);
                if(!referenceDataService.getContainerGroupType(equipmentSizeCode).isPresent()) {
                     errors.add(ValidationError.builder(messages, ERROR_215171)
                        .identifierValue(equipmentSizeCode)
                        .actualLength(index + 1).build());
                }
            }
        }
        return errors;
    }

    public List<ValidationError> equipmentCountChecks(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {

        List<ValidationError> errors = new ArrayList<>();
        List<Equipment> equipmentList = bookingRequestContract.calcEquipment();

        for (int i = 0; i < equipmentList.size(); i++) {
            Equipment currentEquipment = equipmentList.get(i);

            if (currentEquipment.getCount() == null) {
                errors.add(ValidationError.builder(messages, ERROR_200801)
                        .identifierValue(currentEquipment.getIdentifierValue() != null ? currentEquipment.getIdentifierValue() : "")
                        .actualLength(i + 1)
                        .equipmentSizeCodeType(currentEquipment.getEquipmentSizeCode() != null ? currentEquipment.getEquipmentSizeCode().getSizeCodeValue() : "")
                        .build());
            }

            if (!StringUtils.isNotEmpty(currentEquipment.getIdentifierValue())) {

                if (currentEquipment.getCount() != null && currentEquipment.getCount() != 1) {
                    errors.add(ValidationError.builder(messages, ERROR_200800)
                            .identifierValue(currentEquipment.getIdentifierValue())
                            .actualLength(i + 1)
                            .equipmentSizeCodeType(currentEquipment.getEquipmentSizeCode() != null ? currentEquipment.getEquipmentSizeCode().getSizeCodeValue() : "")
                            .build());
                }
            }
        }
        return errors;
    }

    private String getEquipmentSizeCodeValue(Equipment equipment){
        return equipment.getEquipmentSizeCode() != null ? equipment.getEquipmentSizeCode().getSizeCodeValue() : "";
    }
}
