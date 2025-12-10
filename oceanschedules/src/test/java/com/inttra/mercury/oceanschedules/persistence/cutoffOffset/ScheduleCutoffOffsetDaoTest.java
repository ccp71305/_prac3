package com.inttra.mercury.oceanschedules.persistence.cutoffOffset;

import com.inttra.mercury.oceanschedules.persistence.cutoffOffset.model.ScheduleCutoffOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleCutoffOffsetDaoTest {

    @Mock
    private ScheduleCutoffOffsetMapper cutoffOffsetMapper;

    private ScheduleCutoffOffsetDao scheduleCutoffOffsetDao;

    @BeforeEach
    void setUp() {
        scheduleCutoffOffsetDao = new ScheduleCutoffOffsetDao(cutoffOffsetMapper);
    }

    @Test
    void testGetAll() {
        List<ScheduleCutoffOffset> expectedList = new ArrayList<>();
        ScheduleCutoffOffset offset1 = new ScheduleCutoffOffset();
        offset1.setScac("MAEU");
        offset1.setUnloc("USLAX");
        ScheduleCutoffOffset offset2 = new ScheduleCutoffOffset();
        offset2.setScac("HLCU");
        offset2.setUnloc("USNYC");
        expectedList.add(offset1);
        expectedList.add(offset2);

        when(cutoffOffsetMapper.selectAll()).thenReturn(expectedList);

        List<ScheduleCutoffOffset> result = scheduleCutoffOffsetDao.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("MAEU", result.get(0).getScac());
        assertEquals("USLAX", result.get(0).getUnloc());
        verify(cutoffOffsetMapper).selectAll();
    }

    @Test
    void testGetAll_EmptyList() {
        when(cutoffOffsetMapper.selectAll()).thenReturn(new ArrayList<>());

        List<ScheduleCutoffOffset> result = scheduleCutoffOffsetDao.getAll();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(cutoffOffsetMapper).selectAll();
    }

    @Test
    void testGetByScac_ValidScac() {
        String scac = "MAEU";
        List<ScheduleCutoffOffset> expectedList = new ArrayList<>();
        ScheduleCutoffOffset offset = new ScheduleCutoffOffset();
        offset.setScac(scac);
        offset.setUnloc("USLAX");
        expectedList.add(offset);

        when(cutoffOffsetMapper.selectByScac(scac)).thenReturn(expectedList);

        List<ScheduleCutoffOffset> result = scheduleCutoffOffsetDao.getByScac(scac);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(scac, result.get(0).getScac());
        verify(cutoffOffsetMapper).selectByScac(scac);
    }

    @Test
    void testGetByScac_NullScac() {
        List<ScheduleCutoffOffset> result = scheduleCutoffOffsetDao.getByScac(null);

        assertNull(result);
        verify(cutoffOffsetMapper, never()).selectByScac(any());
    }

    @Test
    void testGetByScac_EmptyScac() {
        List<ScheduleCutoffOffset> result = scheduleCutoffOffsetDao.getByScac("");

        assertNull(result);
        verify(cutoffOffsetMapper, never()).selectByScac(any());
    }

    @Test
    void testGetByScac_EmptyResult() {
        String scac = "MAEU";
        when(cutoffOffsetMapper.selectByScac(scac)).thenReturn(new ArrayList<>());

        List<ScheduleCutoffOffset> result = scheduleCutoffOffsetDao.getByScac(scac);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(cutoffOffsetMapper).selectByScac(scac);
    }

    @Test
    void testGetByScacAndLocation_ValidInputs() {
        String scac = "MAEU";
        String unloc = "USLAX";
        ScheduleCutoffOffset expectedOffset = new ScheduleCutoffOffset();
        expectedOffset.setScac(scac);
        expectedOffset.setUnloc(unloc);
        expectedOffset.setTerminalCutoff(48);

        when(cutoffOffsetMapper.selectByScacAndLoc(scac, unloc)).thenReturn(expectedOffset);

        ScheduleCutoffOffset result = scheduleCutoffOffsetDao.getByScacAndLocation(scac, unloc);

        assertNotNull(result);
        assertEquals(scac, result.getScac());
        assertEquals(unloc, result.getUnloc());
        assertEquals(48, result.getTerminalCutoff());
        verify(cutoffOffsetMapper).selectByScacAndLoc(scac, unloc);
    }

    @Test
    void testGetByScacAndLocation_NullScac() {
        ScheduleCutoffOffset result = scheduleCutoffOffsetDao.getByScacAndLocation(null, "USLAX");

        assertNull(result);
        verify(cutoffOffsetMapper, never()).selectByScacAndLoc(any(), any());
    }

    @Test
    void testGetByScacAndLocation_EmptyScac() {
        ScheduleCutoffOffset result = scheduleCutoffOffsetDao.getByScacAndLocation("", "USLAX");

        assertNull(result);
        verify(cutoffOffsetMapper, never()).selectByScacAndLoc(any(), any());
    }

    @Test
    void testGetByScacAndLocation_NullUnloc() {
        ScheduleCutoffOffset result = scheduleCutoffOffsetDao.getByScacAndLocation("MAEU", null);

        assertNull(result);
        verify(cutoffOffsetMapper, never()).selectByScacAndLoc(any(), any());
    }

    @Test
    void testGetByScacAndLocation_EmptyUnloc() {
        ScheduleCutoffOffset result = scheduleCutoffOffsetDao.getByScacAndLocation("MAEU", "");

        assertNull(result);
        verify(cutoffOffsetMapper, never()).selectByScacAndLoc(any(), any());
    }

    @Test
    void testGetByScacAndLocation_NotFound() {
        String scac = "MAEU";
        String unloc = "USLAX";
        when(cutoffOffsetMapper.selectByScacAndLoc(scac, unloc)).thenReturn(null);

        ScheduleCutoffOffset result = scheduleCutoffOffsetDao.getByScacAndLocation(scac, unloc);

        assertNull(result);
        verify(cutoffOffsetMapper).selectByScacAndLoc(scac, unloc);
    }

    @Test
    void testGetByScacAndLocation_BothEmpty() {
        ScheduleCutoffOffset result = scheduleCutoffOffsetDao.getByScacAndLocation("", "");

        assertNull(result);
        verify(cutoffOffsetMapper, never()).selectByScacAndLoc(any(), any());
    }

    @Test
    void testGetByScacAndLocation_BothNull() {
        ScheduleCutoffOffset result = scheduleCutoffOffsetDao.getByScacAndLocation(null, null);

        assertNull(result);
        verify(cutoffOffsetMapper, never()).selectByScacAndLoc(any(), any());
    }
}
