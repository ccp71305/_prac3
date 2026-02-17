package com.inttra.mercury.participantaddon.service;

import com.inttra.mercury.audittrail.service.AuditTrailService;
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
    private AuditTrailService auditTrailService;
    @Mock
    private InttraPrincipal inttraPrincipal;

    private ParticipantAddOnsService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ParticipantAddOnsService(participantAddOnsDao, mercuryCompanyService, auditTrailService);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
        when(inttraPrincipal.getId()).thenReturn("1");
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
    void saveParticipantAddOn_invalidAttributeType() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("InvalidAttributeType");
        attr.setValue("some value");
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Invalid attribute type"));
    }

    @Test
    void saveParticipantAddOn_nullAttributeValue() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("StatusReason");
        attr.setValue(null);
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Attribute value cannot be null or empty"));
    }

    @Test
    void saveParticipantAddOn_emptyAttributeValue() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("StatusReason");
        attr.setValue("");
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Attribute value cannot be null or empty"));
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

    @Test
    void updateParticipantAddOn_success() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.CONFIRMED.getValue());
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        when(participantAddOnsDao.updateParticipantAddOn(any())).thenReturn(1);
        doNothing().when(participantAddOnsDao).upsertParticipantAddOnAttributes(any());
        
        // Mock findAddOnByAddOnId to return updated addon with attributes
        ParticipantAddOn resultAddOn = new ParticipantAddOn();
        resultAddOn.setId(1);
        resultAddOn.setAddOnType("TYPE");
        resultAddOn.setNetworkParticipantId(10);
        resultAddOn.setStatus(ParticipantAddonStatusType.CONFIRMED.getValue());
        List<ParticipantAddOnAttribute> resultAttrs = new ArrayList<>();
        ParticipantAddOnAttribute confirmedDateAttr = new ParticipantAddOnAttribute();
        confirmedDateAttr.setAddOnAttributeType("ConfirmedDate");
        confirmedDateAttr.setValue("2024-01-01:10:00:00");
        resultAttrs.add(confirmedDateAttr);
        resultAddOn.setAttributes(resultAttrs);
        when(participantAddOnsDao.findAddOnByAddOnId(anyInt())).thenReturn(resultAddOn);
        
        ParticipantAddOn result = service.updateParticipantAddOn(10, updateInput, inttraPrincipal);
        
        assertNotNull(result);
        assertEquals(ParticipantAddonStatusType.CONFIRMED.getValue(), result.getStatus());
        verify(participantAddOnsDao).updateParticipantAddOn(any());
        verify(participantAddOnsDao).upsertParticipantAddOnAttributes(any()); // Verify upsert called
        assertNotNull(result.getAttributes());
        assertTrue(result.getAttributes().stream()
                .anyMatch(attr -> "ConfirmedDate".equalsIgnoreCase(attr.getAddOnAttributeType())));
    }

    @Test
    void updateParticipantAddOn_noStatusChange() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.ENROLLED.getValue()); // Same status
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
                () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
        
        assertTrue(exception.getMessage().contains("No status change detected"));
    }

    @Test
    void updateParticipantAddOn_notFound() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.CONFIRMED.getValue());
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(null);
        
        assertThrows(WebApplicationException.class, 
                () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
    }

    @Test
    void updateParticipantAddOn_invalidAddOnType() {
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("INVALID");
        updateInput.setStatus(ParticipantAddonStatusType.CONFIRMED.getValue());
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(null);
        
        assertThrows(WebApplicationException.class, 
                () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
    }

    @Test
    void updateParticipantAddOn_inactiveNetworkParticipant() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Inactive");
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.CONFIRMED.getValue());
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        
        assertThrows(WebApplicationException.class, 
                () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
    }

    @Test
    void updateParticipantAddOn_declinedWithoutStatusReason() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        updateInput.setAttributes(new ArrayList<>()); // Empty attributes
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
                () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
        
        assertTrue(exception.getMessage().contains("StatusReason is required"));
    }

    @Test
    void updateParticipantAddOn_declinedWithStatusReason() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute statusReasonAttr = new ParticipantAddOnAttribute();
        statusReasonAttr.setAddOnAttributeType("StatusReason");
        statusReasonAttr.setValue("Customer request");
        attributes.add(statusReasonAttr);
        updateInput.setAttributes(attributes);
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        when(participantAddOnsDao.updateParticipantAddOn(any())).thenReturn(1);
        doNothing().when(participantAddOnsDao).upsertParticipantAddOnAttributes(any());
        
        // Mock findAddOnByAddOnId to return updated addon with attributes
        ParticipantAddOn resultAddOn = new ParticipantAddOn();
        resultAddOn.setId(1);
        resultAddOn.setAddOnType("TYPE");
        resultAddOn.setNetworkParticipantId(10);
        resultAddOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> resultAttrs = new ArrayList<>();
        ParticipantAddOnAttribute declinedDateAttr = new ParticipantAddOnAttribute();
        declinedDateAttr.setAddOnAttributeType("DeclinedDate");
        declinedDateAttr.setValue("2024-01-01:10:00:00");
        resultAttrs.add(declinedDateAttr);
        ParticipantAddOnAttribute statusReasonAttr2 = new ParticipantAddOnAttribute();
        statusReasonAttr2.setAddOnAttributeType("StatusReason");
        statusReasonAttr2.setValue("Customer request");
        resultAttrs.add(statusReasonAttr2);
        resultAddOn.setAttributes(resultAttrs);
        when(participantAddOnsDao.findAddOnByAddOnId(anyInt())).thenReturn(resultAddOn);
        
        ParticipantAddOn result = service.updateParticipantAddOn(10, updateInput, inttraPrincipal);
        
        assertNotNull(result);
        assertEquals(ParticipantAddonStatusType.DECLINED.getValue(), result.getStatus());
        verify(participantAddOnsDao).updateParticipantAddOn(any());
        verify(participantAddOnsDao).upsertParticipantAddOnAttributes(any()); // DeclinedDate + StatusReason
        assertNotNull(result.getAttributes());
        assertTrue(result.getAttributes().stream()
                .anyMatch(attr -> "DeclinedDate".equalsIgnoreCase(attr.getAddOnAttributeType())));
        assertTrue(result.getAttributes().stream()
                .anyMatch(attr -> "StatusReason".equalsIgnoreCase(attr.getAddOnAttributeType())));
    }

    @Test
    void updateParticipantAddOn_invalidAttributeType() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.CONFIRMED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("InvalidAttributeType");
        attr.setValue("some value");
        attributes.add(attr);
        updateInput.setAttributes(attributes);
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Invalid attribute type"));
    }

    @Test
    void updateParticipantAddOn_nullAttributeValue() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("StatusReason");
        attr.setValue(null);
        attributes.add(attr);
        updateInput.setAttributes(attributes);
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Attribute value cannot be null or empty"));
    }

    @Test
    void updateParticipantAddOn_emptyAttributeValue() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("StatusReason");
        attr.setValue("   ");
        attributes.add(attr);
        updateInput.setAttributes(attributes);
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Attribute value cannot be null or empty"));
    }

    // Add more tests for attribute validation, edge cases, etc. as needed.
}