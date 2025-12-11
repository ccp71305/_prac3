package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage;

import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.model.DetentionDemurrage;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.DetentionAndDemurrageDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DetentionAndDemurrageReportTest {

    @Mock
    private ReportRequestService reportRequestService;

    @Mock
    private DetentionAndDemurrageDao detentionAndDemurrageDao;

    @Mock
    private ExcelWriter excelWriter;

    @Mock
    private EmailSender emailSender;

    @Mock
    private BlacklistEmailService blacklistEmailService;

    private DetentionAndDemurrageReport report;

    private Integer revisionBatchSize = 100;

    @Before
    public void setUp() {
        report = new DetentionAndDemurrageReport(
                reportRequestService,
                detentionAndDemurrageDao,
                revisionBatchSize,
                excelWriter,
                emailSender,
                blacklistEmailService
        );
    }

    // ============= Constructor Tests =============

    @Test
    public void testConstructor() {
        assertNotNull("Report should not be null", report);
        assertNotNull("DetentionAndDemurrageDao should be set", getFieldValue(report, "detentionAndDemurrageDao"));
        assertNotNull("ExcelWriter should be set", getFieldValue(report, "excelWriter"));
    }

    // ============= getNewInstance Tests =============

    @Test
    public void testGetNewInstance() throws Exception {
        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("getNewInstance");
        method.setAccessible(true);
        Report newInstance = (Report) method.invoke(report);

        assertNotNull("New instance should not be null", newInstance);
        assertTrue("Should be instance of DetentionAndDemurrageReport", newInstance instanceof DetentionAndDemurrageReport);
        assertNotSame("Should be a different instance", report, newInstance);
    }

    // ============= validateReportDependencies Tests =============

    @Test
    public void testValidateReportDependencies_Success() throws Exception {
        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("validateReportDependencies");
        method.setAccessible(true);
        
        // Should not throw exception
        method.invoke(report);
    }

    @Test(expected = IllegalStateException.class)
    public void testValidateReportDependencies_WithNullDao() throws Throwable {
        DetentionAndDemurrageReport reportWithNullDao = new DetentionAndDemurrageReport(
                reportRequestService,
                null,
                revisionBatchSize,
                excelWriter,
                emailSender,
                blacklistEmailService
        );

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("validateReportDependencies");
        method.setAccessible(true);

        try {
            method.invoke(reportWithNullDao);
        } catch (Exception e) {
            throw e.getCause();
        }
    }

    // ============= preExecute Tests =============

    @Test
    public void testPreExecute_WithEmptyLocationParameters() throws Exception {
        RequestParameters params = createRequestParameters(Collections.emptyList(), Collections.emptyList());
        setFieldValue(report, "requestParameters", params);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("preExecute");
        method.setAccessible(true);
        method.invoke(report);

        verify(detentionAndDemurrageDao, never()).getLocationCode(anyList());
    }

    @Test
    public void testPreExecute_WithPortOfLoad() throws Exception {
        List<String> polIds = Arrays.asList("123", "456");
        RequestParameters params = createRequestParameters(polIds, Collections.emptyList());
        setFieldValue(report, "requestParameters", params);

        List<LocationCode> mockLocationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(123L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(456L).unlocCode("USLAX").build()
        );
        when(detentionAndDemurrageDao.getLocationCode(anyList())).thenReturn(mockLocationCodes);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("preExecute");
        method.setAccessible(true);
        method.invoke(report);

        verify(detentionAndDemurrageDao).getLocationCode(argThat(list -> list.size() == 2));
        List<LocationCode> locationCodes = getFieldValue(report, "locationCodes");
        assertEquals(2, locationCodes.size());
    }

    @Test
    public void testPreExecute_WithPlaceOfDelivery() throws Exception {
        List<String> plodIds = Arrays.asList("789");
        RequestParameters params = createRequestParameters(Collections.emptyList(), plodIds);
        setFieldValue(report, "requestParameters", params);

        List<LocationCode> mockLocationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(789L).unlocCode("GBLON").build()
        );
        when(detentionAndDemurrageDao.getLocationCode(anyList())).thenReturn(mockLocationCodes);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("preExecute");
        method.setAccessible(true);
        method.invoke(report);

        verify(detentionAndDemurrageDao).getLocationCode(argThat(list -> list.size() == 1));
    }

    @Test
    public void testPreExecute_WithBothLocations() throws Exception {
        List<String> polIds = Arrays.asList("123", "456");
        List<String> plodIds = Arrays.asList("789", "123");
        RequestParameters params = createRequestParameters(polIds, plodIds);
        setFieldValue(report, "requestParameters", params);

        List<LocationCode> mockLocationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(123L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(456L).unlocCode("USLAX").build(),
                LocationCode.builder().geographyAreaId(789L).unlocCode("GBLON").build()
        );
        when(detentionAndDemurrageDao.getLocationCode(anyList())).thenReturn(mockLocationCodes);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("preExecute");
        method.setAccessible(true);
        method.invoke(report);

        // Should have distinct values only
        verify(detentionAndDemurrageDao).getLocationCode(argThat(list -> list.size() == 3));
    }

    @Test
    public void testPreExecute_WithNullValues() throws Exception {
        List<String> polIds = Arrays.asList("123", null, "456");
        RequestParameters params = createRequestParameters(polIds, Collections.emptyList());
        setFieldValue(report, "requestParameters", params);

        List<LocationCode> mockLocationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(123L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(456L).unlocCode("USLAX").build()
        );
        when(detentionAndDemurrageDao.getLocationCode(anyList())).thenReturn(mockLocationCodes);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("preExecute");
        method.setAccessible(true);
        method.invoke(report);

        // Null values should be filtered out
        verify(detentionAndDemurrageDao).getLocationCode(argThat(list -> list.size() == 2 && !list.contains(null)));
    }

    // ============= execute Tests =============

    @Test
    public void testExecute_WithEmptyCategory() throws Exception {
        RequestParameters params = createRequestParametersWithCategory(Collections.emptyList());
        setFieldValue(report, "requestParameters", params);
        setFieldValue(report, "locationCodes", new ArrayList<>());

        List<DetentionDemurrage> mockDetentionList = Arrays.asList(new DetentionDemurrage(), new DetentionDemurrage());
        List<DetentionDemurrage> mockDemurrageList = Arrays.asList(new DetentionDemurrage());

        when(detentionAndDemurrageDao.getDetentionDetails(any(), any(), anyLong())).thenReturn(mockDetentionList);
        when(detentionAndDemurrageDao.getDemurrageDetails(any(), any(), anyLong())).thenReturn(mockDemurrageList);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("execute");
        method.setAccessible(true);
        method.invoke(report);

        verify(detentionAndDemurrageDao).getDetentionDetails(any(), any(), anyLong());
        verify(detentionAndDemurrageDao).getDemurrageDetails(any(), any(), anyLong());

        List<DetentionDemurrage> detentionList = getFieldValue(report, "detentionList");
        List<DetentionDemurrage> demurrageList = getFieldValue(report, "demurrageList");
        assertEquals(2, detentionList.size());
        assertEquals(1, demurrageList.size());
    }

    @Test
    public void testExecute_WithDetentionCategory() throws Exception {
        RequestParameters params = createRequestParametersWithCategory(Arrays.asList(Parameter.PARAM_VALUE_STR_ONE));
        setFieldValue(report, "requestParameters", params);
        setFieldValue(report, "locationCodes", new ArrayList<>());

        List<DetentionDemurrage> mockDetentionList = Arrays.asList(new DetentionDemurrage());
        when(detentionAndDemurrageDao.getDetentionDetails(any(), any(), anyLong())).thenReturn(mockDetentionList);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("execute");
        method.setAccessible(true);
        method.invoke(report);

        verify(detentionAndDemurrageDao).getDetentionDetails(any(), any(), anyLong());
        verify(detentionAndDemurrageDao, never()).getDemurrageDetails(any(), any(), anyLong());

        List<DetentionDemurrage> detentionList = getFieldValue(report, "detentionList");
        assertEquals(1, detentionList.size());
    }

    @Test
    public void testExecute_WithDemurrageCategory() throws Exception {
        RequestParameters params = createRequestParametersWithCategory(Arrays.asList(Parameter.PARAM_VALUE_STR_TWO));
        setFieldValue(report, "requestParameters", params);
        setFieldValue(report, "locationCodes", new ArrayList<>());

        List<DetentionDemurrage> mockDemurrageList = Arrays.asList(new DetentionDemurrage(), new DetentionDemurrage());
        when(detentionAndDemurrageDao.getDemurrageDetails(any(), any(), anyLong())).thenReturn(mockDemurrageList);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("execute");
        method.setAccessible(true);
        method.invoke(report);

        verify(detentionAndDemurrageDao, never()).getDetentionDetails(any(), any(), anyLong());
        verify(detentionAndDemurrageDao).getDemurrageDetails(any(), any(), anyLong());

        List<DetentionDemurrage> demurrageList = getFieldValue(report, "demurrageList");
        assertEquals(2, demurrageList.size());
    }

    @Test
    public void testExecute_WithBothCategories() throws Exception {
        RequestParameters params = createRequestParametersWithCategory(Arrays.asList(
                Parameter.PARAM_VALUE_STR_ONE, 
                Parameter.PARAM_VALUE_STR_TWO
        ));
        setFieldValue(report, "requestParameters", params);
        setFieldValue(report, "locationCodes", new ArrayList<>());

        List<DetentionDemurrage> mockDetentionList = Arrays.asList(new DetentionDemurrage());
        List<DetentionDemurrage> mockDemurrageList = Arrays.asList(new DetentionDemurrage());

        when(detentionAndDemurrageDao.getDetentionDetails(any(), any(), anyLong())).thenReturn(mockDetentionList);
        when(detentionAndDemurrageDao.getDemurrageDetails(any(), any(), anyLong())).thenReturn(mockDemurrageList);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("execute");
        method.setAccessible(true);
        method.invoke(report);

        verify(detentionAndDemurrageDao).getDetentionDetails(any(), any(), anyLong());
        verify(detentionAndDemurrageDao).getDemurrageDetails(any(), any(), anyLong());
    }

    // ============= postExecute Tests =============

    @Test
    public void testPostExecute_Success() throws Exception {
        setFieldValue(report, "detentionList", Arrays.asList(new DetentionDemurrage()));
        setFieldValue(report, "demurrageList", Arrays.asList(new DetentionDemurrage()));
        setFieldValue(report, "displayParameterList", new ArrayList<>());
        
        ReportOutput mockReportOutput = mock(ReportOutput.class);
        setFieldValue(report, "reportOutput", mockReportOutput);

        byte[] mockExcelData = new byte[]{1, 2, 3};
        when(excelWriter.write(anyList())).thenReturn(mockExcelData);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("postExecute");
        method.setAccessible(true);
        method.invoke(report);

        verify(excelWriter).write(argThat(list -> list.size() == 3));
        verify(mockReportOutput).addReportFile(any(ReportFile.class));
    }

    @Test(expected = RuntimeException.class)
    public void testPostExecute_WithException() throws Throwable {
        setFieldValue(report, "detentionList", new ArrayList<>());
        setFieldValue(report, "demurrageList", new ArrayList<>());
        setFieldValue(report, "displayParameterList", new ArrayList<>());

        when(excelWriter.write(anyList())).thenThrow(new RuntimeException("Excel write error"));

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("postExecute");
        method.setAccessible(true);

        try {
            method.invoke(report);
        } catch (Exception e) {
            throw e.getCause();
        }
    }

    // ============= buildEmailVariables Tests =============

    @Test
    public void testBuildEmailVariables() {
        RequestParameters params = RequestParameters.builder()
                .requestId(12345L)
                .requestParameterList(Arrays.asList(
                        RequestParameter.builder().name(Parameter.START_DATE).value("01-Jan-2024").build(),
                        RequestParameter.builder().name(Parameter.END_DATE).value("31-Jan-2024").build()
                ))
                .build();
        setFieldValue(report, "requestParameters", params);
        setFieldValue(report, "requestId", 12345L);

        EmailParams emailParams = EmailParams.builder()
                .attachmentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .attachmentContent(new byte[]{1, 2, 3})
                .preferredLanguage("en")
                .build();

        Map<String, Object> result = report.buildEmailVariables(emailParams);

        assertNotNull("Email variables should not be null", result);
        assertTrue("Should have HAS_ATTACHMENT", (Boolean) result.get(EmailContants.HAS_ATTACHMENT));
        assertEquals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", 
                result.get(EmailContants.ATTACHMENT_TYPE));
        assertNotNull("Should have attachment stream", result.get(EmailContants.ATTACHMENT_STREAM));
        
        String fileName = (String) result.get(EmailContants.FILE_NAME);
        assertTrue("Filename should contain INTTRA", fileName.contains("INTTRA"));
        assertTrue("Filename should contain request ID", fileName.contains("12345"));
        assertTrue("Filename should contain DnD_Report", fileName.contains("DnD_Report"));
        assertTrue("Filename should contain start date", fileName.contains("01-Jan-2024"));
        assertTrue("Filename should contain end date", fileName.contains("31-Jan-2024"));
        assertTrue("Filename should end with xlsx", fileName.endsWith(".xlsx"));
        
        assertEquals("en", result.get(EmailContants.PREFERRED_LANGUAGE));
    }

    @Test
    public void testBuildEmailVariables_WithDifferentDates() {
        RequestParameters params = RequestParameters.builder()
                .requestId(99999L)
                .requestParameterList(Arrays.asList(
                        RequestParameter.builder().name(Parameter.START_DATE).value("15-Dec-2024").build(),
                        RequestParameter.builder().name(Parameter.END_DATE).value("20-Dec-2024").build()
                ))
                .build();
        setFieldValue(report, "requestParameters", params);
        setFieldValue(report, "requestId", 99999L);

        EmailParams emailParams = EmailParams.builder()
                .attachmentType("application/vnd.ms-excel")
                .attachmentContent(new byte[]{})
                .preferredLanguage("fr")
                .build();

        Map<String, Object> result = report.buildEmailVariables(emailParams);

        String fileName = (String) result.get(EmailContants.FILE_NAME);
        assertTrue("Filename should contain 99999", fileName.contains("99999"));
        assertTrue("Filename should contain 15-Dec-2024", fileName.contains("15-Dec-2024"));
        assertTrue("Filename should contain 20-Dec-2024", fileName.contains("20-Dec-2024"));
        assertEquals("fr", result.get(EmailContants.PREFERRED_LANGUAGE));
    }

    // ============= close Tests =============

    @Test
    public void testClose() throws Exception {
        setFieldValue(report, "locationCodes", Arrays.asList(new LocationCode()));
        setFieldValue(report, "detentionList", Arrays.asList(new DetentionDemurrage()));
        setFieldValue(report, "demurrageList", Arrays.asList(new DetentionDemurrage()));
        
        ReportOutput mockReportOutput = mock(ReportOutput.class);
        setFieldValue(report, "reportOutput", mockReportOutput);

        report.close();

        assertNull("locationCodes should be null", getFieldValue(report, "locationCodes"));
        assertNull("detentionList should be null", getFieldValue(report, "detentionList"));
        assertNull("demurrageList should be null", getFieldValue(report, "demurrageList"));
        verify(mockReportOutput).close();
    }

    @Test
    public void testClose_WithNullReportOutput() throws Exception {
        setFieldValue(report, "locationCodes", Arrays.asList(new LocationCode()));
        setFieldValue(report, "detentionList", Arrays.asList(new DetentionDemurrage()));
        setFieldValue(report, "demurrageList", Arrays.asList(new DetentionDemurrage()));
        setFieldValue(report, "reportOutput", null);

        // Should not throw exception
        report.close();

        assertNull("locationCodes should be null", getFieldValue(report, "locationCodes"));
        assertNull("detentionList should be null", getFieldValue(report, "detentionList"));
        assertNull("demurrageList should be null", getFieldValue(report, "demurrageList"));
    }

    // ============= getEmailType Tests =============

    @Test
    public void testGetEmailType() {
        EmailType result = report.getEmailType();
        
        assertNotNull("EmailType should not be null", result);
        assertEquals("Should return DnD email type", EmailType.DnD, result);
    }

    // ============= Private Sheet Building Methods Tests =============

    @Test
    public void testGetDetentionSheet() throws Exception {
        List<DetentionDemurrage> mockDetentionList = Arrays.asList(
                new DetentionDemurrage(),
                new DetentionDemurrage()
        );
        setFieldValue(report, "detentionList", mockDetentionList);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("getDetentionSheet");
        method.setAccessible(true);
        ResultSheet result = (ResultSheet) method.invoke(report);

        assertNotNull("ResultSheet should not be null", result);
        assertEquals("DETENTION DETAILS", result.getName());
        assertEquals(1, result.getRowsOffSet());
        assertEquals(2, result.getResults().size());
        assertEquals(DetentionDemurrage.class, result.getHeaderClass());
    }

    @Test
    public void testGetDetentionSheet_WithEmptyList() throws Exception {
        setFieldValue(report, "detentionList", new ArrayList<>());

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("getDetentionSheet");
        method.setAccessible(true);
        ResultSheet result = (ResultSheet) method.invoke(report);

        assertNotNull("ResultSheet should not be null", result);
        assertEquals("DETENTION DETAILS", result.getName());
        assertEquals(0, result.getResults().size());
    }

    @Test
    public void testGetDemurrageSheet() throws Exception {
        List<DetentionDemurrage> mockDemurrageList = Arrays.asList(
                new DetentionDemurrage(),
                new DetentionDemurrage(),
                new DetentionDemurrage()
        );
        setFieldValue(report, "demurrageList", mockDemurrageList);

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("getDemurrageSheet");
        method.setAccessible(true);
        ResultSheet result = (ResultSheet) method.invoke(report);

        assertNotNull("ResultSheet should not be null", result);
        assertEquals("DEMURRAGE DETAILS", result.getName());
        assertEquals(1, result.getRowsOffSet());
        assertEquals(3, result.getResults().size());
        assertEquals(DetentionDemurrage.class, result.getHeaderClass());
    }

    @Test
    public void testGetDemurrageSheet_WithEmptyList() throws Exception {
        setFieldValue(report, "demurrageList", new ArrayList<>());

        Method method = DetentionAndDemurrageReport.class.getDeclaredMethod("getDemurrageSheet");
        method.setAccessible(true);
        ResultSheet result = (ResultSheet) method.invoke(report);

        assertNotNull("ResultSheet should not be null", result);
        assertEquals("DEMURRAGE DETAILS", result.getName());
        assertEquals(0, result.getResults().size());
    }

    // ============= Helper Methods =============

    private RequestParameters createRequestParameters(List<String> polIds, List<String> plodIds) {
        List<RequestParameter> paramList = new ArrayList<>();
        
        for (String polId : polIds) {
            paramList.add(RequestParameter.builder()
                    .name(Parameter.PORT_OF_LOAD_ID)
                    .value(polId)
                    .build());
        }
        
        for (String plodId : plodIds) {
            paramList.add(RequestParameter.builder()
                    .name(Parameter.PLACE_OF_DELIVERY_ID)
                    .value(plodId)
                    .build());
        }

        return RequestParameters.builder()
                .requestId(123L)
                .requestParameterList(paramList)
                .build();
    }

    private RequestParameters createRequestParametersWithCategory(List<String> categories) {
        List<RequestParameter> paramList = new ArrayList<>();
        
        for (String category : categories) {
            paramList.add(RequestParameter.builder()
                    .name(Parameter.P_CATEGORY)
                    .value(category)
                    .build());
        }

        return RequestParameters.builder()
                .requestId(123L)
                .requestParameterList(paramList)
                .build();
    }

    @SuppressWarnings("unchecked")
    private <T> T getFieldValue(Object target, String fieldName) {
        try {
            Field field = getField(target.getClass(), fieldName);
            field.setAccessible(true);
            return (T) field.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get field value: " + fieldName, e);
        }
    }

    private void setFieldValue(Object target, String fieldName, Object value) {
        try {
            Field field = getField(target.getClass(), fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field value: " + fieldName, e);
        }
    }

    private Field getField(Class<?> clazz, String fieldName) {
        try {
            return clazz.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            if (clazz.getSuperclass() != null) {
                return getField(clazz.getSuperclass(), fieldName);
            }
            throw new RuntimeException("Field not found: " + fieldName, e);
        }
    }
}
