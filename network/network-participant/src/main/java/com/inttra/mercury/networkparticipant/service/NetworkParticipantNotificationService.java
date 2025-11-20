package com.inttra.mercury.networkparticipant.service;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.EntityType;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.configurationservice.service.ConfigurationReadOnlyService;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.emailservice.service.BlacklistEmailReadOnlyService;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantNotificationResult;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.TargetType;
import com.inttra.mercury.subscriptions.model.ValueType;
import com.inttra.mercury.subscriptions.service.SubscriptionReadOnlyService;
import com.inttra.mercury.user.service.UserReadOnlyService;
import jakarta.ws.rs.ForbiddenException;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.audittrail.model.AuditTrail.VALUES_MAX_LENGTH;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CARRIERS_NOTIFIED;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CARRIER_COMPANY_NAME;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CARRIER_OWNED_CUSTOMER_ALIAS;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CUSTOMER_COMPANY_NAME;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CUSTOMER_COUNTRY;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CUSTOMER_EMAIL_ADDRESS;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CUSTOMER_EMAIL_ADDRESS_PROVIDED;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CUSTOMER_INTTRA_COMPANY_ID;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CUSTOMER_OWNED_CUSTOMER_ALIAS;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.EMAIL_PARAM_KEY_CUSTOMER_PRIMARY_ADDRESS;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.TEMPLATE_NAME_NETWORK_PARTICIPANT_CARRIER_NOTIFICATION_EMAIL;
import static com.inttra.mercury.networkparticipant.Utils.NetworkParticipantConstants.TEMPLATE_NAME_NETWORK_PARTICIPANT_CUSTOMER_NOTIFICATION_EMAIL;
import static com.inttra.mercury.subscriptions.Utils.ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT;
import static com.inttra.mercury.subscriptions.Utils.ConditionEvaluator.evaluateConditions;

@Slf4j
public class NetworkParticipantNotificationService {
    
    private static final String CARRIER_NOTIFICATION_PATTERN = "Carrier Notifications (%s)";
    private static final int MAX_BATCHED_NOTIFY_LIMIT = 100;
    public static final String REPLY_TO_ADDRESS = "replyToAddress";
    public static final String SOURCE_EMAIL = "sourceEmail";
    
    private SubscriptionReadOnlyService subscriptionReadOnlyService;
    private AuditTrailService auditTrailService;
    private ConnectionSearchService connectionSearchService;
    private EmailService emailSender;
    private MailConfig mailConfig;
    private GeographyService geographyService;
    private ParticipantAliasService participantAliasService;
    private UserReadOnlyService userReadOnlyService;
    private ConfigurationReadOnlyService configurationService;

    private BlacklistEmailReadOnlyService blacklistEmailService;

    @Inject
    public NetworkParticipantNotificationService(SubscriptionReadOnlyService subscriptionReadOnlyService,
                                                 ConnectionSearchService connectionSearchService,
                                                 GeographyService geographyService,
                                                 UserReadOnlyService userReadOnlyService,
                                                 ParticipantAliasService participantAliasService,
                                                 AuditTrailService auditTrailService,
                                                 EmailService templateEmailSender,
                                                 ApplicationConfiguration applicationConfiguration,
                                                 ConfigurationReadOnlyService configurationService,
                                                 BlacklistEmailReadOnlyService blacklistEmailService) {
        this.subscriptionReadOnlyService = subscriptionReadOnlyService;
        this.auditTrailService = auditTrailService;
        this.connectionSearchService = connectionSearchService;
        this.geographyService = geographyService;
        this.userReadOnlyService = userReadOnlyService;
        this.participantAliasService = participantAliasService;
        this.emailSender = templateEmailSender;
        this.mailConfig = applicationConfiguration.getMailConfig();
        this.configurationService = configurationService;
        this.blacklistEmailService = blacklistEmailService;
    }

    public Map<String, Boolean> notifyNetworkParticipantNameAndAddressUpdates(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant) {
        Map<String, Boolean> results = new HashMap<>();
        // default values
        results.put("carriersNotified", false);
        results.put("customerNotified", false);
        try {
            Objects.requireNonNull(networkParticipant);

            if(!"Active".equalsIgnoreCase(networkParticipant.getStatus())) {
                throw new ForbiddenException("Notification is not allowed for Inactive company");
            }

            // No notifications are sent when carrier is updated.
            if(networkParticipant.hasCarrierFunctions()) {
                throw new ForbiddenException("Carrier notifications not allowed");
            }

            // temp implementation
            boolean notificationEnabled = "true".equalsIgnoreCase(Optional.ofNullable(configurationService.getNamedConfiguration(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED))
            .orElse(Map.of(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "false")).getOrDefault(NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED, "false"));

            if(notificationEnabled) {
                List<NetworkParticipant> listOfCarrierNotified = notifyConnectedCarriers(loggedInUser, networkParticipant);
                results.put("carriersNotified", listOfCarrierNotified != null && !listOfCarrierNotified.isEmpty());
                boolean atleastOneRecipientNotified = notifyCompany(loggedInUser, networkParticipant, listOfCarrierNotified);
                results.put("customerNotified", atleastOneRecipientNotified);
            }
        }
        catch (Exception ex) {
            log.error("Exception in NetworkParticipantNotificationService", ex);
        }
        return results;
    }

    private List<NetworkParticipant> notifyConnectedCarriers(InttraPrincipal loggedInUser,NetworkParticipant networkParticipant) {
        List<NetworkParticipant> connectedCarriers =  connectionSearchService.getConnectedCarriers(networkParticipant.getId());
        List<NetworkParticipant> listOfCarrierNotified = new ArrayList<>();
        for (NetworkParticipant connectedCarrier : connectedCarriers) {
            List<String> recipientEmailAddresses = getEmailNotificationSubscriptions(connectedCarrier.getInttraCompanyId(), networkParticipant);
            recipientEmailAddresses = filterBlacklistedEmails(recipientEmailAddresses);
            if(recipientEmailAddresses != null && !recipientEmailAddresses.isEmpty()) {

                Map<String, Object> templateVar = getTemplateVariables(loggedInUser, networkParticipant, connectedCarrier, null);
                for(List<String> batchedRecipientEmailAddresses : Lists.partition(recipientEmailAddresses, MAX_BATCHED_NOTIFY_LIMIT)) {
                    NetworkParticipantNotificationResult networkParticipantNotificationResult = sendEmail(TEMPLATE_NAME_NETWORK_PARTICIPANT_CARRIER_NOTIFICATION_EMAIL,
                                                                    batchedRecipientEmailAddresses, templateVar);
                    auditTrailService.addAuditTrails(buildAuditTrails(loggedInUser, networkParticipant, networkParticipantNotificationResult,
                            String.format(CARRIER_NOTIFICATION_PATTERN, String.valueOf(connectedCarrier.getInttraCompanyId()))));
                }

                listOfCarrierNotified.add(connectedCarrier);
            }
        }
        return listOfCarrierNotified;
    }

    private List<String> filterBlacklistedEmails(List<String> recipientEmailAddresses) {
        if(recipientEmailAddresses != null && !recipientEmailAddresses.isEmpty()) {
            return blacklistEmailService.filterBlacklistedEmails(recipientEmailAddresses);
        }
        return Collections.emptyList();
    }

    private boolean notifyCompany(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant, List<NetworkParticipant> carriersNotified) {
        boolean atleastOneRecipientNotified = false;
        List<String> recipientEmailAddresses = getEmailNotificationSubscriptions(networkParticipant.getInttraCompanyId(), networkParticipant);
        if(recipientEmailAddresses == null || recipientEmailAddresses.isEmpty()) {
            recipientEmailAddresses = getCompanyAdminsEmailAddresses(loggedInUser, networkParticipant);
        }
        recipientEmailAddresses = filterBlacklistedEmails(recipientEmailAddresses);
        if(recipientEmailAddresses != null && !recipientEmailAddresses.isEmpty()) {
            Map<String, Object> templateVar = getTemplateVariables(loggedInUser, networkParticipant, null, carriersNotified);
            for(List<String> batchedRecipientEmailAddresses : Lists.partition(recipientEmailAddresses, MAX_BATCHED_NOTIFY_LIMIT)) {
                NetworkParticipantNotificationResult networkParticipantNotificationResult = sendEmail(TEMPLATE_NAME_NETWORK_PARTICIPANT_CUSTOMER_NOTIFICATION_EMAIL,
                                                                batchedRecipientEmailAddresses, templateVar);
                auditTrailService.addAuditTrails(buildAuditTrails(loggedInUser, networkParticipant, networkParticipantNotificationResult, "Customer Notifications"));
            }
            atleastOneRecipientNotified = true;
        }
        return atleastOneRecipientNotified;
    }

    private List<String> getCompanyAdminsEmailAddresses(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant) {
        List<User> companyAdmins = userReadOnlyService.getCompanyAdmins(loggedInUser, networkParticipant.getId());
        if(companyAdmins != null) {
            return companyAdmins.stream().filter(Objects::nonNull)
                    .filter(user -> "Active".equalsIgnoreCase(user.getUserStatus()))
                    .map(User::getEmailAddress)
                    .filter(email -> !Strings.isNullOrEmpty(email))
                    .distinct()
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<AuditTrail> buildAuditTrails(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant, NetworkParticipantNotificationResult networkParticipantNotificationResult, String attributeName) {
        List<AuditTrail> auditTrailList = new ArrayList<>();
        if(!networkParticipantNotificationResult.getRecipientsWithSuccessFullDeliveries().isEmpty()) {
            String emailAddresses = networkParticipantNotificationResult.getRecipientsWithSuccessFullDeliveries().stream().filter(Objects::nonNull).collect(Collectors.joining(", "));
            emailAddresses = emailAddresses.length() > VALUES_MAX_LENGTH ? emailAddresses.substring(0, VALUES_MAX_LENGTH - 1) : emailAddresses;

            NetworkParticipantNotificationResult successResult = NetworkParticipantNotificationResult.builder()
                    .recipientsWithSuccessFullDeliveries(networkParticipantNotificationResult.getRecipientsWithSuccessFullDeliveries())
                    .emailContent(networkParticipantNotificationResult.getEmailContent())
                    .build();

            auditTrailList.add(AuditTrail.builder()
                    .type(NetworkParticipant.class)
                    .displayName(EntityType.NetworkParticipant.getTypeCode())
                    .entityId(String.valueOf(networkParticipant.getId()))
                    .attributeName(attributeName)
                    .newValue("Email delivered to : " + emailAddresses)
                    .additionalInfo(Map.of("SucceededEmailedDeliveries", successResult))
                    .previousEntity(networkParticipant)
                    .createdById(loggedInUser.getId())
                    .createdByName(loggedInUser.getName())
                    .build());
        }

        if(!networkParticipantNotificationResult.getRecipientsWithFailedDeliveries().isEmpty()) {
            String emailAddresses = networkParticipantNotificationResult.getRecipientsWithFailedDeliveries().stream().filter(Objects::nonNull).collect(Collectors.joining(", "));
            emailAddresses = emailAddresses.length() > VALUES_MAX_LENGTH ? emailAddresses.substring(0, VALUES_MAX_LENGTH - 1) : emailAddresses;

            NetworkParticipantNotificationResult failedResult = NetworkParticipantNotificationResult.builder()
                    .recipientsWithFailedDeliveries(networkParticipantNotificationResult.getRecipientsWithFailedDeliveries())
                    .exceptions(networkParticipantNotificationResult.getExceptions())
                    .emailContent(networkParticipantNotificationResult.getEmailContent())
                    .build();

            auditTrailList.add(AuditTrail.builder()
                    .type(NetworkParticipant.class)
                    .displayName(EntityType.NetworkParticipant.getTypeCode())
                    .entityId(String.valueOf(networkParticipant.getId()))
                    .attributeName(attributeName)
                    .newValue("Email not delivered to : " + emailAddresses)
                    .additionalInfo(Map.of("FailedEmailedDeliveries", failedResult))
                    .previousEntity(networkParticipant)
                    .createdById(loggedInUser.getId())
                    .createdByName(loggedInUser.getName())
                    .build());
        }
        return auditTrailList;
    }

    private NetworkParticipantNotificationResult sendEmail(String templateName, List<String> recipientEmailAddresses, Map<String, Object> templateVariables) {
        NetworkParticipantNotificationResult networkParticipantNotificationResult = NetworkParticipantNotificationResult.builder()
                .emailContentLoaded(false).build();
        for(String recipient: recipientEmailAddresses) {
            EmailResultCollector<EmailSendResult> resultCollector = emailSender.sendTemplateEmail(templateName,
                    Collections.singletonList(recipient), templateVariables);
            networkParticipantNotificationResult.addEmailSendResult(resultCollector);
        }
        return networkParticipantNotificationResult;
    }

    private List<String> getEmailNotificationSubscriptions(Integer inttraCompanyId, NetworkParticipant customerNetworkParticipant) {
        List<Subscription> subscriptionList = subscriptionReadOnlyService.findSubscription(inttraCompanyId, ModuleType.Network, false);
        if(subscriptionList == null) {
            subscriptionList = Collections.emptyList();
        }

        Map<String, Object> sourceValues = new HashMap<>();
        sourceValues.put(String.format(SOURCE_VALUES_KEY_FORMAT, TargetType.COMPANY_LOCATION.name(), ValueType.COUNTRY_CODE.name()), getNetworkParticipantCountry(customerNetworkParticipant));
        sourceValues.put(String.format(SOURCE_VALUES_KEY_FORMAT, TargetType.CONTEXT_CODE.name(), ValueType.CONTEXT_CODE.name()), ContextCode.companyInfoChangeNotification.name());

        return subscriptionList.stream()
                .filter(Objects::nonNull)
                .filter(subscription -> evaluateConditions(subscription.getConditions(), subscription.getConditionOperator(), sourceValues))
                 .map(Subscription::getEmailActions)
                 .flatMap(List::stream)
                 .filter(Objects::nonNull)
                 .map(Action::getRefId)
                 .distinct()
                .collect(Collectors.toList());

    }

    private String getNetworkParticipantCountry(NetworkParticipant networkParticipant) {
        if(networkParticipant != null && !Strings.isNullOrEmpty(networkParticipant.getCustomerPrimaryCountry())) {
            return geographyService.getCountryByName(networkParticipant.getCustomerPrimaryCountry()).map(Country::getISOAlpha2Code).orElse(null);
        }
        return null;
    }

    private Map<String, Object> getTemplateVariables(InttraPrincipal loggedInUser,
                                                               NetworkParticipant customerNetworkParticipant,
                                                               NetworkParticipant carrierNetworkParticipant,
                                                     List<NetworkParticipant> carriersNotified) {
        Objects.requireNonNull(customerNetworkParticipant);

        String customerEmailAddress = Optional.ofNullable(customerNetworkParticipant.getContact()).map(Contact::getEmailAddress).orElse("");
        boolean customerEmailAddressAvailable = true; // send for all
        Address primaryAddress =  customerNetworkParticipant.getPrimaryAddress();
        String addressStr = primaryAddress == null ? "" : Arrays.asList(primaryAddress.getStreet1(),
                                                                        primaryAddress.getStreet2(),
                                                                        primaryAddress.getStreet3(),
                                                                        primaryAddress.getPostalCode(),
                                                                        primaryAddress.getCity(),
                                                                        primaryAddress.getSubdivision())
                .stream().filter(str  ->  !Strings.isNullOrEmpty(str)).collect(Collectors.joining(", "));

        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put(EMAIL_PARAM_KEY_CUSTOMER_COMPANY_NAME, customerNetworkParticipant.getName());
        templateVariables.put(EMAIL_PARAM_KEY_CUSTOMER_INTTRA_COMPANY_ID, customerNetworkParticipant.getInttraCompanyId());
        templateVariables.put(EMAIL_PARAM_KEY_CUSTOMER_COUNTRY, customerNetworkParticipant.getCustomerPrimaryCountry());
        templateVariables.put(EMAIL_PARAM_KEY_CUSTOMER_PRIMARY_ADDRESS, addressStr);
        templateVariables.put(EMAIL_PARAM_KEY_CUSTOMER_EMAIL_ADDRESS_PROVIDED, customerEmailAddressAvailable ? "yes" : "no");
        if(customerEmailAddressAvailable) {
            templateVariables.put(EMAIL_PARAM_KEY_CUSTOMER_EMAIL_ADDRESS, customerEmailAddress);
        }

        String carrierOwnedCustomerAlias = "";
        if(carrierNetworkParticipant != null) {
            templateVariables.put(EMAIL_PARAM_KEY_CARRIER_COMPANY_NAME, carrierNetworkParticipant.getName());
            carrierOwnedCustomerAlias = participantAliasService.getParticipantAlias(carrierNetworkParticipant.getId(), customerNetworkParticipant.getId(), true)
                    .map(Alias::getAlias).orElse("");
        }
        templateVariables.put(EMAIL_PARAM_KEY_CARRIER_OWNED_CUSTOMER_ALIAS, carrierOwnedCustomerAlias);

        String customerOwnedCustomerAlias = participantAliasService.getParticipantAlias(customerNetworkParticipant.getId(), customerNetworkParticipant.getId(), true)
                .map(Alias::getAlias).orElse("");
        templateVariables.put(EMAIL_PARAM_KEY_CUSTOMER_OWNED_CUSTOMER_ALIAS, customerOwnedCustomerAlias);

        if(carriersNotified != null && !carriersNotified.isEmpty()) {
            templateVariables.put(EMAIL_PARAM_KEY_CARRIERS_NOTIFIED, carriersNotified);
        }
        templateVariables.put(REPLY_TO_ADDRESS, mailConfig.getReplyToEmailAddress());
        templateVariables.put(SOURCE_EMAIL, mailConfig.getSenderEmailAddress());
        return templateVariables;
    }
}
