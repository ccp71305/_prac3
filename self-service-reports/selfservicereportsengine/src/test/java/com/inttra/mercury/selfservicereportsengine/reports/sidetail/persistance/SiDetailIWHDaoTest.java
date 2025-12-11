package com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance;

import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.CarrierSIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDashBoard;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SIDetail;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.model.SISummary;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.oracle.SIDetailIWHMapper;
import junit.framework.TestCase;
import org.junit.Assert;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * Test class for SiDetailIWHDao
 * Provides 100% code coverage for all methods
 */
public class SiDetailIWHDaoTest extends TestCase {
    
    private SiDetailIWHDao siDetailIWHDao;
    private SIDetailIWHMapper mockMapper;
    
    @Override
    public void setUp() throws Exception {
        super.setUp();
        mockMapper = mock(SIDetailIWHMapper.class);
        siDetailIWHDao = new SiDetailIWHDao(mockMapper);
    }
    
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
        mockMapper = null;
        siDetailIWHDao = null;
    }
    
    /**
     * Test constructor injection
     */
    public void testConstructor() {
        SIDetailIWHMapper mapper = mock(SIDetailIWHMapper.class);
        SiDetailIWHDao dao = new SiDetailIWHDao(mapper);
        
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
        detail1.setCarrierName("Carrier 1");
        
        SIDetail detail2 = new SIDetail();
        detail2.setSiId("SI002");
        detail2.setCarrierName("Carrier 2");
        
        SIDetail detail3 = new SIDetail();
        detail3.setSiId("SI003");
        detail3.setCarrierName("Carrier 3");
        
        List<SIDetail> expectedDetails = Arrays.asList(detail1, detail2, detail3);
        
        when(mockMapper.getIWHSIDetails(batchedFilterIdList)).thenReturn(expectedDetails);
        
        // Act
        List<SIDetail> result = siDetailIWHDao.getSiDetails(batchedFilterIdList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 3 details", 3, result.size());
        Assert.assertEquals("First detail ID should match", "SI001", result.get(0).getSiId());
        Assert.assertEquals("Second detail ID should match", "SI002", result.get(1).getSiId());
        Assert.assertEquals("Third detail ID should match", "SI003", result.get(2).getSiId());
        
        verify(mockMapper, times(1)).getIWHSIDetails(batchedFilterIdList);
    }
    
    /**
     * Test getSiDetails with empty list
     */
    public void testGetSiDetails_WithEmptyList() {
        // Arrange
        List<String> emptyList = Collections.emptyList();
        List<SIDetail> expectedDetails = Collections.emptyList();
        
        when(mockMapper.getIWHSIDetails(emptyList)).thenReturn(expectedDetails);
        
        // Act
        List<SIDetail> result = siDetailIWHDao.getSiDetails(emptyList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        
        verify(mockMapper, times(1)).getIWHSIDetails(emptyList);
    }
    
    /**
     * Test getSiDetails with single item
     */
    public void testGetSiDetails_WithSingleItem() {
        // Arrange
        List<String> singleItemList = Arrays.asList("SI001");
        
        SIDetail detail = new SIDetail();
        detail.setSiId("SI001");
        detail.setCarrierName("Test Carrier");
        
        List<SIDetail> expectedDetails = Arrays.asList(detail);
        
        when(mockMapper.getIWHSIDetails(singleItemList)).thenReturn(expectedDetails);
        
        // Act
        List<SIDetail> result = siDetailIWHDao.getSiDetails(singleItemList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 1 detail", 1, result.size());
        Assert.assertEquals("Detail ID should match", "SI001", result.get(0).getSiId());
        
        verify(mockMapper, times(1)).getIWHSIDetails(singleItemList);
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
        List<String> result = siDetailIWHDao.getSiFilteredIdList(params);
        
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
        List<String> result = siDetailIWHDao.getSiFilteredIdList(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        
        verify(mockMapper, times(1)).getSiFilteredIdList(params);
    }
    
    /**
     * Test getSiFilteredIdList with large result set
     */
    public void testGetSiFilteredIdList_WithLargeResultSet() {
        // Arrange
        RequestParameters params = new RequestParameters();
        params.setReportShortName("CAR_SI_MGMT_WITH_CONTAINER");
        
        List<String> expectedIds = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            expectedIds.add("SI" + String.format("%04d", i));
        }
        
        when(mockMapper.getSiFilteredIdList(params)).thenReturn(expectedIds);
        
        // Act
        List<String> result = siDetailIWHDao.getSiFilteredIdList(params);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 1000 IDs", 1000, result.size());
        Assert.assertEquals("First ID should match", "SI0001", result.get(0));
        Assert.assertEquals("Last ID should match", "SI1000", result.get(999));
        
        verify(mockMapper, times(1)).getSiFilteredIdList(params);
    }
    
    /**
     * Test getSiSummary with valid data
     */
    public void testGetSiSummary_WithValidData() {
        // Arrange
        List<String> batchedFilterIdList = Arrays.asList("SI001", "SI002", "SI003");
        
        SISummary summary1 = new SISummary();
        summary1.setCarrierName("Carrier 1");
        
        SISummary summary2 = new SISummary();
        summary2.setCarrierName("Carrier 2");
        
        SISummary summary3 = new SISummary();
        summary3.setCarrierName("Carrier 3");
        
        List<SISummary> expectedSummaries = Arrays.asList(summary1, summary2, summary3);
        
        when(mockMapper.getIWHSISummary(batchedFilterIdList)).thenReturn(expectedSummaries);
        
        // Act
        List<SISummary> result = siDetailIWHDao.getSiSummary(batchedFilterIdList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 3 summaries", 3, result.size());
        Assert.assertEquals("First summary carrier should match", "Carrier 1", result.get(0).getCarrierName());
        Assert.assertEquals("Second summary carrier should match", "Carrier 2", result.get(1).getCarrierName());
        Assert.assertEquals("Third summary carrier should match", "Carrier 3", result.get(2).getCarrierName());
        
        verify(mockMapper, times(1)).getIWHSISummary(batchedFilterIdList);
    }
    
    /**
     * Test getSiSummary with empty list
     */
    public void testGetSiSummary_WithEmptyList() {
        // Arrange
        List<String> emptyList = Collections.emptyList();
        List<SISummary> expectedSummaries = Collections.emptyList();
        
        when(mockMapper.getIWHSISummary(emptyList)).thenReturn(expectedSummaries);
        
        // Act
        List<SISummary> result = siDetailIWHDao.getSiSummary(emptyList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        
        verify(mockMapper, times(1)).getIWHSISummary(emptyList);
    }
    
    /**
     * Test getSiSummary with single item
     */
    public void testGetSiSummary_WithSingleItem() {
        // Arrange
        List<String> singleItemList = Arrays.asList("SI001");
        
        SISummary summary = new SISummary();
        summary.setCarrierName("Test Carrier");
        
        List<SISummary> expectedSummaries = Arrays.asList(summary);
        
        when(mockMapper.getIWHSISummary(singleItemList)).thenReturn(expectedSummaries);
        
        // Act
        List<SISummary> result = siDetailIWHDao.getSiSummary(singleItemList);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 1 summary", 1, result.size());
        Assert.assertEquals("Summary carrier should match", "Test Carrier", result.get(0).getCarrierName());
        
        verify(mockMapper, times(1)).getIWHSISummary(singleItemList);
    }
    
    /**
     * Test getSIDashBoard with valid where clause
     */
    public void testGetSIDashBoard_WithValidWhereClause() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Mar-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-MAR-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND si.CARRIER_COMPANY_ID IN (800388, 821973))";
        
        SIDashBoard dashboard1 = new SIDashBoard();
        dashboard1.setCarrierCompanyName("CMA CGM");
        dashboard1.setOriginalSiId("100");
        
        SIDashBoard dashboard2 = new SIDashBoard();
        dashboard2.setCarrierCompanyName("COSCO");
        dashboard2.setOriginalSiId("150");
        
        List<SIDashBoard> expectedDashboards = Arrays.asList(dashboard1, dashboard2);
        
        when(mockMapper.getIWHSIDashBoard(whereClause)).thenReturn(expectedDashboards);
        
        // Act
        List<SIDashBoard> result = siDetailIWHDao.getSIDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 2 dashboards", 2, result.size());
        Assert.assertEquals("First dashboard carrier should match", "CMA CGM", result.get(0).getCarrierCompanyName());
        Assert.assertEquals("Second dashboard carrier should match", "COSCO", result.get(1).getCarrierCompanyName());
        Assert.assertEquals("First dashboard SI count should match", "100", result.get(0).getOriginalSiId());
        
        verify(mockMapper, times(1)).getIWHSIDashBoard(whereClause);
    }
    
    /**
     * Test getSIDashBoard with empty where clause
     */
    public void testGetSIDashBoard_WithEmptyWhereClause() {
        // Arrange
        String whereClause = "";
        
        List<SIDashBoard> expectedDashboards = Collections.emptyList();
        
        when(mockMapper.getIWHSIDashBoard(whereClause)).thenReturn(expectedDashboards);
        
        // Act
        List<SIDashBoard> result = siDetailIWHDao.getSIDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        
        verify(mockMapper, times(1)).getIWHSIDashBoard(whereClause);
    }
    
    /**
     * Test getSIDashBoard with complex where clause
     */
    public void testGetSIDashBoard_WithComplexWhereClause() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Jan-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-DEC-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND si.CARRIER_COMPANY_ID IN (800388, 821973, 835943) " +
                            "AND REQUESTOR_COMPANY_ID = 802442 " +
                            "AND si.MAIN_TRANSPORT_NAME = 'MAERSK SEATTLE')";
        
        SIDashBoard dashboard = new SIDashBoard();
        dashboard.setCarrierCompanyName("MAERSK");
        dashboard.setOriginalSiId("75");
        
        List<SIDashBoard> expectedDashboards = Arrays.asList(dashboard);
        
        when(mockMapper.getIWHSIDashBoard(whereClause)).thenReturn(expectedDashboards);
        
        // Act
        List<SIDashBoard> result = siDetailIWHDao.getSIDashBoard(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 1 dashboard", 1, result.size());
        Assert.assertEquals("Dashboard carrier should match", "MAERSK", result.get(0).getCarrierCompanyName());
        
        verify(mockMapper, times(1)).getIWHSIDashBoard(whereClause);
    }
    
    /**
     * Test getSIDashBoardCarrier with valid where clause
     */
    public void testGetSIDashBoardCarrier_WithValidWhereClause() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Mar-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-MAR-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND si.CARRIER_COMPANY_ID IN (800388, 821973))";
        
        CarrierSIDashBoard carrierDashboard1 = new CarrierSIDashBoard();
        carrierDashboard1.setRequesterCompanyName("CMA CGM");
        carrierDashboard1.setOriginalSiId("200");
        
        CarrierSIDashBoard carrierDashboard2 = new CarrierSIDashBoard();
        carrierDashboard2.setRequesterCompanyName("COSCO");
        carrierDashboard2.setOriginalSiId("180");
        
        List<CarrierSIDashBoard> expectedDashboards = Arrays.asList(carrierDashboard1, carrierDashboard2);
        
        when(mockMapper.getIWHSIDashBoardForCarrierr(whereClause)).thenReturn(expectedDashboards);
        
        // Act
        List<CarrierSIDashBoard> result = siDetailIWHDao.getSIDashBoardCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 2 carrier dashboards", 2, result.size());
        Assert.assertEquals("First carrier dashboard name should match", "CMA CGM", result.get(0).getRequesterCompanyName());
        Assert.assertEquals("Second carrier dashboard name should match", "COSCO", result.get(1).getRequesterCompanyName());
        Assert.assertEquals("First carrier dashboard SI count should match", "200", result.get(0).getOriginalSiId());
        Assert.assertEquals("Second carrier dashboard SI count should match", "180", result.get(1).getOriginalSiId());
        
        verify(mockMapper, times(1)).getIWHSIDashBoardForCarrierr(whereClause);
    }
    
    /**
     * Test getSIDashBoardCarrier with empty where clause
     */
    public void testGetSIDashBoardCarrier_WithEmptyWhereClause() {
        // Arrange
        String whereClause = "";
        
        List<CarrierSIDashBoard> expectedDashboards = Collections.emptyList();
        
        when(mockMapper.getIWHSIDashBoardForCarrierr(whereClause)).thenReturn(expectedDashboards);
        
        // Act
        List<CarrierSIDashBoard> result = siDetailIWHDao.getSIDashBoardCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return empty list", 0, result.size());
        
        verify(mockMapper, times(1)).getIWHSIDashBoardForCarrierr(whereClause);
    }
    
    /**
     * Test getSIDashBoardCarrier with single carrier
     */
    public void testGetSIDashBoardCarrier_WithSingleCarrier() {
        // Arrange
        String whereClause = " (si.REVISION_DATE BETWEEN to_date('01-Mar-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-MAR-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND si.CARRIER_COMPANY_ID = 800388)";
        
        CarrierSIDashBoard carrierDashboard = new CarrierSIDashBoard();
        carrierDashboard.setRequesterCompanyName("CMA CGM");
        carrierDashboard.setOriginalSiId("250");
        carrierDashboard.setSentByInttraToCarrierCount("245");
        carrierDashboard.setAcceptedAskStatus("230");
        
        List<CarrierSIDashBoard> expectedDashboards = Arrays.asList(carrierDashboard);
        
        when(mockMapper.getIWHSIDashBoardForCarrierr(whereClause)).thenReturn(expectedDashboards);
        
        // Act
        List<CarrierSIDashBoard> result = siDetailIWHDao.getSIDashBoardCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 1 carrier dashboard", 1, result.size());
        Assert.assertEquals("Carrier dashboard name should match", "CMA CGM", result.get(0).getRequesterCompanyName());
        Assert.assertEquals("Original SI count should match", "250", result.get(0).getOriginalSiId());
        Assert.assertEquals("Sent count should match", "245", result.get(0).getSentByInttraToCarrierCount());
        Assert.assertEquals("Accepted count should match", "230", result.get(0).getAcceptedAskStatus());
        
        verify(mockMapper, times(1)).getIWHSIDashBoardForCarrierr(whereClause);
    }
    
    /**
     * Test getSIDashBoardCarrier with ACK_DATE filter
     */
    public void testGetSIDashBoardCarrier_WithAckDateFilter() {
        // Arrange
        String whereClause = " (si.ACKNOWLEDGEMENT_DATE BETWEEN to_date('01-Mar-2025 00:00:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND TO_DATE('31-MAR-2025 23:59:00', 'DD-MON-YYYY HH24:MI:SS') " +
                            "AND si.REQUESTOR_COMPANY_ID = 802442)";
        
        CarrierSIDashBoard carrierDashboard1 = new CarrierSIDashBoard();
        carrierDashboard1.setRequesterCompanyName("HAPAG LLOYD");
        carrierDashboard1.setOriginalSiId("120");
        
        CarrierSIDashBoard carrierDashboard2 = new CarrierSIDashBoard();
        carrierDashboard2.setRequesterCompanyName("MSC");
        carrierDashboard2.setOriginalSiId("135");
        
        CarrierSIDashBoard carrierDashboard3 = new CarrierSIDashBoard();
        carrierDashboard3.setRequesterCompanyName("EVERGREEN");
        carrierDashboard3.setOriginalSiId("98");
        
        List<CarrierSIDashBoard> expectedDashboards = Arrays.asList(carrierDashboard1, carrierDashboard2, carrierDashboard3);
        
        when(mockMapper.getIWHSIDashBoardForCarrierr(whereClause)).thenReturn(expectedDashboards);
        
        // Act
        List<CarrierSIDashBoard> result = siDetailIWHDao.getSIDashBoardCarrier(whereClause);
        
        // Assert
        Assert.assertNotNull("Result should not be null", result);
        Assert.assertEquals("Should return 3 carrier dashboards", 3, result.size());
        Assert.assertEquals("First carrier should match", "HAPAG LLOYD", result.get(0).getRequesterCompanyName());
        Assert.assertEquals("Second carrier should match", "MSC", result.get(1).getRequesterCompanyName());
        Assert.assertEquals("Third carrier should match", "EVERGREEN", result.get(2).getRequesterCompanyName());
        
        verify(mockMapper, times(1)).getIWHSIDashBoardForCarrierr(whereClause);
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
        
        List<SIDetail> expectedList = Arrays.asList(expectedDetail);
        
        when(mockMapper.getIWHSIDetails(inputIds)).thenReturn(expectedList);
        
        // Act
        List<SIDetail> result = siDetailIWHDao.getSiDetails(inputIds);
        
        // Assert - verify data is exactly the same (passthrough)
        Assert.assertSame("Should return the exact same list object", expectedList, result);
        Assert.assertEquals("Data should not be modified", "SI100", result.get(0).getSiId());
        Assert.assertEquals("Data should not be modified", "Test Carrier", result.get(0).getCarrierName());
        
        verify(mockMapper, times(1)).getIWHSIDetails(inputIds);
    }
}
