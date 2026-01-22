package com.inttra.mercury.sifeed.util;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CSIFeedHelperTest {

    @Mock
    private CallableStatement mockStmt;

    @Mock
    private ResultSet mockCompanyIdRs;

    @Mock
    private ResultSet mockReeferIndRs;

    @Mock
    private ResultSet mockDetailsRs;

    @Mock
    private ResultSet mockLocationRs;

    @Mock
    private ResultSet mockPayTermsRs;

    @Mock
    private ResultSet mockPackageDetailsRs;

    @Mock
    private ResultSet mockContainerLocationRs;

    @Mock
    private ResultSet mockVesselDetailsRs;

    @Mock
    private ResultSet mockBlClauseRs;

    @Mock
    private ResultSet mockCompIdRs;

    @Mock
    private ResultSet mockReportDetailsRs;

    @Mock
    private ResultSet mockPackageDescriptionRs;

    private CSIFeedHelper helper;
    private CSIBuilderVO csiBuilderVO;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        helper = CSIFeedHelper.getInstance();
        csiBuilderVO = new CSIBuilderVO();
    }

    @Test
    public void testGetInstance() {
        // Test singleton pattern
        CSIFeedHelper instance1 = CSIFeedHelper.getInstance();
        CSIFeedHelper instance2 = CSIFeedHelper.getInstance();
        
        assertNotNull(instance1);
        assertSame(instance1, instance2);
    }

    @Test
    public void testSetCSIBuilderObject_AllResultSetsNull() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        assertNull(csiBuilderVO.getCompanyId());
        assertNull(csiBuilderVO.getReeferInd());
        assertNull(csiBuilderVO.getDetailsVO());
    }

    @Test
    public void testSetCSIBuilderObject_CompanyIdResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(mockCompanyIdRs);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockCompanyIdRs.next()).thenReturn(true, true, false);
        when(mockCompanyIdRs.getString(CSIFeedConstants.COMPANY_ID))
            .thenReturn("COMP001").thenReturn("COMP002");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        List<String> companyIds = csiBuilderVO.getCompanyId();
        assertNotNull(companyIds);
        assertEquals(2, (int)companyIds.size());
        verify(mockCompanyIdRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_CompanyIdWithEmptyStrings() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(mockCompanyIdRs);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockCompanyIdRs.next()).thenReturn(true, true, false);
        when(mockCompanyIdRs.getString(CSIFeedConstants.COMPANY_ID))
            .thenReturn("", "COMP001");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        List<String> companyIds = csiBuilderVO.getCompanyId();
        assertNotNull(companyIds);
        assertEquals(1, (int)companyIds.size());
        assertEquals("COMP001", companyIds.get(0));
    }

    @Test
    public void testSetCSIBuilderObject_ReeferIndResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(mockReeferIndRs);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockReeferIndRs.next()).thenReturn(true, false);
        when(mockReeferIndRs.getLong(CSIFeedConstants.SIID)).thenReturn(100L);
        when(mockReeferIndRs.getLong(CSIFeedConstants.CONTAINERID)).thenReturn(200L);
        when(mockReeferIndRs.getString(CSIFeedConstants.REEFERID)).thenReturn("REEF001");
        when(mockReeferIndRs.getString(CSIFeedConstants.REEFER_CHECK)).thenReturn("Y");
        when(mockReeferIndRs.getString(CSIFeedConstants.CONTAINER_PROFILE_CODE)).thenReturn("PROFILE01");
        when(mockReeferIndRs.getString(CSIFeedConstants.CONTAINER_INITIAL)).thenReturn("ABCD1234");
        when(mockReeferIndRs.getString(CSIFeedConstants.CONTAINER_NUMBER)).thenReturn("567890");
        when(mockReeferIndRs.getString(CSIFeedConstants.CONTAINER_DESCRIPTION)).thenReturn("Container Desc");
        when(mockReeferIndRs.getString(CSIFeedConstants.UI_DESCRIPTION)).thenReturn("UI Desc");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, CSIReeferIndVO> reeferMap = csiBuilderVO.getReeferInd();
        assertNotNull(reeferMap);
        assertEquals(1, (int)reeferMap.size());
        
        CSIReeferIndVO reeferVO = reeferMap.get("ABCD567890");
        assertNotNull(reeferVO);
        assertEquals("100", reeferVO.getSiid());
        assertEquals("200", reeferVO.getContainerId());
        assertEquals("REEF001", reeferVO.getReeferId());
        verify(mockReeferIndRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_ReeferIndWithNullContainerInitialOrNumber() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(mockReeferIndRs);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockReeferIndRs.next()).thenReturn(true, false);
        when(mockReeferIndRs.getLong(CSIFeedConstants.SIID)).thenReturn(100L);
        when(mockReeferIndRs.getLong(CSIFeedConstants.CONTAINERID)).thenReturn(200L);
        when(mockReeferIndRs.getString(CSIFeedConstants.CONTAINER_INITIAL)).thenReturn(null);
        when(mockReeferIndRs.getString(CSIFeedConstants.CONTAINER_NUMBER)).thenReturn(null);

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, CSIReeferIndVO> reeferMap = csiBuilderVO.getReeferInd();
        assertNotNull(reeferMap);
        assertTrue(reeferMap.isEmpty());
    }

    @Test
    public void testSetCSIBuilderObject_DetailsResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(mockDetailsRs);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockDetailsRs.next()).thenReturn(true, false);
        when(mockDetailsRs.getLong(CSIFeedConstants.SI_TRANS_SEQUENCE)).thenReturn(1001L);
        when(mockDetailsRs.getLong(CSIFeedConstants.ORG_SI_ID)).thenReturn(2002L);
        when(mockDetailsRs.getString(CSIFeedConstants.SI_TYPE)).thenReturn("TYPE1");
        when(mockDetailsRs.getString(CSIFeedConstants.MSG_DATE_FORMAT)).thenReturn("YYYYMMDD");
        when(mockDetailsRs.getString(CSIFeedConstants.MSG_DATE)).thenReturn("20240101");
        when(mockDetailsRs.getString(CSIFeedConstants.CREATIONDATE_FORMAT)).thenReturn("YYYYMMDD");
        when(mockDetailsRs.getString(CSIFeedConstants.CREATIONDATE)).thenReturn("20240102");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        CSIDetailsVO detailsVO = csiBuilderVO.getDetailsVO();
        assertNotNull(detailsVO);
        assertEquals("1001", detailsVO.getTransactionSeq());
        assertEquals("2002", detailsVO.getOriginalSIId());
        assertEquals("TYPE1", detailsVO.getSiType());
        verify(mockDetailsRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_LocationResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(mockLocationRs);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockLocationRs.next()).thenReturn(true, false);
        when(mockLocationRs.getString(CSIFeedConstants.CITY_UN_CODE)).thenReturn("NYC  ");
        when(mockLocationRs.getString(CSIFeedConstants.LOCATION_TYPE)).thenReturn("PORT");
        when(mockLocationRs.getString(CSIFeedConstants.LOCATION_LITERAL)).thenReturn("New York");
        when(mockLocationRs.getString(CSIFeedConstants.CITY_NAME)).thenReturn("New York City  ");
        when(mockLocationRs.getString(CSIFeedConstants.COUNTRY_UN_CODE)).thenReturn("US");
        when(mockLocationRs.getString(CSIFeedConstants.GEOGRAPHY_AREA_ID)).thenReturn("GEO001");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, CSILocationVO> locationMap = csiBuilderVO.getCsiLocationVO();
        assertNotNull(locationMap);
        assertEquals(1, (int)locationMap.size());
        
        CSILocationVO locationVO = locationMap.get("NYC");
        assertNotNull(locationVO);
        assertEquals("NYC", locationVO.getCityUnCode());
        assertEquals("PORT", locationVO.getLocationType());
        verify(mockLocationRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_PayTermsResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(mockPayTermsRs);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockPayTermsRs.next()).thenReturn(true, true, false);
        when(mockPayTermsRs.getString(CSIFeedConstants.PAYMENT_TERM))
            .thenReturn("PREPAID").thenReturn("COLLECT");
        when(mockPayTermsRs.getString(CSIFeedConstants.CHARGETYPE))
            .thenReturn("FREIGHT").thenReturn("DUTY");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, String> paymentTerms = csiBuilderVO.getPaymentTerm();
        assertNotNull(paymentTerms);
        assertEquals(1, (int)paymentTerms.size());
        assertEquals("COLLECT", paymentTerms.get("DUTY"));
        verify(mockPayTermsRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_CompIdResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(mockCompIdRs);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockCompIdRs.next()).thenReturn(true, false);
        when(mockCompIdRs.getString(CSIFeedConstants.ES_COMPANY_ID)).thenReturn("ES001");
        when(mockCompIdRs.getString(CSIFeedConstants.COMPANY_NAME)).thenReturn("Test Company");
        when(mockCompIdRs.getString(CSIFeedConstants.COMPANY_TYPE)).thenReturn("SHIPPER");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, CSICompanyVO> companyMap = csiBuilderVO.getCompanyVO();
        assertNotNull(companyMap);
        assertEquals(1, (int)companyMap.size());
        
        CSICompanyVO companyVO = companyMap.get("SHIPPER");
        assertNotNull(companyVO);
        assertEquals("ES001", companyVO.getEsCompanyId());
        assertEquals("Test Company", companyVO.getCompanyName());
        verify(mockCompIdRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_PackageDetailsResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(mockPackageDetailsRs);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockPackageDetailsRs.next()).thenReturn(true, false);
        when(mockPackageDetailsRs.getString(CSIFeedConstants.ES_COMPANY_ID)).thenReturn("ES002");
        when(mockPackageDetailsRs.getString(CSIFeedConstants.PACKAGE_LEVEL)).thenReturn("LEVEL1");
        when(mockPackageDetailsRs.getString(CSIFeedConstants.COMPANY_TYPE)).thenReturn("CARRIER");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        List<CSIPackageDetailVO> packageList = csiBuilderVO.getPackageDetailVO();
        assertNotNull(packageList);
        assertEquals(1, (int)packageList.size());
        
        CSIPackageDetailVO packageVO = packageList.get(0);
        assertEquals("ES002", packageVO.getCompanyId());
        assertEquals("LEVEL1", packageVO.getPackageLevel());
        verify(mockPackageDetailsRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_ContainerLocationResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(mockContainerLocationRs);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockContainerLocationRs.next()).thenReturn(true, false);
        when(mockContainerLocationRs.getString(CSIFeedConstants.CITY_UN_CODE)).thenReturn("LAX  ");
        when(mockContainerLocationRs.getString(CSIFeedConstants.LOCATION_LITERAL)).thenReturn("Los Angeles");
        when(mockContainerLocationRs.getString(CSIFeedConstants.GEOGRAPHY_AREA_ID)).thenReturn("GEO002");
        when(mockContainerLocationRs.getString(CSIFeedConstants.CITY_NAME)).thenReturn("Los Angeles  ");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, CSIContainerVO> containerMap = csiBuilderVO.getContainerVO();
        assertNotNull(containerMap);
        assertEquals(1, (int)containerMap.size());
        
        CSIContainerVO containerVO = containerMap.get("LAX");
        assertNotNull(containerVO);
        assertEquals("LAX  ", containerVO.getCityUnCode());
        verify(mockContainerLocationRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_VesselDetailsResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(mockVesselDetailsRs);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockVesselDetailsRs.next()).thenReturn(true, false);
        when(mockVesselDetailsRs.getString(CSIFeedConstants.COUNTRYCODE)).thenReturn("US");
        when(mockVesselDetailsRs.getString(CSIFeedConstants.LLOYDSCODE)).thenReturn("LLC001  ");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, String> vesselMap = csiBuilderVO.getVesselDetails();
        assertNotNull(vesselMap);
        assertEquals(1, (int)vesselMap.size());
        assertEquals("US", vesselMap.get("LLC001"));
        verify(mockVesselDetailsRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_BlClauseResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(mockBlClauseRs);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockBlClauseRs.next()).thenReturn(true, false);
        when(mockBlClauseRs.getString(CSIFeedConstants.DESCRIPTION)).thenReturn("Test Clause");
        when(mockBlClauseRs.getString(CSIFeedConstants.ANSI_CODE)).thenReturn("ANSI001");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, String> blClauseMap = csiBuilderVO.getBlClause();
        assertNotNull(blClauseMap);
        assertEquals(1, (int)blClauseMap.size());
        assertEquals("Test Clause", blClauseMap.get("ANSI001"));
        verify(mockBlClauseRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_ReportDetailsResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(mockReportDetailsRs);

        when(mockReportDetailsRs.next()).thenReturn(true, false);
        when(mockReportDetailsRs.getString(CSIFeedConstants.DATA_SOURCE)).thenReturn("SOURCE1");
        when(mockReportDetailsRs.getString(CSIFeedConstants.SHIPMENT_ID)).thenReturn("SHIP001");
        when(mockReportDetailsRs.getString(CSIFeedConstants.ISSUE_DATETIME)).thenReturn("2024-01-01T10:00:00");
        when(mockReportDetailsRs.getString(CSIFeedConstants.ISSUE_DATETIME_FORMAT)).thenReturn("ISO8601");
        when(mockReportDetailsRs.getString(CSIFeedConstants.ROUTING_INSTRUCTIONS)).thenReturn("Route A");
        when(mockReportDetailsRs.getString(CSIFeedConstants.CREATION_METHOD)).thenReturn("MANUAL");
        when(mockReportDetailsRs.getString(CSIFeedConstants.TRANSACTION_VERSION)).thenReturn("1.0");
        when(mockReportDetailsRs.getString(CSIFeedConstants.PRODUCT_VERSION)).thenReturn("2.0");
        when(mockReportDetailsRs.getString(CSIFeedConstants.TRANSACTION_FORMAT)).thenReturn("XML");
        when(mockReportDetailsRs.getString(CSIFeedConstants.TRANSACTION_FORMAT_VERSION)).thenReturn("1.1");
        when(mockReportDetailsRs.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_ID)).thenReturn("SUB001");
        when(mockReportDetailsRs.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_COMPANY_ID)).thenReturn("COMP001");
        when(mockReportDetailsRs.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_COMPANY_NAME)).thenReturn("Company One");
        when(mockReportDetailsRs.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_SENDER_DETAIL)).thenReturn("Sender Detail");
        when(mockReportDetailsRs.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_SENDER_EDIID)).thenReturn("EDI001");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        CSIReportDetails reportDetails = csiBuilderVO.getReportDetails();
        assertNotNull(reportDetails);
        assertEquals("SOURCE1", reportDetails.getDataSource());
        assertEquals("SHIP001", reportDetails.getShipmentId());
        
        CSISubscriptionDetail subscriptionDetail = reportDetails.getCsiSubscriptionDetail();
        assertNotNull(subscriptionDetail);
        assertEquals("SUB001", subscriptionDetail.getId());
        assertEquals("COMP001", subscriptionDetail.getInttraCompanyId());
        verify(mockReportDetailsRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_ExceptionHandling() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(mockCompanyIdRs);
        when(mockCompanyIdRs.next()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        try {
            helper.setCSIBuilderObject(mockStmt, csiBuilderVO);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            // Expected exception
        }

        // Verify resources are closed even on exception
        verify(mockCompanyIdRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_AllResultSetsPopulated() throws Exception {
        // Arrange - Set up all result sets with data
        when(mockStmt.getObject(2)).thenReturn(mockCompanyIdRs);
        when(mockStmt.getObject(3)).thenReturn(mockReeferIndRs);
        when(mockStmt.getObject(4)).thenReturn(mockDetailsRs);
        when(mockStmt.getObject(5)).thenReturn(mockLocationRs);
        when(mockStmt.getObject(6)).thenReturn(mockPayTermsRs);
        when(mockStmt.getObject(7)).thenReturn(mockCompIdRs);
        when(mockStmt.getObject(8)).thenReturn(mockPackageDetailsRs);
        when(mockStmt.getObject(9)).thenReturn(mockContainerLocationRs);
        when(mockStmt.getObject(10)).thenReturn(mockVesselDetailsRs);
        when(mockStmt.getObject(11)).thenReturn(mockBlClauseRs);
        when(mockStmt.getObject(12)).thenReturn(mockReportDetailsRs);

        // Company ID
        when(mockCompanyIdRs.next()).thenReturn(true, false);
        when(mockCompanyIdRs.getString(CSIFeedConstants.COMPANY_ID)).thenReturn("COMP001");

        // Reefer
        when(mockReeferIndRs.next()).thenReturn(false);

        // Details
        when(mockDetailsRs.next()).thenReturn(true, false);
        when(mockDetailsRs.getLong(CSIFeedConstants.SI_TRANS_SEQUENCE)).thenReturn(1L);
        when(mockDetailsRs.getLong(CSIFeedConstants.ORG_SI_ID)).thenReturn(2L);
        when(mockDetailsRs.getString(CSIFeedConstants.SI_TYPE)).thenReturn("TYPE1");

        // Location
        when(mockLocationRs.next()).thenReturn(false);

        // Pay Terms
        when(mockPayTermsRs.next()).thenReturn(false);

        // Comp ID
        when(mockCompIdRs.next()).thenReturn(false);

        // Package Details
        when(mockPackageDetailsRs.next()).thenReturn(false);

        // Container Location
        when(mockContainerLocationRs.next()).thenReturn(false);

        // Vessel Details
        when(mockVesselDetailsRs.next()).thenReturn(false);

        // BL Clause
        when(mockBlClauseRs.next()).thenReturn(false);

        // Report Details
        when(mockReportDetailsRs.next()).thenReturn(false);

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        assertNotNull(csiBuilderVO.getCompanyId());
        assertEquals(1, (int)csiBuilderVO.getCompanyId().size());
        
        // Verify all result sets were closed
        verify(mockCompanyIdRs).close();
        verify(mockReeferIndRs).close();
        verify(mockDetailsRs).close();
        verify(mockLocationRs).close();
        verify(mockPayTermsRs).close();
        verify(mockCompIdRs).close();
        verify(mockPackageDetailsRs).close();
        verify(mockContainerLocationRs).close();
        verify(mockVesselDetailsRs).close();
        verify(mockBlClauseRs).close();
        verify(mockReportDetailsRs).close();
    }

    @Test
    public void testGetPackageDescription_Success() throws Exception {
        // Arrange
        when(mockStmt.getObject(3)).thenReturn(mockPackageDescriptionRs);
        when(mockPackageDescriptionRs.next()).thenReturn(true, false);
        when(mockPackageDescriptionRs.getInt(CSIFeedConstants.PCKG_TYPE_ID)).thenReturn(101);
        when(mockPackageDescriptionRs.getString(CSIFeedConstants.DESCRIPTION)).thenReturn("Package Description");
        when(mockPackageDescriptionRs.getString(CSIFeedConstants.EDIFACTCODE)).thenReturn("EDIFACT01");
        when(mockPackageDescriptionRs.getString(CSIFeedConstants.ANSICODE)).thenReturn("ANSI01");

        // Act
        CSIPackageDescVO result = helper.getPackageDescription(mockStmt);

        // Assert
        assertNotNull(result);
        assertEquals(101L, (long)result.getPackageTypeId());
        assertEquals("Package Description", result.getDescription());
        assertEquals("EDIFACT01", result.getEdifactCode());
        assertEquals("ANSI01", result.getAnsiCode());
        verify(mockPackageDescriptionRs).close();
    }

    @Test(expected = NullPointerException.class)
    public void testGetPackageDescription_NullResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(3)).thenReturn(null);

        // Act
        helper.getPackageDescription(mockStmt);
    }

    @Test
    public void testGetPackageDescription_EmptyResultSet() throws Exception {
        // Arrange
        when(mockStmt.getObject(3)).thenReturn(mockPackageDescriptionRs);
        when(mockPackageDescriptionRs.next()).thenReturn(false);

        // Act
        CSIPackageDescVO result = helper.getPackageDescription(mockStmt);

        // Assert
        assertNotNull(result);
        verify(mockPackageDescriptionRs).close();
    }

    @Test
    public void testGetPackageDescription_WithEmptyStrings() throws Exception {
        // Arrange
        when(mockStmt.getObject(3)).thenReturn(mockPackageDescriptionRs);
        when(mockPackageDescriptionRs.next()).thenReturn(true, false);
        when(mockPackageDescriptionRs.getInt(CSIFeedConstants.PCKG_TYPE_ID)).thenReturn(102);
        when(mockPackageDescriptionRs.getString(CSIFeedConstants.DESCRIPTION)).thenReturn("");
        when(mockPackageDescriptionRs.getString(CSIFeedConstants.EDIFACTCODE)).thenReturn("");
        when(mockPackageDescriptionRs.getString(CSIFeedConstants.ANSICODE)).thenReturn("");

        // Act
        CSIPackageDescVO result = helper.getPackageDescription(mockStmt);

        // Assert
        assertNotNull(result);
        assertEquals(102L, (long)result.getPackageTypeId());
        verify(mockPackageDescriptionRs).close();
    }

    @Test
    public void testGetPackageDescription_ExceptionDuringProcessing() throws Exception {
        // Arrange
        when(mockStmt.getObject(3)).thenReturn(mockPackageDescriptionRs);
        when(mockPackageDescriptionRs.next()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        try {
            helper.getPackageDescription(mockStmt);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            // Expected exception
        }

        // Verify resource is closed even on exception
        verify(mockPackageDescriptionRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_PayTermsWithNullValues() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(mockPayTermsRs);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockPayTermsRs.next()).thenReturn(true, false);
        when(mockPayTermsRs.getString(CSIFeedConstants.PAYMENT_TERM))
            .thenReturn("");
        when(mockPayTermsRs.getString(CSIFeedConstants.CHARGETYPE))
            .thenReturn("FREIGHT");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, String> paymentTerms = csiBuilderVO.getPaymentTerm();
        assertNotNull(paymentTerms);
        assertTrue(paymentTerms.isEmpty());
    }

    @Test
    public void testSetCSIBuilderObject_VesselDetailsWithBlankValues() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(mockVesselDetailsRs);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockVesselDetailsRs.next()).thenReturn(true, false);
        when(mockVesselDetailsRs.getString(CSIFeedConstants.COUNTRYCODE))
            .thenReturn("");
        when(mockVesselDetailsRs.getString(CSIFeedConstants.LLOYDSCODE))
            .thenReturn("LLC001");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, String> vesselMap = csiBuilderVO.getVesselDetails();
        assertNotNull(vesselMap);
        assertTrue(vesselMap.isEmpty());
    }

    @Test
    public void testSetCSIBuilderObject_BlClauseWithBlankValues() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(mockBlClauseRs);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockBlClauseRs.next()).thenReturn(true, false);
        when(mockBlClauseRs.getString(CSIFeedConstants.DESCRIPTION))
            .thenReturn("");
        when(mockBlClauseRs.getString(CSIFeedConstants.ANSI_CODE))
            .thenReturn("ANSI001");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, String> blClauseMap = csiBuilderVO.getBlClause();
        assertNotNull(blClauseMap);
        assertTrue(blClauseMap.isEmpty());
    }

    @Test
    public void testSetCSIBuilderObject_ReportDetailsWithBlankValues() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(mockReportDetailsRs);

        when(mockReportDetailsRs.next()).thenReturn(true, false);
        when(mockReportDetailsRs.getString(CSIFeedConstants.DATA_SOURCE)).thenReturn("");
        when(mockReportDetailsRs.getString(CSIFeedConstants.SHIPMENT_ID)).thenReturn("");
        when(mockReportDetailsRs.getString(CSIFeedConstants.SUBSCRIPTION_DETAILS_ID)).thenReturn("");

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        CSIReportDetails reportDetails = csiBuilderVO.getReportDetails();
        assertNotNull(reportDetails);
        verify(mockReportDetailsRs).close();
    }

    @Test
    public void testSetCSIBuilderObject_LocationWithNullCityUnCode() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(mockLocationRs);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockLocationRs.next()).thenReturn(true, false);
        when(mockLocationRs.getString(CSIFeedConstants.CITY_UN_CODE)).thenReturn(null);

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, CSILocationVO> locationMap = csiBuilderVO.getCsiLocationVO();
        assertNotNull(locationMap);
        assertTrue(locationMap.isEmpty());
    }

    @Test
    public void testSetCSIBuilderObject_ContainerLocationWithNullUncode() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(null);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(mockContainerLocationRs);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockContainerLocationRs.next()).thenReturn(true, false);
        when(mockContainerLocationRs.getString(CSIFeedConstants.CITY_UN_CODE)).thenReturn(null);

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, CSIContainerVO> containerMap = csiBuilderVO.getContainerVO();
        assertNotNull(containerMap);
        assertTrue(containerMap.isEmpty());
    }

    @Test
    public void testSetCSIBuilderObject_CompIdWithNullCompanyType() throws Exception {
        // Arrange
        when(mockStmt.getObject(2)).thenReturn(null);
        when(mockStmt.getObject(3)).thenReturn(null);
        when(mockStmt.getObject(4)).thenReturn(null);
        when(mockStmt.getObject(5)).thenReturn(null);
        when(mockStmt.getObject(6)).thenReturn(null);
        when(mockStmt.getObject(7)).thenReturn(mockCompIdRs);
        when(mockStmt.getObject(8)).thenReturn(null);
        when(mockStmt.getObject(9)).thenReturn(null);
        when(mockStmt.getObject(10)).thenReturn(null);
        when(mockStmt.getObject(11)).thenReturn(null);
        when(mockStmt.getObject(12)).thenReturn(null);

        when(mockCompIdRs.next()).thenReturn(true, false);
        when(mockCompIdRs.getString(CSIFeedConstants.ES_COMPANY_ID)).thenReturn("ES001");
        when(mockCompIdRs.getString(CSIFeedConstants.COMPANY_NAME)).thenReturn("Test Company");
        when(mockCompIdRs.getString(CSIFeedConstants.COMPANY_TYPE)).thenReturn(null);

        // Act
        helper.setCSIBuilderObject(mockStmt, csiBuilderVO);

        // Assert
        Map<String, CSICompanyVO> companyMap = csiBuilderVO.getCompanyVO();
        assertNotNull(companyMap);
        assertTrue(companyMap.isEmpty());
    }
}
