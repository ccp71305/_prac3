package com.inttra.mercury.dgs.resources;

import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.persistence.DGSDao;
import com.inttra.mercury.dgs.service.DGSService;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DGSResourceTest {
    private DGSService dgsService;
    private DGSResource instance;
    private static final String SEARCH_STRING = "UNDG_OR_NAME";
    
    @Before
    public void before(){
        dgsService = mock(DGSService.class);
        instance = new DGSResource(dgsService);
        when(dgsService.searchDGS(SEARCH_STRING)).thenReturn(getDGSDetails());
    }
    
    @Test
    public void testSearchDGS(){
        List<DGSDetails> results = instance.searchDGS(SEARCH_STRING);
        assertThat(results).isNotNull();
        assertThat(results.size()).isEqualTo(2);
    }
    
    @Test
    public void testSearchDGS_InvalidInput(){
        try {
            List<DGSDetails> results = instance.searchDGS(null);
        }catch(WebApplicationException wae){
            assertThat(wae).isNotNull();
            assertThat(wae.getResponse().getStatus()).isEqualTo(Response.Status.BAD_REQUEST.getStatusCode());            
        }
    }
    
    private List<DGSDetails> getDGSDetails(){
        List<DGSDetails> result = new ArrayList<>();
        result.add(DGSDetails.builder().undgNumber("0123").properShippingName("IGNITER").build());
        result.add(DGSDetails.builder().undgNumber("1234").properShippingName("AEROSOL").build());        
        return result;
    }
}
