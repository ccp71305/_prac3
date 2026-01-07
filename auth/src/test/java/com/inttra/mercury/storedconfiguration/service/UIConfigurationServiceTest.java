package com.inttra.mercury.storedconfiguration.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.storedconfiguration.model.UIConfigurationEntry;
import com.inttra.mercury.storedconfiguration.persistence.aurora.UIConfigurationReadMapper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for UIConfigurationService with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class UIConfigurationServiceTest {

    @Mock
    private UIConfigurationReadMapper mapper;

    @Mock
    private User user;

    private UIConfigurationService uiConfigurationService;

    @Before
    public void setUp() {
        uiConfigurationService = new UIConfigurationService(mapper);
    }

    // ========== getCarrierConnectionsV2Config Tests ==========

    /**
     * Test getCarrierConnectionsV2Config returns true when config is "true".
     */
    @Test
    public void testGetCarrierConnectionsV2Config_ReturnsTrue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("carrierConnectionsV2Enabled")
                .value("true")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getCarrierConnectionsV2Config();

        // Assert
        Assert.assertTrue(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"));
    }

    /**
     * Test getCarrierConnectionsV2Config returns false when config is "false".
     */
    @Test
    public void testGetCarrierConnectionsV2Config_ReturnsFalse() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("carrierConnectionsV2Enabled")
                .value("false")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getCarrierConnectionsV2Config();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"));
    }

    /**
     * Test getCarrierConnectionsV2Config returns false when entry is null.
     */
    @Test
    public void testGetCarrierConnectionsV2Config_NullEntry() {
        // Arrange
        when(mapper.selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"))).thenReturn(null);

        // Act
        boolean result = uiConfigurationService.getCarrierConnectionsV2Config();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"));
    }

    /**
     * Test getCarrierConnectionsV2Config returns false when value is null.
     */
    @Test
    public void testGetCarrierConnectionsV2Config_NullValue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("carrierConnectionsV2Enabled")
                .value(null)
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getCarrierConnectionsV2Config();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"));
    }

    /**
     * Test getCarrierConnectionsV2Config returns false when value is empty.
     */
    @Test
    public void testGetCarrierConnectionsV2Config_EmptyValue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("carrierConnectionsV2Enabled")
                .value("")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getCarrierConnectionsV2Config();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"));
    }

    /**
     * Test getCarrierConnectionsV2Config with case insensitive value.
     */
    @Test
    public void testGetCarrierConnectionsV2Config_CaseInsensitive() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("carrierConnectionsV2Enabled")
                .value("TRUE")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getCarrierConnectionsV2Config();

        // Assert
        Assert.assertTrue(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"));
    }

    // ========== fetchAllUIConfigurations Tests ==========

    /**
     * Test fetchAllUIConfigurations returns list of configurations.
     */
    @Test
    public void testFetchAllUIConfigurations_ReturnsConfigurations() {
        // Arrange
        UIConfigurationEntry entry1 = UIConfigurationEntry.builder().name("config1").value("value1").build();
        UIConfigurationEntry entry2 = UIConfigurationEntry.builder().name("config2").value("value2").build();
        List<UIConfigurationEntry> configs = Arrays.asList(entry1, entry2);
        when(mapper.selectAll()).thenReturn(configs);

        // Act
        List<UIConfigurationEntry> result = uiConfigurationService.fetchAllUIConfigurations();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertEquals("config1", result.get(0).getName());
        Assert.assertEquals("config2", result.get(1).getName());
        verify(mapper, times(1)).selectAll();
    }

    /**
     * Test fetchAllUIConfigurations returns empty list.
     */
    @Test
    public void testFetchAllUIConfigurations_EmptyList() {
        // Arrange
        when(mapper.selectAll()).thenReturn(Collections.emptyList());

        // Act
        List<UIConfigurationEntry> result = uiConfigurationService.fetchAllUIConfigurations();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
        verify(mapper, times(1)).selectAll();
    }

    /**
     * Test fetchAllUIConfigurations returns null.
     */
    @Test
    public void testFetchAllUIConfigurations_ReturnsNull() {
        // Arrange
        when(mapper.selectAll()).thenReturn(null);

        // Act
        List<UIConfigurationEntry> result = uiConfigurationService.fetchAllUIConfigurations();

        // Assert
        Assert.assertNull(result);
        verify(mapper, times(1)).selectAll();
    }

    /**
     * Test fetchAllUIConfigurations delegates to mapper.
     */
    @Test
    public void testFetchAllUIConfigurations_DelegatesToMapper() {
        // Arrange
        List<UIConfigurationEntry> configs = Arrays.asList(
                UIConfigurationEntry.builder().name("test").value("value").build()
        );
        when(mapper.selectAll()).thenReturn(configs);

        // Act
        uiConfigurationService.fetchAllUIConfigurations();

        // Assert
        verify(mapper, times(1)).selectAll();
    }

    // ========== getPremiumVisibilityFlag Tests ==========

    /**
     * Test getPremiumVisibilityFlag returns entry from database.
     */
    @Test
    public void testGetPremiumVisibilityFlag_ReturnsEntry() {
        // Arrange
        Integer participantId = 12345;
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("premiumVisibilityEnabled")
                .value("true")
                .build();
        when(user.getNetworkParticipantId()).thenReturn(participantId);
        when(mapper.getPremiumVisibilityFlag(eq(participantId))).thenReturn(entry);

        // Act
        Optional<UIConfigurationEntry> result = uiConfigurationService.getPremiumVisibilityFlag(user);

        // Assert
        Assert.assertTrue(result.isPresent());
        Assert.assertEquals("premiumVisibilityEnabled", result.get().getName());
        Assert.assertEquals("true", result.get().getValue());
        verify(mapper, times(1)).getPremiumVisibilityFlag(eq(participantId));
    }

    /**
     * Test getPremiumVisibilityFlag returns default when entry is null.
     */
    @Test
    public void testGetPremiumVisibilityFlag_ReturnsDefault() {
        // Arrange
        Integer participantId = 12345;
        when(user.getNetworkParticipantId()).thenReturn(participantId);
        when(mapper.getPremiumVisibilityFlag(eq(participantId))).thenReturn(null);

        // Act
        Optional<UIConfigurationEntry> result = uiConfigurationService.getPremiumVisibilityFlag(user);

        // Assert
        Assert.assertTrue(result.isPresent());
        Assert.assertEquals("premiumVisibilityEnabled", result.get().getName());
        Assert.assertEquals("false", result.get().getValue());
        verify(mapper, times(1)).getPremiumVisibilityFlag(eq(participantId));
    }

    /**
     * Test getPremiumVisibilityFlag with different participant IDs.
     */
    @Test
    public void testGetPremiumVisibilityFlag_DifferentParticipantIds() {
        // Arrange
        Integer participantId1 = 111;
        Integer participantId2 = 222;
        UIConfigurationEntry entry1 = UIConfigurationEntry.builder().name("premiumVisibilityEnabled").value("true").build();
        UIConfigurationEntry entry2 = UIConfigurationEntry.builder().name("premiumVisibilityEnabled").value("false").build();
        
        when(user.getNetworkParticipantId()).thenReturn(participantId1).thenReturn(participantId2);
        when(mapper.getPremiumVisibilityFlag(eq(participantId1))).thenReturn(entry1);
        when(mapper.getPremiumVisibilityFlag(eq(participantId2))).thenReturn(entry2);

        // Act
        Optional<UIConfigurationEntry> result1 = uiConfigurationService.getPremiumVisibilityFlag(user);
        Optional<UIConfigurationEntry> result2 = uiConfigurationService.getPremiumVisibilityFlag(user);

        // Assert
        Assert.assertTrue(result1.isPresent());
        Assert.assertEquals("true", result1.get().getValue());
        Assert.assertTrue(result2.isPresent());
        Assert.assertEquals("false", result2.get().getValue());
    }

    /**
     * Test getPremiumVisibilityFlag default value is false.
     */
    @Test
    public void testGetPremiumVisibilityFlag_DefaultValueIsFalse() {
        // Arrange
        Integer participantId = 99999;
        when(user.getNetworkParticipantId()).thenReturn(participantId);
        when(mapper.getPremiumVisibilityFlag(eq(participantId))).thenReturn(null);

        // Act
        Optional<UIConfigurationEntry> result = uiConfigurationService.getPremiumVisibilityFlag(user);

        // Assert
        Assert.assertTrue(result.isPresent());
        Assert.assertEquals("false", result.get().getValue());
    }

    /**
     * Test getPremiumVisibilityFlag delegates participant ID correctly.
     */
    @Test
    public void testGetPremiumVisibilityFlag_DelegatesParticipantId() {
        // Arrange
        Integer participantId = 777;
        when(user.getNetworkParticipantId()).thenReturn(participantId);
        when(mapper.getPremiumVisibilityFlag(eq(participantId))).thenReturn(null);

        // Act
        uiConfigurationService.getPremiumVisibilityFlag(user);

        // Assert
        verify(user, times(1)).getNetworkParticipantId();
        verify(mapper, times(1)).getPremiumVisibilityFlag(eq(participantId));
    }

    // ========== getDomainSwitchFlag Tests ==========

    /**
     * Test getDomainSwitchFlag returns true when config is "true".
     */
    @Test
    public void testGetDomainSwitchFlag_ReturnsTrue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("domain_switch")
                .value("true")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("domain_switch"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getDomainSwitchFlag();

        // Assert
        Assert.assertTrue(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("domain_switch"));
    }

    /**
     * Test getDomainSwitchFlag returns false when config is "false".
     */
    @Test
    public void testGetDomainSwitchFlag_ReturnsFalse() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("domain_switch")
                .value("false")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("domain_switch"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getDomainSwitchFlag();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("domain_switch"));
    }

    /**
     * Test getDomainSwitchFlag returns false when entry is null.
     */
    @Test
    public void testGetDomainSwitchFlag_NullEntry() {
        // Arrange
        when(mapper.selectSingleConfigurationNamedEntry(eq("domain_switch"))).thenReturn(null);

        // Act
        boolean result = uiConfigurationService.getDomainSwitchFlag();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("domain_switch"));
    }

    /**
     * Test getDomainSwitchFlag returns false when value is null.
     */
    @Test
    public void testGetDomainSwitchFlag_NullValue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("domain_switch")
                .value(null)
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("domain_switch"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getDomainSwitchFlag();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("domain_switch"));
    }

    /**
     * Test getDomainSwitchFlag returns false when value is empty.
     */
    @Test
    public void testGetDomainSwitchFlag_EmptyValue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("domain_switch")
                .value("")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("domain_switch"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getDomainSwitchFlag();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("domain_switch"));
    }

    // ========== getE2ProxyEnabled Tests ==========

    /**
     * Test getE2ProxyEnabled returns true when config is "true".
     */
    @Test
    public void testGetE2ProxyEnabled_ReturnsTrue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("e2ProxyEnabled")
                .value("true")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getE2ProxyEnabled();

        // Assert
        Assert.assertTrue(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"));
    }

    /**
     * Test getE2ProxyEnabled returns false when config is "false".
     */
    @Test
    public void testGetE2ProxyEnabled_ReturnsFalse() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("e2ProxyEnabled")
                .value("false")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getE2ProxyEnabled();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"));
    }

    /**
     * Test getE2ProxyEnabled returns false when entry is null.
     */
    @Test
    public void testGetE2ProxyEnabled_NullEntry() {
        // Arrange
        when(mapper.selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"))).thenReturn(null);

        // Act
        boolean result = uiConfigurationService.getE2ProxyEnabled();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"));
    }

    /**
     * Test getE2ProxyEnabled returns false when value is null.
     */
    @Test
    public void testGetE2ProxyEnabled_NullValue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("e2ProxyEnabled")
                .value(null)
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getE2ProxyEnabled();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"));
    }

    /**
     * Test getE2ProxyEnabled returns false when value is empty.
     */
    @Test
    public void testGetE2ProxyEnabled_EmptyValue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("e2ProxyEnabled")
                .value("")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getE2ProxyEnabled();

        // Assert
        Assert.assertFalse(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"));
    }

    /**
     * Test getE2ProxyEnabled with case insensitive value.
     */
    @Test
    public void testGetE2ProxyEnabled_CaseInsensitive() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("e2ProxyEnabled")
                .value("True")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getE2ProxyEnabled();

        // Assert
        Assert.assertTrue(result);
        verify(mapper, times(1)).selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"));
    }

    // ========== Constructor Tests ==========

    /**
     * Test constructor initializes mapper.
     */
    @Test
    public void testConstructor_InitializesMapper() {
        // Act
        UIConfigurationService service = new UIConfigurationService(mapper);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with null mapper.
     */
    @Test
    public void testConstructor_NullMapper() {
        // Act
        UIConfigurationService service = new UIConfigurationService(null);

        // Assert
        Assert.assertNotNull(service);
    }

    // ========== Edge Case Tests ==========

    /**
     * Test getCarrierConnectionsV2Config with invalid boolean value.
     */
    @Test
    public void testGetCarrierConnectionsV2Config_InvalidBooleanValue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("carrierConnectionsV2Enabled")
                .value("invalid")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("carrierConnectionsV2Enabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getCarrierConnectionsV2Config();

        // Assert
        Assert.assertFalse(result);
    }

    /**
     * Test getDomainSwitchFlag with whitespace value.
     */
    @Test
    public void testGetDomainSwitchFlag_WhitespaceValue() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("domain_switch")
                .value("   ")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("domain_switch"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getDomainSwitchFlag();

        // Assert
        Assert.assertFalse(result);
    }

    /**
     * Test getE2ProxyEnabled with numeric string.
     */
    @Test
    public void testGetE2ProxyEnabled_NumericString() {
        // Arrange
        UIConfigurationEntry entry = UIConfigurationEntry.builder()
                .name("e2ProxyEnabled")
                .value("1")
                .build();
        when(mapper.selectSingleConfigurationNamedEntry(eq("e2ProxyEnabled"))).thenReturn(entry);

        // Act
        boolean result = uiConfigurationService.getE2ProxyEnabled();

        // Assert
        Assert.assertFalse(result);
    }

    /**
     * Test fetchAllUIConfigurations with large list.
     */
    @Test
    public void testFetchAllUIConfigurations_LargeList() {
        // Arrange
        List<UIConfigurationEntry> configs = Arrays.asList(
                UIConfigurationEntry.builder().name("config1").value("value1").build(),
                UIConfigurationEntry.builder().name("config2").value("value2").build(),
                UIConfigurationEntry.builder().name("config3").value("value3").build(),
                UIConfigurationEntry.builder().name("config4").value("value4").build(),
                UIConfigurationEntry.builder().name("config5").value("value5").build()
        );
        when(mapper.selectAll()).thenReturn(configs);

        // Act
        List<UIConfigurationEntry> result = uiConfigurationService.fetchAllUIConfigurations();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(5, result.size());
    }

    /**
     * Test getPremiumVisibilityFlag with zero participant ID.
     */
    @Test
    public void testGetPremiumVisibilityFlag_ZeroParticipantId() {
        // Arrange
        Integer participantId = 0;
        when(user.getNetworkParticipantId()).thenReturn(participantId);
        when(mapper.getPremiumVisibilityFlag(eq(participantId))).thenReturn(null);

        // Act
        Optional<UIConfigurationEntry> result = uiConfigurationService.getPremiumVisibilityFlag(user);

        // Assert
        Assert.assertTrue(result.isPresent());
        Assert.assertEquals("false", result.get().getValue());
        verify(mapper, times(1)).getPremiumVisibilityFlag(eq(participantId));
    }

    /**
     * Test getPremiumVisibilityFlag with negative participant ID.
     */
    @Test
    public void testGetPremiumVisibilityFlag_NegativeParticipantId() {
        // Arrange
        Integer participantId = -1;
        when(user.getNetworkParticipantId()).thenReturn(participantId);
        when(mapper.getPremiumVisibilityFlag(eq(participantId))).thenReturn(null);

        // Act
        Optional<UIConfigurationEntry> result = uiConfigurationService.getPremiumVisibilityFlag(user);

        // Assert
        Assert.assertTrue(result.isPresent());
        Assert.assertEquals("false", result.get().getValue());
    }
}
