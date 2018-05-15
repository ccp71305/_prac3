package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class EquipmentValidationsTest {

    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;
    private EquipmentValidations equipmentValidations;

    @Before
    public void setUp() throws Exception {
        confirmPendingMessage = new ConfirmPendingMessage();
        equipmentValidations = new EquipmentValidations();
        validationContext = Mockito.mock(ValidationContext.class);
    }

    @Test
    public void equipmentNumberDuplicateCheck() {
        ValidationContext validationContext = new ValidationContext();
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;
        List<Equipment> equipmentList = new ArrayList<>();
        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B0");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");

        equipmentList.add(equipment);

        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B0");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645232");

        equipmentList.add(equipment);

        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B0");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");

        equipmentList.add(equipment);

        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B0");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645232");

        equipmentList.add(equipment);

        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B0");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645232");

        equipmentList.add(equipment);

        confirmPendingMessage.setEquipments(equipmentList);

        List<ValidationError> errors = equipmentValidations.equipmentNumberDuplicateCheck(confirmPendingMessage,validationContext);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 3);
        Assert.assertEquals(errors.get(0).getCode(), "215170");
    }
}