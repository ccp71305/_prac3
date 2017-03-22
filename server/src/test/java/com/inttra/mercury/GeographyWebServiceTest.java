package com.inttra.mercury;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.location.LocationFunction;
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
import org.junit.*;
import org.mockito.Matchers;
import org.mockito.Mockito;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.*;


/**
 * Unit Test for Geography Service
 */
public class GeographyWebServiceTest {

    private static final ICountryDao mockCountryDao = Mockito.mock(CountryDaoImpl.class);
    private static final ILocationDao mockLocationDao = Mockito.mock(LocationDaoImpl.class);
    private static final ISubdivisionDao mockSubdivisionDao = Mockito.mock(SubdivisionDaoImpl.class);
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
            .setAka(ImmutableList.<Aka>of())
            .setStandardName("I'm Henry the Eighth, I am");
    private final Location expectedLocationResult = (Location) new Location()
            .setStatus("My Status")
            .setId(SAMPLE_UUID_STRING)
            .setCountryReference(UUID.randomUUID().toString())
            .setSubdivisionReference(UUID.randomUUID().toString())
            .setIdentifiers(ImmutableList.<Identifier<LocationIdentifierType>>of())
            .setFunctions(ImmutableList.<LocationFunction>of())
            .setAka(ImmutableList.<Aka>of())
            .setStandardName("Henry the Eighth, I am, I am");
    private final Subdivision expectedSubdivisionResult = (Subdivision) new Subdivision()
            .setStatus("My Status")
            .setId(SAMPLE_UUID_STRING)
            .setCountryReference(UUID.randomUUID().toString())
            .setIdentifiers(ImmutableList.<Identifier<SubdivisionIdentifierType>>of())
            .setAka(ImmutableList.<Aka>of())
            .setStandardName("I got married to the widow next door");

    @Before
    public void setUp() throws Exception {
        Mockito.when(mockCountryDao.getCountryById(Matchers.eq(SAMPLE_UUID_STRING)))
                .thenReturn(expectedCountryResult);
        Mockito.when(mockLocationDao.getLocationById(Matchers.eq(SAMPLE_UUID.toString())))
                .thenReturn(expectedLocationResult);
        Mockito.when(mockSubdivisionDao.getSubdivisionById(Matchers.eq(SAMPLE_UUID_STRING)))
                .thenReturn(expectedSubdivisionResult);
    }

    @After
    public void tearDown() {
        Mockito.reset(mockLocationDao);
    }

    @Test
    public void testGetCountry() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a Location.
        final Country result = resources
                .client()
                .target(String.format("/network/reference/country/%s", SAMPLE_UUID_STRING))
                .request()
                .get(Country.class);

        Assert.assertEquals(expectedCountryResult, result);
    }

    @Test
    public void testGetLocation() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a Location.
        final Location result = resources
                .client()
                .target(String.format("/network/reference/location/%s", SAMPLE_UUID_STRING))
                .request()
                .get(Location.class);

        Assert.assertEquals(expectedLocationResult, result);
    }

    @Test
    public void testGetSubdivision() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a Location.
        final Subdivision result = resources
                .client()
                .target(String.format("/network/reference/subdivision/%s", SAMPLE_UUID_STRING))
                .request()
                .get(Subdivision.class);

        Assert.assertEquals(expectedSubdivisionResult, result);
    }
}