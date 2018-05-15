package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.testng.Assert.*;

public class EquipmentValidationsTest {

    @BeforeMethod
    public void setUp() throws Exception {
    }

    @Test
    public void testEquipmentNumberDuplicateCheck() throws Exception {
        ConfirmPendingMessage confirmPendingMessage;
        EquipmentValidations equipmentValidations;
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

        confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setEquipments(equipmentList);

        equipmentValidations = new EquipmentValidations();
        List<ValidationError> errors = equipmentValidations.equipmentNumberDuplicateCheck(confirmPendingMessage,validationContext);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 3);
        Assert.assertEquals(errors.get(0).getCode(), "215170");
    }
}