package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.model.InttraParticipantAlias;
import com.inttra.mercury.alias.model.InttraParticipantAliasEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ParticipantAliasInttraRepositoryUnitTest {

    @Mock
    private ParticipantAliasInttraMapper mapper;

    private ParticipantAliasInttraRepository uut;

    @BeforeEach
    void setUp() {
        uut = new ParticipantAliasInttraRepository(mapper);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void isAliasExists_returnsTrueWhenAliasExists() {
        when(mapper.findIfAliasExists(any(BigDecimal.class), any(BigDecimal.class), any(BigDecimal.class), anyString())).thenReturn(1);
        
        boolean result = uut.isAliasExists(BigDecimal.ONE, BigDecimal.valueOf(2), BigDecimal.valueOf(3), "test-alias");
        
        assertTrue(result);
        verify(mapper).findIfAliasExists(BigDecimal.ONE, BigDecimal.valueOf(2), BigDecimal.valueOf(3), "test-alias");
    }

    @Test
    void isAliasExists_returnsFalseWhenAliasDoesNotExist() {
        when(mapper.findIfAliasExists(any(BigDecimal.class), any(BigDecimal.class), any(BigDecimal.class), anyString())).thenReturn(0);
        
        boolean result = uut.isAliasExists(BigDecimal.ONE, BigDecimal.valueOf(2), BigDecimal.valueOf(3), "test-alias");
        
        assertFalse(result);
        verify(mapper).findIfAliasExists(BigDecimal.ONE, BigDecimal.valueOf(2), BigDecimal.valueOf(3), "test-alias");
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "alias-name" })
    void isAliasExists_stringBranch(String val) {
        when(mapper.findIfAliasExists(any(BigDecimal.class), any(BigDecimal.class), any(BigDecimal.class), anyString())).thenReturn(0);
        
        assertDoesNotThrow(() -> {
            boolean result = uut.isAliasExists(BigDecimal.ONE, BigDecimal.valueOf(2), BigDecimal.valueOf(3), val);
        });
        
        verify(mapper).findIfAliasExists(any(BigDecimal.class), any(BigDecimal.class), any(BigDecimal.class), eq(val));
    }

    @Test
    void createAlias_createsSuccessfullyWithExistingId() {
        InttraParticipantAlias alias = new InttraParticipantAlias();
        alias.setAliasId(BigDecimal.valueOf(100));
        alias.setAlias("test-alias");
        
        InttraParticipantAlias savedAlias = new InttraParticipantAlias();
        savedAlias.setAliasId(BigDecimal.valueOf(100));
        savedAlias.setAlias("test-alias");
        
        doNothing().when(mapper).createAlias(any(InttraParticipantAlias.class));
        when(mapper.getAliasById(any(BigDecimal.class))).thenReturn(savedAlias);
        
        InttraParticipantAlias result = uut.createAlias(alias);
        
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(100), result.getAliasId());
        verify(mapper).createAlias(alias);
        verify(mapper).getAliasById(BigDecimal.valueOf(100));
    }

    @Test
    void createAlias_generatesIdWhenNull() {
        InttraParticipantAlias alias = new InttraParticipantAlias();
        alias.setAliasId(null);
        alias.setAlias("test-alias");
        
        InttraParticipantAlias savedAlias = new InttraParticipantAlias();
        savedAlias.setAliasId(BigDecimal.valueOf(999));
        
        when(mapper.getNextAliasSequenceNumber()).thenReturn(999L);
        doNothing().when(mapper).createAlias(any(InttraParticipantAlias.class));
        when(mapper.getAliasById(any(BigDecimal.class))).thenReturn(savedAlias);
        
        InttraParticipantAlias result = uut.createAlias(alias);
        
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(999), alias.getAliasId());
        verify(mapper).getNextAliasSequenceNumber();
        verify(mapper).createAlias(alias);
    }

    @Test
    void updateAlias_updatesSuccessfully() {
        InttraParticipantAlias alias = new InttraParticipantAlias();
        alias.setAliasId(BigDecimal.valueOf(100));
        alias.setAlias("updated-alias");
        
        InttraParticipantAlias updatedAlias = new InttraParticipantAlias();
        updatedAlias.setAliasId(BigDecimal.valueOf(100));
        updatedAlias.setAlias("updated-alias");
        
        doNothing().when(mapper).updateAlias(any(InttraParticipantAlias.class));
        when(mapper.getAliasById(any(BigDecimal.class))).thenReturn(updatedAlias);
        
        Optional<InttraParticipantAlias> result = uut.updateAlias(alias);
        
        assertTrue(result.isPresent());
        assertEquals("updated-alias", result.get().getAlias());
        verify(mapper).updateAlias(alias);
        verify(mapper).getAliasById(BigDecimal.valueOf(100));
    }

    @Test
    void updateAlias_returnsEmptyWhenNotFound() {
        InttraParticipantAlias alias = new InttraParticipantAlias();
        alias.setAliasId(BigDecimal.valueOf(999));
        
        doNothing().when(mapper).updateAlias(any(InttraParticipantAlias.class));
        when(mapper.getAliasById(any(BigDecimal.class))).thenReturn(null);
        
        Optional<InttraParticipantAlias> result = uut.updateAlias(alias);
        
        assertFalse(result.isPresent());
        verify(mapper).updateAlias(alias);
        verify(mapper).getAliasById(BigDecimal.valueOf(999));
    }

    @Test
    void getAliasById_returnsAlias() {
        InttraParticipantAlias expected = new InttraParticipantAlias();
        expected.setAliasId(BigDecimal.valueOf(100));
        
        when(mapper.getAliasById(BigDecimal.valueOf(100))).thenReturn(expected);
        
        InttraParticipantAlias result = uut.getAliasById(BigDecimal.valueOf(100));
        
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(100), result.getAliasId());
        verify(mapper).getAliasById(BigDecimal.valueOf(100));
    }

    @Test
    void createAliasEntity_createsSuccessfullyWithExistingId() {
        InttraParticipantAliasEntity entity = new InttraParticipantAliasEntity();
        entity.setAliasEntityId(BigDecimal.valueOf(100));
        
        InttraParticipantAliasEntity savedEntity = new InttraParticipantAliasEntity();
        savedEntity.setAliasEntityId(BigDecimal.valueOf(100));
        
        doNothing().when(mapper).createAliasEntity(any(InttraParticipantAliasEntity.class));
        when(mapper.getAliasEntityById(any(BigDecimal.class))).thenReturn(savedEntity);
        
        InttraParticipantAliasEntity result = uut.createAliasEntity(entity);
        
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(0), entity.getDeleted());
        verify(mapper).createAliasEntity(entity);
    }

    @Test
    void createAliasEntity_generatesIdWhenNull() {
        InttraParticipantAliasEntity entity = new InttraParticipantAliasEntity();
        entity.setAliasEntityId(null);
        
        InttraParticipantAliasEntity savedEntity = new InttraParticipantAliasEntity();
        savedEntity.setAliasEntityId(BigDecimal.valueOf(888));
        
        when(mapper.getNextAliasEntitySequenceNumber()).thenReturn(888L);
        doNothing().when(mapper).createAliasEntity(any(InttraParticipantAliasEntity.class));
        when(mapper.getAliasEntityById(any(BigDecimal.class))).thenReturn(savedEntity);
        
        InttraParticipantAliasEntity result = uut.createAliasEntity(entity);
        
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(888), entity.getAliasEntityId());
        verify(mapper).getNextAliasEntitySequenceNumber();
    }

    @Test
    void updateAliasEntity_updatesSuccessfully() {
        InttraParticipantAliasEntity entity = new InttraParticipantAliasEntity();
        entity.setAliasEntityId(BigDecimal.valueOf(100));
        
        InttraParticipantAliasEntity updatedEntity = new InttraParticipantAliasEntity();
        updatedEntity.setAliasEntityId(BigDecimal.valueOf(100));
        
        doNothing().when(mapper).updateAliasEntity(any(InttraParticipantAliasEntity.class));
        when(mapper.getAliasEntityById(any(BigDecimal.class))).thenReturn(updatedEntity);
        
        InttraParticipantAliasEntity result = uut.updateAliasEntity(entity);
        
        assertNotNull(result);
        verify(mapper).updateAliasEntity(entity);
        verify(mapper).getAliasEntityById(BigDecimal.valueOf(100));
    }

    @Test
    void getAliasEntityById_returnsEntity() {
        InttraParticipantAliasEntity expected = new InttraParticipantAliasEntity();
        expected.setAliasEntityId(BigDecimal.valueOf(100));
        
        when(mapper.getAliasEntityById(BigDecimal.valueOf(100))).thenReturn(expected);
        
        InttraParticipantAliasEntity result = uut.getAliasEntityById(BigDecimal.valueOf(100));
        
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(100), result.getAliasEntityId());
        verify(mapper).getAliasEntityById(BigDecimal.valueOf(100));
    }

    @Test
    void getAliasEntitySequenceValue_returnsSequence() {
        when(mapper.getNextAliasEntitySequenceNumber()).thenReturn(777L);
        
        BigDecimal result = uut.getAliasEntitySequenceValue();
        
        assertEquals(BigDecimal.valueOf(777), result);
        verify(mapper).getNextAliasEntitySequenceNumber();
    }

    @Test
    void getAliasSequenceValue_returnsSequence() {
        when(mapper.getNextAliasSequenceNumber()).thenReturn(666L);
        
        BigDecimal result = uut.getAliasSequenceValue();
        
        assertEquals(BigDecimal.valueOf(666), result);
        verify(mapper).getNextAliasSequenceNumber();
    }

    @Test
    void getAliasEntity_returnsEntity() {
        InttraParticipantAliasEntity expected = new InttraParticipantAliasEntity();
        expected.setAliasEntityId(BigDecimal.valueOf(100));
        
        when(mapper.getAliasEntityByEntityInfo(anyInt(), any(BigDecimal.class), any(BigDecimal.class), any(BigDecimal.class))).thenReturn(expected);
        
        InttraParticipantAliasEntity result = uut.getAliasEntity(1, BigDecimal.ONE, BigDecimal.valueOf(2), BigDecimal.valueOf(3));
        
        assertNotNull(result);
        verify(mapper).getAliasEntityByEntityInfo(1, BigDecimal.ONE, BigDecimal.valueOf(2), BigDecimal.valueOf(3));
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1, 100 })
    void getAliasEntity_intBranch(int val) {
        when(mapper.getAliasEntityByEntityInfo(anyInt(), any(BigDecimal.class), any(BigDecimal.class), any(BigDecimal.class))).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            InttraParticipantAliasEntity result = uut.getAliasEntity(val, BigDecimal.ONE, BigDecimal.valueOf(2), BigDecimal.valueOf(3));
        });
    }

    @Test
    void getAlias_returnsAlias() {
        InttraParticipantAlias expected = new InttraParticipantAlias();
        expected.setAlias("test-alias");
        
        when(mapper.getAlias(anyString(), any(BigDecimal.class), any(BigDecimal.class))).thenReturn(expected);
        
        InttraParticipantAlias result = uut.getAlias("test-alias", BigDecimal.ONE, BigDecimal.valueOf(2));
        
        assertNotNull(result);
        assertEquals("test-alias", result.getAlias());
        verify(mapper).getAlias("test-alias", BigDecimal.ONE, BigDecimal.valueOf(2));
    }

    @Test
    void getESAliases_returnsListOfAliases() {
        List<ESAlias> expected = new ArrayList<>();
        ESAlias alias1 = new ESAlias();
        alias1.setAlias("alias1");
        expected.add(alias1);
        
        when(mapper.getESAliases(anyString(), anyString())).thenReturn(expected);
        
        List<ESAlias> result = uut.getESAliases("company1", "COMPANY");
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mapper).getESAliases("company1", "COMPANY");
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "COMPANY" })
    void getESAliases_stringBranch(String val) {
        when(mapper.getESAliases(anyString(), anyString())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            List<ESAlias> result = uut.getESAliases("company1", val);
        });
    }

    @Test
    void updateEDIFlagsForAllESAlias_updatesSuccessfully() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("test-alias");
        
        doNothing().when(mapper).updateEDIFlagsForAllESAlias(any(ESAlias.class));
        
        assertDoesNotThrow(() -> {
            uut.updateEDIFlagsForAllESAlias(esAlias);
        });
        
        verify(mapper).updateEDIFlagsForAllESAlias(esAlias);
    }

    @Test
    void addESAlias_addsSuccessfully() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("new-alias");
        
        doNothing().when(mapper).insertESAlias(any(ESAlias.class));
        
        assertDoesNotThrow(() -> {
            uut.addESAlias(esAlias);
        });
        
        verify(mapper).insertESAlias(esAlias);
    }

    @Test
    void deactivateESAlias_deactivatesSuccessfully() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("alias-to-deactivate");
        
        doNothing().when(mapper).deactivateESAlias(any(ESAlias.class));
        
        assertDoesNotThrow(() -> {
            uut.deactivateESAlias(esAlias);
        });
        
        verify(mapper).deactivateESAlias(esAlias);
    }

    @Test
    void esAliasPresentInDB_returnsTrueWhenExists() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("existing-alias");
        
        when(mapper.getESAliasCountInDB(any(ESAlias.class))).thenReturn(1);
        
        boolean result = uut.esAliasPresentInDB(esAlias);
        
        assertTrue(result);
        verify(mapper).getESAliasCountInDB(esAlias);
    }

    @Test
    void esAliasPresentInDB_returnsFalseWhenNotExists() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("non-existing-alias");
        
        when(mapper.getESAliasCountInDB(any(ESAlias.class))).thenReturn(0);
        
        boolean result = uut.esAliasPresentInDB(esAlias);
        
        assertFalse(result);
        verify(mapper).getESAliasCountInDB(esAlias);
    }
}
