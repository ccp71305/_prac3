package com.inttra.mercury.sso.saml.services.metadata;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.SamlMetadataDao;
import com.inttra.mercury.sso.saml.model.Audit;
import com.inttra.mercury.sso.saml.model.EntityDescriptorType;
import com.inttra.mercury.sso.saml.model.ReferrerRequest;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import com.inttra.mercury.utils.misc.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.opensaml.DefaultBootstrap;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.xml.io.UnmarshallingException;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class MetadataServiceTest {

  private SamlMetadataDao metadataDao;

  private HostEvaluationService hostEvaluationService;

  private MetadataService metadataService;
  private SecurityContext securityContext;

  @Before
  public void setUp() throws Exception {

    DefaultBootstrap.bootstrap(); // required for parsing Saml message
    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());

    metadataDao = mock(SamlMetadataDao.class);
    hostEvaluationService = mock(HostEvaluationService.class);
    metadataService = new MetadataService(metadataDao, hostEvaluationService);
  }

  @Test
  public void createOrUpdate() throws IOException {
    String metadataXml = ResourceHelper.getResourceAsString("sso/saml/idp/Inttra.Idp.Metadata.xml");
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    when(metadataDao.save(any(SAMLMetadata.class)))
        .thenAnswer(
            new Answer<SAMLMetadata>() {
              @Override
              public SAMLMetadata answer(InvocationOnMock invocation) throws Throwable {
                SAMLMetadata metadataToStore = invocation.getArgument(0);
                Assert.assertNotNull(metadataToStore);
                Assert.assertFalse(Strings.isNullOrEmpty(metadataToStore.getEntityId()));
                Assert.assertEquals(metadataXml, metadataToStore.getEntityDescriptor());
                Assert.assertNull(metadataToStore.getReferrerHostList());
                Assert.assertNotNull(metadataToStore.getAudit());
                Assert.assertEquals("123", metadataToStore.getAudit().getCreatedById());
                Assert.assertTrue(metadataToStore.getActiveFlag());
                Assert.assertEquals(EntityDescriptorType.IDP, metadataToStore.getEntityDescriptorType());
                return metadataToStore;
              }
            });

    SAMLMetadata result = metadataService.createOrUpdate(loggedInUser, metadataXml, EntityDescriptorType.IDP);
    Assert.assertNotNull(result);
    verify(metadataDao, times(1)).save(any(SAMLMetadata.class));
    verify(metadataDao, times(1)).findOne(anyString());
    verifyNoMoreInteractions(metadataDao, hostEvaluationService);
  }

  @Test(expected = BadRequestException.class)
  public void createOrUpdateEx() throws IOException {
    String metadataXml = "<Invalid></Invalid>";
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    SAMLMetadata result = metadataService.createOrUpdate(loggedInUser, metadataXml, EntityDescriptorType.IDP);
  }

  @Test
  public void get() throws IOException, UnmarshallingException {
    SAMLMetadata samlMetadata = getTestSAMLMetadata();
    when(metadataDao.findOne(samlMetadata.getEntityId())).thenReturn(Optional.of(samlMetadata));
    SAMLMetadata result = metadataService.get(samlMetadata.getEntityId());
    Assert.assertEquals(samlMetadata, result);
  }

  @Test(expected = NotFoundException.class)
  public void getEx() throws IOException, UnmarshallingException {
    SAMLMetadata result = metadataService.get("NotFound");
  }

  @Test(expected = IllegalArgumentException.class)
  public void getEx2() throws IOException, UnmarshallingException {
    SAMLMetadata result = metadataService.get("");
  }

  @Test
  public void fetchAll() throws IOException, UnmarshallingException {
    SAMLMetadata samlMetadata = getTestSAMLMetadata();
    when(metadataDao.findAll()).thenReturn(Arrays.asList(samlMetadata));
    List<SAMLMetadata> result = metadataService.fetchAll();
    Assert.assertEquals(Arrays.asList(samlMetadata), result);
  }

  @Test
  public void updateStatus() throws IOException, UnmarshallingException {

    boolean updateStatus = false;
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    SAMLMetadata samlMetadata = getTestSAMLMetadata();
    when(metadataDao.findOne(samlMetadata.getEntityId())).thenReturn(Optional.of(samlMetadata));
    when(metadataDao.update(any(SAMLMetadata.class))).thenAnswer(new Answer<SAMLMetadata>() {
      @Override
      public SAMLMetadata answer(InvocationOnMock invocation) throws Throwable {
        SAMLMetadata metadataToUpdate = invocation.getArgument(0);
        Assert.assertEquals(updateStatus, metadataToUpdate.getActiveFlag().booleanValue());
        Assert.assertNotNull(metadataToUpdate.getAudit());
        Assert.assertEquals(loggedInUser.getId(), metadataToUpdate.getAudit().getLastModifiedById());
        return metadataToUpdate;
      }
    });

    SAMLMetadata updatedResult = metadataService.updateStatus(loggedInUser, samlMetadata.getEntityId(), updateStatus);
    Assert.assertNotNull(updatedResult);

    verify(metadataDao, times(1)).update(any(SAMLMetadata.class));
    verify(metadataDao, times(2)).findOne(anyString());
    verifyNoMoreInteractions(metadataDao);
  }

  @Test(expected = NotFoundException.class)
  public void updateStatusEx() throws IOException, UnmarshallingException {

    boolean updateStatus = false;
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    SAMLMetadata updatedResult = metadataService.updateStatus(loggedInUser, "NotFound", updateStatus);
  }

  @Test
  public void addReferrer_WhenOverride() throws IOException, UnmarshallingException  {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    SAMLMetadata samlMetadata = getTestSAMLMetadata();
    ReferrerRequest referrerRequest = ReferrerRequest.builder()
            .entityId(samlMetadata.getEntityId())
            .referrerHostList(Arrays.asList("e2open.com", "E2open.com"))
            .build();
    when(metadataDao.findOne(samlMetadata.getEntityId())).thenReturn(Optional.of(samlMetadata));
    when(metadataDao.update(any(SAMLMetadata.class))).thenAnswer(new Answer<SAMLMetadata>() {
      @Override
      public SAMLMetadata answer(InvocationOnMock invocation) throws Throwable {
        SAMLMetadata metadataToUpdate = invocation.getArgument(0);
        Assert.assertNotNull(metadataToUpdate.getReferrerHostList());
        Assert.assertEquals(1, metadataToUpdate.getReferrerHostList().size());
        Assert.assertEquals("e2open.com", metadataToUpdate.getReferrerHostList().get(0));
        Assert.assertNotNull(metadataToUpdate.getAudit());
        Assert.assertEquals(loggedInUser.getId(), metadataToUpdate.getAudit().getLastModifiedById());
        return metadataToUpdate;
      }
    });

    SAMLMetadata result = metadataService.addReferrer(loggedInUser, referrerRequest, true);
    Assert.assertNotNull(result);
    verify(metadataDao, times(1)).update(any(SAMLMetadata.class));
    verify(metadataDao, times(2)).findOne(anyString());
    verifyNoMoreInteractions(metadataDao);

  }

  @Test
  public void addReferrer_WhenNoOverride() throws IOException, UnmarshallingException  {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    SAMLMetadata samlMetadata = getTestSAMLMetadata();
    samlMetadata.setReferrerHostList(Arrays.asList("e2open.com", "test.e2open.com"));
    ReferrerRequest referrerRequest = ReferrerRequest.builder()
            .entityId(samlMetadata.getEntityId())
            .referrerHostList(Arrays.asList("e2open.com", "cloudlogistics.com"))
            .build();
    when(metadataDao.findOne(samlMetadata.getEntityId())).thenReturn(Optional.of(samlMetadata));
    when(metadataDao.update(any(SAMLMetadata.class))).thenAnswer(new Answer<SAMLMetadata>() {
      @Override
      public SAMLMetadata answer(InvocationOnMock invocation) throws Throwable {
        SAMLMetadata metadataToUpdate = invocation.getArgument(0);
        Assert.assertNotNull(metadataToUpdate.getReferrerHostList());
        Assert.assertEquals(3, metadataToUpdate.getReferrerHostList().size());
        Assert.assertNotNull(metadataToUpdate.getAudit());
        Assert.assertEquals(loggedInUser.getId(), metadataToUpdate.getAudit().getLastModifiedById());
        return metadataToUpdate;
      }
    });

    SAMLMetadata result = metadataService.addReferrer(loggedInUser, referrerRequest, false);
    Assert.assertNotNull(result);
    verify(metadataDao, times(1)).update(any(SAMLMetadata.class));
    verify(metadataDao, times(2)).findOne(anyString());
    verifyNoMoreInteractions(metadataDao);

  }

  @Test(expected = IllegalArgumentException.class)
  public void addReferrerEx1() throws IOException, UnmarshallingException  {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    SAMLMetadata samlMetadata = getTestSAMLMetadata();
    ReferrerRequest referrerRequest = ReferrerRequest.builder()
            .entityId(samlMetadata.getEntityId())
            .build();
    SAMLMetadata result = metadataService.addReferrer(loggedInUser, referrerRequest, false);
  }

  @Test(expected = IllegalArgumentException.class)
  public void addReferrerEx2() throws IOException, UnmarshallingException  {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    ReferrerRequest referrerRequest = ReferrerRequest.builder()
            .build();
    SAMLMetadata result = metadataService.addReferrer(loggedInUser, referrerRequest, false);
  }

  @Test(expected = IllegalArgumentException.class)
  public void addReferrerEx3() throws IOException, UnmarshallingException  {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    ReferrerRequest referrerRequest = ReferrerRequest.builder().referrerHostList(Collections.emptyList())
            .build();
    SAMLMetadata result = metadataService.addReferrer(loggedInUser, referrerRequest, false);
  }

  @Test(expected = IllegalArgumentException.class)
  public void addReferrerEx4() throws IOException, UnmarshallingException  {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    ReferrerRequest referrerRequest = ReferrerRequest.builder().referrerHostList(Arrays.asList(""))
            .build();
    SAMLMetadata result = metadataService.addReferrer(loggedInUser, referrerRequest, false);
  }

  @Test(expected = IllegalArgumentException.class)
  public void addReferrerEx5() throws IOException, UnmarshallingException  {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    ReferrerRequest referrerRequest = ReferrerRequest.builder().referrerHostList(Arrays.asList("    ", "test"))
            .build();
    SAMLMetadata result = metadataService.addReferrer(loggedInUser, referrerRequest, false);
  }

  @Test(expected = NotFoundException.class)
  public void addReferrerEx6() throws IOException, UnmarshallingException  {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    SAMLMetadata samlMetadata = getTestSAMLMetadata();
    ReferrerRequest referrerRequest = ReferrerRequest.builder()
            .entityId("NotFound")
            .referrerHostList(Arrays.asList("e2open.com", "cloudlogistics.com"))
            .build();
    SAMLMetadata result = metadataService.addReferrer(loggedInUser, referrerRequest, false);
  }


  private SAMLMetadata getTestSAMLMetadata() throws IOException, UnmarshallingException {
    String metadataXml = ResourceHelper.getResourceAsString("sso/saml/idp/Inttra.Idp.Metadata.xml");
    EntityDescriptor entityDescriptor = MetadataHelper.unmarshallMetdata(metadataXml);
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    return SAMLMetadata.builder()
            .entityId(entityDescriptor.getEntityID())
            .activeFlag(true)
            .referrerHostList(null)
            .audit(new Audit(loggedInUser))
            .entityDescriptor(metadataXml)
            .entityDescriptorType(EntityDescriptorType.IDP)
            .build();

  }
}
