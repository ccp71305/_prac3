package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.domain.LocationSearch;
import com.inttra.mercury.oceanschedules.domain.ScheduleRecentSearchJson;
import com.inttra.mercury.oceanschedules.domain.SearchType;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.RecentSearchMapper;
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

    private RecentSearchMapper mockedRecentSearchMapper;

    private LocationSearch testLocationSearch = new LocationSearch(
            "origin",
            "destination",
            new Date(1494524833225L),
            1,
            LocationSearch.SearchByType.ByArrivalDate,
            "origin port",
            "destination port",
            new ArrayList<>(),
            null,
            new Date(1494524834907L),
            true
    );

    private LocationSearch testSaveSameLocationSearch = new LocationSearch(
            "Washington, United States",
            "Yantian, China",
            null,
            7,
            LocationSearch.SearchByType.ByDepartureDate,
            "USSEA",
            "CNYTN",
            Arrays.asList("Alliance Name", "Maersk Line"),
            null,
            new Date(1494522179989L),
            true
    );

    private static String testJson = "[{\"origin\":\"Washington, United States\",\"destination\":\"Yantian, China\",\"startDate\":null,\"weeksOut\":7,\"searchByType\":\"ByDepartureDate\",\"originPort\":\"USSEA\",\"destinationPort\":\"CNYTN\",\"carriers\":[\"Alliance Name\",\"Maersk Line\"],\"services\":null,\"updateTimestamp\":1494522179989,\"directSearchesOnly\":true}]";


    @Before
    public void setUp() throws Exception {
        mockedRecentSearchMapper = mock(RecentSearchMapper.class);
        recentSearchService = new RecentSearchService(mockedRecentSearchMapper);
    }

    /**
     * save with same record already exist, expected json should have one one
     */
    @Test
    public void saveRecentLocationSearchWithSameRecord() throws Exception {
        // CASE : save additional record
        when(mockedRecentSearchMapper.select(1, SearchType.ByLocation))
                .thenReturn(ScheduleRecentSearchJson.builder()
                        .userId(1)
                        .searchType(SearchType.ByLocation)
                        .recentSearchJson(testJson)
                        .build()
                );
        // CASE : save one same record, size should remain the same.
        recentSearchService.saveRecentLocationSearch(testSaveSameLocationSearch, 1);
        verify(mockedRecentSearchMapper, times(1))
                .insertOrUpdate(ScheduleRecentSearchJson.builder()
                        .userId(1)
                        .searchType(SearchType.ByLocation)
                        .recentSearchJson(testJson)
                        .build()
                );

    }

    /**
     * save different record expect json has one more record
     */
    @Test
    public void saveRecentLocationSearchWithDifferentRecord() throws Exception {
        // CASE : save additional record
        String expectedJson = "[{\"origin\":\"Washington, United States\",\"destination\":\"Yantian, China\",\"startDate\":null,\"weeksOut\":7,\"searchByType\":\"ByDepartureDate\",\"originPort\":\"USSEA\",\"destinationPort\":\"CNYTN\",\"carriers\":[\"Alliance Name\",\"Maersk Line\"],\"services\":null,\"updateTimestamp\":1494522179989,\"directSearchesOnly\":true},{\"origin\":\"origin\",\"destination\":\"destination\",\"startDate\":1494524833225,\"weeksOut\":1,\"searchByType\":\"ByArrivalDate\",\"originPort\":\"origin port\",\"destinationPort\":\"destination port\",\"carriers\":[],\"services\":null,\"updateTimestamp\":1494524834907,\"directSearchesOnly\":true}]";
        when(mockedRecentSearchMapper.select(1, SearchType.ByLocation))
                .thenReturn(ScheduleRecentSearchJson.builder()
                        .userId(1)
                        .searchType(SearchType.ByLocation)
                        .recentSearchJson(testJson)
                        .build()
                );
        recentSearchService.saveRecentLocationSearch(testLocationSearch, 1);
        verify(mockedRecentSearchMapper, times(1))
                .insertOrUpdate(ScheduleRecentSearchJson.builder()
                        .userId(1)
                        .searchType(SearchType.ByLocation)
                        .recentSearchJson(expectedJson)
                        .build()
                );
    }

    /**
     * no record return from db
     */
    @Test
    public void getRecentSearchTestNoRecordReturned() throws Exception {
        // CASE : no exception when no record found
        when(mockedRecentSearchMapper.select(1, SearchType.ByLocation)).thenReturn(null);
        recentSearchService.getRecentSearch(1, SearchType.ByLocation);
    }

    /**
     * test parsing exception
     */
    @Test
    public void getRecentSearchTestException() throws Exception {
        boolean thrown = false;
        try {
            when(mockedRecentSearchMapper.select(1, SearchType.ByLocation))
                    .thenReturn(ScheduleRecentSearchJson.builder()
                            .userId(1)
                            .searchType(SearchType.ByLocation)
                            .recentSearchJson("]")
                            .build()
                    );
            recentSearchService.getRecentSearch(1, SearchType.ByLocation);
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
        when(mockedRecentSearchMapper.select(1, SearchType.ByLocation))
                .thenReturn(ScheduleRecentSearchJson.builder()
                        .userId(1)
                        .searchType(SearchType.ByLocation)
                        .recentSearchJson("[]")
                        .build()
                );
        List<LocationSearch> emptyReslt = recentSearchService.getRecentSearch(1, SearchType.ByLocation);
        assert (emptyReslt.isEmpty());

    }

    /**
     * deserialzie a object
     */
    @Test
    public void getRecentSearchDeserializeJsonObject() throws Exception {
        when(mockedRecentSearchMapper.select(1, SearchType.ByLocation))
                .thenReturn(ScheduleRecentSearchJson.builder()
                        .userId(1)
                        .searchType(SearchType.ByLocation)
                        .recentSearchJson(testJson)
                        .build()
                );
        List<LocationSearch> result = recentSearchService.getRecentSearch(1, SearchType.ByLocation);
        assert (result.size() == 1);
        assert (result.get(0).getOrigin().equals("Washington, United States"));
        assert (result.get(0).getDestination().equals("Yantian, China"));
        assert (result.get(0).getCarriers().size() == 2);
    }
}