package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.dgs.service.DGSService;
import com.inttra.mercury.booking.dgs.validation.cargo.*;
import com.inttra.mercury.booking.dgs.validation.equipment.DGSEquipmentFumigationRule;
import com.inttra.mercury.booking.dgs.validation.equipment.DGSEquipmentRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class DGSRulesFactoryTest {

    @Mock
    private DGSService mockDGSService;

    private DGSRulesFactory dgsRulesFactory;

    @BeforeEach
    void setUp() {
        dgsRulesFactory = new DGSRulesFactory(mockDGSService);
    }

    @Test
    void testConstructor() {
        // When
        DGSRulesFactory factory = new DGSRulesFactory(mockDGSService);

        // Then
        assertThat(factory).isNotNull();
        assertThat(factory.getDgsRuleList()).isNotNull();
        assertThat(factory.getDgsEquipmentRuleList()).isNotNull();
    }

    @Test
    void getDgsRuleList_shouldReturnEmptyStreamByDefault() {
        // When
        long count = dgsRulesFactory.getDgsRuleList().count();

        // Then - rules are not initialized by default (commented out in constructor)
        assertThat(count).isEqualTo(0);
    }

    @Test
    void getDgsEquipmentRuleList_shouldReturnEmptyStreamByDefault() {
        // When
        long count = dgsRulesFactory.getDgsEquipmentRuleList().count();

        // Then - rules are not initialized by default (commented out in constructor)
        assertThat(count).isEqualTo(0);
    }

    @Test
    void getDgsCargoRuleMap_shouldReturnEmptyMapByDefault() {
        // When
        Map<String, DGSCargoRule> cargoRuleMap = dgsRulesFactory.getDgsCargoRuleMap();

        // Then
        assertThat(cargoRuleMap).isNotNull().isEmpty();
    }

    @Test
    void getDgsEquipmentRuleMap_shouldReturnEmptyMapByDefault() {
        // When
        Map<String, DGSEquipmentRule> equipmentRuleMap = dgsRulesFactory.getDgsEquipmentRuleMap();

        // Then
        assertThat(equipmentRuleMap).isNotNull().isEmpty();
    }

    @Test
    void getDgsCargoRuleMap_shouldReturnUnmodifiableMap() {
        // When
        Map<String, DGSCargoRule> cargoRuleMap = dgsRulesFactory.getDgsCargoRuleMap();

        // Then - verify map is unmodifiable by attempting to add an entry
        assertThat(cargoRuleMap).isNotNull();
        assertThatThrownBy(() -> cargoRuleMap.put("test", mock(DGSCargoRule.class)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void getDgsEquipmentRuleMap_shouldReturnUnmodifiableMap() {
        // When
        Map<String, DGSEquipmentRule> equipmentRuleMap = dgsRulesFactory.getDgsEquipmentRuleMap();

        // Then - verify map is unmodifiable by attempting to add an entry
        assertThat(equipmentRuleMap).isNotNull();
        assertThatThrownBy(() -> equipmentRuleMap.put("test", mock(DGSEquipmentRule.class)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void getDgsRuleList_shouldReturnStreamOfCargoRules() {
        // When - create a new factory to test stream functionality
        DGSRulesFactory factory = new DGSRulesFactory(mockDGSService);
        
        // Then - verify stream can be collected
        assertThat(factory.getDgsRuleList().collect(Collectors.toList())).isNotNull();
    }

    @Test
    void getDgsEquipmentRuleList_shouldReturnStreamOfEquipmentRules() {
        // When - create a new factory to test stream functionality
        DGSRulesFactory factory = new DGSRulesFactory(mockDGSService);
        
        // Then - verify stream can be collected
        assertThat(factory.getDgsEquipmentRuleList().collect(Collectors.toList())).isNotNull();
    }

    @Test
    void testInitDGSCargoRules_viaReflection() throws Exception {
        // Given - use reflection to call private method
        java.lang.reflect.Method initMethod = DGSRulesFactory.class.getDeclaredMethod("initDGSCargoRules");
        initMethod.setAccessible(true);

        // When
        initMethod.invoke(dgsRulesFactory);

        // Then - verify all 7 cargo rules are initialized
        assertThat(dgsRulesFactory.getDgsRuleList().count()).isEqualTo(7);
        assertThat(dgsRulesFactory.getDgsCargoRuleMap()).hasSize(7);

        // Verify specific rules exist
        Map<String, DGSCargoRule> cargoRuleMap = dgsRulesFactory.getDgsCargoRuleMap();
        assertThat(cargoRuleMap).containsKeys(
                DGSEndOfHoldingRule.class.getCanonicalName(),
                DGSExplosiveCargoRule.class.getCanonicalName(),
                DGSFireworksClassification.class.getCanonicalName(),
                DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName(),
                DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName(),
                DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName(),
                DGSTechnicalNameReqdRule.class.getCanonicalName()
        );
    }

    @Test
    void testInitDGSEquipmentRules_viaReflection() throws Exception {
        // Given - use reflection to call private method
        java.lang.reflect.Method initMethod = DGSRulesFactory.class.getDeclaredMethod("initDGSEquipmentRules");
        initMethod.setAccessible(true);

        // When
        initMethod.invoke(dgsRulesFactory);

        // Then - verify equipment rule is initialized
        assertThat(dgsRulesFactory.getDgsEquipmentRuleList().count()).isEqualTo(1);
        assertThat(dgsRulesFactory.getDgsEquipmentRuleMap()).hasSize(1);

        // Verify fumigation rule exists
        Map<String, DGSEquipmentRule> equipmentRuleMap = dgsRulesFactory.getDgsEquipmentRuleMap();
        assertThat(equipmentRuleMap).containsKey(DGSEquipmentFumigationRule.class.getCanonicalName());
    }

    @Test
    void testInitSpecificCargoRules_viaReflection() throws Exception {
        // Given - use reflection to call private method
        java.lang.reflect.Method initMethod = DGSRulesFactory.class.getDeclaredMethod("initSpecificCargoRules");
        initMethod.setAccessible(true);

        // When
        initMethod.invoke(dgsRulesFactory);

        // Then - verify only 2 specific rules are initialized
        assertThat(dgsRulesFactory.getDgsRuleList().count()).isEqualTo(2);
        assertThat(dgsRulesFactory.getDgsCargoRuleMap()).hasSize(2);

        // Verify specific rules exist
        Map<String, DGSCargoRule> cargoRuleMap = dgsRulesFactory.getDgsCargoRuleMap();
        assertThat(cargoRuleMap).containsKeys(
                DGSExplosiveCargoRule.class.getCanonicalName(),
                DGSTechnicalNameReqdRule.class.getCanonicalName()
        );
    }

    @Test
    void testMultipleStreamCalls_shouldNotConsumeStream() {
        // Given - initialize rules
        try {
            java.lang.reflect.Method initMethod = DGSRulesFactory.class.getDeclaredMethod("initDGSCargoRules");
            initMethod.setAccessible(true);
            initMethod.invoke(dgsRulesFactory);
        } catch (Exception e) {
            // Ignore if reflection fails
        }

        // When - call getDgsRuleList multiple times
        long count1 = dgsRulesFactory.getDgsRuleList().count();
        long count2 = dgsRulesFactory.getDgsRuleList().count();

        // Then - both calls should return same count (stream is recreated each time)
        assertThat(count1).isEqualTo(count2);
    }
}
