package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.dgs.service.DGSService;
import com.inttra.mercury.booking.dgs.validation.cargo.DGSCargoRule;
import com.inttra.mercury.booking.dgs.validation.equipment.DGSEquipmentRule;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DGSApiValidationsTest {

    @Mock
    private DGSService dgsService;

    @Mock
    private DGSRulesFactory factory;

    @Mock
    private DGSCargoRule cargoRule1;

    @Mock
    private DGSCargoRule cargoRule2;

    @Mock
    private DGSEquipmentRule equipmentRule1;

    @Mock
    private DGSEquipmentRule equipmentRule2;

    private DGSApiValidations dgsApiValidations;
    private MessageSupport messages;

    @BeforeEach
    void setUp() {
        messages = new MessageSupport("CargoValidations");
        dgsApiValidations = new DGSApiValidations(dgsService, factory);
    }

    @Test
    void testConstructor() {
        DGSApiValidations validations = new DGSApiValidations(dgsService, factory);
        assertThat(validations).isNotNull();
    }

    @Test
    void testValidateWithApiChannel_ExecutesAllRules() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1, cargoRule2));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1, equipmentRule2));
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(null);
        when(cargoRule2.evaluateDGSRule(dgs)).thenReturn(null);
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);
        when(equipmentRule2.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        verify(cargoRule1, times(1)).evaluateDGSRule(dgs);
        verify(cargoRule2, times(1)).evaluateDGSRule(dgs);
        verify(equipmentRule1, times(1)).evaluateDGSEquipmentRule(dgs, equipmentList);
        verify(equipmentRule2, times(1)).evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithWebChannel_ExecutesAllRules() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1));
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(null);
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.WEB, equipmentList);

        // Assert
        verify(cargoRule1, times(1)).evaluateDGSRule(dgs);
        verify(equipmentRule1, times(1)).evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithEdiChannel_ExecutesAllRules() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1));
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(null);
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.EDI, equipmentList);

        // Assert
        verify(cargoRule1, times(1)).evaluateDGSRule(dgs);
        verify(equipmentRule1, times(1)).evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithDesktopChannel_DoesNotExecuteRules() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.DESKTOP, equipmentList);

        // Assert
        verify(cargoRule1, never()).evaluateDGSRule(any());
        verify(equipmentRule1, never()).evaluateDGSEquipmentRule(any(), any());
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithCargoRuleReturningError() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        ValidationError cargoError = ValidationError.builder(messages, "997001").build();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.empty());
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(cargoError);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        verify(cargoRule1, times(1)).evaluateDGSRule(dgs);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0).getCode()).isEqualTo("997001");
    }

    @Test
    void testValidateWithEquipmentRuleReturningError() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        ValidationError equipmentError = ValidationError.builder(messages, "997003").build();

        when(factory.getDgsRuleList()).thenReturn(Stream.empty());
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1));
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(equipmentError);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        verify(equipmentRule1, times(1)).evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0).getCode()).isEqualTo("997003");
    }

    @Test
    void testValidateWithMultipleErrors() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        ValidationError cargoError1 = ValidationError.builder(messages, "997001").build();
        ValidationError cargoError2 = ValidationError.builder(messages, "997002").build();
        ValidationError equipmentError = ValidationError.builder(messages, "997003").build();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1, cargoRule2));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1));
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(cargoError1);
        when(cargoRule2.evaluateDGSRule(dgs)).thenReturn(cargoError2);
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(equipmentError);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        assertThat(errors).hasSize(3);
        assertThat(errors.get(0).getCode()).isEqualTo("997001");
        assertThat(errors.get(1).getCode()).isEqualTo("997002");
        assertThat(errors.get(2).getCode()).isEqualTo("997003");
    }

    @Test
    void testValidateWithMultipleDangerousGoods() {
        // Arrange
        DangerousGoods dgs1 = new DangerousGoods();
        DangerousGoods dgs2 = new DangerousGoods();
        DangerousGoods dgs3 = new DangerousGoods();
        List<DangerousGoods> dgsList = Arrays.asList(dgs1, dgs2, dgs3);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        List<DGSCargoRule> cargoRules = Arrays.asList(cargoRule1);
        List<DGSEquipmentRule> equipRules = Arrays.asList(equipmentRule1);

        when(factory.getDgsRuleList()).thenAnswer(inv -> cargoRules.stream());
        when(factory.getDgsEquipmentRuleList()).thenAnswer(inv -> equipRules.stream());
        when(cargoRule1.evaluateDGSRule(any())).thenReturn(null);
        when(equipmentRule1.evaluateDGSEquipmentRule(any(), any())).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        verify(cargoRule1, times(3)).evaluateDGSRule(any());
        verify(equipmentRule1, times(3)).evaluateDGSEquipmentRule(any(), any());
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithEmptyDgsList() {
        // Arrange
        List<DangerousGoods> dgsList = Collections.emptyList();
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        verify(cargoRule1, never()).evaluateDGSRule(any());
        verify(equipmentRule1, never()).evaluateDGSEquipmentRule(any(), any());
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithNoCargoRules() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        when(factory.getDgsRuleList()).thenReturn(Stream.empty());
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1));
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        verify(equipmentRule1, times(1)).evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithNoEquipmentRules() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.empty());
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        verify(cargoRule1, times(1)).evaluateDGSRule(dgs);
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithNoRules() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        when(factory.getDgsRuleList()).thenReturn(Stream.empty());
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.empty());

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithEmptyEquipmentList() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = Collections.emptyList();
        List<ValidationError> errors = new ArrayList<>();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1));
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(null);
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        verify(cargoRule1, times(1)).evaluateDGSRule(dgs);
        verify(equipmentRule1, times(1)).evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(errors).isEmpty();
    }

    @Test
    void testValidateWithMultipleDgsAndMultipleErrors() {
        // Arrange
        DangerousGoods dgs1 = new DangerousGoods();
        DangerousGoods dgs2 = new DangerousGoods();
        List<DangerousGoods> dgsList = Arrays.asList(dgs1, dgs2);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        ValidationError error1 = ValidationError.builder(messages, "997001").build();
        ValidationError error2 = ValidationError.builder(messages, "997002").build();
        ValidationError error3 = ValidationError.builder(messages, "997003").build();
        ValidationError error4 = ValidationError.builder(messages, "997004").build();

        List<DGSCargoRule> cargoRules = Arrays.asList(cargoRule1, cargoRule2);
        when(factory.getDgsRuleList()).thenAnswer(inv -> cargoRules.stream());
        when(factory.getDgsEquipmentRuleList()).thenAnswer(inv -> Stream.empty());
        
        // Use sequential returns for each rule - called twice (once per DGS)
        when(cargoRule1.evaluateDGSRule(any(DangerousGoods.class))).thenReturn(error1, error3);
        when(cargoRule2.evaluateDGSRule(any(DangerousGoods.class))).thenReturn(error2, error4);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        assertThat(errors).hasSize(4);
        List<String> errorCodes = errors.stream().map(ValidationError::getCode).collect(java.util.stream.Collectors.toList());
        assertThat(errorCodes).containsExactlyInAnyOrder("997001", "997002", "997003", "997004");
    }

    @Test
    void testValidateWithMixedNullAndNonNullErrors() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        ValidationError cargoError = ValidationError.builder(messages, "997001").build();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1, cargoRule2));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1, equipmentRule2));
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(cargoError);
        when(cargoRule2.evaluateDGSRule(dgs)).thenReturn(null);
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);
        when(equipmentRule2.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.WEB, equipmentList);

        // Assert
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0).getCode()).isEqualTo("997001");
    }

    @Test
    void testValidatePreservesExistingErrors() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        ValidationError existingError = ValidationError.builder(messages, "999999").build();
        errors.add(existingError);

        ValidationError newError = ValidationError.builder(messages, "997001").build();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.empty());
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(newError);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.EDI, equipmentList);

        // Assert
        assertThat(errors).hasSize(2);
        assertThat(errors.get(0).getCode()).isEqualTo("999999");
        assertThat(errors.get(1).getCode()).isEqualTo("997001");
    }

    @Test
    void testValidateExecutesRulesInCorrectOrder() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1, cargoRule2));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1, equipmentRule2));
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(null);
        when(cargoRule2.evaluateDGSRule(dgs)).thenReturn(null);
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);
        when(equipmentRule2.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert - verify cargo rules executed before equipment rules
        var inOrder = inOrder(cargoRule1, cargoRule2, equipmentRule1, equipmentRule2);
        inOrder.verify(cargoRule1).evaluateDGSRule(dgs);
        inOrder.verify(cargoRule2).evaluateDGSRule(dgs);
        inOrder.verify(equipmentRule1).evaluateDGSEquipmentRule(dgs, equipmentList);
        inOrder.verify(equipmentRule2).evaluateDGSEquipmentRule(dgs, equipmentList);
    }

    @Test
    void testValidateWithNullEquipmentList() {
        // Arrange
        DangerousGoods dgs = new DangerousGoods();
        List<DangerousGoods> dgsList = Collections.singletonList(dgs);
        List<Equipment> equipmentList = null;
        List<ValidationError> errors = new ArrayList<>();

        when(factory.getDgsRuleList()).thenReturn(Stream.of(cargoRule1));
        when(factory.getDgsEquipmentRuleList()).thenReturn(Stream.of(equipmentRule1));
        when(cargoRule1.evaluateDGSRule(dgs)).thenReturn(null);
        when(equipmentRule1.evaluateDGSEquipmentRule(dgs, equipmentList)).thenReturn(null);

        // Act
        dgsApiValidations.validate(dgsList, errors, Channel.API, equipmentList);

        // Assert
        verify(cargoRule1, times(1)).evaluateDGSRule(dgs);
        verify(equipmentRule1, times(1)).evaluateDGSEquipmentRule(dgs, null);
        assertThat(errors).isEmpty();
    }
}
