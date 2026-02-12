package com.inttra.mercury.oceanschedules.collector.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThrottlingConfigTest {

    @Test
    void testBuilder() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        // Assert
        assertNotNull(config);
        assertEquals(10, config.getTokenCount());
        assertEquals("SECONDS", config.getTimeUnit());
        assertEquals(1, config.getInterval());
    }

    @Test
    void testBuilderWithMinutes() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(100)
                .timeUnit("MINUTES")
                .interval(5)
                .build();

        // Assert
        assertEquals(100, config.getTokenCount());
        assertEquals("MINUTES", config.getTimeUnit());
        assertEquals(5, config.getInterval());
    }

    @Test
    void testBuilderWithHours() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(1000)
                .timeUnit("HOURS")
                .interval(24)
                .build();

        // Assert
        assertEquals(1000, config.getTokenCount());
        assertEquals("HOURS", config.getTimeUnit());
        assertEquals(24, config.getInterval());
    }

    @Test
    void testSetters() {
        // Arrange
        ThrottlingConfig config = ThrottlingConfig.builder().build();

        // Act
        config.setTokenCount(50);
        config.setTimeUnit("MILLISECONDS");
        config.setInterval(100);

        // Assert
        assertEquals(50, config.getTokenCount());
        assertEquals("MILLISECONDS", config.getTimeUnit());
        assertEquals(100, config.getInterval());
    }

    @Test
    void testGetters() {
        // Arrange
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(25)
                .timeUnit("SECONDS")
                .interval(2)
                .build();

        // Act & Assert
        assertEquals(25, config.getTokenCount());
        assertEquals("SECONDS", config.getTimeUnit());
        assertEquals(2, config.getInterval());
    }

    @Test
    void testEquals() {
        // Arrange
        ThrottlingConfig config1 = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        ThrottlingConfig config2 = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        // Assert
        assertEquals(config1, config2);
    }

    @Test
    void testNotEquals() {
        // Arrange
        ThrottlingConfig config1 = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        ThrottlingConfig config2 = ThrottlingConfig.builder()
                .tokenCount(20)
                .timeUnit("MINUTES")
                .interval(2)
                .build();

        // Assert
        assertNotEquals(config1, config2);
    }

    @Test
    void testHashCode() {
        // Arrange
        ThrottlingConfig config1 = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        ThrottlingConfig config2 = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        // Assert
        assertEquals(config1.hashCode(), config2.hashCode());
    }

    @Test
    void testToString() {
        // Arrange
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        // Act
        String toString = config.toString();

        // Assert
        assertNotNull(toString);
        assertTrue(toString.contains("10"));
        assertTrue(toString.contains("SECONDS"));
        assertTrue(toString.contains("1"));
    }

    @Test
    void testDefaultValues() {
        // Arrange & Act
        ThrottlingConfig config = ThrottlingConfig.builder().build();

        // Assert
        assertEquals(0, config.getTokenCount());
        assertNull(config.getTimeUnit());
        assertEquals(0, config.getInterval());
    }

    @Test
    void testZeroTokenCount() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(0)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        // Assert
        assertEquals(0, config.getTokenCount());
    }

    @Test
    void testNegativeTokenCount() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(-1)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        // Assert
        assertEquals(-1, config.getTokenCount());
    }

    @Test
    void testLargeTokenCount() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(Integer.MAX_VALUE)
                .timeUnit("SECONDS")
                .interval(1)
                .build();

        // Assert
        assertEquals(Integer.MAX_VALUE, config.getTokenCount());
    }

    @Test
    void testNullTimeUnit() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit(null)
                .interval(1)
                .build();

        // Assert
        assertNull(config.getTimeUnit());
    }

    @Test
    void testEmptyTimeUnit() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("")
                .interval(1)
                .build();

        // Assert
        assertEquals("", config.getTimeUnit());
    }

    @Test
    void testZeroInterval() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(0)
                .build();

        // Assert
        assertEquals(0, config.getInterval());
    }

    @Test
    void testLargeInterval() {
        // Act
        ThrottlingConfig config = ThrottlingConfig.builder()
                .tokenCount(10)
                .timeUnit("SECONDS")
                .interval(Integer.MAX_VALUE)
                .build();

        // Assert
        assertEquals(Integer.MAX_VALUE, config.getInterval());
    }
}
