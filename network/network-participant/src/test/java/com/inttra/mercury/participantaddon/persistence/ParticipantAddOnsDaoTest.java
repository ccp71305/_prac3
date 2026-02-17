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

    @Test
    void upsertParticipantAddOnAttribute_insertsWhenAttributeDoesNotExist() {
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnId(1);
        attr.setAddOnAttributeType("StatusReason");
        attr.setValue("Test value");
        when(participantAddOnsMapper.findAttributeByAddOnIdAndType(1, "StatusReason")).thenReturn(null);
        when(participantAddOnsMapper.insertParticipantAddOnAttribute(attr)).thenReturn(1);
        int result = dao.upsertParticipantAddOnAttribute(attr);
        assertEquals(1, result);
        verify(participantAddOnsMapper).findAttributeByAddOnIdAndType(1, "StatusReason");
        verify(participantAddOnsMapper).insertParticipantAddOnAttribute(attr);
        verify(participantAddOnsMapper, never()).updateParticipantAddOnAttribute(any());
    }

    @Test
    void upsertParticipantAddOnAttribute_updatesWhenAttributeExists() {
        ParticipantAddOnAttribute existing = new ParticipantAddOnAttribute();
        existing.setId(10);
        existing.setCreatedBy("user1");
        existing.setCreatedDate(new java.util.Date());
        ParticipantAddOnAttribute attr = new ParticipantAddOnAttribute();
        attr.setAddOnId(1);
        attr.setAddOnAttributeType("StatusReason");
        attr.setValue("Updated value");
        when(participantAddOnsMapper.findAttributeByAddOnIdAndType(1, "StatusReason")).thenReturn(existing);
        when(participantAddOnsMapper.updateParticipantAddOnAttribute(attr)).thenReturn(1);
        int result = dao.upsertParticipantAddOnAttribute(attr);
        assertEquals(1, result);
        assertEquals(10, attr.getId());
        assertEquals("user1", attr.getCreatedBy());
        assertNotNull(attr.getCreatedDate());
        verify(participantAddOnsMapper).findAttributeByAddOnIdAndType(1, "StatusReason");
        verify(participantAddOnsMapper).updateParticipantAddOnAttribute(attr);
        verify(participantAddOnsMapper, never()).insertParticipantAddOnAttribute(any());
    }

    @Test
    void upsertParticipantAddOnAttributes_withNullList() {
        dao.upsertParticipantAddOnAttributes(null);
        verify(participantAddOnsMapper, never()).findAttributeByAddOnIdAndType(anyInt(), anyString());
        verify(participantAddOnsMapper, never()).insertParticipantAddOnAttribute(any());
        verify(participantAddOnsMapper, never()).updateParticipantAddOnAttribute(any());
    }

    @Test
    void upsertParticipantAddOnAttributes_withEmptyList() {
        dao.upsertParticipantAddOnAttributes(List.of());
        verify(participantAddOnsMapper, never()).findAttributeByAddOnIdAndType(anyInt(), anyString());
        verify(participantAddOnsMapper, never()).insertParticipantAddOnAttribute(any());
        verify(participantAddOnsMapper, never()).updateParticipantAddOnAttribute(any());
    }

    @Test
    void upsertParticipantAddOnAttributes_withMultipleAttributes() {
        ParticipantAddOnAttribute attr1 = new ParticipantAddOnAttribute();
        attr1.setAddOnId(1);
        attr1.setAddOnAttributeType("StatusReason");
        attr1.setValue("Value1");
        ParticipantAddOnAttribute attr2 = new ParticipantAddOnAttribute();
        attr2.setAddOnId(1);
        attr2.setAddOnAttributeType("Notes");
        attr2.setValue("Value2");
        ParticipantAddOnAttribute existing = new ParticipantAddOnAttribute();
        existing.setId(10);
        existing.setCreatedBy("user1");
        existing.setCreatedDate(new java.util.Date());
        when(participantAddOnsMapper.findAttributeByAddOnIdAndType(1, "StatusReason")).thenReturn(null);
        when(participantAddOnsMapper.findAttributeByAddOnIdAndType(1, "Notes")).thenReturn(existing);
        when(participantAddOnsMapper.insertParticipantAddOnAttribute(attr1)).thenReturn(1);
        when(participantAddOnsMapper.updateParticipantAddOnAttribute(attr2)).thenReturn(1);
        dao.upsertParticipantAddOnAttributes(List.of(attr1, attr2));
        verify(participantAddOnsMapper).insertParticipantAddOnAttribute(attr1);
        verify(participantAddOnsMapper).updateParticipantAddOnAttribute(attr2);
    }

    @Test
    void findAddOnByAddOnId_returnsEnrichedAddOn() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setId(42);
        addOn.setStatus("CONFIRMED");
        when(participantAddOnsMapper.findAddOnByAddOnId(42)).thenReturn(addOn);
        when(participantAddOnsMapper.findAttributesByAddOnId(42)).thenReturn(List.of(new ParticipantAddOnAttribute()));
        ParticipantAddOn result = dao.findAddOnByAddOnId(42);
        assertNotNull(result);
        assertEquals(42, result.getId());
        assertNotNull(result.getAttributes());
        verify(participantAddOnsMapper).findAddOnByAddOnId(42);
        verify(participantAddOnsMapper).findAttributesByAddOnId(42);
    }

    @Test
    void findAddOnByAddOnId_returnsNullIfNotFound() {
        when(participantAddOnsMapper.findAddOnByAddOnId(42)).thenReturn(null);
        ParticipantAddOn result = dao.findAddOnByAddOnId(42);
        assertNull(result);
        verify(participantAddOnsMapper).findAddOnByAddOnId(42);
        verify(participantAddOnsMapper, never()).findAttributesByAddOnId(anyInt());
    }

    @Test
    void deleteByNetworkParticipantIdAndAddOnId_deletesAttributesAndAddOn() {
        doNothing().when(participantAddOnsMapper).deleteParticipantAddOnAttributeByAddOnId(5);
        doNothing().when(participantAddOnsMapper).deleteByNetworkParticipantIdAndAddOnId(10, 5);
        dao.deleteByNetworkParticipantIdAndAddOnId(10, 5);
        verify(participantAddOnsMapper).deleteParticipantAddOnAttributeByAddOnId(5);
        verify(participantAddOnsMapper).deleteByNetworkParticipantIdAndAddOnId(10, 5);
    }

    @Test
    void findByNetworkParticipantId_returnsEmptyListWhenMapperReturnsEmptyList() {
        when(participantAddOnsMapper.findByNetworkParticipantId(1)).thenReturn(List.of());
        List<ParticipantAddOn> result = dao.findByNetworkParticipantId(1);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findByNetworkParticipantId_enrichesMultipleAddOns() {
        ParticipantAddOn addOn1 = new ParticipantAddOn();
        addOn1.setId(1);
        addOn1.setStatus("ENROLLED");
        ParticipantAddOn addOn2 = new ParticipantAddOn();
        addOn2.setId(2);
        addOn2.setStatus("DECLINED");
        List<ParticipantAddOnAttribute> attrs1 = List.of(new ParticipantAddOnAttribute());
        List<ParticipantAddOnAttribute> attrs2 = List.of(new ParticipantAddOnAttribute(), new ParticipantAddOnAttribute());
        when(participantAddOnsMapper.findByNetworkParticipantId(10)).thenReturn(List.of(addOn1, addOn2));
        when(participantAddOnsMapper.findAttributesByAddOnId(1)).thenReturn(attrs1);
        when(participantAddOnsMapper.findAttributesByAddOnId(2)).thenReturn(attrs2);
        List<ParticipantAddOn> result = dao.findByNetworkParticipantId(10);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getId());
        assertEquals(1, result.get(0).getAttributes().size());
        assertEquals(2, result.get(1).getId());
        assertEquals(2, result.get(1).getAttributes().size());
        verify(participantAddOnsMapper).findAttributesByAddOnId(1);
        verify(participantAddOnsMapper).findAttributesByAddOnId(2);
    }

    @Test
    void getByAddOnType_returnsNullWhenNotFound() {
        when(participantAddOnsMapper.getByAddOnType("NONEXISTENT")).thenReturn(null);
        ParticipantAddOnType result = dao.getByAddOnType("NONEXISTENT");
        assertNull(result);
        verify(participantAddOnsMapper).getByAddOnType("NONEXISTENT");
    }

    @Test
    void insertParticipantAddOn_returnsZeroWhenInsertFails() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        when(participantAddOnsMapper.insertParticipantAddOn(addOn)).thenReturn(0);
        int result = dao.insertParticipantAddOn(addOn);
        assertEquals(0, result);
        verify(participantAddOnsMapper).insertParticipantAddOn(addOn);
    }

    @Test
    void updateParticipantAddOn_returnsZeroWhenUpdateFails() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        when(participantAddOnsMapper.updateParticipantAddOn(addOn)).thenReturn(0);
        int result = dao.updateParticipantAddOn(addOn);
        assertEquals(0, result);
        verify(participantAddOnsMapper).updateParticipantAddOn(addOn);
    }
}