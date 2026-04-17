package com.inttra.mercury.visibility.inbound.util;

import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility for parsing CSV files into CargoVisibilityRequest objects
 */
@Slf4j
public class CsvParserUtil {

    @Inject
    public CsvParserUtil() {
        // Default constructor for CDI
    }

    /**
     * Parse CSV from byte array
     */
    public List<CargoVisibilityRequest> parseFromBytes(byte[] csvContent) throws Exception {
        InputStream inputStream = new ByteArrayInputStream(csvContent);
        return parse(inputStream);
    }

    /**
     * Parse CSV input stream into list of CargoVisibilityRequest objects
     * Expected CSV format with header: carrier_scac,booking_number,bill_of_lading_number
     * <p>
     * The CSV MUST include a header row. If the first line does not contain the expected header,
     * an exception will be thrown.
     */
    public List<CargoVisibilityRequest> parse(InputStream inputStream) throws Exception {
        List<CargoVisibilityRequest> requests = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            boolean isFirstLine = true;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Process header row
                if (isFirstLine) {
                    isFirstLine = false;
                    validateHeaderRow(line);
                    log.debug("Skipping CSV header: {}", line);
                    continue;
                }

                // Skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] columns = line.split(",", -1); // -1 to keep empty strings

                if (columns.length < 1) {
                    log.warn("Skipping line {} - insufficient columns", lineNumber);
                    continue;
                }

                String carrierScac = columns[0].trim();
                String bookingNumber = columns.length > 1 ? columns[1].trim() : "";
                String billOfLadingNumber = columns.length > 2 ? columns[2].trim() : "";
                String startLocationUnloc = columns.length > 3 ? columns[3].trim() : "";
                String endLocationUnloc = columns.length > 4 ? columns[4].trim() : "";

                // Note: Empty carrierScac will be caught by validation and reported as error in response
                // Don't skip here - include all records for proper error reporting

                CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                        .carrierScac(carrierScac.isEmpty() ? null : carrierScac)
                        .bookingNumber(bookingNumber.isEmpty() ? null : bookingNumber)
                        .billOfLadingNumber(billOfLadingNumber.isEmpty() ? null : billOfLadingNumber)
                        .startLocationUnloc(startLocationUnloc.isEmpty() ? null : startLocationUnloc)
                        .endLocationUnloc(endLocationUnloc.isEmpty() ? null : endLocationUnloc)
                        .build();

                requests.add(request);
            }
        }

        return requests;
    }

    /**
     * Validate that the first line of the CSV contains the required header.
     * Expected header format: carrier_scac,booking_number,bill_of_lading_number
     * <p>
     * The header must have exactly 3 columns in the correct order:
     * 1. carrier_scac (required)
     * 2. booking_number (required)
     * 3. bill_of_lading_number (required)
     *
     * @param headerLine The first line of the CSV file
     * @throws IllegalArgumentException if the header is missing or malformed
     */
    private void validateHeaderRow(String headerLine) {
        String trimmedHeader = headerLine.trim();

        // Split the header to check column count and order
        String[] columns = trimmedHeader.split(",", -1);

        // Expected headers (case-insensitive)
        String expectedFormat = "carrier_scac,booking_number,bill_of_lading_number[,start_location_unloc,end_location_unloc]";

        // Check if we have 3 or 5 columns
        if (columns.length != 3 && columns.length != 5) {
            String errorMsg = String.format(
                    "Invalid CSV format: Header must have 3 or 5 columns. Expected format: %s. Found: %s",
                    expectedFormat,
                    trimmedHeader.length() > 100 ? trimmedHeader.substring(0, 100) + "..." : trimmedHeader
            );
            log.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }

        // Validate each column matches expected header (case-insensitive, trim whitespace)
        String col1 = columns[0].trim().toLowerCase();
        String col2 = columns[1].trim().toLowerCase();
        String col3 = columns[2].trim().toLowerCase();

        boolean validColumn1 = "carrier_scac".equals(col1) || "carrierscac".equals(col1);
        boolean validColumn2 = "booking_number".equals(col2) || "bookingnumber".equals(col2);
        boolean validColumn3 = "bill_of_lading_number".equals(col3) || "billofladingnumber".equals(col3);

        boolean validLocationColumns = true;
        if (columns.length == 5) {
            String col4 = columns[3].trim().toLowerCase();
            String col5 = columns[4].trim().toLowerCase();
            boolean validColumn4 = "start_location_unloc".equals(col4) || "startlocationunloc".equals(col4);
            boolean validColumn5 = "end_location_unloc".equals(col5) || "endlocationunloc".equals(col5);
            validLocationColumns = validColumn4 && validColumn5;
        }

        if (!validColumn1 || !validColumn2 || !validColumn3 || !validLocationColumns) {
            String errorMsg = String.format(
                    "Invalid CSV format: Header columns do not match expected format. Expected: %s. Found: %s",
                    expectedFormat,
                    trimmedHeader.length() > 100 ? trimmedHeader.substring(0, 100) + "..." : trimmedHeader
            );
            log.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }

        log.debug("CSV header validation passed: {}", trimmedHeader);
    }
}

