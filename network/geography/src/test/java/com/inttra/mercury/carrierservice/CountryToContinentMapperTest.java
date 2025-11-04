package com.inttra.mercury.carrierservice;

import com.inttra.mercury.geography.base.GeographyIntegrationTestBase;
import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.carrierservice.model.CountryToContinent;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class CountryToContinentMapperTest extends GeographyIntegrationTestBase {
    private CountryToContinentMapper mapper;

    private final List<CountryToContinent> countryToContinents = Arrays.asList(
            new CountryToContinent(1000000, Continent.AF),
            new CountryToContinent(1000001, Continent.AS),
            new CountryToContinent(1000002, Continent.NA),
            new CountryToContinent(1000003, Continent.SA),
            new CountryToContinent(1000004, Continent.OC),
            new CountryToContinent(1000005, Continent.EU));

    @Before
    public void setUp() {
        mapper = getInstance(CountryToContinentMapper.class);
        TestDataMapper testDataMapper = getInstance(TestDataMapper.class);
        countryToContinents
                .forEach(each -> testDataMapper.setupCountryToContinent(each.getCountryId(), each.getContinentCode()));
    }

    @Test
    public void testFetchMapping() {
        // given
        // when
        List<CountryToContinent> countryToContinentMapping = mapper.getCountryToContinentMapping();

        // then
        assertThat(countryToContinentMapping)
                .containsAll(countryToContinents);
    }
}
