package com.inttra.mercury.oceanschedules.portpair.generator.config;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CarrierConfig}.
 * Tests carrier configuration data model.
 */
class CarrierConfigTest {

    @Test
    void testDefaultConstructor() {
        // When: creating default config
        CarrierConfig config = new CarrierConfig();

        // Then: should be created with null values
        assertNotNull(config);
        assertNull(config.getName());
        assertNull(config.getScacs());
    }

    @Test
    void testSetAndGetName() {
        // Given: carrier config
        CarrierConfig config = new CarrierConfig();

        // When: setting name
        config.setName("Maersk Line");

        // Then: should get name
        assertEquals("Maersk Line", config.getName());
    }

    @Test
    void testSetAndGetScacs() {
        // Given: carrier config
        CarrierConfig config = new CarrierConfig();
        List<String> scacs = Arrays.asList("MAEU", "SEAU");

        // When: setting scacs
        config.setScacs(scacs);

        // Then: should get scacs
        assertEquals(scacs, config.getScacs());
        assertEquals(2, config.getScacs().size());
        assertTrue(config.getScacs().contains("MAEU"));
        assertTrue(config.getScacs().contains("SEAU"));
    }

    @Test
    void testSetAndGetScacs_SingleScac() {
        // Given: carrier config
        CarrierConfig config = new CarrierConfig();
        List<String> scacs = Collections.singletonList("MSCU");

        // When: setting single scac
        config.setScacs(scacs);

        // Then: should get scacs
        assertEquals(1, config.getScacs().size());
        assertEquals("MSCU", config.getScacs().get(0));
    }

    @Test
    void testSetAndGetScacs_EmptyList() {
        // Given: carrier config
        CarrierConfig config = new CarrierConfig();

        // When: setting empty list
        config.setScacs(Collections.emptyList());

        // Then: should get empty list
        assertNotNull(config.getScacs());
        assertTrue(config.getScacs().isEmpty());
    }

    @Test
    void testSetAndGetScacs_NullList() {
        // Given: carrier config
        CarrierConfig config = new CarrierConfig();

        // When: setting null list
        config.setScacs(null);

        // Then: should get null
        assertNull(config.getScacs());
    }

    @Test
    void testMultipleScacs() {
        // Given: carrier config with multiple scacs
        CarrierConfig config = new CarrierConfig();
        List<String> scacs = Arrays.asList("MAEU", "SEAU", "SEJJ", "MCPU");

        // When: setting multiple scacs
        config.setScacs(scacs);

        // Then: should get all scacs
        assertEquals(4, config.getScacs().size());
        assertTrue(config.getScacs().containsAll(scacs));
    }

    @Test
    void testSetName_DifferentCarriers() {
        // Given: configs for different carriers
        CarrierConfig config1 = new CarrierConfig();
        CarrierConfig config2 = new CarrierConfig();
        CarrierConfig config3 = new CarrierConfig();

        // When: setting different names
        config1.setName("Maersk");
        config2.setName("MSC");
        config3.setName("CMA CGM");

        // Then: each should have correct name
        assertEquals("Maersk", config1.getName());
        assertEquals("MSC", config2.getName());
        assertEquals("CMA CGM", config3.getName());
    }

    @Test
    void testCompleteConfiguration() {
        // Given: complete carrier config
        CarrierConfig config = new CarrierConfig();

        // When: setting all fields
        config.setName("Maersk Line");
        config.setScacs(Arrays.asList("MAEU", "SEAU"));

        // Then: should have all fields set
        assertEquals("Maersk Line", config.getName());
        assertNotNull(config.getScacs());
        assertEquals(2, config.getScacs().size());
    }

    @Test
    void testEqualsAndHashCode() {
        // Given: two identical configs
        CarrierConfig config1 = new CarrierConfig();
        config1.setName("Maersk");
        config1.setScacs(Arrays.asList("MAEU"));

        CarrierConfig config2 = new CarrierConfig();
        config2.setName("Maersk");
        config2.setScacs(Arrays.asList("MAEU"));

        // Then: should be equal (if equals/hashCode are implemented by @Data)
        assertEquals(config1, config2);
        assertEquals(config1.hashCode(), config2.hashCode());
    }

    @Test
    void testToString() {
        // Given: carrier config
        CarrierConfig config = new CarrierConfig();
        config.setName("Maersk");
        config.setScacs(Arrays.asList("MAEU"));

        // When: calling toString
        String toString = config.toString();

        // Then: should contain field values
        assertNotNull(toString);
        assertTrue(toString.contains("Maersk"));
    }
}
