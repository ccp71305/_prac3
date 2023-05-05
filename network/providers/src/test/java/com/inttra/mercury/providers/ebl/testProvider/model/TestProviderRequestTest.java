package com.inttra.mercury.providers.ebl.testProvider.model;


import com.inttra.mercury.providers.common.model.ProviderRequest;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Test;

public class TestProviderRequestTest {
    @Test
    public void testRequest() {
        ProviderRequest providerRequest = TestProviderRequest.builder().firstName("John").lastName("Smith").country("USA").build();
        providerRequest.setMessageIdentifier("EBillOfLadingProvider|TestProvider|Register|Request");
        providerRequest.setProviderNetworkParticipantId(19289);
        String jsonString = JsonSupport.toJsonString(providerRequest);
        System.out.println(jsonString);

        TestProviderRequest deserializedObj3 = JsonSupport.fromJson(jsonString, TestProviderRequest.class);
        System.out.println(deserializedObj3.getProviderNetworkParticipantId());
        System.out.println(deserializedObj3.getMessageIdentifier());

        ProviderRequest deserializedObj = JsonSupport.fromJson(jsonString, ProviderRequest.class);
        ProviderRequest deserializedObj2 = JsonSupport.fromJson(jsonString, TestProviderRequest.class);

    }
}