package com.inttra.mercury.booking.model.request.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("215171")).collect(Collectors.toList());
        Assert.assertNotNull(errors);
        Assert.assertEquals(1, errors.size());
    }

    @Test
    public void testEquipmentCountNotProvided() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setCount(null);
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("200801")).collect(Collectors.toList());
        Assert.assertNotNull(errors);
        Assert.assertEquals(1, errors.size());
    }

    @Test
    public void testEquipmentCountIsNotOne() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setCount(2);
        equipment.setIdentifierValue("GILL1234567");
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("200800")).collect(Collectors.toList());
        Assert.assertNotNull(errors);
        Assert.assertEquals(1, errors.size());
    }

    @Test
    public void testEquipmentCountIsExactlyOne() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setCount(1);
        equipment.setIdentifierValue("GILL1234567");
        bookingRequestContract.setEquipments(Arrays.asList(equipment));
        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("200800")).collect(Collectors.toList());

        Assert.assertEquals(0, errors.size());
    }

    @Test
    public void testEquipmentHaulagePartyContactWithoutName() {
        Equipment equipment = TestSupport.getTestEquipment();
    EquipmentHaulage haulage =
        EquipmentHaulage
                .builder()
                .points(Collections.singletonList(HaulagePoint
                        .builder()
                        .haulageParty(TransactionParty
                                .builder()
                                .partyRole(PartyRole.IntermediateStopOff.toString())
                                .contacts(Collections.singletonList(Contact
                                        .builder()
                                        .contactType(ContactType.InformationContact)
                                        .phones(Collections.singletonList("123-456-7890"))
                                        .build()))
                                .build())
                        .build()))
                .build();

        equipment.setHaulage(haulage);
        bookingRequestContract.setEquipments(Arrays.asList(equipment));
        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("200663")).collect(Collectors.toList());

        Assert.assertEquals(1, errors.size());
    }

}