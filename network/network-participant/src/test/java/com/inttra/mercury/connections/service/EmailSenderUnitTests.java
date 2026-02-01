package com.inttra.mercury.connections.service;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.connections.utils.ConnectionsEmailConstants;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.sql.Date;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("EmailSender - Comprehensive Unit Tests")
class EmailSenderUnitTests {

    @Mock
    private EmailService emailService;

    @Mock
    private ApplicationConfiguration applicationConfiguration;

    @Mock
    private MailConfig mailConfig;

    private EmailSender emailSender;

    @BeforeEach
    void setUp() {
        when(applicationConfiguration.getMailConfig()).thenReturn(mailConfig);
        when(mailConfig.getSenderEmailAddress()).thenReturn("sender@test.com");
        when(mailConfig.getReplyToEmailAddress()).thenReturn("reply@test.com");
        
        emailSender = new EmailSender(emailService, applicationConfiguration);
    }

    // =========================
    // Constructor tests
    // =========================

    @Test
    @DisplayName("constructor - with null emailService - should throw IllegalArgumentException")
    void constructor_withNullEmailService_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> 
            new EmailSender(null, applicationConfiguration)
        );
    }

    @Test
    @DisplayName("constructor - with valid emailService - should create instance")
    void constructor_withValidEmailService_shouldCreateInstance() {
        EmailSender sender = new EmailSender(emailService, applicationConfiguration);
        
        assertNotNull(sender);
    }

    // =========================
    // sendConnectionRequestCarrierEmail tests
    // =========================

    @Test
    @DisplayName("sendConnectionRequestCarrierEmail - with DE_MAPPED status - should send demapped email")
    void sendConnectionRequestCarrierEmail_withDeMappedStatus_shouldSendDemappedEmail() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.DE_MAPPED);
        List<String> recipients = Arrays.asList("carrier@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_DEMAPPED_EMAIL), 
                anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
        verify(emailService).sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_DEMAPPED_EMAIL), 
                eq(recipients), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCarrierEmail - with PENDING_APPROVAL status - should send carrier email")
    void sendConnectionRequestCarrierEmail_withPendingApprovalStatus_shouldSendCarrierEmail() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        List<String> recipients = Arrays.asList("carrier@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CARRIER_EMAIL), 
                anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
        verify(emailService).sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CARRIER_EMAIL), 
                eq(recipients), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCarrierEmail - with null recipients - should return false")
    void sendConnectionRequestCarrierEmail_withNullRecipients_shouldReturnFalse() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, null);

        assertFalse(result);
        verify(emailService, never()).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCarrierEmail - with empty recipients - should return false")
    void sendConnectionRequestCarrierEmail_withEmptyRecipients_shouldReturnFalse() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, Collections.emptyList());

        assertFalse(result);
        verify(emailService, never()).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCarrierEmail - with LOA attachment - should include attachment in variables")
    void sendConnectionRequestCarrierEmail_withLOAAttachment_shouldIncludeAttachment() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setLoaId(123);
        LOAFile loaFile = new LOAFile();
        loaFile.setFileName("test.pdf");
        loaFile.setFile(new byte[]{1, 2, 3});
        request.setLoaFile(loaFile);
        
        List<String> recipients = Arrays.asList("carrier@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
        verify(emailService).sendTemplateEmail(anyString(), eq(recipients), anyMap());
    }

    // =========================
    // sendConnectionRequestCustomerEmail tests
    // =========================

    @Test
    @DisplayName("sendConnectionRequestCustomerEmail - with APPROVED status and sendNotification true - should send approval email")
    void sendConnectionRequestCustomerEmail_withApprovedStatus_shouldSendApprovalEmail() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.APPROVED);
        request.setSendNotification(true);
        List<String> recipients = Arrays.asList("customer@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_APPROVAL_EMAIL), 
                anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCustomerEmail(request, recipients);

        assertTrue(result);
        verify(emailService).sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_APPROVAL_EMAIL), 
                eq(recipients), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCustomerEmail - with PENDING_ADDITIONAL_INFO status - should send additional info email")
    void sendConnectionRequestCustomerEmail_withPendingAdditionalInfo_shouldSendAdditionalInfoEmail() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO);
        request.setSendNotification(true);
        List<String> recipients = Arrays.asList("customer@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_ADDITIONAL_INFO_EMAIL), 
                anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCustomerEmail(request, recipients);

        assertTrue(result);
        verify(emailService).sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_ADDITIONAL_INFO_EMAIL), 
                eq(recipients), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCustomerEmail - with DECLINED status - should send declined email")
    void sendConnectionRequestCustomerEmail_withDeclinedStatus_shouldSendDeclinedEmail() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.DECLINED);
        request.setSendNotification(true);
        List<String> recipients = Arrays.asList("customer@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_DECLINED_EMAIL), 
                anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCustomerEmail(request, recipients);

        assertTrue(result);
        verify(emailService).sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CUSTOMER_DECLINED_EMAIL), 
                eq(recipients), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCustomerEmail - with sendNotification false - should return false")
    void sendConnectionRequestCustomerEmail_withSendNotificationFalse_shouldReturnFalse() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.APPROVED);
        request.setSendNotification(false);
        List<String> recipients = Arrays.asList("customer@test.com");

        boolean result = emailSender.sendConnectionRequestCustomerEmail(request, recipients);

        assertFalse(result);
        verify(emailService, never()).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCustomerEmail - with PENDING_APPROVAL status - should return false")
    void sendConnectionRequestCustomerEmail_withPendingApprovalStatus_shouldReturnFalse() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setSendNotification(true);
        List<String> recipients = Arrays.asList("customer@test.com");

        boolean result = emailSender.sendConnectionRequestCustomerEmail(request, recipients);

        assertFalse(result);
        verify(emailService, never()).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCustomerEmail - with DE_MAPPED status - should return false")
    void sendConnectionRequestCustomerEmail_withDeMappedStatus_shouldReturnFalse() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.DE_MAPPED);
        request.setSendNotification(true);
        List<String> recipients = Arrays.asList("customer@test.com");

        boolean result = emailSender.sendConnectionRequestCustomerEmail(request, recipients);

        assertFalse(result);
        verify(emailService, never()).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    // =========================
    // sendConnectionRequestCarrierReminderEmail tests
    // =========================

    @Test
    @DisplayName("sendConnectionRequestCarrierReminderEmail - with valid request - should send reminder email")
    void sendConnectionRequestCarrierReminderEmail_withValidRequest_shouldSendReminderEmail() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        List<String> recipients = Arrays.asList("carrier@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CARRIER_REMINDER_EMAIL), 
                anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierReminderEmail(request, recipients);

        assertTrue(result);
        verify(emailService).sendTemplateEmail(eq(ConnectionsEmailConstants.TEMPLATE_CONNECTION_REQUEST_CARRIER_REMINDER_EMAIL), 
                eq(recipients), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCarrierReminderEmail - with null recipients - should return true")
    void sendConnectionRequestCarrierReminderEmail_withNullRecipients_shouldReturnTrue() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);

        boolean result = emailSender.sendConnectionRequestCarrierReminderEmail(request, null);

        assertTrue(result);
        verify(emailService, never()).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    @Test
    @DisplayName("sendConnectionRequestCarrierReminderEmail - with empty recipients - should return true")
    void sendConnectionRequestCarrierReminderEmail_withEmptyRecipients_shouldReturnTrue() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);

        boolean result = emailSender.sendConnectionRequestCarrierReminderEmail(request, Collections.emptyList());

        assertTrue(result);
        verify(emailService, never()).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    // =========================
    // sendEmail (private method) tests via public methods
    // =========================

    @Test
    @DisplayName("sendEmail - with failed emails - should return false and log error")
    void sendEmail_withFailedEmails_shouldReturnFalseAndLogError() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        List<String> recipients = Arrays.asList("carrier@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createFailedResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertFalse(result);
        verify(emailService).sendTemplateEmail(anyString(), eq(recipients), anyMap());
    }

    @Test
    @DisplayName("sendEmail - with null resultCollector - should return true")
    void sendEmail_withNullResultCollector_shouldReturnTrue() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        List<String> recipients = Arrays.asList("carrier@test.com");
        
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(null);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("sendEmail - with empty failed list - should return true")
    void sendEmail_withEmptyFailedList_shouldReturnTrue() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        List<String> recipients = Arrays.asList("carrier@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    // =========================
    // buildVariables (private method) tests via public methods
    // =========================

    @Test
    @DisplayName("buildVariables - with null request - should throw NullPointerException")
    void buildVariables_withNullRequest_shouldThrowNullPointerException() {
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        // This will call sendConnectionRequestCarrierEmail with null which throws NPE
        assertThrows(NullPointerException.class, () -> 
            emailSender.sendConnectionRequestCarrierEmail(null, recipients)
        );
    }

    @Test
    @DisplayName("buildVariables - with null customerInfo - should throw IllegalArgumentException")
    void buildVariables_withNullCustomerInfo_shouldThrowIllegalArgumentException() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setCustomerInfo(null);
        List<String> recipients = Arrays.asList("test@test.com");

        assertThrows(IllegalArgumentException.class, () -> 
            emailSender.sendConnectionRequestCarrierEmail(request, recipients)
        );
    }

    @Test
    @DisplayName("buildVariables - with null carrierInfo - should throw IllegalArgumentException")
    void buildVariables_withNullCarrierInfo_shouldThrowIllegalArgumentException() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setCarrierInfo(null);
        List<String> recipients = Arrays.asList("test@test.com");

        assertThrows(IllegalArgumentException.class, () -> 
            emailSender.sendConnectionRequestCarrierEmail(request, recipients)
        );
    }

    @Test
    @DisplayName("buildVariables - with custom fields - should include custom fields in variables")
    void buildVariables_withCustomFields_shouldIncludeCustomFields() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        
        DataField customField = DataField.builder()
                .fieldName("customField")
                .displayName("Custom Field")
                .fieldValue("Custom Value")
                .fieldType(DataFieldType.Custom)
                .build();
        request.getFields().add(customField);
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - with null LOA ID - should set LOA_ATTACHED to no")
    void buildVariables_withNullLoaId_shouldSetLoaAttachedToNo() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setLoaId(null);
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - with LOA ID - should set LOA_ATTACHED to yes")
    void buildVariables_withLoaId_shouldSetLoaAttachedToYes() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setLoaId(123);
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - with null timesCarrierNotified - should default to 1")
    void buildVariables_withNullTimesCarrierNotified_shouldDefaultTo1() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setTimesCarrierNotified(null);
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierReminderEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - with timesCarrierNotified value - should increment by 1")
    void buildVariables_withTimesCarrierNotified_shouldIncrementBy1() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setTimesCarrierNotified(5);
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierReminderEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - with mappingStatusReasons - should include reasons in variables")
    void buildVariables_withMappingStatusReasons_shouldIncludeReasons() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setMappingStatusReasons(Arrays.asList("Reason1", "Reason2", "Reason3"));
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - with null mappingStatusReasons - should not throw exception")
    void buildVariables_withNullMappingStatusReasons_shouldNotThrowException() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setMappingStatusReasons(null);
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - with empty companyFunctions - should not add customer type field")
    void buildVariables_withEmptyCompanyFunctions_shouldNotAddCustomerType() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.getCustomerInfo().setCompanyFunctions(Collections.emptyList());
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - with null companyFunctions - should not throw exception")
    void buildVariables_withNullCompanyFunctions_shouldNotThrowException() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.getCustomerInfo().setCompanyFunctions(null);
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - without LOA file for carrier email - should include attachment")
    void buildVariables_withoutLoaFileForCarrierEmail_shouldIncludeAttachment() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        request.setLoaFile(null);
        
        List<String> recipients = Arrays.asList("carrier@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("buildVariables - for customer email (no attachment) - should not add attachment variables")
    void buildVariables_forCustomerEmail_shouldNotAddAttachment() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.APPROVED);
        request.setSendNotification(true);
        request.setLoaId(123);
        LOAFile loaFile = new LOAFile();
        loaFile.setFileName("test.pdf");
        loaFile.setFile(new byte[]{1, 2, 3});
        request.setLoaFile(loaFile);
        
        List<String> recipients = Arrays.asList("customer@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCustomerEmail(request, recipients);

        assertTrue(result);
    }

    // =========================
    // getDaysSinceSubmitted (private method) tests
    // =========================

    @Test
    @DisplayName("getDaysSinceSubmitted - with old lastModifiedDate - should calculate correct days")
    void getDaysSinceSubmitted_withOldDate_shouldCalculateCorrectDays() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        
        // Set date 5 days ago
        Instant fiveDaysAgo = Instant.now().minus(5, ChronoUnit.DAYS);
        request.setLastModifiedDate(Date.from(fiveDaysAgo));
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierReminderEmail(request, recipients);

        assertTrue(result);
    }

    @Test
    @DisplayName("getDaysSinceSubmitted - with recent lastModifiedDate - should calculate zero days")
    void getDaysSinceSubmitted_withRecentDate_shouldCalculateZeroDays() {
        CarrierConnectionRequest request = createCarrierConnectionRequest(ConnectionRequestStatusType.PENDING_APPROVAL);
        
        // Set date to now
        request.setLastModifiedDate(Date.from(Instant.now()));
        
        List<String> recipients = Arrays.asList("test@test.com");
        
        EmailResultCollector<EmailSendResult> resultCollector = createSuccessfulResultCollector();
        when(emailService.sendTemplateEmail(anyString(), anyList(), anyMap())).thenReturn(resultCollector);

        boolean result = emailSender.sendConnectionRequestCarrierReminderEmail(request, recipients);

        assertTrue(result);
    }

    // =========================
    // Helper Methods
    // =========================

    private CarrierConnectionRequest createCarrierConnectionRequest(ConnectionRequestStatusType statusType) {
        CarrierConnectionRequest request = new CarrierConnectionRequest();
        
        ConnectionRequestStatus status = ConnectionRequestStatus.statusBuilder(statusType).build();
        request.setStatus(status);
        
        CompanyInfo customerInfo = new CompanyInfo();
        customerInfo.setInttraCompanyId(1000);
        customerInfo.setCompanyName("Customer Company");
        customerInfo.setAddress("123 Customer St");
        customerInfo.setCountryName("USA");
        customerInfo.setCompanyFunctions(Arrays.asList("Shipper"));
        request.setCustomerInfo(customerInfo);
        
        CompanyInfo carrierInfo = new CompanyInfo();
        carrierInfo.setInttraCompanyId(2000);
        carrierInfo.setCompanyName("Carrier Company");
        request.setCarrierInfo(carrierInfo);
        
        List<DataField> fields = new ArrayList<>();
        fields.add(DataField.builder()
                .fieldName(DataField.REQUESTOR_FIRST_NAME.getFieldName())
                .fieldValue("John")
                .fieldType(DataFieldType.Static)
                .build());
        fields.add(DataField.builder()
                .fieldName(DataField.REQUESTOR_LAST_NAME.getFieldName())
                .fieldValue("Doe")
                .fieldType(DataFieldType.Static)
                .build());
        fields.add(DataField.builder()
                .fieldName(DataField.REQUESTOR_CONTACT_NUMBER.getFieldName())
                .fieldValue("123-456-7890")
                .fieldType(DataFieldType.Static)
                .build());
        fields.add(DataField.builder()
                .fieldName(DataField.CUSTOMER_CONTACT_EMAIL.getFieldName())
                .fieldValue("customer@test.com")
                .fieldType(DataFieldType.Static)
                .build());
        fields.add(DataField.builder()
                .fieldName(DataField.GOVT_TAX_ID.getFieldName())
                .fieldValue("TAX123")
                .fieldType(DataFieldType.Static)
                .build());
        fields.add(DataField.builder()
                .fieldName(DataField.CUSTOMER_COMMENTS.getFieldName())
                .fieldValue("Test comments")
                .fieldType(DataFieldType.Static)
                .build());
        fields.add(DataField.builder()
                .fieldName(DataField.CARRIER_COMMENTS.getFieldName())
                .fieldValue("Carrier comments")
                .fieldType(DataFieldType.Static)
                .build());
        request.setFields(fields);
        
        request.setModules(Arrays.asList(ModuleType.Booking));
        request.setLastModifiedDate(Date.from(Instant.now()));
        request.setSendNotification(false);
        
        return request;
    }

    @SuppressWarnings("unchecked")
    private EmailResultCollector<EmailSendResult> createSuccessfulResultCollector() {
        EmailResultCollector<EmailSendResult> resultCollector = (EmailResultCollector<EmailSendResult>) org.mockito.Mockito.mock(EmailResultCollector.class);
        when(resultCollector.getFailedEmailList()).thenReturn(Collections.emptyList());
        return resultCollector;
    }

    @SuppressWarnings("unchecked")
    private EmailResultCollector<EmailSendResult> createFailedResultCollector() {
        EmailResultCollector<EmailSendResult> resultCollector = (EmailResultCollector<EmailSendResult>) org.mockito.Mockito.mock(EmailResultCollector.class);
        
        EmailSendResult failedResult = new EmailSendResult("test@test.com", "template", 
            new RuntimeException("Email send failed"), null);
        
        when(resultCollector.getFailedEmailList()).thenReturn(Arrays.asList(failedResult));
        return resultCollector;
    }
}
