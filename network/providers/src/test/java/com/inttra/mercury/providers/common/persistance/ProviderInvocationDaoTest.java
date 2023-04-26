package com.inttra.mercury.providers.common.persistance;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderRequest;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class ProviderInvocationDaoTest {

    private ProviderInvocationDao dao;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(ProviderInvocationMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @Before
    public void setUp() throws Exception {
        dao = databaseRule.getInstance(ProviderInvocationDao.class);
    }

    @Test
    public void insertProviderInvocation() {
        ProviderInvocation invocation = ProviderInvocation.builder()
                .providerType(ProviderType.EBillOfLadingProvider)
                .providerId("TestBL")
                .providerNetworkParticipantId(128)
                .requestorNetworkParticipantId(129)
                .requestType(RequestType.Register)
                .request(TestProviderRequest.builder().firstName("John").lastName("Smith").country("USA").build())
                .active(true)
                .createdBy("Admin")
                .lastModifiedBy("Admin")
                .status("SUBMITTED")
                .build();
        dao.insertProviderInvocation(invocation);
    }

    @Test
    public void getProviderInvocationById() {
        ProviderInvocation invocation = ProviderInvocation.builder()
                .providerType(ProviderType.EBillOfLadingProvider)
                .providerId("TestBL")
                .providerNetworkParticipantId(128)
                .requestorNetworkParticipantId(129)
                .requestType(RequestType.Register)
                .request(TestProviderRequest.builder().firstName("John").lastName("Smith").country("USA").build())
                .active(true)
                .createdBy("Admin")
                .lastModifiedBy("Admin")
                .status("SUBMITTED")
                .build();
        dao.insertProviderInvocation(invocation);

        ProviderInvocation fromDB = dao.getProviderInvocationById(invocation.getId());
        Assert.assertNotNull(fromDB);
        Assert.assertEquals(invocation.getId(), fromDB.getId());
        Assert.assertNotNull(fromDB.getRequest());
        Assert.assertEquals("John", ((TestProviderRequest) fromDB.getRequest()).getFirstName());

    }
}