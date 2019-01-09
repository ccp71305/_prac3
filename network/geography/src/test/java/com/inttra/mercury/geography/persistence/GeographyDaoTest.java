package com.inttra.mercury.geography.persistence;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.model.Aka;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;


/**
 * GeographyDaoTest - Test for Geography API
 */
@Category(IntegrationTest.class)
public class GeographyDaoTest {

    private static GeographyDao persistenceLayer;
    private static Date epochDate = new Date( 1 * 1000 );


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(
                    GeographyMapper.class,
                    CountryToContinentMapper.class,
                    LocationMapper.class,
                    SubdivisionMapper.class,
                    CountryMapper.class
            ),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY,
            ServiceName.NETWORK_PARTICIPANT
    );
    private static CountryMapper countryMapper;
    private static SubdivisionMapper subMapper;
    private static LocationMapper locMapper;
    private static Map<Integer, Location> locations = new HashMap<>();
    private static Country testCountry;
    private static Subdivision testSubDiv;
    private static String[] names;

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(GeographyDao.class);
        countryMapper = databaseRule.getInstance(CountryMapper.class);
        subMapper = databaseRule.getInstance(SubdivisionMapper.class);
        locMapper = databaseRule.getInstance(LocationMapper.class);

        testCountry = Country
                .builder()
                .standardName("Westeros")
                .build();

        countryMapper.insert(testCountry);

        testSubDiv = Subdivision
                .builder()
                .standardName("Seven Kingdoms")
                .countryReference(testCountry.getId())
                .build();

        subMapper.insert(testSubDiv);

        names = new String[]{"King's Landing", "Dorne", "Winterfell", "Eyrie",
                "Harrenhall", "Storm's End", "Highgarden"};
        Map<String, String> nameToFunction = ImmutableMap.of("Dorne", "seaport");

        List<Location> locs = Arrays.stream(names).map(name ->
                Location.builder()
                        .standardName(name)
                        .countryReference(testCountry.getId())
                        .subdivisionReference(testSubDiv.getId())
                        .identifiers(Arrays.asList(
                                GeographyIdentifier.<LocationIdentifierType>builder()
                                        .type(LocationIdentifierType.UNLOCODE)
                                        .value(name.substring(0, 2).toUpperCase())
                                        .effectiveFromUtc(new Date())
                                        .effectiveUntilUtc(null)
                                        .build())
                        ).aka(Arrays.asList(
                                Aka.builder()
                                        .value(name.substring(0, 2).toUpperCase())
                                        .status("Active")
                                        .build()))
                        .functions(Arrays.asList(LocationFunction.builder()
                                .functionCode(nameToFunction.getOrDefault(name, "road"))
                                .active(true)
                                .build()))
                        .build()
        ).collect(Collectors.toList());

        for (Location loc : locs) {
            locMapper.insert(loc);
            for (GeographyIdentifier<LocationIdentifierType> identifier : loc.getIdentifiers()) {
                identifier.setParentId(loc.getId());
                locMapper.insertIdentifiers(identifier);
            }
            for (Aka aka : loc.getAka()) {
                aka.setParentId(loc.getId());
                locMapper.insertAka(aka);
            }
            for (LocationFunction function : loc.getFunctions()) {
                function.setLocationReferenceId(loc.getId());
                locMapper.insertLocationFunction(function);
            }
            locations.put(loc.getId(), loc);
        }

        try {
            final String locationCode1 = names[0].substring(0, 2).toUpperCase();

            List<Geography> geographies = persistenceLayer.getAll();
            GeographyIdentifier<LocationIdentifierType> identifier1 = GeographyIdentifier.<LocationIdentifierType>builder()
                    .parentId(geographies.get(1).getLocationId())
                    .type(LocationIdentifierType.UNLOCODE)
                    .value(locationCode1)
                    .effectiveFromUtc(epochDate)
                    .effectiveUntilUtc(null)
                    .build();
            locMapper.insertIdentifiers(identifier1);

            Location location1 = locations.get(geographies.get(1).getLocationId());
            List<GeographyIdentifier<LocationIdentifierType>> idList1 = Arrays.asList(location1.getIdentifiers().get(0), identifier1);
            location1.setIdentifiers(idList1);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @AfterClass
    public static void after() {
        locations.forEach((k, v) -> {
            locMapper.deleteIdentifiers(k);
            locMapper.deleteAka(k);
            locMapper.deleteLocationFunction(k);
            locMapper.delete(k);
        });
        subMapper.delete(testSubDiv.getId());
        countryMapper.delete(testCountry.getId());
    }

    /**
     * Unit test for getting location by Standard Name
     *
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getLocation() throws IOException, ParseException {
        List<Geography> geographies = persistenceLayer.getAll();
        assertEquals(locations.size(), geographies.size());
        geographies.forEach(geo -> {
            Location loc = locations.get(geo.getLocationId());
            assertNotNull(loc);
            assertEquals(loc.getId(), geo.getLocationId());
            String locationName = loc.getStandardName();
            if (loc.getAka() != null && loc.getAka().size() > 0) {
               locationName = locationName + " (" + loc.getAka().get(0).getValue() + ")";
            }
            assertEquals(locationName , geo.getLocationName());
            assertEquals(testSubDiv.getStandardName(), geo.getSubdivisionName());
            assertEquals(testCountry.getStandardName(), geo.getCountryName());
            assertEquals(loc.getIdentifiers().size(), geo.getIdentifiers().size());
            System.out.println(geo.getIdentifiers());
            assertEquals(loc.getIdentifiers().get(0).getValue(), geo.getIdentifiers().get(0).getValue());
            assertEquals(loc.getAka().size(), geo.getAka().size());
            assertEquals(loc.getAka().get(0).getValue(), geo.getAka().get(0).getValue());
            assertThat(loc.getFunctions()).hasSize(1);
        });
    }

    @Test
    public void getLocationByCode() throws IOException {

        final String locationCode1 = names[0].substring(0, 2).toUpperCase();
        final String locationCode2 = names[0].substring(2, 4).toUpperCase();

        List<Geography> geography = persistenceLayer
                .getByLocationCode(locationCode1, null);

        /**
         * Search By Location Code when only one exists.
         */
        assertEquals(names[0], geography.get(0).getLocationName());
        assertEquals(1, geography.size());

        Date start = Date.from(LocalDate.of(2012, 1, 12)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(LocalDate.of(2014, 4, 14)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());

        GeographyIdentifier<LocationIdentifierType> identifier = GeographyIdentifier.<LocationIdentifierType>builder()
                .parentId(geography.get(0).getLocationId())
                .type(LocationIdentifierType.UNLOCODE)
                .value(locationCode2)
                .effectiveFromUtc(start)
                .effectiveUntilUtc(end)
                .build();
        locMapper.insertIdentifiers(identifier);

        Location location = locations.get(geography.get(0).getLocationId());
        List<GeographyIdentifier<LocationIdentifierType>> idList = Arrays.asList(location.getIdentifiers().get(0), identifier);
        location.setIdentifiers(idList);


        /**
         * Search for latest when more than one locationcode exists
         */
        geography = persistenceLayer
                .getByLocationCode(locationCode1, null);
        assertEquals(names[0], geography.get(0).getLocationName());

        assertThat(geography.get(0).getFunctions()).isNotEmpty();

        //TODO: Commenting out effective date based functionality - after the logic change of keeping 2 identifiers active for the same entity.

        /**
         * Start Date is inclusive

        geography = persistenceLayer
                .getByLocationCode(locationCode2,
                        LocalDate.from(start.toInstant().atZone(ZoneId.systemDefault())));
        assertEquals(names[0], geography.get(0).getLocationName());
        assertEquals(1, geography.get(0).getIdentifiers().size());

        for (GeographyIdentifier<LocationIdentifierType> ident : geography.get(0).getIdentifiers()) {
            assertEquals(locationCode2, ident.getValue());
            assertEquals(start, ident.getEffectiveFromUtc());
            assertEquals(end, ident.getEffectiveUntilUtc());
        }

        /**
         * End date one off case.

        geography = persistenceLayer
                .getByLocationCode(locationCode2, LocalDate.from(end.toInstant().atZone(ZoneId.systemDefault())).minusDays(1));
        assertEquals(names[0], geography.get(0).getLocationName());
        assertEquals(1, geography.get(0).getIdentifiers().size());

        for (GeographyIdentifier<LocationIdentifierType> ident : geography.get(0).getIdentifiers()) {
            assertEquals(locationCode2, ident.getValue());
            assertEquals(start, ident.getEffectiveFromUtc());
            assertEquals(end, ident.getEffectiveUntilUtc());
        }

        /**
         * End Date is exclusive.

        geography = persistenceLayer
                .getByLocationCode(locationCode2, LocalDate.from(end.toInstant().atZone(ZoneId.systemDefault())));
        assertEquals(0, geography.size());


        /**
         * Out of Bounds Checking.

        geography = persistenceLayer
                .getByLocationCode(locationCode2, LocalDate.from(end.toInstant().atZone(ZoneId.systemDefault()).plusDays(1)));
        assertEquals(0, geography.size());

        geography = persistenceLayer
                .getByLocationCode(locationCode2, LocalDate.from(start.toInstant().atZone(ZoneId.systemDefault()).minusDays(1)));
        assertEquals(0, geography.size());
        */

    }

    @Test
    public void getLocationByCodes_shouldReturnAppropriateGeographies() throws IOException {
        // given
        final String code1 = getValidCode(1);
        final String code2 = getValidCode(0);
        final List<String> codes = ImmutableList.of(code1, code2);

        // when
        final List<Geography> geographies = persistenceLayer.getByLocationCodes(codes);

        // then
        assertEquals(geographies.size(), codes.size());
        assertTrue(geographies.stream().anyMatch(g -> g.getLocationName().equals(names[0])));
        assertTrue(geographies.stream().anyMatch(g -> g.getLocationName().equals(names[1])));
    }

    @Test
    public void getLocationByCodes_shouldReturnOnlyAvailableGeographies() throws IOException {
        // given
        final String code1 = getValidCode(0);
        final String code2 = "INVALID";
        final List<String> codes = ImmutableList.of(code1, code2);

        // when
        final List<Geography> geographies = persistenceLayer.getByLocationCodes(codes);

        // then
        assertEquals(geographies.size(), 1);
        assertEquals(geographies.get(0).getLocationName(), names[0]);
    }

    @Test
    public void shouldGetGeographyByLocationFunction() {
        //given set up in @Before
        //when
        List<Geography> seaport = persistenceLayer.getAllByFunction("seaport");

        //then
        assertThat(seaport).isNotEmpty().hasSize(1);
        assertThat(seaport.get(0).getLocationName()).isEqualTo("Dorne");
    }

    @Test
    public void shouldGetGeographyByLocationId() {
        //given set up in @Before
        locations.keySet().forEach(locationId -> {
            //when
            Optional<Geography> geography = persistenceLayer.getById(locationId);

            //then
            assertThat(geography).isPresent();
            assertThat(geography.get().getCountryId()).isEqualTo(testCountry.getId());
            assertThat(geography.get().getLocationId()).isEqualTo(locationId);
        });
    }

    private String getValidCode(int index) {
        return names[index].substring(0, 2).toUpperCase();
    }
}
