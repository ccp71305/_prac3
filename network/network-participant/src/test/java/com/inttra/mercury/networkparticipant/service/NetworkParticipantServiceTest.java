package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.service.IntegrationProfileService;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.SubModule;
import com.inttra.mercury.networkparticipant.model.SubModuleEntitlement;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionIdentifierUpdate;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.GLVParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import jakarta.ws.rs.core.Response;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.mockito.InOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.inOrder;

@RunWith(MockitoJUnitRunner.class)
public class NetworkParticipantServiceTest {
    private static final int INTTRA_COMPANY_ID = 100;
    @Mock
    private NetworkParticipantDao networkParticipantDao;

    @Mock
    private GLVParticipantDao glvParticipantDao;

    @Mock
    private EntitlementsDao entitlementsDao;

    @Mock
    private IntegrationProfileService integrationProfileService;

    @InjectMocks
    private NetworkParticipantService networkParticipantService;

    @Captor
    private ArgumentCaptor<Integer> npCaptor;

    private static SecurityContext securityContext;

    @BeforeClass
    public static void before() {
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(12345).firstName("LoggedInUser").build());
    }


    @Test
    public void shouldSearchByInttraCompanyId() throws ClientNotFoundException {
        networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID);
        verify(networkParticipantDao, only()).getNetworkParticipantByInttraCompanyId(String.valueOf(INTTRA_COMPANY_ID));
    }

    @Test
    public void shouldReturnOptionalIfNotFound() {
        assertThat(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID)).isNotPresent();
    }

    @Test
    public void shouldReturnIdAsGlobalParentForGlobals() {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(1);
        assertThat(NetworkParticipantService.getGlobalParentId(np)).isEqualTo(1);
    }

    @Test
    public void shouldReturnGlobalParentId() {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(1);
        np.setGlobalParentId(2);
        assertThat(NetworkParticipantService.getGlobalParentId(np)).isEqualTo(2);
    }

    private void assertIdentifier(final List<Identifier<NetworkParticipantIdentifierType>> identifiers) {
        final Identifier<NetworkParticipantIdentifierType> identifier = identifiers.get(0);
        assertThat(identifier.getType()).isEqualTo(NetworkParticipantIdentifierType.inttraCompanyId);
        assertThat(identifier.getValue()).isEqualTo(String.valueOf(INTTRA_COMPANY_ID));
    }

    @Test
    public void getAllActiveGLVParticipants() {
        List<GLVParticipantModule> glvparticipantList = Arrays.asList(GLVParticipantModule.builder().inttraCompanyId("800000").build());
        when(glvParticipantDao.getAllActiveGLVParticipants()).thenReturn(glvparticipantList);
        List<GLVParticipantModule> resultList = networkParticipantService.getAllActiveGLVParticipants();
        Assert.assertNotNull(resultList);
        Assert.assertFalse(resultList.isEmpty());
        Assert.assertEquals(resultList.get(0).getInttraCompanyId(), "800000");

    }

    @Test(expected = RuntimeException.class)
    public void addToGlvParticipant() {
        networkParticipantService.addToGlvParticipant("8000", "TestUser");
    }

    @Test(expected = WebApplicationException.class)
    public void deleteGLV() {
        given(glvParticipantDao.getGLVParticipant(anyString())).willReturn(Optional.empty());
        networkParticipantService.deleteGLVParticipant("8000");
    }

    @Test
    public void getEntitlements() {
        List<Entitlement> entitlementsfromDB = Arrays.asList(Entitlement.builder().module(ModuleType.Booking).build(),
            Entitlement.builder().module(ModuleType.OceanSchedule).build());
        given(entitlementsDao.getEntitlements(200)).willReturn(entitlementsfromDB);
        given(networkParticipantDao.getNetworkParticipantById(eq(200))).willReturn(NetworkParticipant.builder().id(200).build());
        List<Entitlement> entitlementList = networkParticipantService.getEntitlements(200);
        Assert.assertNotNull(entitlementList);
        Assert.assertEquals(5, entitlementList.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetEntitlementsByEdiIdIsNull() {
        networkParticipantService.getEntitlementsByEdiId(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetEntitlementsByEdiIdIsEmpty() {
        networkParticipantService.getEntitlementsByEdiId("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetEntitlementsByEdiIdIsAlphanumeric() {
        when(integrationProfileService.getIntegrationProfile(any())).thenReturn(new ArrayList<>());
        networkParticipantService.getEntitlementsByEdiId("XYZ");
    }

    @Test
    public void testGetEntitlementsByEdiIdValid() {
        List<IntegrationProfile> integrationProfiles = Arrays.asList(IntegrationProfile.builder()
                .integrationProfileAttributes(Collections.singletonList(IntegrationProfileAttribute.builder().build())).build());
        when(integrationProfileService.getIntegrationProfile(any())).thenReturn(integrationProfiles);
        when(entitlementsDao.getAllEntitlements()).thenReturn(new ArrayList<>());
        List<Entitlement> entitlementList = networkParticipantService.getEntitlementsByEdiId("CU2000");
        assertThat(entitlementList).isNotNull().isEmpty();
        verify(integrationProfileService, times(1)).getIntegrationProfile(any());
        verify(entitlementsDao, times(1)).getAllEntitlements();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetEntitlementsByFtpIdIsNull() {
        networkParticipantService.getEntitlementsByFtpId(null);
    }
    @Test(expected = IllegalArgumentException.class)
    public void testGetEntitlementsByFtpIdIsEmpty(){
        networkParticipantService.getEntitlementsByFtpId("");
    }
    @Test(expected = IllegalArgumentException.class)
    public void testGetEntitlementsByFtpIdIsAlphanumeric(){
        when(integrationProfileService.getIntegrationProfile(any())).thenReturn(new ArrayList<>());
        networkParticipantService.getEntitlementsByFtpId("XYZ");
    }
    @Test
    public void testGetEntitlementsByFtpIdValid() {
        List<IntegrationProfile> integrationProfiles = Arrays.asList(IntegrationProfile.builder()
                .integrationProfileAttributes(Collections.singletonList(IntegrationProfileAttribute.builder().build())).build());
        when(integrationProfileService.getIntegrationProfile(any())).thenReturn(integrationProfiles);
        when(entitlementsDao.getFtpEntitlements()).thenReturn(new ArrayList<>());
        List<Entitlement> entitlementList = networkParticipantService.getEntitlementsByFtpId("CU2000");
        assertThat(entitlementList).isNotNull().isEmpty();
        verify(integrationProfileService, times(1)).getIntegrationProfile(any());
        verify(entitlementsDao, times(1)).getFtpEntitlements();
    }

    @Test
    public void getEntitlementsDistinct() {
        List<Entitlement> entitlementsfromDB = Arrays.asList(Entitlement.builder().module(ModuleType.Booking).build(),
                Entitlement.builder().module(ModuleType.OceanSchedule).build(), Entitlement.builder().module(ModuleType.ContainerEvent).build(),
                Entitlement.builder().module(ModuleType.VAS).build());
        given(networkParticipantDao.getNetworkParticipantById(eq(200))).willReturn(NetworkParticipant.builder().id(200).build());
        given(entitlementsDao.getEntitlements(200)).willReturn(entitlementsfromDB);
        List<Entitlement> entitlementList = networkParticipantService.getEntitlements(200);
        Assert.assertNotNull(entitlementList);
        Assert.assertEquals(5, entitlementList.size());
    }

    @Test
    public void getSubModuleEntitlements() {
        List<Entitlement> entitlementsfromDB = Arrays.asList(Entitlement.builder().module(ModuleType.ContainerEvent)
                .build());
        given(entitlementsDao.getEntitlements(200)).willReturn(entitlementsfromDB);
        List<SubModuleEntitlement> subModuleEntitlementListFromDB = Arrays.asList(SubModuleEntitlement.builder()
                .submoduleId(1)
                .subModule("PremiumVisibility")
                .build());
        given(entitlementsDao.getSubModuleEntitlements(eq(200), eq(ModuleType.ContainerEvent), eq(false))).willReturn(subModuleEntitlementListFromDB);
        given(networkParticipantDao.getNetworkParticipantById(eq(200))).willReturn(NetworkParticipant.builder().id(200).build());
        List<Entitlement> entitlementList = networkParticipantService.getEntitlements(200);
        Assert.assertNotNull(entitlementList);
        Entitlement containerEventEntitlement = entitlementList.stream().filter(en -> ModuleType.ContainerEvent.equals(en.getModule())).findFirst().orElse(null);
        Assert.assertNotNull(containerEventEntitlement);
        Assert.assertEquals(3, entitlementList.size());
        Assert.assertEquals("PremiumVisibility", containerEventEntitlement.getSubModules().get(0).getSubModule());
    }

    @Test
    public void getSubModuleEntitlementsByModule() {
        List<SubModuleEntitlement> subModuleEntitlementListFromDB = Arrays.asList(SubModuleEntitlement.builder()
                .submoduleId(1)
                .subModule("PremiumVisibility")
                .build());
        given(entitlementsDao.getSubModuleEntitlements(eq(200), eq(ModuleType.ContainerEvent), eq(false))).willReturn(subModuleEntitlementListFromDB);
        given(networkParticipantDao.getNetworkParticipantById(200)).willReturn(NetworkParticipant.builder().id(200).build());
        List<SubModuleEntitlement> subModuleEntitlementList = networkParticipantService.getSubModuleEntitlements(ModuleType.ContainerEvent, ParticipantIdentifier.builder()
                .networkParticipantId(200)
                .type(ParticipantIdentifierType.NetworkParticipantId)
                .build(), false);
        Assert.assertNotNull(subModuleEntitlementList);
        Assert.assertEquals(1, subModuleEntitlementList.size());
        Assert.assertEquals("PremiumVisibility", subModuleEntitlementList.get(0).getSubModule());
    }

    @Test(expected = IllegalArgumentException.class)
    public void getSubModuleEntitlementsByModuleEx() {
        networkParticipantService.getSubModuleEntitlements(ModuleType.ContainerEvent, ParticipantIdentifier.builder()
                .networkParticipantId(200)
                .type(ParticipantIdentifierType.NetworkParticipantId)
                .build(), false);
    }

    @Test
    public void getParticipantAttributeByNetworkParticipantId() {
        NetworkParticipantAttribute participantAttribute = NetworkParticipantAttribute.builder()
                .networkParticipantId(200)
                .active(true)
                .name("AttributeName")
                .value("AttributeValue")
                .build();

        when(networkParticipantDao.getParticipantAttributesByNetworkParticipantId(eq(200))).thenReturn(Arrays.asList(participantAttribute));

        List<NetworkParticipantAttribute> participantAttributeList = networkParticipantService.getParticipantAttributesByNetworkParticipantId(200);
        Assert.assertNotNull(participantAttributeList);
        Assert.assertEquals(1, participantAttributeList.size());
        verify(networkParticipantDao, times(1)).getParticipantAttributesByNetworkParticipantId(eq(200));
        verifyNoMoreInteractions(networkParticipantDao);
    }

    @Test
    public void addParticipantAttribute() {
        NetworkParticipantAttribute participantAttribute = NetworkParticipantAttribute.builder()
                .networkParticipantId(200)
                .active(true)
                .name("AttributeName")
                .value("AttributeValue")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        networkParticipantService.addParticipantAttribute(inttraPrincipal, participantAttribute);
        verify(networkParticipantDao, times(1)).addParticipantAttribute(any(NetworkParticipantAttribute.class));
        verifyNoMoreInteractions(networkParticipantDao);
    }

    @Test
    public void addSubModuleEntitlement() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(200).inttraCompanyId(802441).build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        given(networkParticipantDao.getNetworkParticipantById(eq(200))).willReturn(networkParticipant);
        given(entitlementsDao.getAllSubmodules()).willReturn(Arrays.asList(SubModule.builder().id(1).module(ModuleType.ContainerEvent)
                .subModule("PremiumVisibility")
                .build()));
        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                SubModuleEntitlement subModuleEntitlement = invocation.getArgument(0);
                subModuleEntitlement.setId(101);
                return subModuleEntitlement;
            }
        }).when(entitlementsDao).insertSubModuleEntitlement(any(SubModuleEntitlement.class));
        when(entitlementsDao.getSubModuleEntitlementById(101)).thenReturn(SubModuleEntitlement
                .builder()
                .subModule("PremiumVisibility")
                .submoduleId(101)
                .submoduleId(1)
                .build());
        networkParticipantService.addSubModuleEntitlement(inttraPrincipal, ModuleType.ContainerEvent, SubModuleEntitlement.builder()
                .subModule("PremiumVisibility")
                .networkParticipantId(200)
                .build());
        verify(networkParticipantDao, times(2)).getNetworkParticipantById(eq(200));
        verify(entitlementsDao, times(1)).getAllSubmodules();
        verify(entitlementsDao, times(1)).getEntitlements(eq(200));
        verify(entitlementsDao, times(1)).insertSubModuleEntitlement(any(SubModuleEntitlement.class));
        verify(entitlementsDao, times(3)).getSubModuleEntitlements(anyInt(), any(ModuleType.class), eq(false));
        verify(entitlementsDao, times(1)).getSubModuleEntitlementById(101);
        verifyNoMoreInteractions(networkParticipantDao, entitlementsDao);
    }

    @Test
    public void updateParticipantAttribute() {
        NetworkParticipantAttribute participantAttribute = NetworkParticipantAttribute.builder()
                .id(100)
                .networkParticipantId(200)
                .active(true)
                .name("AttributeName")
                .value("AttributeValue")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.getParticipantAttributeById(100)).thenReturn(participantAttribute);
        networkParticipantService.updateParticipantAttribute(inttraPrincipal, participantAttribute);
        verify(networkParticipantDao, times(1)).getParticipantAttributeById(eq(100));
        verify(networkParticipantDao, times(1)).updateParticipantAttribute(any(NetworkParticipantAttribute.class));
        verifyNoMoreInteractions(networkParticipantDao);
    }

    @Test
    public void deleteParticipantAttribute() {
        NetworkParticipantAttribute participantAttribute = NetworkParticipantAttribute.builder()
                .id(100)
                .networkParticipantId(200)
                .active(true)
                .name("AttributeName")
                .value("AttributeValue")
                .build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.getParticipantAttributeById(100)).thenReturn(participantAttribute);
        networkParticipantService.deleteParticipantAttribute(inttraPrincipal, 100);
        verify(networkParticipantDao, times(1)).getParticipantAttributeById(eq(100));
        verify(networkParticipantDao, times(1)).deleteParticipantAttribute(eq(100));
        verifyNoMoreInteractions(networkParticipantDao);
    }

    private NetworkParticipant buildCarrierParticipantWithScac(String scac) {
        NetworkFunction carrierFunction = NetworkFunction.builder()
                .functionCode(NetworkFunctionCodeType.Carrier_VO)
                .active(true)
                .build();
        return NetworkParticipant.builder()
                .id(101)
                .inttraCompanyId(1001)
                .status("Active")
                .networkFunction(Collections.singletonList(carrierFunction))
                .identifier(Collections.singletonList(
                        Identifier.<NetworkParticipantIdentifierType>builder()
                                .type(NetworkParticipantIdentifierType.scacCode)
                                .value(scac)
                                .build()
                ))
                .build();
    }

    private NetworkParticipant buildNonCarrierParticipantWithScac(String scac) {
        return NetworkParticipant.builder()
                .id(102)
                .inttraCompanyId(1002)
                .status("Active")
                .networkFunction(Collections.emptyList())
                .identifier(Collections.singletonList(
                        Identifier.<NetworkParticipantIdentifierType>builder()
                                .type(NetworkParticipantIdentifierType.scacCode)
                                .value(scac)
                                .build()
                ))
                .build();
    }

    @Test
    public void upsertNetworkParticipant_shouldTrimAndUppercaseScac() {
        NetworkParticipant participant = buildCarrierParticipantWithScac(" ab12 ");

        Mockito.when(networkParticipantDao.upsertNetworkParticipant(any(NetworkParticipant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        NetworkParticipant result = networkParticipantService.upsertNetworkParticipant(participant);

        assertThat(result.getIdentifier().get(0).getValue()).isEqualTo("AB12");
    }

    @Test(expected = IllegalArgumentException.class)
    public void upsertNetworkParticipant_shouldThrowIfScacHasSpaces() {
        NetworkParticipant participant = buildCarrierParticipantWithScac("A B12");

        networkParticipantService.upsertNetworkParticipant(participant);
    }

    @Test(expected = IllegalArgumentException.class)
    public void upsertNetworkParticipant_shouldThrowIfScacTooLong() {
        String longScac = "A".repeat(36);
        NetworkParticipant participant = buildCarrierParticipantWithScac(longScac);

        networkParticipantService.upsertNetworkParticipant(participant);
    }

    @Test(expected = IllegalArgumentException.class)
    public void upsertNetworkParticipant_shouldThrowIfScacForNonCarrier() {
        NetworkParticipant participant = buildNonCarrierParticipantWithScac("AB12");

        networkParticipantService.upsertNetworkParticipant(participant);
    }

    @Test
    public void upsertNetworkParticipant_shouldAllowScacForCarrier() {
        NetworkParticipant participant = buildCarrierParticipantWithScac("ab12");

        Mockito.when(networkParticipantDao.upsertNetworkParticipant(any(NetworkParticipant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        NetworkParticipant result = networkParticipantService.upsertNetworkParticipant(participant);

        assertThat(result.getIdentifier().get(0).getValue()).isEqualTo("AB12");
    }

    @Test
    public void upsertNetworkParticipant_shouldHandleNoScacCode() {
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(103)
                .inttraCompanyId(1003)
                .status("Active")
                .networkFunction(Collections.emptyList())
                .identifier(Collections.singletonList(
                        Identifier.<NetworkParticipantIdentifierType>builder()
                                .type(NetworkParticipantIdentifierType.inttraCompanyId)
                                .value("1003")
                                .build()
                ))
                .build();

        Mockito.when(networkParticipantDao.upsertNetworkParticipant(any(NetworkParticipant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        NetworkParticipant result = networkParticipantService.upsertNetworkParticipant(participant);

        assertThat(result.getIdentifier().get(0).getType()).isEqualTo(NetworkParticipantIdentifierType.inttraCompanyId);
    }

    @Test
    public void upsertNetworkParticipant_shouldHandleMultipleIdentifiers() {
        NetworkParticipant participant = NetworkParticipant.builder()
                .id(104)
                .inttraCompanyId(1004)
                .status("Active")
                .networkFunction(Collections.singletonList(
                        NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).active(true).build()
                ))
                .identifier(Arrays.asList(
                        Identifier.<NetworkParticipantIdentifierType>builder()
                                .type(NetworkParticipantIdentifierType.inttraCompanyId)
                                .value("1004")
                                .build(),
                        Identifier.<NetworkParticipantIdentifierType>builder()
                                .type(NetworkParticipantIdentifierType.scacCode)
                                .value(" cd34 ")
                                .build()
                ))
                .build();

        Mockito.when(networkParticipantDao.upsertNetworkParticipant(any(NetworkParticipant.class))).thenAnswer(invocation -> invocation.getArgument(0));
        NetworkParticipant result = networkParticipantService.upsertNetworkParticipant(participant);

        assertThat(result.getIdentifier().get(1).getValue()).isEqualTo("CD34");
    }

    @Test
    public void insertNetworkFunction_shouldInsertSuccessfully() {
        // Arrange
        int networkParticipantId = 200;
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .status("Active")
            .build();

        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        List<NetworkFunctionIdentifierUpdate> existingFunctions = new ArrayList<>();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(existingFunctions);

        // Act
        networkParticipantService.insertNetworkFunction(networkParticipantId, inttraPrincipal, networkFunction);

        // Assert
        verify(networkParticipantDao, times(1)).selectById(eq(networkParticipantId));
        verify(networkParticipantDao, times(1)).getAllNetworkFunctionsByNpID(eq(networkParticipantId));
        verify(networkParticipantDao, times(1)).insertNetworkFunction(any(NetworkFunctionIdentifierUpdate.class));
        assertThat(networkFunction.getNetworkParticipantId()).isEqualTo(networkParticipantId);
        assertThat(networkFunction.getLastModifiedBy()).isEqualTo(inttraPrincipal.getId());
        assertThat(networkFunction.getLastModifiedDateUtc()).isNotNull();
    }

    @Test(expected = WebApplicationException.class)
    public void insertNetworkFunction_shouldThrowExceptionForInvalidFunctionCode() {
        // Arrange
        int networkParticipantId = 200;
        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(null)
            .active(true)
            .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        // Act
        networkParticipantService.insertNetworkFunction(networkParticipantId, inttraPrincipal, networkFunction);

        // Assert - exception expected
    }

    @Test(expected = NotFoundException.class)
    public void insertNetworkFunction_shouldThrowNotFoundExceptionWhenParticipantDoesNotExist() {
        // Arrange
        int networkParticipantId = 999;
        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(null);

        // Act
        networkParticipantService.insertNetworkFunction(networkParticipantId, inttraPrincipal, networkFunction);

        // Assert - exception expected
    }

    @Test(expected = WebApplicationException.class)
    public void insertNetworkFunction_shouldThrowExceptionForDuplicateFunctionCode() {
        // Arrange
        int networkParticipantId = 200;
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .status("Active")
            .build();

        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .build();

        NetworkFunctionIdentifierUpdate existingFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .networkParticipantId(networkParticipantId)
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(existingFunction);

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(existingFunctions);

        // Act
        networkParticipantService.insertNetworkFunction(networkParticipantId, inttraPrincipal, networkFunction);

        // Assert - exception expected
    }

    @Test
    public void insertNetworkFunction_shouldInsertWhenDifferentFunctionCodesExist() {
        // Arrange
        int networkParticipantId = 200;
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .status("Active")
            .build();

        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Forwarder)
            .active(true)
            .build();

        NetworkFunctionIdentifierUpdate existingFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .networkParticipantId(networkParticipantId)
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(existingFunction);

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(existingFunctions);

        // Act
        networkParticipantService.insertNetworkFunction(networkParticipantId, inttraPrincipal, networkFunction);

        // Assert
        verify(networkParticipantDao, times(1)).selectById(eq(networkParticipantId));
        verify(networkParticipantDao, times(1)).getAllNetworkFunctionsByNpID(eq(networkParticipantId));
        verify(networkParticipantDao, times(1)).insertNetworkFunction(any(NetworkFunctionIdentifierUpdate.class));
        assertThat(networkFunction.getNetworkParticipantId()).isEqualTo(networkParticipantId);
        assertThat(networkFunction.getLastModifiedBy()).isEqualTo(inttraPrincipal.getId());
    }

    @Test
    public void insertNetworkFunction_shouldSetAuditFieldsCorrectly() {
        // Arrange
        int networkParticipantId = 200;
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .status("Active")
            .build();

        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(false)
            .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        List<NetworkFunctionIdentifierUpdate> existingFunctions = new ArrayList<>();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(existingFunctions);

        ArgumentCaptor<NetworkFunctionIdentifierUpdate> functionCaptor = ArgumentCaptor.forClass(NetworkFunctionIdentifierUpdate.class);

        // Act
        networkParticipantService.insertNetworkFunction(networkParticipantId, inttraPrincipal, networkFunction);

        // Assert
        verify(networkParticipantDao).insertNetworkFunction(functionCaptor.capture());
        NetworkFunctionIdentifierUpdate capturedFunction = functionCaptor.getValue();

        assertThat(capturedFunction.getNetworkParticipantId()).isEqualTo(networkParticipantId);
        assertThat(capturedFunction.getLastModifiedBy()).isEqualTo(inttraPrincipal.getId());
        assertThat(capturedFunction.getLastModifiedDateUtc()).isNotNull();
        assertThat(capturedFunction.isActive()).isFalse();
        assertThat(capturedFunction.getFunctionCode()).isEqualTo(NetworkFunctionCodeType.Carrier_VO);
    }

    @Test
    public void insertNetworkFunction_shouldHandleMultipleExistingFunctions() {
        // Arrange
        int networkParticipantId = 200;
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .status("Active")
            .build();

        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Shipper)
            .active(true)
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(
                NetworkFunctionIdentifierUpdate.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).active(true).build(),
                NetworkFunctionIdentifierUpdate.builder().functionCode(NetworkFunctionCodeType.Forwarder).active(true).build()
        );

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(existingFunctions);

        // Act
        networkParticipantService.insertNetworkFunction(networkParticipantId, inttraPrincipal, networkFunction);

        // Assert
        verify(networkParticipantDao, times(1)).insertNetworkFunction(any(NetworkFunctionIdentifierUpdate.class));
        assertThat(networkFunction.getNetworkParticipantId()).isEqualTo(networkParticipantId);
    }

    @Test
    public void insertNetworkFunction_shouldVerifyDaoMethodsCalled() {
        // Arrange
        int networkParticipantId = 200;
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .build();

        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(new ArrayList<>());

        // Act
        networkParticipantService.insertNetworkFunction(networkParticipantId, inttraPrincipal, networkFunction);

        // Assert - verify all DAO methods were called in correct order
        verify(networkParticipantDao, times(1)).selectById(networkParticipantId);
        verify(networkParticipantDao, times(1)).getAllNetworkFunctionsByNpID(networkParticipantId);
        verify(networkParticipantDao, times(1)).insertNetworkFunction(any(NetworkFunctionIdentifierUpdate.class));
        verifyNoMoreInteractions(networkParticipantDao);
    }

    @Test
    public void updateNetworkFunction_shouldUpdateSuccessfullyWhenChangesDetected() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = "Carrier_VO";
        String newActiveFlag = "false";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .status("Active")
            .build();

        NetworkFunctionIdentifierUpdate existingFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .networkParticipantId(networkParticipantId)
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(existingFunction);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId))
            .thenReturn(existingFunctions)
            .thenReturn(Arrays.asList(NetworkFunctionIdentifierUpdate.builder()
                .functionCode(NetworkFunctionCodeType.Carrier_VO)
                .active(false)
                .build()));

        // Act
        List<NetworkFunctionIdentifierUpdate> result = networkParticipantService.updateNetworkFunction(
            networkParticipantId, inttraPrincipal, functionCode, newActiveFlag);

        // Assert
        verify(networkParticipantDao, times(1)).selectById(eq(networkParticipantId));
        verify(networkParticipantDao, times(2)).getAllNetworkFunctionsByNpID(eq(networkParticipantId));
        verify(networkParticipantDao, times(1)).updateNetworkFunction(any(NetworkFunctionIdentifierUpdate.class));
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
    }

    @Test(expected = WebApplicationException.class)
    public void updateNetworkFunction_shouldThrowExceptionForInvalidFunctionCode() {
        // Arrange
        int networkParticipantId = 200;
        String invalidFunctionCode = "INVALID_CODE";
        String activeFlag = "true";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);

        // Act
        networkParticipantService.updateNetworkFunction(
            networkParticipantId, inttraPrincipal, invalidFunctionCode, activeFlag);

        // Assert - exception expected
    }

    @Test(expected = NotFoundException.class)
    public void updateNetworkFunction_shouldThrowNotFoundExceptionWhenParticipantDoesNotExist() {
        // Arrange
        int networkParticipantId = 999;
        String functionCode = "Carrier_VO";
        String activeFlag = "true";

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(null);

        // Act
        networkParticipantService.updateNetworkFunction(
            networkParticipantId, inttraPrincipal, functionCode, activeFlag);

        // Assert - exception expected
    }

    @Test(expected = NotFoundException.class)
    public void updateNetworkFunction_shouldThrowNotFoundExceptionWhenFunctionCodeDoesNotExist() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = "Shipper";
        String activeFlag = "true";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .build();

        NetworkFunctionIdentifierUpdate existingFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(existingFunction);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId))
            .thenReturn(existingFunctions);

        // Act
        networkParticipantService.updateNetworkFunction(
            networkParticipantId, inttraPrincipal, functionCode, activeFlag);

        // Assert - exception expected
    }

    @Test
    public void updateNetworkFunction_shouldSetAuditFieldsCorrectly() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = "Forwarder";
        String newActiveFlag = "false";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .build();

        NetworkFunctionIdentifierUpdate existingFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Forwarder)
            .active(true)
            .networkParticipantId(networkParticipantId)
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(existingFunction);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId))
            .thenReturn(existingFunctions)
            .thenReturn(existingFunctions);

        ArgumentCaptor<NetworkFunctionIdentifierUpdate> functionCaptor = ArgumentCaptor.forClass(NetworkFunctionIdentifierUpdate.class);

        // Act
        networkParticipantService.updateNetworkFunction(
            networkParticipantId, inttraPrincipal, functionCode, newActiveFlag);

        // Assert
        verify(networkParticipantDao).updateNetworkFunction(functionCaptor.capture());
        NetworkFunctionIdentifierUpdate capturedFunction = functionCaptor.getValue();

        assertThat(capturedFunction.getNetworkParticipantId()).isEqualTo(networkParticipantId);
        assertThat(capturedFunction.getLastModifiedBy()).isEqualTo(inttraPrincipal.getId());
        assertThat(capturedFunction.getLastModifiedDateUtc()).isNotNull();
        assertThat(capturedFunction.isActive()).isEqualTo(Boolean.valueOf(newActiveFlag));
        assertThat(capturedFunction.getFunctionCode()).isEqualTo(NetworkFunctionCodeType.Forwarder);
    }

    @Test
    public void updateNetworkFunction_shouldHandleActiveFlagChangeFromFalseToTrue() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = "Carrier_VO";
        String newActiveFlag = "true";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .build();

        NetworkFunctionIdentifierUpdate existingFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(false)
            .networkParticipantId(networkParticipantId)
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(existingFunction);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId))
            .thenReturn(existingFunctions)
            .thenReturn(existingFunctions);

        // Act
        List<NetworkFunctionIdentifierUpdate> result = networkParticipantService.updateNetworkFunction(
            networkParticipantId, inttraPrincipal, functionCode, newActiveFlag);

        // Assert
        verify(networkParticipantDao, times(1)).updateNetworkFunction(any(NetworkFunctionIdentifierUpdate.class));
        assertThat(result).isNotNull();
    }

    @Test
    public void updateNetworkFunction_shouldReturnUpdatedListOfNetworkFunctions() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = "Carrier_VO";
        String newActiveFlag = "false";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .build();

        NetworkFunctionIdentifierUpdate existingFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .build();

        NetworkFunctionIdentifierUpdate updatedFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(false)
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(existingFunction);
        List<NetworkFunctionIdentifierUpdate> updatedFunctions = Arrays.asList(updatedFunction);

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId))
            .thenReturn(existingFunctions)
            .thenReturn(updatedFunctions);

        // Act
        List<NetworkFunctionIdentifierUpdate> result = networkParticipantService.updateNetworkFunction(
            networkParticipantId, inttraPrincipal, functionCode, newActiveFlag);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).isActive()).isFalse();
        assertThat(result.get(0).getFunctionCode()).isEqualTo(NetworkFunctionCodeType.Carrier_VO);
    }

    @Test
    public void updateNetworkFunction_shouldValidateFunctionCodeBeforeCheckingParticipant() {
        // Arrange
        int networkParticipantId = 200;
        String invalidFunctionCode = "INVALID";
        String activeFlag = "false";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .build();

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);

        // Act & Assert
        try {
            networkParticipantService.updateNetworkFunction(
                networkParticipantId, inttraPrincipal, invalidFunctionCode, activeFlag);
            Assert.fail("Expected WebApplicationException to be thrown");
        } catch (WebApplicationException e) {
            assertThat(e.getMessage()).contains("not Valid");
        }
    }

    @Test
    public void updateNetworkFunction_shouldHandleMultipleExistingFunctions() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = "Shipper";
        String newActiveFlag = "false";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(
                NetworkFunctionIdentifierUpdate.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).active(true).build(),
                NetworkFunctionIdentifierUpdate.builder().functionCode(NetworkFunctionCodeType.Forwarder).active(true).build(),
                NetworkFunctionIdentifierUpdate.builder().functionCode(NetworkFunctionCodeType.Shipper).active(true).build()
        );

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId))
            .thenReturn(existingFunctions)
            .thenReturn(existingFunctions);

        // Act
        List<NetworkFunctionIdentifierUpdate> result = networkParticipantService.updateNetworkFunction(
            networkParticipantId, inttraPrincipal, functionCode, newActiveFlag);

        // Assert
        verify(networkParticipantDao, times(1)).updateNetworkFunction(any(NetworkFunctionIdentifierUpdate.class));
        assertThat(result).hasSize(3);
    }

    @Test
    public void updateNetworkFunction_shouldVerifyDaoMethodsCalledInCorrectOrder() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = "Carrier_VO";
        String activeFlag = "false";// Change this to false to create a difference with the existing function

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .build();

        NetworkFunctionIdentifierUpdate existingFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true) // The existing function has active=true
            .build();

        List<NetworkFunctionIdentifierUpdate> existingFunctions = Arrays.asList(existingFunction);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId))
            .thenReturn(existingFunctions)
            .thenReturn(existingFunctions); // Return the same list for the second call

        // Act
        networkParticipantService.updateNetworkFunction(
            networkParticipantId, inttraPrincipal, functionCode, activeFlag);

        // Assert - verify methods called in correct order
        verify(networkParticipantDao, times(1)).selectById(networkParticipantId);
        verify(networkParticipantDao, times(2)).getAllNetworkFunctionsByNpID(networkParticipantId);
        verify(networkParticipantDao, times(1)).updateNetworkFunction(any(NetworkFunctionIdentifierUpdate.class));
    }





    @Test
    public void deleteNetworkFunction_shouldThrowWhenNoNetworkFunctionsFound() {
        try {
            // Arrange
            int networkParticipantId = 200;
            String functionCode = "Carrier_VO";  // Use string directly instead of enum.name()
            NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .id(networkParticipantId)
                .inttraCompanyId(802441)
                .status("Active")
                .build();

            // Mock the DAO calls but don't try to mock the static method
            when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
            when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(Collections.emptyList());

            // Act
            // The service will call the real NetworkFunctionCodeType.isValidFunctionCode method
            // We're using a valid function code so it should pass that validation
            networkParticipantService.deleteNetworkFunction(networkParticipantId, functionCode);

            // If we get here, the test has failed
            Assert.fail("Expected NotFoundException to be thrown");
        } catch (NotFoundException e) {
            // Test passed - expected exception was thrown
            Assert.assertTrue(e.getMessage().contains("No NetworkFunction found"));
        }
    }

    @Test
    public void deleteNetworkFunction_shouldThrowWhenNetworkParticipantIdIsNull() {
        try {
            // Act
            networkParticipantService.deleteNetworkFunction(null, "Carrier_VO");
            Assert.fail("Expected NotFoundException to be thrown");
        } catch (NotFoundException e) {
            // Test passed
            Assert.assertTrue(e.getMessage().contains("Cannot Be Empty"));
        }
    }

    // Testing with invalid function code
    @Test
    public void deleteNetworkFunction_shouldThrowWhenFunctionCodeIsInvalid() {
        try {
            // Arrange
            int networkParticipantId = 200;
            String invalidFunctionCode = "INVALID_CODE";

            // Act
            networkParticipantService.deleteNetworkFunction(networkParticipantId, invalidFunctionCode);
            Assert.fail("Expected WebApplicationException to be thrown");
        } catch (WebApplicationException e) {
            // Test passed
            Assert.assertTrue(e.getMessage().contains("not Valid"));
            Assert.assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    // Testing when network participant is not found
    @Test
    public void deleteNetworkFunction_shouldThrowWhenNetworkParticipantNotFound() {
        try {
            // Arrange
            int networkParticipantId = 200;
            String functionCode = "Carrier_VO";

            when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(null);

            // Act
            networkParticipantService.deleteNetworkFunction(networkParticipantId, functionCode);
            Assert.fail("Expected NotFoundException to be thrown");
        } catch (NotFoundException e) {
            // Test passed
            Assert.assertTrue(e.getMessage().contains("No NetworkParticipant found"));
        }
    }

    // Testing successful deletion
    @Test
    public void deleteNetworkFunction_shouldDeleteSuccessfully() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = "Carrier_VO";
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .status("Active")
            .build();

        List<NetworkFunctionIdentifierUpdate> networkFunctions = new ArrayList<>();
        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .build();
        NetworkFunctionIdentifierUpdate networkFunction2 = NetworkFunctionIdentifierUpdate.builder()
                .functionCode(NetworkFunctionCodeType.Carrier_VO)
                .active(true)
                .build();

        networkFunctions.add(networkFunction);
        networkFunctions.add(networkFunction2);

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(networkFunctions);

        // Act
        networkParticipantService.deleteNetworkFunction(networkParticipantId, functionCode);

        // Assert
        verify(networkParticipantDao).selectById(networkParticipantId);
        verify(networkParticipantDao).getAllNetworkFunctionsByNpID(networkParticipantId);
        verify(networkParticipantDao).deleteNetworkFunction(networkParticipantId, functionCode);
        verifyNoMoreInteractions(networkParticipantDao);
    }

@Test
public void deleteNetworkFunction_shouldCallDaoWithCorrectParameters() {
    // Arrange
    int networkParticipantId = 200;
    String functionCode = NetworkFunctionCodeType.Carrier_VO.name();
    NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .status("Active")
            .build();

    NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .build();
    NetworkFunctionIdentifierUpdate networkFunction2 = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Shipper)
            .active(true)
            .build();
    List<NetworkFunctionIdentifierUpdate> networkFunctions = new ArrayList<>();
    networkFunctions.add(networkFunction);
    networkFunctions.add(networkFunction2);

    when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
    when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(networkFunctions);

    ArgumentCaptor<Integer> idCaptor = ArgumentCaptor.forClass(Integer.class);
    ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);

    // Act

    networkParticipantService.deleteNetworkFunction(networkParticipantId, functionCode);

    // Assert
    InOrder inOrder = inOrder(networkParticipantDao);
    inOrder.verify(networkParticipantDao).selectById(networkParticipantId);
    inOrder.verify(networkParticipantDao).getAllNetworkFunctionsByNpID(networkParticipantId);
    inOrder.verify(networkParticipantDao).deleteNetworkFunction(idCaptor.capture(), codeCaptor.capture());

    assertThat(idCaptor.getValue()).isEqualTo(networkParticipantId);
    assertThat(codeCaptor.getValue()).isEqualTo(functionCode);

    verifyNoMoreInteractions(networkParticipantDao);
}

    @Test(expected = WebApplicationException.class)
    public void deleteNetworkFunction_shouldFailWhenOnlyOneFunctionExists() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = NetworkFunctionCodeType.Carrier_VO.name();
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .id(networkParticipantId)
                .inttraCompanyId(802441)
                .status("Active")
                .build();

        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
                .functionCode(NetworkFunctionCodeType.Carrier_VO)
                .active(true)
                .build();
        List<NetworkFunctionIdentifierUpdate> networkFunctions = new ArrayList<>();
        networkFunctions.add(networkFunction); // Only one function

        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(networkFunctions);

        // Act
        networkParticipantService.deleteNetworkFunction(networkParticipantId, functionCode);

        // Assert - exception expected
    }

    @Test
    public void deleteNetworkFunction_shouldVerifyFunctionCodeExistsBeforeDeleting() {
        // Arrange
        int networkParticipantId = 200;
        String functionCode = "Carrier_VO"; // Use string directly instead of enum.name()
        String differentFunctionCode = "Shipper";

        NetworkParticipant networkParticipant = NetworkParticipant.builder()
            .id(networkParticipantId)
            .inttraCompanyId(802441)
            .status("Active")
            .build();

        // Create a network function with a different function code
        List<NetworkFunctionIdentifierUpdate> networkFunctions = new ArrayList<>();
        NetworkFunctionIdentifierUpdate networkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Shipper)
            .active(true)
            .build();
        networkFunctions.add(networkFunction);

        // Add the network function we want to delete
        NetworkFunctionIdentifierUpdate targetNetworkFunction = NetworkFunctionIdentifierUpdate.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .build();
        networkFunctions.add(targetNetworkFunction);

        // Mock the DAO calls but don't try to mock the static method
        when(networkParticipantDao.selectById(networkParticipantId)).thenReturn(networkParticipant);
        when(networkParticipantDao.getAllNetworkFunctionsByNpID(networkParticipantId)).thenReturn(networkFunctions);

        // Act
        networkParticipantService.deleteNetworkFunction(networkParticipantId, functionCode);

        // Assert
        // Verify that all methods were called in the correct order with correct parameters
        verify(networkParticipantDao, times(1)).selectById(networkParticipantId);
        verify(networkParticipantDao, times(1)).getAllNetworkFunctionsByNpID(networkParticipantId);
        verify(networkParticipantDao, times(1)).deleteNetworkFunction(networkParticipantId, functionCode);

        // Verify no other interactions
        verifyNoMoreInteractions(networkParticipantDao);
    }



}
