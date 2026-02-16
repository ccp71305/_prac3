package com.inttra.mercury.visibility.inbound.util;

import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CsvParserBehaviorVerificationTest {

    @Test
    void shouldIncludeRecordsWithEmptyCarrierScacForValidation() throws Exception {
        // Given
        CsvParserUtil parser = new CsvParserUtil();
        String csv = "carrier_scac,booking_number,bill_of_lading_number\n" +
                "MSCU,BKG123456789,BL987654321\n" +  // Valid
                ",BKG999888777,BL111222333\n" +      // Empty SCAC
                "MAEU,,";                              // Missing both references

        // When
        List<CargoVisibilityRequest> requests = parser.parseFromBytes(csv.getBytes(StandardCharsets.UTF_8));

        // Then
        assertThat(requests).hasSize(3)
                .extracting(CargoVisibilityRequest::getCarrierScac)
                .containsExactly("MSCU", null, "MAEU");

        // Record 1: Valid
        assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
        assertThat(requests.get(0).getBookingNumber()).isEqualTo("BKG123456789");
        assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL987654321");

        // Record 2: Empty carrier SCAC should be null (will fail validation)
        assertThat(requests.get(1).getCarrierScac()).isNull();
        assertThat(requests.get(1).getBookingNumber()).isEqualTo("BKG999888777");
        assertThat(requests.get(1).getBillOfLadingNumber()).isEqualTo("BL111222333");

        // Record 3: Valid SCAC but missing both references (will fail validation)
        assertThat(requests.get(2).getCarrierScac()).isEqualTo("MAEU");
        assertThat(requests.get(2).getBookingNumber()).isNull();
        assertThat(requests.get(2).getBillOfLadingNumber()).isNull();
    }
}

