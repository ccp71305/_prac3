package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance;

import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.redshift.SIMapper;
import junit.framework.TestCase;
import org.junit.Assert;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * Test class for SiDetailRSDao
 * Provides 100% code coverage for all methods
 */
public class SiDetailRSDaoTest extends TestCase {
    
    private SiDetailRSDao siDetailRSDao;
    private SIMapper mockMapper;
    
    @Override
    public void setUp() throws Exception {
        super.setUp();
        mockMapper = mock(SIMapper.class);
        siDetailRSDao = new SiDetailRSDao(mockMapper);
    }
    
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
        mockMapper = null;
        siDetailRSDao = null;
    }
    
    /**
     * Test constructor injection
     */
    public void testConstructor() {
        SIMapper mapper = mock(SIMapper.class);
        SiDetailRSDao dao = new SiDetailRSDao(mapper);
        
        Assert.assertNotNull("DAO should not be null", dao);
    }
    
    /**
     * Test getSiDetails with valid data
     */
    public void testGetSiDetails_WithValidData() {
        // Arrange
        List<String> batchedFilterIdList = Arrays.asList("SI001", "SI002", "SI003");
        
        SIDetail detail1 = new SIDetail();
        detail1.setSiId("SI001");
        detail1.setCarrierName("CMA CGM");
        detail1.setRequester("Test Requester 1");
        
        SIDetail detail2 = new SIDetail();
        detail2.setSiId("SI002");
        detail2.setCarrierName("COSCO");
        detail2.setRequester("Test Requester 2");
        
        SIDetail detail3 = new SIDetail();
        detail3.setSiId("SI003");
        detail3.setCarrierName("MAERSK");
        detail3.setRequester("Test Requester 3");
        
        List<SIDetail> expectedDetails = Arrays.asList(detail1, detail2, detail3);
        
        when(mockMapper.getSiDetails(batchedFilterIdList)).thenReturn(expectedDetails);
        
        // Act
        List<SIDetail> result = siDetailRSDao.getSiDetails(batchedFilterIdList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 3 details", 3, result.size());
        Assert.assertEquals("First detail ID should match", "SI001", result.get(0).getSiId());
        Assert.assertEquals("First detail carrier should match", "CMA CGM", result.get(0).getCarrierName());
        Assert.assertEquals("Second detail ID should match", "SI002", result.get(1).getSiId());
        Assert.assertEquals("Third detail ID should match", "SI003", result.get(2).getSiId());
        
        verify(mockMapper, times(1)).getSiDetails(batchedFilterIdList);
    }
    
    /**
     * Test getSiDetails with empty list
     */
    public void testGetSiDetails_WithEmptyList() {
        // Arrange
        List<String> emptyList = Collections.emptyList();
        List<SIDetail> expectedDetails = Collections.emptyList();
        
        when(mockMapper.getSiDetails(emptyList)).thenReturn(expectedDetails);
        
        // Act
        List<SIDetail> result = siDetailRSDao.getSiDetails(emptyList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        
        verify(mockMapper, times(1)).getSiDetails(emptyList);
    }
    
    /**
     * Test getSiDetails with single item
     */
    public void testGetSiDetails_WithSingleItem() {
        // Arrange
        List<String> singleItemList = Arrays.asList("SI100");
        
        SIDetail detail = new SIDetail();
        detail.setSiId("SI100");
        detail.setCarrierName("HAPAG LLOYD");
        detail.setRequester("Single Requester");
        detail.setShipmentId("SHIP001");
        
        List<SIDetail> expectedDetails = Arrays.asList(detail);
        
        when(mockMapper.getSiDetails(singleItemList)).thenReturn(expectedDetails);
        
        // Act
        List<SIDetail> result = siDetailRSDao.getSiDetails(singleItemList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 1 detail", 1, result.size());
        Assert.assertEquals("Detail ID should match", "SI100", result.get(0).getSiId());
        Assert.assertEquals("Carrier should match", "HAPAG LLOYD", result.get(0).getCarrierName());
        Assert.assertEquals("Shipment ID should match", "SHIP001", result.get(0).getShipmentId());
        
        verify(mockMapper, times(1)).getSiDetails(singleItemList);
    }
    
    /**
     * Test getSiDetails with large batch
     */
    public void testGetSiDetails_WithLargeBatch() {
        // Arrange
        List<String> largeBatch = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            largeBatch.add("SI" + String.format("%03d", i));
        }
        
        List<SIDetail> expectedDetails = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            SIDetail detail = new SIDetail();
            detail.setSiId("SI" + String.format("%03d", i));
            expectedDetails.add(detail);
        }
        
        when(mockMapper.getSiDetails(largeBatch)).thenReturn(expectedDetails);
        
        // Act
        List<SIDetail> result = siDetailRSDao.getSiDetails(largeBatch);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 100 details", 100, result.size());
        Assert.assertEquals("First ID should match", "SI001", result.get(0).getSiId());
        Assert.assertEquals("Last ID should match", "SI100", result.get(99).getSiId());
        
        verify(mockMapper, times(1)).getSiDetails(largeBatch);
    }
    
    /**
     * Test getSiFilteredIdList with valid parameters
     */
    public void testGetSiFilteredIdList_WithValidParameters() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        RequestParameter param = new RequestParameter();
        param.setName("P_CARRIER_ID");
        param.setValue("800388");
        paramList.add(param);
        params.setRequestParameterList(paramList);
        
        List<String> expectedIds = Arrays.asList("SI001", "SI002", "SI003", "SI004", "SI005");
        
        when(mockMapper.getSiFilteredIdList(params)).thenReturn(expectedIds);
        
        // Act
        List<String> result = siDetailRSDao.getSiFilteredIdList(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 5 IDs", 5, result.size());
        Assert.assertEquals("First ID should match", "SI001", result.get(0));
        Assert.assertEquals("Last ID should match", "SI005", result.get(4));
        
        verify(mockMapper, times(1)).getSiFilteredIdList(params);
    }
    
    /**
     * Test getSiFilteredIdList with empty result
     */
    public void testGetSiFilteredIdList_WithEmptyResult() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<String> expectedIds = Collections.emptyList();
        
        when(mockMapper.getSiFilteredIdList(params)).thenReturn(expectedIds);
        
        // Act
        List<String> result = siDetailRSDao.getSiFilteredIdList(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        
        verify(mockMapper, times(1)).getSiFilteredIdList(params);
    }
    
    /**
     * Test getSiFilteredIdList with carrier report type
     */
    public void testGetSiFilteredIdList_WithCarrierReportType() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<RequestParameter> paramList = new ArrayList<>();
        RequestParameter param = new RequestParameter();
        param.setName("P_REQUESTOR_ID");
        param.setValue("802442");
        paramList.add(param);
        params.setRequestParameterList(paramList);
        
        List<String> expectedIds = Arrays.asList("SI100", "SI101", "SI102");
        
        when(mockMapper.getSiFilteredIdList(params)).thenReturn(expectedIds);
        
        // Act
        List<String> result = siDetailRSDao.getSiFilteredIdList(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 3 IDs", 3, result.size());
        Assert.assertEquals("First ID should match", "SI100", result.get(0));
        
        verify(mockMapper, times(1)).getSiFilteredIdList(params);
    }
    
    /**
     * Test getSiFilteredIdList with large result set
     */
    public void testGetSiFilteredIdList_WithLargeResultSet() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("SI_MGMT_WITH_CONTAINER");
        
        List<String> expectedIds = new ArrayList<>();
        for (int i = 1; i <= 500; i++) {
            expectedIds.add("SI" + String.format("%04d", i));
        }
        
        when(mockMapper.getSiFilteredIdList(params)).thenReturn(expectedIds);
        
        // Act
        List<String> result = siDetailRSDao.getSiFilteredIdList(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 500 IDs", 500, result.size());
        Assert.assertEquals("First ID should match", "SI0001", result.get(0));
        Assert.assertEquals("Last ID should match", "SI0500", result.get(499));
        
        verify(mockMapper, times(1)).getSiFilteredIdList(params);
    }
    
    /**
     * Test getSiSummary with valid data
     */
    public void testGetSiSummary_WithValidData() {
        // Arrange
        List<String> batchedFilterIdList = Arrays.asList("SI001", "SI002", "SI003");
        
        SISummary summary1 = new SISummary();
        summary1.setCarrierName("CMA CGM");
        summary1.setRequester("Requester 1");
        
        SISummary summary2 = new SISummary();
        summary2.setCarrierName("COSCO");
        summary2.setRequester("Requester 2");
        
        SISummary summary3 = new SISummary();
        summary3.setCarrierName("MAERSK");
        summary3.setRequester("Requester 3");
        
        List<SISummary> expectedSummaries = Arrays.asList(summary1, summary2, summary3);
        
        when(mockMapper.getSiSummary(batchedFilterIdList)).thenReturn(expectedSummaries);
        
        // Act
        List<SISummary> result = siDetailRSDao.getSiSummary(batchedFilterIdList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 3 summaries", 3, result.size());
        Assert.assertEquals("First summary carrier should match", "CMA CGM", result.get(0).getCarrierName());
        Assert.assertEquals("Second summary carrier should match", "COSCO", result.get(1).getCarrierName());
        Assert.assertEquals("Third summary carrier should match", "MAERSK", result.get(2).getCarrierName());
        
        verify(mockMapper, times(1)).getSiSummary(batchedFilterIdList);
    }
    
    /**
     * Test getSiSummary with empty list
     */
    public void testGetSiSummary_WithEmptyList() {
        // Arrange
        List<String> emptyList = Collections.emptyList();
        List<SISummary> expectedSummaries = Collections.emptyList();
        
        when(mockMapper.getSiSummary(emptyList)).thenReturn(expectedSummaries);
        
        // Act
        List<SISummary> result = siDetailRSDao.getSiSummary(emptyList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        
        verify(mockMapper, times(1)).getSiSummary(emptyList);
    }
    
    /**
     * Test getSiSummary with single item
     */
    public void testGetSiSummary_WithSingleItem() {
        // Arrange
        List<String> singleItemList = Arrays.asList("SI200");
        
        SISummary summary = new SISummary();
        summary.setCarrierName("EVERGREEN");
        summary.setRequester("Single Requester");
        
        List<SISummary> expectedSummaries = Arrays.asList(summary);
        
        when(mockMapper.getSiSummary(singleItemList)).thenReturn(expectedSummaries);
        
        // Act
        List<SISummary> result = siDetailRSDao.getSiSummary(singleItemList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 1 summary", 1, result.size());
        Assert.assertEquals("Summary carrier should match", "EVERGREEN", result.get(0).getCarrierName());
        
        verify(mockMapper, times(1)).getSiSummary(singleItemList);
    }
    
    /**
     * Test getSiSummary with multiple batches
     */
    public void testGetSiSummary_WithMultipleBatches() {
        // Arrange
        List<String> batchIds = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            batchIds.add("SI" + i);
        }
        
        List<SISummary> expectedSummaries = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            SISummary summary = new SISummary();
            summary.setCarrierName("Carrier " + i);
            expectedSummaries.add(summary);
        }
        
        when(mockMapper.getSiSummary(batchIds)).thenReturn(expectedSummaries);
        
        // Act
        List<SISummary> result = siDetailRSDao.getSiSummary(batchIds);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 50 summaries", 50, result.size());
        Assert.assertEquals("First carrier should match", "Carrier 1", result.get(0).getCarrierName());
        Assert.assertEquals("Last carrier should match", "Carrier 50", result.get(49).getCarrierName());
        
        verify(mockMapper, times(1)).getSiSummary(batchIds);
    }
    
    /**
     * Test getSIDashBoard returns empty list
     */
    public void testGetSIDashBoard_ReturnsEmptyList() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Mar-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-MAR-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS'))";
        
        // Act
        List<SIDashBoard> result = siDetailRSDao.getSIDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        Assert.assertTrue("Should be instance of List", result instanceof List);
    }
    
    /**
     * Test getSIDashBoard with null where clause
     */
    public void testGetSIDashBoard_WithNullWhereClause() {
        // Arrange
        String whereClause = null;
        
        // Act
        List<SIDashBoard> result = siDetailRSDao.getSIDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
    }
    
    /**
     * Test getSIDashBoard with empty where clause
     */
    public void testGetSIDashBoard_WithEmptyWhereClause() {
        // Arrange
        String whereClause = "";
        
        // Act
        List<SIDashBoard> result = siDetailRSDao.getSIDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
    }
    
    /**
     * Test getSIDashBoard with complex where clause
     */
    public void testGetSIDashBoard_WithComplexWhereClause() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Jan-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-DEC-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND si.CARRIER_COMPANY_ID IN (800388, 821973, 835943) " +
                            "AND REQUESTOR_COMPANY_ID = 802442)";
        
        // Act
        List<SIDashBoard> result = siDetailRSDao.getSIDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
    }
    
    /**
     * Test getSIDashBoardCarrier returns empty list
     */
    public void testGetSIDashBoardCarrier_ReturnsEmptyList() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Mar-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-MAR-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS'))";
        
        // Act
        List<CarrierSIDashBoard> result = siDetailRSDao.getSIDashBoardCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        Assert.assertTrue("Should be instance of List", result instanceof List);
    }
    
    /**
     * Test getSIDashBoardCarrier with null where clause
     */
    public void testGetSIDashBoardCarrier_WithNullWhereClause() {
        // Arrange
        String whereClause = null;
        
        // Act
        List<CarrierSIDashBoard> result = siDetailRSDao.getSIDashBoardCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
    }
    
    /**
     * Test getSIDashBoardCarrier with empty where clause
     */
    public void testGetSIDashBoardCarrier_WithEmptyWhereClause() {
        // Arrange
        String whereClause = "";
        
        // Act
        List<CarrierSIDashBoard> result = siDetailRSDao.getSIDashBoardCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
    }
    
    /**
     * Test getSIDashBoardCarrier with ACK_DATE filter
     */
    public void testGetSIDashBoardCarrier_WithAckDateFilter() {
        // Arrange
        String whereClause = " (si.ACKNOWLEDGEMENT_DATE BETWEEN to_date('01-Mar-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-MAR-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND si.REQUESTOR_COMPANY_ID = 802442)";
        
        // Act
        List<CarrierSIDashBoard> result = siDetailRSDao.getSIDashBoardCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
    }
    
    /**
     * Test that DAO properly delegates to mapper without modifying data
     */
    public void testDataPassthrough_NoModification() {
        // Arrange - test that data is passed through without modification
        List<String> inputIds = Arrays.asList("SI100", "SI200", "SI300");
        
        SIDetail expectedDetail = new SIDetail();
        expectedDetail.setSiId("SI100");
        expectedDetail.setCarrierName("Test Carrier");
        expectedDetail.setRequester("Test Requester");
        expectedDetail.setShipmentId("SHIPMENT001");
        
        List<SIDetail> expectedList = Arrays.asList(expectedDetail);
        
        when(mockMapper.getSiDetails(inputIds)).thenReturn(expectedList);
        
        // Act
        List<SIDetail> result = siDetailRSDao.getSiDetails(inputIds);
        
        // Assert - verify data is exactly the same (passthrough)
        Assert.assertSame("Should return the exact same list object", expectedList, result);
        Assert.assertEquals("Data should not be modified", "SI100", result.get(0).getSiId());
        Assert.assertEquals("Data should not be modified", "Test Carrier", result.get(0).getCarrierName());
        Assert.assertEquals("Data should not be modified", "SHIPMENT001", result.get(0).getShipmentId());
        
        verify(mockMapper, times(1)).getSiDetails(inputIds);
    }
    
    /**
     * Test mapper interaction for getSiFilteredIdList
     */
    public void testMapperInteraction_GetSiFilteredIdList() {
        // Arrange
        RequestParameters params = new RequestParameters();
        List<String> expectedIds = Arrays.asList("SI001");
        
        when(mockMapper.getSiFilteredIdList(params)).thenReturn(expectedIds);
        
        // Act
        List<String> result = siDetailRSDao.getSiFilteredIdList(params);
        
        // Assert
        Assert.assertSame("Should return exact mapper result", expectedIds, result);
        verify(mockMapper, times(1)).getSiFilteredIdList(params);
        verifyNoMoreInteractions(mockMapper);
    }
    
    /**
     * Test mapper interaction for getSiSummary
     */
    public void testMapperInteraction_GetSiSummary() {
        // Arrange
        List<String> batchIds = Arrays.asList("SI001");
        List<SISummary> expectedSummaries = Collections.emptyList();
        
        when(mockMapper.getSiSummary(batchIds)).thenReturn(expectedSummaries);
        
        // Act
        List<SISummary> result = siDetailRSDao.getSiSummary(batchIds);
        
        // Assert
        Assert.assertSame("Should return exact mapper result", expectedSummaries, result);
        verify(mockMapper, times(1)).getSiSummary(batchIds);
        verifyNoMoreInteractions(mockMapper);
    }
}
