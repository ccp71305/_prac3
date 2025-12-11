package com.inttra.mercury.oceanschedules.process.aggregator.util;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class s3UtilsTest {

    @Test
    void testGetLatestDateFolder_withValidDates_returnsLatestDate() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-01-15",
                "path/to/2024-01-20",
                "path/to/2024-01-10"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", false);

        // Then
        assertThat(result).isEqualTo("2024-01-20");
    }

    @Test
    void testGetLatestDateFolder_withSecondLatest_returnsSecondLatestDate() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-01-15",
                "path/to/2024-01-20",
                "path/to/2024-01-10"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", true);

        // Then
        assertThat(result).isEqualTo("2024-01-15");
    }

    @Test
    void testGetLatestDateFolder_withOnlyOneDate_andSecondLatest_returnsNull() {
        // Given
        List<String> subFolders = Collections.singletonList("path/to/2024-01-15");

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", true);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void testGetLatestDateFolder_withEmptyList_returnsNull() {
        // Given
        List<String> subFolders = Collections.emptyList();

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", false);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void testGetLatestDateFolder_withInvalidDateFormat_skipsInvalidDates() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-01-15",
                "path/to/invalid-date",
                "path/to/2024-01-20",
                "path/to/not-a-date"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", false);

        // Then
        assertThat(result).isEqualTo("2024-01-20");
    }

    @Test
    void testGetLatestDateFolder_withOnlyInvalidDates_returnsNull() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/invalid-date",
                "path/to/not-a-date",
                "path/to/2024-13-45"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", false);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void testGetLatestDateFolder_withDifferentDateFormats_handlesCorrectFormat() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-01-15",
                "path/to/01-15-2024",  // wrong format
                "path/to/2024-12-31",
                "path/to/20240115"      // wrong format
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2025-01-01", false);

        // Then
        assertThat(result).isEqualTo("2024-12-31");
    }

    @Test
    void testGetLatestDateFolder_withNestedPaths_extractsLastSegment() {
        // Given
        List<String> subFolders = Arrays.asList(
                "s3://bucket/folder/subfolder/2024-01-15",
                "s3://bucket/folder/subfolder/2024-01-20",
                "s3://bucket/folder/subfolder/2024-01-10"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", false);

        // Then
        assertThat(result).isEqualTo("2024-01-20");
    }

    @Test
    void testGetLatestDateFolder_withUnorderedDates_returnsSortedLatest() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-06-15",
                "path/to/2024-01-20",
                "path/to/2024-12-31",
                "path/to/2024-03-10"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2025-01-01", false);

        // Then
        assertThat(result).isEqualTo("2024-12-31");
    }

    @Test
    void testGetLatestDateFolder_withThreeDates_andSecondLatest_returnsSecond() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-01-10",
                "path/to/2024-01-15",
                "path/to/2024-01-20"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", true);

        // Then
        assertThat(result).isEqualTo("2024-01-15");
    }

    @Test
    void testGetS3PathForFolder_withTrailingSlash_keepsSlash() {
        // Given
        String bucket = "my-bucket";
        String folder = "my-folder/";

        // When
        String result = s3Utils.getS3PathForFolder(bucket, folder);

        // Then
        assertThat(result).isEqualTo("s3a://my-bucket/my-folder/");
    }

    @Test
    void testGetS3PathForFolder_withoutTrailingSlash_addsSlash() {
        // Given
        String bucket = "my-bucket";
        String folder = "my-folder";

        // When
        String result = s3Utils.getS3PathForFolder(bucket, folder);

        // Then
        assertThat(result).isEqualTo("s3a://my-bucket/my-folder/");
    }

    @Test
    void testGetS3PathForFolder_withNestedFolder_formatsCorrectly() {
        // Given
        String bucket = "my-bucket";
        String folder = "parent/child/grandchild";

        // When
        String result = s3Utils.getS3PathForFolder(bucket, folder);

        // Then
        assertThat(result).isEqualTo("s3a://my-bucket/parent/child/grandchild/");
    }

    @Test
    void testGetS3PathForFolder_withEmptyFolder_addsSlash() {
        // Given
        String bucket = "my-bucket";
        String folder = "";

        // When
        String result = s3Utils.getS3PathForFolder(bucket, folder);

        // Then
        assertThat(result).isEqualTo("s3a://my-bucket//");
    }

    @Test
    void testGetS3Path_withValidParameters_returnsFormattedPath() {
        // Given
        String s3WorkspaceBucket = "workspace-bucket";
        String scac = "MAEU";
        String processDate = "2024-01-15";
        String path = "aggregator/output";

        // When
        String result = s3Utils.getS3Path(s3WorkspaceBucket, scac, processDate, path);

        // Then
        assertThat(result).isEqualTo("s3a://workspace-bucket/aggregator/output/MAEU/2024-01-15");
    }

    @Test
    void testGetS3Path_withDifferentScac_returnsCorrectPath() {
        // Given
        String s3WorkspaceBucket = "my-bucket";
        String scac = "HLCU";
        String processDate = "2024-12-31";
        String path = "data/processed";

        // When
        String result = s3Utils.getS3Path(s3WorkspaceBucket, scac, processDate, path);

        // Then
        assertThat(result).isEqualTo("s3a://my-bucket/data/processed/HLCU/2024-12-31");
    }

    @Test
    void testGetS3Path_withNestedPath_formatsCorrectly() {
        // Given
        String s3WorkspaceBucket = "bucket";
        String scac = "TEST";
        String processDate = "2024-06-15";
        String path = "level1/level2/level3";

        // When
        String result = s3Utils.getS3Path(s3WorkspaceBucket, scac, processDate, path);

        // Then
        assertThat(result).isEqualTo("s3a://bucket/level1/level2/level3/TEST/2024-06-15");
    }

    @Test
    void testGetS3Path_withSpecialCharactersInScac_formatsCorrectly() {
        // Given
        String s3WorkspaceBucket = "bucket";
        String scac = "SCAC-123";
        String processDate = "2024-01-01";
        String path = "output";

        // When
        String result = s3Utils.getS3Path(s3WorkspaceBucket, scac, processDate, path);

        // Then
        assertThat(result).isEqualTo("s3a://bucket/output/SCAC-123/2024-01-01");
    }

    @Test
    void testGetLatestDateFolder_withSameDates_returnsOne() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-01-15",
                "path/to/2024-01-15",
                "path/to/2024-01-15"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-20", false);

        // Then
        assertThat(result).isEqualTo("2024-01-15");
    }

    @Test
    void testGetLatestDateFolder_withLeapYearDate_handlesCorrectly() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-02-28",
                "path/to/2024-02-29",  // leap year
                "path/to/2024-03-01"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-03-10", false);

        // Then
        assertThat(result).isEqualTo("2024-03-01");
    }

    @Test
    void testGetLatestDateFolder_withInvalidLeapYear_skipsInvalidDate() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2023-02-28",
                "path/to/2023-02-29",  // not a leap year - invalid
                "path/to/2023-03-01"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2023-03-10", false);

        // Then
        assertThat(result).isEqualTo("2023-03-01");
    }

    @Test
    void testGetLatestDateFolder_withMixedValidAndInvalid_returnsLatestValid() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-01-15",
                "path/to/invalid",
                "path/to/2024-01-20",
                "path/to/2024/01/10",  // wrong format
                "path/to/2024-01-18"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", false);

        // Then
        assertThat(result).isEqualTo("2024-01-20");
    }

    @Test
    void testGetLatestDateFolder_withSecondLatest_andInvalidDates_returnsSecondValid() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2024-01-15",
                "path/to/invalid-date",
                "path/to/2024-01-20",
                "path/to/2024-01-10"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-25", true);

        // Then
        assertThat(result).isEqualTo("2024-01-15");
    }

    @Test
    void testGetS3PathForFolder_withMultipleSlashes_preservesStructure() {
        // Given
        String bucket = "bucket";
        String folder = "folder1/folder2/";

        // When
        String result = s3Utils.getS3PathForFolder(bucket, folder);

        // Then
        assertThat(result).isEqualTo("s3a://bucket/folder1/folder2/");
    }

    @Test
    void testGetS3Path_withEmptyPath_formatsCorrectly() {
        // Given
        String s3WorkspaceBucket = "bucket";
        String scac = "SCAC";
        String processDate = "2024-01-01";
        String path = "";

        // When
        String result = s3Utils.getS3Path(s3WorkspaceBucket, scac, processDate, path);

        // Then
        assertThat(result).isEqualTo("s3a://bucket//SCAC/2024-01-01");
    }

    @Test
    void testGetLatestDateFolder_withFutureDates_returnsLatestFutureDate() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2025-01-15",
                "path/to/2025-06-20",
                "path/to/2025-12-31"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2026-01-01", false);

        // Then
        assertThat(result).isEqualTo("2025-12-31");
    }

    @Test
    void testGetLatestDateFolder_withPastDates_returnsLatestPastDate() {
        // Given
        List<String> subFolders = Arrays.asList(
                "path/to/2020-01-15",
                "path/to/2021-06-20",
                "path/to/2022-12-31"
        );

        // When
        String result = s3Utils.getLatestDateFolder(subFolders, "2024-01-01", false);

        // Then
        assertThat(result).isEqualTo("2022-12-31");
    }
}
