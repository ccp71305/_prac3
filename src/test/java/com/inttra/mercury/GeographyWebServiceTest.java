package com.inttra.mercury;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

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
import java.util.UUID;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;


public class GeographyWebServiceTest {

  private static final ICountryDao mockCountryDao = mock(CountryDaoImpl.class);
  private static final ILocationDao mockLocationDao = mock(LocationDaoImpl.class);
  private static final ISubdivisionDao mockSubdivisionDao = mock(SubdivisionDaoImpl.class);

  private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";

  private Country expectedCountryResult;
  private Location expectedLocationResult;
  private Subdivision expectedSubdivisionResult;

  @ClassRule
  public static final ResourceTestRule resources = ResourceTestRule.builder()
      .addResource(new CountryResource(mockCountryDao))
      .addResource(new LocationResource(mockLocationDao))
      .addResource(new SubdivisionResource(mockSubdivisionDao))
      .build();

  @Before
  public void setUp() throws Exception {
    expectedCountryResult = (Country) new Country();
    expectedCountryResult.setStatus("My Status");
    expectedCountryResult.setId(SAMPLE_UUID_STRING);
    expectedCountryResult.setIdentifiers(ImmutableList.<Identifier<CountryIdentifierType>>of());
    expectedCountryResult.setFunctions(ImmutableList.<FunctionOrAka>of());
    expectedCountryResult.setAka(ImmutableList.<FunctionOrAka>of());
    expectedCountryResult.setStandardName("I'm Henry the Eighth, I am");

    expectedLocationResult = (Location) new Location();
    expectedLocationResult.setStatus("My Status");
    expectedLocationResult.setId(SAMPLE_UUID_STRING);
    expectedLocationResult.setCountryReference(UUID.randomUUID().toString());
    expectedLocationResult.setSubdivisionReference(UUID.randomUUID().toString());
    expectedLocationResult.setIdentifiers(ImmutableList.<Identifier<LocationIdentifierType>>of());
    expectedLocationResult.setFunctions(ImmutableList.<FunctionOrAka>of());
    expectedLocationResult.setAka(ImmutableList.<FunctionOrAka>of());
    expectedLocationResult.setStandardName("Henry the Eighth, I am, I am");

    expectedSubdivisionResult = (Subdivision) new Subdivision();
    expectedSubdivisionResult.setStatus("My Status");
    expectedSubdivisionResult.setId(SAMPLE_UUID_STRING);
    expectedSubdivisionResult.setCountryReference(UUID.randomUUID().toString());
    expectedSubdivisionResult.setIdentifiers(ImmutableList.<Identifier<SubdivisionIdentifierType>>of());
    expectedSubdivisionResult.setFunctions(ImmutableList.<FunctionOrAka>of());
    expectedSubdivisionResult.setAka(ImmutableList.<FunctionOrAka>of());
    expectedSubdivisionResult.setStandardName("I got married to the widow next door");


    when(mockCountryDao.getCountryById(eq(SAMPLE_UUID_STRING)))
        .thenReturn(expectedCountryResult);
    when(mockLocationDao.getLocationById(eq(SAMPLE_UUID_STRING)))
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