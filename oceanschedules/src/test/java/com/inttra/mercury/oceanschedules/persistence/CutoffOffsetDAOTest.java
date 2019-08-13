package com.inttra.mercury.oceanschedules.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.oceanschedules.persistence.cutoffOffset.model.ScheduleCutoffOffset;
import com.inttra.mercury.oceanschedules.persistence.cutoffOffset.ScheduleCutoffOffsetDao;
import com.inttra.mercury.oceanschedules.persistence.cutoffOffset.ScheduleCutoffOffsetMapper;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;


@Category(IntegrationTest.class)
public class CutoffOffsetDAOTest {

    private static ScheduleCutoffOffsetDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(ScheduleCutoffOffsetMapper.class),
            Collections.emptyList(),
            ServiceName.OS
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(ScheduleCutoffOffsetDao.class);
    }

    /**
     * Positive Test - Get list of all cutoff offsets
     */
    @Test
    public void selectAll() throws Exception {
        List<ScheduleCutoffOffset> cutoffOffset = persistenceLayer.getAll();
        assertEquals("Expected 1339 results", 1339, cutoffOffset.size());
    }

    /**
     * Positive Test - Get list of cutoff offsets for ANNU
     */
    @Test
    public void selectByScac() throws Exception {
        List<ScheduleCutoffOffset> cutoffOffset = persistenceLayer.getByScac("ANNU");
        assertEquals("Expected 76 results", 76, cutoffOffset.size());
    }

    /**
     * Positive Test - Get list of cutoff offsets for aNNu (mixed case)
     */
    @Test
    public void selectByScacMC() throws Exception {
        List<ScheduleCutoffOffset> cutoffOffset = persistenceLayer.getByScac("aNNu");
        assertEquals("Expected 76 results", 76, cutoffOffset.size());
    }

    /**
     * Positive Test - Get list of cutoff offsets for scac and location (CMDU	CNSHK	1
     */
    @Test
    public void selectByScacAndUnloc() throws Exception {
        ScheduleCutoffOffset cutoffOffset = persistenceLayer.getByScacAndLocation("CMDU", "CNSHK");
        assertNotNull("Cutoff should be returned", cutoffOffset);
        assertEquals("Cutoff value should be 1", 1, cutoffOffset.getTerminalCutoff());
    }

    /**
     * Negative Test - Get list of cutoff offsets for unknown SCAC
     */
    @Test
    public void selectByUnknownScac() throws Exception {
        List<ScheduleCutoffOffset> cutoffOffset = persistenceLayer.getByScac("ABCD");
        assertEquals("Expected 0 results", 0, cutoffOffset.size());
    }

    /**
     * Negative Test - Get list of cutoff offsets for null SCAC
     */
    @Test
    public void selectByNullScac() throws Exception {
        List<ScheduleCutoffOffset> cutoffOffset = persistenceLayer.getByScac(null);
        assertNull("Should return null value", cutoffOffset);
    }

    /**
     * Negative Test - Get list of cutoff offsets for empty SCAC
     */
    @Test
    public void selectByEmptyScac() throws Exception {
        List<ScheduleCutoffOffset> cutoffOffset = persistenceLayer.getByScac("");
        assertNull("Should return null value", cutoffOffset);
    }

    /**
     * Negative Test - Get cutoff offset for Valid SCAC, empty LOCATION
     */
    @Test
    public void selectByValidScacEmptyUnloc() throws Exception {
        ScheduleCutoffOffset cutoffOffset = persistenceLayer.getByScacAndLocation("CMDU", "");
        assertNull("Should return null value", cutoffOffset);
    }

    /**
     * Negative Test - Get cutoff offset for null SCAC, valid LOCATION
     */
    @Test
    public void selectByNullScacValidUnloc() throws Exception {
        ScheduleCutoffOffset cutoffOffset = persistenceLayer.getByScacAndLocation(null, "GBTEE");
        assertNull("Should return null value", cutoffOffset);
    }

    /**
     * Negative Test - Get list of cutoff offsets for unknown scac and location (CMDU	CNSHK	1
     */
    @Test
    public void selectByUnknownScacAndUnloc() throws Exception {
        ScheduleCutoffOffset cutoffOffset = persistenceLayer.getByScacAndLocation("AAAA", "BBBB");
        assertNull("No cutoff should be returned", cutoffOffset);
    }
}
