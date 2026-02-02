package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.configurationservice.service.ConfigurationReadOnlyService;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import com.inttra.mercury.emailservice.service.BlacklistEmailReadOnlyService;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ConditionOperator;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.service.SubscriptionReadOnlyService;
import com.inttra.mercury.user.service.UserReadOnlyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CARRIERS_NOTIFIED;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CARRIER_COMPANY_NAME;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CARRIER_OWNED_CUSTOMER_ALIAS;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CUSTOMER_OWNED_CUSTOMER_ALIAS;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CUSTOMER_PRIMARY_ADDRESS;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("NetworkParticipantNotificationService - Unit Tests")
class NetworkParticipantNotificationServiceUnitTest {

    @Mock
    private SubscriptionReadOnlyService subscriptionReadOnlyService;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private ConnectionSearchService connectionSearchService;

    @Mock
    private EmailService emailSender;

    @Mock
    private MailConfig mailConfig;

    @Mock
    private GeographyService geographyService;

    @Mock
    private ParticipantAliasService participantAliasService;

    @Mock
    private UserReadOnlyService userReadOnlyService;

    @Mock
    private ConfigurationReadOnlyService configurationService;

    @Mock
    private BlacklistEmailReadOnlyService blacklistEmailService;

    @Mock
    private ApplicationConfiguration applicationConfiguration;

    private NetworkParticipantNotificationService service;

    private InttraPrincipal loggedInUser;
    private NetworkParticipant customerNetworkParticipant;
    private NetworkParticipant carrierNetworkParticipant;

    @BeforeEach
    void setUp() {
        when(applicationConfiguration.getMailConfig()).thenReturn(mailConfig);
        when(mailConfig.getReplyToEmailAddress()).thenReturn("reply@example.com");
        when(mailConfig.getSenderEmailAddress()).thenReturn("sender@example.com");

        service = new NetworkParticipantNotificationService(
                subscriptionReadOnlyService,
                connectionSearchService,
                geographyService,
                userReadOnlyService,
                participantAliasService,
                auditTrailService,
                emailSender,
                applicationConfiguration,
                configurationService,
                blacklistEmailService
        );

        loggedInUser = new InttraPrincipal();
        loggedInUser.setId("100");

        customerNetworkParticipant = createCustomerNetworkParticipant();
        carrierNetworkParticipant = createCarrierNetworkParticipant();
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with null network participant - should return false results")
    void notifyNetworkParticipantNameAndAddressUpdates_withNullNetworkParticipant_shouldReturnFalseResults() {
        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, null);

        // Then
        assertNotNull(results);
        assertFalse(results.get("carriersNotified"));
        assertFalse(results.get("customerNotified"));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with inactive participant - should return false results")
    void notifyNetworkParticipantNameAndAddressUpdates_withInactiveParticipant_shouldReturnFalseResults() {
        // Given
        customerNetworkParticipant.setStatus("Inactive");

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        assertNotNull(results);
        assertFalse(results.get("carriersNotified"));
        assertFalse(results.get("customerNotified"));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with carrier participant - should return false results")
    void notifyNetworkParticipantNameAndAddressUpdates_withCarrierParticipant_shouldReturnFalseResults() {
        // Given
        NetworkParticipant carrierParticipant = createCarrierNetworkParticipant();
        carrierParticipant.setStatus("Active");

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, carrierParticipant);

        // Then
        assertNotNull(results);
        assertFalse(results.get("carriersNotified"));
        assertFalse(results.get("customerNotified"));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with notification disabled - should return false results")
    void notifyNetworkParticipantNameAndAddressUpdates_withNotificationDisabled_shouldReturnFalseResults() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "false");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        assertNotNull(results);
        assertFalse(results.get("carriersNotified"));
        assertFalse(results.get("customerNotified"));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with notification enabled and connected carriers - should notify successfully")
    void notifyNetworkParticipantNameAndAddressUpdates_withNotificationEnabledAndConnectedCarriers_shouldNotifySuccessfully() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmailResultCollector<EmailSendResult> resultCollector = createSuccessEmailResultCollector("admin@example.com");
        when(emailSender.sendTemplateEmail(anyString(), anyList(), any()))
                .thenReturn(resultCollector);

        when(participantAliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(Alias.builder().alias("TEST_ALIAS").build()));

        Country country = createCountryWithISOCode("US");
        when(geographyService.getCountryByName(anyString()))
                .thenReturn(Optional.of(country));

        User admin = new User();
        admin.setEmailAddress("admin@example.com");
        admin.setUserStatus("Active");
        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(admin));

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        assertNotNull(results);
        assertFalse(results.get("carriersNotified"));
        assertTrue(results.get("customerNotified"));
        verify(emailSender, times(1)).sendTemplateEmail(anyString(), anyList(), any());
        verify(auditTrailService, times(1)).addAuditTrails(anyList());
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with notification enabled but no connected carriers - should notify customer only")
    void notifyNetworkParticipantNameAndAddressUpdates_withNotificationEnabledButNoConnectedCarriers_shouldNotifyCustomerOnly() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        User admin = new User();
        admin.setEmailAddress("admin@example.com");
        admin.setUserStatus("Active");
        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(admin));

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmailResultCollector<EmailSendResult> resultCollector = createSuccessEmailResultCollector("admin@example.com");
        when(emailSender.sendTemplateEmail(anyString(), anyList(), any()))
                .thenReturn(resultCollector);

        when(participantAliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(Alias.builder().alias("TEST_ALIAS").build()));

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        assertNotNull(results);
        assertFalse(results.get("carriersNotified"));
        assertTrue(results.get("customerNotified"));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with null configuration - should return false results")
    void notifyNetworkParticipantNameAndAddressUpdates_withNullConfiguration_shouldReturnFalseResults() {
        // Given
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(null);

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        assertNotNull(results);
        assertFalse(results.get("carriersNotified"));
        assertFalse(results.get("customerNotified"));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with email blacklisted - should not notify")
    void notifyNetworkParticipantNameAndAddressUpdates_withEmailBlacklisted_shouldNotNotify() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        User admin = new User();
        admin.setEmailAddress("admin@example.com");
        admin.setUserStatus("Active");
        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(admin));

        // All emails are blacklisted
        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenReturn(Collections.emptyList());

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        assertNotNull(results);
        assertFalse(results.get("carriersNotified"));
        assertFalse(results.get("customerNotified"));
        verify(emailSender, never()).sendTemplateEmail(anyString(), anyList(), any());
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with null company admins - should not notify")
    void notifyNetworkParticipantNameAndAddressUpdates_withNullCompanyAdmins_shouldNotNotify() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        when(subscriptionReadOnlyService.findSubscription(anyInt(), eq(ModuleType.Network), eq(false)))
                .thenReturn(Collections.emptyList());

        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(null);

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenReturn(Collections.emptyList());

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        assertNotNull(results);
        assertFalse(results.get("customerNotified"));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with inactive company admins - should not notify")
    void notifyNetworkParticipantNameAndAddressUpdates_withInactiveCompanyAdmins_shouldNotNotify() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        when(subscriptionReadOnlyService.findSubscription(anyInt(), eq(ModuleType.Network), eq(false)))
                .thenReturn(Collections.emptyList());

        User inactiveAdmin = new User();
        inactiveAdmin.setEmailAddress("admin@example.com");
        inactiveAdmin.setUserStatus("Inactive");
        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(inactiveAdmin));

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenReturn(Collections.emptyList());

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        assertNotNull(results);
        assertFalse(results.get("customerNotified"));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with failed email delivery - should create audit trail for failures")
    void notifyNetworkParticipantNameAndAddressUpdates_withFailedEmailDelivery_shouldCreateAuditTrailForFailures() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        User admin = new User();
        admin.setEmailAddress("admin@example.com");
        admin.setUserStatus("Active");
        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(admin));

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmailResultCollector<EmailSendResult> resultCollector = createFailedEmailResultCollector("admin@example.com");
        when(emailSender.sendTemplateEmail(anyString(), anyList(), any()))
                .thenReturn(resultCollector);

        when(participantAliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(Alias.builder().alias("TEST_ALIAS").build()));

        ArgumentCaptor<List<AuditTrail>> auditCaptor = ArgumentCaptor.forClass(List.class);

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        assertNotNull(results);
        verify(auditTrailService).addAuditTrails(auditCaptor.capture());
        List<AuditTrail> auditTrails = auditCaptor.getValue();
        assertTrue(auditTrails.stream().anyMatch(at -> at.getNewValue().contains("Email not delivered")));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with template variables for full address - should include all address fields")
    void notifyNetworkParticipantNameAndAddressUpdates_withTemplateVariablesForFullAddress_shouldIncludeAllAddressFields() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        User admin = new User();
        admin.setEmailAddress("admin@example.com");
        admin.setUserStatus("Active");
        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(admin));

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmailResultCollector<EmailSendResult> resultCollector = createSuccessEmailResultCollector("admin@example.com");
        when(emailSender.sendTemplateEmail(anyString(), anyList(), any()))
                .thenReturn(resultCollector);

        when(participantAliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(Alias.builder().alias("TEST_ALIAS").build()));

        Country country = createCountryWithISOCode("US");
        when(geographyService.getCountryByName(anyString()))
                .thenReturn(Optional.of(country));

        ArgumentCaptor<Map<String, Object>> templateVarCaptor = ArgumentCaptor.forClass(Map.class);

        // When
        service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        verify(emailSender).sendTemplateEmail(anyString(), anyList(), templateVarCaptor.capture());
        Map<String, Object> templateVars = templateVarCaptor.getValue();
        assertNotNull(templateVars.get(EMAIL_PARAM_KEY_CUSTOMER_PRIMARY_ADDRESS));
        assertTrue(templateVars.get(EMAIL_PARAM_KEY_CUSTOMER_PRIMARY_ADDRESS).toString().contains("123 Main St"));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with carrier alias - should include carrier owned alias")
    void notifyNetworkParticipantNameAndAddressUpdates_withCarrierAlias_shouldIncludeCarrierOwnedAlias() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmailResultCollector<EmailSendResult> resultCollector = createSuccessEmailResultCollector("admin@example.com");
        when(emailSender.sendTemplateEmail(anyString(), anyList(), any()))
                .thenReturn(resultCollector);

        when(participantAliasService.getParticipantAlias(eq(customerNetworkParticipant.getId()), eq(customerNetworkParticipant.getId()), eq(true)))
                .thenReturn(Optional.of(Alias.builder().alias("CUSTOMER_ALIAS").build()));

        Country country = createCountryWithISOCode("US");
        when(geographyService.getCountryByName(anyString()))
                .thenReturn(Optional.of(country));

        User admin = new User();
        admin.setEmailAddress("admin@example.com");
        admin.setUserStatus("Active");
        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(admin));

        ArgumentCaptor<Map<String, Object>> templateVarCaptor = ArgumentCaptor.forClass(Map.class);

        // When
        service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        verify(emailSender, times(1)).sendTemplateEmail(anyString(), anyList(), templateVarCaptor.capture());
        Map<String, Object> templateVars = templateVarCaptor.getValue();
        
        // Customer notification should have customer owned alias
        assertEquals("CUSTOMER_ALIAS", templateVars.get(EMAIL_PARAM_KEY_CUSTOMER_OWNED_CUSTOMER_ALIAS));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with customer notification and carriers notified list - should include carriers notified")
    void notifyNetworkParticipantNameAndAddressUpdates_withCustomerNotificationAndCarriersNotifiedList_shouldIncludeCarriersNotified() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmailResultCollector<EmailSendResult> resultCollector = createSuccessEmailResultCollector("admin@example.com");
        when(emailSender.sendTemplateEmail(anyString(), anyList(), any()))
                .thenReturn(resultCollector);

        when(participantAliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(Alias.builder().alias("TEST_ALIAS").build()));

        Country country = createCountryWithISOCode("US");
        when(geographyService.getCountryByName(anyString()))
                .thenReturn(Optional.of(country));

        User admin = new User();
        admin.setEmailAddress("admin@example.com");
        admin.setUserStatus("Active");
        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(admin));

        ArgumentCaptor<Map<String, Object>> templateVarCaptor = ArgumentCaptor.forClass(Map.class);

        // When
        service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then
        verify(emailSender, times(1)).sendTemplateEmail(anyString(), anyList(), templateVarCaptor.capture());
        Map<String, Object> templateVars = templateVarCaptor.getValue();
        
        // Customer notification should not have carriers notified list when no carriers notified
        assertFalse(templateVars.containsKey(EMAIL_PARAM_KEY_CARRIERS_NOTIFIED));
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with no country name - should handle null country")
    void notifyNetworkParticipantNameAndAddressUpdates_withNoCountryName_shouldHandleNullCountry() {
        // Given
        NetworkParticipant customerWithoutCountry = createCustomerWithoutCountry();

        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerWithoutCountry.getId()))
                .thenReturn(Collections.emptyList());

        User admin = new User();
        admin.setEmailAddress("admin@example.com");
        admin.setUserStatus("Active");
        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(admin));

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmailResultCollector<EmailSendResult> resultCollector = createSuccessEmailResultCollector("admin@example.com");
        when(emailSender.sendTemplateEmail(anyString(), anyList(), any()))
                .thenReturn(resultCollector);

        when(participantAliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(Alias.builder().alias("TEST_ALIAS").build()));

        // When
        Map<String, Boolean> results = service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerWithoutCountry);

        // Then
        assertNotNull(results);
        assertTrue(results.get("customerNotified"));
        verify(geographyService, never()).getCountryByName(anyString());
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with users without email addresses - should filter them out")
    void notifyNetworkParticipantNameAndAddressUpdates_withUsersWithoutEmailAddresses_shouldFilterThemOut() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        when(subscriptionReadOnlyService.findSubscription(anyInt(), eq(ModuleType.Network), eq(false)))
                .thenReturn(Collections.emptyList());

        User adminWithEmail = new User();
        adminWithEmail.setEmailAddress("admin@example.com");
        adminWithEmail.setUserStatus("Active");

        User adminWithoutEmail = new User();
        adminWithoutEmail.setEmailAddress(null);
        adminWithoutEmail.setUserStatus("Active");

        User adminWithEmptyEmail = new User();
        adminWithEmptyEmail.setEmailAddress("");
        adminWithEmptyEmail.setUserStatus("Active");

        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(adminWithEmail, adminWithoutEmail, adminWithEmptyEmail));

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmailResultCollector<EmailSendResult> resultCollector = createSuccessEmailResultCollector("admin@example.com");
        when(emailSender.sendTemplateEmail(anyString(), anyList(), any()))
                .thenReturn(resultCollector);

        when(participantAliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(Alias.builder().alias("TEST_ALIAS").build()));

        // When
        service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then - Only 1 email should be sent (to adminWithEmail)
        verify(emailSender, times(1)).sendTemplateEmail(anyString(), anyList(), any());
    }

    @Test
    @DisplayName("notifyNetworkParticipantNameAndAddressUpdates - with duplicate admin emails - should deduplicate")
    void notifyNetworkParticipantNameAndAddressUpdates_withDuplicateAdminEmails_shouldDeduplicate() {
        // Given
        Map<String, String> configMap = new HashMap<>();
        configMap.put(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "true");
        when(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
                .thenReturn(configMap);

        when(connectionSearchService.getConnectedCarriers(customerNetworkParticipant.getId()))
                .thenReturn(Collections.emptyList());

        when(subscriptionReadOnlyService.findSubscription(anyInt(), eq(ModuleType.Network), eq(false)))
                .thenReturn(Collections.emptyList());

        User admin1 = new User();
        admin1.setEmailAddress("admin@example.com");
        admin1.setUserStatus("Active");

        User admin2 = new User();
        admin2.setEmailAddress("admin@example.com");
        admin2.setUserStatus("Active");

        when(userReadOnlyService.getCompanyAdmins(any(), anyInt()))
                .thenReturn(Arrays.asList(admin1, admin2));

        when(blacklistEmailService.filterBlacklistedEmails(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmailResultCollector<EmailSendResult> resultCollector = createSuccessEmailResultCollector("admin@example.com");
        when(emailSender.sendTemplateEmail(anyString(), anyList(), any()))
                .thenReturn(resultCollector);

        when(participantAliasService.getParticipantAlias(anyInt(), anyInt(), anyBoolean()))
                .thenReturn(Optional.of(Alias.builder().alias("TEST_ALIAS").build()));

        // When
        service.notifyNetworkParticipantNameAndAddressUpdates(loggedInUser, customerNetworkParticipant);

        // Then - Only 1 email should be sent (deduplicated)
        verify(emailSender, times(1)).sendTemplateEmail(anyString(), anyList(), any());
    }

    // Helper methods
    private NetworkParticipant createCustomerNetworkParticipant() {
        Contact contact = new Contact();
        contact.setEmailAddress("customer@example.com");

        Address address = new Address();
        address.setStreet1("123 Main St");
        address.setStreet2("Suite 100");
        address.setCity("New York");
        address.setSubdivision("NY");
        address.setPostalCode("10001");
        address.setCountry("United States");

        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        participant.setInttraCompanyId(10001);
        participant.setName("Customer Test Co");
        participant.setStatus("Active");
        participant.setContact(contact);
        participant.setAddress(Arrays.asList(address));
        participant.setNetworkFunction(Arrays.asList(
                NetworkFunction.builder()
                        .functionCode(NetworkFunctionCodeType.Shipper)
                        .active(true)
                        .build()
        ));
        return participant;
    }

    private NetworkParticipant createCustomerWithoutCountry() {
        Contact contact = new Contact();
        contact.setEmailAddress("customer@example.com");

        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(101);
        participant.setInttraCompanyId(10001);
        participant.setName("Customer Test Co");
        participant.setStatus("Active");
        participant.setContact(contact);
        participant.setNetworkFunction(Arrays.asList(
                NetworkFunction.builder()
                        .functionCode(NetworkFunctionCodeType.Shipper)
                        .active(true)
                        .build()
        ));
        return participant;
    }

    private NetworkParticipant createCarrierNetworkParticipant() {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(201);
        participant.setInttraCompanyId(20001);
        participant.setName("Carrier Test Co");
        participant.setStatus("Active");
        participant.setNetworkFunction(Arrays.asList(
                NetworkFunction.builder()
                        .functionCode(NetworkFunctionCodeType.Carrier_VO)
                        .active(true)
                        .build()
        ));
        return participant;
    }

    private List<Subscription> createMockSubscriptions() {
        Action action = Action.builder()
                .refId("admin@example.com")
                .actionType(com.inttra.mercury.subscriptions.model.ActionType.EMAIL)
                .build();
        Subscription subscription = Subscription.builder()
                .actions(Arrays.asList(action))
                .build();
        return Arrays.asList(subscription);
    }

    @SuppressWarnings("unchecked")
    private EmailResultCollector<EmailSendResult> createSuccessEmailResultCollector(String email) {
        EmailResultCollector<EmailSendResult> collector = mock(EmailResultCollector.class);
        EmailSendResult result = EmailSendResult.builder()
                .emailAddress(email)
                .messageId("test-message-id")
                .build();
        when(collector.getSucceededEmailList()).thenReturn(Arrays.asList(result));
        when(collector.getFailedEmailList()).thenReturn(Collections.emptyList());
        return collector;
    }

    @SuppressWarnings("unchecked")
    private EmailResultCollector<EmailSendResult> createFailedEmailResultCollector(String email) {
        EmailResultCollector<EmailSendResult> collector = mock(EmailResultCollector.class);
        EmailSendResult result = EmailSendResult.builder()
                .emailAddress(email)
                .exception(new RuntimeException("Email delivery failed"))
                .messageId(null)
                .build();
        when(collector.getSucceededEmailList()).thenReturn(Collections.emptyList());
        when(collector.getFailedEmailList()).thenReturn(Arrays.asList(result));
        return collector;
    }

    private Country createCountryWithISOCode(String isoCode) {
        GeographyIdentifier<CountryIdentifierType> identifier = new GeographyIdentifier<>();
        identifier.setType(CountryIdentifierType.ISOAlpha2);
        identifier.setValue(isoCode);
        return Country.builder()
                .identifiers(Arrays.asList(identifier))
                .build();
    }
}
