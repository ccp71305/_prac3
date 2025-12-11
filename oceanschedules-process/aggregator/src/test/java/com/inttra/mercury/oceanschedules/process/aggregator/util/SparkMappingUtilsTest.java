package com.inttra.mercury.oceanschedules.process.aggregator.util;

import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.RowFactory;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Disabled("Disabled due to Spark module access issues")
class SparkMappingUtilsTest {

    private static SparkSession sparkSession;

    @BeforeAll
    static void setUp() {
        sparkSession = SparkSession.builder()
                .appName("SparkMappingUtilsTest")
                .master("local[*]")
                .config("spark.sql.warehouse.dir", "target/spark-warehouse")
                .config("spark.driver.host", "localhost")
                .getOrCreate();
        sparkSession.sparkContext().setLogLevel("ERROR");
    }

    @AfterAll
    static void tearDown() {
        if (sparkSession != null) {
            sparkSession.stop();
        }
    }

    @Test
    void testFormatInttraScheduleDates_withValidData_shouldFormatAllDates() {
        // Arrange
        InttraSchedule schedule1 = new InttraSchedule();
        schedule1.setScac("MAEU");
        schedule1.setOriginDepartureDate(LocalDateTime.of(2024, 1, 15, 10, 30, 0));
        schedule1.setOriginArrivalDate(LocalDateTime.of(2024, 1, 14, 8, 0, 0));
        schedule1.setDestinationArrivalDate(LocalDateTime.of(2024, 1, 25, 14, 0, 0));
        schedule1.setDestinationDepartureDate(LocalDateTime.of(2024, 1, 26, 16, 0, 0));

        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                Arrays.asList(schedule1),
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.count());
        
        Row row = result.first();
        assertEquals("2024-01-15 10:30:00", row.getAs("originDepartureDate"));
        assertEquals("2024-01-14 08:00:00", row.getAs("originArrivalDate"));
        assertEquals("2024-01-25 14:00:00", row.getAs("destinationArrivalDate"));
        assertEquals("2024-01-26 16:00:00", row.getAs("destinationDepartureDate"));
    }

    @Test
    void testFormatInttraScheduleDates_withNullDates_shouldHandleGracefully() {
        // Arrange
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac("TEST");
        schedule.setOriginDepartureDate(null);
        schedule.setOriginArrivalDate(null);
        schedule.setDestinationArrivalDate(null);
        schedule.setDestinationDepartureDate(null);

        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                Arrays.asList(schedule),
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.count());
        
        Row row = result.first();
        assertNull(row.getAs("originDepartureDate"));
        assertNull(row.getAs("originArrivalDate"));
        assertNull(row.getAs("destinationArrivalDate"));
        assertNull(row.getAs("destinationDepartureDate"));
    }

    @Test
    void testFormatInttraScheduleDates_withMultipleRecords_shouldProcessAll() {
        // Arrange
        InttraSchedule schedule1 = new InttraSchedule();
        schedule1.setScac("MAEU");
        schedule1.setOriginDepartureDate(LocalDateTime.of(2024, 1, 15, 10, 0, 0));

        InttraSchedule schedule2 = new InttraSchedule();
        schedule2.setScac("MSCU");
        schedule2.setOriginDepartureDate(LocalDateTime.of(2024, 2, 20, 14, 30, 0));

        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                Arrays.asList(schedule1, schedule2),
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.count());
    }

    @Test
    void testFormatInttraScheduleDates_withEmptyDataset_shouldReturnEmpty() {
        // Arrange
        List<InttraSchedule> emptyList = new ArrayList<>();
        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                emptyList,
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.count());
    }

    @Test
    void testFormatInttraScheduleDates_withCutoffDates_shouldFormatCutoffFields() {
        // Arrange
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac("MAEU");
        schedule.setTerminalCutoff(LocalDateTime.of(2024, 1, 10, 12, 0, 0));
        schedule.setBkCutoff(LocalDateTime.of(2024, 1, 9, 10, 0, 0));
        schedule.setSiCutoff(LocalDateTime.of(2024, 1, 8, 15, 0, 0));

        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                Arrays.asList(schedule),
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.count());
        
        Row row = result.first();
        assertEquals("2024-01-10 12:00:00", row.getAs("terminalCutoff"));
        assertEquals("2024-01-09 10:00:00", row.getAs("bkCutoff"));
        assertEquals("2024-01-08 15:00:00", row.getAs("siCutoff"));
    }

    @Test
    void testFormatInttraScheduleDates_withCreatedDate_shouldFormatCreatedDate() {
        // Arrange
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac("MAEU");
        schedule.setCreatedDate(LocalDateTime.of(2024, 1, 1, 9, 30, 15));

        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                Arrays.asList(schedule),
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.count());
        
        Row row = result.first();
        assertEquals("2024-01-01 09:30:15", row.getAs("createdDate"));
    }

    @Test
    void testFormatInttraScheduleDates_withAllCutoffDates_shouldFormatAllCutoffFields() {
        // Arrange
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac("MAEU");
        schedule.setEstimatedTerminalCutoff(LocalDateTime.of(2024, 1, 11, 11, 0, 0));
        schedule.setTerminalCutoff(LocalDateTime.of(2024, 1, 10, 12, 0, 0));
        schedule.setBkCutoff(LocalDateTime.of(2024, 1, 9, 10, 0, 0));
        schedule.setSiCutoff(LocalDateTime.of(2024, 1, 8, 15, 0, 0));
        schedule.setHazBkCutoff(LocalDateTime.of(2024, 1, 7, 14, 0, 0));
        schedule.setVgmCutoff(LocalDateTime.of(2024, 1, 6, 13, 0, 0));
        schedule.setReeferCutoff(LocalDateTime.of(2024, 1, 5, 12, 0, 0));

        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                Arrays.asList(schedule),
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.count());
        
        Row row = result.first();
        assertEquals("2024-01-11 11:00:00", row.getAs("estimatedTerminalCutoff"));
        assertEquals("2024-01-10 12:00:00", row.getAs("terminalCutoff"));
        assertEquals("2024-01-09 10:00:00", row.getAs("bkCutoff"));
        assertEquals("2024-01-08 15:00:00", row.getAs("siCutoff"));
        assertEquals("2024-01-07 14:00:00", row.getAs("hazBkCutoff"));
        assertEquals("2024-01-06 13:00:00", row.getAs("vgmCutoff"));
        assertEquals("2024-01-05 12:00:00", row.getAs("reeferCutoff"));
    }

    @Test
    void testFormatInttraScheduleDates_dateFormatConsistency_shouldUseElasticFormat() {
        // Arrange
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac("MAEU");
        schedule.setOriginDepartureDate(LocalDateTime.of(2024, 12, 31, 23, 59, 59));

        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                Arrays.asList(schedule),
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        Row row = result.first();
        String formattedDate = row.getAs("originDepartureDate");
        
        // Verify format matches "yyyy-MM-dd HH:mm:ss"
        assertTrue(formattedDate.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
        assertEquals("2024-12-31 23:59:59", formattedDate);
    }

    @Test
    void testFormatInttraScheduleDates_withMixedNullAndValidDates_shouldHandleBoth() {
        // Arrange
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac("MAEU");
        schedule.setOriginDepartureDate(LocalDateTime.of(2024, 1, 15, 10, 0, 0));
        schedule.setOriginArrivalDate(null);
        schedule.setDestinationArrivalDate(LocalDateTime.of(2024, 1, 25, 14, 0, 0));
        schedule.setDestinationDepartureDate(null);

        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                Arrays.asList(schedule),
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        Row row = result.first();
        assertEquals("2024-01-15 10:00:00", row.getAs("originDepartureDate"));
        assertNull(row.getAs("originArrivalDate"));
        assertEquals("2024-01-25 14:00:00", row.getAs("destinationArrivalDate"));
        assertNull(row.getAs("destinationDepartureDate"));
    }

    @Test
    void testFormatInttraScheduleDates_resultSchema_shouldContainAllExpectedColumns() {
        // Arrange
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac("MAEU");

        Dataset<InttraSchedule> dataset = sparkSession.createDataset(
                Arrays.asList(schedule),
                org.apache.spark.sql.Encoders.bean(InttraSchedule.class)
        );

        // Act
        Dataset<Row> result = SparkMappingUtils.formatInttraScheduleDates(sparkSession, dataset);

        // Assert
        assertNotNull(result);
        List<String> columnNames = Arrays.asList(result.columns());
        
        assertTrue(columnNames.contains("originDepartureDate"));
        assertTrue(columnNames.contains("originArrivalDate"));
        assertTrue(columnNames.contains("destinationArrivalDate"));
        assertTrue(columnNames.contains("destinationDepartureDate"));
        assertTrue(columnNames.contains("estimatedTerminalCutoff"));
        assertTrue(columnNames.contains("terminalCutoff"));
        assertTrue(columnNames.contains("bkCutoff"));
        assertTrue(columnNames.contains("siCutoff"));
        assertTrue(columnNames.contains("hazBkCutoff"));
        assertTrue(columnNames.contains("vgmCutoff"));
        assertTrue(columnNames.contains("reeferCutoff"));
        assertTrue(columnNames.contains("createdDate"));
        assertTrue(columnNames.contains("legs"));
    }
}
