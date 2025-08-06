package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.AirFlow;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AirFlowType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import org.junit.jupiter.api.Assertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType.PurchaseOrderNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
        referenceDataService = mock(ReferenceDataService.class);
        DateValidations dateValidations = new DateValidations();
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

        Assertions.assertNotNull(errors);
        Assertions.assertEquals(errors.size(), 3);
        Assertions.assertEquals(errors.get(0).getCode(), "215170");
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

        when(referenceDataService.getContainerGroupType("22B0")).thenReturn(Optional.of(containerType));
        when(referenceDataService.getContainerGroupType("22B1")).thenReturn(Optional.empty());
        rules.add(equipmentValidations::checkEquipmentCodes);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);

        String errorMessage = "The equipment Size / Type Code '22B1' is invalid. It must be a valid ISO Size / Type code supported by INTTRA. Equipment Loop: 2";
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertTrue(validationContext.hasValidationError());
        Assertions.assertEquals(1,validationContext.getValidationErrors().size());
        Assertions.assertEquals(errorMessage,validationContext.getValidationErrors().get(0).getMessage());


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
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertEquals(0,validationContext.getValidationErrors().size());
    }

    @Test
    public void testCheckForNumberOfContainer() {
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;
        List<Equipment> equipmentList = new ArrayList<>();
        equipmentSizeCode = new EquipmentSizeCode();
        equipmentSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        equipmentSizeCode.setSizeCodeValue("22B0");
        equipment = new Equipment();
        equipment.setEquipmentSizeCode(equipmentSizeCode);
        equipment.setIdentifierValue("HLCU7645231");
        equipment.setCount(2);
        equipmentList.add(equipment);

        confirmPendingMessage.setEquipments(equipmentList);
        rules.add(equipmentValidations::checkForNumberOfContainers);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);

        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertEquals(1, validationContext.getValidationErrors().size());
        String errorText = "Number of Containers '2' must equal 1 if Equipment Number is provided. Equipment Loop: 1; Equipment Size/Type: 22B0; Equipment Number: HLCU7645231";
        Assertions.assertEquals(errorText, validationContext.getValidationErrors().get(0).getMessage());
        Assertions.assertEquals("206763", validationContext.getValidationErrors().get(0).getKey());

    }

    @Test
    public void testCheckForHaulageArrangeCode(){

        Equipment equipment1 = Equipment.builder()
            .haulage(EquipmentHaulage.builder()
                .arrangement("ABC")
                .build()).build();
        Equipment equipment2 = Equipment.builder()
            .haulage(EquipmentHaulage.builder()
                .arrangement("ABCD")
                .build()).build();

        confirmPendingMessage.setEquipments(Arrays.asList(equipment1, equipment2));
        rules.add(equipmentValidations::checkForHaulageArrangementcode);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertEquals(1, validationContext.getValidationErrors().size());
        String errorText = "Equipment Haulage Arrangement Code must be same for all Equipment Groups.";
        Assertions.assertEquals(errorText, validationContext.getValidationErrors().get(0).getMessage());
        Assertions.assertEquals("206590", validationContext.getValidationErrors().get(0).getKey());
    }

    @Test
    public void testCheckForHaulageArrangeCode_MissingArrangemendcode(){

        Equipment equipment1 = Equipment.builder()
            .haulage(EquipmentHaulage.builder()
                .arrangement("ABC")
                .build()).build();
        Equipment equipment2 = Equipment.builder()
            .haulage(EquipmentHaulage.builder()
                .build()).build();

        confirmPendingMessage.setEquipments(Arrays.asList(equipment1, equipment2));
        rules.add(equipmentValidations::checkForHaulageArrangementcode);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertEquals(1, validationContext.getValidationErrors().size());
        String errorText = "Equipment Haulage Arrangement Code must be same for all Equipment Groups.";
        Assertions.assertEquals(errorText, validationContext.getValidationErrors().get(0).getMessage());
        Assertions.assertEquals("206590", validationContext.getValidationErrors().get(0).getKey());
    }

    @Test
    public void testCheckForHaulageArrangeCode_NoArrangemendcode(){

        Equipment equipment1 = Equipment.builder()
            .haulage(EquipmentHaulage.builder()
                .build()).build();
        Equipment equipment2 = Equipment.builder().build();

        confirmPendingMessage.setEquipments(Arrays.asList(equipment1, equipment2));
        rules.add(equipmentValidations::checkForHaulageArrangementcode);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertEquals(0, validationContext.getValidationErrors().size());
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
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertEquals(4,validationContext.getValidationErrors().size());
        List<String> errorMessages = validationContext.getValidationErrors().stream()
            .map(validationError -> validationError.getMessage()).collect(Collectors.toList());
        String errorText = "Container Net Weight '%s' is invalid. It may only have a ";
        errorText = errorText +  "precision of 3 decimal places no more than a single decimal";
        errorText = errorText +  " ('.') and no comma's (','). Equipment Loop: %s; Size/Type Code: 22B1";

        String errorMessage = String.format(errorText,"-2000",1);
        Assertions.assertTrue(errorMessages.contains(errorMessage));

        errorMessage = String.format(errorText,"2000.2534",2);
        Assertions.assertTrue(errorMessages.contains(errorMessage));

        errorMessage = String.format(errorText,"20.00.2534",3);
        Assertions.assertTrue(errorMessages.contains(errorMessage));

        errorMessage = String.format(errorText,"20,000.2534",4);
        Assertions.assertTrue(errorMessages.contains(errorMessage));

        Assertions.assertEquals("215180",validationContext.getValidationErrors().stream()
            .map(validationError -> validationError.getKey()).distinct().findFirst().orElse(""));
    }

    @Test
    public void testCheckForContainerHaulageDates_Valid(){
        TransactionParty party;
        HaulageDate haulageDate;
        HaulagePoint haulagePoint;
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;

        equipmentSizeCode = EquipmentSizeCode.builder().sizeCodeValue("220BA")
            .sizeCodeType(EquipmentSizeCodeType.ISO.toString()).build();
        LocalDateTime currentDateTime = LocalDateTime.now();
        String dateValue = currentDateTime.format(DateTimeFormatter.BASIC_ISO_DATE);
        haulageDate = new HaulageDate(dateValue, DateFormat.CCYYMMDD, HaulageDateType.EmptyPickupDate);
        party = TestSupport.getTestTransactionParty();
        party.setRole(PartyRole.EmptyPickUp);
        haulagePoint = HaulagePoint.builder().haulageParty(party).dates(Arrays.asList(haulageDate)).build();
        equipment = Equipment.builder()
            .equipmentSizeCode(equipmentSizeCode)
            .haulage(EquipmentHaulage.builder().points(Arrays.asList(haulagePoint)).build())
            .build();

        confirmPendingMessage.setEquipments(Arrays.asList(equipment));
        rules.add(equipmentValidations::checkForHaulageDate);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertFalse(validationContext.hasValidationError());
    }

    @Test
    public void testCheckForContainerHaulageDates_SubContractorWithDates(){
        TransactionParty party;
        HaulageDate haulageDate;
        HaulagePoint haulagePoint;
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;

        equipmentSizeCode = EquipmentSizeCode.builder().sizeCodeValue("220BA")
            .sizeCodeType(EquipmentSizeCodeType.ISO.toString()).build();
        haulageDate = new HaulageDate("20180518", DateFormat.CCYYMMDD, HaulageDateType.EmptyPickupDate);
        party = TestSupport.getTestTransactionParty();
        party.setRole(PartyRole.ReeferSubcontractor);
        haulagePoint = HaulagePoint.builder().haulageParty(party).dates(Arrays.asList(haulageDate)).build();
        equipment = Equipment.builder()
            .equipmentSizeCode(equipmentSizeCode)
            .haulage(EquipmentHaulage.builder().points(Arrays.asList(haulagePoint)).build())
            .build();

        confirmPendingMessage.setEquipments(Arrays.asList(equipment));
        rules.add(equipmentValidations::checkForHaulageDate);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        List<ValidationError> errors = validationContext.getValidationErrors();
        errors = errors.stream().filter(e -> e.getCode().equals("215343")).collect(Collectors.toList());
        String errorText = "A Date may not be provided for Subcontractor Party Type. Equipment Loop: 1; Equipment Size/Type: 220BA";
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(1, errors.size());
        Assertions.assertEquals("215343", errors.get(0).getKey());
        Assertions.assertEquals(errorText, errors.get(0).getMessage());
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
            .dates(Arrays.asList(new HaulageDate("20200518", DateFormat.CCYYMMDDHHMM, HaulageDateType.StopOffPositioningDate),
                new HaulageDate("202005181215", DateFormat.CCYYMMDD, HaulageDateType.EarliestDropOffDate))).build();
        equipment = Equipment.builder()
            .equipmentSizeCode(equipmentSizeCode)
            .haulage(EquipmentHaulage.builder().points(Arrays.asList(haulagePoint)).build())
            .build();

        confirmPendingMessage.setEquipments(Arrays.asList(equipment));
        rules.add(equipmentValidations::checkForHaulageDate);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);

        String errorText = "StopOff Positioning Date '20200518' for Ship From is invalid. When format is 'CCYYMMDDHH24MI' the date must include time component between 0000 and 2359. Equipment Loop: 1; Equipment Size/Type: 220BA";
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertTrue(validationContext.hasValidationError());
        Assertions.assertEquals(4, validationContext.getValidationErrors().size());
        Assertions.assertEquals("215295", validationContext.getValidationErrors().get(0).getKey());
        Assertions.assertEquals(errorText, validationContext.getValidationErrors().get(0).getMessage());

        errorText = "Earliest DropOff Date '202005181215' for Ship From is invalid. When format is 'CCYYMMDD' the date must not include time. Equipment Loop: 1; Equipment Size/Type: 220BA";
        Assertions.assertEquals("215294", validationContext.getValidationErrors().get(1).getKey());
        Assertions.assertEquals(errorText, validationContext.getValidationErrors().get(1).getMessage());
    }

    @Test
    public void testCheckForHaulageDate_215289() {
        String errorText = "Date type Empty Positioning Date at Ship From Location may only be provided for party type Ship From. Equipment Loop: 1; Equipment Size/Type: 220BA";
        checkForHaulageDate_PartyType(HaulageDateType.EmptyPositioningDate, PartyRole.IntermediateStopOff, "215289", errorText);
    }

    @Test
    public void testCheckForHaulageDate_215291() {
        String errorText = "Date type Full Pick Up Date may only be provided for party type Ship From or party type Intermediate Export Stop Off location. Equipment Loop: 1; Equipment Size/Type: 220BA";
        checkForHaulageDate_PartyType(HaulageDateType.FullPickUpDateTime, PartyRole.FullDropOFF, "215291", errorText);
    }

    @Test
    public void testCheckForHaulageDate_224139() {
        String errorText = "Date type Stop Off Positioning Date may only be provided for party type Intermediate Export Stop-Off Point. Equipment Loop: 1; Equipment Size/Type: 220BA";
        checkForHaulageDate_PartyType(HaulageDateType.StopOffPositioningDate, PartyRole.FullDropOFF, "224139", errorText);
    }

    @Test
    public void testCheckForHaulageDate_224141() {
        String errorText = "Date Type Estimated Delivery Date may only be provided for Party Type Ship To. Equipment Loop: 1; Equipment Size/Type: 220BA";
        checkForHaulageDate_PartyType(HaulageDateType.EstimatedDoorDeliveryDate, PartyRole.FullDropOFF, "224141", errorText);
    }

    @Test
    public void testCheckForHaulageDate_224143() {
        String errorText = "Date Type Empty Pick Up Date may only be provided for Party Type Empty Pick Up Location. Equipment Loop: 1; Equipment Size/Type: 220BA";
        checkForHaulageDate_PartyType(HaulageDateType.EmptyPickupDate, PartyRole.FullDropOFF, "224143", errorText);
    }

    @Test
    public void testCheckForHaulageDate_224145() {
        String errorText = "Date Type Earliest Drop Off Date may only be provided for Party Type Full Drop Off Location. Equipment Loop: 1; Equipment Size/Type: 220BA";
        checkForHaulageDate_PartyType(HaulageDateType.EarliestDropOffDate, PartyRole.ShipFrom, "224145", errorText);
    }

    @Test
    public void testCheckForHaulageDate_224147() {
        String errorText = "Date Type Closing Date may only be provided for Party Type Full Drop Off Location. Equipment Loop: 1; Equipment Size/Type: 220BA";
        checkForHaulageDate_PartyType(HaulageDateType.ClosingDate, PartyRole.ShipFrom, "224147", errorText);
    }

    private void checkForHaulageDate_PartyType(HaulageDateType haulageDateType, PartyRole partyRole, String errorKey, String errorText) {
        TransactionParty party;
        HaulagePoint haulagePoint;
        Equipment equipment;
        EquipmentSizeCode equipmentSizeCode;

        equipmentSizeCode = EquipmentSizeCode.builder().sizeCodeValue("220BA")
            .sizeCodeType(EquipmentSizeCodeType.ISO.toString()).build();
        party = TestSupport.getTestTransactionParty();
        party.setRole(partyRole);
        haulagePoint = HaulagePoint.builder().haulageParty(party)
            .dates(Arrays.asList(new HaulageDate("20180518", DateFormat.CCYYMMDDHHMM, haulageDateType))).build();
        equipment = Equipment.builder()
            .equipmentSizeCode(equipmentSizeCode)
            .haulage(EquipmentHaulage.builder().points(Arrays.asList(haulagePoint)).build())
            .build();

        confirmPendingMessage.setEquipments(Arrays.asList(equipment));
        rules.add(equipmentValidations::checkForHaulageDate);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertTrue(validationContext.getValidationErrors().stream().anyMatch(validationError -> validationError.getKey().equals(errorKey)));
        Assertions.assertTrue(validationContext.getValidationErrors().stream().anyMatch(validationError -> validationError.getMessage().equals(errorText)));
    }
    
    private List<Equipment> getEquipments(int number){
        List<Equipment> equipmentList = new ArrayList<>();
        Equipment equipment;
        EquipmentSizeCode eqpSizeCode;
        for(int i=0; i<number; i++){
            equipment = new Equipment();
            eqpSizeCode = new EquipmentSizeCode();
            eqpSizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
            eqpSizeCode.setSizeCodeValue("22B0");
            equipment.setEquipmentSizeCode(eqpSizeCode);
            equipment.setIdentifierValue("HLCU7645231");
            equipment.setCount(1);
            equipmentList.add(equipment);
        }
        return equipmentList;
    }

    @Test
    public void testCheckMaxNumberOfContainers() {

        confirmPendingMessage.setEquipments(getEquipments(1000));
        rules.add(equipmentValidations::checkForMaxContainerCount);
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        assertThat(validationContext.getValidationErrors()).isNotNull().hasSize(1);
        assertThat(validationContext.getValidationErrors().get(0)).hasFieldOrPropertyWithValue("key", "228008");
    }

    @Test
    public void reeferValidations_addsErrorWhenReeferContainerHasNoTemperatureOrNar() {

        List<Equipment> equipments = getEquipments(1);
        equipments.get(0).setTemperature(null);
        confirmPendingMessage.setEquipments(equipments);

        when(referenceDataService.getContainerGroupType(any())).thenReturn(Optional.of(ContainerType.builder().typeCategory("Reefer").build()));

        List<ValidationError> errors = equipmentValidations.reeferValidations(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("200614");
    }

    @Test
    public void reeferValidations_addsErrorWhenNonControlledContainerHasTemperatureOrNar() {
        List<Equipment> equipments = getEquipments(1);
        equipments.get(0).setTemperature(Temperature.builder().value("5.0").build());
        confirmPendingMessage.setEquipments(equipments);

        when(referenceDataService.getContainerGroupType(any())).thenReturn(Optional.of(ContainerType.builder().typeCategory("Other").build()));
        List<ValidationError> errors = equipmentValidations.reeferValidations(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("200615");
    }

    @Test
    public void reeferValidations_addsErrorWhenActiveReeferHasInvalidFlagsWithoutTemperature() {

      
        List<Equipment> equipments = getEquipments(1);
        equipments.get(0).setTemperature(null);
        ReeferHandling reeferHandling = new ReeferHandling();
        reeferHandling.setHumidity(true);
        equipments.get(0).setReeferHandling(reeferHandling);
        confirmPendingMessage.setEquipments(equipments);
        
        when(referenceDataService.getContainerGroupType(any())).thenReturn(Optional.of(ContainerType.builder().typeCategory("Hybrid").build()));

        List<ValidationError> errors = equipmentValidations.reeferValidations(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("215235");
    }

    @Test
    public void reeferValidations_addsErrorWhenNonActiveReeferHasTemperature() {
        List<Equipment> equipments = getEquipments(1);
        equipments.get(0).setTemperature(Temperature.builder().value("5.0").build());
        equipments.get(0).setNonActiveReefer(true);
        confirmPendingMessage.setEquipments(equipments);
        
        when(referenceDataService.getContainerGroupType(any())).thenReturn(Optional.of(ContainerType.builder().typeCategory("Hybrid").build()));
        List<ValidationError> errors = equipmentValidations.reeferValidations(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("200616");
    }

    @Test
    public void reeferValidations_doesNotAddErrorForValidReeferContainer() {
        List<Equipment> equipments = getEquipments(1);
        equipments.get(0).setTemperature(Temperature.builder().value("5.0").build());
        confirmPendingMessage.setEquipments(equipments);

        when(referenceDataService.getContainerGroupType(any())).thenReturn(Optional.of(ContainerType.builder().typeCategory("Reefer").build()));

        List<ValidationError> errors = equipmentValidations.reeferValidations(confirmPendingMessage, validationContext);

        assertThat(errors).isEmpty();
    }


    @Test
    public void reeferValidations_addsErrorWhenDecimalCheckForAirflow() {
        List<Equipment> equipments = getEquipments(1);
        AirFlow airFlow = new AirFlow();
        airFlow.setType(AirFlowType.CBM);
        airFlow.setValue(2.222D);
        equipments.get(0).setAirFlow(airFlow);
        equipments.get(0).setTemperature(Temperature.builder().value("5.0").build());
        confirmPendingMessage.setEquipments(equipments);

        when(referenceDataService.getContainerGroupType(any())).thenReturn(Optional.of(ContainerType.builder().typeCategory("Hybrid").build()));
        List<ValidationError> errors = equipmentValidations.reeferValidations(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("215184");
    }

    @Test
    public void reeferValidations_addsErrorWhenPositiveCheckForAirflow() {
        List<Equipment> equipments = getEquipments(1);
        AirFlow airFlow = new AirFlow();
        airFlow.setType(AirFlowType.CBM);
        airFlow.setValue(-2.222D);
        equipments.get(0).setAirFlow(airFlow);
        equipments.get(0).setTemperature(Temperature.builder().value("5.0").build());
        confirmPendingMessage.setEquipments(equipments);

        when(referenceDataService.getContainerGroupType(any())).thenReturn(Optional.of(ContainerType.builder().typeCategory("Hybrid").build()));
        List<ValidationError> errors = equipmentValidations.reeferValidations(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("215184");
    }

    @Test
    public void reeferValidations_addsErrorWhenPositiveCheckForHumidity() {
        List<Equipment> equipments = getEquipments(1);
        Atmosphere atmosphere = new Atmosphere();
        atmosphere.setGasType(GasType.HUMIDITY);
        atmosphere.setSettingValue("-2.222");
        equipments.get(0).setAtmosphere(Collections.singletonList(atmosphere));
        equipments.get(0).setTemperature(Temperature.builder().value("5.0").build());
        confirmPendingMessage.setEquipments(equipments);

        when(referenceDataService.getContainerGroupType(any())).thenReturn(Optional.of(ContainerType.builder().typeCategory("Hybrid").build()));
        List<ValidationError> errors = equipmentValidations.reeferValidations(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("215184");
    }

    @Test
    public void reeferValidations_addsErrorWhenDecimalCheckForHumidity() {
        List<Equipment> equipments = getEquipments(1);
        Atmosphere atmosphere = new Atmosphere();
        atmosphere.setGasType(GasType.HUMIDITY);
        atmosphere.setSettingValue("2.2222");
        equipments.get(0).setAtmosphere(Collections.singletonList(atmosphere));
        equipments.get(0).setTemperature(Temperature.builder().value("5.0").build());
        confirmPendingMessage.setEquipments(equipments);

        when(referenceDataService.getContainerGroupType(any())).thenReturn(Optional.of(ContainerType.builder().typeCategory("Hybrid").build()));
        List<ValidationError> errors = equipmentValidations.reeferValidations(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("215184");
    }
    
    @Test
    public void checkReferenceLength_addsErrorWhenReferenceValueExceedsMaxLength() {
        
        List<Equipment> equipments = getEquipments(1);
        EquipmentReference equipmentReference = new EquipmentReference();
        equipmentReference.setEquipmentReferenceType(EquipmentReferenceType.UniqueConsignmentNumber.toString());
        equipmentReference.setEquipmentReferenceValue("A".repeat(46));
        equipments.get(0).setReferences(Collections.singletonList(equipmentReference));
        confirmPendingMessage.setEquipments(equipments);
        
        List<ValidationError> errors = equipmentValidations.checkReferenceLength(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("999990");
    }

    @Test
    public void checkReferenceLength_doesNotAddErrorWhenReferenceValueIsWithinMaxLength() {
        List<Equipment> equipments = getEquipments(1);
        EquipmentReference equipmentReference = new EquipmentReference();
        equipmentReference.setEquipmentReferenceType(EquipmentReferenceType.CanadianCargoControlNumber.toString());
        equipmentReference.setEquipmentReferenceValue("A".repeat(45));
        equipments.get(0).setReferences(Collections.singletonList(equipmentReference));
        confirmPendingMessage.setEquipments(equipments);

        List<ValidationError> errors = equipmentValidations.checkReferenceLength(confirmPendingMessage, validationContext);

        assertThat(errors).isEmpty();
    }

    @Test
    public void checkReferenceLength_addsErrorForDefaultReferenceTypeExceedingMaxLength() {
        List<Equipment> equipments = getEquipments(1);
        EquipmentReference equipmentReference = new EquipmentReference();
        equipmentReference.setEquipmentReferenceType(PurchaseOrderNumber.toString());
        equipmentReference.setEquipmentReferenceValue("A".repeat(36));
        equipments.get(0).setReferences(Collections.singletonList(equipmentReference));
        confirmPendingMessage.setEquipments(equipments);

        List<ValidationError> errors = equipmentValidations.checkReferenceLength(confirmPendingMessage, validationContext);

        assertThat(errors).isNotEmpty();
        assertThat(errors).extracting(ValidationError::getCode).containsExactly("999990");
    }

    @Test
    public void checkReferenceLength_doesNotAddErrorForDefaultReferenceTypeWithinMaxLength() {
        List<Equipment> equipments = getEquipments(1);
        EquipmentReference equipmentReference = new EquipmentReference();
        equipmentReference.setEquipmentReferenceType("Invalid");
        equipmentReference.setEquipmentReferenceValue("A".repeat(35));
        equipments.get(0).setReferences(Collections.singletonList(equipmentReference));
        confirmPendingMessage.setEquipments(equipments);

        List<ValidationError> errors = equipmentValidations.checkReferenceLength(confirmPendingMessage, validationContext);

        assertThat(errors).isEmpty();
    }

    @Test
    public void checkReferenceLength_handlesNullReferencesGracefully() {
        List<Equipment> equipments = getEquipments(1);
        equipments.get(0).setReferences(null);
        confirmPendingMessage.setEquipments(equipments);

        List<ValidationError> errors = equipmentValidations.checkReferenceLength(confirmPendingMessage, validationContext);

        assertThat(errors).isEmpty();
    }

    @Test
    public void checkReferenceLength_handlesEmptyReferencesGracefully() {
        List<Equipment> equipments = getEquipments(1);
        EquipmentReference equipmentReference = new EquipmentReference();
        equipmentReference.setEquipmentReferenceType("Invalid");
        equipmentReference.setEquipmentReferenceValue("A".repeat(36));
        equipments.get(0).setReferences(Collections.emptyList());
        confirmPendingMessage.setEquipments(equipments);
        List<ValidationError> errors = equipmentValidations.checkReferenceLength(confirmPendingMessage, validationContext);

        assertThat(errors).isEmpty();
    }
    
}
