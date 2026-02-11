package com.inttra.mercury.participantaddon.persistence;

import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnAttribute;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;
import com.inttra.mercury.participantaddon.util.ParticipantAddOnUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ParticipantAddOnsDaoTest {

    @Mock
    private ParticipantAddOnsMapper participantAddOnsMapper;

    private ParticipantAddOnsDao dao;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        dao = new ParticipantAddOnsDao(participantAddOnsMapper);
    }

    @Test
    void insertParticipantAddOn_delegatesToMapper() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        when(participantAddOnsMapper.insertParticipantAddOn(addOn)).thenReturn(1);
        int result = dao.insertParticipantAddOn(addOn);
        assertEquals(1, result);
        verify(participantAddOnsMapper).insertParticipantAddOn(addOn);
    }

    @Test
    void updateParticipantAddOn_delegatesToMapper() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        when(participantAddOnsMapper.updateParticipantAddOn(addOn)).thenReturn(1);
        int result = dao.updateParticipantAddOn(addOn);
        assertEquals(1, result);
        verify(participantAddOnsMapper).updateParticipantAddOn(addOn);
    }

    @Test
    void getByAddOnType_delegatesToMapper() {
        ParticipantAddOnType type = new ParticipantAddOnType();
        when(participantAddOnsMapper.getByAddOnType("TYPE")).thenReturn(type);
        ParticipantAddOnType result = dao.getByAddOnType("TYPE");
        assertSame(type, result);
    }

    @Test
    void insertParticipantAddOnAttribute_delegatesToMapper() {
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        when(participantAddOnsMapper.insertParticipantAddOnAttribute(attr)).thenReturn(1);
        int result = dao.insertParticipantAddOnAttribute(attr);
        assertEquals(1, result);
        verify(participantAddOnsMapper).insertParticipantAddOnAttribute(attr);
    }

    @Test
    void findByNetworkParticipantIdAndAddOnType_returnsEnrichedAddOn() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setId(42);
        addOn.setStatus("ENROLLED");
        when(participantAddOnsMapper.findByNetworkParticipantIdAndAddOnType(1, 2)).thenReturn(addOn);
        when(participantAddOnsMapper.findAttributesByAddOnId(42)).thenReturn(List.of(new ParticipantAddOnAttribute()));
        ParticipantAddOn result = dao.findByNetworkParticipantIdAndAddOnType(1, 2);
        assertNotNull(result);
        assertEquals(42, result.getId());
        assertNotNull(result.getAttributes());
    }

    @Test
    void findByNetworkParticipantIdAndAddOnType_returnsNullIfNotFound() {
        when(participantAddOnsMapper.findByNetworkParticipantIdAndAddOnType(1, 2)).thenReturn(null);
        ParticipantAddOn result = dao.findByNetworkParticipantIdAndAddOnType(1, 2);
        assertNull(result);
    }

    @Test
    void findByNetworkParticipantId_returnsEnrichedList() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setId(42);
        addOn.setStatus("ENROLLED");
        when(participantAddOnsMapper.findByNetworkParticipantId(1)).thenReturn(List.of(addOn));
        when(participantAddOnsMapper.findAttributesByAddOnId(42)).thenReturn(List.of(new ParticipantAddOnAttribute()));
        List<ParticipantAddOn> result = dao.findByNetworkParticipantId(1);
        assertEquals(1, result.size());
        assertEquals(42, result.get(0).getId());
        assertNotNull(result.get(0).getAttributes());
    }

    @Test
    void findByNetworkParticipantId_returnsNullIfMapperReturnsNull() {
        when(participantAddOnsMapper.findByNetworkParticipantId(1)).thenReturn(null);
        List<ParticipantAddOn> result = dao.findByNetworkParticipantId(1);
        assertNull(result);
    }
}