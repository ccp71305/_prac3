package com.inttra.mercury.carrierservice;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.carrierservice.model.CountryToContinent;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class CountryToContinentMapperTest {
    private CountryToContinentMapper mapper;
    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(CountryToContinentMapper.class, TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT);

    private final List<CountryToContinent> countryToContinents = Arrays.asList(
            new CountryToContinent(1000000, Continent.AF),
            new CountryToContinent(1000001, Continent.AS),
            new CountryToContinent(1000002, Continent.NA),
            new CountryToContinent(1000003, Continent.SA),
            new CountryToContinent(1000004, Continent.OC),
            new CountryToContinent(1000005, Continent.EU));

    @Before
    public void setUp() {
        mapper = databaseRule.getInstance(CountryToContinentMapper.class);
        TestDataMapper testDataMapper = databaseRule.getInstance(TestDataMapper.class);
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

    private interface TestDataMapper {
        @Insert({ "INSERT INTO CountryContinents (countryId, continentCode) VALUES (#{countryId}, #{continentCode})" })
        void setupCountryToContinent(@Param("countryId") int countryId, @Param("continentCode") Continent continent);
    }
}
