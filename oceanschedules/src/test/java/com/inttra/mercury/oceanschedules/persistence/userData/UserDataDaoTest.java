package com.inttra.mercury.oceanschedules.persistence.userData;

import com.inttra.mercury.oceanschedules.persistence.userData.model.LocationSearch;
import com.inttra.mercury.oceanschedules.persistence.userData.model.ScheduleUserData;
import com.inttra.mercury.oceanschedules.persistence.userData.model.UserPreference;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import com.inttra.mercury.oceanschedules.util.UserDataType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserDataDaoTest {

    @Mock
    private UserDataMapper userDataMapper;

    private UserDataDao userDataDao;

    @BeforeEach
    void setUp() {
        userDataDao = new UserDataDao(userDataMapper);
    }

    @Test
    void testSelectRecentSearch_Success() throws IOException {
        // Arrange
        Integer userId = 123;
        String json = "[{\"weeksOut\":4,\"searchDate\":\"2025-01-01T00:00:00.000+00:00\",\"searchDateType\":\"ByDepartureDate\",\"originPort\":\"USNYC\",\"destinationPort\":\"CNSHA\"}]";
        ScheduleUserData scheduleUserData = createScheduleUserData(userId, UserDataType.RECENT_SEARCH, json);
        when(userDataMapper.select(userId, UserDataType.RECENT_SEARCH)).thenReturn(scheduleUserData);

        // Act
        List<LocationSearch> result = userDataDao.selectRecentSearch(userId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(4, result.get(0).getWeeksOut());
        assertEquals(SearchDateType.ByDepartureDate, result.get(0).getSearchDateType());
        verify(userDataMapper).select(userId, UserDataType.RECENT_SEARCH);
    }

    @Test
    void testSelectRecentSearch_NoData() throws IOException {
        // Arrange
        Integer userId = 123;
        when(userDataMapper.select(userId, UserDataType.RECENT_SEARCH)).thenReturn(null);

        // Act
        List<LocationSearch> result = userDataDao.selectRecentSearch(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userDataMapper).select(userId, UserDataType.RECENT_SEARCH);
    }

    @Test
    void testSelectRecentSearch_EmptyList() throws IOException {
        // Arrange
        Integer userId = 123;
        String json = "[]";
        ScheduleUserData scheduleUserData = createScheduleUserData(userId, UserDataType.RECENT_SEARCH, json);
        when(userDataMapper.select(userId, UserDataType.RECENT_SEARCH)).thenReturn(scheduleUserData);

        // Act
        List<LocationSearch> result = userDataDao.selectRecentSearch(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testSelectRecentSearch_MultipleRecords() throws IOException {
        // Arrange
        Integer userId = 123;
        String json = "[{\"weeksOut\":4,\"searchDateType\":\"ByDepartureDate\",\"originPort\":\"USNYC\",\"destinationPort\":\"CNSHA\"}," +
                      "{\"weeksOut\":2,\"searchDateType\":\"ByArrivalDate\",\"originPort\":\"USLAX\",\"destinationPort\":\"JPYOK\"}]";
        ScheduleUserData scheduleUserData = createScheduleUserData(userId, UserDataType.RECENT_SEARCH, json);
        when(userDataMapper.select(userId, UserDataType.RECENT_SEARCH)).thenReturn(scheduleUserData);

        // Act
        List<LocationSearch> result = userDataDao.selectRecentSearch(userId);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(4, result.get(0).getWeeksOut());
        assertEquals(SearchDateType.ByDepartureDate, result.get(0).getSearchDateType());
        assertEquals(2, result.get(1).getWeeksOut());
        assertEquals(SearchDateType.ByArrivalDate, result.get(1).getSearchDateType());
    }

    @Test
    void testSelectUserPreference_Success() throws IOException {
        // Arrange
        Integer userId = 456;
        String json = "{\"defaultDateType\":\"ByDepartureDate\",\"defaultWeeksOut\":4,\"includeNearbyOriginPorts\":true,\"includeNearbyDestinationPorts\":false}";
        ScheduleUserData scheduleUserData = createScheduleUserData(userId, UserDataType.PREFERENCE, json);
        when(userDataMapper.select(userId, UserDataType.PREFERENCE)).thenReturn(scheduleUserData);

        // Act
        Optional<UserPreference> result = userDataDao.selectUserPreference(userId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(SearchDateType.ByDepartureDate, result.get().getDefaultDateType());
        assertEquals(4, result.get().getDefaultWeeksOut());
        assertEquals(true, result.get().getIncludeNearbyOriginPorts());
        assertEquals(false, result.get().getIncludeNearbyDestinationPorts());
        verify(userDataMapper).select(userId, UserDataType.PREFERENCE);
    }

    @Test
    void testSelectUserPreference_NoData() throws IOException {
        // Arrange
        Integer userId = 456;
        when(userDataMapper.select(userId, UserDataType.PREFERENCE)).thenReturn(null);

        // Act
        Optional<UserPreference> result = userDataDao.selectUserPreference(userId);

        // Assert
        assertFalse(result.isPresent());
        verify(userDataMapper).select(userId, UserDataType.PREFERENCE);
    }

    @Test
    void testSelectUserPreference_WithCarrierPreferences() throws IOException {
        // Arrange
        Integer userId = 456;
        String json = "{\"defaultDateType\":\"ByDepartureDate\",\"defaultWeeksOut\":4,\"carrierPreferences\":{\"scacs\":[\"MAEU\",\"MSCU\"]}}";
        ScheduleUserData scheduleUserData = createScheduleUserData(userId, UserDataType.PREFERENCE, json);
        when(userDataMapper.select(userId, UserDataType.PREFERENCE)).thenReturn(scheduleUserData);

        // Act
        Optional<UserPreference> result = userDataDao.selectUserPreference(userId);

        // Assert
        assertTrue(result.isPresent());
        assertNotNull(result.get().getCarrierPreferences());
        assertNotNull(result.get().getCarrierPreferences().getScacs());
        assertEquals(2, result.get().getCarrierPreferences().getScacs().size());
        assertTrue(result.get().getCarrierPreferences().getScacs().contains("MAEU"));
        assertTrue(result.get().getCarrierPreferences().getScacs().contains("MSCU"));
    }

    @Test
    void testInsertOrUpdateRecentSearch_Success() throws IOException {
        // Arrange
        Integer userId = 789;
        List<LocationSearch> recentSearches = createLocationSearches();

        // Act
        userDataDao.insertOrUpdateRecentSearch(userId, recentSearches);

        // Assert
        ArgumentCaptor<ScheduleUserData> captor = ArgumentCaptor.forClass(ScheduleUserData.class);
        verify(userDataMapper).insertOrUpdate(captor.capture());
        
        ScheduleUserData captured = captor.getValue();
        assertEquals(userId, captured.getUserId());
        assertEquals(UserDataType.RECENT_SEARCH, captured.getUserDataType());
        assertNotNull(captured.getContent());
        assertTrue(captured.getContent().contains("USNYC"));
        assertTrue(captured.getContent().contains("CNSHA"));
    }

    @Test
    void testInsertOrUpdateRecentSearch_EmptyList() throws IOException {
        // Arrange
        Integer userId = 789;
        List<LocationSearch> recentSearches = Collections.emptyList();

        // Act
        userDataDao.insertOrUpdateRecentSearch(userId, recentSearches);

        // Assert
        ArgumentCaptor<ScheduleUserData> captor = ArgumentCaptor.forClass(ScheduleUserData.class);
        verify(userDataMapper).insertOrUpdate(captor.capture());
        
        ScheduleUserData captured = captor.getValue();
        assertEquals(userId, captured.getUserId());
        assertEquals(UserDataType.RECENT_SEARCH, captured.getUserDataType());
        assertEquals("[]", captured.getContent());
    }

    @Test
    void testInsertOrUpdateUserPreference_Success() throws IOException {
        // Arrange
        Integer userId = 101;
        UserPreference userPreference = createUserPreference();

        // Act
        userDataDao.insertOrUpdateUserPreference(userId, userPreference);

        // Assert
        ArgumentCaptor<ScheduleUserData> captor = ArgumentCaptor.forClass(ScheduleUserData.class);
        verify(userDataMapper).insertOrUpdate(captor.capture());
        
        ScheduleUserData captured = captor.getValue();
        assertEquals(userId, captured.getUserId());
        assertEquals(UserDataType.PREFERENCE, captured.getUserDataType());
        assertNotNull(captured.getContent());
        assertTrue(captured.getContent().contains("ByDepartureDate"));
    }

    @Test
    void testInsertOrUpdateUserPreference_WithCarrierPreferences() throws IOException {
        // Arrange
        Integer userId = 101;
        UserPreference userPreference = new UserPreference();
        userPreference.setDefaultDateType(SearchDateType.ByDepartureDate);
        userPreference.setDefaultWeeksOut(4);
        
        UserPreference.CarrierPreferences carrierPrefs = new UserPreference.CarrierPreferences();
        carrierPrefs.setScacs(Arrays.asList("MAEU", "MSCU", "CMDU"));
        userPreference.setCarrierPreferences(carrierPrefs);

        // Act
        userDataDao.insertOrUpdateUserPreference(userId, userPreference);

        // Assert
        ArgumentCaptor<ScheduleUserData> captor = ArgumentCaptor.forClass(ScheduleUserData.class);
        verify(userDataMapper).insertOrUpdate(captor.capture());
        
        ScheduleUserData captured = captor.getValue();
        assertEquals(userId, captured.getUserId());
        assertEquals(UserDataType.PREFERENCE, captured.getUserDataType());
        assertTrue(captured.getContent().contains("MAEU"));
        assertTrue(captured.getContent().contains("MSCU"));
        assertTrue(captured.getContent().contains("CMDU"));
    }

    @Test
    void testDelete_RecentSearch() {
        // Arrange
        Integer userId = 999;
        UserDataType userDataType = UserDataType.RECENT_SEARCH;

        // Act
        userDataDao.delete(userId, userDataType);

        // Assert
        verify(userDataMapper).delete(userId, userDataType);
    }

    @Test
    void testDelete_UserPreference() {
        // Arrange
        Integer userId = 999;
        UserDataType userDataType = UserDataType.PREFERENCE;

        // Act
        userDataDao.delete(userId, userDataType);

        // Assert
        verify(userDataMapper).delete(userId, userDataType);
    }

    @Test
    void testSelectRecentSearch_InvalidJson_ThrowsException() {
        // Arrange
        Integer userId = 123;
        String invalidJson = "{invalid json}";
        ScheduleUserData scheduleUserData = createScheduleUserData(userId, UserDataType.RECENT_SEARCH, invalidJson);
        when(userDataMapper.select(userId, UserDataType.RECENT_SEARCH)).thenReturn(scheduleUserData);

        // Act & Assert
        assertThrows(IOException.class, () -> userDataDao.selectRecentSearch(userId));
    }

    @Test
    void testSelectUserPreference_InvalidJson_ThrowsException() {
        // Arrange
        Integer userId = 456;
        String invalidJson = "{invalid json}";
        ScheduleUserData scheduleUserData = createScheduleUserData(userId, UserDataType.PREFERENCE, invalidJson);
        when(userDataMapper.select(userId, UserDataType.PREFERENCE)).thenReturn(scheduleUserData);

        // Act & Assert
        assertThrows(IOException.class, () -> userDataDao.selectUserPreference(userId));
    }

    // Helper methods
    private ScheduleUserData createScheduleUserData(Integer userId, UserDataType userDataType, String content) {
        return ScheduleUserData.builder()
                .userId(userId)
                .userDataType(userDataType)
                .content(content)
                .lastModifiedTimestamp(new Timestamp(System.currentTimeMillis()))
                .build();
    }

    private List<LocationSearch> createLocationSearches() {
        LocationSearch search = LocationSearch.builder()
                .weeksOut(4)
                .searchDate(new Date())
                .searchDateType(SearchDateType.ByDepartureDate)
                .originPort("USNYC")
                .destinationPort("CNSHA")
                .build();
        return Collections.singletonList(search);
    }

    private UserPreference createUserPreference() {
        UserPreference preference = new UserPreference();
        preference.setDefaultDateType(SearchDateType.ByDepartureDate);
        preference.setDefaultWeeksOut(4);
        preference.setIncludeNearbyOriginPorts(true);
        preference.setIncludeNearbyDestinationPorts(false);
        return preference;
    }
}
