package com.inttra.mercury.booking.resources;

import com.inttra.mercury.booking.dgs.resource.DangerousGoodsResource;
import com.inttra.mercury.booking.dgs.service.DGSService;
import com.inttra.mercury.booking.model.DGSDetails;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
        when(dgsService.getDGSDetailsByUndgNumberAndVariant("1120", "a")).thenReturn(expected);
        DGSDetails actual = resource.getDGSDetails("1120", "a");
        assertThat(actual).isNotNull().isEqualTo(expected);

        expected = DGSDetails.builder().id("1").undgNumber("1121").variant(null).properShippingName("BUTANOLS").build();
        when(dgsService.getDGSDetailsByUndgNumberAndVariant("1121", null)).thenReturn(expected);
        actual = resource.getDGSDetails("1121", null);
        assertThat(actual).isNotNull().isEqualTo(expected);
    }

    @Test
    public void testInValidDGSFetch() {
        when(dgsService.getDGSDetailsByUndgNumberAndVariant("1120", "a")).thenReturn(null);
        try {
            resource.getDGSDetails("1120", "a");
        } catch (WebApplicationException e) {
            Assert.assertNotNull(e);
            Assert.assertEquals("HTTP 404 Not Found", e.getMessage());
        }

        try {
            resource.getDGSDetails("0", "a");
        } catch (WebApplicationException e) {
            Assert.assertNotNull(e);
            Assert.assertEquals("HTTP 400 Bad Request", e.getMessage());
        }

        try {
            resource.getDGSDetails(null, null);
        } catch (WebApplicationException e) {
            Assert.assertNotNull(e);
            Assert.assertEquals("HTTP 400 Bad Request", e.getMessage());
        }
    }
}
