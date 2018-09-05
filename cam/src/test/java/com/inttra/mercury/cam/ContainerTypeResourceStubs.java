package com.inttra.mercury.cam;

import com.github.tomakehurst.wiremock.stubbing.StubMapping;
import com.inttra.mercury.cam.core.model.ContainerType;

import javax.ws.rs.core.MediaType;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;

public class ContainerTypeResourceStubs {

    private final ContainerType containerType45G0 = ContainerType.builder()
                .typeCode("45G0")
                .groupCode("45GP")
                .shortDescription("40 High Cube (45G0)")
                .teu(2)
            .build();

    private final ContainerType containerType42R1 = ContainerType.builder()
                .typeCode("42R1")
                .groupCode("42RT")
                .shortDescription("40 Reefer (42R1)")
                .teu(2)
            .build();

    private final ContainerType containerType22U0 = ContainerType.builder()
                .typeCode("22U0")
                .groupCode("22UT")
                .shortDescription("20 Open Top (22U0)")
                .teu(1)
            .build();

    public List<StubMapping> getStubMappings() {
        return asList(
                get(urlPathEqualTo("/network/containertype"))
                        .withQueryParam("typeCode", equalTo("45G0"))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(containerType45G0)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),
                get(urlPathEqualTo("/network/containertype"))
                        .withQueryParam("typeCode", equalTo("42R1"))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(containerType42R1)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),
                get(urlPathEqualTo("/network/containertype"))
                        .withQueryParam("typeCode", equalTo("22U0"))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(containerType22U0)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build()
        );
    }
}
