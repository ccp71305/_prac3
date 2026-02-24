package com.inttra.mercury.visibility.inbound.util;

import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CsvParserUtil Tests")
class CsvParserUtilTest {

    private CsvParserUtil csvParserUtil;

    @BeforeEach
    void setUp() {
        csvParserUtil = new CsvParserUtil();
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("should_createInstance_when_defaultConstructorCalled")
        void shouldCreateInstanceWhenDefaultConstructorCalled() {
            // When
            CsvParserUtil parser = new CsvParserUtil();

            // Then
            assertThat(parser).isNotNull();
        }
    }

    @Nested
    @DisplayName("Parse from Bytes Tests")
    class ParseFromBytesTests {

        @Test
        @DisplayName("should_parseValidCsv_when_allFieldsProvided")
        void shouldParseValidCsvWhenAllFieldsProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456\n" +
                    "MAEU,BN789,BL012";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(2);

            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");

            assertThat(requests.get(1).getCarrierScac()).isEqualTo("MAEU");
            assertThat(requests.get(1).getBookingNumber()).isEqualTo("BN789");
            assertThat(requests.get(1).getBillOfLadingNumber()).isEqualTo("BL012");
        }

        @Test
        @DisplayName("should_parseValidCsv_when_onlyCarrierScacProvided")
        void shouldParseValidCsvWhenOnlyCarrierScacProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isNull();
            assertThat(requests.get(0).getBillOfLadingNumber()).isNull();
        }

        @Test
        @DisplayName("should_parseValidCsv_when_carrierScacAndBookingNumberProvided")
        void shouldParseValidCsvWhenCarrierScacAndBookingNumberProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isNull();
        }

        @Test
        @DisplayName("should_handleEmptyFields_when_someFieldsAreEmpty")
        void shouldHandleEmptyFieldsWhenSomeFieldsAreEmpty() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,,BL456\n" +
                    "MAEU,BN789,";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(2);

            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isNull();
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");

            assertThat(requests.get(1).getCarrierScac()).isEqualTo("MAEU");
            assertThat(requests.get(1).getBookingNumber()).isEqualTo("BN789");
            assertThat(requests.get(1).getBillOfLadingNumber()).isNull();
        }

        @Test
        @DisplayName("should_skipEmptyLines_when_csvContainsEmptyLines")
        void shouldSkipEmptyLinesWhenCsvContainsEmptyLines() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456\n" +
                    "\n" +
                    "   \n" +
                    "MAEU,BN789,BL012";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(2);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(1).getCarrierScac()).isEqualTo("MAEU");
        }

        @Test
        @DisplayName("should_includeRecordWithNullCarrierScac_when_carrierScacIsEmpty")
        void shouldIncludeRecordWithNullCarrierScacWhenCarrierScacIsEmpty() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    ",BN123,BL456\n" +
                    "MAEU,BN789,BL012";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then - Both records should be included, empty carrierScac becomes null for validation
            assertThat(requests).hasSize(2);
            assertThat(requests.get(0).getCarrierScac()).isNull();
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");
            assertThat(requests.get(1).getCarrierScac()).isEqualTo("MAEU");
        }

        @Test
        @DisplayName("should_trimWhitespace_when_fieldsContainSpaces")
        void shouldTrimWhitespaceWhenFieldsContainSpaces() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "  MSCU  ,  BN123  ,  BL456  ";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");
        }

        @Test
        @DisplayName("should_returnEmptyList_when_onlyHeaderProvided")
        void shouldReturnEmptyListWhenOnlyHeaderProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).isEmpty();
        }

        @Test
        @DisplayName("should_returnEmptyList_when_emptyContent")
        void shouldReturnEmptyListWhenEmptyContent() throws Exception {
            // Given
            byte[] csvBytes = "".getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).isEmpty();
        }

        @Test
        @DisplayName("should_skipInsufficientColumns_when_noColumnsPresent")
        void shouldSkipInsufficientColumnsWhenNoColumnsPresent() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
        }
    }

    @Nested
    @DisplayName("Parse from InputStream Tests")
    class ParseFromInputStreamTests {

        @Test
        @DisplayName("should_parseValidCsv_when_inputStreamProvided")
        void shouldParseValidCsvWhenInputStreamProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parse(inputStream);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");
        }

        @Test
        @DisplayName("should_handleMultipleRows_when_inputStreamProvided")
        void shouldHandleMultipleRowsWhenInputStreamProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456\n" +
                    "MAEU,BN789,BL012\n" +
                    "COSU,BN345,BL678";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parse(inputStream);

            // Then
            assertThat(requests).hasSize(3);
        }

        @Test
        @DisplayName("should_skipHeader_when_inputStreamProvided")
        void shouldSkipHeaderWhenInputStreamProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parse(inputStream);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getCarrierScac()).isNotEqualTo("carrier_scac");
        }

        @Test
        @DisplayName("should_handleEmptyInputStream_when_noContent")
        void shouldHandleEmptyInputStreamWhenNoContent() throws Exception {
            // Given
            InputStream inputStream = new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8));

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parse(inputStream);

            // Then
            assertThat(requests).isEmpty();
        }

        @Test
        @DisplayName("should_handleUTF8Encoding_when_specialCharactersPresent")
        void shouldHandleUTF8EncodingWhenSpecialCharactersPresent() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123-ÄÖÜ,BL456-€";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parse(inputStream);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123-ÄÖÜ");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456-€");
        }

        @Test
        @DisplayName("should_handleCommasInData_when_properlyEscaped")
        void shouldHandleCommasInDataWhenProperlyEscaped() throws Exception {
            // Given - Note: This tests the -1 parameter in split which keeps empty strings
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parse(inputStream);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isNull();
        }

        @Test
        @DisplayName("should_handleMixedValidAndInvalidRows_when_parsing")
        void shouldHandleMixedValidAndInvalidRowsWhenParsing() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456\n" +
                    ",BN789,BL012\n" +  // Empty carrier_scac - included as null for validation
                    "MAEU,BN345,BL678\n" +
                    "   \n" +  // Empty line - skipped
                    "COSU,BN901,BL234";
            InputStream inputStream = new ByteArrayInputStream(csvContent.getBytes(StandardCharsets.UTF_8));

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parse(inputStream);

            // Then - Now includes record with null carrierScac (4 records total)
            assertThat(requests).hasSize(4);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");

            assertThat(requests.get(1).getCarrierScac()).isNull();  // Empty SCAC becomes null
            assertThat(requests.get(1).getBookingNumber()).isEqualTo("BN789");
            assertThat(requests.get(1).getBillOfLadingNumber()).isEqualTo("BL012");

            assertThat(requests.get(2).getCarrierScac()).isEqualTo("MAEU");
            assertThat(requests.get(2).getBookingNumber()).isEqualTo("BN345");
            assertThat(requests.get(2).getBillOfLadingNumber()).isEqualTo("BL678");

            assertThat(requests.get(3).getCarrierScac()).isEqualTo("COSU");
            assertThat(requests.get(3).getBookingNumber()).isEqualTo("BN901");
            assertThat(requests.get(3).getBillOfLadingNumber()).isEqualTo("BL234");
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesAndErrorHandling {

        @Test
        @DisplayName("should_handleVeryLongLines_when_parsing")
        void shouldHandleVeryLongLinesWhenParsing() throws Exception {
            // Given
            StringBuilder longValue = new StringBuilder();
            for (int i = 0; i < 1000; i++) {
                longValue.append("A");
            }
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU," + longValue + ",BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).hasSize(1000);
        }

        @Test
        @DisplayName("should_includeRecordWithNullCarrierScac_when_onlyWhitespace")
        void shouldIncludeRecordWithNullCarrierScacWhenOnlyWhitespace() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "   ,BN123,BL456\n" +
                    "MSCU,BN789,BL012";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then - Whitespace-only carrier_scac becomes null after trim, record is included for validation
            assertThat(requests).hasSize(2);
            assertThat(requests.get(0).getCarrierScac()).isNull();
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");
            assertThat(requests.get(1).getCarrierScac()).isEqualTo("MSCU");
        }

        @Test
        @DisplayName("should_handleExtraColumns_when_moreColumnsThanExpected")
        void shouldHandleExtraColumnsWhenMoreColumnsThanExpected() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456,EXTRA1,EXTRA2";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then - Extra columns should be ignored
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");
        }

        @Test
        @DisplayName("should_handleNewlineCharacters_when_differentFormats")
        void shouldHandleNewlineCharactersWhenDifferentFormats() throws Exception {
            // Given - Testing with Windows-style line endings
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\r\n" +
                    "MSCU,BN123,BL456\r\n" +
                    "MAEU,BN789,BL012";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(2);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(1).getCarrierScac()).isEqualTo("MAEU");
        }

        @Test
        @DisplayName("should_handleOnlyHeaderWithNewline_when_parsing")
        void shouldHandleOnlyHeaderWithNewlineWhenParsing() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).isEmpty();
        }

        @Test
        @DisplayName("should_includeRecordWithAllNulls_when_onlyCommas")
        void shouldIncludeRecordWithAllNullsWhenOnlyCommas() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    ",,";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then - Record with all empty fields should be included with null values for validation
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isNull();
            assertThat(requests.get(0).getBookingNumber()).isNull();
            assertThat(requests.get(0).getBillOfLadingNumber()).isNull();
        }

        @Test
        @DisplayName("should_skipFirstDataRow_when_noHeaderPresent")
        void shouldSkipFirstDataRowWhenNoHeaderPresent() throws Exception {
            // Given - CSV without header (data starts immediately)
            // NOTE: This test documents current behavior - first line is ALWAYS treated as header
            // If CSV has no header, the first data row will be LOST
            String csvContent = "MSCU,BN123,BL456\n" +
                    "MAEU,BN789,BL012\n" +
                    "COSU,BN345,BL678";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then - First row (MSCU,BN123,BL456) is skipped as "header", only 2 rows returned
            // This is a KNOWN LIMITATION: CSV files MUST include a header row
            assertThat(requests).hasSize(2);

            // First data row (MSCU) was incorrectly skipped as header
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MAEU"); // Should be MSCU but was lost!
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN789");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL012");

            assertThat(requests.get(1).getCarrierScac()).isEqualTo("COSU");
            assertThat(requests.get(1).getBookingNumber()).isEqualTo("BN345");
            assertThat(requests.get(1).getBillOfLadingNumber()).isEqualTo("BL678");

            // Note: A warning will be logged indicating first line doesn't look like a header
        }
    }

    @Nested
    @DisplayName("Builder Pattern Validation")
    class BuilderPatternValidation {

        @Test
        @DisplayName("should_buildRequestWithNullValues_when_fieldsAreEmpty")
        void shouldBuildRequestWithNullValuesWhenFieldsAreEmpty() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,,";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            CargoVisibilityRequest request = requests.get(0);
            assertThat(request.getCarrierScac()).isEqualTo("MSCU");
            assertThat(request.getBookingNumber()).isNull();
            assertThat(request.getBillOfLadingNumber()).isNull();
        }

        @Test
        @DisplayName("should_buildRequestWithAllFields_when_allProvided")
        void shouldBuildRequestWithAllFieldsWhenAllProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            CargoVisibilityRequest request = requests.get(0);
            assertThat(request.getCarrierScac()).isNotNull();
            assertThat(request.getBookingNumber()).isNotNull();
            assertThat(request.getBillOfLadingNumber()).isNotNull();
        }
    }
}