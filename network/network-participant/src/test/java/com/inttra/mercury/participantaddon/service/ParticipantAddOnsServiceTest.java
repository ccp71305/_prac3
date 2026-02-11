package com.inttra.mercury.participantaddon.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnAttribute;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;
import com.inttra.mercury.participantaddon.model.ParticipantAddonStatusType;
import com.inttra.mercury.participantaddon.persistence.ParticipantAddOnsDao;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ParticipantAddOnsServiceTest {

    @Mock
    private ParticipantAddOnsDao participantAddOnsDao;
    @Mock
    private MercuryCompanyService mercuryCompanyService;
    @Mock
    private InttraPrincipal inttraPrincipal;

    private ParticipantAddOnsService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ParticipantAddOnsService(participantAddOnsDao, mercuryCompanyService);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
    }

    @Test
    void saveParticipantAddOn_success() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        addOn.setAttributes(new ArrayList<>());
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.insertParticipantAddOn(any())).thenReturn(1);
        ParticipantAddOn result = service.saveParticipantAddOn(addOn, inttraPrincipal);
        assertNotNull(result);
        verify(participantAddOnsDao).insertParticipantAddOn(any());
    }

    @Test
    void saveParticipantAddOn_invalidType() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("BAD");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus("ENROLLED");
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(null);
        assertThrows(WebApplicationException.class, () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
    }

    @Test
    void saveParticipantAddOn_inactiveType() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", false, new Date(), "a", new Date(), "b");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus("ENROLLED");
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        assertThrows(WebApplicationException.class, () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
    }

    @Test
    void saveParticipantAddOn_invalidNetworkParticipant() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus("ENROLLED");
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(null);
        assertThrows(WebApplicationException.class, () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
    }

    @Test
    void saveParticipantAddOn_inactiveNetworkParticipant() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Inactive");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus("ENROLLED");
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        assertThrows(WebApplicationException.class, () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
    }

    @Test
    void saveParticipantAddOn_invalidStatus() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus("BADSTATUS");
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        assertThrows(WebApplicationException.class, () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
    }

    @Test
    void findParticipantAddOnsByCompanyIdAndAddOnType_success() {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10);
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId(anyString())).thenReturn(np);
        ParticipantAddOn addOn = new ParticipantAddOn();
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(addOn);
        ParticipantAddOn result = service.findParticipantAddOnsByCompanyIdAndAddOnType(1000, 1);
        assertNotNull(result);
    }

    @Test
    void findParticipantAddOnsByCompanyIdAndAddOnType_invalidCompany() {
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId(anyString())).thenReturn(null);
        assertThrows(WebApplicationException.class, () -> service.findParticipantAddOnsByCompanyIdAndAddOnType(1000, 1));
    }

    @Test
    void findParticipantAddOnsByNetworkParticipantIdAndAddOnType_success() {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        ParticipantAddOn addOn = new ParticipantAddOn();
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(addOn);
        ParticipantAddOn result = service.findParticipantAddOnsByNetworkParticipantIdAndAddOnType(10, 1);
        assertNotNull(result);
    }

    @Test
    void findParticipantAddOnsByNetworkParticipantIdAndAddOnType_invalidNetworkParticipant() {
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(null);
        assertThrows(WebApplicationException.class, () -> service.findParticipantAddOnsByNetworkParticipantIdAndAddOnType(10, 1));
    }

    @Test
    void findParticipantAddOns_success_byCompanyId() {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10);
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId(anyString())).thenReturn(np);
        List<ParticipantAddOn> list = List.of(new ParticipantAddOn());
        when(participantAddOnsDao.findByNetworkParticipantId(anyInt())).thenReturn(list);
        List<ParticipantAddOn> result = service.findParticipantAddOns(1000, null);
        assertEquals(1, result.size());
    }

    @Test
    void findParticipantAddOns_success_byNetworkParticipantId() {
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        List<ParticipantAddOn> list = List.of(new ParticipantAddOn());
        when(participantAddOnsDao.findByNetworkParticipantId(anyInt())).thenReturn(list);
        List<ParticipantAddOn> result = service.findParticipantAddOns(null, 10);
        assertEquals(1, result.size());
    }

    @Test
    void findParticipantAddOns_invalidParams() {
        assertThrows(WebApplicationException.class, () -> service.findParticipantAddOns(null, null));
    }

    // Add more tests for attribute validation, edge cases, etc. as needed.
}