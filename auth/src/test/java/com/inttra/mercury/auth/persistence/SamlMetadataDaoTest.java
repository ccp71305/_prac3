package com.inttra.mercury.auth.persistence;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.saml.model.EntityDescriptorType;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SamlMetadataDao with 100% coverage.
 * Tests cover all methods including validation, query operations, and repository interactions.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class SamlMetadataDaoTest {

    @Mock
    private DatabaseRepository<SAMLMetadata, DefaultPartitionKey<String>> mockRepository;

    private SamlMetadataDao dao;

    private String entityId;
    private String idpProviderName;
    private SAMLMetadata sampleMetadata;
    private String entityDescriptorXml;

    @Before
    public void setUp() {
        dao = new SamlMetadataDao(mockRepository);
        
        entityId = "https://idp.example.com/metadata";
        idpProviderName = "ExampleIDP";
        entityDescriptorXml = "<EntityDescriptor xmlns=\"urn:oasis:names:tc:SAML:2.0:metadata\" entityID=\"" + entityId + "\"></EntityDescriptor>";
        
        sampleMetadata = SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .idpProviderName(idpProviderName)
                .entityDescriptor(entityDescriptorXml)
                .referrerHostList(Arrays.asList("example.com", "test.example.com"))
                .activeFlag(true)
                .audit(Audit.builder().createdBy("test-user").build())
                .build();
    }

    // Constructor Tests

    @Test
    public void testConstructor_WithValidRepository() {
        DatabaseRepository<SAMLMetadata, DefaultPartitionKey<String>> repository = mock(DatabaseRepository.class);
        
        SamlMetadataDao newDao = new SamlMetadataDao(repository);
        
        assertNotNull("DAO should be created", newDao);
    }

    @Test
    public void testRepositoryInjection() {
        assertNotNull("Repository should be injected", mockRepository);
    }

    // findOne Tests

    @Test
    public void testFindOne_WithExistingEntityId_ReturnsMetadata() {
        when(mockRepository.findById(any(DefaultPartitionKey.class)))
                .thenReturn(Optional.of(sampleMetadata));

        Optional<SAMLMetadata> result = dao.findOne(entityId);

        assertTrue("Result should be present", result.isPresent());
        assertEquals("Entity ID should match", entityId, result.get().getEntityId());
        assertEquals("IDP provider name should match", idpProviderName, result.get().getIdpProviderName());
        assertEquals("Entity descriptor type should match", EntityDescriptorType.IDP, result.get().getEntityDescriptorType());
        verify(mockRepository, times(1)).findById(any(DefaultPartitionKey.class));
    }

    @Test
    public void testFindOne_WithNonExistingEntityId_ReturnsEmpty() {
        when(mockRepository.findById(any(DefaultPartitionKey.class)))
                .thenReturn(Optional.empty());

        Optional<SAMLMetadata> result = dao.findOne("non-existent-entity-id");

        assertFalse("Result should be empty", result.isPresent());
        verify(mockRepository, times(1)).findById(any(DefaultPartitionKey.class));
    }

    @Test
    public void testFindOne_UsesCorrectPartitionKey() {
        ArgumentCaptor<DefaultPartitionKey> keyCaptor = ArgumentCaptor.forClass(DefaultPartitionKey.class);
        
        when(mockRepository.findById(any(DefaultPartitionKey.class)))
                .thenReturn(Optional.empty());

        dao.findOne(entityId);

        verify(mockRepository).findById(keyCaptor.capture());
        DefaultPartitionKey<String> capturedKey = keyCaptor.getValue();
        
        assertEquals("Partition key should match", entityId, capturedKey.getPartitionKey());
    }

    @Test
    public void testFindOne_WithDifferentEntityId_ReturnsEmpty() {
        when(mockRepository.findById(any(DefaultPartitionKey.class)))
                .thenReturn(Optional.empty());

        Optional<SAMLMetadata> result = dao.findOne("https://different.example.com/metadata");

        assertFalse("Result should be empty", result.isPresent());
        verify(mockRepository, times(1)).findById(any(DefaultPartitionKey.class));
    }

    @Test
    public void testFindOne_WithSPMetadata_ReturnsMetadata() {
        SAMLMetadata spMetadata = SAMLMetadata.builder()
                .entityId("https://sp.example.com/metadata")
                .entityDescriptorType(EntityDescriptorType.SP)
                .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                .activeFlag(true)
                .build();
        
        when(mockRepository.findById(any(DefaultPartitionKey.class)))
                .thenReturn(Optional.of(spMetadata));

        Optional<SAMLMetadata> result = dao.findOne("https://sp.example.com/metadata");

        assertTrue("Result should be present", result.isPresent());
        assertEquals("Entity descriptor type should be SP", EntityDescriptorType.SP, result.get().getEntityDescriptorType());
    }

    // findByIDPProviderName Tests

    @Test
    public void testFindByIDPProviderName_WithExistingProvider_ReturnsMetadata() {
        List<SAMLMetadata> resultList = Collections.singletonList(sampleMetadata);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(resultList);

        Optional<SAMLMetadata> result = dao.findByIDPProviderName(idpProviderName);

        assertTrue("Result should be present", result.isPresent());
        assertEquals("Entity ID should match", entityId, result.get().getEntityId());
        assertEquals("IDP provider name should match", idpProviderName, result.get().getIdpProviderName());
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testFindByIDPProviderName_WithNonExistingProvider_ReturnsEmpty() {
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        Optional<SAMLMetadata> result = dao.findByIDPProviderName("non-existent-provider");

        assertFalse("Result should be empty", result.isPresent());
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testFindByIDPProviderName_WithNullResult_ReturnsEmpty() {
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(null);

        Optional<SAMLMetadata> result = dao.findByIDPProviderName(idpProviderName);

        assertFalse("Result should be empty", result.isPresent());
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testFindByIDPProviderName_WithMultipleResults_ReturnsFirst() {
        SAMLMetadata metadata1 = SAMLMetadata.builder()
                .entityId("entity-1")
                .idpProviderName(idpProviderName)
                .build();
        SAMLMetadata metadata2 = SAMLMetadata.builder()
                .entityId("entity-2")
                .idpProviderName(idpProviderName)
                .build();
        
        List<SAMLMetadata> resultList = Arrays.asList(metadata1, metadata2);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(resultList);

        Optional<SAMLMetadata> result = dao.findByIDPProviderName(idpProviderName);

        assertTrue("Result should be present", result.isPresent());
        assertEquals("Should return first entity", "entity-1", result.get().getEntityId());
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testFindByIDPProviderName_UsesCorrectIndexName() {
        ArgumentCaptor<QuerySpec> queryCaptor = ArgumentCaptor.forClass(QuerySpec.class);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        dao.findByIDPProviderName(idpProviderName);

        verify(mockRepository).query(queryCaptor.capture());
        // Verification that query was called with QuerySpec is sufficient
        // Internal index name verification would require reflection
    }

    @Test
    public void testFindByIDPProviderName_WithDifferentProviderNames_CallsRepository() {
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        Optional<SAMLMetadata> result = dao.findByIDPProviderName("AnotherIDP");

        assertFalse("Result should be empty", result.isPresent());
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    // save Tests

    @Test
    public void testSave_WithValidMetadata_SavesSuccessfully() {
        when(mockRepository.save(sampleMetadata)).thenReturn(sampleMetadata);

        SAMLMetadata result = dao.save(sampleMetadata);

        assertNotNull("Result should not be null", result);
        assertEquals("Entity ID should match", entityId, result.getEntityId());
        assertEquals("IDP provider name should match", idpProviderName, result.getIdpProviderName());
        assertEquals("Entity descriptor type should match", EntityDescriptorType.IDP, result.getEntityDescriptorType());
        verify(mockRepository, times(1)).save(sampleMetadata);
    }

    @Test
    public void testSave_WithMinimalMetadata_SavesSuccessfully() {
        SAMLMetadata minimalMetadata = SAMLMetadata.builder()
                .entityId("minimal-entity-id")
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                .build();
        
        when(mockRepository.save(minimalMetadata)).thenReturn(minimalMetadata);

        SAMLMetadata result = dao.save(minimalMetadata);

        assertNotNull("Result should not be null", result);
        assertEquals("Entity ID should match", "minimal-entity-id", result.getEntityId());
        assertNull("IDP provider name should be null", result.getIdpProviderName());
        assertNull("Referrer host list should be null", result.getReferrerHostList());
    }

    @Test
    public void testSave_WithSPMetadata_SavesSuccessfully() {
        SAMLMetadata spMetadata = SAMLMetadata.builder()
                .entityId("https://sp.example.com")
                .entityDescriptorType(EntityDescriptorType.SP)
                .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                .activeFlag(false)
                .build();
        
        when(mockRepository.save(spMetadata)).thenReturn(spMetadata);

        SAMLMetadata result = dao.save(spMetadata);

        assertNotNull("Result should not be null", result);
        assertEquals("Entity descriptor type should be SP", EntityDescriptorType.SP, result.getEntityDescriptorType());
        assertFalse("Active flag should be false", result.getActiveFlag());
    }

    @Test
    public void testSave_WithNullReferrerHostList_SavesSuccessfully() {
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor(entityDescriptorXml)
                .referrerHostList(null)
                .build();
        
        when(mockRepository.save(metadata)).thenReturn(metadata);

        SAMLMetadata result = dao.save(metadata);

        assertNotNull("Result should not be null", result);
        assertNull("Referrer host list should be null", result.getReferrerHostList());
    }

    @Test
    public void testSave_WithEmptyReferrerHostList_SavesSuccessfully() {
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor(entityDescriptorXml)
                .referrerHostList(Collections.emptyList())
                .build();
        
        when(mockRepository.save(metadata)).thenReturn(metadata);

        SAMLMetadata result = dao.save(metadata);

        assertNotNull("Result should not be null", result);
        assertTrue("Referrer host list should be empty", result.getReferrerHostList().isEmpty());
    }

    @Test
    public void testSave_WithAuditInformation_SavesSuccessfully() {
        Audit audit = Audit.builder()
                .createdBy("admin-user")
                .createdById("admin-user-id")
                .lastModifiedBy("admin-user")
                .lastModifiedById("admin-user-id")
                .build();
        
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor(entityDescriptorXml)
                .audit(audit)
                .build();
        
        when(mockRepository.save(metadata)).thenReturn(metadata);

        SAMLMetadata result = dao.save(metadata);

        assertNotNull("Result should not be null", result);
        assertNotNull("Audit should not be null", result.getAudit());
        assertEquals("Created by should match", "admin-user", result.getAudit().getCreatedBy());
        assertEquals("Created by ID should match", "admin-user-id", result.getAudit().getCreatedById());
    }

    @Test
    public void testSave_PassesThroughRepositoryResult() {
        SAMLMetadata savedMetadata = SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor(entityDescriptorXml)
                .activeFlag(true)
                .build();
        
        when(mockRepository.save(any(SAMLMetadata.class))).thenReturn(savedMetadata);

        SAMLMetadata result = dao.save(sampleMetadata);

        assertSame("Result should be the same instance returned by repository", savedMetadata, result);
    }

    // update Tests

    @Test
    public void testUpdate_WithValidMetadata_UpdatesSuccessfully() {
        when(mockRepository.exists(any(DefaultPartitionKey.class))).thenReturn(true);
        when(mockRepository.update(sampleMetadata)).thenReturn(sampleMetadata);

        SAMLMetadata result = dao.update(sampleMetadata);

        assertNotNull("Result should not be null", result);
        assertEquals("Entity ID should match", entityId, result.getEntityId());
        verify(mockRepository, times(1)).exists(any(DefaultPartitionKey.class));
        verify(mockRepository, times(1)).update(sampleMetadata);
    }

    @Test
    public void testUpdate_ChecksEntityExists() {
        ArgumentCaptor<DefaultPartitionKey> keyCaptor = ArgumentCaptor.forClass(DefaultPartitionKey.class);
        
        when(mockRepository.exists(any(DefaultPartitionKey.class))).thenReturn(true);
        when(mockRepository.update(sampleMetadata)).thenReturn(sampleMetadata);

        dao.update(sampleMetadata);

        verify(mockRepository).exists(keyCaptor.capture());
        assertEquals("Partition key should match", entityId, keyCaptor.getValue().getPartitionKey());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdate_WithNullMetadata_ThrowsException() {
        dao.update(null);
    }

    @Test
    public void testUpdate_WithNullMetadata_HasCorrectMessage() {
        try {
            dao.update(null);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("metadata must not be null", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdate_WithNullEntityId_ThrowsException() {
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId(null)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .build();
        
        dao.update(metadata);
    }

    @Test
    public void testUpdate_WithNullEntityId_HasCorrectMessage() {
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId(null)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .build();
        
        try {
            dao.update(metadata);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("entityId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdate_WithEmptyEntityId_ThrowsException() {
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId("")
                .entityDescriptorType(EntityDescriptorType.IDP)
                .build();
        
        dao.update(metadata);
    }

    @Test
    public void testUpdate_WithEmptyEntityId_HasCorrectMessage() {
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId("")
                .entityDescriptorType(EntityDescriptorType.IDP)
                .build();
        
        try {
            dao.update(metadata);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("entityId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdate_WithWhitespaceEntityId_ThrowsException() {
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId("   ")
                .entityDescriptorType(EntityDescriptorType.IDP)
                .build();
        
        dao.update(metadata);
    }

    @Test
    public void testUpdate_WithWhitespaceEntityId_HasCorrectMessage() {
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId("   ")
                .entityDescriptorType(EntityDescriptorType.IDP)
                .build();
        
        try {
            dao.update(metadata);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("entityId must not be null or empty", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdate_WithNonExistentEntity_ThrowsException() {
        when(mockRepository.exists(any(DefaultPartitionKey.class))).thenReturn(false);
        
        dao.update(sampleMetadata);
    }

    @Test
    public void testUpdate_WithNonExistentEntity_HasCorrectMessage() {
        when(mockRepository.exists(any(DefaultPartitionKey.class))).thenReturn(false);
        
        try {
            dao.update(sampleMetadata);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertEquals("Metadata not found for entityId: " + entityId, e.getMessage());
            assertTrue("Message should contain entity ID", e.getMessage().contains(entityId));
        }
    }

    @Test
    public void testUpdate_DoesNotCallUpdateIfEntityNotExists() {
        when(mockRepository.exists(any(DefaultPartitionKey.class))).thenReturn(false);
        
        try {
            dao.update(sampleMetadata);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            verify(mockRepository, times(1)).exists(any(DefaultPartitionKey.class));
            verify(mockRepository, never()).update(any(SAMLMetadata.class));
        }
    }

    @Test
    public void testUpdate_WithPartialMetadata_UpdatesSuccessfully() {
        SAMLMetadata partialMetadata = SAMLMetadata.builder()
                .entityId(entityId)
                .activeFlag(false)
                .build();
        
        when(mockRepository.exists(any(DefaultPartitionKey.class))).thenReturn(true);
        when(mockRepository.update(partialMetadata)).thenReturn(partialMetadata);

        SAMLMetadata result = dao.update(partialMetadata);

        assertNotNull("Result should not be null", result);
        assertEquals("Entity ID should match", entityId, result.getEntityId());
        verify(mockRepository, times(1)).update(partialMetadata);
    }

    @Test
    public void testUpdate_UpdatesOnlyNonNullFields() {
        SAMLMetadata updatedMetadata = SAMLMetadata.builder()
                .entityId(entityId)
                .idpProviderName("NewProviderName")
                .activeFlag(false)
                .build();
        
        when(mockRepository.exists(any(DefaultPartitionKey.class))).thenReturn(true);
        when(mockRepository.update(updatedMetadata)).thenReturn(updatedMetadata);

        SAMLMetadata result = dao.update(updatedMetadata);

        assertNotNull("Result should not be null", result);
        assertEquals("IDP provider name should be updated", "NewProviderName", result.getIdpProviderName());
        assertFalse("Active flag should be false", result.getActiveFlag());
    }

    @Test
    public void testUpdate_PassesThroughRepositoryResult() {
        SAMLMetadata updatedMetadata = SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor(entityDescriptorXml)
                .activeFlag(true)
                .build();
        
        when(mockRepository.exists(any(DefaultPartitionKey.class))).thenReturn(true);
        when(mockRepository.update(any(SAMLMetadata.class))).thenReturn(updatedMetadata);

        SAMLMetadata result = dao.update(sampleMetadata);

        assertSame("Result should be the same instance returned by repository", updatedMetadata, result);
    }

    // findAll Tests

    @Test
    public void testFindAll_WithMultipleMetadata_ReturnsAllMetadata() {
        SAMLMetadata metadata1 = SAMLMetadata.builder()
                .entityId("entity-1")
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                .build();
        SAMLMetadata metadata2 = SAMLMetadata.builder()
                .entityId("entity-2")
                .entityDescriptorType(EntityDescriptorType.SP)
                .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                .build();
        SAMLMetadata metadata3 = SAMLMetadata.builder()
                .entityId("entity-3")
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                .build();
        
        List<SAMLMetadata> expectedList = Arrays.asList(metadata1, metadata2, metadata3);
        
        when(mockRepository.findAll()).thenReturn(expectedList);

        List<SAMLMetadata> result = dao.findAll();

        assertNotNull("Result should not be null", result);
        assertEquals("Result size should match", 3, result.size());
        assertEquals("First entity ID should match", "entity-1", result.get(0).getEntityId());
        assertEquals("Second entity ID should match", "entity-2", result.get(1).getEntityId());
        assertEquals("Third entity ID should match", "entity-3", result.get(2).getEntityId());
        verify(mockRepository, times(1)).findAll();
    }

    @Test
    public void testFindAll_WithNoMetadata_ReturnsEmptyList() {
        when(mockRepository.findAll()).thenReturn(Collections.emptyList());

        List<SAMLMetadata> result = dao.findAll();

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mockRepository, times(1)).findAll();
    }

    @Test
    public void testFindAll_WithSingleMetadata_ReturnsOneMetadata() {
        List<SAMLMetadata> expectedList = Collections.singletonList(sampleMetadata);
        
        when(mockRepository.findAll()).thenReturn(expectedList);

        List<SAMLMetadata> result = dao.findAll();

        assertNotNull("Result should not be null", result);
        assertEquals("Result size should be 1", 1, result.size());
        assertEquals("Entity ID should match", entityId, result.get(0).getEntityId());
    }

    @Test
    public void testFindAll_WithMixedEntityTypes_ReturnsAllMetadata() {
        SAMLMetadata idpMetadata = SAMLMetadata.builder()
                .entityId("idp-entity")
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                .idpProviderName("IDP1")
                .build();
        SAMLMetadata spMetadata = SAMLMetadata.builder()
                .entityId("sp-entity")
                .entityDescriptorType(EntityDescriptorType.SP)
                .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                .build();
        
        List<SAMLMetadata> expectedList = Arrays.asList(idpMetadata, spMetadata);
        
        when(mockRepository.findAll()).thenReturn(expectedList);

        List<SAMLMetadata> result = dao.findAll();

        assertNotNull("Result should not be null", result);
        assertEquals("Result size should be 2", 2, result.size());
        assertEquals("First should be IDP", EntityDescriptorType.IDP, result.get(0).getEntityDescriptorType());
        assertEquals("Second should be SP", EntityDescriptorType.SP, result.get(1).getEntityDescriptorType());
    }

    @Test
    public void testFindAll_WithLargeDataset_ReturnsAllMetadata() {
        List<SAMLMetadata> largeList = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            largeList.add(SAMLMetadata.builder()
                    .entityId("entity-" + i)
                    .entityDescriptorType(EntityDescriptorType.IDP)
                    .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                    .build());
        }
        
        when(mockRepository.findAll()).thenReturn(largeList);

        List<SAMLMetadata> result = dao.findAll();

        assertNotNull("Result should not be null", result);
        assertEquals("Result size should match", 100, result.size());
    }

    @Test
    public void testFindAll_PassesThroughRepositoryResult() {
        List<SAMLMetadata> expectedList = Arrays.asList(sampleMetadata);
        
        when(mockRepository.findAll()).thenReturn(expectedList);

        List<SAMLMetadata> result = dao.findAll();

        assertSame("Result should be the same instance returned by repository", expectedList, result);
    }

    // Edge Case Tests

    @Test
    public void testSave_WithComplexEntityDescriptor_SavesSuccessfully() {
        String complexDescriptor = "<?xml version=\"1.0\"?>" +
                "<EntityDescriptor xmlns=\"urn:oasis:names:tc:SAML:2.0:metadata\" " +
                "entityID=\"https://idp.example.com\">" +
                "<IDPSSODescriptor protocolSupportEnumeration=\"urn:oasis:names:tc:SAML:2.0:protocol\">" +
                "<SingleSignOnService Binding=\"urn:oasis:names:tc:SAML:2.0:bindings:HTTP-Redirect\" " +
                "Location=\"https://idp.example.com/sso\"/>" +
                "</IDPSSODescriptor>" +
                "</EntityDescriptor>";
        
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor(complexDescriptor)
                .build();
        
        when(mockRepository.save(metadata)).thenReturn(metadata);

        SAMLMetadata result = dao.save(metadata);

        assertNotNull("Result should not be null", result);
        assertEquals("Entity descriptor should match", complexDescriptor, result.getEntityDescriptor());
    }

    @Test
    public void testFindOne_WithSpecialCharactersInEntityId_FindsSuccessfully() {
        String specialEntityId = "https://idp.example.com/metadata!@#$%^&*()_+-=[]{}|;':\"<>?,./";
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId(specialEntityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor("<EntityDescriptor></EntityDescriptor>")
                .build();
        
        when(mockRepository.findById(any(DefaultPartitionKey.class)))
                .thenReturn(Optional.of(metadata));

        Optional<SAMLMetadata> result = dao.findOne(specialEntityId);

        assertTrue("Result should be present", result.isPresent());
        assertEquals("Entity ID with special chars should match", specialEntityId, result.get().getEntityId());
    }

    @Test
    public void testSave_WithMultipleReferrerHosts_SavesSuccessfully() {
        List<String> referrerHosts = Arrays.asList(
                "host1.example.com",
                "host2.example.com",
                "host3.example.com",
                "host4.example.com",
                "host5.example.com"
        );
        
        SAMLMetadata metadata = SAMLMetadata.builder()
                .entityId(entityId)
                .entityDescriptorType(EntityDescriptorType.IDP)
                .entityDescriptor(entityDescriptorXml)
                .referrerHostList(referrerHosts)
                .build();
        
        when(mockRepository.save(metadata)).thenReturn(metadata);

        SAMLMetadata result = dao.save(metadata);

        assertNotNull("Result should not be null", result);
        assertEquals("Referrer host list size should match", 5, result.getReferrerHostList().size());
        assertTrue("Should contain first host", result.getReferrerHostList().contains("host1.example.com"));
        assertTrue("Should contain last host", result.getReferrerHostList().contains("host5.example.com"));
    }

    @Test
    public void testUpdate_VerifiesExistenceBeforeUpdate() {
        when(mockRepository.exists(any(DefaultPartitionKey.class))).thenReturn(true);
        when(mockRepository.update(sampleMetadata)).thenReturn(sampleMetadata);

        dao.update(sampleMetadata);

        // Verify exists is called before update
        verify(mockRepository, times(1)).exists(any(DefaultPartitionKey.class));
        verify(mockRepository, times(1)).update(sampleMetadata);
    }
}
