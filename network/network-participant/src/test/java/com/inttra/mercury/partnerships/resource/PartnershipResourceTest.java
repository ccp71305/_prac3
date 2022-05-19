package com.inttra.mercury.partnerships.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.model.PartnershipView;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipMapper;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PartnershipResourceTest {

    private static PartnershipResource instance;
    private static SecurityContext securityContext = null;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(NetworkParticipantMapper.class, NetworkParticipantEntitlementsMapper.class,
                    GLVParticipantMapper.class, PartnershipMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(PartnershipResource.class);
        securityContext = mock(SecurityContext.class);
    }

    @Test
    public void getPartnerships() {
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().networkParticipantId(119).build());
        assertEquals(190, instance.getPartnerships(securityContext).get(0).getId());
    }

    @Test
    public void getPartnerShipViews() {
        List<PartnershipView> partnershipViewList = instance.getPartnershipViews(119);
        Assert.assertNotNull(partnershipViewList);
        Assert.assertEquals(1, partnershipViewList.size());
        Assert.assertNotNull(partnershipViewList.get(0).getNetworkParticipant());
        Assert.assertEquals(190, partnershipViewList.get(0).getNetworkParticipant().getId());
    }

    @Test
    public void addPartnerships() {
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().networkParticipantId(120).build());
        instance.addParticipantPartnerships(securityContext, Arrays.asList(Partnership.builder().sourceNetworkParticipantId(120).targetNetworkParticipantId(119).build()));
        assertEquals(119, instance.getPartnerships(securityContext).get(0).getId());

        try {
            instance.addParticipantPartnerships(securityContext, Arrays.asList(Partnership.builder().sourceNetworkParticipantId(120).targetNetworkParticipantId(119).build()));
            Assert.assertTrue(true);
        }catch (WebApplicationException pe) {
            pe.printStackTrace();
            Assert.assertTrue(false );
        }

    }
}
