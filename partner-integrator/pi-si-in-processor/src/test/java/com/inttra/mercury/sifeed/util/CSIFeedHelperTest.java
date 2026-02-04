package com.inttra.mercury.sifeed.util;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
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

    // ==================== CSIBuilderVO Tests ====================

    @Test
    public void testCSIBuilderVO_AllGettersAndSetters() {
        // Test all properties of CSIBuilderVO
        CSIBuilderVO vo = new CSIBuilderVO();
        
        // Test sid
        vo.setSid("SID001");
        assertEquals("SID001", vo.getSid());
        
        // Test companyId list
        List<String> companyIds = new ArrayList<>();
        companyIds.add("COMP1");
        companyIds.add("COMP2");
        vo.setCompanyId(companyIds);
        assertEquals(2, vo.getCompanyId().size());
        
        // Test reeferInd map
        Map<String, CSIReeferIndVO> reeferMap = new HashMap<>();
        reeferMap.put("REEFER1", new CSIReeferIndVO());
        vo.setReeferInd(reeferMap);
        assertNotNull(vo.getReeferInd());
        assertEquals(1, vo.getReeferInd().size());
        
        // Test detailsVO
        CSIDetailsVO detailsVO = new CSIDetailsVO();
        vo.setDetailsVO(detailsVO);
        assertNotNull(vo.getDetailsVO());
        
        // Test csiLocationVO map
        Map<String, CSILocationVO> locationMap = new HashMap<>();
        locationMap.put("LOC1", new CSILocationVO());
        vo.setCsiLocationVO(locationMap);
        assertNotNull(vo.getCsiLocationVO());
        
        // Test paymentTerm map
        Map<String, String> paymentTerms = new HashMap<>();
        paymentTerms.put("FREIGHT", "PREPAID");
        vo.setPaymentTerm(paymentTerms);
        assertNotNull(vo.getPaymentTerm());
        assertEquals("PREPAID", vo.getPaymentTerm().get("FREIGHT"));
        
        // Test companyVO map
        Map<String, CSICompanyVO> companyMap = new HashMap<>();
        companyMap.put("SHIPPER", new CSICompanyVO());
        vo.setCompanyVO(companyMap);
        assertNotNull(vo.getCompanyVO());
        
        // Test packageDetailVO list
        List<CSIPackageDetailVO> packageList = new ArrayList<>();
        packageList.add(new CSIPackageDetailVO());
        vo.setPackageDetailVO(packageList);
        assertNotNull(vo.getPackageDetailVO());
        
        // Test containerVO map
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        containerMap.put("CONT1", new CSIContainerVO());
        vo.setContainerVO(containerMap);
        assertNotNull(vo.getContainerVO());
        
        // Test vesselDetails map
        Map<String, String> vesselDetails = new HashMap<>();
        vesselDetails.put("LLC001", "US");
        vo.setVesselDetails(vesselDetails);
        assertNotNull(vo.getVesselDetails());
        
        // Test blClause map
        Map<String, String> blClause = new HashMap<>();
        blClause.put("ANSI001", "Clause Description");
        vo.setBlClause(blClause);
        assertNotNull(vo.getBlClause());
        
        // Test reportDetails
        CSIReportDetails reportDetails = new CSIReportDetails();
        vo.setReportDetails(reportDetails);
        assertNotNull(vo.getReportDetails());
    }

    // ==================== CSIDetailsVO Tests ====================

    @Test
    public void testCSIDetailsVO_AllGettersAndSetters() {
        CSIDetailsVO vo = new CSIDetailsVO();
        
        vo.setTransactionSeq("12345");
        assertEquals("12345", vo.getTransactionSeq());
        
        vo.setOriginalSIId("67890");
        assertEquals("67890", vo.getOriginalSIId());
        
        vo.setSiType("TYPE1");
        assertEquals("TYPE1", vo.getSiType());
        
        vo.setMessageDate("20240101");
        assertEquals("20240101", vo.getMessageDate());
        
        vo.setCreationDate("20240102");
        assertEquals("20240102", vo.getCreationDate());
        
        vo.setMessageDateFormat("YYYYMMDD");
        assertEquals("YYYYMMDD", vo.getMessageDateFormat());
        
        vo.setCreationDateFormat("YYYYMMDD");
        assertEquals("YYYYMMDD", vo.getCreationDateFormat());
    }

    // ==================== CSILocationVO Tests ====================

    @Test
    public void testCSILocationVO_AllGettersAndSetters() {
        CSILocationVO vo = new CSILocationVO();
        
        vo.setCityUnCode("NYC");
        assertEquals("NYC", vo.getCityUnCode());
        
        vo.setLocationType("PORT");
        assertEquals("PORT", vo.getLocationType());
        
        vo.setLocationLiteral("New York");
        assertEquals("New York", vo.getLocationLiteral());
        
        vo.setCity("New York City");
        assertEquals("New York City", vo.getCity());
        
        vo.setCountry("US");
        assertEquals("US", vo.getCountry());
        
        vo.setEntityId("GEO001");
        assertEquals("GEO001", vo.getEntityId());
    }

    // ==================== CSIReeferIndVO Tests ====================

    @Test
    public void testCSIReeferIndVO_AllGettersAndSetters() {
        CSIReeferIndVO vo = new CSIReeferIndVO();
        
        vo.setSiid("100");
        assertEquals("100", vo.getSiid());
        
        vo.setContainerId("200");
        assertEquals("200", vo.getContainerId());
        
        vo.setReeferId("REEF001");
        assertEquals("REEF001", vo.getReeferId());
        
        vo.setReeferCheck("Y");
        assertEquals("Y", vo.getReeferCheck());
        
        vo.setContainerProfileCode("PROFILE01");
        assertEquals("PROFILE01", vo.getContainerProfileCode());
        
        vo.setContainerInitial("ABCD1234");
        assertEquals("ABCD1234", vo.getContainerInitial());
        
        vo.setContainerNumber("567890");
        assertEquals("567890", vo.getContainerNumber());
        
        vo.setContDescription("Container Desc");
        assertEquals("Container Desc", vo.getContDescription());
        
        vo.setUiDescription("UI Desc");
        assertEquals("UI Desc", vo.getUiDescription());
    }

    // ==================== CSIContainerVO Tests ====================

    @Test
    public void testCSIContainerVO_AllGettersAndSetters() {
        CSIContainerVO vo = new CSIContainerVO();
        
        vo.setCityUnCode("LAX");
        assertEquals("LAX", vo.getCityUnCode());
        
        vo.setLocationLiteral("Los Angeles");
        assertEquals("Los Angeles", vo.getLocationLiteral());
        
        vo.setCityName("Los Angeles City");
        assertEquals("Los Angeles City", vo.getCityName());
        
        vo.setCountryGeoId("US001");
        assertEquals("US001", vo.getCountryGeoId());
        
        vo.setEntityId("GEO002");
        assertEquals("GEO002", vo.getEntityId());
    }

    // ==================== CSICompanyVO Tests ====================

    @Test
    public void testCSICompanyVO_AllGettersAndSetters() {
        CSICompanyVO vo = new CSICompanyVO();
        
        vo.setCompanyTypeId("SHIPPER");
        assertEquals("SHIPPER", vo.getCompanyTypeId());
        
        vo.setEsCompanyId("ES001");
        assertEquals("ES001", vo.getEsCompanyId());
        
        vo.setCompanyName("Test Company");
        assertEquals("Test Company", vo.getCompanyName());
    }

    // ==================== CSIPackageDescVO Tests ====================

    @Test
    public void testCSIPackageDescVO_AllGettersAndSetters() {
        CSIPackageDescVO vo = new CSIPackageDescVO();
        
        vo.setDescription("Package Description");
        assertEquals("Package Description", vo.getDescription());
        
        vo.setPackageTypeId(101);
        assertEquals(Integer.valueOf(101), vo.getPackageTypeId());
        
        vo.setEdifactCode("EDIFACT01");
        assertEquals("EDIFACT01", vo.getEdifactCode());
        
        vo.setAnsiCode("ANSI01");
        assertEquals("ANSI01", vo.getAnsiCode());
    }

    // ==================== CSIPackageDetailVO Tests ====================

    @Test
    public void testCSIPackageDetailVO_AllGettersAndSetters() {
        CSIPackageDetailVO vo = new CSIPackageDetailVO();
        
        vo.setCompanyId("COMP001");
        assertEquals("COMP001", vo.getCompanyId());
        
        vo.setPackageLevel("LEVEL1");
        assertEquals("LEVEL1", vo.getPackageLevel());
        
        vo.setCompanyType("CARRIER");
        assertEquals("CARRIER", vo.getCompanyType());
    }

    // ==================== CSIReportDetails Tests ====================

    @Test
    public void testCSIReportDetails_AllGettersAndSetters() {
        CSIReportDetails vo = new CSIReportDetails();
        
        vo.setDataSource("SOURCE1");
        assertEquals("SOURCE1", vo.getDataSource());
        
        vo.setShipmentId("SHIP001");
        assertEquals("SHIP001", vo.getShipmentId());
        
        vo.setIssueDatetime("2024-01-01T10:00:00");
        assertEquals("2024-01-01T10:00:00", vo.getIssueDatetime());
        
        vo.setIssueDatetimeFormat("ISO8601");
        assertEquals("ISO8601", vo.getIssueDatetimeFormat());
        
        vo.setRoutingInstructions("Route A");
        assertEquals("Route A", vo.getRoutingInstructions());
        
        vo.setCreationMethod("MANUAL");
        assertEquals("MANUAL", vo.getCreationMethod());
        
        vo.setTransactionVersion("1.0");
        assertEquals("1.0", vo.getTransactionVersion());
        
        vo.setProductVersion("2.0");
        assertEquals("2.0", vo.getProductVersion());
        
        vo.setTransactionFormat("XML");
        assertEquals("XML", vo.getTransactionFormat());
        
        vo.setTransactionFormatVersion("1.1");
        assertEquals("1.1", vo.getTransactionFormatVersion());
        
        CSISubscriptionDetail subscriptionDetail = new CSISubscriptionDetail();
        vo.setCsiSubscriptionDetail(subscriptionDetail);
        assertNotNull(vo.getCsiSubscriptionDetail());
    }

    // ==================== CSISubscriptionDetail Tests ====================

    @Test
    public void testCSISubscriptionDetail_AllGettersAndSetters() {
        CSISubscriptionDetail vo = new CSISubscriptionDetail();
        
        vo.setId("SUB001");
        assertEquals("SUB001", vo.getId());
        
        vo.setInttraCompanyId("COMP001");
        assertEquals("COMP001", vo.getInttraCompanyId());
        
        vo.setInttraCompanyName("Company One");
        assertEquals("Company One", vo.getInttraCompanyName());
        
        vo.setSenderDetail("Sender Detail");
        assertEquals("Sender Detail", vo.getSenderDetail());
        
        vo.setSenderEdiId("EDI001");
        assertEquals("EDI001", vo.getSenderEdiId());
    }

    // ==================== CCarriageVO Tests ====================

    @Test
    public void testCCarriageVO_AllGettersAndSetters() throws Exception {
        CCarriageVO vo = new CCarriageVO();
        
        vo.setTransportStage("Pre-Carriage");
        assertEquals("Pre-Carriage", vo.getTransportStage());
        
        vo.setCarrierSCAC("SCAC001");
        assertEquals("SCAC001", vo.getCarrierSCAC());
        
        vo.setCarriageMode("Maritime");
        assertEquals("Maritime", vo.getCarriageMode());
        
        vo.setVesselName("Test Vessel");
        assertEquals("Test Vessel", vo.getVesselName());
        
        vo.setLloydsCode("LLC001");
        assertEquals("LLC001", vo.getLloydsCode());
        
        vo.setVesselFlagCountryCodeType("ISO");
        assertEquals("ISO", vo.getVesselFlagCountryCodeType());
        
        vo.setVesselFlagCountryCodeValue("US");
        assertEquals("US", vo.getVesselFlagCountryCodeValue());
        
        vo.setConveyanceNumber("CONV001");
        assertEquals("CONV001", vo.getConveyanceNumber());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CCarriageVO deserializedVo = (CCarriageVO) ois.readObject();
        ois.close();
        
        assertEquals("Pre-Carriage", deserializedVo.getTransportStage());
        assertEquals("Test Vessel", deserializedVo.getVesselName());
    }

    // ==================== CCompRelationVO Tests ====================

    @Test
    public void testCCompRelationVO_AllGettersAndSetters() {
        CCompRelationVO vo = new CCompRelationVO();
        
        vo.setMasterDataFeedId(new BigDecimal("12345"));
        assertEquals(new BigDecimal("12345"), vo.getMasterDataFeedId());
        
        vo.setPartnershipRecordId(new BigDecimal("67890"));
        assertEquals(new BigDecimal("67890"), vo.getPartnershipRecordId());
    }

    // ==================== CContentVO Tests ====================

    @Test
    public void testCContentVO_AllGettersAndSetters() throws Exception {
        CContentVO vo = new CContentVO();
        
        CPropertiesVO properties = new CPropertiesVO();
        vo.setProperties(properties);
        assertNotNull(vo.getProperties());
        
        CDetailsVO details = new CDetailsVO();
        vo.setDetails(details);
        assertNotNull(vo.getDetails());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CContentVO deserializedVo = (CContentVO) ois.readObject();
        ois.close();
        
        assertNotNull(deserializedVo);
    }

    // ==================== CDetailsVO Tests ====================

    @Test
    public void testCDetailsVO_AllGettersAndSetters() throws Exception {
        CDetailsVO vo = new CDetailsVO();
        
        CEventDetailsVO eventDetails = new CEventDetailsVO();
        vo.setEventDetails(eventDetails);
        assertNotNull(vo.getEventDetails());
        
        vo.setEquipmentIdentifier("EQUIP001");
        assertEquals("EQUIP001", vo.getEquipmentIdentifier());
        
        vo.setEquipmentSizeCodeType("ISO");
        assertEquals("ISO", vo.getEquipmentSizeCodeType());
        
        vo.setEquipmentSizeCodeValue("40HC");
        assertEquals("40HC", vo.getEquipmentSizeCodeValue());
        
        vo.setEquipmentSizeDescription("40ft High Cube");
        assertEquals("40ft High Cube", vo.getEquipmentSizeDescription());
        
        vo.setFullIndicator("Y");
        assertEquals("Y", vo.getFullIndicator());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CDetailsVO deserializedVo = (CDetailsVO) ois.readObject();
        ois.close();
        
        assertEquals("EQUIP001", deserializedVo.getEquipmentIdentifier());
    }

    // ==================== CEventDateVO Tests ====================

    @Test
    public void testCEventDateVO_AllGettersAndSetters() throws Exception {
        CEventDateVO vo = new CEventDateVO();
        
        vo.setEventDateFormat("YYYYMMDD");
        assertEquals("YYYYMMDD", vo.getEventDateFormat());
        
        vo.setEventDateType("Estimated");
        assertEquals("Estimated", vo.getEventDateType());
        
        vo.setEventDateValue("20240101");
        assertEquals("20240101", vo.getEventDateValue());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CEventDateVO deserializedVo = (CEventDateVO) ois.readObject();
        ois.close();
        
        assertEquals("YYYYMMDD", deserializedVo.getEventDateFormat());
    }

    // ==================== CEventDetailsVO Tests ====================

    @Test
    public void testCEventDetailsVO_AllGettersAndSetters() throws Exception {
        CEventDetailsVO vo = new CEventDetailsVO();
        
        vo.setEventCategory("TRANSPORT");
        assertEquals("TRANSPORT", vo.getEventCategory());
        
        vo.setEventSource("CARRIER");
        assertEquals("CARRIER", vo.getEventSource());
        
        vo.setEventCodeType("ISO");
        assertEquals("ISO", vo.getEventCodeType());
        
        vo.setEventCodeValue("EV001");
        assertEquals("EV001", vo.getEventCodeValue());
        
        vo.setEventDescription("Vessel Departure");
        assertEquals("Vessel Departure", vo.getEventDescription());
        
        vo.setEventLocationType("PORT");
        assertEquals("PORT", vo.getEventLocationType());
        
        vo.setEventLocationIdentifierType("UNLOC");
        assertEquals("UNLOC", vo.getEventLocationIdentifierType());
        
        vo.setEventLocationIdentifierValue("NYC");
        assertEquals("NYC", vo.getEventLocationIdentifierValue());
        
        vo.setEventLocationName("New York");
        assertEquals("New York", vo.getEventLocationName());
        
        vo.setEventLocationLiteral("New York Port");
        assertEquals("New York Port", vo.getEventLocationLiteral());
        
        vo.setReportingEntity("CARRIER001");
        assertEquals("CARRIER001", vo.getReportingEntity());
        
        // Test eventDates list
        List<CEventDateVO> eventDates = new ArrayList<>();
        eventDates.add(new CEventDateVO());
        vo.setEventDates(eventDates);
        assertNotNull(vo.getEventDates());
        assertEquals(1, vo.getEventDates().size());
        
        // Test eventReferences list
        List<CEventReferenceVO> eventReferences = new ArrayList<>();
        eventReferences.add(new CEventReferenceVO());
        vo.setEventReferences(eventReferences);
        assertNotNull(vo.getEventReferences());
        assertEquals(1, vo.getEventReferences().size());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CEventDetailsVO deserializedVo = (CEventDetailsVO) ois.readObject();
        ois.close();
        
        assertEquals("TRANSPORT", deserializedVo.getEventCategory());
    }

    // ==================== CEventReferenceVO Tests ====================

    @Test
    public void testCEventReferenceVO_AllGettersAndSetters() throws Exception {
        CEventReferenceVO vo = new CEventReferenceVO();
        
        vo.setEventReferenceType("BookingNumber");
        assertEquals("BookingNumber", vo.getEventReferenceType());
        
        vo.setEventReferenceValue("BK123456");
        assertEquals("BK123456", vo.getEventReferenceValue());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CEventReferenceVO deserializedVo = (CEventReferenceVO) ois.readObject();
        ois.close();
        
        assertEquals("BookingNumber", deserializedVo.getEventReferenceType());
    }

    // ==================== CGeographyEventVO Tests ====================

    @Test
    public void testCGeographyEventVO_AllGettersAndSetters() {
        CGeographyEventVO vo = new CGeographyEventVO();
        
        vo.setMasterDataFeedId(new BigDecimal("12345"));
        assertEquals(new BigDecimal("12345"), vo.getMasterDataFeedId());
        
        vo.setGeographyRecordId(new BigDecimal("67890"));
        assertEquals(new BigDecimal("67890"), vo.getGeographyRecordId());
    }

    // ==================== CLocationDateVO Tests ====================

    @Test
    public void testCLocationDateVO_AllGettersAndSetters() throws Exception {
        CLocationDateVO vo = new CLocationDateVO();
        
        vo.setLocationDateFormat("YYYYMMDD");
        assertEquals("YYYYMMDD", vo.getLocationDateFormat());
        
        vo.setLocationDateType("Estimated");
        assertEquals("Estimated", vo.getLocationDateType());
        
        vo.setLocationDateValue("20240101");
        assertEquals("20240101", vo.getLocationDateValue());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CLocationDateVO deserializedVo = (CLocationDateVO) ois.readObject();
        ois.close();
        
        assertEquals("YYYYMMDD", deserializedVo.getLocationDateFormat());
    }

    // ==================== CLocationDetailsVO Tests ====================

    @Test
    public void testCLocationDetailsVO_AllGettersAndSetters() throws Exception {
        CLocationDetailsVO vo = new CLocationDetailsVO();
        
        vo.setLocationType("PORT");
        assertEquals("PORT", vo.getLocationType());
        
        vo.setLocationIdentifierType("UNLOC");
        assertEquals("UNLOC", vo.getLocationIdentifierType());
        
        vo.setLocationIdentifierValue("NYC");
        assertEquals("NYC", vo.getLocationIdentifierValue());
        
        vo.setCity("New York");
        assertEquals("New York", vo.getCity());
        
        vo.setCountry("US");
        assertEquals("US", vo.getCountry());
        
        vo.setLocationSystemLiteral("New York Port");
        assertEquals("New York Port", vo.getLocationSystemLiteral());
        
        // Test locationDates map
        Map<String, CLocationDateVO> locationDates = new HashMap<>();
        locationDates.put("Estimated", new CLocationDateVO());
        vo.setLocationDates(locationDates);
        assertNotNull(vo.getLocationDates());
        assertEquals(1, vo.getLocationDates().size());
        
        // Test locationDate
        CLocationDateVO locationDate = new CLocationDateVO();
        vo.setLocationDate(locationDate);
        assertNotNull(vo.getLocationDate());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CLocationDetailsVO deserializedVo = (CLocationDetailsVO) ois.readObject();
        ois.close();
        
        assertEquals("PORT", deserializedVo.getLocationType());
    }

    // ==================== CPartiesWithAccessVO Tests ====================

    @Test
    public void testCPartiesWithAccessVO_AllGettersAndSetters() throws Exception {
        CPartiesWithAccessVO vo = new CPartiesWithAccessVO();
        
        vo.setPartyIdentifierType("INTTRACompanyID");
        assertEquals("INTTRACompanyID", vo.getPartyIdentifierType());
        
        vo.setPartyIdentifierValue("COMP001");
        assertEquals("COMP001", vo.getPartyIdentifierValue());
        
        vo.setPartyName("Test Company");
        assertEquals("Test Company", vo.getPartyName());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CPartiesWithAccessVO deserializedVo = (CPartiesWithAccessVO) ois.readObject();
        ois.close();
        
        assertEquals("INTTRACompanyID", deserializedVo.getPartyIdentifierType());
    }

    // ==================== CPropertiesVO Tests ====================

    @Test
    public void testCPropertiesVO_AllGettersAndSetters() throws Exception {
        CPropertiesVO vo = new CPropertiesVO();
        
        // Test bkTransactions list
        List<CTransactionVO> bkTransactions = new ArrayList<>();
        bkTransactions.add(new CTransactionVO());
        vo.setBkTransactions(bkTransactions);
        assertNotNull(vo.getBkTransactions());
        assertEquals(1, vo.getBkTransactions().size());
        
        // Test siTransactions list
        List<CTransactionVO> siTransactions = new ArrayList<>();
        siTransactions.add(new CTransactionVO());
        vo.setSiTransactions(siTransactions);
        assertNotNull(vo.getSiTransactions());
        assertEquals(1, vo.getSiTransactions().size());
        
        // Test parties list
        List<CPartiesWithAccessVO> parties = new ArrayList<>();
        parties.add(new CPartiesWithAccessVO());
        vo.setParties(parties);
        assertNotNull(vo.getParties());
        assertEquals(1, vo.getParties().size());
        
        // Test carriage
        CCarriageVO carriage = new CCarriageVO();
        vo.setCarriage(carriage);
        assertNotNull(vo.getCarriage());
        
        // Test locationDetails list
        List<CLocationDetailsVO> locationDetails = new ArrayList<>();
        locationDetails.add(new CLocationDetailsVO());
        vo.setLocationDetails(locationDetails);
        assertNotNull(vo.getLocationDetails());
        assertEquals(1, vo.getLocationDetails().size());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CPropertiesVO deserializedVo = (CPropertiesVO) ois.readObject();
        ois.close();
        
        assertNotNull(deserializedVo);
    }

    // ==================== CSETransactionVO Tests ====================

    @Test
    public void testCSETransactionVO_AllGettersAndSetters() throws Exception {
        CSETransactionVO vo = new CSETransactionVO();
        
        // Test matchedCoreTransactions list
        List<CTransactionVO> matchedCoreTransactions = new ArrayList<>();
        matchedCoreTransactions.add(new CTransactionVO());
        vo.setMatchedCoreTransactions(matchedCoreTransactions);
        assertNotNull(vo.getMatchedCoreTransactions());
        assertEquals(1, vo.getMatchedCoreTransactions().size());
        
        // Test partiesWithAccess list
        List<CPartiesWithAccessVO> partiesWithAccess = new ArrayList<>();
        partiesWithAccess.add(new CPartiesWithAccessVO());
        vo.setPartiesWithAccess(partiesWithAccess);
        assertNotNull(vo.getPartiesWithAccess());
        assertEquals(1, vo.getPartiesWithAccess().size());
        
        // Test carriage
        CCarriageVO carriage = new CCarriageVO();
        vo.setCarriage(carriage);
        assertNotNull(vo.getCarriage());
        
        // Test locationDetails list
        List<CLocationDetailsVO> locationDetails = new ArrayList<>();
        locationDetails.add(new CLocationDetailsVO());
        vo.setLocationDetails(locationDetails);
        assertNotNull(vo.getLocationDetails());
        assertEquals(1, vo.getLocationDetails().size());
        
        // Test details
        CDetailsVO details = new CDetailsVO();
        vo.setDetails(details);
        assertNotNull(vo.getDetails());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CSETransactionVO deserializedVo = (CSETransactionVO) ois.readObject();
        ois.close();
        
        assertNotNull(deserializedVo);
    }

    // ==================== CTransactionVO Tests ====================

    @Test
    public void testCTransactionVO_AllGettersAndSetters() throws Exception {
        CTransactionVO vo = new CTransactionVO();
        
        vo.setType("Booking");
        assertEquals("Booking", vo.getType());
        
        vo.setIdentifierType("BookingNumber");
        assertEquals("BookingNumber", vo.getIdentifierType());
        
        vo.setIdentifierValue("BK123456");
        assertEquals("BK123456", vo.getIdentifierValue());
        
        // Test serialization
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(vo);
        oos.close();
        
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bis);
        CTransactionVO deserializedVo = (CTransactionVO) ois.readObject();
        ois.close();
        
        assertEquals("Booking", deserializedVo.getType());
    }

    // ==================== CSIFeedConstants Tests ====================

    @Test
    public void testCSIFeedConstants_AllConstants() {
        // Test that all constants are accessible and have expected values
        assertEquals("INTTRA", CSIFeedConstants.SENDER_ID);
        assertEquals("SI", CSIFeedConstants.SHIPPING_INSTRUCTION);
        assertEquals("p_si_id", CSIFeedConstants.P_SI_ID);
        assertEquals("company_id", CSIFeedConstants.COMPANY_ID);
        assertEquals("siid", CSIFeedConstants.SIID);
        assertEquals("containerid", CSIFeedConstants.CONTAINERID);
        assertEquals("reeferid", CSIFeedConstants.REEFERID);
        assertEquals("reefercheck", CSIFeedConstants.REEFER_CHECK);
        assertEquals("SITransactionSequence", CSIFeedConstants.SI_TRANS_SEQUENCE);
        assertEquals("original_si_id", CSIFeedConstants.ORG_SI_ID);
        assertEquals("SIType", CSIFeedConstants.SI_TYPE);
        assertEquals("MessageDate", CSIFeedConstants.MSG_DATE);
        assertEquals("PaymentTerm", CSIFeedConstants.PAYMENT_TERM);
        assertEquals("container_profile_code", CSIFeedConstants.CONTAINER_PROFILE_CODE);
        assertEquals("container_initial", CSIFeedConstants.CONTAINER_INITIAL);
        assertEquals("container_number", CSIFeedConstants.CONTAINER_NUMBER);
        assertEquals("container_description", CSIFeedConstants.CONTAINER_DESCRIPTION);
        assertEquals("ui_description", CSIFeedConstants.UI_DESCRIPTION);
        assertEquals("creationDate", CSIFeedConstants.CREATIONDATE);
        assertEquals("location_literal", CSIFeedConstants.LOCATION_LITERAL);
        assertEquals("CITY_UN_CODE", CSIFeedConstants.CITY_UN_CODE);
        assertEquals("LOCATION_TYPE", CSIFeedConstants.LOCATION_TYPE);
        assertEquals("city", CSIFeedConstants.CITY);
        assertEquals("country", CSIFeedConstants.COUNTRY);
        assertEquals("Company_type", CSIFeedConstants.COMPANY_TYPE);
        assertEquals("ES_COMPANY_ID", CSIFeedConstants.ES_COMPANY_ID);
        assertEquals("COMPANY_NAME", CSIFeedConstants.COMPANY_NAME);
        assertEquals("PACKAGE_LEVEL", CSIFeedConstants.PACKAGE_LEVEL);
        assertEquals("country_geo_id", CSIFeedConstants.COUNTRY_GEO_ID);
        assertEquals("MessageDateFormat", CSIFeedConstants.MSG_DATE_FORMAT);
        assertEquals("CreationDateFormat", CSIFeedConstants.CREATIONDATE_FORMAT);
        assertEquals("1.0", CSIFeedConstants.CONTENT_SCHEMA_VERSION);
        assertEquals("package_type_id", CSIFeedConstants.PCKG_TYPE_ID);
        assertEquals("description", CSIFeedConstants.DESCRIPTION);
        assertEquals("edifactCode", CSIFeedConstants.EDIFACTCODE);
        assertEquals("ansicode", CSIFeedConstants.ANSICODE);
        assertEquals("ansi_code", CSIFeedConstants.ANSI_CODE);
        
        // Cursor Names
        assertEquals("p_si_acceskey", CSIFeedConstants.P_SI_ACCESSKEY);
        assertEquals("p_si_reefer_ind", CSIFeedConstants.P_SI_REEFER_IND);
        assertEquals("p_si_details", CSIFeedConstants.P_SI_DETAILS);
        assertEquals("p_si_location", CSIFeedConstants.P_SI_LOCATION);
        assertEquals("p_si_payterm_dtls", CSIFeedConstants.P_SI_PAYTERM_DTLS);
        assertEquals("p_si_es_comp_id", CSIFeedConstants.P_SI_ES_COMP_ID);
        assertEquals("p_si_packag_dtls", CSIFeedConstants.P_SI_PACKAG_DTLS);
        assertEquals("p_container_description", CSIFeedConstants.P_CONTAINER_DESCRIPTION);
        assertEquals("p_si_container_location", CSIFeedConstants.P_SI_CONTAINER_LOCATION);
        assertEquals("get_si_details", CSIFeedConstants.CALL_GET_SI_DETAILS);
        assertEquals("prc_get_si_pkg_typ_dtls", CSIFeedConstants.CALL_GET_SI_PKG_TYPE);
        assertEquals("p_cur_si_pkg_typ_dtls", CSIFeedConstants.P_CUR_SI_PKG_TYP_DTLS);
        assertEquals("p_edi_ansi", CSIFeedConstants.P_EDI_ANSI);
        assertEquals("p_si_vessel_details", CSIFeedConstants.P_SI_VESSEL_DETAILS);
        assertEquals("p_si_clause", CSIFeedConstants.P_SI_CLAUSE);
        
        // Feed builder constants
        assertEquals("Consolidator", CSIFeedConstants.CONSOLIDATOR);
        assertEquals("ContainerStuffingLocation", CSIFeedConstants.CONT_STUFFING_LOC);
        assertEquals("[", CSIFeedConstants.START_SBRACKET);
        assertEquals("]", CSIFeedConstants.END_SBRACKET);
        assertEquals("", CSIFeedConstants.EMPTY_STRING);
        assertEquals("ConsigneeReferenceNumber", CSIFeedConstants.CONS_REFERNCE_NO);
        assertEquals("ConsigneeOrderNumber", CSIFeedConstants.CONS_ORDER_NO);
        assertEquals("ExportRegistryNumber", CSIFeedConstants.EXPRT_REG_NO);
        assertEquals("ExportersReferenceNumber", CSIFeedConstants.EXPRT_REF_NO);
        assertEquals("NonFreighted", CSIFeedConstants.NON_FREIGHT);
        assertEquals("NotFreighted", CSIFeedConstants.NOT_FREIGHT);
        assertEquals("HouseBillOfLading", CSIFeedConstants.HOUSE_BL);
        assertEquals("HouseBill", CSIFeedConstants.HOUSE_BILL);
        assertEquals("SeaWaybill", CSIFeedConstants.SEA_WAY_BIL);
        assertEquals("SeaWayBill", CSIFeedConstants.SEA_WAY_BILL);
        assertEquals("Original", CSIFeedConstants.ORIGINAL);
        assertEquals("SIOriginal", CSIFeedConstants.SIORIGINAL);
        assertEquals("Replace", CSIFeedConstants.REPLACE);
        assertEquals("SIReplace", CSIFeedConstants.SIREPLACE);
        assertEquals("PlaceofPayment", CSIFeedConstants.PLACEOFPAYMENT);
        assertEquals("PlaceOfPayment", CSIFeedConstants.PLACE_OF_PAYMENT);
        assertEquals("BillofLadingReleaseOffice", CSIFeedConstants.BOL_RELEASE_OFC);
        assertEquals("BLReleaseOffice", CSIFeedConstants.BL_RELEASE_OFC);
        assertEquals("GovtAssignedIdentifier", CSIFeedConstants.GOVT_ASSGND_IDNTIFIER);
        assertEquals("TaxIDNumber", CSIFeedConstants.TAX_ID_NO);
        assertEquals("Maritime", CSIFeedConstants.MARITIME);
        assertEquals("MaritimeTransport", CSIFeedConstants.MARITIME_TRANS);
        assertEquals("PartnerAlias", CSIFeedConstants.PARTNERALIAS);
        assertEquals("INTTRACompanyID", CSIFeedConstants.INTTRACMPNYID);
        assertEquals("BlReleaseDate", CSIFeedConstants.BL_REL_DATE);
        assertEquals("BillOfLadingDate", CSIFeedConstants.BL_DATE);
        assertEquals("1", CSIFeedConstants.DEFAULT_EQUIPMENT_ID);
        assertEquals("MTQ", CSIFeedConstants.MTQ);
        assertEquals("CBM", CSIFeedConstants.CBM);
        assertEquals("FTQ", CSIFeedConstants.FTQ);
        assertEquals("CBF", CSIFeedConstants.CBF);
        assertEquals("BLReleaseDate", CSIFeedConstants.BLREL_DATE);
        assertEquals("DestinationTerminalHandling", CSIFeedConstants.DESTINATIONTERMINALHANDLING);
        assertEquals("DestinationHaulage", CSIFeedConstants.DESTINATIONHAULAGE);
        assertEquals("OceanFreight", CSIFeedConstants.OCEANFREIGHT);
        assertEquals("OriginTerminalHandling", CSIFeedConstants.ORIGINTERMINALHANDLING);
        assertEquals("OriginHaulage", CSIFeedConstants.ORIGINHAULAGE);
        assertEquals("AllCharges", CSIFeedConstants.ALLCHARGES);
        assertEquals("Additional", CSIFeedConstants.ADDITIONAL);
        assertEquals("Collect", CSIFeedConstants.COLLECT);
        assertEquals("Prepaid", CSIFeedConstants.PREPAID);
        assertEquals("PayableElsewhere", CSIFeedConstants.PAYABLEELSEWHERE);
        assertEquals("ThirdPartyToPay", CSIFeedConstants.THIRDPARTYTOPAY);
        assertEquals("yyyyMMddHHmmss", CSIFeedConstants.TARGET_FORMAT);
        assertEquals("yyyy-MM-dd HH:mm:ss", CSIFeedConstants.SOURCE_FORMAT);
        assertEquals("city_name", CSIFeedConstants.CITY_NAME);
        assertEquals("ChargeType", CSIFeedConstants.CHARGETYPE);
        assertEquals("UNLOC", CSIFeedConstants.UNLOC);
        assertEquals("EXPORT_LICENSE_NUMBER", CSIFeedConstants.EXPORT_LICENSE_NUMBER);
        assertEquals("LETTER_OF_CREDIT_NUMBER", CSIFeedConstants.LETTER_OF_CREDIT_NUMBER);
        assertEquals("countrycode", CSIFeedConstants.COUNTRYCODE);
        assertEquals("lloydscode", CSIFeedConstants.LLOYDSCODE);
        assertEquals("HouseBillNumber", CSIFeedConstants.HOUSEBILLNUMBER);
        assertEquals("BookingNumber", CSIFeedConstants.BOOKINGNUMBER);
        assertEquals("true", CSIFeedConstants.TRUE);
        assertEquals("false", CSIFeedConstants.FALSE);
        assertEquals("0", CSIFeedConstants.SID_VALUE);
        assertEquals("default_description", CSIFeedConstants.DEFAULT_DESCRIPTION);
        assertEquals("NONE", CSIFeedConstants.NONE);
        assertEquals("country_un_code", CSIFeedConstants.COUNTRY_UN_CODE);
        assertEquals("geography_area_id", CSIFeedConstants.GEOGRAPHY_AREA_ID);
        
        // Report Details Elements
        assertEquals("dataSource", CSIFeedConstants.DATA_SOURCE);
        assertEquals("shipmentId", CSIFeedConstants.SHIPMENT_ID);
        assertEquals("issueDatetime", CSIFeedConstants.ISSUE_DATETIME);
        assertEquals("issueDatetimeFormat", CSIFeedConstants.ISSUE_DATETIME_FORMAT);
        assertEquals("routingInstructions", CSIFeedConstants.ROUTING_INSTRUCTIONS);
        assertEquals("creationMethod", CSIFeedConstants.CREATION_METHOD);
        assertEquals("transactionVersion", CSIFeedConstants.TRANSACTION_VERSION);
        assertEquals("productVersion", CSIFeedConstants.PRODUCT_VERSION);
        assertEquals("transactionFormat", CSIFeedConstants.TRANSACTION_FORMAT);
        assertEquals("transactionFormatVersion", CSIFeedConstants.TRANSACTION_FORMAT_VERSION);
        assertEquals("subscriptionDetailId", CSIFeedConstants.SUBSCRIPTION_DETAILS_ID);
        assertEquals("subscriptionDetailCompanyId", CSIFeedConstants.SUBSCRIPTION_DETAILS_COMPANY_ID);
        assertEquals("subscriptionDetailCompanyName", CSIFeedConstants.SUBSCRIPTION_DETAILS_COMPANY_NAME);
        assertEquals("subscriptionDetailSenderDetail", CSIFeedConstants.SUBSCRIPTION_DETAILS_SENDER_DETAIL);
        assertEquals("subscriptionDetailSenderEdiId", CSIFeedConstants.SUBSCRIPTION_DETAILS_SENDER_EDIID);
    }

    // ==================== CVisibilityConstants Tests ====================

    @Test
    public void testCVisibilityConstants_Instantiation() {
        // Test that constants class can be instantiated (for coverage)
        CVisibilityConstants constants = new CVisibilityConstants();
        assertNotNull(constants);
    }

    // ==================== CVisibilityExceptionConstants Tests ====================

    @Test
    public void testCVisibilityExceptionConstants_Instantiation() {
        // Test that exception constants class can be instantiated (for coverage)
        CVisibilityExceptionConstants constants = new CVisibilityExceptionConstants();
        assertNotNull(constants);
    }
}
