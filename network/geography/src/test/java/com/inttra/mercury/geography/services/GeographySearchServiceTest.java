package com.inttra.mercury.geography.services;


import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.persistence.GeographyDao;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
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
        LocationFunction seaportFunction = LocationFunction.builder()
                .functionCode(GeographySearchService.SEAPORT_FUNCTION)
                .build();
        given(geographyDao.getAll()).willReturn(Arrays.asList(
                new Geography(1, "Location1", "SubCd", "Sub", 10, null, "CountryCd", "Country", "UNLOC", null, null, null, null, null, Boolean.FALSE, 0, 0, null, null, null, null, null, null, null, null),
                new Geography(2, "Location2", "SubCd", "Sub", 10, null, "CountryCd", "Country", "UNLOC", null, null, null, null, null, Boolean.FALSE, 0, 0, null, null, null, null, null, null, null, null),
                new Geography(3, "Location3", "SubCd", "Sub", 10, null, "CountryCd", "Country", "UNLOC", null, null, null, null, null, Boolean.FALSE, 0, 0, null, null, null, null, null, null, null, null),
                new Geography(10, "WaterPort1", "SubCd", "Sub", 10, null, "CountryCd", "Country", "UNLOC", null, null, null, Collections.singletonList(seaportFunction), null, Boolean.FALSE, 0, 0, null, null, null, null, null, null, null, null),
                new Geography(20, "WaterPort2", "SubCd", "Sub", 10, null, "CountryCd", "Country", "UNLOC", null, null, null, Collections.singletonList(seaportFunction), null, Boolean.FALSE, 0, 0, null, null, null, null, null, null, null, null)
        ));
        geographySearchService = new GeographySearchService(geographyDao);

    }

    @Test
    public void shouldInitIndexes() throws Exception {
        // when created
        verify(geographyDao).getAll();
    }

    @Test
    public void shouldPerformSearchWithNoFunction() {
        //when
        List<Geography> geographies = geographySearchService.search("Location", false, null);

        //then
        assertThat(geographies).isNotEmpty().hasSize(3);
    }

    @Test
    public void shouldPerformSearchBySeaports() {
        //when
        List<Geography> geographies = geographySearchService.search("Water", true, null);

        //then
        assertThat(geographies).isNotEmpty().hasSize(2);
    }
}
