package com.inttra.mercury.sso.saml.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.saml.model.EntityDescriptorType;
import com.inttra.mercury.sso.saml.model.ProviderUpdateRequest;
import com.inttra.mercury.sso.saml.model.ReferrerRequest;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import com.inttra.mercury.sso.saml.services.metadata.MetadataService;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MetadataResourceUnitTest {

    @Mock
    private MetadataService metadataService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private MetadataResource metadataResource;

    private InttraPrincipal testPrincipal;
    private SAMLMetadata testMetadata;

    @Before
    public void setUp() {
        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("1");
        testPrincipal.setCompanyId(100);

        testMetadata = SAMLMetadata.builder()
                .entityId("test-entity-id")
                .entityDescriptor("<EntityDescriptor>test</EntityDescriptor>")
                .activeFlag(true)
                .build();
    }

    // ==================== createOrUpdateIDPMetadata Tests ====================

    @Test
    public void createOrUpdateIDPMetadata_withValidIdpMetadata_shouldCreateOrUpdate() {
        // Given
        String metadataXml = "<EntityDescriptor>IDP metadata</EntityDescriptor>";
        EntityDescriptorType descriptorType = EntityDescriptorType.IDP;
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.createOrUpdate(testPrincipal, metadataXml, descriptorType)).thenReturn(testMetadata);

        // When
        SAMLMetadata result = metadataResource.createOrUpdateIDPMetadata(securityContext, metadataXml, descriptorType);

        // Then
        assertNotNull(result);
        assertEquals(testMetadata.getEntityId(), result.getEntityId());
        verify(securityContext, times(1)).getUserPrincipal();
        verify(metadataService, times(1)).createOrUpdate(testPrincipal, metadataXml, descriptorType);
    }

    @Test
    public void createOrUpdateIDPMetadata_withValidSpMetadata_shouldCreateOrUpdate() {
        // Given
        String metadataXml = "<EntityDescriptor>SP metadata</EntityDescriptor>";
        EntityDescriptorType descriptorType = EntityDescriptorType.SP;
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.createOrUpdate(testPrincipal, metadataXml, descriptorType)).thenReturn(testMetadata);

        // When
        SAMLMetadata result = metadataResource.createOrUpdateIDPMetadata(securityContext, metadataXml, descriptorType);

        // Then
        assertNotNull(result);
        verify(metadataService, times(1)).createOrUpdate(testPrincipal, metadataXml, descriptorType);
    }

    @Test(expected = RuntimeException.class)
    public void createOrUpdateIDPMetadata_withServiceException_shouldThrow() {
        // Given
        String metadataXml = "<EntityDescriptor>metadata</EntityDescriptor>";
        EntityDescriptorType descriptorType = EntityDescriptorType.IDP;
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.createOrUpdate(any(), anyString(), any())).thenThrow(new RuntimeException("Metadata creation failed"));

        // When
        metadataResource.createOrUpdateIDPMetadata(securityContext, metadataXml, descriptorType);
    }

    // ==================== getMetadata Tests ====================

    @Test
    public void getMetadata_withValidEntityId_shouldReturnMetadata() {
        // Given
        String entityId = "test-entity-id";
        when(metadataService.get(entityId)).thenReturn(testMetadata);

        // When
        SAMLMetadata result = metadataResource.getMetadata(entityId);

        // Then
        assertNotNull(result);
        assertEquals(testMetadata.getEntityId(), result.getEntityId());
        verify(metadataService, times(1)).get(entityId);
    }

    @Test
    public void getMetadata_withNonExistingEntityId_shouldReturnNull() {
        // Given
        String entityId = "non-existing";
        when(metadataService.get(entityId)).thenReturn(null);

        // When
        SAMLMetadata result = metadataResource.getMetadata(entityId);

        // Then
        assertNull(result);
        verify(metadataService, times(1)).get(entityId);
    }

    @Test(expected = RuntimeException.class)
    public void getMetadata_withServiceException_shouldThrow() {
        // Given
        String entityId = "test-entity-id";
        when(metadataService.get(entityId)).thenThrow(new RuntimeException("Database error"));

        // When
        metadataResource.getMetadata(entityId);
    }

    // ==================== addReferrerEntityMap Tests ====================

    @Test
    public void addReferrerEntityMap_withValidRequestAndOverrideTrue_shouldAddReferrer() {
        // Given
        ReferrerRequest referrerRequest = ReferrerRequest.builder()
                .entityId("test-entity")
                .referrerHostList(Arrays.asList("https://test.com"))
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.addReferrer(testPrincipal, referrerRequest, true)).thenReturn(testMetadata);

        // When
        SAMLMetadata result = metadataResource.addReferrerEntityMap(securityContext, referrerRequest, true);

        // Then
        assertNotNull(result);
        verify(metadataService, times(1)).addReferrer(testPrincipal, referrerRequest, true);
    }

    @Test
    public void addReferrerEntityMap_withValidRequestAndOverrideFalse_shouldAddReferrer() {
        // Given
        ReferrerRequest referrerRequest = ReferrerRequest.builder()
                .entityId("test-entity")
                .referrerHostList(Arrays.asList("https://test.com"))
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.addReferrer(testPrincipal, referrerRequest, false)).thenReturn(testMetadata);

        // When
        SAMLMetadata result = metadataResource.addReferrerEntityMap(securityContext, referrerRequest, false);

        // Then
        assertNotNull(result);
        verify(metadataService, times(1)).addReferrer(testPrincipal, referrerRequest, false);
    }

    @Test(expected = RuntimeException.class)
    public void addReferrerEntityMap_withServiceException_shouldThrow() {
        // Given
        ReferrerRequest referrerRequest = ReferrerRequest.builder()
                .entityId("test-entity")
                .referrerHostList(Arrays.asList("https://test.com"))
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.addReferrer(any(), any(), anyBoolean()))
                .thenThrow(new RuntimeException("Referrer add failed"));

        // When
        metadataResource.addReferrerEntityMap(securityContext, referrerRequest, true);
    }

    // ==================== enableMetadata Tests ====================

    @Test
    public void enableMetadata_withValidEntityId_shouldEnableMetadata() {
        // Given
        String entityId = "test-entity-id";
        SAMLMetadata enabledMetadata = SAMLMetadata.builder()
                .entityId(entityId)
                .activeFlag(true)
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.updateStatus(testPrincipal, entityId, true)).thenReturn(enabledMetadata);

        // When
        SAMLMetadata result = metadataResource.enableMetadata(securityContext, entityId);

        // Then
        assertNotNull(result);
        assertTrue(result.getActiveFlag());
        verify(metadataService, times(1)).updateStatus(testPrincipal, entityId, true);
    }

    @Test(expected = RuntimeException.class)
    public void enableMetadata_withServiceException_shouldThrow() {
        // Given
        String entityId = "test-entity-id";
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.updateStatus(any(), anyString(), eq(true)))
                .thenThrow(new RuntimeException("Enable failed"));

        // When
        metadataResource.enableMetadata(securityContext, entityId);
    }

    // ==================== disableMetadata Tests ====================

    @Test
    public void disableMetadata_withValidEntityId_shouldDisableMetadata() {
        // Given
        String entityId = "test-entity-id";
        SAMLMetadata disabledMetadata = SAMLMetadata.builder()
                .entityId(entityId)
                .activeFlag(false)
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.updateStatus(testPrincipal, entityId, false)).thenReturn(disabledMetadata);

        // When
        SAMLMetadata result = metadataResource.disableMetadata(securityContext, entityId);

        // Then
        assertNotNull(result);
        assertFalse(result.getActiveFlag());
        verify(metadataService, times(1)).updateStatus(testPrincipal, entityId, false);
    }

    @Test(expected = RuntimeException.class)
    public void disableMetadata_withServiceException_shouldThrow() {
        // Given
        String entityId = "test-entity-id";
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.updateStatus(any(), anyString(), eq(false)))
                .thenThrow(new RuntimeException("Disable failed"));

        // When
        metadataResource.disableMetadata(securityContext, entityId);
    }

    // ==================== fetchAllMetadata Tests ====================

    @Test
    public void fetchAllMetadata_withExistingMetadata_shouldReturnList() {
        // Given
        SAMLMetadata metadata1 = SAMLMetadata.builder().entityId("entity1").build();
        SAMLMetadata metadata2 = SAMLMetadata.builder().entityId("entity2").build();
        List<SAMLMetadata> metadataList = Arrays.asList(metadata1, metadata2);
        when(metadataService.fetchAll()).thenReturn(metadataList);

        // When
        List<SAMLMetadata> result = metadataResource.fetchAllMetadata();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("entity1", result.get(0).getEntityId());
        assertEquals("entity2", result.get(1).getEntityId());
        verify(metadataService, times(1)).fetchAll();
    }

    @Test
    public void fetchAllMetadata_withNoMetadata_shouldReturnEmptyList() {
        // Given
        when(metadataService.fetchAll()).thenReturn(Collections.emptyList());

        // When
        List<SAMLMetadata> result = metadataResource.fetchAllMetadata();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(metadataService, times(1)).fetchAll();
    }

    @Test(expected = RuntimeException.class)
    public void fetchAllMetadata_withServiceException_shouldThrow() {
        // Given
        when(metadataService.fetchAll()).thenThrow(new RuntimeException("Fetch failed"));

        // When
        metadataResource.fetchAllMetadata();
    }

    // ==================== isSamlHost Tests ====================

    @Test
    public void isSamlHost_withValidSamlHostUrl_shouldReturnTrue() {
        // Given
        String hostUrl = "https://saml.test.com";
        when(metadataService.isSamlHost(hostUrl)).thenReturn(true);

        // When
        boolean result = metadataResource.isSamlHost(hostUrl);

        // Then
        assertTrue(result);
        verify(metadataService, times(1)).isSamlHost(hostUrl);
    }

    @Test
    public void isSamlHost_withNonSamlHostUrl_shouldReturnFalse() {
        // Given
        String hostUrl = "https://non-saml.test.com";
        when(metadataService.isSamlHost(hostUrl)).thenReturn(false);

        // When
        boolean result = metadataResource.isSamlHost(hostUrl);

        // Then
        assertFalse(result);
        verify(metadataService, times(1)).isSamlHost(hostUrl);
    }

    @Test
    public void isSamlHost_withEmptyUrl_shouldCallService() {
        // Given
        String hostUrl = "";
        when(metadataService.isSamlHost(hostUrl)).thenReturn(false);

        // When
        boolean result = metadataResource.isSamlHost(hostUrl);

        // Then
        assertFalse(result);
        verify(metadataService, times(1)).isSamlHost(hostUrl);
    }

    @Test(expected = RuntimeException.class)
    public void isSamlHost_withServiceException_shouldThrow() {
        // Given
        String hostUrl = "https://test.com";
        when(metadataService.isSamlHost(hostUrl)).thenThrow(new RuntimeException("Host check failed"));

        // When
        metadataResource.isSamlHost(hostUrl);
    }

    // ==================== addOrUpdateProviderName Tests ====================

    @Test
    public void addOrUpdateProviderName_withValidRequest_shouldAddOrUpdateProvider() {
        // Given
        ProviderUpdateRequest providerRequest = ProviderUpdateRequest.builder()
                .entityId("test-entity")
                .providerName("Test Provider")
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.addOrUpdateProviderName(testPrincipal, providerRequest)).thenReturn(testMetadata);

        // When
        SAMLMetadata result = metadataResource.addOrUpdateProviderName(securityContext, providerRequest);

        // Then
        assertNotNull(result);
        verify(metadataService, times(1)).addOrUpdateProviderName(testPrincipal, providerRequest);
    }

    @Test
    public void addOrUpdateProviderName_withDifferentProviderName_shouldUpdate() {
        // Given
        ProviderUpdateRequest providerRequest = ProviderUpdateRequest.builder()
                .entityId("test-entity")
                .providerName("Updated Provider Name")
                .build();
        SAMLMetadata updatedMetadata = SAMLMetadata.builder()
                .entityId("test-entity")
                .idpProviderName("Updated Provider Name")
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.addOrUpdateProviderName(testPrincipal, providerRequest)).thenReturn(updatedMetadata);

        // When
        SAMLMetadata result = metadataResource.addOrUpdateProviderName(securityContext, providerRequest);

        // Then
        assertNotNull(result);
        assertEquals("Updated Provider Name", result.getIdpProviderName());
        verify(metadataService, times(1)).addOrUpdateProviderName(testPrincipal, providerRequest);
    }

    @Test(expected = RuntimeException.class)
    public void addOrUpdateProviderName_withServiceException_shouldThrow() {
        // Given
        ProviderUpdateRequest providerRequest = ProviderUpdateRequest.builder()
                .entityId("test-entity")
                .providerName("Test Provider")
                .build();
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.addOrUpdateProviderName(any(), any()))
                .thenThrow(new RuntimeException("Provider update failed"));

        // When
        metadataResource.addOrUpdateProviderName(securityContext, providerRequest);
    }

    // ==================== fetchAllExternalIDPProviderNames Tests ====================

    @Test
    public void fetchAllExternalIDPProviderNames_withExistingProviders_shouldReturnList() {
        // Given
        List<String> providerNames = Arrays.asList("Provider1", "Provider2", "Provider3");
        when(metadataService.fetchAllExternalIDPProviderNames()).thenReturn(providerNames);

        // When
        List<String> result = metadataResource.fetchAllExternalIDPProviderNames();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("Provider1"));
        assertTrue(result.contains("Provider2"));
        assertTrue(result.contains("Provider3"));
        verify(metadataService, times(1)).fetchAllExternalIDPProviderNames();
    }

    @Test
    public void fetchAllExternalIDPProviderNames_withNoProviders_shouldReturnEmptyList() {
        // Given
        when(metadataService.fetchAllExternalIDPProviderNames()).thenReturn(Collections.emptyList());

        // When
        List<String> result = metadataResource.fetchAllExternalIDPProviderNames();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(metadataService, times(1)).fetchAllExternalIDPProviderNames();
    }

    @Test(expected = RuntimeException.class)
    public void fetchAllExternalIDPProviderNames_withServiceException_shouldThrow() {
        // Given
        when(metadataService.fetchAllExternalIDPProviderNames())
                .thenThrow(new RuntimeException("Fetch providers failed"));

        // When
        metadataResource.fetchAllExternalIDPProviderNames();
    }

    // ==================== Edge Cases ====================

    @Test(expected = NullPointerException.class)
    public void createOrUpdateIDPMetadata_withNullPrincipal_shouldThrowNullPointer() {
        // Given
        String metadataXml = "<EntityDescriptor>metadata</EntityDescriptor>";
        EntityDescriptorType descriptorType = EntityDescriptorType.IDP;
        when(securityContext.getUserPrincipal()).thenReturn(null);
        when(metadataService.createOrUpdate(null, metadataXml, descriptorType))
                .thenThrow(new NullPointerException("Principal is null"));

        // When
        metadataResource.createOrUpdateIDPMetadata(securityContext, metadataXml, descriptorType);
    }

    @Test
    public void fetchAllMetadata_multipleCalls_shouldFetchEachTime() {
        // Given
        List<SAMLMetadata> metadataList = Arrays.asList(testMetadata);
        when(metadataService.fetchAll()).thenReturn(metadataList);

        // When
        metadataResource.fetchAllMetadata();
        metadataResource.fetchAllMetadata();

        // Then
        verify(metadataService, times(2)).fetchAll();
    }

    @Test
    public void enableMetadata_thenDisableMetadata_shouldToggleStatus() {
        // Given
        String entityId = "test-entity-id";
        SAMLMetadata enabledMetadata = SAMLMetadata.builder().entityId(entityId).activeFlag(true).build();
        SAMLMetadata disabledMetadata = SAMLMetadata.builder().entityId(entityId).activeFlag(false).build();
        
        when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
        when(metadataService.updateStatus(testPrincipal, entityId, true)).thenReturn(enabledMetadata);
        when(metadataService.updateStatus(testPrincipal, entityId, false)).thenReturn(disabledMetadata);

        // When
        SAMLMetadata enabled = metadataResource.enableMetadata(securityContext, entityId);
        SAMLMetadata disabled = metadataResource.disableMetadata(securityContext, entityId);

        // Then
        assertTrue(enabled.getActiveFlag());
        assertFalse(disabled.getActiveFlag());
        verify(metadataService, times(1)).updateStatus(testPrincipal, entityId, true);
        verify(metadataService, times(1)).updateStatus(testPrincipal, entityId, false);
    }
}
