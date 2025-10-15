package com.inttra.mercury.partnerships.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsReadOnlyMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.model.PartnershipView;
import com.inttra.mercury.partnerships.persistence.PartnershipDao;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipMapper;
import com.inttra.mercury.partnerships.service.PartnershipInttraService;
import com.inttra.mercury.partnerships.service.PartnershipMercuryService;
import com.inttra.mercury.partnerships.service.PartnershipService;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Category(IntegrationTest.class)
public class PartnershipResourceTest {

    private static PartnershipResource instance;
    private static SecurityContext networkAdminContext = null;
    private static SecurityContext companyUserAdminContext = null;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(NetworkParticipantMapper.class, NetworkParticipantEntitlementsMapper.class,
                    NetworkParticipantEntitlementsReadOnlyMapper.class, GLVParticipantMapper.class,
                    PartnershipMapper.class, NetworkParticipantReadOnlyMapper.class, IntegrationProfileMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void before() {
        PartnershipDao partnershipDao = databaseRule.getInstance(PartnershipDao.class);
        NetworkParticipantService networkParticipantService = databaseRule.getInstance(NetworkParticipantService.class);
        PartnershipMercuryService partnershipMercuryService = databaseRule.getInstance(PartnershipMercuryService.class);
        PartnershipInttraService partnershipInttraService = mock(PartnershipInttraService.class);
        PartnershipService partnershipService = new PartnershipService(partnershipMercuryService, partnershipInttraService);

        instance = new PartnershipResource(partnershipDao, networkParticipantService, partnershipService);
        networkAdminContext = mock(SecurityContext.class);
        companyUserAdminContext = mock(SecurityContext.class);

        when(networkAdminContext.getUserPrincipal()).thenReturn(User.builder().networkParticipantId(119).companyId(1000).legacyUserId(802287).build());
        when(companyUserAdminContext.getUserPrincipal()).thenReturn(User.builder().networkParticipantId(120).companyId(800000).legacyUserId(802287).build());
    }

    @Test
    public void getPartnerships() {
        assertTrue(instance.getPartnerships(networkAdminContext).stream().anyMatch(np -> np.getId() == 120));
    }

    @Test
    public void getPartnerShipViews() {
        List<PartnershipView> partnershipViewList = instance.getPartnershipViews(networkAdminContext, 119);
        Assert.assertNotNull(partnershipViewList);
        Assert.assertEquals(2, partnershipViewList.size());
        Assert.assertNotNull(partnershipViewList.get(0).getNetworkParticipant());
        Assert.assertEquals(190, partnershipViewList.get(0).getNetworkParticipant().getId());
    }

    @Test
    public void addPartnerships() {
        instance.addParticipantPartnerships(networkAdminContext, Arrays.asList(Partnership.builder().sourceNetworkParticipantId(119).targetNetworkParticipantId(120).build()));
        assertTrue(instance.getPartnerships(networkAdminContext).stream().anyMatch(np -> np.getId() == 120));

        // Allowed for Network Admin
        instance.addParticipantPartnerships(networkAdminContext, Arrays.asList(Partnership.builder().sourceNetworkParticipantId(120).targetNetworkParticipantId(119).build()));

        // Allowed for Company User Admin
        instance.addParticipantPartnerships(companyUserAdminContext, Arrays.asList(Partnership.builder().sourceNetworkParticipantId(120).targetNetworkParticipantId(119).build()));

        // Not Allowed for Company User Admin
        try {
            instance.addParticipantPartnerships(companyUserAdminContext, Arrays.asList(Partnership.builder().sourceNetworkParticipantId(119).targetNetworkParticipantId(120).build()));
            Assert.fail();
        }
        catch (ForbiddenException x) {
            Assert.assertTrue(true);
        }
    }

    @Test
    public void getPartnership() {
        instance.getPartnershipViews(networkAdminContext, 119);

        instance.getPartnershipViews(companyUserAdminContext, 120);

        // Not Allowed for Company User Admin
        try {
            instance.getPartnershipViews(companyUserAdminContext, 119);
            Assert.fail();
        }
        catch (ForbiddenException x) {
            Assert.assertTrue(true);
        }

    }

    @Test
    public void deletePartnership() {
        try {
            instance.deleteParticipantPartnership(companyUserAdminContext, Partnership.builder().sourceNetworkParticipantId(119).targetNetworkParticipantId(190).build());
        }
        catch (ForbiddenException x) {
            Assert.assertTrue(true);
        }

        instance.deleteParticipantPartnership(companyUserAdminContext, Partnership.builder().sourceNetworkParticipantId(120).targetNetworkParticipantId(190).build());
        instance.deleteParticipantPartnership(networkAdminContext, Partnership.builder().sourceNetworkParticipantId(119).targetNetworkParticipantId(190).build());

    }
}
