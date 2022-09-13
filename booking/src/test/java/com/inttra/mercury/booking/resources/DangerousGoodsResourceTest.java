package com.inttra.mercury.booking.resources;

import com.inttra.mercury.booking.dgs.DGSService;
import com.inttra.mercury.booking.model.DGSDetails;
import org.glassfish.jersey.message.internal.OutboundJaxrsResponse;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.shouldHaveThrown;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

public class DangerousGoodsResourceTest {

    private static DGSService dgsService;
    private static DangerousGoodsResource resource;

    @BeforeClass
    public static void setUp() {
        dgsService = mock(DGSService.class);
        resource = new DangerousGoodsResource(dgsService);
    }

    @Test
    public void testValidDGSFetch() {
        DGSDetails expected =
                DGSDetails.builder().id("1").undgNumber("1120").variant("a").properShippingName("BUTANOLS").build();
        when(dgsService.getDGSDetailsById("1120","a")).thenReturn(expected);
        DGSDetails actual = resource.getDGSDetails("1120","a");
        assertThat(actual).isNotNull().isEqualTo(expected);

        expected = DGSDetails.builder().id("1").undgNumber("1121").variant(null).properShippingName("BUTANOLS").build();
        when(dgsService.getDGSDetailsById("1121",null)).thenReturn(expected);
        actual = resource.getDGSDetails("1121",null);
        assertThat(actual).isNotNull().isEqualTo(expected);
    }

    @Test
    public void testInValidDGSFetch() {
        when(dgsService.getDGSDetailsById("1120","a")).thenReturn(null);
        try {
            resource.getDGSDetails("1120","a");
        } catch (WebApplicationException e) {
            assertThat(e).isNotNull().hasFieldOrPropertyWithValue("detailMessage", "HTTP 404 Not Found");
        }

        try {
            resource.getDGSDetails("0","a");
        } catch (WebApplicationException e) {
            assertThat(e).isNotNull().hasFieldOrPropertyWithValue("detailMessage", "HTTP 400 Bad Request");
        }

        try {
            resource.getDGSDetails(null,null);
        } catch (WebApplicationException e) {
            assertThat(e).isNotNull().hasFieldOrPropertyWithValue("detailMessage", "HTTP 400 Bad Request");
        }
    }
}
