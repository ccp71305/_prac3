package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.domain.ScheduleCutoffOffset;
import com.inttra.mercury.oceanschedules.domain.ScheduleVesselDetails;
import com.inttra.mercury.oceanschedules.persistence.ScheduleCutoffOffsetDao;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.ScheduleCutoffOffsetMapper;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.VesselDetails;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CutoffOffsetServiceTest {

    /**
     * Vessel Details Service should always return one object
     * If request has a value for IMO, then that value will be set in the response
     * If request doesn't have a value for IMO, then the response will have only null values
     */
    private CutoffOffsetService service;
    private ScheduleCutoffOffsetMapper mockMapper;
    private List<ScheduleCutoffOffset> testList = new ArrayList<>();
    private ScheduleCutoffOffset testCutoffOffset;

    @Before
    public void setUp() throws Exception {
        mockMapper = mock(ScheduleCutoffOffsetMapper.class);
        service = new CutoffOffsetService(new ScheduleCutoffOffsetDao(mockMapper));
        testCutoffOffset =ScheduleCutoffOffset.builder()
                .Id(1)
                .scac("ANNU")
                .unLocode("USNYC")
                .terminalCutoff(2)
                .build();
        testList.add( testCutoffOffset );

        testList.add( ScheduleCutoffOffset.builder()
                .Id(1)
                .scac("ANNU")
                .unLocode("SGSIN")
                .terminalCutoff(3)
                .build() );

        testList.add( ScheduleCutoffOffset.builder()
                .Id(1)
                .scac("ANNU")
                .unLocode("CHSHA")
                .terminalCutoff(1)
                .build() );

        testList.add( ScheduleCutoffOffset.builder()
                .Id(1)
                .scac("ANNU")
                .unLocode("USLAX")
                .terminalCutoff(4)
                .build() );
    }

    /**
     * Get all cutoff offsets
     */
    @Test
    public void getAllCutoffOffsets()  {
        try {
            when(mockMapper.selectAll())
                    .thenReturn(testList);
            Optional<List<CutoffOffset>> cutoffOffsetList = service.getAll();
            assertTrue(cutoffOffsetList.isPresent());
            assertEquals("Execpted count is 4", 4,cutoffOffsetList.get().size());
        } catch (IOException ex) {
            Assert.fail(ex.getMessage());
        }
    }

    /**
     * Get all cutoff offsets for a given SCAC
     */
    @Test
    public void getCutoffOffsetsByScac()  {
        try {
            when(mockMapper.selectByScac("ANNU"))
                    .thenReturn(testList);
            Optional<List<CutoffOffset>> cutoffOffsetList = service.getByScac("ANNU");
            assertTrue(cutoffOffsetList.isPresent());
            assertEquals("Execpted count is 4", 4,cutoffOffsetList.get().size());
        } catch (IOException ex) {
            Assert.fail(ex.getMessage());
        }
    }

    /**
     * Get cutoff offset for a given SCAC and UNLOC
     */
    @Test
    public void getCutoffOffsetsByScacAndUnloc()  {
        try {
            when(mockMapper.selectByScacAndLoc("ANNU", "USNYC"))
                    .thenReturn(testCutoffOffset);
            Optional<CutoffOffset> cutoffOffset = service.getByScacAndLocation("ANNU", "USNYC");
            assertTrue(cutoffOffset.isPresent());
            assertEquals("Execpted cutoff value is 2", 2,cutoffOffset.get().getTerminalCutoff());
        } catch (IOException ex) {
            Assert.fail(ex.getMessage());
        }
    }

    /**
     * Null should be returned as no scac was provided
     */
    @Test
    public void getCutoffOffsetsByNullScac()  {
        try {
            when(mockMapper.selectByScac(null))
                    .thenReturn(null);
            Optional<List<CutoffOffset>> cutoffOffsetList = service.getByScac(null);
            assertFalse(cutoffOffsetList.isPresent());
        } catch (IOException ex) {
            Assert.fail(ex.getMessage());
        }
    }

    /**
     * Null should be returned as no scac was provided
     */
    @Test
    public void getCutoffOffsetsByEmptyScac()  {
        try {
            when(mockMapper.selectByScac(""))
                    .thenReturn(null);
            Optional<List<CutoffOffset>> cutoffOffsetList = service.getByScac("");
            assertFalse(cutoffOffsetList.isPresent());
        } catch (IOException ex) {
            Assert.fail(ex.getMessage());
        }
    }

    /**
     * Null should be returned as no scac was provided
     */
    @Test
    public void getCutoffOffsetsByEmptyScacValidUnloc()  {
        try {
            when(mockMapper.selectByScacAndLoc("", "USNYC"))
                    .thenReturn(null);
            Optional<CutoffOffset> cutoffOffset = service.getByScacAndLocation("", "IDJKT");
            assertFalse(cutoffOffset.isPresent());
        } catch (IOException ex) {
            Assert.fail(ex.getMessage());
        }
    }

    /**
     * Null should be returned as no unloc was provided
     */
    @Test
    public void getCutoffOffsetsByValidScacNullUnloc()  {
        try {
            when(mockMapper.selectByScacAndLoc("ANNU", null))
                    .thenReturn(null);
            Optional<CutoffOffset> cutoffOffset = service.getByScacAndLocation("ANNU", null);
            assertFalse(cutoffOffset.isPresent());
        } catch (IOException ex) {
            Assert.fail(ex.getMessage());
        }
    }
}