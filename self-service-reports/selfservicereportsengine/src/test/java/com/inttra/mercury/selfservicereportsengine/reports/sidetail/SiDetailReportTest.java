package com.inttra.mercury.selfservicereportsengine.reports.sidetail;

import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailDao;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.SIMapper;
import junit.framework.TestCase;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

public class SiDetailReportTest extends TestCase {


    @Mock
    private SIMapper siMapper;
    private SiDetailDao siDetailDao;
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        siDetailDao = new SiDetailDao(siMapper);
    }

    @Test
    public void testGetSiDetails() {
        // Test Case 1: Verify that the getSiDetails method returns the expected list of SIDetail objects

        // Define the test data
        List<String> batchedFilterIdList = new ArrayList<>();
        batchedFilterIdList.add("filterId1");
        batchedFilterIdList.add("filterId2");

        // Create a list of SIDetail objects to be returned by the siMapper.getSiDetails method
        List<SIDetail> expectedSiDetailsList = new ArrayList<>();
        expectedSiDetailsList.add(new SIDetail(/* SIDetail object properties */));
        expectedSiDetailsList.add(new SIDetail(/* SIDetail object properties */));

        // Mock the siMapper.getSiDetails method to return the expected list of SIDetail objects
        when(siMapper.getSiDetails(batchedFilterIdList)).thenReturn(expectedSiDetailsList);

        // Call the getSiDetails method and verify the result
        List<SIDetail> actualSiDetailsList = siDetailDao.getSiDetails(batchedFilterIdList);
        assertEquals(expectedSiDetailsList, actualSiDetailsList);
    }


}