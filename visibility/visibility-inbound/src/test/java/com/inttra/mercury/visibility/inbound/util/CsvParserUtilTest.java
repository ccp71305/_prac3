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
    @DisplayName("Header Validation Tests")
    class HeaderValidationTests {

        @Test
        @DisplayName("should_acceptValidHeader_when_exactFormatUsed")
        void shouldAcceptValidHeaderWhenExactFormatUsed() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
        }

        @Test
        @DisplayName("should_acceptValidHeader_when_uppercaseUsed")
        void shouldAcceptValidHeaderWhenUppercaseUsed() throws Exception {
            // Given
            String csvContent = "CARRIER_SCAC,BOOKING_NUMBER,BILL_OF_LADING_NUMBER\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
        }

        @Test
        @DisplayName("should_acceptValidHeader_when_mixedCaseUsed")
        void shouldAcceptValidHeaderWhenMixedCaseUsed() throws Exception {
            // Given
            String csvContent = "Carrier_Scac,Booking_Number,Bill_Of_Lading_Number\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
        }

        @Test
        @DisplayName("should_acceptValidHeader_when_noUnderscoreVariantUsed")
        void shouldAcceptValidHeaderWhenNoUnderscoreVariantUsed() throws Exception {
            // Given
            String csvContent = "carrierscac,bookingnumber,billofladingnumber\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
        }

        @Test
        @DisplayName("should_acceptValidHeader_when_whitespaceInColumns")
        void shouldAcceptValidHeaderWhenWhitespaceInColumns() throws Exception {
            // Given
            String csvContent = " carrier_scac , booking_number , bill_of_lading_number \n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
        }

        @Test
        @DisplayName("should_throwException_when_headerHasOnlyOneColumn")
        void shouldThrowExceptionWhenHeaderHasOnlyOneColumn() {
            // Given
            String csvContent = "carrier_scac\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            }, "Should throw IllegalArgumentException for header with only 1 column");
        }

        @Test
        @DisplayName("should_throwException_when_headerHasTwoColumns")
        void shouldThrowExceptionWhenHeaderHasTwoColumns() {
            // Given
            String csvContent = "carrier_scac,booking_number\n" +
                    "MSCU,BN123";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header must have 3 or 5 columns");
        }

        @Test
        @DisplayName("should_throwException_when_headerHasFourColumns")
        void shouldThrowExceptionWhenHeaderHasFourColumns() {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,extra\n" +
                    "MSCU,BN123,BL456,X";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header must have 3 or 5 columns");
        }

        @Test
        @DisplayName("should_throwException_when_firstColumnNameIsWrong")
        void shouldThrowExceptionWhenFirstColumnNameIsWrong() {
            // Given
            String csvContent = "scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header columns do not match expected format");
        }

        @Test
        @DisplayName("should_throwException_when_secondColumnNameIsWrong")
        void shouldThrowExceptionWhenSecondColumnNameIsWrong() {
            // Given
            String csvContent = "carrier_scac,booking,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header columns do not match expected format");
        }

        @Test
        @DisplayName("should_throwException_when_thirdColumnNameIsWrong")
        void shouldThrowExceptionWhenThirdColumnNameIsWrong() {
            // Given
            String csvContent = "carrier_scac,booking_number,bol\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header columns do not match expected format");
        }

        @Test
        @DisplayName("should_throwException_when_columnsInWrongOrder")
        void shouldThrowExceptionWhenColumnsInWrongOrder() {
            // Given
            String csvContent = "booking_number,carrier_scac,bill_of_lading_number\n" +
                    "BN123,MSCU,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header columns do not match expected format");
        }

        @Test
        @DisplayName("should_throwException_when_headerIsDataRow")
        void shouldThrowExceptionWhenHeaderIsDataRow() {
            // Given - First line looks like data, not a header
            String csvContent = "MSCU,BN123,BL456\n" +
                    "MAEU,BN789,BL012";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header columns do not match expected format");
        }

        @Test
        @DisplayName("should_truncateLongHeader_when_errorMessageGenerated")
        void shouldTruncateLongHeaderWhenErrorMessageGenerated() {
            // Given - Create a very long invalid header (>100 characters)
            StringBuilder longHeader = new StringBuilder("invalid_header");
            for (int i = 0; i < 100; i++) {
                longHeader.append("_").append(i);
            }
            String csvContent = longHeader + "\nMSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });

            // Error message should contain truncated header with "..."
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("...");
        }

        @Test
        @DisplayName("should_showFullHeader_when_errorMessageGeneratedForShortHeader")
        void shouldShowFullHeaderWhenErrorMessageGeneratedForShortHeader() {
            // Given - Short invalid header (<100 characters)
            String csvContent = "scac,booking,bol\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });

            // Error message should contain full header without truncation
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("scac,booking,bol")
                    .doesNotContain("...");
        }

        @Test
        @DisplayName("should_throwException_when_headerHasEmptyColumns")
        void shouldThrowExceptionWhenHeaderHasEmptyColumns() {
            // Given
            String csvContent = "carrier_scac,,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header columns do not match expected format");
        }

        @Test
        @DisplayName("should_showExpectedFormat_when_validationFails")
        void shouldShowExpectedFormatWhenValidationFails() {
            // Given
            String csvContent = "col1,col2,col3\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });

            // Error message should include expected format
            assertThat(exception.getMessage())
                    .contains("carrier_scac,booking_number,bill_of_lading_number");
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
        @DisplayName("should_parseLocationFields_when_extraColumnsPresent")
        void shouldParseLocationFieldsWhenExtraColumnsPresent() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456,USLAX,CNSHA";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then - Extra columns parsed as location fields
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");
            assertThat(requests.get(0).getStartLocationUnloc()).isEqualTo("USLAX");
            assertThat(requests.get(0).getEndLocationUnloc()).isEqualTo("CNSHA");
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

    @Nested
    @DisplayName("Five Column CSV with Location Fields")
    class FiveColumnCsvTests {

        @Test
        @DisplayName("should_parseLocationFields_when_fiveColumnHeaderAndData")
        void shouldParseLocationFieldsWhenFiveColumnHeaderAndData() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,end_location_unloc\n" +
                    "MSCU,BN123,BL456,USLAX,CNSHA\n" +
                    "MAEU,BN789,BL012,DEHAM,SGSIN";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(2);

            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getBookingNumber()).isEqualTo("BN123");
            assertThat(requests.get(0).getBillOfLadingNumber()).isEqualTo("BL456");
            assertThat(requests.get(0).getStartLocationUnloc()).isEqualTo("USLAX");
            assertThat(requests.get(0).getEndLocationUnloc()).isEqualTo("CNSHA");

            assertThat(requests.get(1).getCarrierScac()).isEqualTo("MAEU");
            assertThat(requests.get(1).getStartLocationUnloc()).isEqualTo("DEHAM");
            assertThat(requests.get(1).getEndLocationUnloc()).isEqualTo("SGSIN");
        }

        @Test
        @DisplayName("should_setLocationsNull_when_fiveColumnHeaderButEmptyLocationData")
        void shouldSetLocationsNullWhenFiveColumnHeaderButEmptyLocationData() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,end_location_unloc\n" +
                    "MSCU,BN123,BL456,,";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getStartLocationUnloc()).isNull();
            assertThat(requests.get(0).getEndLocationUnloc()).isNull();
        }

        @Test
        @DisplayName("should_setLocationsNull_when_threeColumnCsv")
        void shouldSetLocationsNullWhenThreeColumnCsv() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number\n" +
                    "MSCU,BN123,BL456";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getStartLocationUnloc()).isNull();
            assertThat(requests.get(0).getEndLocationUnloc()).isNull();
        }

        @Test
        @DisplayName("should_trimLocationFields_when_whitespacePresent")
        void shouldTrimLocationFieldsWhenWhitespacePresent() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,end_location_unloc\n" +
                    "MSCU,BN123,BL456,  USLAX  ,  CNSHA  ";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getStartLocationUnloc()).isEqualTo("USLAX");
            assertThat(requests.get(0).getEndLocationUnloc()).isEqualTo("CNSHA");
        }

        @Test
        @DisplayName("should_handlePartialLocationData_when_onlyStartProvided")
        void shouldHandlePartialLocationDataWhenOnlyStartProvided() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,end_location_unloc\n" +
                    "MSCU,BN123,BL456,USLAX,";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getStartLocationUnloc()).isEqualTo("USLAX");
            assertThat(requests.get(0).getEndLocationUnloc()).isNull();
        }

        @Test
        @DisplayName("should_handlePartialLocationData_when_onlyEndProvided")
        void shouldHandlePartialLocationDataWhenOnlyEndProvided() throws Exception {
            // Given - data row has only 4 columns (no end location column)
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,end_location_unloc\n" +
                    "MSCU,BN123,BL456,,CNSHA";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getStartLocationUnloc()).isNull();
            assertThat(requests.get(0).getEndLocationUnloc()).isEqualTo("CNSHA");
        }

        @Test
        @DisplayName("should_setWhitespaceOnlyLocationsNull_when_whitespaceOnlyValues")
        void shouldSetWhitespaceOnlyLocationsNullWhenWhitespaceOnlyValues() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,end_location_unloc\n" +
                    "MSCU,BN123,BL456,   ,   ";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
            assertThat(requests.get(0).getStartLocationUnloc()).isNull();
            assertThat(requests.get(0).getEndLocationUnloc()).isNull();
        }

        @Test
        @DisplayName("should_handleMixedRows_when_fiveColumnHeaderButSomeRowsHaveNoLocations")
        void shouldHandleMixedRowsWhenFiveColumnHeaderButSomeRowsHaveNoLocations() throws Exception {
            // Given - 5-column header, but rows vary: some with locations, some with only 3 columns
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,end_location_unloc\n" +
                    "MSCU,BN123,BL456,USLAX,CNSHA\n" +
                    "MAEU,BN789,BL012\n" +
                    "COSU,BN345,BL678,,\n" +
                    "HLCU,BN901,BL234,DEHAM,";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(4);

            // Row 1: both locations provided
            assertThat(requests.get(0).getCarrierScac()).isEqualTo("MSCU");
            assertThat(requests.get(0).getStartLocationUnloc()).isEqualTo("USLAX");
            assertThat(requests.get(0).getEndLocationUnloc()).isEqualTo("CNSHA");

            // Row 2: only 3 columns, no location columns at all
            assertThat(requests.get(1).getCarrierScac()).isEqualTo("MAEU");
            assertThat(requests.get(1).getBookingNumber()).isEqualTo("BN789");
            assertThat(requests.get(1).getBillOfLadingNumber()).isEqualTo("BL012");
            assertThat(requests.get(1).getStartLocationUnloc()).isNull();
            assertThat(requests.get(1).getEndLocationUnloc()).isNull();

            // Row 3: 5 columns but both locations empty
            assertThat(requests.get(2).getCarrierScac()).isEqualTo("COSU");
            assertThat(requests.get(2).getStartLocationUnloc()).isNull();
            assertThat(requests.get(2).getEndLocationUnloc()).isNull();

            // Row 4: start location provided, end location empty
            assertThat(requests.get(3).getCarrierScac()).isEqualTo("HLCU");
            assertThat(requests.get(3).getStartLocationUnloc()).isEqualTo("DEHAM");
            assertThat(requests.get(3).getEndLocationUnloc()).isNull();
        }
    }

    @Nested
    @DisplayName("Five Column Header Validation Tests")
    class FiveColumnHeaderValidationTests {

        @Test
        @DisplayName("should_acceptValidFiveColumnHeader_when_exactFormatUsed")
        void shouldAcceptValidFiveColumnHeaderWhenExactFormatUsed() throws Exception {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,end_location_unloc\n" +
                    "MSCU,BN123,BL456,USLAX,CNSHA";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
        }

        @Test
        @DisplayName("should_acceptValidFiveColumnHeader_when_uppercaseUsed")
        void shouldAcceptValidFiveColumnHeaderWhenUppercaseUsed() throws Exception {
            // Given
            String csvContent = "CARRIER_SCAC,BOOKING_NUMBER,BILL_OF_LADING_NUMBER,START_LOCATION_UNLOC,END_LOCATION_UNLOC\n" +
                    "MSCU,BN123,BL456,USLAX,CNSHA";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
        }

        @Test
        @DisplayName("should_acceptValidFiveColumnHeader_when_noUnderscoreVariantUsed")
        void shouldAcceptValidFiveColumnHeaderWhenNoUnderscoreVariantUsed() throws Exception {
            // Given
            String csvContent = "carrierscac,bookingnumber,billofladingnumber,startlocationunloc,endlocationunloc\n" +
                    "MSCU,BN123,BL456,USLAX,CNSHA";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When
            List<CargoVisibilityRequest> requests = csvParserUtil.parseFromBytes(csvBytes);

            // Then
            assertThat(requests).hasSize(1);
        }

        @Test
        @DisplayName("should_throwException_when_fiveColumnHeaderHasWrongFourthColumn")
        void shouldThrowExceptionWhenFiveColumnHeaderHasWrongFourthColumn() {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,wrong_col,end_location_unloc\n" +
                    "MSCU,BN123,BL456,USLAX,CNSHA";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header columns do not match expected format");
        }

        @Test
        @DisplayName("should_throwException_when_fiveColumnHeaderHasWrongFifthColumn")
        void shouldThrowExceptionWhenFiveColumnHeaderHasWrongFifthColumn() {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,wrong_col\n" +
                    "MSCU,BN123,BL456,USLAX,CNSHA";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header columns do not match expected format");
        }

        @Test
        @DisplayName("should_throwException_when_headerHasSixColumns")
        void shouldThrowExceptionWhenHeaderHasSixColumns() {
            // Given
            String csvContent = "carrier_scac,booking_number,bill_of_lading_number,start_location_unloc,end_location_unloc,extra\n" +
                    "MSCU,BN123,BL456,USLAX,CNSHA,X";
            byte[] csvBytes = csvContent.getBytes(StandardCharsets.UTF_8);

            // When/Then
            Exception exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> {
                csvParserUtil.parseFromBytes(csvBytes);
            });
            assertThat(exception.getMessage())
                    .contains("Invalid CSV format")
                    .contains("Header must have 3 or 5 columns");
        }
    }
}
