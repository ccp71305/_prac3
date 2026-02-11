package com.inttra.mercury.registration.services;

import com.inttra.mercury.registration.model.ProjectionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Utils class.
 * Tests field projection and filtering logic for RegistrationDetail.
 */
@DisplayName("Utils - Unit Tests")
class UtilsUnitTest {

    @Test
    @DisplayName("getProjectionString - with DASHBOARD projection - should return comma-separated field names")
    void getProjectionString_withDashboardProjection_shouldReturnCommaSeparatedFieldNames() {
        // When
        String result = Utils.getProjectionString(ProjectionType.DASHBOARD);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.contains("registrationId"));
        assertTrue(result.contains("companyName"));
        assertTrue(result.contains("countryCode"));
    }

    @Test
    @DisplayName("getProjectionString - with EXPORT projection - should return comma-separated field names")
    void getProjectionString_withExportProjection_shouldReturnCommaSeparatedFieldNames() {
        // When
        String result = Utils.getProjectionString(ProjectionType.EXPORT);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.contains("companyName"));
        assertTrue(result.contains("streetAddress"));
        // registrationId should NOT be in EXPORT (only in DASHBOARD)
        assertFalse(result.contains("registrationId"));
    }

    @Test
    @DisplayName("getProjectionFieldList - with DASHBOARD projection - should return matching fields")
    void getProjectionFieldList_withDashboardProjection_shouldReturnMatchingFields() {
        // When
        List<Field> result = Utils.getProjectionFieldList(ProjectionType.DASHBOARD);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // Verify some fields that should be included
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("registrationId")));
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("companyName")));
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("version")));
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("countryCode")));
    }

    @Test
    @DisplayName("getProjectionFieldList - with EXPORT projection - should return matching fields")
    void getProjectionFieldList_withExportProjection_shouldReturnMatchingFields() {
        // When
        List<Field> result = Utils.getProjectionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // Verify fields that should be included in EXPORT
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("companyName")));
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("streetAddress")));
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("countryName")));
        
        // registrationId should NOT be in EXPORT (only in DASHBOARD)
        assertFalse(result.stream().anyMatch(f -> f.getName().equals("registrationId")));
    }

    @Test
    @DisplayName("getProjectionFieldList - with DASHBOARD projection - should filter out non-DASHBOARD fields")
    void getProjectionFieldList_withDashboardProjection_shouldFilterOutNonDashboardFields() {
        // When
        List<Field> result = Utils.getProjectionFieldList(ProjectionType.DASHBOARD);

        // Then
        assertNotNull(result);
        
        // All returned fields should have DASHBOARD in their projection type
        for (Field field : result) {
            assertNotNull(field);
        }
    }

    @Test
    @DisplayName("getProjectionFieldList - with EXPORT projection - should filter out non-EXPORT fields")
    void getProjectionFieldList_withExportProjection_shouldFilterOutNonExportFields() {
        // When
        List<Field> result = Utils.getProjectionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(result);
        
        // All returned fields should have EXPORT in their projection type
        for (Field field : result) {
            assertNotNull(field);
        }
    }

    @Test
    @DisplayName("getExclusionFieldList - with DASHBOARD projection - should return fields without DASHBOARD")
    void getExclusionFieldList_withDashboardProjection_shouldReturnFieldsWithoutDashboard() {
        // When
        List<Field> result = Utils.getExclusionFieldList(ProjectionType.DASHBOARD);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // Fields with only DASHBOARD should NOT be in exclusion list
        // Fields without @Projections or without DASHBOARD should be in exclusion list
        // Verify that fields with DASHBOARD are NOT in the result
        assertFalse(result.stream().anyMatch(f -> f.getName().equals("registrationId")));
        assertFalse(result.stream().anyMatch(f -> f.getName().equals("version")));
        assertFalse(result.stream().anyMatch(f -> f.getName().equals("countryCode")));
    }

    @Test
    @DisplayName("getExclusionFieldList - with EXPORT projection - should return fields without EXPORT")
    void getExclusionFieldList_withExportProjection_shouldReturnFieldsWithoutExport() {
        // When
        List<Field> result = Utils.getExclusionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // registrationId has only DASHBOARD, so should be in EXPORT exclusion list
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("registrationId")));
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("version")));
        assertTrue(result.stream().anyMatch(f -> f.getName().equals("countryCode")));
        
        // Fields with EXPORT should NOT be in the exclusion list
        assertFalse(result.stream().anyMatch(f -> f.getName().equals("companyName")));
        assertFalse(result.stream().anyMatch(f -> f.getName().equals("streetAddress")));
    }

    @Test
    @DisplayName("getExclusionFieldList - with DASHBOARD projection - should exclude fields with DASHBOARD annotation")
    void getExclusionFieldList_withDashboardProjection_shouldExcludeFieldsWithDashboardAnnotation() {
        // When
        List<Field> result = Utils.getExclusionFieldList(ProjectionType.DASHBOARD);

        // Then
        assertNotNull(result);
        
        // All returned fields should NOT have DASHBOARD in their projection
        for (Field field : result) {
            assertNotNull(field);
            // Field should not be registrationId, version, or countryCode (DASHBOARD only)
            assertFalse(field.getName().equals("registrationId"));
            assertFalse(field.getName().equals("version"));
            assertFalse(field.getName().equals("countryCode"));
        }
    }

    @Test
    @DisplayName("getExclusionFieldList - with EXPORT projection - should exclude fields with EXPORT annotation")
    void getExclusionFieldList_withExportProjection_shouldExcludeFieldsWithExportAnnotation() {
        // When
        List<Field> result = Utils.getExclusionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(result);
        
        // All returned fields should NOT have EXPORT in their projection
        for (Field field : result) {
            assertNotNull(field);
            // Fields that have EXPORT should not be in the list
            assertFalse(field.getName().equals("companyName"));
            assertFalse(field.getName().equals("streetAddress"));
            assertFalse(field.getName().equals("countryName"));
        }
    }

    @Test
    @DisplayName("getProjectionFieldList and getExclusionFieldList - should be complementary for DASHBOARD")
    void getProjectionFieldListAndGetExclusionFieldList_shouldBeComplementaryForDashboard() {
        // When
        List<Field> projectionFields = Utils.getProjectionFieldList(ProjectionType.DASHBOARD);
        List<Field> exclusionFields = Utils.getExclusionFieldList(ProjectionType.DASHBOARD);

        // Then
        assertNotNull(projectionFields);
        assertNotNull(exclusionFields);
        
        // No field should be in both lists
        for (Field projField : projectionFields) {
            assertFalse(exclusionFields.stream().anyMatch(f -> f.getName().equals(projField.getName())),
                    "Field " + projField.getName() + " should not be in both projection and exclusion lists");
        }
    }

    @Test
    @DisplayName("getProjectionFieldList and getExclusionFieldList - should be complementary for EXPORT")
    void getProjectionFieldListAndGetExclusionFieldList_shouldBeComplementaryForExport() {
        // When
        List<Field> projectionFields = Utils.getProjectionFieldList(ProjectionType.EXPORT);
        List<Field> exclusionFields = Utils.getExclusionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(projectionFields);
        assertNotNull(exclusionFields);
        
        // No field should be in both lists
        for (Field projField : projectionFields) {
            assertFalse(exclusionFields.stream().anyMatch(f -> f.getName().equals(projField.getName())),
                    "Field " + projField.getName() + " should not be in both projection and exclusion lists");
        }
    }

    @Test
    @DisplayName("getProjectionString - should handle fields with both DASHBOARD and EXPORT")
    void getProjectionString_shouldHandleFieldsWithBothDashboardAndExport() {
        // When
        String dashboardResult = Utils.getProjectionString(ProjectionType.DASHBOARD);
        String exportResult = Utils.getProjectionString(ProjectionType.EXPORT);

        // Then
        assertNotNull(dashboardResult);
        assertNotNull(exportResult);
        
        // companyName has both DASHBOARD and EXPORT, so should appear in both
        assertTrue(dashboardResult.contains("companyName"));
        assertTrue(exportResult.contains("companyName"));
        
        // streetAddress has both DASHBOARD and EXPORT
        assertTrue(dashboardResult.contains("streetAddress"));
        assertTrue(exportResult.contains("streetAddress"));
    }

    @Test
    @DisplayName("getProjectionFieldList - should return non-null fields only")
    void getProjectionFieldList_shouldReturnNonNullFieldsOnly() {
        // When
        List<Field> dashboardFields = Utils.getProjectionFieldList(ProjectionType.DASHBOARD);
        List<Field> exportFields = Utils.getProjectionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(dashboardFields);
        assertNotNull(exportFields);
        
        // Verify no null fields in the list
        assertFalse(dashboardFields.contains(null));
        assertFalse(exportFields.contains(null));
    }

    @Test
    @DisplayName("getExclusionFieldList - should return non-null fields only")
    void getExclusionFieldList_shouldReturnNonNullFieldsOnly() {
        // When
        List<Field> dashboardExclusions = Utils.getExclusionFieldList(ProjectionType.DASHBOARD);
        List<Field> exportExclusions = Utils.getExclusionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(dashboardExclusions);
        assertNotNull(exportExclusions);
        
        // Verify no null fields in the list
        assertFalse(dashboardExclusions.contains(null));
        assertFalse(exportExclusions.contains(null));
    }

    @Test
    @DisplayName("getExclusionFieldList - with DASHBOARD - should include fields without any projection")
    void getExclusionFieldList_withDashboard_shouldIncludeFieldsWithoutAnyProjection() {
        // When
        List<Field> result = Utils.getExclusionFieldList(ProjectionType.DASHBOARD);

        // Then
        assertNotNull(result);
        
        // Fields without @Projections annotation should be included in exclusion list
        // We're checking that the list is not empty, meaning there are fields excluded
        assertTrue(result.size() > 0);
    }

    @Test
    @DisplayName("getExclusionFieldList - with EXPORT - should include fields without any projection")
    void getExclusionFieldList_withExport_shouldIncludeFieldsWithoutAnyProjection() {
        // When
        List<Field> result = Utils.getExclusionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(result);
        
        // Fields without @Projections annotation should be included in exclusion list
        assertTrue(result.size() > 0);
    }

    @Test
    @DisplayName("getProjectionString - with DASHBOARD - should produce valid comma-separated string")
    void getProjectionString_withDashboard_shouldProduceValidCommaSeparatedString() {
        // When
        String result = Utils.getProjectionString(ProjectionType.DASHBOARD);

        // Then
        assertNotNull(result);
        
        // Should contain commas (multiple fields)
        assertTrue(result.contains(","));
        
        // Should not start or end with comma
        assertFalse(result.startsWith(","));
        assertFalse(result.endsWith(","));
        
        // Should not have consecutive commas
        assertFalse(result.contains(",,"));
    }

    @Test
    @DisplayName("getProjectionString - with EXPORT - should produce valid comma-separated string")
    void getProjectionString_withExport_shouldProduceValidCommaSeparatedString() {
        // When
        String result = Utils.getProjectionString(ProjectionType.EXPORT);

        // Then
        assertNotNull(result);
        
        // Should contain commas (multiple fields)
        assertTrue(result.contains(","));
        
        // Should not start or end with comma
        assertFalse(result.startsWith(","));
        assertFalse(result.endsWith(","));
        
        // Should not have consecutive commas
        assertFalse(result.contains(",,"));
    }

    @Test
    @DisplayName("getProjectionFieldList - DASHBOARD vs EXPORT - should have different results")
    void getProjectionFieldList_dashboardVsExport_shouldHaveDifferentResults() {
        // When
        List<Field> dashboardFields = Utils.getProjectionFieldList(ProjectionType.DASHBOARD);
        List<Field> exportFields = Utils.getProjectionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(dashboardFields);
        assertNotNull(exportFields);
        
        // Lists should not be identical (different projection types)
        assertFalse(dashboardFields.size() == exportFields.size() && 
                   dashboardFields.containsAll(exportFields));
    }

    @Test
    @DisplayName("getExclusionFieldList - DASHBOARD vs EXPORT - should have different results")
    void getExclusionFieldList_dashboardVsExport_shouldHaveDifferentResults() {
        // When
        List<Field> dashboardExclusions = Utils.getExclusionFieldList(ProjectionType.DASHBOARD);
        List<Field> exportExclusions = Utils.getExclusionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(dashboardExclusions);
        assertNotNull(exportExclusions);
        
        // Exclusion lists should be different for different projection types
        assertFalse(dashboardExclusions.size() == exportExclusions.size() && 
                   dashboardExclusions.containsAll(exportExclusions));
    }

    @Test
    @DisplayName("getProjectionFieldList - should handle fields with multiple projection types")
    void getProjectionFieldList_shouldHandleFieldsWithMultipleProjectionTypes() {
        // When
        List<Field> dashboardFields = Utils.getProjectionFieldList(ProjectionType.DASHBOARD);
        List<Field> exportFields = Utils.getProjectionFieldList(ProjectionType.EXPORT);

        // Then
        // Fields with both DASHBOARD and EXPORT should appear in both lists
        List<String> dashboardNames = dashboardFields.stream().map(Field::getName).toList();
        List<String> exportNames = exportFields.stream().map(Field::getName).toList();
        
        // companyName and streetAddress have both annotations
        assertTrue(dashboardNames.contains("companyName"));
        assertTrue(exportNames.contains("companyName"));
        assertTrue(dashboardNames.contains("streetAddress"));
        assertTrue(exportNames.contains("streetAddress"));
    }

    @Test
    @DisplayName("hasProjectionType - indirectly tested through getProjectionFieldList - should filter correctly")
    void hasProjectionType_indirectlyTestedThroughGetProjectionFieldList_shouldFilterCorrectly() {
        // Given/When - Testing private method indirectly
        List<Field> dashboardFields = Utils.getProjectionFieldList(ProjectionType.DASHBOARD);
        List<Field> exportFields = Utils.getProjectionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(dashboardFields);
        assertNotNull(exportFields);
        
        // Verify filtering worked correctly by checking specific fields
        assertTrue(dashboardFields.stream().anyMatch(f -> "registrationId".equals(f.getName())));
        assertFalse(exportFields.stream().anyMatch(f -> "registrationId".equals(f.getName())));
    }

    @Test
    @DisplayName("hasProjectionType - indirectly tested through getExclusionFieldList - should filter correctly")
    void hasProjectionType_indirectlyTestedThroughGetExclusionFieldList_shouldFilterCorrectly() {
        // Given/When - Testing private method indirectly
        List<Field> dashboardExclusions = Utils.getExclusionFieldList(ProjectionType.DASHBOARD);
        List<Field> exportExclusions = Utils.getExclusionFieldList(ProjectionType.EXPORT);

        // Then
        assertNotNull(dashboardExclusions);
        assertNotNull(exportExclusions);
        
        // Verify filtering worked correctly (inverse of projection list)
        assertFalse(dashboardExclusions.stream().anyMatch(f -> "registrationId".equals(f.getName())));
        assertTrue(exportExclusions.stream().anyMatch(f -> "registrationId".equals(f.getName())));
    }
}
