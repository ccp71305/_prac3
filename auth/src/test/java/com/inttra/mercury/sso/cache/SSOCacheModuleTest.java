package com.inttra.mercury.sso.cache;

import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.common.model.IdReferrer;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.persistence.UrlDetailDao;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.sso.oauth.persistence.OAuthMetadataDao;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import com.inttra.mercury.sso.saml.services.metadata.MetadataService;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import io.dropwizard.core.setup.Environment;
import com.codahale.metrics.MetricRegistry;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class SSOCacheModuleTest {

    private SSOCacheModule ssoCacheModule;

    @Mock
    private UrlDetailDao urlDetailDao;

    @Mock
    private OAuthMetadataDao oAuthMetadataDao;

    @Mock
    private MetadataService metadataService;

    @Mock
    private OAuthMetadataService oAuthMetadataService;

    @Mock
    private Environment environment;

    @Mock
    private MetricRegistry metricRegistry;

    @Before
    public void setUp() {
        when(environment.metrics()).thenReturn(metricRegistry);
        ssoCacheModule = new SSOCacheModule(environment);
    }

    @Test
    public void testConfigure() {
        // configure() is empty, just test it doesn't throw exception
        ssoCacheModule.configure();
    }

    @Test
    public void testProvideUrlMappingDetail_ReturnsNonNullCache() {
        ServiceCache<String, List<UrlDetail>> cache = ssoCacheModule.provideUrlMappingDetail(urlDetailDao);
        
        assertNotNull(cache);
        verify(environment, times(1)).metrics();
        verify(metricRegistry, times(1)).registerAll(any());
    }

    @Test
    public void testProvideUrlMappingDetail_CacheLoadsFromDao() throws Exception {
        List<UrlDetail> mockDetails = Arrays.asList(
            UrlDetail.builder().id(1).component("Dashboard").build(),
            UrlDetail.builder().id(2).component("Booking").build()
        );
        when(urlDetailDao.getAllUrlMappingDetails()).thenReturn(mockDetails);

        ServiceCache<String, List<UrlDetail>> cache = ssoCacheModule.provideUrlMappingDetail(urlDetailDao);
        
        // Access the cache to trigger loader
        List<UrlDetail> result = cache.getValue("testKey").orElse(null);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(urlDetailDao, times(1)).getAllUrlMappingDetails();
    }

    @Test
    public void testProvideUrlMappingDetail_CacheLoadsEmptyList() throws Exception {
        when(urlDetailDao.getAllUrlMappingDetails()).thenReturn(Collections.emptyList());

        ServiceCache<String, List<UrlDetail>> cache = ssoCacheModule.provideUrlMappingDetail(urlDetailDao);
        
        List<UrlDetail> result = cache.getValue("testKey").orElse(null);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(urlDetailDao, times(1)).getAllUrlMappingDetails();
    }

    @Test
    public void testProvideReferrerHostCacheOAUTH_ReturnsNonNullCache() {
        ServiceCache<String, Set<IdReferrer>> cache = ssoCacheModule.provideReferrerHostCacheOAUTH(oAuthMetadataDao);
        
        assertNotNull(cache);
        verify(environment, times(1)).metrics();
        verify(metricRegistry, times(1)).registerAll(any());
    }

    @Test
    public void testProvideReferrerHostCacheOAUTH_CacheLoadsFromDao() throws Exception {
        OAuthMetadata metadata1 = new OAuthMetadata();
        metadata1.setId("id1");
        metadata1.setMetadataType(OAuthMetadataType.PROVIDER.name());
        metadata1.setActiveFlag(true);
        metadata1.setReferrerHostList(Arrays.asList("example.com", "test.com"));
        
        OAuthMetadata metadata2 = new OAuthMetadata();
        metadata2.setId("id2");
        metadata2.setMetadataType(OAuthMetadataType.PROVIDER.name());
        metadata2.setActiveFlag(true);
        metadata2.setReferrerHostList(Collections.singletonList("demo.com"));
        
        when(oAuthMetadataDao.findAll()).thenReturn(Arrays.asList(metadata1, metadata2));

        ServiceCache<String, Set<IdReferrer>> cache = ssoCacheModule.provideReferrerHostCacheOAUTH(oAuthMetadataDao);
        
        Set<IdReferrer> result = cache.getValue("testKey").orElse(null);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(oAuthMetadataDao, times(1)).findAll();
    }

    @Test
    public void testProvideReferrerHostCacheOAUTH_FiltersInactiveReferrers() throws Exception {
        OAuthMetadata activeMetadata = new OAuthMetadata();
        activeMetadata.setId("active-id");
        activeMetadata.setMetadataType(OAuthMetadataType.PROVIDER.name());
        activeMetadata.setActiveFlag(true);
        activeMetadata.setReferrerHostList(Collections.singletonList("active.com"));
        
        OAuthMetadata inactiveMetadata = new OAuthMetadata();
        inactiveMetadata.setId("inactive-id");
        inactiveMetadata.setMetadataType(OAuthMetadataType.PROVIDER.name());
        inactiveMetadata.setActiveFlag(false);
        inactiveMetadata.setReferrerHostList(Collections.singletonList("inactive.com"));
        
        when(oAuthMetadataDao.findAll()).thenReturn(Arrays.asList(activeMetadata, inactiveMetadata));

        ServiceCache<String, Set<IdReferrer>> cache = ssoCacheModule.provideReferrerHostCacheOAUTH(oAuthMetadataDao);
        
        Set<IdReferrer> result = cache.getValue("testKey").orElse(null);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(r -> r.getId().equals("active-id")));
        assertFalse(result.stream().anyMatch(r -> r.getId().equals("inactive-id")));
    }

    @Test
    public void testProvideReferrerHostCacheOAUTH_FiltersNonProviderType() throws Exception {
        OAuthMetadata providerMetadata = new OAuthMetadata();
        providerMetadata.setId("provider-id");
        providerMetadata.setMetadataType(OAuthMetadataType.PROVIDER.name());
        providerMetadata.setActiveFlag(true);
        providerMetadata.setReferrerHostList(Collections.singletonList("provider.com"));
        
        OAuthMetadata clientMetadata = new OAuthMetadata();
        clientMetadata.setId("client-id");
        clientMetadata.setMetadataType(OAuthMetadataType.CLIENT.name());
        clientMetadata.setActiveFlag(true);
        clientMetadata.setReferrerHostList(Collections.singletonList("client.com"));
        
        when(oAuthMetadataDao.findAll()).thenReturn(Arrays.asList(providerMetadata, clientMetadata));

        ServiceCache<String, Set<IdReferrer>> cache = ssoCacheModule.provideReferrerHostCacheOAUTH(oAuthMetadataDao);
        
        Set<IdReferrer> result = cache.getValue("testKey").orElse(null);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(r -> r.getId().equals("provider-id")));
        assertFalse(result.stream().anyMatch(r -> r.getId().equals("client-id")));
    }

    @Test
    public void testProvideReferrerHostCacheOAUTH_ReturnsEmptySetWhenNoMatchingReferrers() throws Exception {
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("id1");
        metadata.setMetadataType(OAuthMetadataType.CLIENT.name());
        metadata.setActiveFlag(false);
        metadata.setReferrerHostList(Collections.singletonList("example.com"));
        
        when(oAuthMetadataDao.findAll()).thenReturn(Collections.singletonList(metadata));

        ServiceCache<String, Set<IdReferrer>> cache = ssoCacheModule.provideReferrerHostCacheOAUTH(oAuthMetadataDao);
        
        Set<IdReferrer> result = cache.getValue("testKey").orElse(null);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testProvideEntityAuthProviderNamesMapping_ReturnsNonNullCache() {
        ServiceCache<String, String> cache = ssoCacheModule.provideEntityAuthProviderNamesMapping(
            metadataService, oAuthMetadataService);
        
        assertNotNull(cache);
        verify(environment, times(1)).metrics();
        verify(metricRegistry, times(1)).registerAll(any());
    }

    @Test
    public void testProvideEntityAuthProviderNamesMapping_LoadsFromSamlFirst() throws Exception {
        String entityId = "test-entity-id";
        SAMLMetadata samlMetadata = new SAMLMetadata();
        samlMetadata.setIdpProviderName("SAML_PROVIDER");
        when(metadataService.get(entityId)).thenReturn(samlMetadata);

        ServiceCache<String, String> cache = ssoCacheModule.provideEntityAuthProviderNamesMapping(
            metadataService, oAuthMetadataService);
        
        String result = cache.getValue(entityId).orElse(null);
        
        assertNotNull(result);
        assertEquals("SAML_PROVIDER", result);
        verify(metadataService, times(1)).get(entityId);
        verify(oAuthMetadataService, never()).get(anyString(), anyString());
    }

    @Test
    public void testProvideEntityAuthProviderNamesMapping_FallsBackToOAuth() throws Exception {
        String entityId = "test-entity-id";
        OAuthMetadata oAuthMetadata = new OAuthMetadata();
        oAuthMetadata.setAuthenticationProviderName("OAUTH_PROVIDER");
        
        when(metadataService.get(entityId)).thenReturn(null);
        when(oAuthMetadataService.get(entityId, OAuthMetadataType.PROVIDER.name())).thenReturn(oAuthMetadata);

        ServiceCache<String, String> cache = ssoCacheModule.provideEntityAuthProviderNamesMapping(
            metadataService, oAuthMetadataService);
        
        String result = cache.getValue(entityId).orElse(null);
        
        assertNotNull(result);
        assertEquals("OAUTH_PROVIDER", result);
        verify(metadataService, times(1)).get(entityId);
        verify(oAuthMetadataService, times(1)).get(entityId, OAuthMetadataType.PROVIDER.name());
    }

    @Test
    public void testProvideEntityAuthProviderNamesMapping_ReturnsEmptyWhenBothReturnNull() throws Exception {
        String entityId = "test-entity-id";
        when(metadataService.get(entityId)).thenReturn(null);
        when(oAuthMetadataService.get(entityId, OAuthMetadataType.PROVIDER.name())).thenReturn(null);

        ServiceCache<String, String> cache = ssoCacheModule.provideEntityAuthProviderNamesMapping(
            metadataService, oAuthMetadataService);
        
        String result = cache.getValue(entityId).orElse(null);
        
        assertNull(result);
        verify(metadataService, times(1)).get(entityId);
        verify(oAuthMetadataService, times(1)).get(entityId, OAuthMetadataType.PROVIDER.name());
    }

    @Test
    public void testProvideEntityAuthProviderNamesMapping_HandlesEmptyEntityId() throws Exception {
        String entityId = "";
        when(metadataService.get(entityId)).thenReturn(null);
        when(oAuthMetadataService.get(entityId, OAuthMetadataType.PROVIDER.name())).thenReturn(null);

        ServiceCache<String, String> cache = ssoCacheModule.provideEntityAuthProviderNamesMapping(
            metadataService, oAuthMetadataService);
        
        String result = cache.getValue(entityId).orElse(null);
        
        assertNull(result);
    }

    @Test
    public void testProvideEntityAuthProviderNamesMapping_PrefersSamlOverOAuth() throws Exception {
        String entityId = "test-entity-id";
        SAMLMetadata samlMetadata = new SAMLMetadata();
        samlMetadata.setIdpProviderName("SAML_PROVIDER");
        
        when(metadataService.get(entityId)).thenReturn(samlMetadata);

        ServiceCache<String, String> cache = ssoCacheModule.provideEntityAuthProviderNamesMapping(
            metadataService, oAuthMetadataService);
        
        String result = cache.getValue(entityId).orElse(null);
        
        assertEquals("SAML_PROVIDER", result);
        verify(metadataService, times(1)).get(entityId);
        verify(oAuthMetadataService, never()).get(anyString(), anyString());
    }
}
