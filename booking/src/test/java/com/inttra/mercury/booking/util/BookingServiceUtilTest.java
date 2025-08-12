package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import org.junit.jupiter.api.Assertions;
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

    @Test
    void setsTransportableUnitsWhenRoRoIndicatorIsTrue() {
        Contract contract = new BookingRequestContract();
        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        oogDetails.setHeight(getDimension(30.0, DimensionType.Centimeter));
        oogDetails.setWidth(getDimension(20.0, DimensionType.Centimeter));
        oogDetails.setLength(getDimension(10.0, DimensionType.Centimeter));

        PackageDetails packageDetails1 = new PackageDetails();
        packageDetails1.setOutOfGaugeDetails(oogDetails);

        PackageDetails packageDetails2 = new PackageDetails();
        OutOfGaugeDetails oogDetails1 = new OutOfGaugeDetails();
        oogDetails1.setHeight(getDimension(30.0, DimensionType.Centimeter));
        oogDetails1.setWidth(getDimension(20.0, DimensionType.Centimeter));
        oogDetails1.setLength(getDimension(10.0, DimensionType.Centimeter));
        oogDetails1.setNumberOfTransportableUnits(55);

        packageDetails2.setOutOfGaugeDetails(oogDetails1);

        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(packageDetails1, packageDetails2));
        BookingServiceUtil.supplementNatureOfCargo(contract);

        Assertions.assertEquals(1, contract.calcPackageDetails().get(0).getOutOfGaugeDetails().getNumberOfTransportableUnits());
        Assertions.assertEquals(55, contract.calcPackageDetails().get(1).getOutOfGaugeDetails().getNumberOfTransportableUnits());
    }

    @Test
    void doesNotSetTransportableUnitsWhenIndicatorsAreFalse() {
        when(contract.isCargoRoRoIndicator()).thenReturn(false);
        when(contract.isCargoBreakBulkIndicator()).thenReturn(false);

        BookingServiceUtil.supplementNatureOfCargo(contract);

        verify(contract, never()).calcPackageDetails();
    }

    @Test
    void doesNotSetTransportableUnitsWhenOutOfGaugeDetailsAreNull() {
        PackageDetails packageDetails = mock(PackageDetails.class);
        when(packageDetails.getOutOfGaugeDetails()).thenReturn(null);

        when(contract.isCargoRoRoIndicator()).thenReturn(true);
        when(contract.calcPackageDetails()).thenReturn(List.of(packageDetails));

        BookingServiceUtil.supplementNatureOfCargo(contract);

        verify(contract, never()).setCargoRoRoIndicator(true);
    }

    @Test
    void doesNotSetTransportableUnitsWhenDimensionsAreInvalid() {
        OutOfGaugeDetails oogDetails = mock(OutOfGaugeDetails.class);
        when(oogDetails.getNumberOfTransportableUnits()).thenReturn(0);
        when(oogDetails.getLength()).thenReturn(null);
        when(oogDetails.getWidth()).thenReturn(null);
        when(oogDetails.getHeight()).thenReturn(null);

        PackageDetails packageDetails = mock(PackageDetails.class);
        when(packageDetails.getOutOfGaugeDetails()).thenReturn(oogDetails);

        when(contract.isCargoRoRoIndicator()).thenReturn(true);
        when(contract.calcPackageDetails()).thenReturn(List.of(packageDetails));

        BookingServiceUtil.supplementNatureOfCargo(contract);

        verify(oogDetails, never()).setNumberOfTransportableUnits(1);
    }

    @Test
    void setsTransportableUnitsNullValue() {
        Contract contract = new BookingRequestContract();
        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        oogDetails.setHeight(getDimension(null, DimensionType.Centimeter));
        oogDetails.setWidth(getDimension(null, DimensionType.Centimeter));
        oogDetails.setLength(getDimension(null, DimensionType.Centimeter));

        PackageDetails packageDetails1 = new PackageDetails();
        packageDetails1.setOutOfGaugeDetails(oogDetails);

        PackageDetails packageDetails2 = new PackageDetails();
        OutOfGaugeDetails oogDetails1 = new OutOfGaugeDetails();
        oogDetails1.setHeight(getDimension(30.0, DimensionType.Centimeter));
        oogDetails1.setWidth(getDimension(20.0, DimensionType.Centimeter));
        oogDetails1.setLength(getDimension(10.0, DimensionType.Centimeter));
        oogDetails1.setNumberOfTransportableUnits(-1);

        packageDetails2.setOutOfGaugeDetails(oogDetails1);

        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(packageDetails1, packageDetails2));
        BookingServiceUtil.supplementNatureOfCargo(contract);

        Assertions.assertEquals(0, contract.calcPackageDetails().get(0).getOutOfGaugeDetails().getNumberOfTransportableUnits());
        Assertions.assertEquals(1, contract.calcPackageDetails().get(1).getOutOfGaugeDetails().getNumberOfTransportableUnits());
    }

    @Test
    void trimsDescriptionsExceedingMaxLength() {
        BookingRequestContract contract = new BookingRequestContract();
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setTypeDescription("A".repeat(150));
        packageDetails.setInTypeDescription("B".repeat(120));
        packageDetails.setInInTypeDescription("C".repeat(200));
        contract.setPackageDetails(List.of(packageDetails));

        BookingServiceUtil.trimPackageDescription(contract);

        Assertions.assertEquals(100, contract.getPackageDetails().get(0).getTypeDescription().length());
        Assertions.assertEquals(100, contract.getPackageDetails().get(0).getInTypeDescription().length());
        Assertions.assertEquals(100, contract.getPackageDetails().get(0).getInInTypeDescription().length());
    }

    @Test
    void doesNotTrimDescriptionsWithinMaxLength() {
        BookingRequestContract contract = new BookingRequestContract();
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setTypeDescription("Short description");
        packageDetails.setInTypeDescription("Another short description");
        packageDetails.setInInTypeDescription("Yet another short description");
        contract.setPackageDetails(List.of(packageDetails));

        BookingServiceUtil.trimPackageDescription(contract);

        Assertions.assertEquals("Short description", contract.getPackageDetails().get(0).getTypeDescription());
        Assertions.assertEquals("Another short description", contract.getPackageDetails().get(0).getInTypeDescription());
        Assertions.assertEquals("Yet another short description", contract.getPackageDetails().get(0).getInInTypeDescription());
    }

    @Test
    void handlesNullDescriptionsGracefully() {
        BookingRequestContract contract = new BookingRequestContract();
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setTypeDescription(null);
        packageDetails.setInTypeDescription(null);
        packageDetails.setInInTypeDescription(null);
        contract.setPackageDetails(List.of(packageDetails));

        BookingServiceUtil.trimPackageDescription(contract);

        Assertions.assertNull(contract.getPackageDetails().get(0).getTypeDescription());
        Assertions.assertNull(contract.getPackageDetails().get(0).getInTypeDescription());
        Assertions.assertNull(contract.getPackageDetails().get(0).getInInTypeDescription());
    }

    @Test
    void handlesEmptyPackageDetailsList() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setPackageDetails(List.of());

        BookingServiceUtil.trimPackageDescription(contract);

        Assertions.assertTrue(contract.getPackageDetails().isEmpty());
    }
    

    private Dimension getDimension(Double value, DimensionType type) {
        Dimension dimension = new Dimension();
        dimension.setType(type);
        dimension.setValue(value);
        return dimension;
    }

    
}