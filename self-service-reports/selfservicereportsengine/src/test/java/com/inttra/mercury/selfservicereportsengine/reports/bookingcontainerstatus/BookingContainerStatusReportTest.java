package com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus;

import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.DisplayParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusSummary;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance.BookingContainerStatusDao;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class BookingContainerStatusReportTest {

    @Mock
    private ReportRequestService reportRequestService;

    @Mock
    private BookingContainerStatusDao bookingContainerStatusDao;

    @Mock
    private ExcelWriter excelWriter;

    @Mock
    private EmailSender emailSender;

    @Mock
    private BlacklistEmailService blacklistEmailService;

    @Mock
    private RequestParameters requestParameters;

    @Mock
    private ReportRequest reportRequest;

    @Mock
    private EmailParams emailParams;

    @Captor
    private ArgumentCaptor<List<ResultSheet>> resultSheetsCaptor;

    @Captor
    private ArgumentCaptor<List<String>> geographyIdCaptor;

    private BookingContainerStatusReport bookingContainerStatusReport;

    private final Integer revisionBatchSize = 25;
    private final Long requestId = 12345L;
    private final Date startDateTime = new Date();

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        bookingContainerStatusReport = new BookingContainerStatusReport(
                reportRequestService,
                bookingContainerStatusDao,
                revisionBatchSize,
                excelWriter,
                emailSender,
                blacklistEmailService
        );
        
        // Set up common mock behaviors
        when(requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID))
                .thenReturn(Arrays.asList("POL1", "POL2"));
        when(requestParameters.getStringCollection(Parameter.PORT_OF_DISCHARGE_ID))
                .thenReturn(Arrays.asList("POD1", "POD2"));
        
        when(reportRequest.getReportName()).thenReturn("Test Booking Container Status Report");
        when(emailParams.getPreferredLanguage()).thenReturn("EN");
        
        // Set up private fields using reflection
        setPrivateField(bookingContainerStatusReport, "requestParameters", requestParameters);
        setPrivateField(bookingContainerStatusReport, "reportRequest", reportRequest);
        setPrivateField(bookingContainerStatusReport, "requestId", requestId);
        setPrivateField(bookingContainerStatusReport, "startDateTime", startDateTime);
        setPrivateField(bookingContainerStatusReport, "reportOutput", new ReportOutput());
    }

    @After
    public void tearDown() {
        bookingContainerStatusReport = null;
    }

    @Test
    public void testConstructorWithValidParameters() {
        BookingContainerStatusReport report = new BookingContainerStatusReport(
                reportRequestService,
                bookingContainerStatusDao,
                revisionBatchSize,
                excelWriter,
                emailSender,
                blacklistEmailService
        );
        
        assertNotNull("Report should be created successfully", report);
    }

    @Test
    public void testGetNewInstance() {
        BookingContainerStatusReport newInstance = 
                (BookingContainerStatusReport) bookingContainerStatusReport.getNewInstance();
        
        assertNotNull("New instance should be created", newInstance);
        assertNotEquals("New instance should be different from original", 
                bookingContainerStatusReport, newInstance);
        assertTrue("New instance should be of same class", 
                newInstance instanceof BookingContainerStatusReport);
    }

    @Test
    public void testPreExecuteWithLocationCodes() throws Exception {
        // Setup
        LocationCode locationCode1 = LocationCode.builder()
                .geographyAreaId(1L)
                .unlocCode("CODE1")
                .countryName("Location 1")
                .build();
        LocationCode locationCode2 = LocationCode.builder()
                .geographyAreaId(2L)
                .unlocCode("CODE2")
                .countryName("Location 2")
                .build();
        
        when(reportRequestService.getLocationCodes(anyList()))
                .thenReturn(Arrays.asList(locationCode1, locationCode2));

        // Execute
        Method preExecuteMethod = BookingContainerStatusReport.class.getDeclaredMethod("preExecute");
        preExecuteMethod.setAccessible(true);
        preExecuteMethod.invoke(bookingContainerStatusReport);

        // Verify
        verify(reportRequestService).getLocationCodes(geographyIdCaptor.capture());
        List<String> capturedIds = geographyIdCaptor.getValue();
        assertEquals("Should contain 4 geography IDs", Integer.valueOf(4), Integer.valueOf(capturedIds.size()));
        assertTrue("Should contain POL1", capturedIds.contains("POL1"));
        assertTrue("Should contain POL2", capturedIds.contains("POL2"));
        assertTrue("Should contain POD1", capturedIds.contains("POD1"));
        assertTrue("Should contain POD2", capturedIds.contains("POD2"));

        AdditionalParameters additionalParameters = getPrivateField(bookingContainerStatusReport, "additionalParameters");
        assertNotNull("AdditionalParameters should be set", additionalParameters);
        assertEquals("Should have 2 location codes", Integer.valueOf(2), Integer.valueOf(additionalParameters.getLocationCodeList().size()));
    }

    @Test
    public void testPreExecuteWithEmptyLocationCodes() throws Exception {
        // Setup - return empty collections
        when(requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID))
                .thenReturn(Collections.emptyList());
        when(requestParameters.getStringCollection(Parameter.PORT_OF_DISCHARGE_ID))
                .thenReturn(Collections.emptyList());

        // Execute
        Method preExecuteMethod = BookingContainerStatusReport.class.getDeclaredMethod("preExecute");
        preExecuteMethod.setAccessible(true);
        preExecuteMethod.invoke(bookingContainerStatusReport);

        // Verify
        verify(reportRequestService, never()).getLocationCodes(anyList());
        AdditionalParameters additionalParameters = getPrivateField(bookingContainerStatusReport, "additionalParameters");
        assertNotNull("AdditionalParameters should be set", additionalParameters);
        assertTrue("Location code list should be empty", additionalParameters.getLocationCodeList().isEmpty());
    }

    @Test
    public void testPreExecuteWithNullValues() throws Exception {
        // Setup - return collections with null values
        when(requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID))
                .thenReturn(Arrays.asList("POL1", null, "POL2"));
        when(requestParameters.getStringCollection(Parameter.PORT_OF_DISCHARGE_ID))
                .thenReturn(Arrays.asList(null, "POD1"));

        when(reportRequestService.getLocationCodes(anyList()))
                .thenReturn(Collections.emptyList());

        // Execute
        Method preExecuteMethod = BookingContainerStatusReport.class.getDeclaredMethod("preExecute");
        preExecuteMethod.setAccessible(true);
        preExecuteMethod.invoke(bookingContainerStatusReport);

        // Verify
        verify(reportRequestService).getLocationCodes(geographyIdCaptor.capture());
        List<String> capturedIds = geographyIdCaptor.getValue();
        assertEquals("Should contain 3 non-null IDs", Integer.valueOf(3), Integer.valueOf(capturedIds.size()));
        assertFalse("Should not contain null values", capturedIds.contains(null));
    }

    @Test
    public void testExecuteMethod() throws Exception {
        // Setup
        List<String> filteredIds = Arrays.asList("ID1", "ID2", "ID3");
        List<BookingContainerStatusSummary> summaries = createMockSummaries();
        List<BookingContainerStatusDetail> details = createMockDetails();

        when(bookingContainerStatusDao.getFilteredIdList(any(), any(), eq(requestId)))
                .thenReturn(filteredIds);
        when(bookingContainerStatusDao.getBookingContainerStatusSummaries(filteredIds, revisionBatchSize, requestId))
                .thenReturn(summaries);
        when(bookingContainerStatusDao.getBookingContainerStatusDetails(filteredIds, revisionBatchSize, requestId))
                .thenReturn(details);

        // Set up additional parameters
        AdditionalParameters additionalParams = AdditionalParameters.builder()
                .locationCodeList(Collections.emptyList())
                .build();
        setPrivateField(bookingContainerStatusReport, "additionalParameters", additionalParams);

        // Execute
        Method executeMethod = BookingContainerStatusReport.class.getDeclaredMethod("execute");
        executeMethod.setAccessible(true);
        executeMethod.invoke(bookingContainerStatusReport);

        // Verify
        verify(bookingContainerStatusDao).getFilteredIdList(requestParameters, additionalParams, requestId);
        verify(bookingContainerStatusDao).getBookingContainerStatusSummaries(filteredIds, revisionBatchSize, requestId);
        verify(bookingContainerStatusDao).getBookingContainerStatusDetails(filteredIds, revisionBatchSize, requestId);

        // Verify internal state
        List<BookingContainerStatusSummary> summaryList = getPrivateField(bookingContainerStatusReport, "summaryList");
        List<BookingContainerStatusDetail> detailList = getPrivateField(bookingContainerStatusReport, "detailList");
        
        assertEquals("Summary list should be set", summaries, summaryList);
        assertEquals("Detail list should be set", details, detailList);
    }

    @Test
    public void testPostExecuteMethod() throws Exception {
        // Setup
        List<BookingContainerStatusSummary> summaries = createMockSummaries();
        List<BookingContainerStatusDetail> details = createMockDetails();
        byte[] mockReportData = "mock excel data".getBytes();

        setPrivateField(bookingContainerStatusReport, "summaryList", summaries);
        setPrivateField(bookingContainerStatusReport, "detailList", details);
        
        // Initialize displayParameterList to avoid NullPointerException
        List<DisplayParameter> displayParams = new ArrayList<>();
        displayParams.add(DisplayParameter.builder().name("ReportID").value("12345").build());
        displayParams.add(DisplayParameter.builder().name("Report Start time").value("09-Dec-2025 11:00:00").build());
        setPrivateField(bookingContainerStatusReport, "displayParameterList", displayParams);

        when(excelWriter.write(anyList())).thenReturn(mockReportData);

        // Execute
        Method postExecuteMethod = BookingContainerStatusReport.class.getDeclaredMethod("postExecute");
        postExecuteMethod.setAccessible(true);
        postExecuteMethod.invoke(bookingContainerStatusReport);

        // Verify
        verify(excelWriter).write(resultSheetsCaptor.capture());
        List<ResultSheet> capturedSheets = resultSheetsCaptor.getValue();
        
        assertEquals("Should have 3 sheets", Integer.valueOf(3), Integer.valueOf(capturedSheets.size()));
        
        // Check sheet names and structure
        assertEquals("First sheet should be parameters", "Parameters", capturedSheets.get(0).getName());
        assertEquals("Second sheet should be summary", "Container Events - Summary", capturedSheets.get(1).getName());
        assertEquals("Third sheet should be detail", "Container Events - Detail", capturedSheets.get(2).getName());

        // Verify report output
        ReportOutput reportOutput = bookingContainerStatusReport.getReportOutput();
        assertEquals("Should have one report file", Integer.valueOf(1), Integer.valueOf(reportOutput.getReportFileList().size()));
        
        ReportFile reportFile = reportOutput.getReportFileList().get(0);
        assertEquals("File name should match", "BookingContainerStatusReport", reportFile.getName());
        assertEquals("File extension should be xlsx", "XLSX", reportFile.getFileExtension());
        assertArrayEquals("File data should match", mockReportData, reportFile.getData());
    }

    @Test
    public void testPostExecuteWithException() throws Exception {
        // Setup
        setPrivateField(bookingContainerStatusReport, "summaryList", createMockSummaries());
        setPrivateField(bookingContainerStatusReport, "detailList", createMockDetails());
        
        // Initialize displayParameterList to avoid NullPointerException
        List<DisplayParameter> displayParams = new ArrayList<>();
        displayParams.add(DisplayParameter.builder().name("ReportID").value("12345").build());
        setPrivateField(bookingContainerStatusReport, "displayParameterList", displayParams);

        when(excelWriter.write(anyList())).thenThrow(new RuntimeException("Excel write error"));

        // Execute and expect InvocationTargetException which wraps the RuntimeException
        try {
            Method postExecuteMethod = BookingContainerStatusReport.class.getDeclaredMethod("postExecute");
            postExecuteMethod.setAccessible(true);
            postExecuteMethod.invoke(bookingContainerStatusReport);
            fail("Expected InvocationTargetException to be thrown");
        } catch (InvocationTargetException e) {
            // Verify the cause is the RuntimeException we expected
            assertTrue("Cause should be RuntimeException", e.getCause() instanceof RuntimeException);
            assertTrue("Exception message should contain expected text", 
                    e.getCause().getMessage().contains("Excel write error"));
        }
    }

    @Test
    public void testGetEmailType() {
        EmailType emailType = bookingContainerStatusReport.getEmailType();
        assertEquals("Email type should be GEN", EmailType.GEN, emailType);
    }

    @Test
    public void testBuildEmailVariables() {
        // Setup - ensure emailParams returns the expected language
        when(emailParams.getPreferredLanguage()).thenReturn("EN");
        
        // Execute
        Map<String, Object> emailVariables = bookingContainerStatusReport.buildEmailVariables(emailParams);

        // Verify
        assertNotNull("Email variables should not be null", emailVariables);
        assertEquals("Report ID should match", requestId, (Long) emailVariables.get(Constants.REPORT_ID));
        assertEquals("Report name should match", "Test Booking Container Status Report", 
                (String) emailVariables.get(Constants.REPORT_NAME));
        assertNotNull("Run date should be present", emailVariables.get(Constants.RUN_DATE));
        assertEquals("Preferred language should match", "EN", 
                (String) emailVariables.get(EmailContants.PREFERRED_LANGUAGE));

        // Verify date format
        String runDate = (String) emailVariables.get(Constants.RUN_DATE);
        assertTrue("Run date should contain formatted date", runDate.length() > 0);
    }

    @Test
    public void testClose() throws Exception {
        // Setup
        setPrivateField(bookingContainerStatusReport, "summaryList", createMockSummaries());
        setPrivateField(bookingContainerStatusReport, "detailList", createMockDetails());
        setPrivateField(bookingContainerStatusReport, "additionalParameters", 
                AdditionalParameters.builder().build());

        ReportOutput mockReportOutput = mock(ReportOutput.class);
        setPrivateField(bookingContainerStatusReport, "reportOutput", mockReportOutput);

        // Execute
        bookingContainerStatusReport.close();

        // Verify
        verify(mockReportOutput).close();
        
        // Check that fields are nullified
        assertNull("Additional parameters should be null", 
                getPrivateField(bookingContainerStatusReport, "additionalParameters"));
        assertNull("Detail list should be null", 
                getPrivateField(bookingContainerStatusReport, "detailList"));
        assertNull("Summary list should be null", 
                getPrivateField(bookingContainerStatusReport, "summaryList"));
    }

    @Test
    public void testCloseWithNullReportOutput() throws Exception {
        // Setup
        setPrivateField(bookingContainerStatusReport, "reportOutput", null);

        // Execute - should not throw exception
        bookingContainerStatusReport.close();

        // Verify fields are still nullified
        assertNull("Additional parameters should be null", 
                getPrivateField(bookingContainerStatusReport, "additionalParameters"));
    }

    @Test
    public void testValidateReportDependencies() throws Exception {
        // Execute - should not throw exception with valid DAO
        Method validateMethod = BookingContainerStatusReport.class
                .getDeclaredMethod("validateReportDependencies");
        validateMethod.setAccessible(true);
        validateMethod.invoke(bookingContainerStatusReport);
    }

    @Test
    public void testValidateReportDependenciesWithNullDao() throws Exception {
        // Setup - create report with null DAO
        BookingContainerStatusReport reportWithNullDao = new BookingContainerStatusReport(
                reportRequestService, null, revisionBatchSize, excelWriter, emailSender, blacklistEmailService);

        // Execute and expect InvocationTargetException which wraps IllegalStateException
        try {
            Method validateMethod = BookingContainerStatusReport.class
                    .getDeclaredMethod("validateReportDependencies");
            validateMethod.setAccessible(true);
            validateMethod.invoke(reportWithNullDao);
            fail("Expected InvocationTargetException to be thrown");
        } catch (InvocationTargetException e) {
            // Verify the cause is the IllegalStateException we expected
            assertTrue("Cause should be IllegalStateException", e.getCause() instanceof IllegalStateException);
            assertTrue("Exception message should contain expected text", 
                    e.getCause().getMessage().contains("Object is not loaded"));
        }
    }

    @Test
    public void testGetLocationCodesMethod() throws Exception {
        // Setup
        List<LocationCode> expectedLocationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).build(),
                LocationCode.builder().geographyAreaId(2L).build()
        );
        when(reportRequestService.getLocationCodes(anyList())).thenReturn(expectedLocationCodes);

        // Execute
        Method getLocationCodesMethod = BookingContainerStatusReport.class
                .getDeclaredMethod("getLocationCodes");
        getLocationCodesMethod.setAccessible(true);
        List<LocationCode> result = (List<LocationCode>) getLocationCodesMethod.invoke(bookingContainerStatusReport);

        // Verify
        assertEquals("Should return expected location codes", expectedLocationCodes, result);
    }

    @Test
    public void testGetLocationCodesWithDuplicates() throws Exception {
        // Setup - with duplicate values
        when(requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID))
                .thenReturn(Arrays.asList("POL1", "POL1", "POL2"));
        when(requestParameters.getStringCollection(Parameter.PORT_OF_DISCHARGE_ID))
                .thenReturn(Arrays.asList("POL1", "POD1")); // POL1 is duplicate

        when(reportRequestService.getLocationCodes(anyList()))
                .thenReturn(Arrays.asList(LocationCode.builder().geographyAreaId(1L).build()));

        // Execute
        Method getLocationCodesMethod = BookingContainerStatusReport.class
                .getDeclaredMethod("getLocationCodes");
        getLocationCodesMethod.setAccessible(true);
        getLocationCodesMethod.invoke(bookingContainerStatusReport);

        // Verify - should call with distinct values only
        verify(reportRequestService).getLocationCodes(geographyIdCaptor.capture());
        List<String> capturedIds = geographyIdCaptor.getValue();
        assertEquals("Should have 3 distinct IDs", Integer.valueOf(3), Integer.valueOf(capturedIds.size()));
        assertTrue("Should contain POL1 once", capturedIds.contains("POL1"));
        assertTrue("Should contain POL2", capturedIds.contains("POL2"));
        assertTrue("Should contain POD1", capturedIds.contains("POD1"));
    }

    @Test
    public void testGetSummarySheet() throws Exception {
        // Setup
        List<BookingContainerStatusSummary> summaries = createMockSummaries();
        setPrivateField(bookingContainerStatusReport, "summaryList", summaries);

        // Execute
        Method getSummarySheetMethod = BookingContainerStatusReport.class
                .getDeclaredMethod("getSummarySheet");
        getSummarySheetMethod.setAccessible(true);
        ResultSheet summarySheet = (ResultSheet) getSummarySheetMethod.invoke(bookingContainerStatusReport);

        // Verify
        assertNotNull("Summary sheet should not be null", summarySheet);
        assertEquals("Sheet name should match", "Container Events - Summary", summarySheet.getName());
        assertEquals("Rows offset should be 1", 1, summarySheet.getRowsOffSet());
        assertSame("Header class should match", BookingContainerStatusSummary.class, summarySheet.getHeaderClass());
        assertEquals("Results size should match", Integer.valueOf(summaries.size()), Integer.valueOf(summarySheet.getResults().size()));
    }

    @Test
    public void testGetDetailSheet() throws Exception {
        // Setup
        List<BookingContainerStatusDetail> details = createMockDetails();
        setPrivateField(bookingContainerStatusReport, "detailList", details);

        // Execute
        Method getDetailSheetMethod = BookingContainerStatusReport.class
                .getDeclaredMethod("getDetailSheet");
        getDetailSheetMethod.setAccessible(true);
        ResultSheet detailSheet = (ResultSheet) getDetailSheetMethod.invoke(bookingContainerStatusReport);

        // Verify
        assertNotNull("Detail sheet should not be null", detailSheet);
        assertEquals("Sheet name should match", "Container Events - Detail", detailSheet.getName());
        assertEquals("Rows offset should be 1", 1, detailSheet.getRowsOffSet());
        assertSame("Header class should match", BookingContainerStatusDetail.class, detailSheet.getHeaderClass());
        assertEquals("Results size should match", Integer.valueOf(details.size()), Integer.valueOf(detailSheet.getResults().size()));
    }

    @Test
    public void testEmailVariablesDateFormat() {
        // Execute
        Map<String, Object> emailVariables = bookingContainerStatusReport.buildEmailVariables(emailParams);
        String runDate = (String) emailVariables.get(Constants.RUN_DATE);

        // Verify date format matches expected pattern
        SimpleDateFormat expectedFormat = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
        String expectedDate = expectedFormat.format(startDateTime);
        assertEquals("Date format should match expected pattern", expectedDate, runDate);
    }

    // Helper methods
    private List<BookingContainerStatusSummary> createMockSummaries() {
        return Arrays.asList(
                BookingContainerStatusSummary.builder()
                        .carrierBookingNumber("CBN001")
                        .billOfLadingNumber("BL001")
                        .carrierName("Carrier 1")
                        .build(),
                BookingContainerStatusSummary.builder()
                        .carrierBookingNumber("CBN002")
                        .billOfLadingNumber("BL002")
                        .carrierName("Carrier 2")
                        .build()
        );
    }

    private List<BookingContainerStatusDetail> createMockDetails() {
        return Arrays.asList(
                BookingContainerStatusDetail.builder()
                        .carrierBookingNumber("CBN001")
                        .containerNumber("CONT001")
                        .eventDescription("Loaded")
                        .build(),
                BookingContainerStatusDetail.builder()
                        .carrierBookingNumber("CBN001")
                        .containerNumber("CONT002")
                        .eventDescription("Discharged")
                        .build()
        );
    }

    private void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field field = getFieldFromClassHierarchy(target.getClass(), fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field: " + fieldName, e);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String fieldName) {
        try {
            Field field = getFieldFromClassHierarchy(target.getClass(), fieldName);
            field.setAccessible(true);
            return (T) field.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get field: " + fieldName, e);
        }
    }

    private Field getFieldFromClassHierarchy(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> currentClass = clazz;
        while (currentClass != null) {
            try {
                return currentClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                currentClass = currentClass.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field " + fieldName + " not found in class hierarchy");
    }
}