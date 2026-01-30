package com.inttra.mercury.statuseventcode.service;

import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import com.inttra.mercury.statuseventcode.persistence.StatusEventCodeDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatusEventCodeService - Unit Tests")
class StatusEventCodeServiceUnitTest {

    @Mock
    private StatusEventCodeDao statusEventCodeDao;

    @InjectMocks
    private StatusEventCodeService statusEventCodeService;

    @Test
    @DisplayName("getStatusEventCodes - with null parameters - should delegate to dao")
    void getStatusEventCodes_withNullParameters_shouldDelegateToDao() {
        when(statusEventCodeDao.getStatusEventCodes(null, null, null))
                .thenReturn(Collections.emptyList());

        List<StatusEventCode> result = statusEventCodeService.getStatusEventCodes(null, null, null);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(null, null, null);
    }

    @Test
    @DisplayName("getStatusEventCodes - with eventCode only - should delegate to dao")
    void getStatusEventCodes_withEventCodeOnly_shouldDelegateToDao() {
        String eventCode = "A";
        when(statusEventCodeDao.getStatusEventCodes(eventCode, null, null))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeService.getStatusEventCodes(eventCode, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(eventCode, null, null);
    }

    @Test
    @DisplayName("getStatusEventCodes - with classifier only - should delegate to dao")
    void getStatusEventCodes_withClassifierOnly_shouldDelegateToDao() {
        String classifier = "EST";
        when(statusEventCodeDao.getStatusEventCodes(null, classifier, null))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeService.getStatusEventCodes(null, classifier, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(null, classifier, null);
    }

    @Test
    @DisplayName("getStatusEventCodes - with description only - should delegate to dao")
    void getStatusEventCodes_withDescriptionOnly_shouldDelegateToDao() {
        String description = "Rail Departure";
        when(statusEventCodeDao.getStatusEventCodes(null, null, description))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeService.getStatusEventCodes(null, null, description);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(null, null, description);
    }

    @Test
    @DisplayName("getStatusEventCodes - with all parameters - should delegate to dao")
    void getStatusEventCodes_withAllParameters_shouldDelegateToDao() {
        String eventCode = "A";
        String classifier = "EST";
        String description = "Rail Departure";
        when(statusEventCodeDao.getStatusEventCodes(eventCode, classifier, description))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeService.getStatusEventCodes(eventCode, classifier, description);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(eventCode, classifier, description);
    }

    @Test
    @DisplayName("getStatusEventCodes - with eventCode and classifier - should delegate to dao")
    void getStatusEventCodes_withEventCodeAndClassifier_shouldDelegateToDao() {
        String eventCode = "A";
        String classifier = "EST";
        when(statusEventCodeDao.getStatusEventCodes(eventCode, classifier, null))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeService.getStatusEventCodes(eventCode, classifier, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(eventCode, classifier, null);
    }

    @Test
    @DisplayName("getStatusEventCodes - with eventCode and description - should delegate to dao")
    void getStatusEventCodes_withEventCodeAndDescription_shouldDelegateToDao() {
        String eventCode = "A";
        String description = "Rail Departure";
        when(statusEventCodeDao.getStatusEventCodes(eventCode, null, description))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeService.getStatusEventCodes(eventCode, null, description);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(eventCode, null, description);
    }

    @Test
    @DisplayName("getStatusEventCodes - with classifier and description - should delegate to dao")
    void getStatusEventCodes_withClassifierAndDescription_shouldDelegateToDao() {
        String classifier = "EST";
        String description = "Rail Departure";
        when(statusEventCodeDao.getStatusEventCodes(null, classifier, description))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeService.getStatusEventCodes(null, classifier, description);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(null, classifier, description);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "test"})
    @DisplayName("getStatusEventCodes - with various eventCode values - should not throw")
    void getStatusEventCodes_withVariousEventCodeValues_shouldNotThrow(String eventCode) {
        when(statusEventCodeDao.getStatusEventCodes(eventCode, null, null))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> statusEventCodeService.getStatusEventCodes(eventCode, null, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "test"})
    @DisplayName("getStatusEventCodes - with various classifier values - should not throw")
    void getStatusEventCodes_withVariousClassifierValues_shouldNotThrow(String classifier) {
        when(statusEventCodeDao.getStatusEventCodes(null, classifier, null))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> statusEventCodeService.getStatusEventCodes(null, classifier, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "test"})
    @DisplayName("getStatusEventCodes - with various description values - should not throw")
    void getStatusEventCodes_withVariousDescriptionValues_shouldNotThrow(String description) {
        when(statusEventCodeDao.getStatusEventCodes(null, null, description))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> statusEventCodeService.getStatusEventCodes(null, null, description));
    }

    @Test
    @DisplayName("getStatusEventCodes - with multiple results - should return all")
    void getStatusEventCodes_withMultipleResults_shouldReturnAll() {
        List<StatusEventCode> expectedCodes = List.of(
                createStatusEventCode(),
                createStatusEventCode(),
                createStatusEventCode()
        );
        when(statusEventCodeDao.getStatusEventCodes(null, null, null))
                .thenReturn(expectedCodes);

        List<StatusEventCode> result = statusEventCodeService.getStatusEventCodes(null, null, null);

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(null, null, null);
    }

    @Test
    @DisplayName("getAllStatusEventCodes - should call dao with null parameters")
    void getAllStatusEventCodes_shouldCallDaoWithNullParameters() {
        when(statusEventCodeDao.getStatusEventCodes(null, null, null))
                .thenReturn(Collections.emptyList());

        List<StatusEventCode> result = statusEventCodeService.getAllStatusEventCodes();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(null, null, null);
    }

    @Test
    @DisplayName("getAllStatusEventCodes - with results - should return all")
    void getAllStatusEventCodes_withResults_shouldReturnAll() {
        List<StatusEventCode> expectedCodes = List.of(
                createStatusEventCode(),
                createStatusEventCode(),
                createStatusEventCode()
        );
        when(statusEventCodeDao.getStatusEventCodes(null, null, null))
                .thenReturn(expectedCodes);

        List<StatusEventCode> result = statusEventCodeService.getAllStatusEventCodes();

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(statusEventCodeDao, times(1)).getStatusEventCodes(null, null, null);
    }

    @Test
    @DisplayName("getAllStatusEventCodes - should not throw")
    void getAllStatusEventCodes_shouldNotThrow() {
        when(statusEventCodeDao.getStatusEventCodes(null, null, null))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> statusEventCodeService.getAllStatusEventCodes());
    }

    // Helper method
    private StatusEventCode createStatusEventCode() {
        return StatusEventCode.builder()
                .eventCode("A")
                .description("Test Description")
                .classifier("EST")
                .active(true)
                .build();
    }
}
