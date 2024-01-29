package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance;

import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailDao;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.SIMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

public class SiDetailDaoTest {

    @Mock
    private SIMapper siMapper;

    private SiDetailDao siDetailDao;

    @Before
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
//        expectedSiDetailsList.add(new SIDetail(/* SIDetail object properties */));
        expectedSiDetailsList.add(new SIDetail(/* SIDetail object properties */));

        // Mock the siMapper.getSiDetails method to return the expected list of SIDetail objects
        when(siMapper.getSiDetails(batchedFilterIdList)).thenReturn(expectedSiDetailsList);

        // Call the getSiDetails method and verify the result
        List<SIDetail> actualSiDetailsList = siDetailDao.getSiDetails(batchedFilterIdList);
        assertEquals(expectedSiDetailsList, actualSiDetailsList);
    }

    @Test
    public void testGetSiDetailsEmptyList() {
        // Test Case 2: Verify that the getSiDetails method returns an empty list

        // Define the test data
        List<String> batchedFilterIdList = new ArrayList<>();

        // Mock the siMapper.getSiDetails method to return an empty list
        when(siMapper.getSiDetails(batchedFilterIdList)).thenReturn(new ArrayList<>());

        // Call the getSiDetails method and verify that it returns an empty list
        List<SIDetail> actualSiDetailsList = siDetailDao.getSiDetails(batchedFilterIdList);
        assertEquals(0, actualSiDetailsList.size());
    }
}