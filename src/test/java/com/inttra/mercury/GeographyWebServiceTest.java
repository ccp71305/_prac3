package com.inttra.mercury;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.model.FunctionOrAka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.location.LocationIdentifierType;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionIdentifierType;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.persistence.ILocationDao;
import com.inttra.mercury.persistence.ISubdivisionDao;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.impl.CountryResource;
import com.inttra.mercury.resources.impl.LocationResource;
import com.inttra.mercury.resources.impl.SubdivisionResource;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.*;


/**
 * Unit Test for Geography Service
 */
public class GeographyWebServiceTest {

    private static final ICountryDao mockCountryDao = mock(CountryDaoImpl.class);
    private static final ILocationDao mockLocationDao = mock(LocationDaoImpl.class);
    private static final ISubdivisionDao mockSubdivisionDao = mock(SubdivisionDaoImpl.class);
    @ClassRule
    public static final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new CountryResource(mockCountryDao))
            .addResource(new LocationResource(mockLocationDao))
            .addResource(new SubdivisionResource(mockSubdivisionDao))
            .build();
    private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";
    private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
    private final Country expectedCountryResult = (Country) new Country()
            .setStatus("My Status")
            .setId(SAMPLE_UUID_STRING)
            .setIdentifiers(ImmutableList.<Identifier<CountryIdentifierType>>of())
            .setFunctions(ImmutableList.<FunctionOrAka>of())
            .setAka(ImmutableList.<FunctionOrAka>of())
            .setStandardName("I'm Henry the Eighth, I am");
    private final Location expectedLocationResult = (Location) new Location()
            .setStatus("My Status")
            .setId(SAMPLE_UUID_STRING)
            .setCountryReference(UUID.randomUUID().toString())
            .setSubdivisionReference(UUID.randomUUID().toString())
            .setIdentifiers(ImmutableList.<Identifier<LocationIdentifierType>>of())
            .setFunctions(ImmutableList.<FunctionOrAka>of())
            .setAka(ImmutableList.<FunctionOrAka>of())
            .setStandardName("Henry the Eighth, I am, I am");
    private final Subdivision expectedSubdivisionResult = (Subdivision) new Subdivision()
            .setStatus("My Status")
            .setId(SAMPLE_UUID_STRING)
            .setCountryReference(UUID.randomUUID().toString())
            .setIdentifiers(ImmutableList.<Identifier<SubdivisionIdentifierType>>of())
            .setFunctions(ImmutableList.<FunctionOrAka>of())
            .setAka(ImmutableList.<FunctionOrAka>of())
            .setStandardName("I got married to the widow next door");

    @Before
    public void setUp() throws Exception {
        when(mockCountryDao.getCountryById(eq(SAMPLE_UUID_STRING)))
                .thenReturn(expectedCountryResult);
        when(mockLocationDao.getLocationById(eq(SAMPLE_UUID.toString())))
                .thenReturn(expectedLocationResult);
        when(mockSubdivisionDao.getSubdivisionById(eq(SAMPLE_UUID_STRING)))
                .thenReturn(expectedSubdivisionResult);
    }

    @After
    public void tearDown() {
        reset(mockLocationDao);
    }

    @Test
    public void testGetCountry() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a Location.
        final Country result = resources
                .client()
                .target(String.format("/network/reference/countries/%s", SAMPLE_UUID_STRING))
                .request()
                .get(Country.class);

        assertEquals(expectedCountryResult, result);
    }

    @Test
    public void testGetLocation() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a Location.
        final Location result = resources
                .client()
                .target(String.format("/network/reference/locations/%s", SAMPLE_UUID_STRING))
                .request()
                .get(Location.class);

        assertEquals(expectedLocationResult, result);
    }

    @Test
    public void testGetSubdivision() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a Location.
        final Subdivision result = resources
                .client()
                .target(String.format("/network/reference/subdivisions/%s", SAMPLE_UUID_STRING))
                .request()
                .get(Subdivision.class);

        assertEquals(expectedSubdivisionResult, result);
    }
}