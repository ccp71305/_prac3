package com.inttra.mercury.cam.core.enricher;

import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CachingCountryToContinentService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class SeaportContinentEnricherTest {
    @Mock
    private CachingCountryToContinentService countryToContinentService;

    @InjectMocks
    private SeaportContinentEnricher seaportContinentEnricher;

    @Test
    public void shouldEnrichSeaportWithContinent() {
        //given
        Seaport seaport = Seaport.builder()
                .locationId(1)
                .unlocCode("unloc")
                .locationName("name")
                .countryId(100)
                .build();
        given(countryToContinentService.getContinentByCountry(100))
            .willReturn("AS");

        //when
        seaportContinentEnricher.enrich(seaport);

        //then
        assertThat(seaport.getContinent()).isEqualTo("AS");
        verify(countryToContinentService).getContinentByCountry(100);
    }

    @Test
    public void shouldSkipNullSeaport() {
        //given
        //when
        seaportContinentEnricher.enrich((Seaport)null);

        //then
        verifyZeroInteractions(countryToContinentService);
    }

}
