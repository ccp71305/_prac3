package com.inttra.mercury.user.service.rps;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOut;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ProcessingException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UserComplianceService - Unit Tests")
class UserComplianceServiceUnitTest {

    @Mock
    private RestrictedPartyScreeningService restrictedPartyScreeningService;

    @InjectMocks
    private UserComplianceService userComplianceService;

    private User validUser;
    private PartnerOutboundResponse passResponse;
    private PartnerOutboundResponse holdResponse;

    @BeforeEach
    void setUp() {
        // Create valid user with all fields
        validUser = new User();
        validUser.setUserId(12345);
        validUser.setLoginName("testuser");
        validUser.setFirstName("John");
        validUser.setMiddleName("M");
        validUser.setSurName("Doe");
        validUser.setEmailAddress("john.doe@example.com");
        validUser.setPrimaryPhone("123-456-7890");
        validUser.setSecondaryEmailAddress("john.m.doe@example.com");
        validUser.setMobilePhone("098-765-4321");

        // Create response objects
        IntegrationMessageControl msgControl = IntegrationMessageControl.builder()
                .action(Action.FULL_UPDATE)
                .businessKey(BusinessKey.builder().partnerId("12345").build())
                .build();

        passResponse = PartnerOutboundResponse.builder()
                .integrationMessageControl(msgControl)
                .partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build())
                .build();

        holdResponse = PartnerOutboundResponse.builder()
                .integrationMessageControl(msgControl)
                .partnerOut(PartnerOut.builder().status(RpsStatus.HOLD).build())
                .build();
    }

    @Test
    @DisplayName("doCompliance - with valid user and PASS status - should return true")
    void doCompliance_validUserPassStatus_shouldReturnTrue() {
        // Arrange
        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(validUser);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("doCompliance - with valid user and HOLD status - should return false")
    void doCompliance_validUserHoldStatus_shouldReturnFalse() {
        // Arrange
        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(holdResponse);

        // Act
        boolean result = userComplianceService.doCompliance(validUser);

        // Assert
        assertThat(result).isFalse();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("doCompliance - with null response from RPS service - should throw RuntimeException")
    void doCompliance_nullResponse_shouldThrowRuntimeException() {
        // Arrange
        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(null);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userComplianceService.doCompliance(validUser)
        );

        assertThat(exception.getCause()).isInstanceOf(ProcessingException.class);
        assertThat(exception.getCause().getMessage()).isEqualTo("Invalid/empty response from rps service");
    }

    @Test
    @DisplayName("doCompliance - when RPS service throws exception - should throw RuntimeException")
    void doCompliance_rpsServiceThrowsException_shouldThrowRuntimeException() {
        // Arrange
        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenThrow(new RuntimeException("RPS Service Error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userComplianceService.doCompliance(validUser)
        );

        assertThat(exception.getCause()).isInstanceOf(RuntimeException.class);
        assertThat(exception.getCause().getMessage()).isEqualTo("RPS Service Error");
    }

    @Test
    @DisplayName("doCompliance - with null user - should throw NullPointerException due to error message formatting")
    void doCompliance_nullUser_shouldThrowNullPointerException() {
        // Act & Assert
        // The method throws BadRequestException, but then when formatting the error message
        // it tries to access null user properties, causing NullPointerException
        assertThrows(NullPointerException.class, () ->
                userComplianceService.doCompliance(null)
        );
    }

    @Test
    @DisplayName("doCompliance - with user having null userId - should throw RuntimeException wrapping BadRequestException")
    void doCompliance_userWithNullUserId_shouldThrowRuntimeException() {
        // Arrange
        User userWithoutId = new User();
        userWithoutId.setLoginName("testuser");
        userWithoutId.setUserId(null);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userComplianceService.doCompliance(userWithoutId)
        );

        assertThat(exception.getCause()).isInstanceOf(BadRequestException.class);
        assertThat(exception.getCause().getMessage()).isEqualTo("User/UserId cannot be null");
    }

    @Test
    @DisplayName("doCompliance - should build correct PartnerInboundRequest with correct structure")
    void doCompliance_validUser_shouldBuildCorrectRequest() {
        // Arrange
        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        ArgumentCaptor<PartnerInboundRequest> requestCaptor = ArgumentCaptor.forClass(PartnerInboundRequest.class);

        // Act
        userComplianceService.doCompliance(validUser);

        // Assert
        verify(restrictedPartyScreeningService).screenParty(requestCaptor.capture());
        PartnerInboundRequest capturedRequest = requestCaptor.getValue();

        // Verify the request is built correctly (we can't access private fields without getters)
        assertThat(capturedRequest).isNotNull();
        assertThat(capturedRequest.getPartner_Id()).isEqualTo("12345");
    }

    @Test
    @DisplayName("doCompliance - with user having only first name - should build request successfully")
    void doCompliance_userWithOnlyFirstName_shouldBuildCorrectly() {
        // Arrange
        User userWithFirstNameOnly = new User();
        userWithFirstNameOnly.setUserId(99999);
        userWithFirstNameOnly.setLoginName("user1");
        userWithFirstNameOnly.setFirstName("Jane");
        userWithFirstNameOnly.setMiddleName(null);
        userWithFirstNameOnly.setSurName(null);
        userWithFirstNameOnly.setEmailAddress("jane@example.com");

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithFirstNameOnly);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("doCompliance - with user having all null name fields - should build request successfully")
    void doCompliance_userWithNullNameFields_shouldBuildSuccessfully() {
        // Arrange
        User userWithNullNames = new User();
        userWithNullNames.setUserId(88888);
        userWithNullNames.setLoginName("user2");
        userWithNullNames.setFirstName(null);
        userWithNullNames.setMiddleName(null);
        userWithNullNames.setSurName(null);

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithNullNames);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("getUserContacts - user with all contact fields populated - should process successfully")
    void getUserContacts_allFieldsPopulated_shouldProcessSuccessfully() {
        // Arrange
        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(validUser);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("getUserContacts - user with only email address - should process successfully")
    void getUserContacts_onlyEmailAddress_shouldProcessSuccessfully() {
        // Arrange
        User userWithEmailOnly = new User();
        userWithEmailOnly.setUserId(11111);
        userWithEmailOnly.setLoginName("emailuser");
        userWithEmailOnly.setFirstName("Email");
        userWithEmailOnly.setSurName("User");
        userWithEmailOnly.setEmailAddress("email@example.com");
        userWithEmailOnly.setPrimaryPhone(null);
        userWithEmailOnly.setSecondaryEmailAddress(null);
        userWithEmailOnly.setMobilePhone(null);

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithEmailOnly);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("getUserContacts - user with empty string contacts - should process successfully")
    void getUserContacts_emptyStringContacts_shouldProcessSuccessfully() {
        // Arrange
        User userWithEmptyStrings = new User();
        userWithEmptyStrings.setUserId(22222);
        userWithEmptyStrings.setLoginName("emptyuser");
        userWithEmptyStrings.setFirstName("Empty");
        userWithEmptyStrings.setSurName("User");
        userWithEmptyStrings.setEmailAddress("");
        userWithEmptyStrings.setPrimaryPhone("");
        userWithEmptyStrings.setSecondaryEmailAddress("");
        userWithEmptyStrings.setMobilePhone("");

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithEmptyStrings);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("getUserContacts - user with whitespace only strings - should process successfully")
    void getUserContacts_whitespaceStrings_shouldProcessSuccessfully() {
        // Arrange
        User userWithWhitespace = new User();
        userWithWhitespace.setUserId(33333);
        userWithWhitespace.setLoginName("whitespaceuser");
        userWithWhitespace.setFirstName("Whitespace");
        userWithWhitespace.setSurName("User");
        userWithWhitespace.setEmailAddress("   ");
        userWithWhitespace.setPrimaryPhone("   ");
        userWithWhitespace.setSecondaryEmailAddress("   ");
        userWithWhitespace.setMobilePhone("   ");

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithWhitespace);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("getUserContacts - user with only primary phone - should process successfully")
    void getUserContacts_onlyPrimaryPhone_shouldProcessSuccessfully() {
        // Arrange
        User userWithPhoneOnly = new User();
        userWithPhoneOnly.setUserId(44444);
        userWithPhoneOnly.setLoginName("phoneuser");
        userWithPhoneOnly.setFirstName("Phone");
        userWithPhoneOnly.setSurName("User");
        userWithPhoneOnly.setEmailAddress(null);
        userWithPhoneOnly.setPrimaryPhone("555-1234");
        userWithPhoneOnly.setSecondaryEmailAddress(null);
        userWithPhoneOnly.setMobilePhone(null);

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithPhoneOnly);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("getUserContacts - user with only secondary email - should process successfully")
    void getUserContacts_onlySecondaryEmail_shouldProcessSuccessfully() {
        // Arrange
        User userWithSecondaryEmailOnly = new User();
        userWithSecondaryEmailOnly.setUserId(55555);
        userWithSecondaryEmailOnly.setLoginName("secondaryuser");
        userWithSecondaryEmailOnly.setFirstName("Secondary");
        userWithSecondaryEmailOnly.setSurName("User");
        userWithSecondaryEmailOnly.setEmailAddress(null);
        userWithSecondaryEmailOnly.setPrimaryPhone(null);
        userWithSecondaryEmailOnly.setSecondaryEmailAddress("secondary@example.com");
        userWithSecondaryEmailOnly.setMobilePhone(null);

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithSecondaryEmailOnly);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("getUserContacts - user with only mobile phone - should process successfully")
    void getUserContacts_onlyMobilePhone_shouldProcessSuccessfully() {
        // Arrange
        User userWithMobileOnly = new User();
        userWithMobileOnly.setUserId(66666);
        userWithMobileOnly.setLoginName("mobileuser");
        userWithMobileOnly.setFirstName("Mobile");
        userWithMobileOnly.setSurName("User");
        userWithMobileOnly.setEmailAddress(null);
        userWithMobileOnly.setPrimaryPhone(null);
        userWithMobileOnly.setSecondaryEmailAddress(null);
        userWithMobileOnly.setMobilePhone("555-9999");

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithMobileOnly);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("buildPartnerInboundRequest - with valid user - should create request without error")
    void buildPartnerInboundRequest_validUser_shouldCreateRequestWithoutError() {
        // Arrange
        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(validUser);

        // Assert
        assertThat(result).isTrue();
        ArgumentCaptor<PartnerInboundRequest> captor = ArgumentCaptor.forClass(PartnerInboundRequest.class);
        verify(restrictedPartyScreeningService).screenParty(captor.capture());
        assertThat(captor.getValue()).isNotNull();
        assertThat(captor.getValue().getPartner_Id()).isEqualTo("12345");
    }

    @Test
    @DisplayName("doCompliance - should handle ProcessingException correctly")
    void doCompliance_processingException_shouldWrapInRuntimeException() {
        // Arrange
        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenThrow(new ProcessingException("Processing error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userComplianceService.doCompliance(validUser)
        );

        assertThat(exception.getCause()).isInstanceOf(ProcessingException.class);
        assertThat(exception.getCause().getMessage()).isEqualTo("Processing error");
    }

    @Test
    @DisplayName("doCompliance - should handle BadRequestException correctly during build")
    void doCompliance_badRequestDuringBuild_shouldWrapInRuntimeException() {
        // Arrange - user with null userId will trigger BadRequestException in buildPartnerInboundRequest
        User invalidUser = new User();
        invalidUser.setLoginName("invalid");
        invalidUser.setUserId(null);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userComplianceService.doCompliance(invalidUser)
        );

        assertThat(exception.getCause()).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("doCompliance - with different user ID - should pass through correctly")
    void doCompliance_differentUserId_shouldPassThroughCorrectly() {
        // Arrange
        User differentUser = new User();
        differentUser.setUserId(99999);
        differentUser.setLoginName("different");
        differentUser.setFirstName("Different");
        differentUser.setSurName("User");
        differentUser.setEmailAddress("different@example.com");

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        ArgumentCaptor<PartnerInboundRequest> captor = ArgumentCaptor.forClass(PartnerInboundRequest.class);

        // Act
        boolean result = userComplianceService.doCompliance(differentUser);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService).screenParty(captor.capture());
        assertThat(captor.getValue().getPartner_Id()).isEqualTo("99999");
    }

    @Test
    @DisplayName("doCompliance - with all null contact info - should still build and process")
    void doCompliance_allNullContactInfo_shouldStillProcess() {
        // Arrange
        User userWithNoContacts = new User();
        userWithNoContacts.setUserId(77777);
        userWithNoContacts.setLoginName("nocontacts");
        userWithNoContacts.setFirstName("No");
        userWithNoContacts.setSurName("Contacts");
        userWithNoContacts.setEmailAddress(null);
        userWithNoContacts.setPrimaryPhone(null);
        userWithNoContacts.setSecondaryEmailAddress(null);
        userWithNoContacts.setMobilePhone(null);

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithNoContacts);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }

    @Test
    @DisplayName("doCompliance - with special characters in name - should process successfully")
    void doCompliance_specialCharactersInName_shouldProcessSuccessfully() {
        // Arrange
        User userWithSpecialChars = new User();
        userWithSpecialChars.setUserId(88888);
        userWithSpecialChars.setLoginName("special");
        userWithSpecialChars.setFirstName("John<>");
        userWithSpecialChars.setMiddleName("O'Brien");
        userWithSpecialChars.setSurName("Müller");
        userWithSpecialChars.setEmailAddress("test@example.com");

        when(restrictedPartyScreeningService.screenParty(any(PartnerInboundRequest.class)))
                .thenReturn(passResponse);

        // Act
        boolean result = userComplianceService.doCompliance(userWithSpecialChars);

        // Assert
        assertThat(result).isTrue();
        verify(restrictedPartyScreeningService, times(1)).screenParty(any(PartnerInboundRequest.class));
    }
}
