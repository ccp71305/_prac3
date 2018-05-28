package com.inttra.mercury.booking.model.request.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class EquipmentValidationsTest {

    private BookingRequestContract bookingRequestContract;
    private ValidationContext validationContext;
    private EquipmentValidations equipmentValidations;
    private ReferenceDataService referenceDataService;
    private List<ValidationRule<BookingRequestContract>> rules;
    private ValidationHelper validationHelper;

    @BeforeMethod
    public void setUp() {
        bookingRequestContract = new BookingRequestContract();
        referenceDataService = Mockito.mock(ReferenceDataService.class);
        DateValidations dateValidations = new DateValidations();
        validationHelper = new ValidationHelper(dateValidations);
        equipmentValidations = new EquipmentValidations(referenceDataService, validationHelper);
        validationContext = new ValidationContext();
        rules = new ArrayList<>();
    }

    @Test
    public void testCheckForEquipmentCount_Valid() {
        Equipment equipment = getTestEquipment();
        equipment.setCount("1");
        bookingRequestContract.setEquipments(Arrays.asList(equipment));
        rules.add(equipmentValidations::checkForEquipmentCount);
        new ValidationPlan(rules).execute(bookingRequestContract,validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertFalse(validationContext.hasValidationError());
    }

    @Test
    public void testCheckForEquipmentCount_Negative() {
        Equipment equipment = getTestEquipment();
        equipment.setCount("-1");
        ValidateInvalidEquipmentCount(equipment);
    }

    @Test
    public void testCheckForEquipmentCount_Decimal() {
        Equipment equipment = getTestEquipment();
        equipment.setCount("1.000");
        ValidateInvalidEquipmentCount(equipment);
    }

    @Test
    public void testCheckForEquipmentCount_WithComma() {
        Equipment equipment = getTestEquipment();
        equipment.setCount("1,000");
        ValidateInvalidEquipmentCount(equipment);
    }

    @Test
    public void testCheckForEquipmentCount_AllInvalid() {
        Equipment equipment = getTestEquipment();
        equipment.setCount("-5,000.253");
        ValidateInvalidEquipmentCount(equipment);
    }


    @Test
    public void testcheckForEquipmentSizeCode() {
        Equipment equipment1 = getTestEquipment();
        equipment1.getEquipmentSizeCode().setSizeCodeValue("22B0");

        Equipment equipment2 = getTestEquipment();
        equipment2.getEquipmentSizeCode().setSizeCodeValue("22B1");

        bookingRequestContract.setEquipments(Arrays.asList(equipment1, equipment2));


        ContainerType containerType = ContainerType.builder().groupCode(TestSupport.genRandomString("GRP_CODE_"))
            .id(TestSupport.getRandomNumber()).build();

        Mockito.when(referenceDataService.getContainerGroupType("22B0")).thenReturn(Optional.of(containerType));
        Mockito.when(referenceDataService.getContainerGroupType("22B1")).thenReturn(Optional.empty());

        rules.add(equipmentValidations::checkForEquipmentSizeCode);
        new ValidationPlan(rules).execute(bookingRequestContract,validationContext);

        String errorMessage = "The equipment Size / Type Code '22B1' is invalid. It must be a valid ISO Size / Type code supported by INTTRA. Equipment Loop: 2";
        Assert.assertNotNull(validationContext.getValidationErrors());
        Assert.assertTrue(validationContext.hasValidationError());
        Assert.assertEquals(1,validationContext.getValidationErrors().size());
        Assert.assertEquals(errorMessage,validationContext.getValidationErrors().get(0).getMessage());

    }


    private void ValidateInvalidEquipmentCount(Equipment equipment) {
        ValidationContext validationContext = new ValidationContext();
        bookingRequestContract.setEquipments(Arrays.asList(equipment));
        rules.add(equipmentValidations::checkForEquipmentCount);
        new ValidationPlan(rules).execute(bookingRequestContract,validationContext);
        String errorValue = String.format("Equipment Count '%s' is invalid. Equipment Count must be a whole number (non-negative integer) and may not contain any decimals ('.') or comma's (','). Equipment Loop: 1; Size/Type Code: 22BO",
            equipment.getCount());
        Assert.assertNotNull(validationContext);
        Assert.assertTrue(validationContext.hasValidationError());
        Assert.assertEquals(1, validationContext.getValidationErrors().size());
        Assert.assertEquals("215175", validationContext.getValidationErrors().get(0).getKey());
        Assert.assertEquals(errorValue, validationContext.getValidationErrors().get(0).getMessage());
    }


    private Equipment getTestEquipment(){
        EquipmentSizeCode equipmentSizeCode = EquipmentSizeCode.builder().sizeCodeType(EquipmentSizeCodeType.ISO.toString())
            .sizeCodeValue("22BO").build();
        return Equipment.builder().equipmentSizeCode(equipmentSizeCode).identifierValue("HLCU7645231").count("1").build();
    }
}