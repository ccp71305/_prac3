package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.SpecialServicesType;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.StowageValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKSpecialServicesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;

/**
 * Unit tests for CBookingCustomerEquipmentBuilder.populateSpecialServices method
 * to achieve full Sonar coverage.
 */
class CBookingCustEqpBldrSpclSrvcsTest {

    private CBookingCustomerEquipmentBuilder builder;
    private EquipmentType equipmentType;

    @BeforeEach
    void setUp() {
        builder = new CBookingCustomerEquipmentBuilder();
        equipmentType = new EquipmentType();
        equipmentType.setEquipmentCount("1");
    }

    // Test null special services - should not set special services
    @Test
    void testPopulateSpecialServices_WithNullSpecialServices_DoesNotSetSpecialServices() {
        equipmentType.setSpecialServices(null);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result);
        assertNotNull(result.getEquipment());
        assertEquals(1, result.getEquipment().size());
        assertNull(result.getEquipment().get(0).getSpecialServices());
    }

    // Test getSpecialServicesStowage - AboveDeck
    @Test
    void testPopulateSpecialServices_WithStowageAboveDeck_SetsAboveDeck() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("AboveDeck");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(StowageValues.ABOVE_DECK, result.getEquipment().get(0).getSpecialServices().getStowage());
    }

    // Test getSpecialServicesStowage - BelowDeck
    @Test
    void testPopulateSpecialServices_WithStowageBelowDeck_SetsBelowDeck() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("BelowDeck");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(StowageValues.BELOW_DECK, result.getEquipment().get(0).getSpecialServices().getStowage());
    }

    // Test getSpecialServicesStowage - empty stowage
    @Test
    void testPopulateSpecialServices_WithEmptyStowage_DoesNotSetStowage() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        PIBKSpecialServicesType resultSpecialServices = result.getEquipment().get(0).getSpecialServices();
        // Empty stowage returns null, so special services shouldn't be set
        assertNull(resultSpecialServices);
    }

    // Test getSpecialServicesStowage - unknown stowage value
    @Test
    void testPopulateSpecialServices_WithUnknownStowage_DoesNotSetStowage() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("UnknownValue");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        // Unknown value returns null, so special services shouldn't be set
        assertNull(result.getEquipment().get(0).getSpecialServices());
    }

    // Test getSpecialServicesFoodGradeEquipmentRequested - True
    @Test
    void testPopulateSpecialServices_WithFoodGradeTrue_SetsTrue() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFoodGradeEquipmentRequested("True");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, result.getEquipment().get(0).getSpecialServices().getFoodGradeEquipmentRequested());
    }

    // Test getSpecialServicesFoodGradeEquipmentRequested - False
    @Test
    void testPopulateSpecialServices_WithFoodGradeFalse_SetsFalse() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFoodGradeEquipmentRequested("False");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, result.getEquipment().get(0).getSpecialServices().getFoodGradeEquipmentRequested());
    }

    // Test getSpecialServicesFoodGradeEquipmentRequested - empty
    @Test
    void testPopulateSpecialServices_WithEmptyFoodGrade_DoesNotSetFoodGrade() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFoodGradeEquipmentRequested("");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNull(result.getEquipment().get(0).getSpecialServices());
    }

    // Test getSpecialServicesFumigationRequested - True
    @Test
    void testPopulateSpecialServices_WithFumigationTrue_SetsTrue() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFumigationRequested("True");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, result.getEquipment().get(0).getSpecialServices().getFumigationRequested());
    }

    // Test getSpecialServicesFumigationRequested - False
    @Test
    void testPopulateSpecialServices_WithFumigationFalse_SetsFalse() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFumigationRequested("False");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, result.getEquipment().get(0).getSpecialServices().getFumigationRequested());
    }

    // Test getSpecialServicesGarmentOnHangersRequested - True
    @Test
    void testPopulateSpecialServices_WithGarmentOnHangersTrue_SetsTrue() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setGarmentOnHangersRequested("True");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, result.getEquipment().get(0).getSpecialServices().getGarmentOnHangersRequested());
    }

    // Test getSpecialServicesGarmentOnHangersRequested - False
    @Test
    void testPopulateSpecialServices_WithGarmentOnHangersFalse_SetsFalse() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setGarmentOnHangersRequested("False");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, result.getEquipment().get(0).getSpecialServices().getGarmentOnHangersRequested());
    }

    // Test getSpecialServicesHeavyWeightTestedRequested - True
    @Test
    void testPopulateSpecialServices_WithHeavyWeightTestedTrue_SetsTrue() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setHeavyWeightTestedRequested("True");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, result.getEquipment().get(0).getSpecialServices().getHeavyWeightTestedRequested());
    }

    // Test getSpecialServicesHeavyWeightTestedRequested - False
    @Test
    void testPopulateSpecialServices_WithHeavyWeightTestedFalse_SetsFalse() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setHeavyWeightTestedRequested("False");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, result.getEquipment().get(0).getSpecialServices().getHeavyWeightTestedRequested());
    }

    // Test getSpecialServicesSweptEquipmentRequested - True
    @Test
    void testPopulateSpecialServices_WithSweptEquipmentTrue_SetsTrue() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setSweptEquipmentRequested("True");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, result.getEquipment().get(0).getSpecialServices().getSweptEquipmentRequested());
    }

    // Test getSpecialServicesSweptEquipmentRequested - False
    @Test
    void testPopulateSpecialServices_WithSweptEquipmentFalse_SetsFalse() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setSweptEquipmentRequested("False");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, result.getEquipment().get(0).getSpecialServices().getSweptEquipmentRequested());
    }

    // Test getSpecialServicesCleanEquipmentRequested - True
    @Test
    void testPopulateSpecialServices_WithCleanEquipmentTrue_SetsTrue() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setCleanEquipmentRequested("True");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, result.getEquipment().get(0).getSpecialServices().getCleanEquipmentRequested());
    }

    // Test getSpecialServicesCleanEquipmentRequested - False
    @Test
    void testPopulateSpecialServices_WithCleanEquipmentFalse_SetsFalse() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setCleanEquipmentRequested("False");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, result.getEquipment().get(0).getSpecialServices().getCleanEquipmentRequested());
    }

    // Test getSpecialServicesEquipmentSubstituted - True
    @Test
    void testPopulateSpecialServices_WithEquipmentSubstitutedTrue_SetsTrue() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setEquipmentSubstituted("True");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.TRUE, result.getEquipment().get(0).getSpecialServices().getEquipmentSubstituted());
    }

    // Test getSpecialServicesEquipmentSubstituted - False
    @Test
    void testPopulateSpecialServices_WithEquipmentSubstitutedFalse_SetsFalse() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setEquipmentSubstituted("False");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        assertNotNull(result.getEquipment().get(0).getSpecialServices());
        assertEquals(IndicatorTypeValues.FALSE, result.getEquipment().get(0).getSpecialServices().getEquipmentSubstituted());
    }

    // Test multiple properties set together
    @Test
    void testPopulateSpecialServices_WithMultipleProperties_SetsAllProperties() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("AboveDeck");
        specialServices.setFoodGradeEquipmentRequested("True");
        specialServices.setFumigationRequested("False");
        specialServices.setGarmentOnHangersRequested("True");
        specialServices.setHeavyWeightTestedRequested("False");
        specialServices.setSweptEquipmentRequested("True");
        specialServices.setCleanEquipmentRequested("False");
        specialServices.setEquipmentSubstituted("True");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        PIBKSpecialServicesType resultSpecialServices = result.getEquipment().get(0).getSpecialServices();
        assertNotNull(resultSpecialServices);
        assertEquals(StowageValues.ABOVE_DECK, resultSpecialServices.getStowage());
        assertEquals(IndicatorTypeValues.TRUE, resultSpecialServices.getFoodGradeEquipmentRequested());
        assertEquals(IndicatorTypeValues.FALSE, resultSpecialServices.getFumigationRequested());
        assertEquals(IndicatorTypeValues.TRUE, resultSpecialServices.getGarmentOnHangersRequested());
        assertEquals(IndicatorTypeValues.FALSE, resultSpecialServices.getHeavyWeightTestedRequested());
        assertEquals(IndicatorTypeValues.TRUE, resultSpecialServices.getSweptEquipmentRequested());
        assertEquals(IndicatorTypeValues.FALSE, resultSpecialServices.getCleanEquipmentRequested());
        assertEquals(IndicatorTypeValues.TRUE, resultSpecialServices.getEquipmentSubstituted());
    }

    // Test all properties with empty values - should not set special services
    @Test
    void testPopulateSpecialServices_WithAllEmptyValues_DoesNotSetSpecialServices() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("");
        specialServices.setFoodGradeEquipmentRequested("");
        specialServices.setFumigationRequested("");
        specialServices.setGarmentOnHangersRequested("");
        specialServices.setHeavyWeightTestedRequested("");
        specialServices.setSweptEquipmentRequested("");
        specialServices.setCleanEquipmentRequested("");
        specialServices.setEquipmentSubstituted("");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        // All empty values should result in no special services being set
        assertNull(result.getEquipment().get(0).getSpecialServices());
    }

    // Test only one valid property sets special services
    @Test
    void testPopulateSpecialServices_WithOnlyOneValidProperty_SetsSpecialServices() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setStowage("");
        specialServices.setFoodGradeEquipmentRequested("");
        specialServices.setFumigationRequested("True"); // Only this is valid
        specialServices.setGarmentOnHangersRequested("");
        specialServices.setHeavyWeightTestedRequested("");
        specialServices.setSweptEquipmentRequested("");
        specialServices.setCleanEquipmentRequested("");
        specialServices.setEquipmentSubstituted("");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        PIBKSpecialServicesType resultSpecialServices = result.getEquipment().get(0).getSpecialServices();
        assertNotNull(resultSpecialServices);
        assertNull(resultSpecialServices.getStowage());
        assertNull(resultSpecialServices.getFoodGradeEquipmentRequested());
        assertEquals(IndicatorTypeValues.TRUE, resultSpecialServices.getFumigationRequested());
        assertNull(resultSpecialServices.getGarmentOnHangersRequested());
    }

    // Test with unknown/invalid values for all boolean fields
    @Test
    void testPopulateSpecialServices_WithUnknownBooleanValues_DoesNotSetSpecialServices() {
        SpecialServicesType specialServices = new SpecialServicesType();
        specialServices.setFoodGradeEquipmentRequested("Unknown");
        specialServices.setFumigationRequested("Invalid");
        specialServices.setGarmentOnHangersRequested("Maybe");
        specialServices.setHeavyWeightTestedRequested("Yes");
        specialServices.setSweptEquipmentRequested("No");
        specialServices.setCleanEquipmentRequested("1");
        specialServices.setEquipmentSubstituted("0");
        equipmentType.setSpecialServices(specialServices);

        List<EquipmentType> equipmentList = new ArrayList<>();
        equipmentList.add(equipmentType);
        PIBREquipmentsType result = builder.getEquipment(equipmentList);

        // All unknown/invalid values should result in no special services being set
        assertNull(result.getEquipment().get(0).getSpecialServices());
    }
}
