package com.inttra.mercury.cam;

import com.github.tomakehurst.wiremock.stubbing.StubMapping;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationFunction;

import javax.ws.rs.core.MediaType;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;

public class GeographyResourceStubs {

    private static final String USNYC_UNLOCODE = "USNYC";
    private static final String CNNGB_UNLOCODE = "CNNGB";

    private Geography locationNY = Geography.builder()
            .locationId(1)
            .locationName("New York")
            .subdivisionName("NY")
            .countryName("United States")
            .countryId(100)
            .functions(singletonList(LocationFunction.builder()
                    .functionCode(LocationFunction.Code.SEAPORT)
                    .build()))
            .identifierAssociations(emptyList())
            .portsOfEquivalence(emptyList())
            .unLocode(USNYC_UNLOCODE)
            .build();

    private Geography locationNingboLishe = Geography.builder()
            .locationId(2)
            .locationName("Ningbo Lishe International Apt")
            .countryId(200)
            .functions(singletonList(LocationFunction.builder()
                    .functionCode(LocationFunction.Code.SEAPORT)
                    .build()))
            .identifierAssociations(emptyList())
            .portsOfEquivalence(emptyList())
            .unLocode(CNNGB_UNLOCODE)
            .build();

    public List<StubMapping> getStubMappings() {
        return asList(get(urlEqualTo("/network/reference/geography/search/1"))
                        .willReturn(aResponse()
                                .withBody(toJson(locationNY))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlEqualTo("/network/reference/geography/search/2"))
                        .willReturn(aResponse()
                                .withBody(toJson(locationNingboLishe))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlEqualTo("/network/reference/geography/" + USNYC_UNLOCODE))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(locationNY)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build(),

                get(urlEqualTo("/network/reference/geography/" + CNNGB_UNLOCODE))
                        .willReturn(aResponse()
                                .withBody(toJson(singletonList(locationNingboLishe)))
                                .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build()
        );
    }
}
