package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingServiceUtilTest {

    private Contract contract;

    @BeforeEach
    void setUp() {
        contract = mock(Contract.class);
    }

    @Test
    void cargoRoRoIndicatorSetWhenEquipmentHasRoRoSizeCode() {
        EquipmentSizeCode sizeCode = mock(EquipmentSizeCode.class);
        when(sizeCode.getSizeCodeValue()).thenReturn("RORO");

        Equipment equipment = mock(Equipment.class);
        when(equipment.getEquipmentSizeCode()).thenReturn(sizeCode);

        when(contract.calcEquipment()).thenReturn(List.of(equipment));
        when(contract.isCargoRoRoIndicator()).thenReturn(false);

        BookingServiceUtil.supplementNatureOfCargo(contract);

        verify(contract).setCargoRoRoIndicator(true);
    }

    @Test
    void cargoBreakBulkIndicatorSetWhenEquipmentHasBreakBulkSizeCode() {
        EquipmentSizeCode sizeCode = mock(EquipmentSizeCode.class);
        when(sizeCode.getSizeCodeValue()).thenReturn("BRBU");

        Equipment equipment = mock(Equipment.class);
        when(equipment.getEquipmentSizeCode()).thenReturn(sizeCode);

        when(contract.calcEquipment()).thenReturn(List.of(equipment));
        when(contract.isCargoBreakBulkIndicator()).thenReturn(false);

        BookingServiceUtil.supplementNatureOfCargo(contract);

        verify(contract).setCargoBreakBulkIndicator(true);
    }

    @Test
    void noIndicatorSetWhenEquipmentHasNoRelevantSizeCode() {
        EquipmentSizeCode sizeCode = mock(EquipmentSizeCode.class);
        when(sizeCode.getSizeCodeValue()).thenReturn("OTHER");

        Equipment equipment = mock(Equipment.class);
        when(equipment.getEquipmentSizeCode()).thenReturn(sizeCode);

        when(contract.calcEquipment()).thenReturn(List.of(equipment));
        when(contract.isCargoRoRoIndicator()).thenReturn(false);
        when(contract.isCargoBreakBulkIndicator()).thenReturn(false);

        BookingServiceUtil.supplementNatureOfCargo(contract);

        verify(contract, never()).setCargoRoRoIndicator(true);
        verify(contract, never()).setCargoBreakBulkIndicator(true);
    }

    @Test
    void noIndicatorSetWhenEquipmentListIsEmpty() {
        when(contract.calcEquipment()).thenReturn(List.of());
        when(contract.isCargoRoRoIndicator()).thenReturn(false);
        when(contract.isCargoBreakBulkIndicator()).thenReturn(false);

        BookingServiceUtil.supplementNatureOfCargo(contract);

        verify(contract, never()).setCargoRoRoIndicator(true);
        verify(contract, never()).setCargoBreakBulkIndicator(true);
    }

    @Test
    void noIndicatorSetWhenIndicatorsAreAlreadyTrue() {
        when(contract.isCargoRoRoIndicator()).thenReturn(true);
        when(contract.isCargoBreakBulkIndicator()).thenReturn(true);

        BookingServiceUtil.supplementNatureOfCargo(contract);

        verify(contract, never()).calcEquipment();
    }
}