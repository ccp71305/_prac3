package com.inttra.mercury.vas.resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.vas.TestUtil;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import com.inttra.mercury.vas.service.VesslVisibilityClientService;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.security.Principal;
import java.util.UUID;

import static org.mockito.Mockito.*;

@Category(IntegrationTest.class)
public class RealTimeVesselVisibilityResourceTest {

    private static final VesslVisibilityClientService vesslVisibilityClientService =
            mock(VesslVisibilityClientService.class);
    private static RealTimeVesselVisibilityResource resource;
    private static SecurityContext context;

    @BeforeClass
    public static void before() throws IOException {
        resource = new RealTimeVesselVisibilityResource(vesslVisibilityClientService);
        context = new SecurityContext() {
            @Override
            public Principal getUserPrincipal() {
                return new InttraPrincipal();
            }

            @Override
            public boolean isUserInRole(String s) {
                return false;
            }

            @Override
            public boolean isSecure() {
                return false;
            }

            @Override
            public String getAuthenticationScheme() {
                return null;
            }
        };
    }

    private static void preparContractMocks() {
        PartyResponse successPartyResponse =
                PartyResponse.builder().error(null)
                        .carrierUniqueResponseId(UUID.randomUUID().toString())
                        .contractOrTariffNumber("CONTRACT123")
                        .contractPartyIdentificator("xyz-1234")
                        .contractPartyShortName("ABCD")
                        .validityOfContract("2021-12-12")
                        .build();

        PartyResponse partyFailedResponse =
                PartyResponse.builder().error(ErrorResponse.builder()
                                .statusCode(400)
                                .detail("Bad Request")
                                .reasonPhrase("Invalid Inputs")
                                .build())

                        .build();
        when(vesslVisibilityClientService.getContractParties(eq("HLCU"), eq("CONTRACT123"),
                any(InttraPrincipal.class))).thenReturn(successPartyResponse);

        when(vesslVisibilityClientService.getContractParties(eq("HLCU"), eq("CONTRACT1234"),
                any(InttraPrincipal.class))).thenReturn(partyFailedResponse);
    }

    @Test
    public void testGetContract() {

        preparContractMocks();

        PartyResponse partyResponse = resource.getContractParties(context, "CONTRACT123", "HLCU");
        Assert.assertNotNull(partyResponse);
        Assert.assertEquals("xyz-1234", partyResponse.getContractPartyIdentificator());
        Assert.assertEquals("2021-12-12", partyResponse.getValidityOfContract());
        Assert.assertNull(partyResponse.getError());
        verify(vesslVisibilityClientService, times(1)).getContractParties("HLCU", "CONTRACT123",
                (InttraPrincipal) context.getUserPrincipal());

        partyResponse = resource.getContractParties(context, "CONTRACT1234", "HLCU");
        Assert.assertNotNull(partyResponse);
        Assert.assertNotNull(partyResponse.getError());
        Assert.assertEquals("Bad Request", partyResponse.getError().getDetail());
        Assert.assertEquals("Invalid Inputs", partyResponse.getError().getReasonPhrase());
        verify(vesslVisibilityClientService, times(1)).getContractParties("HLCU", "CONTRACT1234",
                (InttraPrincipal) context.getUserPrincipal());
    }

    @Test
    public void testSearchSchedules() {
        Assert.assertNull(resource.searchSchedules(context, null));
        RoutingsResponse response = TestUtil.getJsonResource("RoutingResponse.json",
                new TypeReference<RoutingsResponse>() {
                });
        RoutingsRequest request = TestUtil.getJsonResource("RoutingRequest.json",
                new TypeReference<RoutingsRequest>() {
                });
        when(vesslVisibilityClientService.getRoutings(request, (InttraPrincipal) context.getUserPrincipal())).thenReturn(response);

        RoutingsResponse resourceResponse = resource.searchSchedules(context, request);
        Assert.assertNotNull(resourceResponse);
        Assert.assertEquals(response, resourceResponse);
        verify(vesslVisibilityClientService, times(1)).getRoutings(request,
                (InttraPrincipal) context.getUserPrincipal());
    }
}
