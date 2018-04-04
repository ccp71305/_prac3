package com.inttra.mercury.cam;

import com.github.tomakehurst.wiremock.stubbing.StubMapping;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.NetworkParticipant;

import javax.ws.rs.core.MediaType;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.CMA_PARTICIPANT_ID;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;

public class NetworkParticipantResourceStubs {

    public static final Integer GLOBAL_PARTICIPANT_ID = 190;
    public static final Integer PARTICIPANT_2_ID = 101;
    public static final Integer INTTRA_ID = 100;
    public static final String CUSTOMER_1_NAME = "INTTRA";
    public static final Integer JAS_INTTRA_ID = 834286;
    public static final Integer MAERSK_INTTRA_ID = 800000;
    public static final String MAERSK_SCAC = "MAEU";
    public static final String CMA_SCAC = "CMDU";
    public static final Integer COMPANY_ID = 123;

    public List<StubMapping> getStubMappings() {

        NetworkParticipant inttraParticipant = new NetworkParticipant(INTTRA_ID, CUSTOMER_1_NAME, null, "companyid", GLOBAL_PARTICIPANT_ID, emptyList());
        NetworkParticipant jasParticipant = new NetworkParticipant(PARTICIPANT_2_ID, "JAZ", JAS_INTTRA_ID, null, GLOBAL_PARTICIPANT_ID, emptyList());
        NetworkParticipant maerskParticipant = new NetworkParticipant(MAERSK_PARTICIPANT_ID, "MAERSK LINE", MAERSK_PARTICIPANT_ID, MAERSK_SCAC, GLOBAL_PARTICIPANT_ID, emptyList());
        NetworkParticipant cmaParticipant = new NetworkParticipant(CMA_PARTICIPANT_ID, "CMA CGM", null, null, null, emptyList());

        NetworkParticipant globalNetworkParticipant = new NetworkParticipant();
        globalNetworkParticipant.setId(GLOBAL_PARTICIPANT_ID);
        globalNetworkParticipant.setName("TEST me");

        ContainerType containerType42R1 = new ContainerType("42R1", 40, 8.5f, "40 Reefer", 1, "", 2);
        ContainerType containerType22U0 = new ContainerType("22U0", 20, 8.5f, "20 Open Top", 0, "22U1", 1);
        ContainerType containerType45G0 = new ContainerType("45G0", 40, 9.5f, "40 High Cube", 0, "45G0", 2);

        return asList(
                get(urlEqualTo("/network/reference/participants/" + INTTRA_ID))
                        .willReturn(aResponse()
                                .withBody(toJson(inttraParticipant))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlEqualTo("/network/reference/participants/" + PARTICIPANT_2_ID))
                        .willReturn(aResponse()
                                .withBody(toJson(jasParticipant))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlEqualTo("/network/reference/participants/" + MAERSK_PARTICIPANT_ID))
                        .willReturn(aResponse()
                                .withBody(toJson(maerskParticipant))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlEqualTo("/network/reference/participants/" + GLOBAL_PARTICIPANT_ID))
                        .willReturn(aResponse()
                                .withBody(toJson(jasParticipant))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/reference/participants"))
                        .withQueryParam("inttraCompanyId", equalTo(COMPANY_ID.toString()))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(globalNetworkParticipant)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/reference/participants"))
                        .withQueryParam("inttraCompanyId", equalTo(MAERSK_PARTICIPANT_ID.toString()))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(maerskParticipant)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/reference/participants"))
                        .withQueryParam("inttraCompanyId", equalTo(JAS_INTTRA_ID.toString()))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(jasParticipant)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/reference/participants"))
                        .withQueryParam("inttraCompanyId", equalTo(MAERSK_INTTRA_ID.toString()))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(maerskParticipant)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/reference/participants"))
                        .withQueryParam("scacCode", equalTo(CMA_SCAC))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(cmaParticipant)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/reference/participants"))
                        .withQueryParam("scacCode", equalTo(MAERSK_SCAC))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(maerskParticipant)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/reference/participants"))
                        .withQueryParam("globalParentId", equalTo(GLOBAL_PARTICIPANT_ID.toString()))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(jasParticipant)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/containertype/all"))
                        .willReturn(aResponse()
                                .withBody(toJson(asList(containerType42R1, containerType22U0, containerType45G0)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/connections/verify"))
                        .withQueryParam("globalParticipantId", equalTo(GLOBAL_PARTICIPANT_ID.toString()))
                        .withQueryParam("module", equalTo("ContainerAllocationManagement"))
                        .withQueryParam("type", equalTo("carrier"))
                        .withQueryParam("targetId", equalTo(CMA_PARTICIPANT_ID.toString()))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonMap(CMA_PARTICIPANT_ID, true)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlPathEqualTo("/network/connections/verify"))
                        .withQueryParam("globalParticipantId", equalTo(GLOBAL_PARTICIPANT_ID.toString()))
                        .withQueryParam("module", equalTo("ContainerAllocationManagement"))
                        .withQueryParam("type", equalTo("carrier"))
                        .withQueryParam("targetId", equalTo(MAERSK_PARTICIPANT_ID.toString()))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonMap(MAERSK_PARTICIPANT_ID, true)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build()
        );
    }
}
