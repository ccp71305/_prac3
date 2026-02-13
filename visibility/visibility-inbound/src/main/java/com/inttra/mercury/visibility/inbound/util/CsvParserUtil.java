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
     * Expected CSV format: carrier_scac,booking_number,bill_of_lading_number
     */
    public List<CargoVisibilityRequest> parse(InputStream inputStream) throws Exception {
        List<CargoVisibilityRequest> requests = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Skip header row
                if (isHeader) {
                    isHeader = false;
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

                // Validate carrier_scac is not empty
                if (carrierScac.isEmpty()) {
                    log.warn("Skipping line {} - carrier_scac is required", lineNumber);
                    continue;
                }

                CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                        .carrierScac(carrierScac)
                        .bookingNumber(bookingNumber.isEmpty() ? null : bookingNumber)
                        .billOfLadingNumber(billOfLadingNumber.isEmpty() ? null : billOfLadingNumber)
                        .build();

                requests.add(request);
            }
        }

        return requests;
    }
}

