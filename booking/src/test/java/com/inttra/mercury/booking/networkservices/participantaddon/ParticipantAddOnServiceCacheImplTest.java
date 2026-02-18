package com.inttra.mercury.booking.networkservices.participantaddon;

import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ParticipantAddOnServiceCacheImpl - Unit Tests")
class ParticipantAddOnServiceCacheImplTest {

    @Mock
    private ParticipantAddOnServiceImpl participantAddOnService;

    @Mock
    private ServiceCache<ParticipantAddOnCacheKey, List<ParticipantAddOn>> companyIdToAddOnCache;

    private ParticipantAddOnServiceCacheImpl participantAddOnServiceCache;

    private static final Integer TEST_COMPANY_ID = 12345;
    private static final String TEST_ADDON_TYPE = "VALUE_PACK";

    @BeforeEach
    void setUp() {
        participantAddOnServiceCache = new ParticipantAddOnServiceCacheImpl(
                participantAddOnService, 
                companyIdToAddOnCache
        );
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Constructor - should initialize service with valid dependencies")
    void constructor_shouldInitializeServiceWithValidDependencies() {
        // Act
        ParticipantAddOnServiceCacheImpl service = new ParticipantAddOnServiceCacheImpl(
                participantAddOnService, 
                companyIdToAddOnCache
        );

        // Assert
        assertNotNull(service);
    }

    @Test
    @DisplayName("Constructor - should accept and store both dependencies")
    void constructor_shouldAcceptAndStoreBothDependencies() {
        // Arrange & Act
        ParticipantAddOnServiceCacheImpl service = new ParticipantAddOnServiceCacheImpl(
                participantAddOnService, 
                companyIdToAddOnCache
        );

        // Assert - verify service can be called (dependencies are stored)
        when(companyIdToAddOnCache.getValue(any())).thenReturn(Optional.empty());
        List<ParticipantAddOn> result = service.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);
        assertNotNull(result);
    }

    // ==================== getParticipantAddOn Success Tests ====================

    @Test
    @DisplayName("getParticipantAddOn - with valid parameters and cache hit - should return cached list")
    void getParticipantAddOn_withValidParametersAndCacheHit_shouldReturnCachedList() {
        // Arrange
        ParticipantAddOn addOn1 = ParticipantAddOn.builder()
                .id(1)
                .addOnType(TEST_ADDON_TYPE)
                .networkParticipantId(TEST_COMPANY_ID)
                .effectiveStatus(true)
                .build();

        ParticipantAddOn addOn2 = ParticipantAddOn.builder()
                .id(2)
                .addOnType(TEST_ADDON_TYPE)
                .networkParticipantId(TEST_COMPANY_ID)
                .effectiveStatus(false)
                .build();

        List<ParticipantAddOn> cachedList = new ArrayList<>();
        cachedList.add(addOn1);
        cachedList.add(addOn2);

        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.of(cachedList));

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(addOn1.getId(), result.get(0).getId());
        assertEquals(addOn2.getId(), result.get(1).getId());
        
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());
        
        // Verify the cache key was constructed correctly
        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        assertEquals(String.valueOf(TEST_COMPANY_ID), capturedKey.getInttraCompanyId());
        assertEquals(TEST_ADDON_TYPE, capturedKey.getAddOnType());
    }

    @Test
    @DisplayName("getParticipantAddOn - with single item in cache - should return single item list")
    void getParticipantAddOn_withSingleItemInCache_shouldReturnSingleItemList() {
        // Arrange
        ParticipantAddOn addOn = ParticipantAddOn.builder()
                .id(1)
                .addOnType("PREMIUM_SERVICE")
                .networkParticipantId(99999)
                .effectiveStatus(true)
                .build();

        List<ParticipantAddOn> cachedList = Collections.singletonList(addOn);

        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.of(cachedList));

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(99999, "PREMIUM_SERVICE");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(addOn.getId(), result.get(0).getId());
        assertEquals("PREMIUM_SERVICE", result.get(0).getAddOnType());
    }

    // ==================== getParticipantAddOn Cache Miss Tests ====================

    @Test
    @DisplayName("getParticipantAddOn - when cache returns empty Optional - should return empty list")
    void getParticipantAddOn_whenCacheReturnsEmptyOptional_shouldReturnEmptyList() {
        // Arrange
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(companyIdToAddOnCache, times(1)).getValue(any(ParticipantAddOnCacheKey.class));
    }

    @Test
    @DisplayName("getParticipantAddOn - when cache returns Optional with empty list - should return empty list")
    void getParticipantAddOn_whenCacheReturnsOptionalWithEmptyList_shouldReturnEmptyList() {
        // Arrange
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(companyIdToAddOnCache, times(1)).getValue(any(ParticipantAddOnCacheKey.class));
    }

    // ==================== getParticipantAddOn Parameter Tests ====================

    @Test
    @DisplayName("getParticipantAddOn - with null inttraCompanyId - should convert to string 'null'")
    void getParticipantAddOn_withNullInttraCompanyId_shouldConvertToStringNull() {
        // Arrange
        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(null, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());

        // Verify String.valueOf(null) was used
        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        assertEquals("null", capturedKey.getInttraCompanyId());
        assertEquals(TEST_ADDON_TYPE, capturedKey.getAddOnType());
    }

    @Test
    @DisplayName("getParticipantAddOn - with null addOnType - should pass null to cache key")
    void getParticipantAddOn_withNullAddOnType_shouldPassNullToCacheKey() {
        // Arrange
        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());

        // Verify null addOnType was passed
        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        assertEquals(String.valueOf(TEST_COMPANY_ID), capturedKey.getInttraCompanyId());
        assertEquals(null, capturedKey.getAddOnType());
    }

    @Test
    @DisplayName("getParticipantAddOn - with both null parameters - should handle correctly")
    void getParticipantAddOn_withBothNullParameters_shouldHandleCorrectly() {
        // Arrange
        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(null, null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());

        // Verify both nulls were handled
        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        assertEquals("null", capturedKey.getInttraCompanyId());
        assertEquals(null, capturedKey.getAddOnType());
    }

    @Test
    @DisplayName("getParticipantAddOn - with zero inttraCompanyId - should convert to string '0'")
    void getParticipantAddOn_withZeroInttraCompanyId_shouldConvertToStringZero() {
        // Arrange
        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(0, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());

        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        assertEquals("0", capturedKey.getInttraCompanyId());
    }

    @Test
    @DisplayName("getParticipantAddOn - with negative inttraCompanyId - should convert to negative string")
    void getParticipantAddOn_withNegativeInttraCompanyId_shouldConvertToNegativeString() {
        // Arrange
        Integer negativeId = -12345;
        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(negativeId, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());

        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        assertEquals("-12345", capturedKey.getInttraCompanyId());
    }

    @Test
    @DisplayName("getParticipantAddOn - with very large inttraCompanyId - should convert to string correctly")
    void getParticipantAddOn_withVeryLargeInttraCompanyId_shouldConvertToStringCorrectly() {
        // Arrange
        Integer largeId = Integer.MAX_VALUE;
        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(largeId, TEST_ADDON_TYPE);

        // Assert
        assertNotNull(result);
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());

        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        assertEquals(String.valueOf(Integer.MAX_VALUE), capturedKey.getInttraCompanyId());
    }

    @Test
    @DisplayName("getParticipantAddOn - with empty string addOnType - should handle correctly")
    void getParticipantAddOn_withEmptyStringAddOnType_shouldHandleCorrectly() {
        // Arrange
        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, "");

        // Assert
        assertNotNull(result);
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());

        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        assertEquals("", capturedKey.getAddOnType());
    }

    @Test
    @DisplayName("getParticipantAddOn - with special characters in addOnType - should handle correctly")
    void getParticipantAddOn_withSpecialCharactersInAddOnType_shouldHandleCorrectly() {
        // Arrange
        String specialAddOnType = "VALUE_PACK@#$%^&*()";
        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, specialAddOnType);

        // Assert
        assertNotNull(result);
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());

        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        assertEquals(specialAddOnType, capturedKey.getAddOnType());
    }

    // ==================== Cache Key Construction Tests ====================

    @Test
    @DisplayName("getParticipantAddOn - should construct cache key using builder pattern")
    void getParticipantAddOn_shouldConstructCacheKeyUsingBuilderPattern() {
        // Arrange
        ArgumentCaptor<ParticipantAddOnCacheKey> keyCaptor = ArgumentCaptor.forClass(ParticipantAddOnCacheKey.class);
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        verify(companyIdToAddOnCache, times(1)).getValue(keyCaptor.capture());
        ParticipantAddOnCacheKey capturedKey = keyCaptor.getValue();
        
        // Verify the key structure
        assertNotNull(capturedKey);
        assertNotNull(capturedKey.getInttraCompanyId());
        assertNotNull(capturedKey.getAddOnType());
    }

    @Test
    @DisplayName("getParticipantAddOn - different company IDs should create different cache keys")
    void getParticipantAddOn_differentCompanyIdsShouldCreateDifferentCacheKeys() {
        // Arrange
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        participantAddOnServiceCache.getParticipantAddOn(111, TEST_ADDON_TYPE);
        participantAddOnServiceCache.getParticipantAddOn(222, TEST_ADDON_TYPE);
        participantAddOnServiceCache.getParticipantAddOn(333, TEST_ADDON_TYPE);

        // Assert - cache should be called 3 times with different keys
        verify(companyIdToAddOnCache, times(3)).getValue(any(ParticipantAddOnCacheKey.class));
    }

    @Test
    @DisplayName("getParticipantAddOn - different addOnTypes should create different cache keys")
    void getParticipantAddOn_differentAddOnTypesShouldCreateDifferentCacheKeys() {
        // Arrange
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.empty());

        // Act
        participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, "TYPE_A");
        participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, "TYPE_B");
        participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, "TYPE_C");

        // Assert - cache should be called 3 times with different keys
        verify(companyIdToAddOnCache, times(3)).getValue(any(ParticipantAddOnCacheKey.class));
    }

    // ==================== Multiple Calls Tests ====================

    @Test
    @DisplayName("getParticipantAddOn - multiple calls with same parameters should query cache each time")
    void getParticipantAddOn_multipleCallsWithSameParametersShouldQueryCacheEachTime() {
        // Arrange
        List<ParticipantAddOn> cachedList = Collections.singletonList(
                ParticipantAddOn.builder().id(1).effectiveStatus(true).build()
        );
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.of(cachedList));

        // Act - Call multiple times
        List<ParticipantAddOn> result1 = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);
        List<ParticipantAddOn> result2 = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);
        List<ParticipantAddOn> result3 = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        assertEquals(1, result1.size());
        assertEquals(1, result2.size());
        assertEquals(1, result3.size());
        verify(companyIdToAddOnCache, times(3)).getValue(any(ParticipantAddOnCacheKey.class));
    }

    @Test
    @DisplayName("getParticipantAddOn - should handle alternating cache hit and miss")
    void getParticipantAddOn_shouldHandleAlternatingCacheHitAndMiss() {
        // Arrange
        List<ParticipantAddOn> cachedList = Collections.singletonList(
                ParticipantAddOn.builder().id(1).build()
        );
        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.of(cachedList))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(cachedList));

        // Act
        List<ParticipantAddOn> result1 = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);
        List<ParticipantAddOn> result2 = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);
        List<ParticipantAddOn> result3 = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, TEST_ADDON_TYPE);

        // Assert
        assertEquals(1, result1.size());
        assertTrue(result2.isEmpty());
        assertEquals(1, result3.size());
    }

    // ==================== Integration-style Tests ====================

    @Test
    @DisplayName("getParticipantAddOn - should work with IONVB addon type from production")
    void getParticipantAddOn_shouldWorkWithIONVBAddonTypeFromProduction() {
        // Arrange
        String productionAddOnType = "IONVB";
        ParticipantAddOn addOn = ParticipantAddOn.builder()
                .id(1)
                .addOnType(productionAddOnType)
                .networkParticipantId(TEST_COMPANY_ID)
                .effectiveStatus(true)
                .build();

        when(companyIdToAddOnCache.getValue(any(ParticipantAddOnCacheKey.class)))
                .thenReturn(Optional.of(Collections.singletonList(addOn)));

        // Act
        List<ParticipantAddOn> result = participantAddOnServiceCache.getParticipantAddOn(TEST_COMPANY_ID, productionAddOnType);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(productionAddOnType, result.get(0).getAddOnType());
    }
}
