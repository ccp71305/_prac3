package com.inttra.mercury.booking.model.request.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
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
    public void testCheckForEquipmentSizeCode() {
        Equipment equipment1 = TestSupport.getTestEquipment();
        equipment1.getEquipmentSizeCode().setSizeCodeValue("22B0");

        Equipment equipment2 = TestSupport.getTestEquipment();
        equipment2.getEquipmentSizeCode().setSizeCodeValue("22B1");

        bookingRequestContract.setEquipments(Arrays.asList(equipment1, equipment2));


        ContainerType containerType = ContainerType.builder().groupCode(TestSupport.genRandomString("GRP_CODE_"))
            .id(TestSupport.getRandomNumber()).build();

        Mockito.when(referenceDataService.getContainerGroupType("22B0")).thenReturn(Optional.of(containerType));
        Mockito.when(referenceDataService.getContainerGroupType("22B1")).thenReturn(Optional.empty());

        rules.add(equipmentValidations::checkForEquipmentSizeCode);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        String errorMessage = "The equipment Size / Type Code '22B1' is invalid. It must be a valid ISO Size / Type code supported by INTTRA. Equipment Loop: 2";
        Assert.assertNotNull(validationContext.getValidationErrors());
        Assert.assertTrue(validationContext.hasValidationError());
        Assert.assertEquals(1,validationContext.getValidationErrors().size());
        Assert.assertEquals(errorMessage,validationContext.getValidationErrors().get(0).getMessage());

    }

    @Test
    public void testEquipmentCountNotProvided() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setCount(null);
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        List<ValidationError> errors = equipmentValidations.equipmentCountChecks(bookingRequestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertNotNull(errors.stream().filter(f -> f.getCode().equals("200801")).findFirst());
    }

    @Test
    public void testEquipmentCountIsNotOne() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setCount(2);
        equipment.setIdentifierValue("GILL1234567");
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        List<ValidationError> errors = equipmentValidations.equipmentCountChecks(bookingRequestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertNotNull(errors.stream().filter(f -> f.getCode().equals("200800")).findFirst());
    }

    @Test
    public void testEquipmentCountIsExactlyOne() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setCount(1);
        equipment.setIdentifierValue("GILL1234567");
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        List<ValidationError> errors = equipmentValidations.equipmentCountChecks(bookingRequestContract, validationContext);
        Assert.assertEquals(errors.size(), 0);
    }

}