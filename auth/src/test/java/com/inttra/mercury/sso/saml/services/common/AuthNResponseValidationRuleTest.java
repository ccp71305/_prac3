package com.inttra.mercury.sso.saml.services.common;

import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.utils.saml.Constants;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.opensaml.common.binding.SAMLMessageContext;
import org.opensaml.saml2.core.AuthnRequest;
import org.opensaml.saml2.core.Issuer;
import org.opensaml.saml2.core.Response;
import org.opensaml.saml2.core.Status;
import org.opensaml.saml2.core.StatusCode;
import org.opensaml.ws.message.MessageContext;
import org.opensaml.ws.security.SecurityPolicyException;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Test class for AuthNResponseValidationRule with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class AuthNResponseValidationRuleTest {

    @Mock
    private SamlMessageStorageService samlMessageStorageService;

    @Mock
    private SAMLMessageContext samlMessageContext;

    @Mock
    private MessageContext nonSamlMessageContext;

    @Mock
    private Response response;

    @Mock
    private Status status;

    @Mock
    private StatusCode statusCode;

    @Mock
    private Issuer issuer;

    @Mock
    private SamlMessageDetail samlMessageDetail;

    private AuthNResponseValidationRule validationRule;

    @Before
    public void setUp() {
        validationRule = new AuthNResponseValidationRule(samlMessageStorageService);
    }

    // ========== Constructor Tests ==========

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Assert
        assertNotNull(validationRule);
        assertTrue(validationRule.isRuleRequired());
    }

    // ========== Evaluate Tests - Rule Disabled ==========

    @Test
    public void testEvaluate_WhenRuleIsDisabled_ReturnsEarly() throws SecurityPolicyException {
        // Arrange
        validationRule.setRuleRequired(false);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert
        verify(samlMessageStorageService, never()).getSamlMessageDetail(anyString(), anyString());
    }

    // ========== Evaluate Tests - Non-SAML Context ==========

    @Test
    public void testEvaluate_WhenNotSAMLMessageContext_HandlesGracefully() throws SecurityPolicyException {
        // Act
        validationRule.evaluate(nonSamlMessageContext);

        // Assert - no exception thrown
        verify(samlMessageStorageService, never()).getSamlMessageDetail(anyString(), anyString());
    }

    // ========== Evaluate Tests - No Inbound Message ==========

    @Test
    public void testEvaluate_WhenNoInboundMessage_SkipsValidation() throws SecurityPolicyException {
        // Arrange
        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(null);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert
        verify(samlMessageStorageService, never()).getSamlMessageDetail(anyString(), anyString());
    }

    // ========== Evaluate Tests - Non-Response Message ==========

    @Test
    public void testEvaluate_WhenNotResponseMessage_SkipsValidation() throws SecurityPolicyException {
        // Arrange
        AuthnRequest authnRequest = mock(AuthnRequest.class);
        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(authnRequest);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert
        verify(samlMessageStorageService, never()).getSamlMessageDetail(anyString(), anyString());
    }

    // ========== Evaluate Tests - Non-Success Status ==========

    @Test
    public void testEvaluate_WhenStatusNotSuccess_SkipsValidation() throws SecurityPolicyException {
        // Arrange
        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.REQUESTER_URI);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert
        verify(samlMessageStorageService, never()).getSamlMessageDetail(anyString(), anyString());
    }

    // ========== Evaluate Tests - Success with Valid Message ==========

    @Test
    public void testEvaluate_WhenSuccessWithValidMessage_PassesValidation() throws SecurityPolicyException {
        // Arrange
        String messageId = "test-message-id";
        String recipientEntityId = "test-recipient";
        String relayState = "test-relay-state";

        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(samlMessageContext.getRelayState()).thenReturn(relayState);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.SUCCESS_URI);
        when(response.getInResponseTo()).thenReturn(messageId);
        when(response.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(recipientEntityId);
        when(samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId))
                .thenReturn(samlMessageDetail);
        when(samlMessageDetail.getMessageType()).thenReturn(AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME);

        Map<String, String> details = new HashMap<>();
        details.put(Constants.KEY_RELAY_STATE, relayState);
        when(samlMessageDetail.getDetails()).thenReturn(details);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert
        verify(samlMessageStorageService).getSamlMessageDetail(messageId, recipientEntityId);
        verify(samlMessageContext, never()).setRelayState(anyString());
    }

    // ========== Evaluate Tests - Message Detail Not Found ==========

    @Test
    public void testEvaluate_WhenMessageDetailNotFound_ThrowsException() {
        // Arrange
        String messageId = "test-message-id";
        String recipientEntityId = "test-recipient";

        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.SUCCESS_URI);
        when(response.getInResponseTo()).thenReturn(messageId);
        when(response.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(recipientEntityId);
        when(samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId))
                .thenReturn(null);

        // Act & Assert
        SecurityPolicyException exception = assertThrows(SecurityPolicyException.class, () -> {
            validationRule.evaluate(samlMessageContext);
        });

        assertTrue(exception.getMessage().contains("inResponseTo"));
        assertTrue(exception.getMessage().contains(messageId));
    }

    // ========== Evaluate Tests - Invalid Message Type ==========

    @Test
    public void testEvaluate_WhenInvalidMessageType_ThrowsException() {
        // Arrange
        String messageId = "test-message-id";
        String recipientEntityId = "test-recipient";

        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.SUCCESS_URI);
        when(response.getInResponseTo()).thenReturn(messageId);
        when(response.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(recipientEntityId);
        when(samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId))
                .thenReturn(samlMessageDetail);
        when(samlMessageDetail.getMessageType()).thenReturn("InvalidType");

        // Act & Assert
        SecurityPolicyException exception = assertThrows(SecurityPolicyException.class, () -> {
            validationRule.evaluate(samlMessageContext);
        });

        assertTrue(exception.getMessage().contains("inResponseTo"));
        assertTrue(exception.getMessage().contains(messageId));
    }

    // ========== Evaluate Tests - Relay State Mismatch ==========

    @Test
    public void testEvaluate_WhenRelayStateMismatch_ThrowsException() {
        // Arrange
        String messageId = "test-message-id";
        String recipientEntityId = "test-recipient";
        String actualRelayState = "actual-relay-state";
        String expectedRelayState = "expected-relay-state";

        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(samlMessageContext.getRelayState()).thenReturn(actualRelayState);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.SUCCESS_URI);
        when(response.getInResponseTo()).thenReturn(messageId);
        when(response.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(recipientEntityId);
        when(samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId))
                .thenReturn(samlMessageDetail);
        when(samlMessageDetail.getMessageType()).thenReturn(AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME);

        Map<String, String> details = new HashMap<>();
        details.put(Constants.KEY_RELAY_STATE, expectedRelayState);
        when(samlMessageDetail.getDetails()).thenReturn(details);

        // Act & Assert
        SecurityPolicyException exception = assertThrows(SecurityPolicyException.class, () -> {
            validationRule.evaluate(samlMessageContext);
        });

        assertTrue(exception.getMessage().contains("relaystate"));
        assertTrue(exception.getMessage().contains(actualRelayState));
    }

    // ========== Evaluate Tests - Empty Relay State in Request ==========

    @Test
    public void testEvaluate_WhenEmptyRelayStateInRequest_SkipsRelayStateValidation() throws SecurityPolicyException {
        // Arrange
        String messageId = "test-message-id";
        String recipientEntityId = "test-recipient";
        String actualRelayState = "actual-relay-state";

        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(samlMessageContext.getRelayState()).thenReturn(actualRelayState);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.SUCCESS_URI);
        when(response.getInResponseTo()).thenReturn(messageId);
        when(response.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(recipientEntityId);
        when(samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId))
                .thenReturn(samlMessageDetail);
        when(samlMessageDetail.getMessageType()).thenReturn(AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME);

        Map<String, String> details = new HashMap<>();
        details.put(Constants.KEY_RELAY_STATE, "");
        when(samlMessageDetail.getDetails()).thenReturn(details);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert - no exception thrown
        verify(samlMessageStorageService).getSamlMessageDetail(messageId, recipientEntityId);
    }

    // ========== Evaluate Tests - Null Relay State in Request ==========

    @Test
    public void testEvaluate_WhenNullRelayStateInRequest_SkipsRelayStateValidation() throws SecurityPolicyException {
        // Arrange
        String messageId = "test-message-id";
        String recipientEntityId = "test-recipient";
        String actualRelayState = "actual-relay-state";

        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(samlMessageContext.getRelayState()).thenReturn(actualRelayState);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.SUCCESS_URI);
        when(response.getInResponseTo()).thenReturn(messageId);
        when(response.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(recipientEntityId);
        when(samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId))
                .thenReturn(samlMessageDetail);
        when(samlMessageDetail.getMessageType()).thenReturn(AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME);

        Map<String, String> details = new HashMap<>();
        details.put(Constants.KEY_RELAY_STATE, null);
        when(samlMessageDetail.getDetails()).thenReturn(details);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert - no exception thrown
        verify(samlMessageStorageService).getSamlMessageDetail(messageId, recipientEntityId);
    }

    // ========== Evaluate Tests - With Destination URL ==========

    @Test
    public void testEvaluate_WhenDestinationUrlPresent_UpdatesRelayState() throws SecurityPolicyException {
        // Arrange
        String messageId = "test-message-id";
        String recipientEntityId = "test-recipient";
        String relayState = "test-relay-state";
        String destinationUrl = "https://destination.url";

        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(samlMessageContext.getRelayState()).thenReturn(relayState);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.SUCCESS_URI);
        when(response.getInResponseTo()).thenReturn(messageId);
        when(response.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(recipientEntityId);
        when(samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId))
                .thenReturn(samlMessageDetail);
        when(samlMessageDetail.getMessageType()).thenReturn(AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME);

        Map<String, String> details = new HashMap<>();
        details.put(Constants.KEY_RELAY_STATE, relayState);
        details.put(Constants.KEY_DESTINATION_URL, destinationUrl);
        when(samlMessageDetail.getDetails()).thenReturn(details);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert
        verify(samlMessageContext).setRelayState(destinationUrl);
    }

    // ========== Evaluate Tests - Empty Destination URL ==========

    @Test
    public void testEvaluate_WhenEmptyDestinationUrl_DoesNotUpdateRelayState() throws SecurityPolicyException {
        // Arrange
        String messageId = "test-message-id";
        String recipientEntityId = "test-recipient";
        String relayState = "test-relay-state";

        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(samlMessageContext.getRelayState()).thenReturn(relayState);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.SUCCESS_URI);
        when(response.getInResponseTo()).thenReturn(messageId);
        when(response.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(recipientEntityId);
        when(samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId))
                .thenReturn(samlMessageDetail);
        when(samlMessageDetail.getMessageType()).thenReturn(AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME);

        Map<String, String> details = new HashMap<>();
        details.put(Constants.KEY_RELAY_STATE, relayState);
        details.put(Constants.KEY_DESTINATION_URL, "");
        when(samlMessageDetail.getDetails()).thenReturn(details);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert
        verify(samlMessageContext, never()).setRelayState(anyString());
    }

    // ========== Getter and Setter Tests ==========

    @Test
    public void testSetRuleRequired_SetsValue() {
        // Act
        validationRule.setRuleRequired(false);

        // Assert
        assertFalse(validationRule.isRuleRequired());
    }

    @Test
    public void testIsRuleRequired_ReturnsCorrectValue() {
        // Arrange
        validationRule.setRuleRequired(true);

        // Assert
        assertTrue(validationRule.isRuleRequired());
    }

    // ========== Case Insensitive Tests ==========

    @Test
    public void testEvaluate_RelayStateComparisonIsCaseInsensitive_Match() throws SecurityPolicyException {
        // Arrange
        String messageId = "test-message-id";
        String recipientEntityId = "test-recipient";
        String actualRelayState = "RelayState";
        String expectedRelayState = "relaystate";

        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(response);
        when(samlMessageContext.getRelayState()).thenReturn(actualRelayState);
        when(response.getStatus()).thenReturn(status);
        when(status.getStatusCode()).thenReturn(statusCode);
        when(statusCode.getValue()).thenReturn(StatusCode.SUCCESS_URI);
        when(response.getInResponseTo()).thenReturn(messageId);
        when(response.getIssuer()).thenReturn(issuer);
        when(issuer.getValue()).thenReturn(recipientEntityId);
        when(samlMessageStorageService.getSamlMessageDetail(messageId, recipientEntityId))
                .thenReturn(samlMessageDetail);
        when(samlMessageDetail.getMessageType()).thenReturn(AuthnRequest.DEFAULT_ELEMENT_LOCAL_NAME);

        Map<String, String> details = new HashMap<>();
        details.put(Constants.KEY_RELAY_STATE, expectedRelayState);
        when(samlMessageDetail.getDetails()).thenReturn(details);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert - no exception thrown
        verify(samlMessageStorageService).getSamlMessageDetail(messageId, recipientEntityId);
    }

    // ========== Null Context Tests ==========

    @Test
    public void testEvaluate_WhenSAMLMessageContextButNullInboundMessage_HandlesGracefully() throws SecurityPolicyException {
        // Arrange
        when(samlMessageContext.getInboundSAMLMessage()).thenReturn(null);

        // Act
        validationRule.evaluate(samlMessageContext);

        // Assert - no exception thrown
        verify(samlMessageStorageService, never()).getSamlMessageDetail(anyString(), anyString());
    }
}
