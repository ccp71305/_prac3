package com.inttra.mercury.statuseventcode.persistence;

import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import com.inttra.mercury.statuseventcode.persistence.mapper.aurora.StatusEventCodeMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatusEventCodeDao - Unit Tests")
class StatusEventCodeDaoUnitTest {

    @Mock
    private StatusEventCodeMapper statusEventCodeMapper;

    @InjectMocks
    private StatusEventCodeDao dao;

    // ========== getStatusEventCodes Tests ==========

    @Test
    @DisplayName("getStatusEventCodes - with all null parameters - should pass null fields and active true to mapper")
    void getStatusEventCodes_withAllNullParameters_shouldPassNullFieldsAndActiveTrueToMapper() {
        // Given
        List<StatusEventCode> expectedResult = Arrays.asList(
                createStatusEventCode("EVT001", "TYPE_A", "Description 1"),
                createStatusEventCode("EVT002", "TYPE_B", "Description 2")
        );
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(expectedResult);

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());

        ArgumentCaptor<StatusEventCode> captor = ArgumentCaptor.forClass(StatusEventCode.class);
        verify(statusEventCodeMapper, times(1)).selectStatusEventCode(captor.capture());

        StatusEventCode capturedArg = captor.getValue();
        assertNull(capturedArg.getEventCode());
        assertNull(capturedArg.getClassifier());
        assertNull(capturedArg.getDescription());
        assertTrue(capturedArg.isActive());
    }

    @Test
    @DisplayName("getStatusEventCodes - with eventCode - should pass eventCode and active true to mapper")
    void getStatusEventCodes_withEventCode_shouldPassEventCodeAndActiveTrueToMapper() {
        // Given
        String eventCode = "EVT001";
        List<StatusEventCode> expectedResult = Collections.singletonList(createStatusEventCode(eventCode, "TYPE_A", "Description 1"));
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(expectedResult);

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(eventCode, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<StatusEventCode> captor = ArgumentCaptor.forClass(StatusEventCode.class);
        verify(statusEventCodeMapper, times(1)).selectStatusEventCode(captor.capture());

        StatusEventCode capturedArg = captor.getValue();
        assertEquals(eventCode, capturedArg.getEventCode());
        assertNull(capturedArg.getClassifier());
        assertNull(capturedArg.getDescription());
        assertTrue(capturedArg.isActive());
    }

    @Test
    @DisplayName("getStatusEventCodes - with classifier - should pass classifier and active true to mapper")
    void getStatusEventCodes_withClassifier_shouldPassClassifierAndActiveTrueToMapper() {
        // Given
        String classifier = "TYPE_A";
        List<StatusEventCode> expectedResult = Collections.singletonList(createStatusEventCode("EVT001", classifier, "Description 1"));
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(expectedResult);

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(null, classifier, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<StatusEventCode> captor = ArgumentCaptor.forClass(StatusEventCode.class);
        verify(statusEventCodeMapper, times(1)).selectStatusEventCode(captor.capture());

        StatusEventCode capturedArg = captor.getValue();
        assertNull(capturedArg.getEventCode());
        assertEquals(classifier, capturedArg.getClassifier());
        assertNull(capturedArg.getDescription());
        assertTrue(capturedArg.isActive());
    }

    @Test
    @DisplayName("getStatusEventCodes - with description - should pass description and active true to mapper")
    void getStatusEventCodes_withDescription_shouldPassDescriptionAndActiveTrueToMapper() {
        // Given
        String description = "Test Description";
        List<StatusEventCode> expectedResult = Collections.singletonList(createStatusEventCode("EVT001", "TYPE_A", description));
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(expectedResult);

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(null, null, description);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<StatusEventCode> captor = ArgumentCaptor.forClass(StatusEventCode.class);
        verify(statusEventCodeMapper, times(1)).selectStatusEventCode(captor.capture());

        StatusEventCode capturedArg = captor.getValue();
        assertNull(capturedArg.getEventCode());
        assertNull(capturedArg.getClassifier());
        assertEquals(description, capturedArg.getDescription());
        assertTrue(capturedArg.isActive());
    }

    @Test
    @DisplayName("getStatusEventCodes - with all parameters - should pass all fields and active true to mapper")
    void getStatusEventCodes_withAllParameters_shouldPassAllFieldsAndActiveTrueToMapper() {
        // Given
        String eventCode = "EVT001";
        String classifier = "TYPE_A";
        String description = "Test Description";

        List<StatusEventCode> expectedResult = Collections.singletonList(createStatusEventCode(eventCode, classifier, description));
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(expectedResult);

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(eventCode, classifier, description);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<StatusEventCode> captor = ArgumentCaptor.forClass(StatusEventCode.class);
        verify(statusEventCodeMapper, times(1)).selectStatusEventCode(captor.capture());

        StatusEventCode capturedArg = captor.getValue();
        assertEquals(eventCode, capturedArg.getEventCode());
        assertEquals(classifier, capturedArg.getClassifier());
        assertEquals(description, capturedArg.getDescription());
        assertTrue(capturedArg.isActive());
    }

    @Test
    @DisplayName("getStatusEventCodes - with empty result - should return empty list")
    void getStatusEventCodes_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(Collections.emptyList());

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("getStatusEventCodes - with eventCode and classifier - should pass both fields and active true to mapper")
    void getStatusEventCodes_withEventCodeAndClassifier_shouldPassBothFieldsAndActiveTrueToMapper() {
        // Given
        String eventCode = "EVT001";
        String classifier = "TYPE_A";

        List<StatusEventCode> expectedResult = Collections.singletonList(createStatusEventCode(eventCode, classifier, "Description"));
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(expectedResult);

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(eventCode, classifier, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<StatusEventCode> captor = ArgumentCaptor.forClass(StatusEventCode.class);
        verify(statusEventCodeMapper, times(1)).selectStatusEventCode(captor.capture());

        StatusEventCode capturedArg = captor.getValue();
        assertEquals(eventCode, capturedArg.getEventCode());
        assertEquals(classifier, capturedArg.getClassifier());
        assertNull(capturedArg.getDescription());
        assertTrue(capturedArg.isActive());
    }

    @Test
    @DisplayName("getStatusEventCodes - with eventCode and description - should pass both fields and active true to mapper")
    void getStatusEventCodes_withEventCodeAndDescription_shouldPassBothFieldsAndActiveTrueToMapper() {
        // Given
        String eventCode = "EVT001";
        String description = "Test Description";

        List<StatusEventCode> expectedResult = Collections.singletonList(createStatusEventCode(eventCode, "TYPE_A", description));
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(expectedResult);

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(eventCode, null, description);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<StatusEventCode> captor = ArgumentCaptor.forClass(StatusEventCode.class);
        verify(statusEventCodeMapper, times(1)).selectStatusEventCode(captor.capture());

        StatusEventCode capturedArg = captor.getValue();
        assertEquals(eventCode, capturedArg.getEventCode());
        assertNull(capturedArg.getClassifier());
        assertEquals(description, capturedArg.getDescription());
        assertTrue(capturedArg.isActive());
    }

    @Test
    @DisplayName("getStatusEventCodes - with classifier and description - should pass both fields and active true to mapper")
    void getStatusEventCodes_withClassifierAndDescription_shouldPassBothFieldsAndActiveTrueToMapper() {
        // Given
        String classifier = "TYPE_A";
        String description = "Test Description";

        List<StatusEventCode> expectedResult = Collections.singletonList(createStatusEventCode("EVT001", classifier, description));
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(expectedResult);

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(null, classifier, description);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<StatusEventCode> captor = ArgumentCaptor.forClass(StatusEventCode.class);
        verify(statusEventCodeMapper, times(1)).selectStatusEventCode(captor.capture());

        StatusEventCode capturedArg = captor.getValue();
        assertNull(capturedArg.getEventCode());
        assertEquals(classifier, capturedArg.getClassifier());
        assertEquals(description, capturedArg.getDescription());
        assertTrue(capturedArg.isActive());
    }

    @Test
    @DisplayName("getStatusEventCodes - always sets active to true - should verify active flag")
    void getStatusEventCodes_alwaysSetsActiveToTrue_shouldVerifyActiveFlag() {
        // Given
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(Collections.emptyList());

        // When
        dao.getStatusEventCodes("EVT001", "TYPE_A", "Description");

        // Then
        ArgumentCaptor<StatusEventCode> captor = ArgumentCaptor.forClass(StatusEventCode.class);
        verify(statusEventCodeMapper, times(1)).selectStatusEventCode(captor.capture());

        StatusEventCode capturedArg = captor.getValue();
        assertTrue(capturedArg.isActive(), "Active flag should always be set to true");
    }

    @Test
    @DisplayName("getStatusEventCodes - with multiple results - should return all results")
    void getStatusEventCodes_withMultipleResults_shouldReturnAllResults() {
        // Given
        List<StatusEventCode> expectedResult = Arrays.asList(
                createStatusEventCode("EVT001", "TYPE_A", "Description 1"),
                createStatusEventCode("EVT002", "TYPE_A", "Description 2"),
                createStatusEventCode("EVT003", "TYPE_A", "Description 3")
        );
        when(statusEventCodeMapper.selectStatusEventCode(any(StatusEventCode.class))).thenReturn(expectedResult);

        // When
        List<StatusEventCode> result = dao.getStatusEventCodes(null, "TYPE_A", null);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    // ========== Helper Methods ==========

    private StatusEventCode createStatusEventCode(String eventCode, String classifier, String description) {
        return StatusEventCode.builder()
                .eventCode(eventCode)
                .classifier(classifier)
                .description(description)
                .active(true)
                .build();
    }
}
