package com.inttra.mercury.networkparticipant.resources;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.compliance.services.ComplianceScreeningService;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.networkparticipant.service.CompanyService;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantNotificationService;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.user.service.UserService;
import jakarta.ws.rs.core.SecurityContext;
import lombok.NoArgsConstructor;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.stream.Collectors;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Integration test for CompanyResource that extends
 * NetworkParticipantIntegrationTestBase
 * to use shared database instance for optimal performance.
 */
@NoArgsConstructor
public class CompanyResourceIntegrationTest extends NetworkParticipantIntegrationTestBase {

    private static CompanyResource instance;

    private static NetworkParticipantDao networkParticipantDao;

    private static SecurityContext securityContext = null;

    private static CompanyService companyService;

    private static MercuryCompanyService mercuryCompanyService;

    private static InttraCompanyService inttraCompanyService;

    private static ComplianceScreeningService complianceScreeningService;

    @Mock
    private static EntitlementsDao entitlementsDao;

    @Mock
    private static CompanyCreationConfig companyCreationConfig;

    private static InttraCompanyDao inttraCompanyDao;

    private static GeographyService geographyService;

    private static UserService userService;

    private static AuditTrailService auditTrailService;

    private static NetworkParticipantNotificationService notificationService;

    @BeforeClass
    public static void before() {
        networkParticipantDao = getInstance(NetworkParticipantDao.class);
        inttraCompanyDao = mock(InttraCompanyDao.class);
        geographyService = mock(GeographyService.class);
        mercuryCompanyService = new MercuryCompanyService(networkParticipantDao, entitlementsDao, geographyService);
        inttraCompanyService = new InttraCompanyService(companyCreationConfig, inttraCompanyDao);
        userService = mock(UserService.class);
        complianceScreeningService = mock(ComplianceScreeningService.class);
        auditTrailService = mock(AuditTrailService.class);
        notificationService = mock(NetworkParticipantNotificationService.class);

        companyService = new CompanyService(inttraCompanyService, mercuryCompanyService, complianceScreeningService,
                geographyService,userService, networkParticipantDao, auditTrailService, notificationService);
        instance = new CompanyResource(companyService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().userId(123098).networkParticipantId(119).companyId(1000)
                        .roles(Arrays.asList("NETWORK_ADMIN").stream().collect(Collectors.toSet())).legacyUserId(123455)
                        .build());
    }

    @Test()
    public void testGetParentNetworkParticipant() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(199).inttraCompanyId(802435)
                .status("active").build();

        instance.getParent(securityContext, 199);
    }

    @Test()
    public void testUpsertParentCompany() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant testNp = NetworkParticipant.builder().id(200).inttraCompanyId(802441).status("active")
                .build();
        instance.updateParent(securityContext, 200, 128);
    }

    @Test()
    public void testRemoveParentNetworkParticipant() throws IllegalAccessException {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        NetworkParticipant testNp = NetworkParticipant.builder().id(200).inttraCompanyId(802441).status("active")
                .build();
        instance.removeParent(securityContext, 200);
    }

}
