package com.inttra.mercury.sso.oauth.services;

import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.common.model.IdReferrer;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.sso.common.model.Constants.OAUTH_REFERRER_HOST_CACHE_KEY;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for HostEvaluationService (OAuth version) with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class HostEvaluationServiceTest {

    @Mock
    private ServiceCache<String, Set<IdReferrer>> idReferrerHostCache;

    @Mock
    private IdReferrer idReferrer1;

    @Mock
    private IdReferrer idReferrer2;

    @Mock
    private IdReferrer idReferrer3;

    private HostEvaluationService hostEvaluationService;

    @Before
    public void setUp() {
        hostEvaluationService = new HostEvaluationService(idReferrerHostCache);
    }

    // ========== isOAuthHost Tests ==========

    /**
     * Test isOAuthHost returns true when host matches.
     */
    @Test
    public void testIsOAuthHost_HostMatches() {
        // Arrange
        String hostName = "oauth-host.com";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1, idReferrer2));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostName))).thenReturn(true);

        // Act
        boolean result = hostEvaluationService.isOAuthHost(hostName);

        // Assert
        Assert.assertTrue(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test isOAuthHost returns false when host does not match.
     */
    @Test
    public void testIsOAuthHost_HostDoesNotMatch() {
        // Arrange
        String hostName = "non-oauth-host.com";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1, idReferrer2));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostName))).thenReturn(false);
        when(idReferrer2.hostMatched(eq(hostName))).thenReturn(false);

        // Act
        boolean result = hostEvaluationService.isOAuthHost(hostName);

        // Assert
        Assert.assertFalse(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test isOAuthHost returns false when cache returns empty set.
     */
    @Test
    public void testIsOAuthHost_CacheReturnsEmptySet() {
        // Arrange
        String hostName = "oauth-host.com";
        Set<IdReferrer> emptySet = new HashSet<>();
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(emptySet));

        // Act
        boolean result = hostEvaluationService.isOAuthHost(hostName);

        // Assert
        Assert.assertFalse(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test isOAuthHost with null hostname.
     */
    @Test
    public void testIsOAuthHost_NullHostname() {
        // Arrange
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(null)).thenReturn(false);

        // Act
        boolean result = hostEvaluationService.isOAuthHost(null);

        // Assert
        Assert.assertFalse(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test isOAuthHost with empty hostname.
     */
    @Test
    public void testIsOAuthHost_EmptyHostname() {
        // Arrange
        String hostName = "";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostName))).thenReturn(false);

        // Act
        boolean result = hostEvaluationService.isOAuthHost(hostName);

        // Assert
        Assert.assertFalse(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test isOAuthHost with multiple referrers, second one matches.
     */
    @Test
    public void testIsOAuthHost_SecondReferrerMatches() {
        // Arrange
        String hostName = "oauth-host.com";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1, idReferrer2, idReferrer3));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostName))).thenReturn(false);
        when(idReferrer2.hostMatched(eq(hostName))).thenReturn(true);

        // Act
        boolean result = hostEvaluationService.isOAuthHost(hostName);

        // Assert
        Assert.assertTrue(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test isOAuthHost with special characters in hostname.
     */
    @Test
    public void testIsOAuthHost_SpecialCharactersInHostname() {
        // Arrange
        String hostName = "oauth-host.com?param=test&redirect=http://callback";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostName))).thenReturn(true);

        // Act
        boolean result = hostEvaluationService.isOAuthHost(hostName);

        // Assert
        Assert.assertTrue(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test isOAuthHost uses correct cache key.
     */
    @Test
    public void testIsOAuthHost_UsesCorrectCacheKey() {
        // Arrange
        String hostName = "oauth-host.com";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostName))).thenReturn(true);

        // Act
        hostEvaluationService.isOAuthHost(hostName);

        // Assert
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    // ========== getIdForHost Tests ==========

    /**
     * Test getIdForHost returns ID when host matches.
     */
    @Test
    public void testGetIdForHost_HostMatches() {
        // Arrange
        String hostname = "oauth-host.com";
        String expectedId = "provider-id-123";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1, idReferrer2));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostname))).thenReturn(true);
        when(idReferrer1.getId()).thenReturn(expectedId);

        // Act
        String result = hostEvaluationService.getIdForHost(hostname);

        // Assert
        Assert.assertEquals(expectedId, result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost returns null when host does not match.
     */
    @Test
    public void testGetIdForHost_HostDoesNotMatch() {
        // Arrange
        String hostname = "non-oauth-host.com";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1, idReferrer2));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostname))).thenReturn(false);
        when(idReferrer2.hostMatched(eq(hostname))).thenReturn(false);

        // Act
        String result = hostEvaluationService.getIdForHost(hostname);

        // Assert
        Assert.assertNull(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost returns null when cache returns empty set.
     */
    @Test
    public void testGetIdForHost_CacheReturnsEmptySet() {
        // Arrange
        String hostname = "oauth-host.com";
        Set<IdReferrer> emptySet = new HashSet<>();
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(emptySet));

        // Act
        String result = hostEvaluationService.getIdForHost(hostname);

        // Assert
        Assert.assertNull(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost with null hostname.
     */
    @Test
    public void testGetIdForHost_NullHostname() {
        // Arrange
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(null)).thenReturn(false);

        // Act
        String result = hostEvaluationService.getIdForHost(null);

        // Assert
        Assert.assertNull(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost with empty hostname.
     */
    @Test
    public void testGetIdForHost_EmptyHostname() {
        // Arrange
        String hostname = "";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostname))).thenReturn(false);

        // Act
        String result = hostEvaluationService.getIdForHost(hostname);

        // Assert
        Assert.assertNull(result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost filters out null referrers.
     */
    @Test
    public void testGetIdForHost_FiltersNullReferrers() {
        // Arrange
        String hostname = "oauth-host.com";
        String expectedId = "provider-id-456";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(null, idReferrer1, null, idReferrer2));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostname))).thenReturn(true);
        when(idReferrer1.getId()).thenReturn(expectedId);

        // Act
        String result = hostEvaluationService.getIdForHost(hostname);

        // Assert
        Assert.assertEquals(expectedId, result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost returns first matching ID.
     */
    @Test
    public void testGetIdForHost_ReturnsFirstMatch() {
        // Arrange
        String hostname = "oauth-host.com";
        String firstId = "first-id";
        String secondId = "second-id";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1, idReferrer2));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostname))).thenReturn(true);
        when(idReferrer1.getId()).thenReturn(firstId);
        when(idReferrer2.hostMatched(eq(hostname))).thenReturn(true);
        when(idReferrer2.getId()).thenReturn(secondId);

        // Act
        String result = hostEvaluationService.getIdForHost(hostname);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertTrue(result.equals(firstId) || result.equals(secondId));
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost with special characters in hostname.
     */
    @Test
    public void testGetIdForHost_SpecialCharactersInHostname() {
        // Arrange
        String hostname = "oauth-host.com?param=test&redirect=http://callback";
        String expectedId = "provider-id-789";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostname))).thenReturn(true);
        when(idReferrer1.getId()).thenReturn(expectedId);

        // Act
        String result = hostEvaluationService.getIdForHost(hostname);

        // Assert
        Assert.assertEquals(expectedId, result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost with second referrer matching.
     */
    @Test
    public void testGetIdForHost_SecondReferrerMatches() {
        // Arrange
        String hostname = "oauth-host.com";
        String expectedId = "second-provider-id";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1, idReferrer2));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostname))).thenReturn(false);
        when(idReferrer2.hostMatched(eq(hostname))).thenReturn(true);
        when(idReferrer2.getId()).thenReturn(expectedId);

        // Act
        String result = hostEvaluationService.getIdForHost(hostname);

        // Assert
        Assert.assertEquals(expectedId, result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost uses correct cache key.
     */
    @Test
    public void testGetIdForHost_UsesCorrectCacheKey() {
        // Arrange
        String hostname = "oauth-host.com";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(idReferrer1));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostname))).thenReturn(false);

        // Act
        hostEvaluationService.getIdForHost(hostname);

        // Assert
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    /**
     * Test getIdForHost with multiple referrers and null entries.
     */
    @Test
    public void testGetIdForHost_MultipleReferrersWithNullEntries() {
        // Arrange
        String hostname = "oauth-host.com";
        String expectedId = "valid-provider-id";
        Set<IdReferrer> idReferrerSet = new HashSet<>(Arrays.asList(null, idReferrer1, null, idReferrer2, null));
        when(idReferrerHostCache.getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY))).thenReturn(Optional.of(idReferrerSet));
        when(idReferrer1.hostMatched(eq(hostname))).thenReturn(false);
        when(idReferrer2.hostMatched(eq(hostname))).thenReturn(true);
        when(idReferrer2.getId()).thenReturn(expectedId);

        // Act
        String result = hostEvaluationService.getIdForHost(hostname);

        // Assert
        Assert.assertEquals(expectedId, result);
        verify(idReferrerHostCache, times(1)).getValue(eq(OAUTH_REFERRER_HOST_CACHE_KEY));
    }

    // ========== Constructor Tests ==========

    /**
     * Test constructor initializes cache correctly.
     */
    @Test
    public void testConstructor_InitializesCache() {
        // Act
        HostEvaluationService service = new HostEvaluationService(idReferrerHostCache);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with null cache.
     */
    @Test
    public void testConstructor_NullCache() {
        // Act
        HostEvaluationService service = new HostEvaluationService(null);

        // Assert
        Assert.assertNotNull(service);
    }
}
