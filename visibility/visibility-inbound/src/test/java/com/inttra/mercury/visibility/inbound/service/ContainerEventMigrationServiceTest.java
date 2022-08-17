package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.subscription.model.ConditionOperator;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.inbound.model.ContainerEventMigrationStatus;
import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import com.inttra.mercury.visibility.inbound.model.core.NetworkServicesPreferenceToCoreServiceAttribute;
import com.inttra.mercury.visibility.inbound.networkservices.integrationprofile.IntegrationProfileClient;
import com.inttra.mercury.visibility.inbound.networkservices.integrationprofileformat.IntegrationProfileFormatClient;
import com.inttra.mercury.visibility.inbound.networkservices.subscription.SubscriptionClient;
import com.inttra.mercury.visibility.inbound.persistence.oracle.ContainerEventSubscriptionDao;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import javax.validation.ValidationException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ContainerEventMigrationServiceTest {
    @Mocked
    private NetworkParticipantService networkParticipantService;
    @Mocked
    private ContainerEventSubscriptionDao containerEventSubscriptionDao;
    @Mocked
    private IntegrationProfileClient integrationProfileClient;
    @Mocked
    private IntegrationProfileFormatClient integrationProfileFormatClient;
    @Mocked
    private SubscriptionClient subscriptionClient;
    private ContainerEventMigrationService containerEventMigrationService;
    private NetworkParticipant defaultNetworkParticipant = newNetworkParticipant("1","SCAC");

    @Before
    public void setup() {
        containerEventMigrationService = new ContainerEventMigrationService(
                networkParticipantService,
                containerEventSubscriptionDao,
                integrationProfileClient,
                integrationProfileFormatClient,
                subscriptionClient);
    }

    @Test(expected = ValidationException.class)
    public void nullInttraCompanyId(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = null;
        containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
    }

    @Test(expected = ValidationException.class)
    public void nullUserToken(@Capturing Logger logger) {
        String userToken = null;
        Integer inttraCompanyId = 1;
        containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
    }

    @Test(expected = ValidationException.class)
    public void invalidInttraCompanyId(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;
        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = Optional.empty();
        }};
        containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
    }

    @Test(expected = RuntimeException.class)
    public void exceptionWhenResolvingInttraCompanyId(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;
        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = new RuntimeException("mocked error");
        }};
        containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
    }

    @Test(expected = ValidationException.class)
    public void noCoreSubscriptionsFound(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = Optional.of(defaultNetworkParticipant);

            containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
            result = Collections.emptyList();
        }};
        containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
    }

    @Test
    public void noIntegrationProfile(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "STANDARD");

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = Optional.of(defaultNetworkParticipant);

            containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
            result = List.of(coreContainerEventSubscription);

            integrationProfileClient.getIntegrationProfile(
                    coreContainerEventSubscription.getEdiId(),
                    coreContainerEventSubscription.getFtpId(),
                    IntegrationProfileClient.IP_STATUS.Active,
                    userToken);
            result = null;
        }};
        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        new Verifications() {{
            integrationProfileClient.createIntegrationProfile( (IntegrationProfile)any, userToken); times = 1;
        }};
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void foundIntegrationProfile(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "STANDARD");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());
        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = Optional.of(defaultNetworkParticipant);

            containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
            result = List.of(coreContainerEventSubscription);

            integrationProfileClient.getIntegrationProfile(
                    coreContainerEventSubscription.getEdiId(),
                    coreContainerEventSubscription.getFtpId(),
                    IntegrationProfileClient.IP_STATUS.Active,
                    userToken);
            result = integrationProfile;
        }};
        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        new Verifications() {{
            integrationProfileClient.createIntegrationProfile( (IntegrationProfile)any, userToken); times = 0;
        }};
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void noIntegrationProfileFormat(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "O_TT_315_4010_V_1_0");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = Optional.of(defaultNetworkParticipant);

            containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
            result = List.of(coreContainerEventSubscription);

            integrationProfileClient.getIntegrationProfile(
                    coreContainerEventSubscription.getEdiId(),
                    coreContainerEventSubscription.getFtpId(),
                    IntegrationProfileClient.IP_STATUS.Active,
                    userToken);
            result = integrationProfile;

            integrationProfileFormatClient.getIntegrationProfileFormat(
                    anyInt, anyInt, true, userToken);
            result = null;

            containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt);
            result = new RuntimeException("mocked error");
        }};

        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        new Verifications() {{
            integrationProfileFormatClient.createIntegrationProfileFormat((IntegrationProfileFormat)any, userToken); times = 1;
        }};
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void foundIntegrationProfileFormat(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "O_TT_315_4010_V_1_0");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());

        IntegrationProfileFormat integrationProfileFormat = newIntegrationProfileFormat(integrationProfile);


        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = Optional.of(defaultNetworkParticipant);

            containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
            result = List.of(coreContainerEventSubscription);

            integrationProfileClient.getIntegrationProfile(
                    coreContainerEventSubscription.getEdiId(),
                    coreContainerEventSubscription.getFtpId(),
                    IntegrationProfileClient.IP_STATUS.Active,
                    userToken);
            result = integrationProfile;

            integrationProfileFormatClient.getIntegrationProfileFormat(
                    anyInt, anyInt, true, userToken);
            result = integrationProfileFormat;

            containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt);
            result = new RuntimeException("mocked error");
        }};

        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        new Verifications() {{
            integrationProfileFormatClient.createIntegrationProfileFormat((IntegrationProfileFormat)any, userToken); times = 0;
        }};
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void noSubscription(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "O_TT_315_4010_V_1_0");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());

        IntegrationProfileFormat integrationProfileFormat = newIntegrationProfileFormat(integrationProfile);
        Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>>  corePreferences = newCorePreference();
        Subscription subscription = newSubscription(inttraCompanyId);

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = Optional.of(defaultNetworkParticipant);

            containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
            result = List.of(coreContainerEventSubscription);

            integrationProfileClient.getIntegrationProfile(
                    coreContainerEventSubscription.getEdiId(),
                    coreContainerEventSubscription.getFtpId(),
                    IntegrationProfileClient.IP_STATUS.Active,
                    userToken);
            result = integrationProfile;

            integrationProfileFormatClient.getIntegrationProfileFormat(
                    anyInt, anyInt, true, userToken);
            result = integrationProfileFormat;

            containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt);
            result = corePreferences;

            subscriptionClient.getFirstActiveSubscription(inttraCompanyId.toString(), userToken);
            result = null;

        }};

        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        new Verifications() {{
            logger.info("Did not find a Subscription for INTTRA Company ID '{}'", inttraCompanyId);
            logger.info("Created (but not persisted) Subscription for INTTRA Company ID '{}'", inttraCompanyId);
        }};
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void foundSubscription(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "O_TT_315_4010_V_1_0");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());

        IntegrationProfileFormat integrationProfileFormat = newIntegrationProfileFormat(integrationProfile);
        Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>>  corePreferences = newCorePreference();
        Subscription subscription = newSubscription(inttraCompanyId);

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = Optional.of(defaultNetworkParticipant);

            containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
            result = List.of(coreContainerEventSubscription);

            integrationProfileClient.getIntegrationProfile(
                    coreContainerEventSubscription.getEdiId(),
                    coreContainerEventSubscription.getFtpId(),
                    IntegrationProfileClient.IP_STATUS.Active,
                    userToken);
            result = integrationProfile;

            integrationProfileFormatClient.getIntegrationProfileFormat(
                    anyInt, anyInt, true, userToken);
            result = integrationProfileFormat;

            containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt);
            result = corePreferences;

            subscriptionClient.getFirstActiveSubscription(inttraCompanyId.toString(), userToken);
            result = subscription;

            subscriptionClient.createOrUpdateSubscription((Subscription)any, userToken);
            result = subscription;
        }};

        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        new Verifications() {{
            logger.info("Created Subscription Key '{}' for INTTRA Company ID '{}'", anyString, anyString); times = 0;
        }};
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void successfulMigration(@Capturing Logger logger) {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "O_TT_315_4010_V_1_0");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());

        IntegrationProfileFormat integrationProfileFormat = newIntegrationProfileFormat(integrationProfile);
        Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>>  corePreferences = newCorePreference();
        Subscription subscription = newSubscription(inttraCompanyId);

        new Expectations() {{
            networkParticipantService.getByInttraCompanyId("1");
            result = Optional.of(defaultNetworkParticipant);

            containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
            result = List.of(coreContainerEventSubscription);

            integrationProfileClient.getIntegrationProfile(
                    coreContainerEventSubscription.getEdiId(),
                    coreContainerEventSubscription.getFtpId(),
                    IntegrationProfileClient.IP_STATUS.Active,
                    userToken);
            result = integrationProfile;

            integrationProfileFormatClient.getIntegrationProfileFormat(
                    anyInt, anyInt, true, userToken);
            result = integrationProfileFormat;

            containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt);
            result = corePreferences;

            subscriptionClient.getFirstActiveSubscription(inttraCompanyId.toString(), userToken);
            result = subscription;

            subscriptionClient.createOrUpdateSubscription((Subscription)any, userToken);
            result = subscription;

            containerEventSubscriptionDao.disableSubscription(anyInt);
            result = true;
        }};

        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        assertTrue(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    private NetworkParticipant newNetworkParticipant(String inttraCompanyId, String scacCode) {
        return NetworkParticipant.builder()
                .inttraCompanyId(inttraCompanyId)
                .scacCode(scacCode)
                .build();
    }

    private CoreContainerEventSubscription newCoreSubscription(String inttraCompanyId,
                                                               String formatCode) {
        Integer companyId = Integer.parseInt(inttraCompanyId);
        return CoreContainerEventSubscription.builder()
                .ediId(inttraCompanyId)
                .inttraTpId(companyId + 1)
                .inttraCompanyId(companyId)
                .subscriptionTransporterId(companyId + 2)
                .subscriptionTransporterStatus(1)
                .subscriptionTransporterStatus(1)
                .ediFormat("315")
                .formatCode(formatCode)
                .serviceSubscriptionId(companyId + 3)
                .outboundBatchSize("1")
                .outboundTimeInterval("100")
                .ftpId("path")
                .tpCode("tpCode")
                .inttraTpName("TP Name")
                .build();
    }

    private IntegrationProfile newIntegrationProfile(String ediId,
                                                     String ftpId) {
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setName("ip name");
        integrationProfile.setNetworkParticipantId(0);
        integrationProfile.setStatus(IntegrationProfileClient.IP_STATUS.Active.name());
        integrationProfile.setIntegrationProfileAttributes(List.of(
                IntegrationProfileAttribute.builder()
                        .code(IntegrationProfileClient.IP_ATTRIBUTES.inttraTPId.name())
                        .value("1")
                        .build(),
                IntegrationProfileAttribute.builder()
                        .code(IntegrationProfileClient.IP_ATTRIBUTES.mftId.name())
                        .value(ftpId)
                        .build(),
                IntegrationProfileAttribute.builder()
                        .code(IntegrationProfileClient.IP_ATTRIBUTES.ediId.name())
                        .value(ediId)
                        .build(),
                IntegrationProfileAttribute.builder()
                        .code(IntegrationProfileClient.IP_ATTRIBUTES.tpCode.name())
                        .value("tpCode")
                        .build()
        ));
        return integrationProfile;
    }

    private IntegrationProfileFormat newIntegrationProfileFormat(IntegrationProfile integrationProfile) {
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(integrationProfile.getIntegrationProfileId());
        integrationProfileFormat.setFormatId(1);
        integrationProfileFormat.setArchiveFormatType("315_IFTSTA");
        integrationProfileFormat.setTransformer("transformer");
        integrationProfileFormat.setActive(true);
        integrationProfileFormat.setIntegrationProfileFormatAttributes(List.of(
                IntegrationProfileFormatAttribute.builder()
                        .code("transactionsPerFile")
                        .value("1")
                        .build(),
                IntegrationProfileFormatAttribute.builder()
                        .code("timeLimitInMinutes")
                        .value("1")
                        .build()
        ));
        return integrationProfileFormat;
    }

    private Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>> newCorePreference() {
        Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>> corePreferences = new LinkedHashMap<>();
        corePreferences.put(NetworkServicesPreferenceToCoreServiceAttribute.includeSealNumbers, List.of(Boolean.TRUE.toString()));
        corePreferences.put(NetworkServicesPreferenceToCoreServiceAttribute.sendOnlyInttraBooking, List.of(Boolean.FALSE.toString()));
        return corePreferences;
    }

    private Subscription newSubscription(Integer inttraCompanyId) {
        return Subscription.builder()
                .hashKey("key")
                .inttraCompanyId(inttraCompanyId)
                .moduleType(ModuleType.ContainerEvent.name())
                .name("name")
                .contextCode("publishContainerEvent")
                .priority(9999)
                .conditionOperator(ConditionOperator.AND)
                .build();
    }
    
}
