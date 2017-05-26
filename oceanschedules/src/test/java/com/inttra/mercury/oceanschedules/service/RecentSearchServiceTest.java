package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.domain.ScheduleUserData;
import com.inttra.mercury.oceanschedules.domain.UserDataType;
import com.inttra.mercury.oceanschedules.persistence.UserDataDao;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.UserDataMapper;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;

public class RecentSearchServiceTest {

    private RecentSearchService recentSearchService;

    private UserDataMapper mockedUserDataMapper;

    private LocationSearch testLocationSearch = LocationSearch.builder()
            .origin("origin")
            .destination("destination")
            .weeksOut(1)
            .searchDateType(LocationSearch.SearchDateType.ByArrivalDate)
            .originPort("origin port")
            .destinationPort("destination port")
            .scacs(new ArrayList<>())
            .services(null)
            .updateTimestamp(new Date(1494524834907L))
            .directOnly(true)
            .build();

    private LocationSearch testSaveSameLocationSearch = LocationSearch.builder()
            .origin("Washington, United States")
            .destination("Yantian, China")
            .weeksOut(7)
            .searchDateType(LocationSearch.SearchDateType.ByDepartureDate)
            .originPort("USSEA")
            .destinationPort("CNYTN")
            .scacs(Arrays.asList("Alliance Name", "Maersk Line"))
            .updateTimestamp(new Date(1494522179989L))
            .directOnly(true)
            .build();

   private static String testJson = "[{\"weeksOut\":7,\"searchDate\":null,\"searchDateType\":\"ByDepartureDate\",\"originPort\":\"USSEA\",\"destinationPort\":\"CNYTN\",\"scacs\":[\"Alliance Name\",\"Maersk Line\"],\"services\":null,\"directOnly\":true,\"origin\":\"Washington, United States\",\"destination\":\"Yantian, China\",\"updateTimestamp\":1494522179989}]";


    @Before
    public void setUp() throws Exception {
        mockedUserDataMapper = mock(UserDataMapper.class);
        recentSearchService = new RecentSearchService(new UserDataDao(mockedUserDataMapper));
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
        String expectedJson = "[{\"weeksOut\":7,\"searchDate\":null,\"searchDateType\":\"ByDepartureDate\",\"originPort\":\"USSEA\",\"destinationPort\":\"CNYTN\",\"scacs\":[\"Alliance Name\",\"Maersk Line\"],\"services\":null,\"directOnly\":true,\"origin\":\"Washington, United States\",\"destination\":\"Yantian, China\",\"updateTimestamp\":1494522179989},{\"weeksOut\":1,\"searchDate\":null,\"searchDateType\":\"ByArrivalDate\",\"originPort\":\"origin port\",\"destinationPort\":\"destination port\",\"scacs\":[],\"services\":null,\"directOnly\":true,\"origin\":\"origin\",\"destination\":\"destination\",\"updateTimestamp\":1494524834907}]";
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
        List<LocationSearch> result = recentSearchService.getRecentSearch(1);
        assert (result.size() == 1);
        assert (result.get(0).getOrigin().equals("Washington, United States"));
        assert (result.get(0).getDestination().equals("Yantian, China"));
        assert (result.get(0).getScacs().size() == 2);
    }
}