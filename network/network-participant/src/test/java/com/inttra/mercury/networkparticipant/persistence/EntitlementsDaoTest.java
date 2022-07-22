package com.inttra.mercury.networkparticipant.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Category(IntegrationTest.class)
public class EntitlementsDaoTest {

    private static EntitlementsDao persistenceLayer;
    private static NetworkParticipantDao npDao;

    private static NetworkParticipant networkParticipant;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(NetworkParticipantEntitlementsMapper.class, NetworkParticipantMapper.class, NetworkParticipantReadOnlyMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(EntitlementsDao.class);
        npDao = databaseRule.getInstance(NetworkParticipantDao.class);

        networkParticipant = npDao.addNetworkParticipant(NetworkParticipantDaoTest.buildNetworkParticipant("Test"));
        final Entitlement entitlement = Entitlement.builder().networkParticipantId(networkParticipant.getId()).module(ModuleType.OceanSchedule).effectiveStartDateUtc(new Date()).effectiveEndDateUtc(new Date()).build();
        persistenceLayer.addEntitlement(entitlement);
    }

    @Test
    public void getEntitlements() throws Exception {
        List<Entitlement> entitlementList = persistenceLayer.getEntitlements(networkParticipant.getId());
        System.out.println(entitlementList.size());
    }

}
