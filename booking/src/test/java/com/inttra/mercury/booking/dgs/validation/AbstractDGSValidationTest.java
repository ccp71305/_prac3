package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.dgs.service.DGSService;
import com.inttra.mercury.booking.dgs.service.DGSServiceCacheImpl;
import com.inttra.mercury.booking.model.DGSDetails;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;

import java.util.Arrays;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AbstractDGSValidationTest {
    protected DGSRulesFactory factory;
    private DGSService dgsService;
    
    @BeforeEach
    public void setup(){
        dgsService = mock(DGSServiceCacheImpl.class);
        factory = new DGSRulesFactory(dgsService);
        DGSDetails details = DGSDetails.builder().technicalNameRequired(true).build();
        when(dgsService.searchDGS(Mockito.anyString())).thenReturn(Arrays.asList(details));
    }    
}
