package com.inttra.mercury.geography.resources;


import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.model.Identifier;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.mockito.invocation.InvocationOnMock;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.Assert.*;

public class GeographyResourceTest {
    private static final GeographyDao geographyDao = mock(GeographyDao.class);

    List<Geography> answer(InvocationOnMock invocation) {
        int i = 0;
        return geodata.stream()
                .map(s -> Geography.builder()
                .countryName(s[0])
                .subdivisionName(s[1])
                .locationName(s[2])
                .identifiers(
                        Collections.singletonList(Identifier.<LocationIdentifierType>builder()
                                .value(s[3]).type(LocationIdentifierType.ISO3166Alpha5).build())
                ).build())
                .collect(Collectors.toList());
    }

    List<String[]> geodata = Arrays.asList(new String[][] {
            {"Seven Kingdoms", "Westeros", "King's Landing", "KL"},
            {"Seven Kingdoms", "Westeros", "Dorne", "DN"},
            {"Seven Kingdoms", "Westeros", "Winterfell", "WF"},
            {"Seven Kingdoms", "Westeros", "Eyrie", "EY"},
            {"Seven Kingdoms", "Westeros", "Harrenhall", "HA"},
            {"Seven Kingdoms", "Westeros", "Storm's End", "SE"},
            {"Seven Kingdoms", "Westeros", "HighgardenWF", "HG"},
    });

    @Test
    public void testSearch() throws Exception {
        when(geographyDao.getAll()).thenAnswer(this::answer);
        GeographyResource resource = new GeographyResource(geographyDao);

        //TODO: better way of waiting for the geo cache to load (as of now loading just teh mocked data to cache)
        Thread.sleep(500);

        List<Geography> geos = resource.search("est");
        assertEquals(geodata.size(), geos.size());

        // Case Insensitive
        geos = resource.search("EST");
        assertEquals(geodata.size(), geos.size());

        geos = resource.search("esT");
        assertEquals(geodata.size(), geos.size());

        // Subset
        geos = resource.search("kl");
        assertEquals( 1, geos.size());

        // Across Fields
        geos = resource.search("wf");
        assertEquals(2, geos.size());
    }



}
