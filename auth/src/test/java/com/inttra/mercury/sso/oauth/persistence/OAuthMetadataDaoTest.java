package com.inttra.mercury.sso.oauth.persistence;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for OAuthMetadataDao with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class OAuthMetadataDaoTest {

    @Mock
    private DatabaseRepository<OAuthMetadata, DefaultCompositeKey<String, String>> repository;

    private OAuthMetadataDao oAuthMetadataDao;

    @Before
    public void setUp() {
        oAuthMetadataDao = new OAuthMetadataDao(repository);
    }

    // ========== findByAuthenticationProviderName Tests ==========

    /**
     * Test findByAuthenticationProviderName returns metadata when found.
     */
    @Test
    public void testFindByAuthenticationProviderName_Found() {
        // Arrange
        String providerName = "test-provider";
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://provider.com");
        metadata.setAuthenticationProviderName(providerName);

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(metadata));

        // Act
        Optional<OAuthMetadata> result = oAuthMetadataDao.findByAuthenticationProviderName(providerName);

        // Assert
        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(providerName, result.get().getAuthenticationProviderName());
        ArgumentCaptor<QuerySpec> queryCaptor = ArgumentCaptor.forClass(QuerySpec.class);
        verify(repository, times(1)).query(queryCaptor.capture());
        QuerySpec capturedQuery = queryCaptor.getValue();
        Assert.assertEquals("AUTHENTICATION_PROVIDER_NAME_INDEX", capturedQuery.getIndexName());
    }

    /**
     * Test findByAuthenticationProviderName returns empty when not found.
     */
    @Test
    public void testFindByAuthenticationProviderName_NotFound() {
        // Arrange
        String providerName = "non-existent-provider";
        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList());

        // Act
        Optional<OAuthMetadata> result = oAuthMetadataDao.findByAuthenticationProviderName(providerName);

        // Assert
        Assert.assertFalse(result.isPresent());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    /**
     * Test findByAuthenticationProviderName with null provider name throws exception.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testFindByAuthenticationProviderName_NullProviderName() {
        // Act
        oAuthMetadataDao.findByAuthenticationProviderName(null);
    }

    /**
     * Test findByAuthenticationProviderName with empty provider name.
     */
    @Test
    public void testFindByAuthenticationProviderName_EmptyProviderName() {
        // Arrange
        String providerName = "";
        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList());

        // Act
        Optional<OAuthMetadata> result = oAuthMetadataDao.findByAuthenticationProviderName(providerName);

        // Assert
        Assert.assertFalse(result.isPresent());
        verify(repository, times(1)).query(any(QuerySpec.class));
    }

    /**
     * Test findByAuthenticationProviderName uses correct query parameters.
     */
    @Test
    public void testFindByAuthenticationProviderName_QuerySpecVerification() {
        // Arrange
        String providerName = "azure-ad-provider";

        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList());

        // Act
        oAuthMetadataDao.findByAuthenticationProviderName(providerName);

        // Assert
        ArgumentCaptor<QuerySpec> queryCaptor = ArgumentCaptor.forClass(QuerySpec.class);
        verify(repository, times(1)).query(queryCaptor.capture());
        QuerySpec capturedQuery = queryCaptor.getValue();
        Assert.assertNotNull(capturedQuery);
        Assert.assertEquals("AUTHENTICATION_PROVIDER_NAME_INDEX", capturedQuery.getIndexName());
    }

    // ========== save Tests ==========

    /**
     * Test save successfully saves metadata.
     */
    @Test
    public void testSave_Success() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://provider.com");
        metadata.setMetadataType("PROVIDER");

        when(repository.save(any(OAuthMetadata.class))).thenReturn(metadata);

        // Act
        OAuthMetadata result = oAuthMetadataDao.save(metadata);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("https://provider.com", result.getId());
        Assert.assertEquals("PROVIDER", result.getMetadataType());
        verify(repository, times(1)).save(metadata);
    }

    /**
     * Test save with complete metadata object.
     */
    @Test
    public void testSave_CompleteMetadata() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://provider.com");
        metadata.setMetadataType("PROVIDER");
        metadata.setAuthenticationProviderName("azure-ad");
        metadata.setActiveFlag(true);

        when(repository.save(any(OAuthMetadata.class))).thenReturn(metadata);

        // Act
        OAuthMetadata result = oAuthMetadataDao.save(metadata);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("azure-ad", result.getAuthenticationProviderName());
        Assert.assertTrue(result.getActiveFlag());
        verify(repository, times(1)).save(metadata);
    }

    // ========== findById Tests ==========

    /**
     * Test findById returns metadata when found.
     */
    @Test
    public void testFindById_Found() {
        // Arrange
        String id = "https://provider.com";
        String metadataType = "PROVIDER";
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId(id);
        metadata.setMetadataType(metadataType);

        when(repository.findById(any(DefaultCompositeKey.class))).thenReturn(Optional.of(metadata));

        // Act
        Optional<OAuthMetadata> result = oAuthMetadataDao.findById(id, metadataType);

        // Assert
        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(id, result.get().getId());
        Assert.assertEquals(metadataType, result.get().getMetadataType());
        verify(repository, times(1)).findById(any(DefaultCompositeKey.class));
    }

    /**
     * Test findById returns empty when not found.
     */
    @Test
    public void testFindById_NotFound() {
        // Arrange
        String id = "https://non-existent.com";
        String metadataType = "PROVIDER";

        when(repository.findById(any(DefaultCompositeKey.class))).thenReturn(Optional.empty());

        // Act
        Optional<OAuthMetadata> result = oAuthMetadataDao.findById(id, metadataType);

        // Assert
        Assert.assertFalse(result.isPresent());
        verify(repository, times(1)).findById(any(DefaultCompositeKey.class));
    }

    /**
     * Test findById with null id.
     */
    @Test
    public void testFindById_NullId() {
        // Arrange
        String metadataType = "PROVIDER";
        when(repository.findById(any(DefaultCompositeKey.class))).thenReturn(Optional.empty());

        // Act
        Optional<OAuthMetadata> result = oAuthMetadataDao.findById(null, metadataType);

        // Assert
        Assert.assertFalse(result.isPresent());
        verify(repository, times(1)).findById(any(DefaultCompositeKey.class));
    }

    /**
     * Test findById with null metadataType.
     */
    @Test
    public void testFindById_NullMetadataType() {
        // Arrange
        String id = "https://provider.com";
        when(repository.findById(any(DefaultCompositeKey.class))).thenReturn(Optional.empty());

        // Act
        Optional<OAuthMetadata> result = oAuthMetadataDao.findById(id, null);

        // Assert
        Assert.assertFalse(result.isPresent());
        verify(repository, times(1)).findById(any(DefaultCompositeKey.class));
    }

    /**
     * Test findById with CLIENT metadata type.
     */
    @Test
    public void testFindById_ClientMetadataType() {
        // Arrange
        String id = "client-id-123";
        String metadataType = "CLIENT";
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId(id);
        metadata.setMetadataType(metadataType);

        when(repository.findById(any(DefaultCompositeKey.class))).thenReturn(Optional.of(metadata));

        // Act
        Optional<OAuthMetadata> result = oAuthMetadataDao.findById(id, metadataType);

        // Assert
        Assert.assertTrue(result.isPresent());
        Assert.assertEquals("CLIENT", result.get().getMetadataType());
        verify(repository, times(1)).findById(any(DefaultCompositeKey.class));
    }

    /**
     * Test findById verifies composite key creation.
     */
    @Test
    public void testFindById_CompositeKeyVerification() {
        // Arrange
        String id = "https://provider.com";
        String metadataType = "PROVIDER";
        when(repository.findById(any(DefaultCompositeKey.class))).thenReturn(Optional.empty());

        // Act
        oAuthMetadataDao.findById(id, metadataType);

        // Assert
        ArgumentCaptor<DefaultCompositeKey> keyCaptor = ArgumentCaptor.forClass(DefaultCompositeKey.class);
        verify(repository, times(1)).findById(keyCaptor.capture());
        DefaultCompositeKey<String, String> capturedKey = keyCaptor.getValue();
        Assert.assertNotNull(capturedKey);
    }

    // ========== findAll Tests ==========

    /**
     * Test findAll returns all metadata.
     */
    @Test
    public void testFindAll_MultipleItems() {
        // Arrange
        OAuthMetadata metadata1 = new OAuthMetadata();
        metadata1.setId("https://provider1.com");
        metadata1.setMetadataType("PROVIDER");

        OAuthMetadata metadata2 = new OAuthMetadata();
        metadata2.setId("https://provider2.com");
        metadata2.setMetadataType("PROVIDER");

        List<OAuthMetadata> metadataList = Arrays.asList(metadata1, metadata2);
        when(repository.findAll()).thenReturn(metadataList);

        // Act
        List<OAuthMetadata> result = oAuthMetadataDao.findAll();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertEquals("https://provider1.com", result.get(0).getId());
        Assert.assertEquals("https://provider2.com", result.get(1).getId());
        verify(repository, times(1)).findAll();
    }

    /**
     * Test findAll returns empty list when no metadata.
     */
    @Test
    public void testFindAll_EmptyList() {
        // Arrange
        when(repository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<OAuthMetadata> result = oAuthMetadataDao.findAll();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
        verify(repository, times(1)).findAll();
    }

    /**
     * Test findAll returns single item.
     */
    @Test
    public void testFindAll_SingleItem() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://provider.com");
        metadata.setMetadataType("PROVIDER");

        when(repository.findAll()).thenReturn(Arrays.asList(metadata));

        // Act
        List<OAuthMetadata> result = oAuthMetadataDao.findAll();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals("https://provider.com", result.get(0).getId());
        verify(repository, times(1)).findAll();
    }

    // ========== delete Tests ==========

    /**
     * Test delete successfully deletes metadata.
     */
    @Test
    public void testDelete_Success() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://provider.com");
        metadata.setMetadataType("PROVIDER");

        // Act
        oAuthMetadataDao.delete(metadata);

        // Assert
        verify(repository, times(1)).delete(metadata);
    }

    /**
     * Test delete with CLIENT metadata type.
     */
    @Test
    public void testDelete_ClientMetadata() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("client-id-123");
        metadata.setMetadataType("CLIENT");

        // Act
        oAuthMetadataDao.delete(metadata);

        // Assert
        verify(repository, times(1)).delete(metadata);
    }

    // ========== update Tests ==========

    /**
     * Test update successfully updates metadata.
     */
    @Test
    public void testUpdate_Success() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://provider.com");
        metadata.setMetadataType("PROVIDER");
        metadata.setActiveFlag(true);

        when(repository.exists(any(DefaultCompositeKey.class))).thenReturn(true);

        // Act
        oAuthMetadataDao.update(metadata);

        // Assert
        verify(repository, times(1)).exists(any(DefaultCompositeKey.class));
        verify(repository, times(1)).update(metadata);
    }

    /**
     * Test update throws IllegalArgumentException when metadata is null.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testUpdate_NullMetadata() {
        // Act
        oAuthMetadataDao.update(null);
    }

    /**
     * Test update throws IllegalArgumentException when id is null.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testUpdate_NullId() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId(null);
        metadata.setMetadataType("PROVIDER");

        // Act
        oAuthMetadataDao.update(metadata);
    }

    /**
     * Test update throws IllegalArgumentException when metadataType is null.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testUpdate_NullMetadataType() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://provider.com");
        metadata.setMetadataType(null);

        // Act
        oAuthMetadataDao.update(metadata);
    }

    /**
     * Test update throws IllegalArgumentException when entity does not exist.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testUpdate_EntityNotFound() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://non-existent.com");
        metadata.setMetadataType("PROVIDER");

        when(repository.exists(any(DefaultCompositeKey.class))).thenReturn(false);

        // Act
        oAuthMetadataDao.update(metadata);
    }

    /**
     * Test update with CLIENT metadata type.
     */
    @Test
    public void testUpdate_ClientMetadata() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("client-id-123");
        metadata.setMetadataType("CLIENT");
        metadata.setActiveFlag(false);

        when(repository.exists(any(DefaultCompositeKey.class))).thenReturn(true);

        // Act
        oAuthMetadataDao.update(metadata);

        // Assert
        verify(repository, times(1)).exists(any(DefaultCompositeKey.class));
        verify(repository, times(1)).update(metadata);
    }

    /**
     * Test update verifies composite key creation for exists check.
     */
    @Test
    public void testUpdate_CompositeKeyVerification() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://provider.com");
        metadata.setMetadataType("PROVIDER");

        when(repository.exists(any(DefaultCompositeKey.class))).thenReturn(true);

        // Act
        oAuthMetadataDao.update(metadata);

        // Assert
        ArgumentCaptor<DefaultCompositeKey> keyCaptor = ArgumentCaptor.forClass(DefaultCompositeKey.class);
        verify(repository, times(1)).exists(keyCaptor.capture());
        DefaultCompositeKey<String, String> capturedKey = keyCaptor.getValue();
        Assert.assertNotNull(capturedKey);
    }

    /**
     * Test update with complete metadata object.
     */
    @Test
    public void testUpdate_CompleteMetadata() {
        // Arrange
        OAuthMetadata metadata = new OAuthMetadata();
        metadata.setId("https://provider.com");
        metadata.setMetadataType("PROVIDER");
        metadata.setAuthenticationProviderName("azure-ad");
        metadata.setActiveFlag(false);

        when(repository.exists(any(DefaultCompositeKey.class))).thenReturn(true);

        // Act
        oAuthMetadataDao.update(metadata);

        // Assert
        verify(repository, times(1)).exists(any(DefaultCompositeKey.class));
        verify(repository, times(1)).update(metadata);
    }
}
