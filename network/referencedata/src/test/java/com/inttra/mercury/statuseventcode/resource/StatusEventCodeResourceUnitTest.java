package com.inttra.mercury.statuseventcode.resource;

import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import com.inttra.mercury.statuseventcode.service.StatusEventCodeService;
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
@DisplayName("StatusEventCodeResource - Unit Tests")
class StatusEventCodeResourceUnitTest {

    @Mock
    private StatusEventCodeService statusEventCodeService;

    @InjectMocks
    private StatusEventCodeResource statusEventCodeResource;

    @Test
    @DisplayName("getStatEventCodes - with null parameters - should delegate to service")
    void getStatEventCodes_withNullParameters_shouldDelegateToService() {
        when(statusEventCodeService.getStatusEventCodes(null, null, null))
                .thenReturn(Collections.emptyList());

        List<StatusEventCode> result = statusEventCodeResource.getStatEventCodes(null, null, null);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(statusEventCodeService, times(1)).getStatusEventCodes(null, null, null);
    }

    @Test
    @DisplayName("getStatEventCodes - with eventCode only - should delegate to service")
    void getStatEventCodes_withEventCodeOnly_shouldDelegateToService() {
        String eventCode = "A";
        when(statusEventCodeService.getStatusEventCodes(eventCode, null, null))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeResource.getStatEventCodes(eventCode, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeService, times(1)).getStatusEventCodes(eventCode, null, null);
    }

    @Test
    @DisplayName("getStatEventCodes - with classifier only - should delegate to service")
    void getStatEventCodes_withClassifierOnly_shouldDelegateToService() {
        String classifier = "EST";
        when(statusEventCodeService.getStatusEventCodes(null, classifier, null))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeResource.getStatEventCodes(null, classifier, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeService, times(1)).getStatusEventCodes(null, classifier, null);
    }

    @Test
    @DisplayName("getStatEventCodes - with description only - should delegate to service")
    void getStatEventCodes_withDescriptionOnly_shouldDelegateToService() {
        String description = "Rail Departure";
        when(statusEventCodeService.getStatusEventCodes(null, null, description))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeResource.getStatEventCodes(null, null, description);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeService, times(1)).getStatusEventCodes(null, null, description);
    }

    @Test
    @DisplayName("getStatEventCodes - with all parameters - should delegate to service")
    void getStatEventCodes_withAllParameters_shouldDelegateToService() {
        String eventCode = "A";
        String classifier = "EST";
        String description = "Rail Departure";
        when(statusEventCodeService.getStatusEventCodes(eventCode, classifier, description))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeResource.getStatEventCodes(eventCode, classifier, description);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeService, times(1)).getStatusEventCodes(eventCode, classifier, description);
    }

    @Test
    @DisplayName("getStatEventCodes - with eventCode and classifier - should delegate to service")
    void getStatEventCodes_withEventCodeAndClassifier_shouldDelegateToService() {
        String eventCode = "A";
        String classifier = "EST";
        when(statusEventCodeService.getStatusEventCodes(eventCode, classifier, null))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeResource.getStatEventCodes(eventCode, classifier, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeService, times(1)).getStatusEventCodes(eventCode, classifier, null);
    }

    @Test
    @DisplayName("getStatEventCodes - with eventCode and description - should delegate to service")
    void getStatEventCodes_withEventCodeAndDescription_shouldDelegateToService() {
        String eventCode = "A";
        String description = "Rail Departure";
        when(statusEventCodeService.getStatusEventCodes(eventCode, null, description))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeResource.getStatEventCodes(eventCode, null, description);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeService, times(1)).getStatusEventCodes(eventCode, null, description);
    }

    @Test
    @DisplayName("getStatEventCodes - with classifier and description - should delegate to service")
    void getStatEventCodes_withClassifierAndDescription_shouldDelegateToService() {
        String classifier = "EST";
        String description = "Rail Departure";
        when(statusEventCodeService.getStatusEventCodes(null, classifier, description))
                .thenReturn(Collections.singletonList(createStatusEventCode()));

        List<StatusEventCode> result = statusEventCodeResource.getStatEventCodes(null, classifier, description);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(statusEventCodeService, times(1)).getStatusEventCodes(null, classifier, description);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "test"})
    @DisplayName("getStatEventCodes - with various eventCode values - should not throw")
    void getStatEventCodes_withVariousEventCodeValues_shouldNotThrow(String eventCode) {
        when(statusEventCodeService.getStatusEventCodes(eventCode, null, null))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> statusEventCodeResource.getStatEventCodes(eventCode, null, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "test"})
    @DisplayName("getStatEventCodes - with various classifier values - should not throw")
    void getStatEventCodes_withVariousClassifierValues_shouldNotThrow(String classifier) {
        when(statusEventCodeService.getStatusEventCodes(null, classifier, null))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> statusEventCodeResource.getStatEventCodes(null, classifier, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "test"})
    @DisplayName("getStatEventCodes - with various description values - should not throw")
    void getStatEventCodes_withVariousDescriptionValues_shouldNotThrow(String description) {
        when(statusEventCodeService.getStatusEventCodes(null, null, description))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> statusEventCodeResource.getStatEventCodes(null, null, description));
    }

    @Test
    @DisplayName("getStatEventCodes - with multiple results - should return all")
    void getStatEventCodes_withMultipleResults_shouldReturnAll() {
        List<StatusEventCode> expectedCodes = List.of(
                createStatusEventCode(),
                createStatusEventCode(),
                createStatusEventCode()
        );
        when(statusEventCodeService.getStatusEventCodes(null, null, null))
                .thenReturn(expectedCodes);

        List<StatusEventCode> result = statusEventCodeResource.getStatEventCodes(null, null, null);

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(statusEventCodeService, times(1)).getStatusEventCodes(null, null, null);
    }

    @Test
    @DisplayName("getAllStatusEventCodes - should delegate to service")
    void getAllStatusEventCodes_shouldDelegateToService() {
        when(statusEventCodeService.getAllStatusEventCodes())
                .thenReturn(Collections.emptyList());

        List<StatusEventCode> result = statusEventCodeResource.getAllStatusEventCodes();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(statusEventCodeService, times(1)).getAllStatusEventCodes();
    }

    @Test
    @DisplayName("getAllStatusEventCodes - with results - should return all")
    void getAllStatusEventCodes_withResults_shouldReturnAll() {
        List<StatusEventCode> expectedCodes = List.of(
                createStatusEventCode(),
                createStatusEventCode(),
                createStatusEventCode()
        );
        when(statusEventCodeService.getAllStatusEventCodes())
                .thenReturn(expectedCodes);

        List<StatusEventCode> result = statusEventCodeResource.getAllStatusEventCodes();

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(statusEventCodeService, times(1)).getAllStatusEventCodes();
    }

    @Test
    @DisplayName("getAllStatusEventCodes - should not throw")
    void getAllStatusEventCodes_shouldNotThrow() {
        when(statusEventCodeService.getAllStatusEventCodes())
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> statusEventCodeResource.getAllStatusEventCodes());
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
