package com.inttra.mercury.module.persistence;

import com.inttra.mercury.module.model.ContextCode;
import com.inttra.mercury.module.model.ModuleContext;
import com.inttra.mercury.module.persistence.mapper.aurora.ModuleReadOnlyMapper;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ModuleDao - Unit Tests")
class ModuleDaoUnitTest {

    @Mock
    private ModuleReadOnlyMapper mapper;

    @InjectMocks
    private ModuleDao dao;

    private ModuleContext testBookingContext;
    private ModuleContext testShippingInstructionContext;

    @BeforeEach
    void setUp() {
        testBookingContext = createTestModuleContext(ModuleType.Booking, true, 2);
        testShippingInstructionContext = createTestModuleContext(ModuleType.ShippingInstruction, false, 1);
    }

    // Constructor tests

    @Test
    @DisplayName("constructor - should inject ModuleReadOnlyMapper dependency")
    void constructor_shouldInjectDependency() {
        // Given
        ModuleReadOnlyMapper mockMapper = mapper;

        // When
        ModuleDao newDao = assertDoesNotThrow(() -> new ModuleDao(mockMapper));

        // Then
        assertNotNull(newDao);
    }

    // Tests for getModuleContext

    @Test
    @DisplayName("getModuleContext - with Booking module type - should return module context")
    void getModuleContext_withBookingModuleType_shouldReturnModuleContext() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        when(mapper.getModuleContext(moduleType.name())).thenReturn(testBookingContext);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(testBookingContext, result);
        assertEquals(ModuleType.Booking, result.getModuleType());
        assertTrue(result.isMultiSelect());
        assertEquals(2, result.getContextCodes().size());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - with ShippingInstruction module type - should return module context")
    void getModuleContext_withShippingInstructionModuleType_shouldReturnModuleContext() {
        // Given
        ModuleType moduleType = ModuleType.ShippingInstruction;
        when(mapper.getModuleContext(moduleType.name())).thenReturn(testShippingInstructionContext);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(testShippingInstructionContext, result);
        assertEquals(ModuleType.ShippingInstruction, result.getModuleType());
        assertFalse(result.isMultiSelect());
        assertEquals(1, result.getContextCodes().size());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - with BillOfLading module type - should return module context")
    void getModuleContext_withBillOfLadingModuleType_shouldReturnModuleContext() {
        // Given
        ModuleType moduleType = ModuleType.BillOfLading;
        ModuleContext billOfLadingContext = createTestModuleContext(ModuleType.BillOfLading, true, 3);
        when(mapper.getModuleContext(moduleType.name())).thenReturn(billOfLadingContext);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(billOfLadingContext, result);
        assertEquals(ModuleType.BillOfLading, result.getModuleType());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - with null result from mapper - should return null")
    void getModuleContext_withNullResult_shouldReturnNull() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        when(mapper.getModuleContext(moduleType.name())).thenReturn(null);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNull(result);
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - with empty context codes - should return context with empty list")
    void getModuleContext_withEmptyContextCodes_shouldReturnContextWithEmptyList() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        ModuleContext emptyContext = ModuleContext.builder()
                .moduleType(ModuleType.Booking)
                .multiSelect(false)
                .contextCodes(Collections.emptyList())
                .build();
        when(mapper.getModuleContext(moduleType.name())).thenReturn(emptyContext);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertNotNull(result.getContextCodes());
        assertTrue(result.getContextCodes().isEmpty());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - with multiSelect true - should return context with multiSelect enabled")
    void getModuleContext_withMultiSelectTrue_shouldReturnContextWithMultiSelectEnabled() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        when(mapper.getModuleContext(moduleType.name())).thenReturn(testBookingContext);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertTrue(result.isMultiSelect());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - with multiSelect false - should return context with multiSelect disabled")
    void getModuleContext_withMultiSelectFalse_shouldReturnContextWithMultiSelectDisabled() {
        // Given
        ModuleType moduleType = ModuleType.ShippingInstruction;
        when(mapper.getModuleContext(moduleType.name())).thenReturn(testShippingInstructionContext);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertFalse(result.isMultiSelect());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @ParameterizedTest
    @EnumSource(value = ModuleType.class, names = {"Booking", "ShippingInstruction", "BillOfLading", "WebBL"})
    @DisplayName("getModuleContext - parameterized test with different module types - should call mapper with correct name")
    void getModuleContext_parameterizedTest_shouldCallMapperWithCorrectName(ModuleType moduleType) {
        // Given
        ModuleContext context = createTestModuleContext(moduleType, true, 1);
        when(mapper.getModuleContext(moduleType.name())).thenReturn(context);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(moduleType, result.getModuleType());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - multiple calls with same module type - should call mapper each time")
    void getModuleContext_multipleCallsWithSameModuleType_shouldCallMapperEachTime() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        when(mapper.getModuleContext(moduleType.name())).thenReturn(testBookingContext);

        // When
        dao.getModuleContext(moduleType);
        dao.getModuleContext(moduleType);
        dao.getModuleContext(moduleType);

        // Then
        verify(mapper, times(3)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - multiple calls with different module types - should call mapper with correct names")
    void getModuleContext_multipleCallsWithDifferentModuleTypes_shouldCallMapperWithCorrectNames() {
        // Given
        when(mapper.getModuleContext(ModuleType.Booking.name())).thenReturn(testBookingContext);
        when(mapper.getModuleContext(ModuleType.ShippingInstruction.name())).thenReturn(testShippingInstructionContext);

        // When
        ModuleContext bookingResult = dao.getModuleContext(ModuleType.Booking);
        ModuleContext shippingInstructionResult = dao.getModuleContext(ModuleType.ShippingInstruction);

        // Then
        assertNotNull(bookingResult);
        assertNotNull(shippingInstructionResult);
        assertEquals(ModuleType.Booking, bookingResult.getModuleType());
        assertEquals(ModuleType.ShippingInstruction, shippingInstructionResult.getModuleType());
        verify(mapper, times(1)).getModuleContext(ModuleType.Booking.name());
        verify(mapper, times(1)).getModuleContext(ModuleType.ShippingInstruction.name());
    }

    @Test
    @DisplayName("getModuleContext - with ContainerAllocationManagement - should return module context")
    void getModuleContext_withContainerAllocationManagement_shouldReturnModuleContext() {
        // Given
        ModuleType moduleType = ModuleType.ContainerAllocationManagement;
        ModuleContext context = createTestModuleContext(moduleType, false, 2);
        when(mapper.getModuleContext(moduleType.name())).thenReturn(context);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(ModuleType.ContainerAllocationManagement, result.getModuleType());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - with OceanSchedule - should return module context")
    void getModuleContext_withOceanSchedule_shouldReturnModuleContext() {
        // Given
        ModuleType moduleType = ModuleType.OceanSchedule;
        ModuleContext context = createTestModuleContext(moduleType, true, 4);
        when(mapper.getModuleContext(moduleType.name())).thenReturn(context);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(ModuleType.OceanSchedule, result.getModuleType());
        assertEquals(4, result.getContextCodes().size());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - with Network module type - should handle correctly")
    void getModuleContext_withNetworkModuleType_shouldHandleCorrectly() {
        // Given
        ModuleType moduleType = ModuleType.Network;
        ModuleContext context = createTestModuleContext(moduleType, false, 0);
        when(mapper.getModuleContext(moduleType.name())).thenReturn(context);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(ModuleType.Network, result.getModuleType());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - with large number of context codes - should return all codes")
    void getModuleContext_withLargeNumberOfContextCodes_shouldReturnAllCodes() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        ModuleContext largeContext = createTestModuleContext(moduleType, true, 10);
        when(mapper.getModuleContext(moduleType.name())).thenReturn(largeContext);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(10, result.getContextCodes().size());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - uses ModuleType.name() method - should pass correct string to mapper")
    void getModuleContext_usesModuleTypeName_shouldPassCorrectStringToMapper() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        String expectedName = "Booking";
        when(mapper.getModuleContext(expectedName)).thenReturn(testBookingContext);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).getModuleContext(expectedName);
    }

    @Test
    @DisplayName("getModuleContext - with Registration module type - should handle correctly")
    void getModuleContext_withRegistrationModuleType_shouldHandleCorrectly() {
        // Given
        ModuleType moduleType = ModuleType.Registration;
        ModuleContext context = createTestModuleContext(moduleType, false, 1);
        when(mapper.getModuleContext(moduleType.name())).thenReturn(context);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(ModuleType.Registration, result.getModuleType());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    @Test
    @DisplayName("getModuleContext - sequential calls with alternating types - should maintain independence")
    void getModuleContext_sequentialCallsWithAlternatingTypes_shouldMaintainIndependence() {
        // Given
        when(mapper.getModuleContext(ModuleType.Booking.name())).thenReturn(testBookingContext);
        when(mapper.getModuleContext(ModuleType.ShippingInstruction.name())).thenReturn(testShippingInstructionContext);

        // When
        ModuleContext result1 = dao.getModuleContext(ModuleType.Booking);
        ModuleContext result2 = dao.getModuleContext(ModuleType.ShippingInstruction);
        ModuleContext result3 = dao.getModuleContext(ModuleType.Booking);

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        assertNotNull(result3);
        assertEquals(ModuleType.Booking, result1.getModuleType());
        assertEquals(ModuleType.ShippingInstruction, result2.getModuleType());
        assertEquals(ModuleType.Booking, result3.getModuleType());
        verify(mapper, times(2)).getModuleContext(ModuleType.Booking.name());
        verify(mapper, times(1)).getModuleContext(ModuleType.ShippingInstruction.name());
    }

    @Test
    @DisplayName("getModuleContext - with context codes containing special characters - should handle correctly")
    void getModuleContext_withContextCodesContainingSpecialCharacters_shouldHandleCorrectly() {
        // Given
        ModuleType moduleType = ModuleType.Booking;
        ContextCode code1 = ContextCode.builder().codeValue("CODE_WITH_UNDERSCORE").displayName("Code With Underscore").build();
        ContextCode code2 = ContextCode.builder().codeValue("CODE-WITH-DASH").displayName("Code With Dash").build();
        ModuleContext context = ModuleContext.builder()
                .moduleType(moduleType)
                .multiSelect(true)
                .contextCodes(Arrays.asList(code1, code2))
                .build();
        when(mapper.getModuleContext(moduleType.name())).thenReturn(context);

        // When
        ModuleContext result = dao.getModuleContext(moduleType);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContextCodes().size());
        assertEquals("CODE_WITH_UNDERSCORE", result.getContextCodes().get(0).getCodeValue());
        assertEquals("CODE-WITH-DASH", result.getContextCodes().get(1).getCodeValue());
        verify(mapper, times(1)).getModuleContext(moduleType.name());
    }

    // Helper methods

    private ModuleContext createTestModuleContext(ModuleType moduleType, boolean multiSelect, int contextCodeCount) {
        List<ContextCode> contextCodes = createTestContextCodes(contextCodeCount);
        return ModuleContext.builder()
                .moduleType(moduleType)
                .multiSelect(multiSelect)
                .contextCodes(contextCodes)
                .build();
    }

    private List<ContextCode> createTestContextCodes(int count) {
        if (count == 0) {
            return Collections.emptyList();
        }
        
        ContextCode[] codes = new ContextCode[count];
        for (int i = 0; i < count; i++) {
            codes[i] = ContextCode.builder()
                    .codeValue("CODE" + (i + 1))
                    .displayName("Display Name " + (i + 1))
                    .build();
        }
        return Arrays.asList(codes);
    }
}
