package com.inttra.mercury.participantaddon.service;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnAttribute;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnTypeAttribute;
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

    @Test
    void updateParticipantAddOn_declinedStatusReasonExceedsMaxLength() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setAddOnTypeId(1);
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());

        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute statusReasonAttr = new ParticipantAddOnAttribute();
        statusReasonAttr.setAddOnAttributeType("StatusReason");
        statusReasonAttr.setValue("a".repeat(101));
        attributes.add(statusReasonAttr);
        updateInput.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        when(participantAddOnsDao.updateParticipantAddOn(any())).thenReturn(1);
        doNothing().when(participantAddOnsDao).upsertParticipantAddOnAttributes(any());

        ParticipantAddOn resultAddOn = new ParticipantAddOn();
        resultAddOn.setId(1);
        resultAddOn.setAddOnType("TYPE");
        resultAddOn.setAddOnTypeId(1);
        resultAddOn.setNetworkParticipantId(10);
        resultAddOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        resultAddOn.setAttributes(attributes);
        when(participantAddOnsDao.findAddOnByAddOnId(anyInt())).thenReturn(resultAddOn);

        assertThrows(WebApplicationException.class,
            () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
    }

    @Test
    void updateParticipantAddOn_statusReasonShouldBeTrimmed() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setAddOnTypeId(1);
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());

        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute statusReasonAttr = new ParticipantAddOnAttribute();
        statusReasonAttr.setAddOnAttributeType("StatusReason");
        statusReasonAttr.setValue("   Contract terminated   ");
        attributes.add(statusReasonAttr);
        updateInput.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        when(participantAddOnsDao.updateParticipantAddOn(any())).thenReturn(1);
        doNothing().when(participantAddOnsDao).upsertParticipantAddOnAttributes(any());

        ParticipantAddOn resultAddOn = new ParticipantAddOn();
        resultAddOn.setId(1);
        resultAddOn.setAddOnType("TYPE");
        resultAddOn.setAddOnTypeId(1);
        resultAddOn.setNetworkParticipantId(10);
        resultAddOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> resultAttrs = new ArrayList<>();
        ParticipantAddOnAttribute resultStatusReason = new ParticipantAddOnAttribute();
        resultStatusReason.setAddOnAttributeType("StatusReason");
        resultStatusReason.setValue("Contract terminated");
        resultAttrs.add(resultStatusReason);
        resultAddOn.setAttributes(resultAttrs);
        when(participantAddOnsDao.findAddOnByAddOnId(anyInt())).thenReturn(resultAddOn);

        ParticipantAddOn result = service.updateParticipantAddOn(10, updateInput, inttraPrincipal);

        assertNotNull(result);
        ParticipantAddOnAttribute statusReason = result.getAttributes().stream()
            .filter(a -> "StatusReason".equalsIgnoreCase(a.getAddOnAttributeType()))
            .findFirst()
            .orElse(null);
        assertNotNull(statusReason);
        assertEquals("Contract terminated", statusReason.getValue(), "StatusReason should be trimmed");
    }

    @Test
    void updateParticipantAddOn_attributeTypeNameShouldBeNormalized() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setAddOnTypeId(1);
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());

        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute statusReasonAttr = new ParticipantAddOnAttribute();
        statusReasonAttr.setAddOnAttributeType("  STATUSREASON  ");
        statusReasonAttr.setValue("Test reason");
        attributes.add(statusReasonAttr);
        updateInput.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        when(participantAddOnsDao.updateParticipantAddOn(any())).thenReturn(1);
        doNothing().when(participantAddOnsDao).upsertParticipantAddOnAttributes(any());

        ParticipantAddOn resultAddOn = new ParticipantAddOn();
        resultAddOn.setId(1);
        resultAddOn.setAddOnType("TYPE");
        resultAddOn.setAddOnTypeId(1);
        resultAddOn.setNetworkParticipantId(10);
        resultAddOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> resultAttrs = new ArrayList<>();
        ParticipantAddOnAttribute resultStatusReason = new ParticipantAddOnAttribute();
        resultStatusReason.setAddOnAttributeType("StatusReason");
        resultStatusReason.setValue("Test reason");
        resultAttrs.add(resultStatusReason);
        resultAddOn.setAttributes(resultAttrs);
        when(participantAddOnsDao.findAddOnByAddOnId(anyInt())).thenReturn(resultAddOn);

        ParticipantAddOn result = service.updateParticipantAddOn(10, updateInput, inttraPrincipal);

        assertNotNull(result);
        ParticipantAddOnAttribute statusReason = result.getAttributes().stream()
            .filter(a -> "StatusReason".equals(a.getAddOnAttributeType()))
            .findFirst()
            .orElse(null);
        assertNotNull(statusReason, "StatusReason attribute should exist");
        assertEquals("StatusReason", statusReason.getAddOnAttributeType(), "Attribute type should be normalized to proper case");
    }

    @Test
    void saveParticipantAddOn_existingAddOn() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("already exists"));
    }

    @Test
    void saveParticipantAddOn_nullAddOnType() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType(null);
        addOn.setNetworkParticipantId(10);
        addOn.setStatus("ENROLLED");
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("addOnType is required"));
    }

    @Test
    void saveParticipantAddOn_emptyAddOnType() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus("ENROLLED");
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("addOnType is required"));
    }

    @Test
    void saveParticipantAddOn_nullNetworkParticipantId() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(null);
        addOn.setStatus("ENROLLED");
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("networkParticipantId is required"));
    }

    @Test
    void saveParticipantAddOn_zeroNetworkParticipantId() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(0);
        addOn.setStatus("ENROLLED");
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("networkParticipantId is required"));
    }

    @Test
    void saveParticipantAddOn_nullStatus() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(null);
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("status is required"));
    }

    @Test
    void saveParticipantAddOn_emptyStatus() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus("");
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("status is required"));
    }

    @Test
    void saveParticipantAddOn_confirmedStatus() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.CONFIRMED.getValue());
        addOn.setAttributes(new ArrayList<>());
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.insertParticipantAddOn(any())).thenReturn(1);
        ParticipantAddOn result = service.saveParticipantAddOn(addOn, inttraPrincipal);
        assertNotNull(result);
        assertNotNull(result.getAttributes());
        assertTrue(result.getAttributes().stream()
                .anyMatch(a -> "ConfirmedDate".equalsIgnoreCase(a.getAddOnAttributeType())));
        verify(participantAddOnsDao).insertParticipantAddOn(any());
    }

    @Test
    void saveParticipantAddOn_declinedStatusWithStatusReason() {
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
        attr.setValue("Customer request");
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.insertParticipantAddOn(any())).thenReturn(1);
        ParticipantAddOn result = service.saveParticipantAddOn(addOn, inttraPrincipal);
        assertNotNull(result);
        assertNotNull(result.getAttributes());
        assertTrue(result.getAttributes().stream()
                .anyMatch(a -> "DeclinedDate".equalsIgnoreCase(a.getAddOnAttributeType())));
        assertTrue(result.getAttributes().stream()
                .anyMatch(a -> "StatusReason".equalsIgnoreCase(a.getAddOnAttributeType())));
        verify(participantAddOnsDao).insertParticipantAddOn(any());
    }

    @Test
    void saveParticipantAddOn_declinedStatusReasonExceedsMaxLength() {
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
        attr.setValue("a".repeat(101));
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.insertParticipantAddOn(any())).thenReturn(1);

        assertThrows(WebApplicationException.class,
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
    }

    @Test
    void saveParticipantAddOn_statusReasonShouldBeTrimmed() {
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
        attr.setValue("  Customer request  ");
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.insertParticipantAddOn(any())).thenReturn(1);
        
        ParticipantAddOn result = service.saveParticipantAddOn(addOn, inttraPrincipal);
        
        assertNotNull(result);
        ParticipantAddOnAttribute statusReason = result.getAttributes().stream()
            .filter(a -> "StatusReason".equalsIgnoreCase(a.getAddOnAttributeType()))
            .findFirst()
            .orElse(null);
        assertNotNull(statusReason);
        assertEquals("Customer request", statusReason.getValue(), "StatusReason should be trimmed");
    }

    @Test
    void saveParticipantAddOn_attributeTypeNameShouldBeNormalized() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("  statusreason  ");
        attr.setValue("Test reason");
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.insertParticipantAddOn(any())).thenReturn(1);
        
        ParticipantAddOn result = service.saveParticipantAddOn(addOn, inttraPrincipal);
        
        assertNotNull(result);
        ParticipantAddOnAttribute statusReason = result.getAttributes().stream()
            .filter(a -> "StatusReason".equals(a.getAddOnAttributeType()))
            .findFirst()
            .orElse(null);
        assertNotNull(statusReason, "StatusReason attribute should exist");
        assertEquals("StatusReason", statusReason.getAddOnAttributeType(), "Attribute type should be normalized to proper case");
    }

    @Test
    void saveParticipantAddOn_declinedStatusWithoutStatusReason() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        addOn.setAttributes(new ArrayList<>());
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("StatusReason is required"));
    }

    @Test
    void saveParticipantAddOn_enrolledDateInPayload() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("EnrolledDate");
        attr.setValue("2024-01-01:10:00:00");
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("cannot be provided in the payload"));
    }

    @Test
    void saveParticipantAddOn_declinedDateInPayload() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("DeclinedDate");
        attr.setValue("2024-01-01:10:00:00");
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("cannot be provided in the payload"));
    }

    @Test
    void saveParticipantAddOn_confirmedDateInPayload() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("ConfirmedDate");
        attr.setValue("2024-01-01:10:00:00");
        attributes.add(attr);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        WebApplicationException exception = assertThrows(WebApplicationException.class, 
            () -> service.saveParticipantAddOn(addOn, inttraPrincipal));
        assertTrue(exception.getMessage().contains("cannot be provided in the payload"));
    }

    @Test
    void saveParticipantAddOn_withMultipleAttributes() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setAddOnType("TYPE");
        addOn.setNetworkParticipantId(10);
        addOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        addOn.setId(100);
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr1 = new ParticipantAddOnAttribute();
        attr1.setAddOnAttributeType("StatusReason");
        attr1.setValue("Test reason");
        attributes.add(attr1);
        ParticipantAddOnAttribute attr2 = new ParticipantAddOnAttribute();
        attr2.setAddOnAttributeType("StatusReason");
        attr2.setValue("Another value");
        attributes.add(attr2);
        addOn.setAttributes(attributes);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.insertParticipantAddOn(any())).thenReturn(1);
        ParticipantAddOn result = service.saveParticipantAddOn(addOn, inttraPrincipal);
        assertNotNull(result);
        verify(participantAddOnsDao, times(3)).insertParticipantAddOnAttribute(any()); // 2 custom + 1 EnrolledDate
        verify(auditTrailService).addAuditTrail(any());
    }

    @Test
    void deleteByNetworkParticipantIdAndAddOnId_success() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10);
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setId(1);
        addOn.setNetworkParticipantId(10);
        addOn.setAddOnType("TYPE");
        addOn.setAttributes(new ArrayList<>());
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(addOn);
        doNothing().when(participantAddOnsDao).deleteByNetworkParticipantIdAndAddOnId(anyInt(), anyInt());
        service.deleteByNetworkParticipantIdAndAddOnId(10, "TYPE", inttraPrincipal);
        verify(participantAddOnsDao).deleteByNetworkParticipantIdAndAddOnId(10, 1);
        verify(auditTrailService).addAuditTrail(any());
    }

    @Test
    void deleteByNetworkParticipantIdAndAddOnId_invalidAddOnType() {
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(null);
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.deleteByNetworkParticipantIdAndAddOnId(10, "INVALID", inttraPrincipal));
        assertTrue(exception.getMessage().contains("Invalid addOnType"));
    }

    @Test
    void deleteByNetworkParticipantIdAndAddOnId_invalidNetworkParticipant() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(null);
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.deleteByNetworkParticipantIdAndAddOnId(10, "TYPE", inttraPrincipal));
        assertTrue(exception.getMessage().contains("Invalid networkParticipantId"));
    }

    @Test
    void deleteByNetworkParticipantIdAndAddOnId_addonNotFound() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10);
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(null);
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.deleteByNetworkParticipantIdAndAddOnId(10, "TYPE", inttraPrincipal));
        assertTrue(exception.getMessage().contains("Addon not found"));
    }

    @Test
    void insertParticipantAddOnAttribute_success() {
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("StatusReason");
        attr.setValue("Test value");
        when(participantAddOnsDao.insertParticipantAddOnAttribute(any())).thenReturn(1);
        int result = service.insertParticipantAddOnAttribute(attr);
        assertEquals(1, result);
        verify(participantAddOnsDao).insertParticipantAddOnAttribute(attr);
    }

    @Test
    void getParticipantAddOnType_success() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        when(participantAddOnsDao.getByAddOnType("TYPE")).thenReturn(type);
        ParticipantAddOnType result = service.getParticipantAddOnType("TYPE");
        assertNotNull(result);
        assertEquals("TYPE", result.getAddOnType());
        verify(participantAddOnsDao).getByAddOnType("TYPE");
    }

    @Test
    void getParticipantAddOnType_notFound() {
        when(participantAddOnsDao.getByAddOnType("INVALID")).thenReturn(null);
        ParticipantAddOnType result = service.getParticipantAddOnType("INVALID");
        assertNull(result);
        verify(participantAddOnsDao).getByAddOnType("INVALID");
    }

    @Test
    void findParticipantAddOns_invalidCompanyId_byCompanyPath() {
        when(mercuryCompanyService.getNetworkParticipantByInttraCompanyId(anyString())).thenReturn(null);
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.findParticipantAddOns(999, null));
        assertTrue(exception.getMessage().contains("Invalid inttraCompanyId"));
    }

    @Test
    void findParticipantAddOns_invalidNetworkParticipantId_byNetworkPath() {
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(null);
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.findParticipantAddOns(null, 999));
        assertTrue(exception.getMessage().contains("Invalid networkParticipantId"));
    }

    @Test
    void updateParticipantAddOn_invalidStatus() {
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
        updateInput.setStatus("INVALIDSTATUS");
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Invalid status value"));
    }

    @Test
    void updateParticipantAddOn_inactiveAddOnType() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", false, new Date(), "a", new Date(), "b");
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.CONFIRMED.getValue());
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
        assertTrue(exception.getMessage().contains("addOnType is not active"));
    }

    @Test
    void updateParticipantAddOn_enrolledDateInPayload() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "TYPE", "Display", "desc", true, new Date(), "a", new Date(), "b");
        NetworkParticipant np = new NetworkParticipant();
        np.setId(10); np.setStatus("Active");
        ParticipantAddOn existingAddOn = new ParticipantAddOn();
        existingAddOn.setId(1);
        existingAddOn.setAddOnType("TYPE");
        existingAddOn.setNetworkParticipantId(10);
        existingAddOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        
        ParticipantAddOn updateInput = new ParticipantAddOn();
        updateInput.setAddOnType("TYPE");
        updateInput.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        List<ParticipantAddOnAttribute> attributes = new ArrayList<>();
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnAttributeType("EnrolledDate");
        attr.setValue("2024-01-01:10:00:00");
        attributes.add(attr);
        updateInput.setAttributes(attributes);
        
        when(participantAddOnsDao.getByAddOnType(anyString())).thenReturn(type);
        when(mercuryCompanyService.getNetworkParticipantById(anyInt())).thenReturn(np);
        when(participantAddOnsDao.findByNetworkParticipantIdAndAddOnType(anyInt(), anyInt())).thenReturn(existingAddOn);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.updateParticipantAddOn(10, updateInput, inttraPrincipal));
        assertTrue(exception.getMessage().contains("cannot be provided in the payload"));
    }

    @Test
    void saveParticipantAddOn_verifiesAuditTrail() {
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
        when(inttraPrincipal.getName()).thenReturn("Test User");
        service.saveParticipantAddOn(addOn, inttraPrincipal);
        verify(auditTrailService).addAuditTrail(any());
    }

    @Test
    void updateParticipantAddOn_verifiesAuditTrail() {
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
        
        ParticipantAddOn resultAddOn = new ParticipantAddOn();
        resultAddOn.setId(1);
        resultAddOn.setAddOnType("TYPE");
        resultAddOn.setNetworkParticipantId(10);
        resultAddOn.setStatus(ParticipantAddonStatusType.CONFIRMED.getValue());
        resultAddOn.setAttributes(new ArrayList<>());
        when(participantAddOnsDao.findAddOnByAddOnId(anyInt())).thenReturn(resultAddOn);
        when(inttraPrincipal.getName()).thenReturn("Test User");
        
        service.updateParticipantAddOn(10, updateInput, inttraPrincipal);
        verify(auditTrailService).addAuditTrail(any());
    }

    // Tests for getAddOnTypeAttributes

    @Test
    void getAddOnTypeAttributes_success() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        List<ParticipantAddOnTypeAttribute> attributes = List.of(
            ParticipantAddOnTypeAttribute.builder()
                .id(1)
                .addOnTypeId(1)
                .addOnTypeAttribute("StatusReason")
                .value("Termination of Service")
                .build(),
            ParticipantAddOnTypeAttribute.builder()
                .id(2)
                .addOnTypeId(1)
                .addOnTypeAttribute("StatusReason")
                .value("Contract Terms Not Accepted")
                .build()
        );
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(attributes);
        
        List<ParticipantAddOnTypeAttribute> result = service.getAddOnTypeAttributes("IONVB");
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Termination of Service", result.get(0).getValue());
        verify(participantAddOnsDao).getByAddOnType("IONVB");
        verify(participantAddOnsDao).findAddOnTypeAttributesByAddOnType("IONVB");
    }

    @Test
    void getAddOnTypeAttributes_nullAddOnType() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.getAddOnTypeAttributes(null));
        assertTrue(exception.getMessage().contains("addOnType is required"));
    }

    @Test
    void getAddOnTypeAttributes_emptyAddOnType() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.getAddOnTypeAttributes(""));
        assertTrue(exception.getMessage().contains("addOnType is required"));
    }

    @Test
    void getAddOnTypeAttributes_whitespaceAddOnType() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.getAddOnTypeAttributes("   "));
        assertTrue(exception.getMessage().contains("addOnType is required"));
    }

    @Test
    void getAddOnTypeAttributes_invalidAddOnType() {
        when(participantAddOnsDao.getByAddOnType("INVALID")).thenReturn(null);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.getAddOnTypeAttributes("INVALID"));
        assertTrue(exception.getMessage().contains("Invalid addOnType"));
    }

    @Test
    void getAddOnTypeAttributes_emptyList() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(Collections.emptyList());
        
        List<ParticipantAddOnTypeAttribute> result = service.getAddOnTypeAttributes("IONVB");
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAddOnTypeAttributes_nullResult() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(null);
        
        List<ParticipantAddOnTypeAttribute> result = service.getAddOnTypeAttributes("IONVB");
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAddOnTypeAttributes_trimsAddOnType() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(Collections.emptyList());
        
        service.getAddOnTypeAttributes("  IONVB  ");
        
        verify(participantAddOnsDao).getByAddOnType("IONVB");
        verify(participantAddOnsDao).findAddOnTypeAttributesByAddOnType("IONVB");
    }

    // Tests for addAddOnTypeAttribute

    @Test
    void addAddOnTypeAttribute_success() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("StatusReason")
            .value("New Reason")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(Collections.emptyList());
        when(participantAddOnsDao.insertParticipantAddOnTypeAttribute(any())).thenReturn(1);
        
        ParticipantAddOnTypeAttribute result = service.addAddOnTypeAttribute("IONVB", attribute, inttraPrincipal);
        
        assertNotNull(result);
        assertEquals(1, result.getAddOnTypeId());
        assertEquals("StatusReason", result.getAddOnTypeAttribute());
        assertEquals("New Reason", result.getValue());
        assertEquals("Test User", result.getCreatedBy());
        assertEquals("Test User", result.getLastModifiedBy());
        assertNotNull(result.getCreatedDate());
        assertNotNull(result.getLastModifiedDate());
        verify(participantAddOnsDao).insertParticipantAddOnTypeAttribute(any());
    }

    @Test
    void addAddOnTypeAttribute_invalidAddOnType() {
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("StatusReason")
            .value("New Reason")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("INVALID")).thenReturn(null);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.addAddOnTypeAttribute("INVALID", attribute, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Invalid addOnType"));
        verify(participantAddOnsDao, never()).insertParticipantAddOnTypeAttribute(any());
    }

    @Test
    void addAddOnTypeAttribute_duplicateAttribute() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute existingAttribute = ParticipantAddOnTypeAttribute.builder()
            .id(1)
            .addOnTypeId(1)
            .addOnTypeAttribute("StatusReason")
            .value("Termination of Service")
            .build();
        
        ParticipantAddOnTypeAttribute newAttribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("StatusReason")
            .value("Termination of Service")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(List.of(existingAttribute));
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.addAddOnTypeAttribute("IONVB", newAttribute, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Duplicate attribute"));
        verify(participantAddOnsDao, never()).insertParticipantAddOnTypeAttribute(any());
    }

    @Test
    void addAddOnTypeAttribute_duplicateCaseInsensitive() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute existingAttribute = ParticipantAddOnTypeAttribute.builder()
            .id(1)
            .addOnTypeId(1)
            .addOnTypeAttribute("StatusReason")
            .value("Termination of Service")
            .build();
        
        ParticipantAddOnTypeAttribute newAttribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("statusreason")
            .value("termination of service")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(List.of(existingAttribute));
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.addAddOnTypeAttribute("IONVB", newAttribute, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Duplicate attribute"));
    }

    @Test
    void addAddOnTypeAttribute_differentValueAllowed() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute existingAttribute = ParticipantAddOnTypeAttribute.builder()
            .id(1)
            .addOnTypeId(1)
            .addOnTypeAttribute("StatusReason")
            .value("Termination of Service")
            .build();
        
        ParticipantAddOnTypeAttribute newAttribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("StatusReason")
            .value("Contract Terms Not Accepted")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(List.of(existingAttribute));
        when(participantAddOnsDao.insertParticipantAddOnTypeAttribute(any())).thenReturn(1);
        
        ParticipantAddOnTypeAttribute result = service.addAddOnTypeAttribute("IONVB", newAttribute, inttraPrincipal);
        
        assertNotNull(result);
        assertEquals("Contract Terms Not Accepted", result.getValue());
        verify(participantAddOnsDao).insertParticipantAddOnTypeAttribute(any());
    }

    @Test
    void addAddOnTypeAttribute_nullExistingAttributesList() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("StatusReason")
            .value("New Reason")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(null);
        when(participantAddOnsDao.insertParticipantAddOnTypeAttribute(any())).thenReturn(1);
        
        ParticipantAddOnTypeAttribute result = service.addAddOnTypeAttribute("IONVB", attribute, inttraPrincipal);
        
        assertNotNull(result);
        verify(participantAddOnsDao).insertParticipantAddOnTypeAttribute(any());
    }

    @Test
    void addAddOnTypeAttribute_trimsAddOnType() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("StatusReason")
            .value("New Reason")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(Collections.emptyList());
        when(participantAddOnsDao.insertParticipantAddOnTypeAttribute(any())).thenReturn(1);
        
        service.addAddOnTypeAttribute("  IONVB  ", attribute, inttraPrincipal);
        
        verify(participantAddOnsDao).getByAddOnType("IONVB");
        verify(participantAddOnsDao).findAddOnTypeAttributesByAddOnType("IONVB");
    }

    @Test
    void addAddOnTypeAttribute_statusReasonExceedsMaxLength() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("StatusReason")
            .value("a".repeat(101))
            .build();

        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(Collections.emptyList());
        when(participantAddOnsDao.insertParticipantAddOnTypeAttribute(any())).thenReturn(1);

        assertThrows(WebApplicationException.class,
            () -> service.addAddOnTypeAttribute("IONVB", attribute, inttraPrincipal));
    }

    @Test
    void addAddOnTypeAttribute_statusReasonShouldBeTrimmed() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("StatusReason")
            .value("  Termination of Service  ")
            .build();

        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(Collections.emptyList());
        when(participantAddOnsDao.insertParticipantAddOnTypeAttribute(any())).thenReturn(1);

        ParticipantAddOnTypeAttribute result = service.addAddOnTypeAttribute("IONVB", attribute, inttraPrincipal);

        assertNotNull(result);
        assertEquals("Termination of Service", result.getValue(), "StatusReason value should be trimmed");
    }

    @Test
    void addAddOnTypeAttribute_attributeTypeNameShouldBeNormalized() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .addOnTypeAttribute("  statusreason  ")
            .value("Test Value")
            .build();

        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findAddOnTypeAttributesByAddOnType("IONVB")).thenReturn(Collections.emptyList());
        when(participantAddOnsDao.insertParticipantAddOnTypeAttribute(any())).thenReturn(1);

        ParticipantAddOnTypeAttribute result = service.addAddOnTypeAttribute("IONVB", attribute, inttraPrincipal);

        assertNotNull(result);
        assertEquals("StatusReason", result.getAddOnTypeAttribute(), "Attribute type should be normalized to proper case");
    }

    // Tests for deleteAddOnTypeAttribute

    @Test
    void deleteAddOnTypeAttribute_success() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .id(100)
            .addOnTypeId(1)
            .addOnTypeAttribute("StatusReason")
            .value("Termination of Service")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findParticipantAddOnTypeAttributeById(100)).thenReturn(attribute);
        doNothing().when(participantAddOnsDao).deleteParticipantAddOnTypeAttribute(100);
        
        service.deleteAddOnTypeAttribute("IONVB", 100, inttraPrincipal);
        
        verify(participantAddOnsDao).deleteParticipantAddOnTypeAttribute(100);
    }

    @Test
    void deleteAddOnTypeAttribute_nullAddOnType() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.deleteAddOnTypeAttribute(null, 100, inttraPrincipal));
        assertTrue(exception.getMessage().contains("addOnType is required"));
        verify(participantAddOnsDao, never()).deleteParticipantAddOnTypeAttribute(anyInt());
    }

    @Test
    void deleteAddOnTypeAttribute_emptyAddOnType() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.deleteAddOnTypeAttribute("", 100, inttraPrincipal));
        assertTrue(exception.getMessage().contains("addOnType is required"));
        verify(participantAddOnsDao, never()).deleteParticipantAddOnTypeAttribute(anyInt());
    }

    @Test
    void deleteAddOnTypeAttribute_whitespaceAddOnType() {
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.deleteAddOnTypeAttribute("   ", 100, inttraPrincipal));
        assertTrue(exception.getMessage().contains("addOnType is required"));
        verify(participantAddOnsDao, never()).deleteParticipantAddOnTypeAttribute(anyInt());
    }

    @Test
    void deleteAddOnTypeAttribute_invalidAddOnType() {
        when(participantAddOnsDao.getByAddOnType("INVALID")).thenReturn(null);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.deleteAddOnTypeAttribute("INVALID", 100, inttraPrincipal));
        assertTrue(exception.getMessage().contains("Invalid addOnType"));
        verify(participantAddOnsDao, never()).deleteParticipantAddOnTypeAttribute(anyInt());
    }

    @Test
    void deleteAddOnTypeAttribute_attributeNotFound() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findParticipantAddOnTypeAttributeById(999)).thenReturn(null);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.deleteAddOnTypeAttribute("IONVB", 999, inttraPrincipal));
        assertTrue(exception.getMessage().contains("not found"));
        verify(participantAddOnsDao, never()).deleteParticipantAddOnTypeAttribute(anyInt());
    }

    @Test
    void deleteAddOnTypeAttribute_attributeDoesNotBelongToAddOnType() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .id(100)
            .addOnTypeId(999)  // Different addOnTypeId
            .addOnTypeAttribute("StatusReason")
            .value("Termination of Service")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findParticipantAddOnTypeAttributeById(100)).thenReturn(attribute);
        
        WebApplicationException exception = assertThrows(WebApplicationException.class,
            () -> service.deleteAddOnTypeAttribute("IONVB", 100, inttraPrincipal));
        assertTrue(exception.getMessage().contains("does not belong to"));
        verify(participantAddOnsDao, never()).deleteParticipantAddOnTypeAttribute(anyInt());
    }

    @Test
    void deleteAddOnTypeAttribute_trimsAddOnType() {
        ParticipantAddOnType type = new ParticipantAddOnType(1, "IONVB", "Display", "desc", true, new Date(), "a", new Date(), "b");
        ParticipantAddOnTypeAttribute attribute = ParticipantAddOnTypeAttribute.builder()
            .id(100)
            .addOnTypeId(1)
            .addOnTypeAttribute("StatusReason")
            .value("Termination of Service")
            .build();
        
        when(participantAddOnsDao.getByAddOnType("IONVB")).thenReturn(type);
        when(participantAddOnsDao.findParticipantAddOnTypeAttributeById(100)).thenReturn(attribute);
        doNothing().when(participantAddOnsDao).deleteParticipantAddOnTypeAttribute(100);
        
        service.deleteAddOnTypeAttribute("  IONVB  ", 100, inttraPrincipal);
        
        verify(participantAddOnsDao).getByAddOnType("IONVB");
        verify(participantAddOnsDao).deleteParticipantAddOnTypeAttribute(100);
    }
}