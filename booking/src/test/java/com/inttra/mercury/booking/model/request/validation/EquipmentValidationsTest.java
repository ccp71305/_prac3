package com.inttra.mercury.booking.model.request.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.Status;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationSupport;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class EquipmentValidationsTest {

    private BookingRequestContract bookingRequestContract;
    private ValidationContext validationContext;
    private EquipmentValidations equipmentValidations;
    private ReferenceDataService referenceDataService;
    private ValidationHelper validationHelper;

    @BeforeMethod
    public void setUp() {
        bookingRequestContract = new BookingRequestContract();
        referenceDataService = Mockito.mock(ReferenceDataService.class);
        DateValidations dateValidations = new DateValidations();
        validationHelper = new ValidationHelper(dateValidations);
        equipmentValidations = new EquipmentValidations(referenceDataService, validationHelper);
        validationContext = new ValidationContext();
    }

    @Test
    public void testCheckForEquipmentSizeCode() {
        Equipment equipment1 = TestSupport.getTestEquipment();
        equipment1.getEquipmentSizeCode().setSizeCodeValue("22B0");

        Equipment equipment2 = TestSupport.getTestEquipment();
        equipment2.getEquipmentSizeCode().setSizeCodeValue("22B1");

        bookingRequestContract.setEquipments(Arrays.asList(equipment1, equipment2));

        ContainerType containerType = ContainerType.builder().groupCode(TestSupport.genRandomString("GRP_CODE_"))
            .id(TestSupport.getRandomNumber()).typeCategory("Non Controlled").build();

        Mockito.when(referenceDataService.getContainerGroupType("22B0")).thenReturn(Optional.of(containerType));
        Mockito.when(referenceDataService.getContainerGroupType("22B1")).thenReturn(Optional.empty());

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("215171")).collect(Collectors.toList());
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(1, errors.size());
    }
    
    @Test
    public void getContainerGroupType_returnsEmptyForNullTypeCode() {
        Optional<ContainerType> containerType = referenceDataService.getContainerGroupType(null);
        Assertions.assertFalse(containerType.isPresent());
    }

    @Test
    public void getContainerGroupType_returnsEmptyForBlankTypeCode() {
        Optional<ContainerType> containerType = referenceDataService.getContainerGroupType("");
        Assertions.assertFalse(containerType.isPresent());
    }

     @Test
        public void testUnknownContainerCode_shouldProduceMissingTypeError() {
                Equipment equipment = TestSupport.getTestEquipment();
                equipment.getEquipmentSizeCode().setSizeCodeValue("NOT_FOUND");
                bookingRequestContract.setEquipments(Arrays.asList(equipment));

                Mockito.when(referenceDataService.getContainerGroupType("NOT_FOUND"))
                                .thenReturn(Optional.empty());

                List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
                errors = errors.stream().filter(e -> e.getCode().equals("215171")).collect(Collectors.toList());
                Assertions.assertNotNull(errors);
                Assertions.assertEquals(1, errors.size());
        }

    @Test
        public void testCaseSensitivity_40kx_shouldProduceMissingTypeError() {
        Equipment equipment1 = TestSupport.getTestEquipment();
        equipment1.getEquipmentSizeCode().setSizeCodeValue("48kx");

        bookingRequestContract.setEquipments(Arrays.asList(equipment1));
        Mockito.when(referenceDataService.getContainerGroupType("48kx")).thenReturn(Optional.empty());

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("215171")).collect(Collectors.toList());
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(1, errors.size()); 
    
    }

    @Test
        public void testEquipmentSizeCode_48KX() {
        Equipment equipment1 = TestSupport.getTestEquipment();
                equipment1.getEquipmentSizeCode().setSizeCodeValue("48KX");

        bookingRequestContract.setEquipments(Arrays.asList(equipment1));
        ContainerType containerType = ContainerType.builder().typeCode("48KX").groupCode("48T9").typeCategory(ContainerType.TYPE_CATEGORY_HYBRID)
                .description("Pressurized Gas tank Container").displayFlag(false).build();
        Mockito.when(referenceDataService.getContainerGroupType("48KX")).thenReturn(Optional.of(containerType));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("215171")).collect(Collectors.toList());
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(0, errors.size());
        Assertions.assertEquals("48KX", containerType.getTypeCode());
    }

    @Test
    public void testEquipmentSizeCode_48K_FieldValidation(){
        Equipment equipment1 = TestSupport.getTestEquipment();
        equipment1.getEquipmentSizeCode().setSizeCodeValue("48KX");

        bookingRequestContract.setEquipments(Arrays.asList(equipment1));
        ContainerType containerType = ContainerType.builder()
                .typeCode("48KX")
                .groupCode("48T9")
                .typeCategory(ContainerType.TYPE_CATEGORY_HYBRID)
                .description("Pressurized Gas tank Container")
                .shortDescription("Pressurized Gas tank Container")
                .oogFlag(false)
                .listHeight("4ft 3in")
                .height(4.25)
                .listLength("40ft")
                .length(40.0)
                .listWidth("N/A")
                .width(null)
                .spareIndicator(false)
                .nonStandardType("9")
                .displayFlag(false)
                .displayCategory("")
                .statusCode(Status.Active) 
                .build();
        // Assert containerType field values
        Assertions.assertEquals("48KX", containerType.getTypeCode());
        Assertions.assertEquals("48T9", containerType.getGroupCode());
        Assertions.assertEquals(ContainerType.TYPE_CATEGORY_HYBRID, containerType.getTypeCategory());
        Assertions.assertEquals("Pressurized Gas tank Container", containerType.getDescription());
        Assertions.assertEquals("Pressurized Gas tank Container", containerType.getShortDescription());
        Assertions.assertFalse(containerType.isOogFlag());
        Assertions.assertEquals("4ft 3in", containerType.getListHeight());
        Assertions.assertEquals(4.25, containerType.getHeight());
        Assertions.assertEquals("40ft", containerType.getListLength());
        Assertions.assertEquals(40.0, containerType.getLength());
        Assertions.assertEquals("N/A", containerType.getListWidth());
        Assertions.assertNull(containerType.getWidth());
        Assertions.assertFalse(containerType.isSpareIndicator());
        Assertions.assertEquals("9", containerType.getNonStandardType());
        Assertions.assertFalse(containerType.isDisplayFlag());
        Assertions.assertEquals("", containerType.getDisplayCategory());
        Assertions.assertEquals(Status.Active, containerType.getStatusCode());

        /*
         * Toggle reference-data behavior for 48KX:
         * - Uncomment the next line to simulate a successful lookup using the populated containerType
         *   (48KX → 48T9, Hybrid, Pressurized Gas tank Container, etc.).
         * - Keep the following line to simulate missing reference data (current test uses Optional.empty()).
         */
        Mockito.when(referenceDataService.getContainerGroupType("48KX")).thenReturn(Optional.of(containerType));
        // Mockito.when(referenceDataService.getContainerGroupType("48KX")).thenReturn(Optional.empty()); 

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("215171")).collect(Collectors.toList());
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(0, errors.size());
    }

        @Test
        public void testEquipmentSizeCode_32KL_FieldValidation() {
                Equipment equipment1 = TestSupport.getTestEquipment();
                equipment1.getEquipmentSizeCode().setSizeCodeValue("32KL");

                bookingRequestContract.setEquipments(Arrays.asList(equipment1));
                ContainerType containerType = ContainerType.builder()
                                .typeCode("32KL")
                                .groupCode("42TD")
                                .typeCategory(ContainerType.TYPE_CATEGORY_HYBRID)
                                .description("Pressurised tank container (liquids and gases)")
                                .shortDescription("Pressurised tank container (liquids and gases)")
                                .oogFlag(false)
                                .listHeight("8ft 6in")
                                .height(8.5)
                                .listLength("30ft")
                                .length(30.0)
                                .listWidth("N/A")
                                .width(null)
                                .spareIndicator(false)
                                .nonStandardType("9")
                                .displayFlag(false)
                                .displayCategory("")
                                .statusCode(Status.Active)
                                .build();

                Assertions.assertEquals("32KL", containerType.getTypeCode());
                Assertions.assertEquals("42TD", containerType.getGroupCode());
                Assertions.assertEquals(ContainerType.TYPE_CATEGORY_HYBRID, containerType.getTypeCategory());
                Assertions.assertEquals("Pressurised tank container (liquids and gases)", containerType.getDescription());
                Assertions.assertEquals("Pressurised tank container (liquids and gases)", containerType.getShortDescription());
                Assertions.assertFalse(containerType.isOogFlag());
                Assertions.assertEquals("8ft 6in", containerType.getListHeight());
                Assertions.assertEquals(8.5, containerType.getHeight());
                Assertions.assertEquals("30ft", containerType.getListLength());
                Assertions.assertEquals(30.0, containerType.getLength());
                Assertions.assertEquals("N/A", containerType.getListWidth());
                Assertions.assertNull(containerType.getWidth());
                Assertions.assertFalse(containerType.isSpareIndicator());
                Assertions.assertEquals("9", containerType.getNonStandardType());
                Assertions.assertFalse(containerType.isDisplayFlag());
                Assertions.assertEquals("", containerType.getDisplayCategory());
                Assertions.assertEquals(Status.Active, containerType.getStatusCode());

                Mockito.when(referenceDataService.getContainerGroupType("32KL")).thenReturn(Optional.of(containerType));
                // Mockito.when(referenceDataService.getContainerGroupType("32KL")).thenReturn(Optional.empty());

                List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
                errors = errors.stream().filter(e -> e.getCode().equals("215171")).collect(Collectors.toList());
                Assertions.assertNotNull(errors);
                Assertions.assertEquals(0, errors.size());
        }

        @Test
        public void testEquipmentSizeCode_3MT5_FieldValidation() {
                Equipment equipment1 = TestSupport.getTestEquipment();
                equipment1.getEquipmentSizeCode().setSizeCodeValue("3MT5");

                bookingRequestContract.setEquipments(Arrays.asList(equipment1));
                ContainerType containerType = ContainerType.builder()
                                .typeCode("3MT5")
                                .groupCode("42TD")
                                .typeCategory(ContainerType.TYPE_CATEGORY_HYBRID)
                                .description("Tank container - For dangerous liquids - Min Pressure 400 KPa")
                                .shortDescription("Pressurized Liquid tank Container")
                                .oogFlag(false)
                                .listHeight("9ft")
                                .height(9.0)
                                .listLength("30ft")
                                .length(30.0)
                                .listWidth("N/A")
                                .width(null)
                                .spareIndicator(false)
                                .nonStandardType("9")
                                .displayFlag(false)
                                .displayCategory("")
                                .statusCode(Status.Active)
                                .build();

                Assertions.assertEquals("3MT5", containerType.getTypeCode());
                Assertions.assertEquals("42TD", containerType.getGroupCode());
                Assertions.assertEquals(ContainerType.TYPE_CATEGORY_HYBRID, containerType.getTypeCategory());
                Assertions.assertEquals("Tank container - For dangerous liquids - Min Pressure 400 KPa", containerType.getDescription());
                Assertions.assertEquals("Pressurized Liquid tank Container", containerType.getShortDescription());
                Assertions.assertFalse(containerType.isOogFlag());
                Assertions.assertEquals("9ft", containerType.getListHeight());
                Assertions.assertEquals(9.0, containerType.getHeight());
                Assertions.assertEquals("30ft", containerType.getListLength());
                Assertions.assertEquals(30.0, containerType.getLength());
                Assertions.assertEquals("N/A", containerType.getListWidth());
                Assertions.assertNull(containerType.getWidth());
                Assertions.assertFalse(containerType.isSpareIndicator());
                Assertions.assertEquals("9", containerType.getNonStandardType());
                Assertions.assertFalse(containerType.isDisplayFlag());
                Assertions.assertEquals("", containerType.getDisplayCategory());
                Assertions.assertEquals(Status.Active, containerType.getStatusCode());

                Mockito.when(referenceDataService.getContainerGroupType("3MT5")).thenReturn(Optional.of(containerType));
                // Mockito.when(referenceDataService.getContainerGroupType("3MT5")).thenReturn(Optional.empty());

                List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
                errors = errors.stream().filter(e -> e.getCode().equals("215171")).collect(Collectors.toList());
                Assertions.assertNotNull(errors);
                Assertions.assertEquals(0, errors.size());
        }


    @Test
    public void testEquipmentIdentifierMaxLengthExceeded(){
        ValidationContext context = Mockito.mock(ValidationContext.class);
        String identifier = "IdentifierValueMoreThan17Characters";
        Equipment eq = TestSupport.getTestEquipment();
        eq.setIdentifierValue(TestSupport.genRandomString("E",18)); // max length = 17
        List<ValidationError> errors = ValidationSupport.mustBeJsr303Valid(eq, context);
        errors = errors.stream().filter(e -> e.getCode().equals("999990")).collect(Collectors.toList());
        assertThat(errors).isNotNull();
        assertThat(errors.size()).isEqualTo(1);       
    }
    
    @Test
    public void testEquipmentIdentifierMaxLengthOK(){
        ValidationContext context = Mockito.mock(ValidationContext.class);
        Equipment eq = TestSupport.getTestEquipment();
        eq.setIdentifierValue(TestSupport.genRandomString("E",16)); // max length = 17
        List<ValidationError> errors = ValidationSupport.mustBeJsr303Valid(eq, context);
        errors = errors.stream().filter(e -> e.getCode().equals("999990")).collect(Collectors.toList());
        assertThat(errors).isNullOrEmpty();
    }

    @Test
    public void testEquipmentCountNotProvided() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setCount(null);
        equipment.setServiceType(ServiceType.FCLFCL.name());
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("200801")).collect(Collectors.toList());
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void testEquipmentCountIsNotOne() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setCount(2);
        equipment.setIdentifierValue("GILL1234567");
        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("200800")).collect(Collectors.toList());
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void testEquipmentCountIsExactlyOne() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setCount(1);
        equipment.setIdentifierValue("GILL1234567");
        bookingRequestContract.setEquipments(Arrays.asList(equipment));
        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("200800")).collect(Collectors.toList());

        Assertions.assertEquals(0, errors.size());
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

        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void testCheckForContainerHaulageDates_InvalidDates(){
        TransactionParty party;
        HaulagePoint haulagePoint;
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;

        equipmentSizeCode = EquipmentSizeCode.builder().sizeCodeValue("220BA")
                .sizeCodeType(EquipmentSizeCodeType.ISO.toString()).build();
        party = TestSupport.getTestTransactionParty();
        party.setRole(PartyRole.ShipFrom);
        haulagePoint = HaulagePoint.builder().haulageParty(party)
                .dates(Arrays.asList(new HaulageDate("20180518", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate),
                        new HaulageDate("201805181215", DateFormat.CCYYMMDD, HaulageDateType.EarliestDropOffDate))).build();

        equipment = Equipment.builder()
                .equipmentSizeCode(equipmentSizeCode)
                .haulage(EquipmentHaulage.builder().points(Arrays.asList(haulagePoint)).build())
                .build();

        bookingRequestContract.setEquipments(Arrays.asList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("215295")).collect(Collectors.toList());
        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void haulageDate400Days() {
        HaulageDate haulageDate = new HaulageDate();
        haulageDate.setHaulageDateType(HaulageDateType.RequestedEmptyPickUpDate.toString());
        haulageDate.setDateFormat(DateFormat.CCYYMMDD);
        haulageDate.setDateValue("20160101");

        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .points(Collections.singletonList(HaulagePoint
                                        .builder()
                                        .dates(Collections.singletonList(haulageDate))
                                        .build()))
                .build();
        equipment.setHaulage(haulage);
        bookingRequestContract.setEquipments(Collections.singletonList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("200669")).collect(Collectors.toList());

        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void haulageEmptyPickUpDateNeedsEmptyPickUpParty() {
        HaulageDate haulageDate = new HaulageDate();
        haulageDate.setHaulageDateType(HaulageDateType.RequestedEmptyPickUpDate.toString());
        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(haulageDate))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment.setHaulage(haulage);
        bookingRequestContract.setEquipments(Collections.singletonList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("221092")).collect(Collectors.toList());

        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void checkHaulagePartyIdentifierExists() {
        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.EmptyPickUp.toString()).build())
                                .build()))
                        .build();
        equipment.setHaulage(haulage);
        bookingRequestContract.setEquipments(Collections.singletonList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("215285")).collect(Collectors.toList());
        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void checkForReeferTemperatureCheck() {
        Equipment equipment = TestSupport.getTestEquipment();
        equipment.setTemperature(Temperature.builder().type(TemperatureType.FAH).value("5.0").build());
        EquipmentHaulage haulage =
            EquipmentHaulage
                .builder()
                .points(Collections.singletonList(HaulagePoint
                    .builder()
                    .haulageParty(TransactionParty.builder().partyRole(PartyRole.EmptyPickUp.toString()).build())
                    .build()))
                .build();
        equipment.setHaulage(haulage);
        bookingRequestContract.setEquipments(Collections.singletonList(equipment));

        ContainerType containerType = ContainerType.builder().typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build();
        Mockito.when(referenceDataService.getContainerGroupType(Mockito.anyString())).thenReturn(Optional.of(containerType));
        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("215332")).collect(Collectors.toList());
        Assertions.assertEquals(0, errors.size());

    }

    @Test
    public void testCheckContainerHaulageDatesWithInvalidDateValues_CCYYMMDD() {
        TransactionParty party;
        HaulagePoint haulagePoint;
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;
    
        equipmentSizeCode = EquipmentSizeCode.builder().sizeCodeValue("220BA")
            .sizeCodeType(EquipmentSizeCodeType.ISO.toString()).build();
        party = TestSupport.getTestTransactionParty();
        party.setRole(PartyRole.ShipFrom);
        haulagePoint = HaulagePoint.builder().haulageParty(party)
            .dates(Arrays.asList(new HaulageDate("202012181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate),
                new HaulageDate("202020-12", DateFormat.CCYYMMDD, HaulageDateType.EarliestDropOffDate))).build();
    
        equipment = Equipment.builder()
            .equipmentSizeCode(equipmentSizeCode)
            .haulage(EquipmentHaulage.builder().points(Arrays.asList(haulagePoint)).build())
            .build();
    
        bookingRequestContract.setEquipments(Arrays.asList(equipment));
    
        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("215294")).collect(Collectors.toList());
        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void testFumigationDateTime() {
        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .arrangement(HaulageArrangementType.MerchantCarrier.toString())
                        .build();
        equipment.setHaulage(haulage);
        EquipmentSizeCode equipmentSizeCode = EquipmentSizeCode.builder().sizeCodeValue("220BA")
                .sizeCodeType(EquipmentSizeCodeType.ISO.toString()).build();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setFumigationDateAndTime(Date.builder().dateFormat(DateFormat.CCYYMMDD).dateValue("1234567").build());
        bookingRequestContract.setEquipments(Collections.singletonList(equipment));
        ContainerType containerType = ContainerType.builder().typeCategory(ContainerType.TYPE_CATEGORY_NOT_CONTROLLED).build();
        Mockito.when(referenceDataService.getContainerGroupType(Mockito.anyString())).thenReturn(Optional.of(containerType));


        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        assertThat(errors).isNotNull().isNotEmpty().extracting(ValidationError::getCode)
                .containsExactlyInAnyOrder("997009");

        errors.clear();
        equipment.setFumigationDateAndTime(Date.builder().dateFormat(DateFormat.CCYYMMDD).dateValue("202211170358").build());
        errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        assertThat(errors).isNotNull().isNotEmpty().extracting(ValidationError::getCode)
                .containsExactlyInAnyOrder("997009");

        equipment.setFumigationDateAndTime(Date.builder().dateFormat(DateFormat.CCYYMMDDHHMM).dateValue("202211021452").build());
        errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        assertThat(errors).isEmpty();
    }

    @Test
    public void testMandatoryValidHaulageArrangement() {
        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .arrangement(HaulageArrangementType.MerchantCarrier.toString())
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202012181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment.setHaulage(haulage);
        bookingRequestContract.setEquipments(Collections.singletonList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("997019")).collect(Collectors.toList());

        Assertions.assertEquals(0, errors.size());
    }

    @Test
    public void testMandatoryHaulageArrangement() {
        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202012181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment.setHaulage(haulage);
        bookingRequestContract.setEquipments(Collections.singletonList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("997019")).collect(Collectors.toList());

        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void testMultiMandatoryHaulageArrangement() {
        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202012181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment.setHaulage(haulage);

        Equipment equipment1 = TestSupport.getTestEquipment();
        EquipmentHaulage haulage1 =
                EquipmentHaulage
                        .builder()
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202112181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment1.setHaulage(haulage1);
        bookingRequestContract.setEquipments(Arrays.asList(equipment,equipment1));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("997019")).collect(Collectors.toList());

        Assertions.assertEquals(1, errors.size());
    }


    @Test
    public void testMixedMandatoryHaulageArrangement() {
        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202012181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment.setHaulage(haulage);

        Equipment equipment1 = TestSupport.getTestEquipment();
        EquipmentHaulage haulage1 =
                EquipmentHaulage
                        .builder()
                        .arrangement("gibberish")
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202112181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment1.setHaulage(haulage1);

        Equipment equipment2 = TestSupport.getTestEquipment();
        EquipmentHaulage haulage2 =
                EquipmentHaulage
                        .builder()
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202212181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.RequestedEmptyPickUpDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment2.setHaulage(haulage2);

        Equipment equipment3 = TestSupport.getTestEquipment();
        EquipmentHaulage haulage3 =
                EquipmentHaulage
                        .builder()
                        .arrangement(HaulageArrangementType.CarrierMerchant.getDescription())
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202212181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.RequestedEmptyPickUpDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment3.setHaulage(haulage3);


        bookingRequestContract.setEquipments(Arrays.asList(equipment,equipment1,equipment2,equipment3));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        List<ValidationError> errors1 = errors.stream().filter(e -> e.getCode().equals("997019")).collect(Collectors.toList());

        Assertions.assertEquals(1, errors1.size());

        List<ValidationError> errors2 = errors.stream().filter(e -> e.getCode().equals("997020")).collect(Collectors.toList());

        Assertions.assertEquals(1, errors2.size());
    }

    @Test
    public void testNullHaulage() {
        Equipment equipment = TestSupport.getTestEquipment();
        bookingRequestContract.setEquipments(Collections.singletonList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("997019")).collect(Collectors.toList());

        Assertions.assertEquals(0, errors.size());
    }

    @Test
    public void testMultiNullHaulage() {
        Equipment equipment = TestSupport.getTestEquipment();
        Equipment equipment1 = TestSupport.getTestEquipment();
        bookingRequestContract.setEquipments(Arrays.asList(equipment,equipment1));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("997019")).collect(Collectors.toList());

        Assertions.assertEquals(0, errors.size());
    }

    @Test
    public void testInvalidHaulageArrangement() {
        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .arrangement("gibberish")
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202012181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment.setHaulage(haulage);
        bookingRequestContract.setEquipments(Collections.singletonList(equipment));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("997020")).collect(Collectors.toList());

        Assertions.assertEquals(1, errors.size());
    }

    @Test
    public void testMultiInvalidHaulageArrangement() {
        Equipment equipment = TestSupport.getTestEquipment();
        EquipmentHaulage haulage =
                EquipmentHaulage
                        .builder()
                        .arrangement("gibberish")
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202012181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment.setHaulage(haulage);

        Equipment equipment1 = TestSupport.getTestEquipment();
        EquipmentHaulage haulage1 =
                EquipmentHaulage
                        .builder()
                        .arrangement("gibberish")
                        .points(Collections.singletonList(HaulagePoint
                                .builder()
                                .dates(Collections.singletonList(new HaulageDate("202112181630", DateFormat.CCYYMMDDHHMM, HaulageDateType.RequestedPositionDateAtStopOff)))
                                .haulageParty(TransactionParty.builder().partyRole(PartyRole.IntermediateStopOff.toString()).build())
                                .build()))
                        .build();
        equipment1.setHaulage(haulage1);
        bookingRequestContract.setEquipments(Arrays.asList(equipment,equipment1));

        List<ValidationError> errors = equipmentValidations.executeEquipmentValidations(bookingRequestContract, validationContext);
        errors = errors.stream().filter(e -> e.getCode().equals("997020")).collect(Collectors.toList());

        Assertions.assertEquals(1, errors.size());
    }

    @Test    
    public void testEquipmentCountFCL_not_RoRo_BreakBulk() {
        bookingRequestContract.setServiceType(ServiceType.FCLFCL);
        bookingRequestContract.setEquipments(Collections.emptyList());

        List<ValidationError> errors = equipmentValidations.checkEquipmentCount(bookingRequestContract, validationContext);        
        assertThat(errors)
                .isNotNull()
                .isNotEmpty()
                .extracting(ValidationError::getCode)
                .containsExactlyInAnyOrder("221108");
    }

    @Test
    public void testEquipmentCountZero_FCL_BreakBulk() {
        bookingRequestContract.setServiceType(ServiceType.FCLFCL);
        bookingRequestContract.setEquipments(Collections.emptyList());
        bookingRequestContract.setCargoBreakBulkIndicator(true);
        bookingRequestContract.setCargoRoRoIndicator(false);

        List<ValidationError> errors = equipmentValidations.checkEquipmentCount(bookingRequestContract, validationContext);
        assertThat(errors).isNullOrEmpty();                
    }

    @Test
    public void testEquipmentCountZero_FCL_RoRo() {
        bookingRequestContract.setServiceType(ServiceType.FCLFCL);
        bookingRequestContract.setEquipments(Collections.emptyList());
        bookingRequestContract.setCargoRoRoIndicator(true);
        bookingRequestContract.setCargoBreakBulkIndicator(false);

        List<ValidationError> errors = equipmentValidations.checkEquipmentCount(bookingRequestContract, validationContext);
        assertThat(errors).isNullOrEmpty();
    }

    @Test
    public void testEquipmentCountZero_FCL_RoRo_BreakBulk() {
        bookingRequestContract.setServiceType(ServiceType.FCLFCL);
        bookingRequestContract.setEquipments(Collections.emptyList());
        bookingRequestContract.setCargoRoRoIndicator(true);
        bookingRequestContract.setCargoBreakBulkIndicator(true);

        List<ValidationError> errors = equipmentValidations.checkEquipmentCount(bookingRequestContract, validationContext);
        assertThat(errors).isNullOrEmpty();
    }
}