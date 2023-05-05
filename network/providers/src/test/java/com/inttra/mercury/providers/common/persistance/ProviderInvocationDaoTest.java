package com.inttra.mercury.providers.common.persistance;

import com.google.common.base.Strings;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.providers.common.model.ProviderIdentifierType;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderRequest;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraRegisterRequest;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInttraResponse;
import com.inttra.mercury.util.ResourceHelper;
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
                .providerId(ProviderIdentifierType.TestProvider)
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
    public void insertProviderInvocationWaveBLRequest() {
        WaveBLInttraRegisterRequest waveBLInttraRegisterRequest = ResourceHelper.getJsonResource("ebl/wavebl/waveblinttrarequest.json", WaveBLInttraRegisterRequest.class);
        ProviderInvocation invocation = ProviderInvocation.builder()
                .providerType(ProviderType.EBillOfLadingProvider)
                .providerId(ProviderIdentifierType.WaveBL)
                .providerNetworkParticipantId(128)
                .requestorNetworkParticipantId(129)
                .requestType(RequestType.Register)
                .request(waveBLInttraRegisterRequest)
                .active(true)
                .createdBy("Admin")
                .lastModifiedBy("Admin")
                .status("SUBMITTED")
                .build();
        dao.insertProviderInvocation(invocation);
        WaveBLResponse waveBLResponse = WaveBLResponse.builder().errorCode(121).errorMessage("TestErrrorMeesage").exception("Test exception").build();
        invocation.setResponse(WaveBLInttraResponse.builder().waveBLResponse(waveBLResponse).build());
        invocation.setStatus("FAILED");
        dao.updateProviderInvocationResponse(invocation);

        ProviderInvocation invocationFromDB = dao.getProviderInvocationById(invocation.getId());
        Assert.assertNotNull(invocationFromDB);
        Assert.assertNotNull(invocationFromDB.getResponse());
        Assert.assertFalse(Strings.isNullOrEmpty(invocation.getErrorText()));
        Assert.assertEquals("FAILED", invocationFromDB.getStatus());
    }

    @Test
    public void getProviderInvocationById() {
        ProviderInvocation invocation = ProviderInvocation.builder()
                .providerType(ProviderType.EBillOfLadingProvider)
                .providerId(ProviderIdentifierType.TestProvider)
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