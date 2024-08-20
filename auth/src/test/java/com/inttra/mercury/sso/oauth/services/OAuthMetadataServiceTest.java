package com.inttra.mercury.sso.oauth.services;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.security.Encryptor;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.sso.oauth.model.ProviderUpdateRequest;
import com.inttra.mercury.sso.oauth.model.ReferrerRequest;
import com.inttra.mercury.sso.oauth.persistence.OAuthMetadataDao;
import com.inttra.mercury.util.ResourceHelper;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import net.minidev.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class OAuthMetadataServiceTest {

    private Encryptor encryptor;
    private HostEvaluationService hostEvaluationService;
    private OAuthMetadataDao metadataDao;
    private OAuthMetadataService oAuthMetadataService;

    private SecurityContext securityContext;

    @Before
    public void setUp() throws Exception {
      metadataDao = mock(OAuthMetadataDao.class);
      hostEvaluationService = mock(HostEvaluationService.class);
      encryptor = new Encryptor(UUID.randomUUID().toString(), UUID.randomUUID().toString());

      oAuthMetadataService = new OAuthMetadataService(metadataDao, hostEvaluationService, encryptor);
      securityContext = mock(SecurityContext.class);
      when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
              .firstName("Test").surName("User")
              .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
              .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
              .build());

    }

    @Test
    public void createOrUpdateStaticMetadata() throws IOException {
      String testProviderMetadataJson = ResourceHelper.getResourceAsString("sso/oauth/metadata/provider/metadata_google.json");
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      when(metadataDao.save(any(OAuthMetadata.class)))
          .thenAnswer(
              new Answer<OAuthMetadata>() {
                @Override
                public OAuthMetadata answer(InvocationOnMock invocation) throws Throwable {
                  OAuthMetadata oAuthMetadata = (OAuthMetadata) invocation.getArgument(0);
                  Assert.assertNotNull(oAuthMetadata);
                  Assert.assertNotNull(oAuthMetadata.getOidcMetadata());
                  Assert.assertEquals(OAuthMetadataType.PROVIDER.name(), oAuthMetadata.getMetadataType());
                  Assert.assertFalse(Strings.isNullOrEmpty(oAuthMetadata.getId()));
                  Assert.assertNotNull(oAuthMetadata.getAudit());
                  Assert.assertTrue(oAuthMetadata.getActiveFlag());
                  Assert.assertFalse(oAuthMetadata.getIsDynamic());
                  return oAuthMetadata;
                }
              });
      OAuthMetadata oAuthMetadata = oAuthMetadataService.createOrUpdateStaticMetadata(loggedInUser, testProviderMetadataJson, OAuthMetadataType.PROVIDER.name());
      Assert.assertNotNull(oAuthMetadata);
      verify(metadataDao, times(1)).findOne(any());
      verify(metadataDao, times(1)).save(any(OAuthMetadata.class));
      verifyNoMoreInteractions(metadataDao, hostEvaluationService);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createOrUpdateStaticMetadataEx() throws IOException {
      String testProviderMetadataJson = ResourceHelper.getResourceAsString("sso/oauth/metadata/provider/metadata_google.json");
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      OAuthMetadata oAuthMetadata = oAuthMetadataService.createOrUpdateStaticMetadata(loggedInUser, testProviderMetadataJson, "invalidtype");
    }

    @Test(expected = IllegalArgumentException.class)
    public void createOrUpdateStaticMetadataEx2() {
      String testProviderMetadataJson = "{\"key\": \"invalid\"}";
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      OAuthMetadata oAuthMetadata = oAuthMetadataService.createOrUpdateStaticMetadata(loggedInUser, testProviderMetadataJson, OAuthMetadataType.PROVIDER.name());
    }

    @Test
    public void createOrUpdateDynamicMetadata() {
      String issuerPayload = "{ \"issuer\" : \"https://accounts.google.com\"}";
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();

      when(metadataDao.save(any(OAuthMetadata.class)))
              .thenAnswer(
                      new Answer<OAuthMetadata>() {
                        @Override
                        public OAuthMetadata answer(InvocationOnMock invocation) throws Throwable {
                          OAuthMetadata oAuthMetadata = (OAuthMetadata) invocation.getArgument(0);
                          Assert.assertNotNull(oAuthMetadata);
                          Assert.assertNull(oAuthMetadata.getOidcMetadata());
                          Assert.assertEquals(OAuthMetadataType.PROVIDER.name(), oAuthMetadata.getMetadataType());
                          Assert.assertFalse(Strings.isNullOrEmpty(oAuthMetadata.getId()));
                          Assert.assertNotNull(oAuthMetadata.getAudit());
                          Assert.assertTrue(oAuthMetadata.getActiveFlag());
                          Assert.assertTrue(oAuthMetadata.getIsDynamic());
                          return oAuthMetadata;
                        }
                      });
      OAuthMetadata oAuthMetadata = oAuthMetadataService.createOrUpdateDynamicMetadataForProvider(loggedInUser, issuerPayload);
      Assert.assertNotNull(oAuthMetadata);
      verify(metadataDao, times(1)).findOne(any());
      verify(metadataDao, times(1)).save(any(OAuthMetadata.class));
      verifyNoMoreInteractions(metadataDao, hostEvaluationService);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createOrUpdateDynamicMetadataEx() throws IOException {
      String issuerPayload = "";
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      OAuthMetadata oAuthMetadata = oAuthMetadataService.createOrUpdateDynamicMetadataForProvider(loggedInUser, issuerPayload);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createOrUpdateDynamicMetadataEx2() throws IOException {
      String issuerPayload = "{ \"issuer\" : \"\"}";
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      OAuthMetadata oAuthMetadata = oAuthMetadataService.createOrUpdateDynamicMetadataForProvider(loggedInUser, issuerPayload);
    }

    @Test
    public void get() throws Exception {
      String id = "https://accounts.provider.com";
      OAuthMetadata oAuthMetadata = OAuthMetadata.builder()
              .id(id)
              .metadataType(OAuthMetadataType.PROVIDER)
              .build();
      OAuthMetadata expectedOAuthMetadata = getTestOAuthMetadata();
      when(metadataDao.findOne(oAuthMetadata)).thenReturn(Optional.ofNullable(expectedOAuthMetadata));
      OAuthMetadata actualOAuthMetadata = oAuthMetadataService.get(id, OAuthMetadataType.PROVIDER.name());
      Assert.assertNotNull(actualOAuthMetadata);
      Assert.assertEquals(expectedOAuthMetadata, actualOAuthMetadata);
      verify(metadataDao, times(1)).findOne(any(OAuthMetadata.class));
      verifyNoMoreInteractions(metadataDao);
    }

    @Test(expected = NotFoundException.class)
    public void getEx() throws Exception {
      String id = "https://accounts.provider.com";
      OAuthMetadata actualOAuthMetadata = oAuthMetadataService.get(id, OAuthMetadataType.PROVIDER.name());
    }

    @Test(expected = IllegalArgumentException.class)
    public void getEx2() throws Exception {
      String id = "";
      OAuthMetadata actualOAuthMetadata = oAuthMetadataService.get(id, OAuthMetadataType.PROVIDER.name());
    }

    @Test
    public void addReferrer() throws Exception{
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      String id = "https://accounts.provider.com";
      OAuthMetadata expectedOAuthMetadata = getTestOAuthMetadata();
      ReferrerRequest referrerRequest = ReferrerRequest.builder()
              .id(id)
              .metadataType(OAuthMetadataType.PROVIDER)
              .referrerHostList(Arrays.asList("google.com", "oauth.com"))
              .build();
      when(metadataDao.findOne(any(OAuthMetadata.class)))
              .thenReturn(Optional.ofNullable(expectedOAuthMetadata));
      when(metadataDao.update(any(OAuthMetadata.class))).thenAnswer(new Answer<OAuthMetadata>() {
        @Override
        public OAuthMetadata answer(InvocationOnMock invocation) throws Throwable {
          OAuthMetadata oAuthMetadata = (OAuthMetadata) invocation.getArgument(0);
          Assert.assertNotNull(oAuthMetadata);
          Assert.assertNotNull(oAuthMetadata.getReferrerHostList());
          Assert.assertEquals(2, oAuthMetadata.getReferrerHostList().size());
          Assert.assertTrue(oAuthMetadata.getReferrerHostList().contains("google.com"));
          Assert.assertTrue(oAuthMetadata.getReferrerHostList().contains("oauth.com"));
          Assert.assertNotNull(oAuthMetadata.getAudit().getLastModifiedDateUtc());
          Assert.assertNotNull(oAuthMetadata.getAudit().getLastModifiedById());
          return oAuthMetadata;
        }
      });
      OAuthMetadata oAuthMetadataResponse = oAuthMetadataService.addReferrer(loggedInUser, referrerRequest, true);
      Assert.assertNotNull(oAuthMetadataResponse);
      verify(metadataDao, times(3)).findOne(any(OAuthMetadata.class));
      verify(metadataDao, times(1)).update(any(OAuthMetadata.class));
      verifyNoMoreInteractions(metadataDao);
    }

    @Test
    public void addAuthenticationProviderName() throws Exception {
        String id = "https://accounts.provider.com";
        OAuthMetadata oAuthMetadata = getTestOAuthMetadata();
        ProviderUpdateRequest providerUpdateRequest = ProviderUpdateRequest.builder()
                .id(id)
                .metadataType(OAuthMetadataType.PROVIDER)
                .providerName("E2OPEN")
                .build();
        executeAddAuthenticationProviderFunc(Optional.of(oAuthMetadata), Optional.empty(), providerUpdateRequest);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addAuthenticationProviderNameEx1() throws Exception {
        String id = "https://accounts.provider.com";
        OAuthMetadata oAuthMetadata = getTestOAuthMetadata();
        ProviderUpdateRequest providerUpdateRequest = ProviderUpdateRequest.builder()
                .id(id)
                .metadataType(OAuthMetadataType.PROVIDER)
                .build();
        executeAddAuthenticationProviderFunc(Optional.of(oAuthMetadata),Optional.empty() , providerUpdateRequest);
    }

    @Test(expected = NotFoundException.class)
    public void addAuthenticationProviderNameEx2() {
        String id = "https://accounts.provider.com";
        ProviderUpdateRequest providerUpdateRequest = ProviderUpdateRequest.builder()
                .id(id)
                .metadataType(OAuthMetadataType.PROVIDER)
                .providerName("E2OPEN")
                .build();
        executeAddAuthenticationProviderFunc(Optional.empty(), Optional.empty(), providerUpdateRequest);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addAuthenticationProviderNameEx3() {
        ProviderUpdateRequest providerUpdateRequest = ProviderUpdateRequest.builder()
                .providerName("E2OPEN")
                .build();
        executeAddAuthenticationProviderFunc(Optional.empty(), Optional.empty(), providerUpdateRequest);
    }

    @Test(expected = BadRequestException.class)
    public void addAuthenticationProviderNameEx4() throws Exception {
        String id = "https://accounts.provider.com";
        OAuthMetadata oAuthMetadata = getTestOAuthMetadata();
        ProviderUpdateRequest providerUpdateRequest = ProviderUpdateRequest.builder()
                .id(id)
                .metadataType(OAuthMetadataType.PROVIDER)
                .providerName("E2OPEN")
                .build();
        executeAddAuthenticationProviderFunc(Optional.empty(), Optional.of(oAuthMetadata), providerUpdateRequest);
    }

    @Test(expected = ForbiddenException.class)
    public void addAuthenticationProviderNameEx5() throws Exception {
        String id = "https://accounts.provider.com";
        OAuthMetadata oAuthMetadata = getTestOAuthMetadata();
        oAuthMetadata.setMetadataType(OAuthMetadataType.CLIENT.name());
        ProviderUpdateRequest providerUpdateRequest = ProviderUpdateRequest.builder()
                .id(id)
                .metadataType(OAuthMetadataType.PROVIDER)
                .providerName("E2OPEN")
                .build();
        executeAddAuthenticationProviderFunc(Optional.of(oAuthMetadata),Optional.empty() , providerUpdateRequest);
    }

    private void executeAddAuthenticationProviderFunc(Optional<OAuthMetadata> oAuthMetadataByIdType, Optional<OAuthMetadata> oAuthMetadataByProviderName, ProviderUpdateRequest providerUpdateRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        when(metadataDao.findOne(any(OAuthMetadata.class))).thenReturn(oAuthMetadataByIdType);
        when(metadataDao.findByAuthenticationProviderName(anyString())).thenReturn(oAuthMetadataByProviderName);
        when(metadataDao.update(any(OAuthMetadata.class))).thenAnswer(new Answer<OAuthMetadata>() {
            @Override
            public OAuthMetadata answer(InvocationOnMock invocation) throws Throwable {
                OAuthMetadata oAuthMetadata = (OAuthMetadata) invocation.getArgument(0);
                Assert.assertNotNull(oAuthMetadata);
                Assert.assertFalse(Strings.isNullOrEmpty(oAuthMetadata.getAuthenticationProviderName()));
                Assert.assertEquals(providerUpdateRequest.getProviderName(), oAuthMetadata.getAuthenticationProviderName());
                Assert.assertNotNull(oAuthMetadata.getAudit().getLastModifiedDateUtc());
                Assert.assertNotNull(oAuthMetadata.getAudit().getLastModifiedById());
                return oAuthMetadata;
            }
        });
        OAuthMetadata oAuthMetadataResponse = oAuthMetadataService.addOrUpdateAuthenticationProviderName(loggedInUser, providerUpdateRequest);
        Assert.assertNotNull(oAuthMetadataResponse);
        verify(metadataDao, times(3)).findOne(any(OAuthMetadata.class));
        verify(metadataDao, times(1)).update(any(OAuthMetadata.class));
        verify(metadataDao, times(1)).findByAuthenticationProviderName(providerUpdateRequest.getProviderName());
        verifyNoMoreInteractions(metadataDao);
    }

    @Test
    public void addClientInfo() throws Exception {
      String testClientId = "TestClientId";
      String testClientSecret = "TestPassword";
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      String id = "https://accounts.provider.com";
      OAuthMetadata expectedOAuthMetadata = getTestOAuthMetadata();
      OAuthClientInfo clientInfo = OAuthClientInfo.builder()
              .clientId(testClientId)
              .clientSecret(testClientSecret)
              .build();
      when(metadataDao.findOne(any(OAuthMetadata.class)))
              .thenReturn(Optional.ofNullable(expectedOAuthMetadata));

      when(metadataDao.update(any(OAuthMetadata.class))).thenAnswer(new Answer<OAuthMetadata>() {
        @Override
        public OAuthMetadata answer(InvocationOnMock invocation) throws Throwable {
          OAuthMetadata oAuthMetadata = (OAuthMetadata) invocation.getArgument(0);
          Assert.assertNotNull(oAuthMetadata);
          Assert.assertNotNull(oAuthMetadata.getClientInfo());
          Assert.assertEquals(testClientId, oAuthMetadata.getClientInfo().getClientId());
          Assert.assertEquals(testClientSecret, encryptor.decrypt(oAuthMetadata.getClientInfo().getClientSecret()));
          Assert.assertNotNull(oAuthMetadata.getAudit().getLastModifiedDateUtc());
          Assert.assertNotNull(oAuthMetadata.getAudit().getLastModifiedById());
          return oAuthMetadata;
        }
      });
      OAuthMetadata oAuthMetadataResponse = oAuthMetadataService.addClientInfo(loggedInUser, clientInfo, id, OAuthMetadataType.PROVIDER.name());
      Assert.assertNotNull(oAuthMetadataResponse);
      verify(metadataDao, times(2)).findOne(any(OAuthMetadata.class));
      verify(metadataDao, times(1)).update(any(OAuthMetadata.class));
      verifyNoMoreInteractions(metadataDao);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addClientInfoEx() {
      String testClientId = "TestClientId";
      String testClientSecret = "TestPassword";
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      String id = "https://accounts.provider.com";
      OAuthClientInfo clientInfo = OAuthClientInfo.builder()
              .clientId(testClientId)
              .clientSecret(testClientSecret)
              .build();
      OAuthMetadata oAuthMetadataResponse = oAuthMetadataService.addClientInfo(loggedInUser, clientInfo, id, OAuthMetadataType.CLIENT.name());
    }

    @Test
    public void getClientInfo() throws Exception {
      String testClientId = "TestClientId";
      String testClientSecret = "TestPassword";
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      String id = "https://accounts.provider.com";
      OAuthMetadata expectedOAuthMetadata = getTestOAuthMetadata();
      OAuthClientInfo clientInfo = OAuthClientInfo.builder()
              .clientId(testClientId)
              .clientSecret(encryptor.encrypt(testClientSecret))
              .build();
      expectedOAuthMetadata.setClientInfo(clientInfo);
      when(metadataDao.findOne(any(OAuthMetadata.class)))
              .thenReturn(Optional.ofNullable(expectedOAuthMetadata));
      OAuthClientInfo actualClientInfo = oAuthMetadataService.getClientInfo(id, OAuthMetadataType.PROVIDER.name());
      Assert.assertNotNull(actualClientInfo);
      Assert.assertEquals(testClientId, actualClientInfo.getClientId());
      Assert.assertEquals(testClientSecret, actualClientInfo.getClientSecret());
      verify(metadataDao, times(1)).findOne(any(OAuthMetadata.class));
    }

    @Test
    public void updateStatus() throws Exception {
      boolean activate = false;
      InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
      String id = "https://accounts.provider.com";
      OAuthMetadata expectedOAuthMetadata = getTestOAuthMetadata();
      when(metadataDao.findOne(any(OAuthMetadata.class)))
              .thenReturn(Optional.ofNullable(expectedOAuthMetadata));
      when(metadataDao.update(any(OAuthMetadata.class))).thenAnswer(new Answer<OAuthMetadata>() {
        @Override
        public OAuthMetadata answer(InvocationOnMock invocation) throws Throwable {
          OAuthMetadata oAuthMetadata = (OAuthMetadata) invocation.getArgument(0);
          Assert.assertNotNull(oAuthMetadata);
          Assert.assertEquals(activate, oAuthMetadata.getActiveFlag());
          Assert.assertNotNull(oAuthMetadata.getAudit().getLastModifiedDateUtc());
          Assert.assertNotNull(oAuthMetadata.getAudit().getLastModifiedById());
          return oAuthMetadata;
        }
      });
      OAuthMetadata oAuthMetadataResponse = oAuthMetadataService.updateStatus(loggedInUser, id, OAuthMetadataType.PROVIDER.name(), activate);
      Assert.assertNotNull(oAuthMetadataResponse);
      verify(metadataDao, times(2)).findOne(any(OAuthMetadata.class));
      verify(metadataDao, times(1)).update(any(OAuthMetadata.class));
      verifyNoMoreInteractions(metadataDao);
    }

    private OAuthMetadata getTestOAuthMetadata() throws Exception {
      String testProviderMetadataJson = ResourceHelper.getResourceAsString("sso/oauth/metadata/provider/metadata_google.json");
      JSONObject metadata = OAuthUtils.getJsonParser().parse(testProviderMetadataJson, JSONObject.class);
      return OAuthMetadata.builder()
              .id(OAuthUtils.parseOIDCProviderMetadata(metadata).getIssuer().getValue())
              .metadataType(OAuthMetadataType.PROVIDER)
              .activeFlag(true)
              .audit(new Audit((InttraPrincipal) securityContext.getUserPrincipal()))
              .oidcMetadata(metadata)
              .isDynamic(false)
              .build();
    }
}
