package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class EquipmentValidationsTest {

    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;
    private EquipmentValidations equipmentValidations;
    private ReferenceDataService referenceDataService;
    private List<ValidationRule<ConfirmPendingMessage>> rules;
    private ValidationHelper validationHelper;

    @BeforeMethod
    public void setUp() throws Exception {
        confirmPendingMessage = new ConfirmPendingMessage();
        referenceDataService = Mockito.mock(ReferenceDataService.class);
        DateValidations dateValidations = Mockito.mock(DateValidations.class);
        validationHelper = new ValidationHelper(dateValidations);
        equipmentValidations = new EquipmentValidations(referenceDataService, validationHelper);
        validationContext = new ValidationContext();
        rules = new ArrayList<>();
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

    @Test
    public void testCheckEquipmentCodes() {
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
        equipmentSizeCode.setSizeCodeValue("22B1");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");
        equipmentList.add(equipment);
        confirmPendingMessage.setEquipments(equipmentList);

        ContainerType containerType = ContainerType.builder().groupCode(TestSupport.genRandomString("GRP_CODE_"))
            .id(TestSupport.getRandomNumber()).build();

        Mockito.when(referenceDataService.getContainerGroupType("22B0")).thenReturn(Optional.of(containerType));
        Mockito.when(referenceDataService.getContainerGroupType("22B1")).thenReturn(Optional.empty());
        rules.add(equipmentValidations::checkEquipmentCodes);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);

        String errorMessage = "The equipment Size / Type Code '22B1' is invalid. It must be a valid ISO Size / Type code supported by INTTRA. Equipment Loop: 2";
        Assert.assertNotNull(validationContext.getValidationErrors());
        Assert.assertTrue(validationContext.hasValidationError());
        Assert.assertEquals(1,validationContext.getValidationErrors().size());
        Assert.assertEquals(errorMessage,validationContext.getValidationErrors().get(0).getMessage());


    }

    @Test
    public void testCheckForContainerNetWeight_ValidWeight() {
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;
        List<Equipment> equipmentList = new ArrayList<>();
        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B0");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");
        equipment.setNetWeight(Weight.builder().weightType(WeightType.KGM).weightValue("2000").build());
        equipmentList.add(equipment);

        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B1");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");
        equipment.setNetWeight(Weight.builder().weightType(WeightType.KGM).weightValue("2000.253").build());
        equipmentList.add(equipment);

        confirmPendingMessage.setEquipments(equipmentList);
        rules.add(equipmentValidations::checkForContainerNetWeight);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        Assert.assertNotNull(validationContext.getValidationErrors());
        Assert.assertEquals(0,validationContext.getValidationErrors().size());
    }

    @Test
    public void testCheckForContainerNetWeight_InvalidWeight() {
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;
        List<Equipment> equipmentList = new ArrayList<>();
        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B1");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");
        equipment.setNetWeight(Weight.builder().weightType(WeightType.KGM).weightValue("-2000").build());
        equipmentList.add(equipment);

        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B1");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");
        equipment.setNetWeight(Weight.builder().weightType(WeightType.KGM).weightValue("2000.2534").build());
        equipmentList.add(equipment);

        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B1");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");
        equipment.setNetWeight(Weight.builder().weightType(WeightType.KGM).weightValue("20.00.2534").build());
        equipmentList.add(equipment);

        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B1");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");
        equipment.setNetWeight(Weight.builder().weightType(WeightType.KGM).weightValue("20,000.2534").build());
        equipmentList.add(equipment);

        confirmPendingMessage.setEquipments(equipmentList);
        rules.add(equipmentValidations::checkForContainerNetWeight);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        Assert.assertNotNull(validationContext.getValidationErrors());
        Assert.assertEquals(4,validationContext.getValidationErrors().size());
        List<String> errorMessages = validationContext.getValidationErrors().stream()
            .map(validationError -> validationError.getMessage()).collect(Collectors.toList());
        String errorText = "Container Net Weight '%s' is invalid. It may only have a ";
        errorText = errorText +  "precision of 3 decimal places no more than a single decimal";
        errorText = errorText +  " ('.') and no comma's (','). Equipment Loop: %s; Size/Type Code: 22B1";

        String errorMessage = String.format(errorText,"-2000",1);
        Assert.assertTrue(errorMessages.contains(errorMessage));

        errorMessage = String.format(errorText,"2000.2534",2);
        Assert.assertTrue(errorMessages.contains(errorMessage));

        errorMessage = String.format(errorText,"20.00.2534",3);
        Assert.assertTrue(errorMessages.contains(errorMessage));

        errorMessage = String.format(errorText,"20,000.2534",4);
        Assert.assertTrue(errorMessages.contains(errorMessage));

        Assert.assertEquals("215180",validationContext.getValidationErrors().stream()
            .map(validationError -> validationError.getKey()).distinct().findFirst().orElse(""));
    }
}