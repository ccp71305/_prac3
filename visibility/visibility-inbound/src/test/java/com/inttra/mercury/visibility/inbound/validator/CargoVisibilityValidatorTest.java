package com.inttra.mercury.visibility.inbound.validator;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CargoVisibilityValidator
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CargoVisibilityValidator Tests")
class CargoVisibilityValidatorTest {

    @Mock
    private ParticipantService participantService;

    @Mock
    private GeographyResolutionService geographyResolutionService;

    @Mock
    private EventLogHandler eventLogHandler;

    @Mock
    private InttraPrincipal actor;

    @Mock
    private MetaData metaData;

    @Mock
    private NetworkParticipant networkParticipant;

    private CargoVisibilityValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CargoVisibilityValidator(participantService, geographyResolutionService, eventLogHandler);
    }

    // ========================================
    // Permission Validation Tests
    // ========================================

    @Test
    @DisplayName("should_pass_when_userHasCargoVisibilityPermission")
    void shouldPassWhenUserHasCargoVisibilityPermission() {
        // Given
        when(actor.getCompanyId()).thenReturn(123456);
        when(participantService.hasCargoVisibility(123456)).thenReturn(true);

        // When/Then - should not throw
        validator.validatePermission(actor, metaData);

        verify(participantService).hasCargoVisibility(123456);
    }

    @Test
    @DisplayName("should_throwCargoVisibilityPermissionException_when_userDoesNotHavePermission")
    void shouldThrowCargoVisibilityPermissionExceptionWhenUserDoesNotHavePermission() {
        // Given
        when(actor.getCompanyId()).thenReturn(123456);
        when(participantService.hasCargoVisibility(123456)).thenReturn(false);
        doNothing().when(eventLogHandler).logEvent(any(MetaData.class), isNull(),
                eq("cargo-visibility-api"), eq(false), anyMap(), isNull());

        // When/Then
        assertThatThrownBy(() -> validator.validatePermission(actor, metaData))
                .isInstanceOf(CargoVisibilityPermissionException.class);

        verify(participantService).hasCargoVisibility(123456);
        verify(eventLogHandler).logEvent(eq(metaData), isNull(),
                eq("cargo-visibility-api"), eq(false), any(Map.class), isNull());
    }

    @Test
    @DisplayName("should_logEvent_when_permissionCheckFails")
    void shouldLogEventWhenPermissionCheckFails() {
        // Given
        when(actor.getCompanyId()).thenReturn(123456);
        when(participantService.hasCargoVisibility(123456)).thenReturn(false);
        doNothing().when(eventLogHandler).logEvent(any(), any(), any(), anyBoolean(), anyMap(), any());

        // When
        try {
            validator.validatePermission(actor, metaData);
        } catch (CargoVisibilityPermissionException e) {
            // Expected
        }

        // Then
        verify(eventLogHandler).logEvent(eq(metaData), isNull(),
                eq("cargo-visibility-api"), eq(false), any(Map.class), isNull());
    }

    // ========================================
    // Request Validation Tests
    // ========================================

    @Test
    @DisplayName("should_pass_when_requestIsValid")
    void shouldPassWhenRequestIsValid() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .billOfLadingNumber("BL456")
                .build();

        // When/Then - should not throw
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("should_pass_when_onlyBookingNumberIsProvided")
    void shouldPassWhenOnlyBookingNumberIsProvided() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();

        // When/Then - should not throw
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("should_pass_when_onlyBillOfLadingNumberIsProvided")
    void shouldPassWhenOnlyBillOfLadingNumberIsProvided() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .billOfLadingNumber("BL456")
                .build();

        // When/Then - should not throw
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("should_throwException_when_carrierScacIsNull")
    void shouldThrowExceptionWhenCarrierScacIsNull() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .bookingNumber("BN123")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("carrierSCAC is required");
    }

    @Test
    @DisplayName("should_throwException_when_carrierScacIsEmpty")
    void shouldThrowExceptionWhenCarrierScacIsEmpty() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("")
                .bookingNumber("BN123")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("carrierSCAC is required");
    }

    @Test
    @DisplayName("should_throwException_when_carrierScacIsBlank")
    void shouldThrowExceptionWhenCarrierScacIsBlank() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("   ")
                .bookingNumber("BN123")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("carrierSCAC is required");
    }

    @Test
    @DisplayName("should_throwException_when_bothReferencesAreNull")
    void shouldThrowExceptionWhenBothReferencesAreNull() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("At least one of bookingNumber or billOfLadingNumber is required");
    }

    @Test
    @DisplayName("should_throwException_when_bothReferencesAreEmpty")
    void shouldThrowExceptionWhenBothReferencesAreEmpty() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("")
                .billOfLadingNumber("")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("At least one of bookingNumber or billOfLadingNumber must be non-empty");
    }

    @Test
    @DisplayName("should_throwException_when_bothReferencesAreBlank")
    void shouldThrowExceptionWhenBothReferencesAreBlank() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("   ")
                .billOfLadingNumber("   ")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("At least one of bookingNumber or billOfLadingNumber must be non-empty");
    }

    @Test
    @DisplayName("should_throwException_when_bookingNumberExceedsMaxLength")
    void shouldThrowExceptionWhenBookingNumberExceedsMaxLength() {
        // Given
        String longBookingNumber = "A".repeat(36); // MAX_LENGTH is 35
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber(longBookingNumber)
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("BookingNumber must not be greater than 35 characters");
    }

    @Test
    @DisplayName("should_throwException_when_billOfLadingNumberExceedsMaxLength")
    void shouldThrowExceptionWhenBillOfLadingNumberExceedsMaxLength() {
        // Given
        String longBol = "B".repeat(36); // MAX_LENGTH is 35
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .billOfLadingNumber(longBol)
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("BillOfLadingNumber must not be greater than 35 characters");
    }

    @Test
    @DisplayName("should_pass_when_bookingNumberIsExactlyMaxLength")
    void shouldPassWhenBookingNumberIsExactlyMaxLength() {
        // Given
        String exactLengthBooking = "A".repeat(35);
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber(exactLengthBooking)
                .build();

        // When/Then - should not throw
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("should_pass_when_billOfLadingNumberIsExactlyMaxLength")
    void shouldPassWhenBillOfLadingNumberIsExactlyMaxLength() {
        // Given
        String exactLengthBol = "B".repeat(35);
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .billOfLadingNumber(exactLengthBol)
                .build();

        // When/Then - should not throw
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("should_pass_when_bookingNumberHasLeadingAndTrailingSpaces")
    void shouldPassWhenBookingNumberHasLeadingAndTrailingSpaces() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("  BN123  ")
                .build();

        // When/Then - should not throw (trimmed length is checked)
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("should_throwException_when_bookingNumberIsNullButBolIsEmpty")
    void shouldThrowExceptionWhenBookingNumberIsNullButBolIsEmpty() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber(null)
                .billOfLadingNumber("")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("At least one of bookingNumber or billOfLadingNumber must be non-empty");
    }

    // ========================================
    // Carrier Validation Tests
    // ========================================

    @Test
    @DisplayName("should_returnNetworkParticipant_when_carrierScacIsValid")
    void shouldReturnNetworkParticipantWhenCarrierScacIsValid() {
        // Given
        when(participantService.getByScacCode("MSCU")).thenReturn(Optional.of(networkParticipant));

        // When
        NetworkParticipant result = validator.validateAndGetCarrier("MSCU");

        // Then
        assertThat(result).isEqualTo(networkParticipant);
        verify(participantService).getByScacCode("MSCU");
    }

    @Test
    @DisplayName("should_trimCarrierScac_beforeValidation")
    void shouldTrimCarrierScacBeforeValidation() {
        // Given
        when(participantService.getByScacCode("MSCU")).thenReturn(Optional.of(networkParticipant));

        // When
        NetworkParticipant result = validator.validateAndGetCarrier("  MSCU  ");

        // Then
        assertThat(result).isEqualTo(networkParticipant);
        verify(participantService).getByScacCode("MSCU");
    }

    @Test
    @DisplayName("should_throwException_when_carrierScacIsNotFound")
    void shouldThrowExceptionWhenCarrierScacIsNotFound() {
        // Given
        when(participantService.getByScacCode("INVALID")).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> validator.validateAndGetCarrier("INVALID"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid carrier SCAC: INVALID");
    }

    @Test
    @DisplayName("should_includeCarrierScacInErrorMessage_when_notFound")
    void shouldIncludeCarrierScacInErrorMessageWhenNotFound() {
        // Given
        String invalidScac = "FAKE123";
        when(participantService.getByScacCode(invalidScac)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> validator.validateAndGetCarrier(invalidScac))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("FAKE123");
    }

    // ========================================
    // Edge Cases and Boundary Tests
    // ========================================

    @Test
    @DisplayName("should_handleBookingNumberWithOnlySpaces_asEmpty")
    void shouldHandleBookingNumberWithOnlySpacesAsEmpty() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("     ")
                .billOfLadingNumber("BL123")
                .build();

        // When/Then - should pass because BL123 is valid
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("should_handleBillOfLadingWithOnlySpaces_asEmpty")
    void shouldHandleBillOfLadingWithOnlySpacesAsEmpty() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .billOfLadingNumber("     ")
                .build();

        // When/Then - should pass because BN123 is valid
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("should_validateLength_afterTrimming")
    void shouldValidateLengthAfterTrimming() {
        // Given - 35 characters plus spaces
        String bookingWithSpaces = "  " + "A".repeat(35) + "  ";
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber(bookingWithSpaces)
                .build();

        // When/Then - should pass (35 characters after trim)
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("should_throwException_when_trimmedLengthExceedsMax")
    void shouldThrowExceptionWhenTrimmedLengthExceedsMax() {
        // Given - 36 characters plus spaces
        String bookingWithSpaces = "  " + "A".repeat(36) + "  ";
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber(bookingWithSpaces)
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("BookingNumber must not be greater than 35 characters");
    }

    @Test
    @DisplayName("should_handleAllValidationsInSequence")
    void shouldHandleAllValidationsInSequence() {
        // Given - Test that carrier SCAC is validated first
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac(null)
                .bookingNumber(null)
                .billOfLadingNumber(null)
                .build();

        // When/Then - Should fail on carrier SCAC first (fail-fast)
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("carrierSCAC is required");
    }

    // ========================================
    // Integration Tests
    // ========================================

    @Test
    @DisplayName("should_validateCompleteWorkflow_forValidRequest")
    void shouldValidateCompleteWorkflowForValidRequest() {
        // Given
        when(actor.getCompanyId()).thenReturn(123456);
        when(participantService.hasCargoVisibility(123456)).thenReturn(true);
        when(participantService.getByScacCode("MSCU")).thenReturn(Optional.of(networkParticipant));

        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .billOfLadingNumber("BL456")
                .build();

        // When/Then - All validations should pass
        validator.validatePermission(actor, metaData);
        validator.validateRequest(request);
        NetworkParticipant carrier = validator.validateAndGetCarrier("MSCU");

        assertThat(carrier).isEqualTo(networkParticipant);
    }

    @Test
    @DisplayName("should_handleMultipleValidationFailures_independently")
    void shouldHandleMultipleValidationFailuresIndependently() {
        // Test permission failure
        when(actor.getCompanyId()).thenReturn(123456);
        when(participantService.hasCargoVisibility(123456)).thenReturn(false);
        doNothing().when(eventLogHandler).logEvent(any(), any(), any(), anyBoolean(), anyMap(), any());

        assertThatThrownBy(() -> validator.validatePermission(actor, metaData))
                .isInstanceOf(CargoVisibilityPermissionException.class);

        // Test carrier validation failure
        when(participantService.getByScacCode("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> validator.validateAndGetCarrier("INVALID"))
                .isInstanceOf(IllegalArgumentException.class);

        // Test request validation failure
        CargoVisibilityRequest invalidRequest = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .build();

        assertThatThrownBy(() -> validator.validateRequest(invalidRequest))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ========================================
    // Location Validation Tests (AC1, AC2, AC3)
    // ========================================

    @Test
    @DisplayName("AC1: should_pass_when_noLocationsProvided")
    void shouldPassWhenNoLocationsProvided() {
        // Given - AC1: locations are optional
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .build();

        // When/Then - should not throw
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("AC1: should_pass_when_bothLocationsAreNull")
    void shouldPassWhenBothLocationsAreNull() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc(null)
                .endLocationUnloc(null)
                .build();

        // When/Then - should not throw
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("AC1: should_pass_when_bothLocationsAreEmpty")
    void shouldPassWhenBothLocationsAreEmpty() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("")
                .endLocationUnloc("")
                .build();

        // When/Then - should not throw (treated as not provided)
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("AC1: should_pass_when_bothLocationsAreBlank")
    void shouldPassWhenBothLocationsAreBlank() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("   ")
                .endLocationUnloc("   ")
                .build();

        // When/Then - should not throw (treated as not provided)
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("AC2: should_throwException_when_onlyStartLocationProvided")
    void shouldThrowExceptionWhenOnlyStartLocationProvided() {
        // Given - AC2: all-or-nothing
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("USNYC")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Both startLocationUnloc and endLocationUnloc must be provided when location information is included");
    }

    @Test
    @DisplayName("AC2: should_throwException_when_onlyEndLocationProvided")
    void shouldThrowExceptionWhenOnlyEndLocationProvided() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .endLocationUnloc("SGSIN")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Both startLocationUnloc and endLocationUnloc must be provided when location information is included");
    }

    @Test
    @DisplayName("AC2: should_throwException_when_startLocationProvidedButEndIsEmpty")
    void shouldThrowExceptionWhenStartLocationProvidedButEndIsEmpty() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("USNYC")
                .endLocationUnloc("")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Both startLocationUnloc and endLocationUnloc must be provided when location information is included");
    }

    @Test
    @DisplayName("AC2: should_throwException_when_startLocationProvidedButEndIsBlank")
    void shouldThrowExceptionWhenStartLocationProvidedButEndIsBlank() {
        // Given
        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("USNYC")
                .endLocationUnloc("   ")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Both startLocationUnloc and endLocationUnloc must be provided when location information is included");
    }

    @Test
    @DisplayName("AC3: should_pass_when_bothLocationsAreValidUnlocCodes")
    void shouldPassWhenBothLocationsAreValidUnlocCodes() {
        // Given - AC3: valid UNECE Location codes
        when(geographyResolutionService.getGeographyByUnlocCode("USNYC"))
                .thenReturn(Optional.of(Geography.builder().locationName("New York").unLocode("USNYC").build()));
        when(geographyResolutionService.getGeographyByUnlocCode("SGSIN"))
                .thenReturn(Optional.of(Geography.builder().locationName("Singapore").unLocode("SGSIN").build()));

        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("USNYC")
                .endLocationUnloc("SGSIN")
                .build();

        // When/Then - should not throw
        validator.validateRequest(request);
    }

    @Test
    @DisplayName("AC3: should_throwException_when_startLocationIsInvalidUnloc")
    void shouldThrowExceptionWhenStartLocationIsInvalidUnloc() {
        // Given
        when(geographyResolutionService.getGeographyByUnlocCode("XXXXX"))
                .thenReturn(Optional.empty());

        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("XXXXX")
                .endLocationUnloc("SGSIN")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid UNLOC Code : XXXXX");
    }

    @Test
    @DisplayName("AC3: should_throwException_when_endLocationIsInvalidUnloc")
    void shouldThrowExceptionWhenEndLocationIsInvalidUnloc() {
        // Given
        when(geographyResolutionService.getGeographyByUnlocCode("USNYC"))
                .thenReturn(Optional.of(Geography.builder().locationName("New York").unLocode("USNYC").build()));
        when(geographyResolutionService.getGeographyByUnlocCode("ZZZZZ"))
                .thenReturn(Optional.empty());

        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("USNYC")
                .endLocationUnloc("ZZZZZ")
                .build();

        // When/Then
        assertThatThrownBy(() -> validator.validateRequest(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid UNLOC Code : ZZZZZ");
    }

    @Test
    @DisplayName("AC3: should_trimLocationCodes_beforeValidation")
    void shouldTrimLocationCodesBeforeValidation() {
        // Given
        when(geographyResolutionService.getGeographyByUnlocCode("USNYC"))
                .thenReturn(Optional.of(Geography.builder().locationName("New York").unLocode("USNYC").build()));
        when(geographyResolutionService.getGeographyByUnlocCode("SGSIN"))
                .thenReturn(Optional.of(Geography.builder().locationName("Singapore").unLocode("SGSIN").build()));

        CargoVisibilityRequest request = CargoVisibilityRequest.builder()
                .carrierScac("MSCU")
                .bookingNumber("BN123")
                .startLocationUnloc("  USNYC  ")
                .endLocationUnloc("  SGSIN  ")
                .build();

        // When/Then - should not throw
        validator.validateRequest(request);
    }
}

