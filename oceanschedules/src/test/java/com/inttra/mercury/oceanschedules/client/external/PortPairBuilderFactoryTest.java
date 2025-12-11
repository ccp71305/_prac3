package com.inttra.mercury.oceanschedules.client.external;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PortPairBuilderFactoryTest {

    private PortPairBuilderFactory factory;
    private Set<PortPairRequestBuilder> builders;

    @Mock
    private PortPairRequestBuilder builder1;

    @Mock
    private PortPairRequestBuilder builder2;

    @BeforeEach
    public void setUp() {
        builders = new HashSet<>();
    }

    @Test
    public void testFactory_WithValidBuilders() {
        when(builder1.getScacs()).thenReturn(java.util.List.of("MSCU", "CMDU"));
        when(builder2.getScacs()).thenReturn(java.util.List.of("HLCU"));

        builders.add(builder1);
        builders.add(builder2);

        factory = new PortPairBuilderFactory(builders);

        assertNotNull(factory.getBuilder("MSCU"));
        assertNotNull(factory.getBuilder("CMDU"));
        assertNotNull(factory.getBuilder("HLCU"));
        assertEquals(builder1, factory.getBuilder("MSCU"));
        assertEquals(builder1, factory.getBuilder("CMDU"));
        assertEquals(builder2, factory.getBuilder("HLCU"));
    }

    @Test
    public void testFactory_ContainsScac() {
        when(builder1.getScacs()).thenReturn(java.util.List.of("MSCU"));

        builders.add(builder1);
        factory = new PortPairBuilderFactory(builders);

        assertTrue(factory.containsScac("MSCU"));
        assertFalse(factory.containsScac("UNKNOWN"));
    }

    @Test
    public void testFactory_WithNullScacs() {
        when(builder1.getScacs()).thenReturn(null);

        builders.add(builder1);
        factory = new PortPairBuilderFactory(builders);

        assertNull(factory.getBuilder("MSCU"));
        assertFalse(factory.containsScac("MSCU"));
    }

    @Test
    public void testFactory_WithEmptySet() {
        factory = new PortPairBuilderFactory(new HashSet<>());

        assertNull(factory.getBuilder("MSCU"));
        assertFalse(factory.containsScac("MSCU"));
    }

    @Test
    public void testFactory_WithNullSet() {
        factory = new PortPairBuilderFactory(null);

        assertNull(factory.getBuilder("MSCU"));
        assertFalse(factory.containsScac("MSCU"));
    }

    @Test
    public void testGetBuilder_WithNullScac() {
        when(builder1.getScacs()).thenReturn(java.util.List.of("MSCU"));

        builders.add(builder1);
        factory = new PortPairBuilderFactory(builders);

        assertNull(factory.getBuilder(null));
    }

    @Test
    public void testContainsScac_WithNullScac() {
        when(builder1.getScacs()).thenReturn(java.util.List.of("MSCU"));

        builders.add(builder1);
        factory = new PortPairBuilderFactory(builders);

        assertFalse(factory.containsScac(null));
    }

    @Test
    public void testFactory_WithNullBuilder() {
        builders.add(null);
        builders.add(builder1);
        when(builder1.getScacs()).thenReturn(java.util.List.of("MSCU"));

        factory = new PortPairBuilderFactory(builders);

        assertNotNull(factory.getBuilder("MSCU"));
        assertEquals(builder1, factory.getBuilder("MSCU"));
    }

    @Test
    public void testFactory_CaseInsensitiveScac() {
        when(builder1.getScacs()).thenReturn(java.util.List.of("mscu"));

        builders.add(builder1);
        factory = new PortPairBuilderFactory(builders);

        assertNotNull(factory.getBuilder("MSCU"));
        assertEquals(builder1, factory.getBuilder("MSCU"));
        assertTrue(factory.containsScac("MSCU"));
    }

    @Test
    public void testFactory_WithMultipleScacsPerBuilder() {
        when(builder1.getScacs()).thenReturn(java.util.List.of("MSCU", "CMDU", "ANNU", "CHNL"));

        builders.add(builder1);
        factory = new PortPairBuilderFactory(builders);

        assertEquals(builder1, factory.getBuilder("MSCU"));
        assertEquals(builder1, factory.getBuilder("CMDU"));
        assertEquals(builder1, factory.getBuilder("ANNU"));
        assertEquals(builder1, factory.getBuilder("CHNL"));
        assertTrue(factory.containsScac("MSCU"));
        assertTrue(factory.containsScac("CMDU"));
        assertTrue(factory.containsScac("ANNU"));
        assertTrue(factory.containsScac("CHNL"));
    }
}
