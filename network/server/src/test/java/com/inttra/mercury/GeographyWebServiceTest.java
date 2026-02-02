package com.inttra.mercury;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.LocationResource;
import com.inttra.mercury.geography.resources.SubdivisionResource;
import com.inttra.mercury.geography.services.CountrySearchService;
import com.inttra.mercury.model.Aka;
import io.dropwizard.testing.junit5.DropwizardExtensionsSupport;
import io.dropwizard.testing.junit5.ResourceExtension;
import org.junit.Assert;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;


/**
 * Unit Test for Geography Service
 */
@ExtendWith(DropwizardExtensionsSupport.class)
public class GeographyWebServiceTest {

    private static final CountryDao mockCountryDao = Mockito.mock(CountryDao.class);
    private static final LocationDao mockLocationDao = Mockito.mock(LocationDao.class);
    private static final SubdivisionDao mockSubdivisionDao = Mockito.mock(SubdivisionDao.class);
    private static final CountrySearchService mockCountrySearchService = Mockito.mock(CountrySearchService.class);

    private static final ResourceExtension resources = ResourceExtension.builder()
            .addResource(new CountryResource(mockCountryDao, mockCountrySearchService))
            .addResource(new LocationResource(mockLocationDao))
            .addResource(new SubdivisionResource(mockSubdivisionDao))
            .build();

    private final Country expectedCountryResult = Country.builder()
            .status("My Status")
            .id(1)
            .identifiers(ImmutableList.<GeographyIdentifier<CountryIdentifierType>>of())
            .aka(ImmutableList.<Aka>of())
            .standardName("I'm Henry the Eighth, I am").build();
    private final Location expectedLocationResult = Location.builder()
            .status("My Status")
            .id(1)
            .countryReference(1)
            .subdivisionReference(1)
            .identifiers(ImmutableList.<GeographyIdentifier<LocationIdentifierType>>of())
            .functions(ImmutableList.<LocationFunction>of())
            .aka(ImmutableList.<Aka>of())
            .standardName("Henry the Eighth, I am, I am").build();
    private final Subdivision expectedSubdivisionResult = Subdivision.builder()
            .status("My Status")
            .id(1)
            .countryReference(1)
            .identifiers(ImmutableList.<GeographyIdentifier<SubdivisionIdentifierType>>of())
            .aka(ImmutableList.<Aka>of())
            .standardName("I got married to the widow next door").build();

    @BeforeEach
    public void setUp() throws Exception {
        Mockito.when(mockCountryDao.getCountryById(ArgumentMatchers.eq(1)))
                .thenReturn(expectedCountryResult);
        Mockito.when(mockLocationDao.getLocationById(ArgumentMatchers.eq(1)))
                .thenReturn(expectedLocationResult);
        Mockito.when(mockSubdivisionDao.getSubdivisionById(1))
                .thenReturn(expectedSubdivisionResult);
    }

    @AfterEach
    public void tearDown() {
        Mockito.reset(mockLocationDao);
    }

    @Test
    public void testGetCountry() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a Location.
        final Country result = resources
                .target(String.format("/reference/country/%s", 1))
                .request()
                .get(Country.class);

        Assert.assertEquals(expectedCountryResult, result);
    }

    @Test
    public void testGetLocation() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a Location.
        final Location result = resources
                .target(String.format("/reference/location/%s", 1))
                .request()
                .get(Location.class);

        Assert.assertEquals(expectedLocationResult, result);
    }

    @Test
    public void testGetSubdivision() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a Location.
        final Subdivision result = resources
                .target(String.format("/reference/subdivision/%s", 1))
                .request()
                .get(Subdivision.class);

        Assert.assertEquals(expectedSubdivisionResult, result);
    }
}