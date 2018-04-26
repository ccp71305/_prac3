package com.inttra.mercury.geography.services;


import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class GeographySearchServiceTest {
    private GeographyDao geographyDao;
    private GeographySearchService geographySearchService;

    @Before
    public void setUp() throws IOException {
        geographyDao = mock(GeographyDao.class);
        given(geographyDao.getAll()).willReturn(Arrays.asList(
                new Geography(1, "Location1", "SubCd", "Sub", 10, "CountryCd", "Country", "UNLOC", null, null, null, null, null),
                new Geography(2, "Location2",  "SubCd", "Sub", 10, "CountryCd", "Country", "UNLOC", null, null, null, null, null),
                new Geography(3, "Location3", "SubCd", "Sub", 10, "CountryCd", "Country", "UNLOC", null, null, null, null, null)
        ));
        given(geographyDao.getAllByFunction(GeographySearchService.SEAPORT_FUNCTION)).willReturn(Arrays.asList(
                new Geography(10, "WaterPort1", "SubCd", "Sub", 10, "CountryCd", "Country",  "UNLOC", null, null, null, null, null),
                new Geography(20, "WaterPort2", "SubCd", "Sub", 10, "CountryCd", "Country", "UNLOC", null, null, null, null, null)
        ));
        geographySearchService = new GeographySearchService(geographyDao);

    }

    @Test
    public void shouldInitIndexes() throws Exception {
        // when created
        verify(geographyDao).getAll();
        verify(geographyDao).getAllByFunction(GeographySearchService.SEAPORT_FUNCTION);
    }

    @Test
    public void shouldPerformSearchWithNoFunction() throws IOException {
        //when
        List<Geography> geographies = geographySearchService.search("Location", false);

        //then
        assertThat(geographies).isNotEmpty().hasSize(3);
    }

    @Test
    public void shouldPerformSearchBySeaports() throws IOException {
        //when
        List<Geography> geographies = geographySearchService.search("Water", true);

        //then
        assertThat(geographies).isNotEmpty().hasSize(2);
    }
}
