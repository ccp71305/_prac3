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
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.GLVParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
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

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
    public void testGetEntitlementsByEdiIdIsEmpty(){
        networkParticipantService.getEntitlementsByEdiId("");
    }
    @Test(expected = IllegalArgumentException.class)
    public void testGetEntitlementsByEdiIdIsAlphanumeric(){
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


}
