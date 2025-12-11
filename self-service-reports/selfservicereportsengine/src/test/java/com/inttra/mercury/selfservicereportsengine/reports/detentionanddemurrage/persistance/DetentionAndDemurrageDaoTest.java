package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.model.DetentionDemurrage;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.mapper.DetentionAndDemurrageMapper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DetentionAndDemurrageDaoTest {

    @Mock
    private DetentionAndDemurrageMapper detentionAndDemurrageMapper;

    @Mock
    private GeographyMapper geographyMapper;

    private DetentionAndDemurrageDao dao;

    @Before
    public void setUp() {
        dao = new DetentionAndDemurrageDao(detentionAndDemurrageMapper, geographyMapper);
    }

    // ============= Constructor Tests =============

    @Test
    public void testConstructor() {
        assertNotNull("DAO should not be null", dao);
    }

    @Test
    public void testConstructor_WithValidMappers() {
        DetentionAndDemurrageDao testDao = new DetentionAndDemurrageDao(detentionAndDemurrageMapper, geographyMapper);
        assertNotNull("DAO should be created successfully", testDao);
    }

    // ============= getDetentionDetails Tests =============

    @Test
    public void testGetDetentionDetails_WithValidParameters() {
        RequestParameters params = RequestParameters.builder().requestId(123L).build();
        List<LocationCode> locationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build()
        );
        long requestId = 123L;

        List<DetentionDemurrage> expectedList = Arrays.asList(
                new DetentionDemurrage(),
                new DetentionDemurrage()
        );

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, false))
                .thenReturn(expectedList);

        List<DetentionDemurrage> result = dao.getDetentionDetails(params, locationCodes, requestId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 2 detention records", 2, result.size());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, locationCodes, requestId, false);
    }

    @Test
    public void testGetDetentionDetails_WithEmptyLocationCodes() {
        RequestParameters params = RequestParameters.builder().requestId(456L).build();
        List<LocationCode> locationCodes = new ArrayList<>();
        long requestId = 456L;

        List<DetentionDemurrage> expectedList = Arrays.asList(new DetentionDemurrage());

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, false))
                .thenReturn(expectedList);

        List<DetentionDemurrage> result = dao.getDetentionDetails(params, locationCodes, requestId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 1 detention record", 1, result.size());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, locationCodes, requestId, false);
    }

    @Test
    public void testGetDetentionDetails_ReturnsEmptyList() {
        RequestParameters params = RequestParameters.builder().requestId(789L).build();
        List<LocationCode> locationCodes = Collections.emptyList();
        long requestId = 789L;

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, false))
                .thenReturn(Collections.emptyList());

        List<DetentionDemurrage> result = dao.getDetentionDetails(params, locationCodes, requestId);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, locationCodes, requestId, false);
    }

    @Test
    public void testGetDetentionDetails_WithMultipleLocationCodes() {
        RequestParameters params = RequestParameters.builder().requestId(999L).build();
        List<LocationCode> locationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("USLAX").build(),
                LocationCode.builder().geographyAreaId(3L).unlocCode("GBLON").build()
        );
        long requestId = 999L;

        List<DetentionDemurrage> expectedList = Arrays.asList(
                new DetentionDemurrage(),
                new DetentionDemurrage(),
                new DetentionDemurrage(),
                new DetentionDemurrage(),
                new DetentionDemurrage()
        );

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, false))
                .thenReturn(expectedList);

        List<DetentionDemurrage> result = dao.getDetentionDetails(params, locationCodes, requestId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 5 detention records", 5, result.size());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, locationCodes, requestId, false);
    }

    @Test
    public void testGetDetentionDetails_WithNullLocationCodes() {
        RequestParameters params = RequestParameters.builder().requestId(111L).build();
        long requestId = 111L;

        List<DetentionDemurrage> expectedList = new ArrayList<>();

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, null, requestId, false))
                .thenReturn(expectedList);

        List<DetentionDemurrage> result = dao.getDetentionDetails(params, null, requestId);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, null, requestId, false);
    }

    @Test
    public void testGetDetentionDetails_PassesFalseFlag() {
        RequestParameters params = RequestParameters.builder().requestId(222L).build();
        List<LocationCode> locationCodes = Collections.emptyList();
        long requestId = 222L;

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, false))
                .thenReturn(Collections.emptyList());

        dao.getDetentionDetails(params, locationCodes, requestId);

        // Verify that false is passed as the last parameter (isDemurrage flag)
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(
                eq(params),
                eq(locationCodes),
                eq(requestId),
                eq(false)
        );
    }

    // ============= getDemurrageDetails Tests =============

    @Test
    public void testGetDemurrageDetails_WithValidParameters() {
        RequestParameters params = RequestParameters.builder().requestId(123L).build();
        List<LocationCode> locationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build()
        );
        long requestId = 123L;

        List<DetentionDemurrage> expectedList = Arrays.asList(
                new DetentionDemurrage(),
                new DetentionDemurrage(),
                new DetentionDemurrage()
        );

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, true))
                .thenReturn(expectedList);

        List<DetentionDemurrage> result = dao.getDemurrageDetails(params, locationCodes, requestId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 3 demurrage records", 3, result.size());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, locationCodes, requestId, true);
    }

    @Test
    public void testGetDemurrageDetails_WithEmptyLocationCodes() {
        RequestParameters params = RequestParameters.builder().requestId(456L).build();
        List<LocationCode> locationCodes = new ArrayList<>();
        long requestId = 456L;

        List<DetentionDemurrage> expectedList = Arrays.asList(
                new DetentionDemurrage(),
                new DetentionDemurrage()
        );

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, true))
                .thenReturn(expectedList);

        List<DetentionDemurrage> result = dao.getDemurrageDetails(params, locationCodes, requestId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 2 demurrage records", 2, result.size());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, locationCodes, requestId, true);
    }

    @Test
    public void testGetDemurrageDetails_ReturnsEmptyList() {
        RequestParameters params = RequestParameters.builder().requestId(789L).build();
        List<LocationCode> locationCodes = Collections.emptyList();
        long requestId = 789L;

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, true))
                .thenReturn(Collections.emptyList());

        List<DetentionDemurrage> result = dao.getDemurrageDetails(params, locationCodes, requestId);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, locationCodes, requestId, true);
    }

    @Test
    public void testGetDemurrageDetails_WithMultipleLocationCodes() {
        RequestParameters params = RequestParameters.builder().requestId(999L).build();
        List<LocationCode> locationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("USLAX").build()
        );
        long requestId = 999L;

        List<DetentionDemurrage> expectedList = Arrays.asList(
                new DetentionDemurrage(),
                new DetentionDemurrage(),
                new DetentionDemurrage(),
                new DetentionDemurrage()
        );

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, true))
                .thenReturn(expectedList);

        List<DetentionDemurrage> result = dao.getDemurrageDetails(params, locationCodes, requestId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 4 demurrage records", 4, result.size());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, locationCodes, requestId, true);
    }

    @Test
    public void testGetDemurrageDetails_WithNullLocationCodes() {
        RequestParameters params = RequestParameters.builder().requestId(111L).build();
        long requestId = 111L;

        List<DetentionDemurrage> expectedList = new ArrayList<>();

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, null, requestId, true))
                .thenReturn(expectedList);

        List<DetentionDemurrage> result = dao.getDemurrageDetails(params, null, requestId);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, null, requestId, true);
    }

    @Test
    public void testGetDemurrageDetails_PassesTrueFlag() {
        RequestParameters params = RequestParameters.builder().requestId(222L).build();
        List<LocationCode> locationCodes = Collections.emptyList();
        long requestId = 222L;

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, locationCodes, requestId, true))
                .thenReturn(Collections.emptyList());

        dao.getDemurrageDetails(params, locationCodes, requestId);

        // Verify that true is passed as the last parameter (isDemurrage flag)
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(
                eq(params),
                eq(locationCodes),
                eq(requestId),
                eq(true)
        );
    }

    // ============= getLocationCode Tests =============

    @Test
    public void testGetLocationCode_WithValidList() {
        List<String> geographyIds = Arrays.asList("123", "456", "789");
        List<LocationCode> expectedList = Arrays.asList(
                LocationCode.builder().geographyAreaId(123L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(456L).unlocCode("USLAX").build(),
                LocationCode.builder().geographyAreaId(789L).unlocCode("GBLON").build()
        );

        when(geographyMapper.getLocationCodes(geographyIds)).thenReturn(expectedList);

        List<LocationCode> result = dao.getLocationCode(geographyIds);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 3 location codes", 3, result.size());
        assertEquals("First location should be USNYC", "USNYC", result.get(0).getUnlocCode());
        assertEquals("Second location should be USLAX", "USLAX", result.get(1).getUnlocCode());
        assertEquals("Third location should be GBLON", "GBLON", result.get(2).getUnlocCode());
        verify(geographyMapper).getLocationCodes(geographyIds);
    }

    @Test
    public void testGetLocationCode_WithEmptyList() {
        List<String> geographyIds = Collections.emptyList();
        List<LocationCode> expectedList = Collections.emptyList();

        when(geographyMapper.getLocationCodes(geographyIds)).thenReturn(expectedList);

        List<LocationCode> result = dao.getLocationCode(geographyIds);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(geographyMapper).getLocationCodes(geographyIds);
    }

    @Test
    public void testGetLocationCode_WithSingleId() {
        List<String> geographyIds = Arrays.asList("999");
        List<LocationCode> expectedList = Arrays.asList(
                LocationCode.builder().geographyAreaId(999L).unlocCode("JPYOK").build()
        );

        when(geographyMapper.getLocationCodes(geographyIds)).thenReturn(expectedList);

        List<LocationCode> result = dao.getLocationCode(geographyIds);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 1 location code", 1, result.size());
        assertEquals("Location should be JPYOK", "JPYOK", result.get(0).getUnlocCode());
        verify(geographyMapper).getLocationCodes(geographyIds);
    }

    @Test
    public void testGetLocationCode_WithNullList() {
        when(geographyMapper.getLocationCodes(null)).thenReturn(Collections.emptyList());

        List<LocationCode> result = dao.getLocationCode(null);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(geographyMapper).getLocationCodes(null);
    }

    @Test
    public void testGetLocationCode_WithLargeList() {
        List<String> geographyIds = Arrays.asList(
                "1", "2", "3", "4", "5", "6", "7", "8", "9", "10"
        );
        List<LocationCode> expectedList = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            expectedList.add(LocationCode.builder()
                    .geographyAreaId((long) i)
                    .unlocCode("LOC" + i)
                    .build());
        }

        when(geographyMapper.getLocationCodes(geographyIds)).thenReturn(expectedList);

        List<LocationCode> result = dao.getLocationCode(geographyIds);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 10 location codes", 10, result.size());
        verify(geographyMapper).getLocationCodes(geographyIds);
    }

    // ============= Integration/Interaction Tests =============

    @Test
    public void testMultipleMethodCalls_VerifyIndependence() {
        RequestParameters params = RequestParameters.builder().requestId(123L).build();
        List<LocationCode> locationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build()
        );
        long requestId = 123L;

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(any(), any(), anyLong(), eq(false)))
                .thenReturn(Arrays.asList(new DetentionDemurrage()));
        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(any(), any(), anyLong(), eq(true)))
                .thenReturn(Arrays.asList(new DetentionDemurrage(), new DetentionDemurrage()));

        List<DetentionDemurrage> detentionResult = dao.getDetentionDetails(params, locationCodes, requestId);
        List<DetentionDemurrage> demurrageResult = dao.getDemurrageDetails(params, locationCodes, requestId);

        assertEquals("Detention should return 1 record", 1, detentionResult.size());
        assertEquals("Demurrage should return 2 records", 2, demurrageResult.size());
        verify(detentionAndDemurrageMapper, times(1)).getDetentionDemurrageDetails(any(), any(), anyLong(), eq(false));
        verify(detentionAndDemurrageMapper, times(1)).getDetentionDemurrageDetails(any(), any(), anyLong(), eq(true));
    }

    @Test
    public void testGetLocationCodeAndGetDetentionDetails_Sequence() {
        List<String> geographyIds = Arrays.asList("123");
        List<LocationCode> locationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(123L).unlocCode("USNYC").build()
        );

        when(geographyMapper.getLocationCodes(geographyIds)).thenReturn(locationCodes);

        List<LocationCode> retrievedLocations = dao.getLocationCode(geographyIds);

        RequestParameters params = RequestParameters.builder().requestId(456L).build();
        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params, retrievedLocations, 456L, false))
                .thenReturn(Arrays.asList(new DetentionDemurrage()));

        List<DetentionDemurrage> detentionResult = dao.getDetentionDetails(params, retrievedLocations, 456L);

        assertNotNull("Retrieved locations should not be null", retrievedLocations);
        assertNotNull("Detention result should not be null", detentionResult);
        assertEquals("Should have 1 location", 1, retrievedLocations.size());
        assertEquals("Should have 1 detention record", 1, detentionResult.size());
        verify(geographyMapper).getLocationCodes(geographyIds);
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params, retrievedLocations, 456L, false);
    }

    @Test
    public void testDaoWithDifferentRequestIds() {
        RequestParameters params1 = RequestParameters.builder().requestId(111L).build();
        RequestParameters params2 = RequestParameters.builder().requestId(222L).build();
        List<LocationCode> locationCodes = Collections.emptyList();

        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params1, locationCodes, 111L, false))
                .thenReturn(Arrays.asList(new DetentionDemurrage()));
        when(detentionAndDemurrageMapper.getDetentionDemurrageDetails(params2, locationCodes, 222L, false))
                .thenReturn(Arrays.asList(new DetentionDemurrage(), new DetentionDemurrage()));

        List<DetentionDemurrage> result1 = dao.getDetentionDetails(params1, locationCodes, 111L);
        List<DetentionDemurrage> result2 = dao.getDetentionDetails(params2, locationCodes, 222L);

        assertEquals("First request should return 1 record", 1, result1.size());
        assertEquals("Second request should return 2 records", 2, result2.size());
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params1, locationCodes, 111L, false);
        verify(detentionAndDemurrageMapper).getDetentionDemurrageDetails(params2, locationCodes, 222L, false);
    }
}
