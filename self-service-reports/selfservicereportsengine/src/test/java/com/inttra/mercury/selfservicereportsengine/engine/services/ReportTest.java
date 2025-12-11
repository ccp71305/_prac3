package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.DisplayParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

public class ReportTest {

    @Mock
    private ReportRequestService mockReportRequestService;

    @Mock
    private EmailSender mockEmailSender;

    @Mock
    private BlacklistEmailService mockBlacklistEmailService;

    private TestableReport testableReport;
    private ReportRequest testReportRequest;
    private RequestParameters testRequestParameters;

    // Concrete implementation for testing the abstract Report class
    private static class TestableReport extends Report {

        private boolean validateCalled = false;
        private boolean preExecuteCalled = false;
        private boolean executeCalled = false;
        private boolean postExecuteCalled = false;
        private boolean shouldThrowException = false;
        private RuntimeException exceptionToThrow;

        public TestableReport(ReportRequestService reportRequestService,
                             Integer revisionBatchSize,
                             EmailSender emailSender,
                             BlacklistEmailService blacklistEmailService) {
            super(reportRequestService, revisionBatchSize, emailSender, blacklistEmailService);
        }

        @Override
        protected Report getNewInstance() {
            return new TestableReport(reportRequestService, revisionBatchSize, emailSender, blacklistEmailService);
        }

        @Override
        protected void validateReportDependencies() {
            validateCalled = true;
            if (shouldThrowException && exceptionToThrow != null) {
                throw exceptionToThrow;
            }
        }

        @Override
        protected void preExecute() {
            preExecuteCalled = true;
            if (shouldThrowException && exceptionToThrow != null) {
                throw exceptionToThrow;
            }
        }

        @Override
        protected void execute() {
            executeCalled = true;
            if (shouldThrowException && exceptionToThrow != null) {
                throw exceptionToThrow;
            }
        }

        @Override
        protected void postExecute() {
            postExecuteCalled = true;
            if (shouldThrowException && exceptionToThrow != null) {
                throw exceptionToThrow;
            }
        }

        @Override
        public EmailType getEmailType() {
            return EmailType.GEN;
        }

        @Override
        public Map<String, Object> buildEmailVariables(EmailParams emailParams) {
            Map<String, Object> variables = new HashMap<>();
            variables.put("creatorName", emailParams.getCreatorName());
            variables.put("userId", emailParams.getUserId());
            return variables;
        }

        @Override
        public void close() throws Exception {
            // Test implementation - nothing to close
        }

        // Test helper methods
        public void setShouldThrowException(RuntimeException exception) {
            this.shouldThrowException = true;
            this.exceptionToThrow = exception;
        }

        public boolean isValidateCalled() { return validateCalled; }
        public boolean isPreExecuteCalled() { return preExecuteCalled; }
        public boolean isExecuteCalled() { return executeCalled; }
        public boolean isPostExecuteCalled() { return postExecuteCalled; }
    }

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        testableReport = new TestableReport(mockReportRequestService, 25, mockEmailSender, mockBlacklistEmailService);
        
        // Setup test data
        testReportRequest = ReportRequest.builder()
            .requestId(12345L)
            .reportName("Test Report")
            .reportShortName("TEST_RPT")
            .emailAddress("test@example.com")
            .userId("testuser")
            .requestedByCompanyName("Test Company")
            .build();

        List<RequestParameter> parameters = Arrays.asList(
            RequestParameter.builder().name("param1").value("value1").displayValue("Display Value 1").build(),
            RequestParameter.builder().name("param2").value("value2").displayValue("Display Value 2").build()
        );

        testRequestParameters = RequestParameters.builder()
            .requestId(12345L)
            .reportName("Test Report")
            .reportShortName("TEST_RPT")
            .requestParameterList(parameters)
            .build();
    }

    @Test
    public void testConstructorWithValidParameters() {
        // Test constructor with all valid parameters
        TestableReport report = new TestableReport(mockReportRequestService, 50, mockEmailSender, mockBlacklistEmailService);
        assertNotNull(report);
        assertEquals(50, report.revisionBatchSize);
    }

    @Test
    public void testConstructorWithNullRevisionBatchSize() {
        // Test constructor with null revision batch size (should default to 25)
        TestableReport report = new TestableReport(mockReportRequestService, null, mockEmailSender, mockBlacklistEmailService);
        assertNotNull(report);
        assertEquals(25, report.revisionBatchSize);
    }

    @Test
    public void testConstructorWithZeroRevisionBatchSize() {
        // Test constructor with zero revision batch size (should default to 25)
        TestableReport report = new TestableReport(mockReportRequestService, 0, mockEmailSender, mockBlacklistEmailService);
        assertNotNull(report);
        assertEquals(25, report.revisionBatchSize);
    }

    @Test
    public void testConstructorWithNegativeRevisionBatchSize() {
        // Test constructor with negative revision batch size (should default to 25)
        TestableReport report = new TestableReport(mockReportRequestService, -10, mockEmailSender, mockBlacklistEmailService);
        assertNotNull(report);
        assertEquals(25, report.revisionBatchSize);
    }

    @Test
    public void testGetNewInstance() {
        // Test getNewInstance method
        Report newInstance = testableReport.getNewInstance();
        
        assertNotNull(newInstance);
        assertTrue(newInstance instanceof TestableReport);
        assertNotEquals(testableReport, newInstance);
    }

    @Test
    public void testCreateReportSuccessfulExecution() {
        // Test successful report creation and execution
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        
        // Mock report output
        ReportOutput reportOutput = new ReportOutput();
        ReportFile reportFile = ReportFile.builder()
                .name("test-report")
                .fileExtension("XLSX")
                .build();
        reportFile.setData("test content".getBytes());
        reportOutput.addReportFile(reportFile);
        testableReport.setReportOutput(reportOutput);

        // Mock blacklist service
        Set<String> validEmails = new HashSet<>(Arrays.asList("test@example.com"));
        when(mockBlacklistEmailService.validate(anyList())).thenReturn(validEmails);

        testableReport.createReport(testReportRequest);

        // Verify all phases were called
        assertTrue(testableReport.isValidateCalled());
        assertTrue(testableReport.isPreExecuteCalled());
        assertTrue(testableReport.isExecuteCalled());
        assertTrue(testableReport.isPostExecuteCalled());

        // Verify service interactions
        verify(mockReportRequestService, times(1)).getRequestParameters(12345L);
        verify(mockReportRequestService, times(1)).updateStatusToBeginProcessing(12345L);
        verify(mockReportRequestService, times(1)).persistReportResults(eq(12345L), eq("XLSX"), any(byte[].class));
        verify(mockReportRequestService, times(1)).updateStatusToEndProcessing(12345L);
        // Note: sendReportGeneratedNotification is not called in the current implementation

        // Verify email sending
        verify(mockBlacklistEmailService, times(1)).validate(anyList());
        verify(mockEmailSender, times(1)).sendEmail(any(Map.class), anyString(), anyList());

        // Verify report properties
        assertEquals(12345L, testableReport.getRequestId());
        assertEquals(testReportRequest, testableReport.getReportRequest());
        assertNotNull(testableReport.getStartDateTime());
        assertNotNull(testableReport.getEndDateTime());
        assertNotNull(testableReport.getDisplayParameterList());
        assertFalse(testableReport.getDisplayParameterList().isEmpty());
    }

    @Test
    public void testCreateReportWithScheduledTemplate() {
        // Test report creation with scheduled template (email override scenario)
        testReportRequest.setCreatedFromTemplate(98765L);
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        when(mockReportRequestService.getEmailOverrides(98765L)).thenReturn("admin@company.com,manager@company.com");

        // Mock report output
        ReportOutput reportOutput = new ReportOutput();
        ReportFile reportFile = ReportFile.builder()
                .name("test_report")
                .fileExtension("pdf")
                .data("test pdf content".getBytes())
                .build();
        reportOutput.addReportFile(reportFile);
        testableReport.setReportOutput(reportOutput);

        // Mock blacklist service
        Set<String> validEmails = new HashSet<>(Arrays.asList("admin@company.com", "manager@company.com"));
        when(mockBlacklistEmailService.validate(anyList())).thenReturn(validEmails);

        testableReport.createReport(testReportRequest);

        verify(mockReportRequestService, times(1)).getEmailOverrides(98765L);
        verify(mockBlacklistEmailService, times(1)).validate(anyList());
        verify(mockEmailSender, times(1)).sendEmail(any(Map.class), anyString(), anyList());
    }

    @Test
    public void testCreateReportWithBlacklistedEmails() {
        // Test report creation when all emails are blacklisted
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        
        // Mock report output
        ReportOutput reportOutput = new ReportOutput();
        ReportFile reportFile = ReportFile.builder()
                .name("test_report")
                .fileExtension("csv")
                .data("test csv content".getBytes())
                .build();
        reportOutput.addReportFile(reportFile);
        testableReport.setReportOutput(reportOutput);

        // Mock blacklist service - all emails invalid
        Set<String> validEmails = new HashSet<>(); // Empty set - all emails blacklisted
        when(mockBlacklistEmailService.validate(anyList())).thenReturn(validEmails);

        testableReport.createReport(testReportRequest);

        verify(mockBlacklistEmailService, times(1)).validate(anyList());
        verify(mockEmailSender, never()).sendEmail(any(), anyString(), anyList());
    }

    @Test
    public void testCreateReportWithExceptionInValidation() {
        // Test report creation with exception during validation
        RuntimeException testException = new RuntimeException("Validation failed");
        testableReport.setShouldThrowException(testException);

        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);

        testableReport.createReport(testReportRequest);

        // Verify error handling
        verify(mockReportRequestService, times(1)).updateStatusToErrored(12345L);
        verify(mockReportRequestService, times(1)).logDBError(eq(12345L), anyString());
        verify(mockReportRequestService, never()).updateStatusToEndProcessing(anyLong());
        
        // Verify only validation was called
        assertTrue(testableReport.isValidateCalled());
        assertFalse(testableReport.isPreExecuteCalled());
        assertFalse(testableReport.isExecuteCalled());
        assertFalse(testableReport.isPostExecuteCalled());
    }

    @Test
    public void testCreateReportWithExceptionInPreExecute() {
        // Test report creation with exception during preExecute
        RuntimeException testException = new RuntimeException("PreExecute failed");
        
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);

        // Create a custom testable report that throws exception only in preExecute
        TestableReport customReport = new TestableReport(mockReportRequestService, 25, mockEmailSender, mockBlacklistEmailService) {
            @Override
            protected void preExecute() {
                super.preExecute();
                throw testException;
            }
        };

        customReport.createReport(testReportRequest);

        verify(mockReportRequestService, times(1)).updateStatusToErrored(12345L);
        verify(mockReportRequestService, times(1)).logDBError(eq(12345L), anyString());
    }

    @Test
    public void testCreateReportWithLongErrorMessage() {
        // Test report creation with very long error message (should be truncated)
        StringBuilder longMessage = new StringBuilder();
        for (int i = 0; i < 4000; i++) {
            longMessage.append("A");
        }
        RuntimeException testException = new RuntimeException(longMessage.toString());
        testableReport.setShouldThrowException(testException);

        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);

        testableReport.createReport(testReportRequest);

        verify(mockReportRequestService, times(1)).logDBError(eq(12345L), argThat(message -> 
            message.length() == 3000)); // Should be truncated to ERROR_TEXT_MAX_LENGTH
    }

    @Test
    public void testCreateReportWithNullReportOutput() {
        // Test report creation with null report output (should throw IllegalStateException)
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        
        // Don't set report output - it will be null by default
        testableReport.setReportOutput(null);

        testableReport.createReport(testReportRequest);

        verify(mockReportRequestService, times(1)).updateStatusToErrored(12345L);
        verify(mockReportRequestService, times(1)).logDBError(eq(12345L), anyString());
    }

    @Test
    public void testCreateReportWithEmptyReportFileList() {
        // Test report creation with empty report file list
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        
        ReportOutput reportOutput = new ReportOutput();
        // Note: Empty ReportOutput for testing edge case
        testableReport.setReportOutput(reportOutput);

        testableReport.createReport(testReportRequest);

        verify(mockReportRequestService, times(1)).updateStatusToErrored(12345L);
        verify(mockReportRequestService, times(1)).logDBError(eq(12345L), anyString());
    }

    @Test
    public void testGetParameterSheet() {
        // Test getParameterSheet method
        // Note: displayParameterList is private, testing through getParameterSheet behavior
        // First need to initialize displayParameterList via createReport
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        
        ReportOutput reportOutput = new ReportOutput();
        ReportFile reportFile = ReportFile.builder()
                .name("test_report")
                .fileExtension("xlsx")
                .data("test content".getBytes())
                .build();
        reportOutput.addReportFile(reportFile);
        testableReport.setReportOutput(reportOutput);

        testableReport.createReport(testReportRequest);
        
        ResultSheet parameterSheet = testableReport.getParameterSheet();

        assertNotNull(parameterSheet);
        assertEquals("Parameters", parameterSheet.getName());
        assertEquals(1, parameterSheet.getRowsOffSet());
        assertNotNull(parameterSheet.getResults());
        assertEquals(DisplayParameter.class, parameterSheet.getHeaderClass());
    }

    @Test
    public void testFindParamWithExistingKey() {
        // Test findParam with existing parameter key
        testableReport.requestParameters = testRequestParameters;

        RequestParameter result = testableReport.findParam("param1");

        assertNotNull(result);
        assertEquals("param1", result.getName());
        assertEquals("value1", result.getValue());
        assertEquals("Display Value 1", result.getDisplayValue());
    }

    @Test
    public void testFindParamWithNonExistingKey() {
        // Test findParam with non-existing parameter key
        testableReport.requestParameters = testRequestParameters;

        RequestParameter result = testableReport.findParam("nonexistent");

        assertNotNull(result);
        assertEquals("", result.getValue());
        assertEquals("", result.getDisplayValue());
    }

    @Test
    public void testCreateReportWithNoEmailAddress() {
        // Test report creation when no email address is available
        testReportRequest.setEmailAddress(null);
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        
        ReportOutput reportOutput = new ReportOutput();
        ReportFile reportFile = ReportFile.builder()
                .name("test_report")
                .fileExtension("xlsx")
                .data("test content".getBytes())
                .build();
        reportOutput.addReportFile(reportFile);
        testableReport.setReportOutput(reportOutput);

        // Mock blacklist service to return empty set (no valid emails)
        Set<String> validEmails = new HashSet<>();
        when(mockBlacklistEmailService.validate(anyList())).thenReturn(validEmails);

        testableReport.createReport(testReportRequest);

        // Validate is called with list containing null, but returns empty set
        verify(mockBlacklistEmailService, times(1)).validate(anyList());
        // Email should not be sent when no valid emails available
        verify(mockEmailSender, never()).sendEmail(any(), anyString(), anyList());
    }

    @Test
    public void testCreateReportWithEmptyEmailOverride() {
        // Test report creation with scheduled template but empty email override
        testReportRequest.setCreatedFromTemplate(98765L);
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        when(mockReportRequestService.getEmailOverrides(98765L)).thenReturn(""); // Empty override

        ReportOutput reportOutput = new ReportOutput();
        ReportFile reportFile = ReportFile.builder()
                .name("test_report")
                .fileExtension("xlsx")
                .data("test content".getBytes())
                .build();
        reportOutput.addReportFile(reportFile);
        testableReport.setReportOutput(reportOutput);

        // Mock blacklist service for default email
        Set<String> validEmails = new HashSet<>(Arrays.asList("test@example.com"));
        when(mockBlacklistEmailService.validate(anyList())).thenReturn(validEmails);

        testableReport.createReport(testReportRequest);

        verify(mockReportRequestService, times(1)).getEmailOverrides(98765L);
        verify(mockBlacklistEmailService, times(1)).validate(anyList());
        verify(mockEmailSender, times(1)).sendEmail(any(Map.class), anyString(), anyList());
    }

    @Test
    public void testBuildEmailVariables() {
        // Test buildEmailVariables method
        EmailParams emailParams = EmailParams.builder()
            .creatorName("Test Creator")
            .userId("testuser")
            .emailAddress(new HashSet<>(Arrays.asList("test@example.com")))
            .build();

        Map<String, Object> variables = testableReport.buildEmailVariables(emailParams);

        assertNotNull(variables);
        assertEquals("Test Creator", variables.get("creatorName"));
        assertEquals("testuser", variables.get("userId"));
    }

    @Test
    public void testGetEmailType() {
        // Test getEmailType method
        EmailType emailType = testableReport.getEmailType();
        
        assertNotNull(emailType);
        assertEquals(EmailType.GEN, emailType);
    }

    @Test
    public void testCloseMethod() throws Exception {
        // Test close method
        testableReport.close();
        // Should not throw any exception
    }

    @Test
    public void testGettersAndSetters() {
        // Test various getters and setters
        ReportOutput reportOutput = new ReportOutput();
        ReportFile reportFile = ReportFile.builder()
                .name("test_report")
                .fileExtension("test")
                .data("test content".getBytes())
                .build();
        reportOutput.addReportFile(reportFile);
        testableReport.setReportOutput(reportOutput);

        assertEquals(reportOutput, testableReport.getReportOutput());
    }

    @Test
    public void testDisplayParameterListInitialization() {
        // Test that display parameter list is properly initialized during createReport
        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        
        ReportOutput reportOutput = new ReportOutput();
        ReportFile reportFile = ReportFile.builder()
                .name("test_report")
                .fileExtension("xlsx")
                .data("test content".getBytes())
                .build();
        reportOutput.addReportFile(reportFile);
        testableReport.setReportOutput(reportOutput);

        testableReport.createReport(testReportRequest);

        List<DisplayParameter> displayParams = testableReport.getDisplayParameterList();
        assertNotNull(displayParams);
        assertFalse(displayParams.isEmpty());
        
        // Check for required display parameters
        boolean hasReportId = displayParams.stream().anyMatch(p -> "ReportID".equals(p.getName()));
        boolean hasStartTime = displayParams.stream().anyMatch(p -> "Report Start time".equals(p.getName()));
        
        assertTrue(hasReportId);
        assertTrue(hasStartTime);
    }

    @Test
    public void testCreateReportWithExceptionInLogDBError() {
        // Test report creation when logDBError itself throws exception
        RuntimeException testException = new RuntimeException("Validation failed");
        testableReport.setShouldThrowException(testException);

        when(mockReportRequestService.getRequestParameters(12345L)).thenReturn(testRequestParameters);
        doThrow(new RuntimeException("DB Error logging failed")).when(mockReportRequestService).logDBError(anyLong(), anyString());

        testableReport.createReport(testReportRequest);

        verify(mockReportRequestService, times(1)).updateStatusToErrored(12345L);
        verify(mockReportRequestService, times(1)).logDBError(eq(12345L), anyString());
    }

}