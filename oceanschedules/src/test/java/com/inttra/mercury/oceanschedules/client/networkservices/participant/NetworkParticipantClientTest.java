package com.inttra.mercury.oceanschedules.client.networkservices.participant;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierNetworkFunctionCode;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class NetworkParticipantClientTest {
    @Mocked
    ServiceDefinition participantServiceDefinition;

    @Mocked
    NetworkServiceClient networkServiceClient;

    @Mocked
    ServiceCache<String, List<CarrierData>> carrierDatasByFunctionCode;

    NetworkParticipantClient networkParticipantClient;
    List<CarrierData> voCarriers;
    List<CarrierData> nvoCarriers;

    @Before
    public void setUp() throws Exception {
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient);
        voCarriers = Arrays.asList(createCarrierData("1", "123456", "ABCD"));
        nvoCarriers = Arrays.asList(createCarrierData("2", "987654", "WXYZ"));
    }

    @Test
    public void getAllCarrierData() {
        new Expectations() {{
            carrierDatasByFunctionCode.getValue(CarrierNetworkFunctionCode.CARRIER_VO.getAttribute());
            result = voCarriers;
            carrierDatasByFunctionCode.getValue(CarrierNetworkFunctionCode.CARRIER_NVO.getAttribute());
            result = nvoCarriers;
        }};
        List<CarrierData> carrierDataList = networkParticipantClient.getAllCarrierData();
        assertEquals(2, carrierDataList.size());
    }

    @Test
    public void getCarrierDataByScacs() {
        new Expectations() {{
            carrierDatasByFunctionCode.getValue(CarrierNetworkFunctionCode.CARRIER_VO.getAttribute());
            result = voCarriers;
            carrierDatasByFunctionCode.getValue(CarrierNetworkFunctionCode.CARRIER_NVO.getAttribute());
            result = nvoCarriers;
        }};
        List<String> scacCodes = Arrays.asList("WXYZ");
        List<CarrierData> carrierDataList = networkParticipantClient.getCarrierDataByScacs(scacCodes);
        assertEquals(1, carrierDataList.size());
        assertEquals("WXYZ", carrierDataList.get(0).getScacCode());
    }

    private CarrierData createCarrierData(String id, String inttraCompanyId, String scac) {
        CarrierData carrierData = new CarrierData();
        carrierData.setId(Integer.valueOf(id));
        carrierData.setCarrierId(id);
        carrierData.setInttraCompanyId(inttraCompanyId);
        carrierData.setScacCode(scac);
        return carrierData;
    }

}