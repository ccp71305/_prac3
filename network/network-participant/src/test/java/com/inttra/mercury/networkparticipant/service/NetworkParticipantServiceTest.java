package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.GLVParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.WebApplicationException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;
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

    @InjectMocks
    private NetworkParticipantService networkParticipantService;

    @Captor
    private ArgumentCaptor<Integer> npCaptor;

    @Test
    public void shouldSearchByInttraCompanyId() throws ClientNotFoundException {
        given(networkParticipantDao.getNetworkParticipant(any(), any(), any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean()))
                .willReturn(Collections.singletonList(new NetworkParticipant()));

        networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID);
        verify(networkParticipantDao, only()).getNetworkParticipant(npCaptor.capture(), any(), any(),
                any(), any(), any(), any(), any(), anyBoolean(), anyBoolean());
        assertThat(npCaptor.getValue()).isEqualTo(INTTRA_COMPANY_ID);
    }

    @Test
    public void shouldReturnOptionalIfNotFound() {
        given(networkParticipantDao.getNetworkParticipant(any(), any(), any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean()))
                .willReturn(Collections.emptyList());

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
        given(networkParticipantDao.getNetworkParticipant(any(), any(), any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean()))
                .willReturn(Collections.emptyList());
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
        List<Entitlement> entitlementList = networkParticipantService.getEntitlements(200);
        Assert.assertNotNull(entitlementList);
        Assert.assertEquals(5, entitlementList.size());
    }

    @Test
    public void getEntitlementsDistinct() {
        List<Entitlement> entitlementsfromDB = Arrays.asList(Entitlement.builder().module(ModuleType.Booking).build(),
                Entitlement.builder().module(ModuleType.OceanSchedule).build(), Entitlement.builder().module(ModuleType.ContainerEvent).build(),
                Entitlement.builder().module(ModuleType.VAS).build());
        given(entitlementsDao.getEntitlements(200)).willReturn(entitlementsfromDB);
        List<Entitlement> entitlementList = networkParticipantService.getEntitlements(200);
        Assert.assertNotNull(entitlementList);
        Assert.assertEquals(5, entitlementList.size());
    }
}
