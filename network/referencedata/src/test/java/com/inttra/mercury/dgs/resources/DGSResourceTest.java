package com.inttra.mercury.dgs.resources;

import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.service.DGSService;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DGSResourceTest {
    private static final String SEARCH_STRING = "UNDG_OR_NAME";
    private DGSService dgsService;
    private DGSResource instance;

    @Before
    public void before() {
        dgsService = mock(DGSService.class);
        instance = new DGSResource(dgsService);
        when(dgsService.searchDGS(SEARCH_STRING)).thenReturn(getDGSDetails());
        when(dgsService.getDGSByUndgNumberAndVariant("1","a")).thenReturn(getDGSDetails().get(0));
        when(dgsService.getDGSByUndgNumberAndVariant("20000",null)).thenReturn(null);
    }

    @Test
    public void testSearchDGS() {
        List<DGSDetails> results = instance.searchDGS(SEARCH_STRING);
        assertThat(results).isNotNull();
        assertThat(results.size()).isEqualTo(2);
    }

    @Test
    public void testSearchDGS_InvalidInput() {
        try {
            instance.searchDGS(null);
        } catch (WebApplicationException wae) {
            assertThat(wae).isNotNull();
            assertThat(wae.getResponse().getStatus()).isEqualTo(Response.Status.BAD_REQUEST.getStatusCode());
        }
    }

    @Test
    public void testFetchValidDGS() {
        DGSDetails details = instance.getDGSDetails("1","a");
        assertThat(details).isNotNull();
    }

    @Test(expected = WebApplicationException.class)
    public void testFetchInValidDGS() {
        instance.getDGSDetails("20000",null);
    }

    private List<DGSDetails> getDGSDetails() {
        List<DGSDetails> result = new ArrayList<>();
        result.add(DGSDetails.builder().undgNumber("0123").properShippingName("IGNITER").build());
        result.add(DGSDetails.builder().undgNumber("1234").properShippingName("AEROSOL").build());
        return result;
    }
}
