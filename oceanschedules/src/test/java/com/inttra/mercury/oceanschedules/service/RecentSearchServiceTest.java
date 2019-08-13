package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.persistence.userData.model.ScheduleUserData;
import com.inttra.mercury.oceanschedules.util.UserDataType;
import com.inttra.mercury.oceanschedules.persistence.userData.UserDataDao;
import com.inttra.mercury.oceanschedules.persistence.userData.UserDataMapper;
import com.inttra.mercury.oceanschedules.persistence.userData.model.LocationSearch;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(JMockit.class)
public class RecentSearchServiceTest {

    private RecentSearchService recentSearchService;

    private UserDataMapper mockedUserDataMapper;

    private GeographyClient mockedGeoLocationService;

    private LocationSearch testLocationSearch = getFakeLocationSearch2();

    private LocationSearch testSaveSameLocationSearch = getFakeLocationSearch1();

    private String testJson;


    @Before
    public void setUp() throws Exception {
        mockedUserDataMapper = mock(UserDataMapper.class);
        mockedGeoLocationService = mock(GeographyClient.class);
        recentSearchService = new RecentSearchService(new UserDataDao(mockedUserDataMapper), mockedGeoLocationService);

        List<LocationSearch> locationSearches = new ArrayList<>();
        locationSearches.add(getFakeLocationSearch1());
        ObjectMapper jsonMapper = new ObjectMapper();
        testJson = jsonMapper.writeValueAsString(locationSearches);
    }

    /**
     * save with same record already exist, expected json should have one one
     */
    @Test
    public void saveRecentLocationSearchWithSameRecord() throws Exception {
        // CASE : save additional record
        when(mockedUserDataMapper.select(1, UserDataType.RECENT_SEARCH))
                .thenReturn(ScheduleUserData.builder()
                        .userId(1)
                        .userDataType(UserDataType.RECENT_SEARCH)
                        .content(testJson)
                        .build()
                );
        // CASE : save one same record, size should remain the same.
        recentSearchService.saveRecentLocationSearch(testSaveSameLocationSearch, 1);
        verify(mockedUserDataMapper, times(1))
                .insertOrUpdate(ScheduleUserData.builder()
                        .userId(1)
                        .userDataType(UserDataType.RECENT_SEARCH)
                        .content(testJson)
                        .build()
                );

    }

    /**
     * save different record expect json has one more record
     */
    @Test
    public void saveRecentLocationSearchWithDifferentRecord() throws Exception {
        // CASE : save additional record
        List<LocationSearch> locationSearches = new ArrayList<>();
        locationSearches.add(getFakeLocationSearch1());
        locationSearches.add(getFakeLocationSearch2());
        ObjectMapper jsonMapper = new ObjectMapper();
        String expectedJson = jsonMapper.writeValueAsString(locationSearches);


        when(mockedUserDataMapper.select(1, UserDataType.RECENT_SEARCH))
                .thenReturn(ScheduleUserData.builder()
                        .userId(1)
                        .userDataType(UserDataType.RECENT_SEARCH)
                        .content(testJson)
                        .build()
                );
        recentSearchService.saveRecentLocationSearch(testLocationSearch, 1);
        verify(mockedUserDataMapper, times(1))
                .insertOrUpdate(ScheduleUserData.builder()
                        .userId(1)
                        .userDataType(UserDataType.RECENT_SEARCH)
                        .content(expectedJson)
                        .build()
                );
    }

    /**
     * no record return from db
     */
    @Test
    public void getRecentSearchTestNoRecordReturned() throws Exception {
        // CASE : no exception when no record found
        when(mockedUserDataMapper.select(1, UserDataType.RECENT_SEARCH)).thenReturn(null);
        List<LocationSearch> locationSearches = recentSearchService.getRecentSearch(1);
        assert (locationSearches.isEmpty());
    }

    /**
     * test parsing exception
     */
    @Test
    public void getRecentSearchTestException() throws Exception {
        boolean thrown = false;
        try {
            when(mockedUserDataMapper.select(1, UserDataType.RECENT_SEARCH))
                    .thenReturn(ScheduleUserData.builder()
                            .userId(1)
                            .userDataType(UserDataType.RECENT_SEARCH)
                            .content("]")
                            .build()
                    );
            recentSearchService.getRecentSearch(1);
        } catch (IOException e) {
            thrown = true;
        }
        assert (thrown);
    }

    /**
     * deserialize json array empty
     */
    @Test
    public void getRecentSearchDeserializeEmptyJson() throws Exception {
        // CASE :
        when(mockedUserDataMapper.select(1, UserDataType.RECENT_SEARCH))
                .thenReturn(ScheduleUserData.builder()
                        .userId(1)
                        .userDataType(UserDataType.RECENT_SEARCH)
                        .content("[]")
                        .build()
                );
        List<LocationSearch> emptyReslt = recentSearchService.getRecentSearch(1);
        assert (emptyReslt.isEmpty());

    }

    /**
     * deserialzie a object
     */
    @Test
    public void getRecentSearchDeserializeJsonObject() throws Exception {
        when(mockedUserDataMapper.select(1, UserDataType.RECENT_SEARCH))
                .thenReturn(ScheduleUserData.builder()
                        .userId(1)
                        .userDataType(UserDataType.RECENT_SEARCH)
                        .content(testJson)
                        .build()
                );
        Geography geo = new Geography();
        geo.setCountryName("country");
        geo.setLocationName("location");
        geo.setSubdivisionName("subdivision");
        doReturn(Optional.of(geo)).when(mockedGeoLocationService).getGeoLocationDataByCode(anyString());

        List<LocationSearch> result = recentSearchService.getRecentSearch(1);
        assert (result.size() == 1);
        assert (result.get(0).getOrigin().equals("location, subdivision, country"));
        assert (result.get(0).getDestination().equals("location, subdivision, country"));
        assert (result.get(0).getOriginWithoutSubdivision().equals("location, country"));
        assert (result.get(0).getDestinationWithoutSubdivision().equals("location, country"));
        assert (result.get(0).getScacs().size() == 2);
    }

    private LocationSearch getFakeLocationSearch1() {
        LocationSearch locationSearch = new LocationSearch();
        locationSearch.setWeeksOut(7);
        locationSearch.setSearchDateType(SearchDateType.ByDepartureDate);
        locationSearch.setOriginPort("USSEA");
        locationSearch.setDestinationPort("CNYTN");
        locationSearch.setScacs(new HashSet<>(Arrays.asList("maer", "caac")));
        locationSearch.setDirectOnly(true);
        locationSearch.setIncludeNearbyOriginPorts(false);
        locationSearch.setIncludeNearbyDestinationPorts(false);
        locationSearch.setOrigin("Washington, United States");
        locationSearch.setDestination("Yantian, China");
        locationSearch.setUpdateTimestamp(new Date(1494522179989L));
        return locationSearch;
    }

    private LocationSearch getFakeLocationSearch2() {
        LocationSearch locationSearch = new LocationSearch();
        locationSearch.setWeeksOut(1);
        locationSearch.setSearchDateType(SearchDateType.ByArrivalDate);
        locationSearch.setOriginPort("origin port");
        locationSearch.setDestinationPort("destination port");
        locationSearch.setScacs(new HashSet<>());
        locationSearch.setDirectOnly(true);
        locationSearch.setIncludeNearbyOriginPorts(false);
        locationSearch.setIncludeNearbyDestinationPorts(false);
        locationSearch.setOrigin("origin");
        locationSearch.setDestination("destination");
        locationSearch.setUpdateTimestamp(new Date(1494524834907L));
        return locationSearch;
    }

}
