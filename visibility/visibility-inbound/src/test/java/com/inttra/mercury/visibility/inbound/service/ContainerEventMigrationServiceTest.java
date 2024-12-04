package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.inbound.model.ContainerEventMigrationStatus;
import com.inttra.mercury.visibility.inbound.model.ContainerEventRollbackRequest;
import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import com.inttra.mercury.visibility.inbound.model.core.NetworkServicesPreferenceToCoreServiceAttribute;
import com.inttra.mercury.visibility.inbound.networkservices.integrationprofile.IntegrationProfileClient;
import com.inttra.mercury.visibility.inbound.networkservices.integrationprofileformat.IntegrationProfileFormatClient;
import com.inttra.mercury.visibility.inbound.networkservices.subscription.SubscriptionClient;
import com.inttra.mercury.visibility.inbound.persistence.oracle.ContainerEventSubscriptionDao;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ContainerEventMigrationServiceTest {
    @Mock
    private NetworkParticipantService networkParticipantService;
    @Mock
    private ContainerEventSubscriptionDao containerEventSubscriptionDao;
    @Mock
    private IntegrationProfileClient integrationProfileClient;
    @Mock
    private IntegrationProfileFormatClient integrationProfileFormatClient;
    @Mock
    private SubscriptionClient subscriptionClient;
    private ContainerEventMigrationService containerEventMigrationService;
    private NetworkParticipant defaultNetworkParticipant = newNetworkParticipant("1","SCAC");

    @BeforeEach
    public void setup() {
        containerEventMigrationService = new ContainerEventMigrationService(
                networkParticipantService,
                containerEventSubscriptionDao,
                integrationProfileClient,
                integrationProfileFormatClient,
                subscriptionClient);
    }

    @Test
    public void nullInttraCompanyId() {
        String userToken = "token";
        Integer inttraCompanyId = null;
        assertThrows(ValidationException.class, ()->containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken));
    }

    @Test
    public void nullUserToken() {
        String userToken = null;
        Integer inttraCompanyId = 1;
        assertThrows(ValidationException.class, ()->containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken));
    }

    @Test
    public void invalidInttraCompanyId() {
        String userToken = "token";
        Integer inttraCompanyId = 1;
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenReturn(Optional.empty());
        assertThrows(ValidationException.class, ()->containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken));
    }

    @Test
    public void exceptionWhenResolvingInttraCompanyId() {
        String userToken = "token";
        Integer inttraCompanyId = 1;
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenThrow(new RuntimeException("mocked error"));
        assertThrows(RuntimeException.class, ()->containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken));
    }

    @Test
    public void noCoreSubscriptionsFound() {
        String userToken = "token";
        Integer inttraCompanyId = 1;
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenReturn(Optional.of(defaultNetworkParticipant));
        when(containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId)).thenReturn(Collections.emptyList());
        assertThrows(ValidationException.class, ()->containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken));
    }

    @Test
    public void noIntegrationProfile() {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "STANDARD");
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenReturn(Optional.of(defaultNetworkParticipant));
        when(containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId)).thenReturn(List.of(coreContainerEventSubscription));
        when(integrationProfileClient.getIntegrationProfile(
                eq(coreContainerEventSubscription.getEdiId()),
                eq(coreContainerEventSubscription.getFtpId()),
                eq(IntegrationProfileClient.IP_STATUS.Active),
                eq(userToken))).thenReturn(null);
        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        verify(integrationProfileClient, times(1)).createIntegrationProfile(any(), eq(userToken));
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void foundIntegrationProfile() {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "STANDARD");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenReturn(Optional.of(defaultNetworkParticipant));
        when(containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId)).thenReturn(List.of(coreContainerEventSubscription));
        when(integrationProfileClient.getIntegrationProfile(
                eq(coreContainerEventSubscription.getEdiId()),
                eq(coreContainerEventSubscription.getFtpId()),
                eq(IntegrationProfileClient.IP_STATUS.Active),
                eq(userToken))).thenReturn(integrationProfile);
        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        verify(integrationProfileClient, never()).createIntegrationProfile(any(), eq(userToken));
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void noIntegrationProfileFormat() {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "O_TT_315_4010_V_1_0");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenReturn(Optional.of(defaultNetworkParticipant));
        when(containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId)).thenReturn(List.of(coreContainerEventSubscription));
        when(integrationProfileClient.getIntegrationProfile(
                eq(coreContainerEventSubscription.getEdiId()),
                eq(coreContainerEventSubscription.getFtpId()),
                eq(IntegrationProfileClient.IP_STATUS.Active),
                eq(userToken))).thenReturn(integrationProfile);
        when(integrationProfileFormatClient.getIntegrationProfileFormat(anyInt(),anyInt(), eq(true),eq(userToken))).thenReturn(null);
        //when(containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt())).thenThrow(new RuntimeException("mocked error"));
        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        verify( integrationProfileFormatClient, times(1)).createIntegrationProfileFormat(any(), eq(userToken));
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void foundIntegrationProfileFormat() {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "O_TT_315_4010_V_1_0");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());

        IntegrationProfileFormat integrationProfileFormat = newIntegrationProfileFormat(integrationProfile);
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenReturn(Optional.of(defaultNetworkParticipant));
        when(containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId)).thenReturn(List.of(coreContainerEventSubscription));
        when(integrationProfileClient.getIntegrationProfile(
                eq(coreContainerEventSubscription.getEdiId()),
                eq(coreContainerEventSubscription.getFtpId()),
                eq(IntegrationProfileClient.IP_STATUS.Active),
                eq(userToken))).thenReturn(integrationProfile);
        when(integrationProfileFormatClient.getIntegrationProfileFormat(anyInt(),anyInt(), eq(true),eq(userToken))).thenReturn(integrationProfileFormat);
        when(containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt())).thenThrow(new RuntimeException("mocked error"));
        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        verify(integrationProfileFormatClient, never()).createIntegrationProfileFormat(any(), eq(userToken));
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void noSubscription() {
        String userToken = "token";
        Integer inttraCompanyId = 1;

        CoreContainerEventSubscription coreContainerEventSubscription = newCoreSubscription(
                inttraCompanyId.toString(), "O_TT_315_4010_V_1_0");

        IntegrationProfile integrationProfile = newIntegrationProfile(
                coreContainerEventSubscription.getEdiId(),
                coreContainerEventSubscription.getFtpId());

        IntegrationProfileFormat integrationProfileFormat = newIntegrationProfileFormat(integrationProfile);
        Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>>  corePreferences = newCorePreference();
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenReturn(Optional.of(defaultNetworkParticipant));
        when(containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId)).thenReturn(List.of(coreContainerEventSubscription));
        when(integrationProfileClient.getIntegrationProfile(
                eq(coreContainerEventSubscription.getEdiId()),
                eq(coreContainerEventSubscription.getFtpId()),
                eq(IntegrationProfileClient.IP_STATUS.Active),
                eq(userToken))).thenReturn(integrationProfile);
        when(integrationProfileFormatClient.getIntegrationProfileFormat(anyInt(),anyInt(), eq(true),eq(userToken))).thenReturn(integrationProfileFormat);
        when(containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt())).thenReturn(corePreferences);
        when(subscriptionClient.getFirstActiveSubscription(eq(inttraCompanyId.toString()),eq(userToken))).thenReturn(null);
        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        verify(subscriptionClient, times(1)).getFirstActiveSubscription(inttraCompanyId.toString(), userToken);
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void foundSubscription() {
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
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenReturn(Optional.of(defaultNetworkParticipant));
        when(containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId)).thenReturn(List.of(coreContainerEventSubscription));
        when(integrationProfileClient.getIntegrationProfile(
                eq(coreContainerEventSubscription.getEdiId()),
                eq(coreContainerEventSubscription.getFtpId()),
                eq(IntegrationProfileClient.IP_STATUS.Active),
                eq(userToken))).thenReturn(integrationProfile);
        when(integrationProfileFormatClient.getIntegrationProfileFormat(anyInt(),anyInt(), eq(true),eq(userToken))).thenReturn(integrationProfileFormat);
        when(containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt())).thenReturn(corePreferences);
        when(subscriptionClient.getFirstActiveSubscription(eq(inttraCompanyId.toString()),eq(userToken))).thenReturn(subscription);
        when(subscriptionClient.createOrUpdateSubscription(any(), eq(userToken))).thenReturn(subscription);
        ContainerEventMigrationStatus containerEventMigrationStatus = containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
       /* new Verifications() {{
            logger.info("Created Subscription Key '{}' for INTTRA Company ID '{}'", anyString, anyString); times = 0;
        }};*/
        assertFalse(containerEventMigrationStatus.getSuccessFulMigrationStatus());
    }

    @Test
    public void successfulMigration() {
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
        when(networkParticipantService.getByInttraCompanyId(eq("1"))).thenReturn(Optional.of(defaultNetworkParticipant));
        when(containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId)).thenReturn(List.of(coreContainerEventSubscription));
        when(integrationProfileClient.getIntegrationProfile(
                eq(coreContainerEventSubscription.getEdiId()),
                eq(coreContainerEventSubscription.getFtpId()),
                eq(IntegrationProfileClient.IP_STATUS.Active),
                eq(userToken))).thenReturn(integrationProfile);
        when(integrationProfileFormatClient.getIntegrationProfileFormat(anyInt(),anyInt(), eq(true),eq(userToken))).thenReturn(integrationProfileFormat);
        when(containerEventSubscriptionDao.getAllSubscriptionPreferences(anyInt())).thenReturn(corePreferences);
        when(subscriptionClient.getFirstActiveSubscription(eq(inttraCompanyId.toString()),eq(userToken))).thenReturn(subscription);
        when(subscriptionClient.createOrUpdateSubscription(any(), eq(userToken))).thenReturn(subscription);
        when(containerEventSubscriptionDao.disableSubscription(any())).thenReturn(true);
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

    @Test
    public void testRollbackMigratedCustomerFromNetworkServices() {
        ContainerEventRollbackRequest containerEventRollbackRequest = new ContainerEventRollbackRequest();

        assertThrows(ValidationException.class, () -> containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(null, "token"));
        assertThrows(ValidationException.class, () -> containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, null));
        assertThrows(ValidationException.class, () -> containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, "token"));

        containerEventRollbackRequest.setInttraCompanyId(802442);
        containerEventRollbackRequest.setSubscriptionHashKey("123");
        doReturn(Optional.of(defaultNetworkParticipant)).when(networkParticipantService).getByInttraCompanyId(anyString());
        doReturn(Optional.empty()).when(subscriptionClient).getSubscriptionByHashKey(anyString(), anyString());
        assertThrows(ValidationException.class, ()-> containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, "token"));

        Subscription subscription = Subscription.builder().build();
        doReturn(Optional.of(subscription)).when(subscriptionClient).getSubscriptionByHashKey(anyString(), anyString());
        assertThrows(ValidationException.class, ()-> containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, "token"));
        containerEventRollbackRequest.setCoreSubscriptionTransporterIds(Collections.emptyList());
        assertThrows(ValidationException.class, ()-> containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, "token"));

        containerEventRollbackRequest.setCoreSubscriptionTransporterIds(List.of(1,2));
        doReturn(null).when(containerEventSubscriptionDao).getSubscriptionsBySubscriptionTransportId(anyInt());
        assertThrows(ValidationException.class, ()-> containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, "token"));

        CoreContainerEventSubscription containerEventSubscription = CoreContainerEventSubscription.builder().subscriptionTransporterId(1).build();
        doReturn(containerEventSubscription).when(containerEventSubscriptionDao).getSubscriptionsBySubscriptionTransportId(anyInt());
        doReturn(false).when(containerEventSubscriptionDao).enableSubscription(anyInt());
        assertFalse(containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, "token").getSuccessFulMigrationStatus());

        doReturn(true).when(containerEventSubscriptionDao).enableSubscription(anyInt());
        assertTrue(containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, "token").getSuccessFulMigrationStatus());

        //doReturn(true).when(containerEventSubscriptionDao).enableSubscription(anyInt());
        //containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, "token");

    }
}
