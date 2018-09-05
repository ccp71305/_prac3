package com.inttra.mercury.cam;

import com.github.tomakehurst.wiremock.stubbing.StubMapping;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.TradeLane;

import javax.ws.rs.core.MediaType;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matching;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;

public class CarrierServiceResourceStubs {

    public static final int MAERSK_SERVICE_ID = 242;
    public static final Integer MAERSK_PARTICIPANT_ID = 120;
    public static final String MAERSK_SERVICE_NAME = "Amazonia Caribbean Express - Southbound";
    public static final String CMA_SERVICE_NAME = "AAX ANL";
    public static final Integer CMA_PARTICIPANT_ID = 124;
    public static final String MAERSK_TRADE_LANE = "AS-OC";
    public static final Integer PORT_OF_LOAD = 1;
    public static final Integer PORT_OF_DISCHARGE = 2;

    public List<StubMapping> getStubMappings() {
        CarrierService maerskService = new CarrierService();
        maerskService.setId(MAERSK_SERVICE_ID);
        maerskService.setCarrierParticipantId(MAERSK_PARTICIPANT_ID);
        maerskService.setName(MAERSK_SERVICE_NAME);

        CarrierService cmaService = new CarrierService();
        cmaService.setCarrierParticipantId(CMA_PARTICIPANT_ID);
        cmaService.setName(CMA_SERVICE_NAME);

        CarrierServicePort carrierServicePort1 = new CarrierServicePort(MAERSK_SERVICE_ID, 1);
        CarrierServicePort carrierServicePort2 = new CarrierServicePort(MAERSK_SERVICE_ID, 2);
        maerskService.setPorts(asList(carrierServicePort1, carrierServicePort2));

        return asList(
                get(urlEqualTo("/network/carrier/service/" + MAERSK_SERVICE_ID))
                        .willReturn(aResponse()
                                .withBody(toJson(maerskService))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/carrier/service/" + MAERSK_SERVICE_ID + "/ports"))
                        .withQueryParam("polByTradeLane", equalTo(MAERSK_TRADE_LANE))
                        .willReturn(aResponse()
                                .withBody(toJson(asList(
                                        new CarrierServicePort(MAERSK_SERVICE_ID, 1),
                                        new CarrierServicePort(MAERSK_SERVICE_ID, 2))))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/carrier/service/"))
                        .withQueryParam("participantid", equalTo(CMA_PARTICIPANT_ID.toString()))
                        .withQueryParam("name", equalTo(CMA_SERVICE_NAME))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(cmaService)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/carrier/service/"))
                        .withQueryParam("participantid", equalTo(MAERSK_PARTICIPANT_ID.toString()))
                        .withQueryParam("name", equalTo(MAERSK_SERVICE_NAME))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(maerskService)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/carrier/service/"))
                        .withQueryParam("participantid", equalTo(MAERSK_PARTICIPANT_ID.toString()))
                        .withQueryParam("load", equalTo(PORT_OF_LOAD.toString()))
                        .withQueryParam("discharge", equalTo(PORT_OF_DISCHARGE.toString()))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(maerskService)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/tradelanes/matching/" + MAERSK_SERVICE_ID))
                        .withQueryParam("pol", matching(".*"))
                        .willReturn(aResponse()
                                .withBody(toJson(new TradeLane(MAERSK_TRADE_LANE, "Asia - Oceania")))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlEqualTo("/network/continents/countries"))
                        .willReturn(aResponse()
                                .withBody("[]")
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build()
        );
    }
}
