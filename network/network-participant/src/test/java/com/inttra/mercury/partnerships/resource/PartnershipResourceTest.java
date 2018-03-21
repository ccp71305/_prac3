package com.inttra.mercury.partnerships.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.partnerships.persistence.mapper.PartnershipMapper;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PartnershipResourceTest {

    private static PartnershipResource instance;
    private static SecurityContext securityContext = null;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(NetworkParticipantMapper.class, NetworkParticipantEntitlementsMapper.class, PartnershipMapper.class),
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
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().networkParticipantId(1).build());
        assertEquals(new Integer(2), instance.getPartnerships(securityContext).get(0).getTargetNetworkParticipantId());
    }
}