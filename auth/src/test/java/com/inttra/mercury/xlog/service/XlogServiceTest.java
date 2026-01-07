package com.inttra.mercury.xlog.service;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.XlogConfig;
import com.inttra.mercury.util.ResourceHelper;
import com.inttra.mercury.xlog.model.CreateXlogEntryResponse;
import com.inttra.mercury.xlog.model.ResponseStatusTypeValues;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;


import javax.xml.soap.MessageFactory;
import javax.xml.soap.SOAPBody;
import javax.xml.soap.SOAPConnection;
import javax.xml.soap.SOAPConnectionFactory;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPFault;
import javax.xml.soap.SOAPMessage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.InvalidParameterException;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.withSettings;


@DisplayName("XlogService Tests")
class XlogServiceTest {

    @Mock
    private AuthServiceConfig authServiceConfig;

    @Mock
    private XlogConfig xlogConfig;

    private XlogService xlogService;
    
    private AutoCloseable closeable;

    private static final String TEST_APP_SECURITY_KEY = "test-security-key";
    private static final String TEST_APP_GUID = "test-app-guid";
    private static final String TEST_WEBSERVICE_ID = "test-webservice-id";
    private static final String TEST_XLOG_SERVICE_URL = "http://test-xlog-service.com";

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        when(authServiceConfig.getXlogConfig()).thenReturn(xlogConfig);
        when(xlogConfig.getAppSecurityKey()).thenReturn(TEST_APP_SECURITY_KEY);
        when(xlogConfig.getAppGuid()).thenReturn(TEST_APP_GUID);
        when(xlogConfig.getWebServiceID()).thenReturn(TEST_WEBSERVICE_ID);
        when(xlogConfig.getXlogServiceUrl()).thenReturn(TEST_XLOG_SERVICE_URL);

        xlogService = new XlogService(authServiceConfig);
    }
    
    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should initialize XlogService successfully with valid config")
        void shouldInitializeSuccessfully() {
            XlogService service = new XlogService(authServiceConfig);
            assertThat(service).isNotNull();
            assertThat(service.getRegistrationCreateLogKey()).isEqualTo("Registration_CreateLog");
        }
    }

    @Nested
    @DisplayName("getRegistrationCreateLogKey Tests")
    class GetRegistrationCreateLogKeyTests {

        @Test
        @DisplayName("Should return correct registration create log key")
        void shouldReturnCorrectKey() {
            String key = xlogService.getRegistrationCreateLogKey();
            assertThat(key).isEqualTo("Registration_CreateLog");
        }
    }

    @Nested
    @DisplayName("createLogEntry Tests")
    class CreateLogEntryTests {

        @Test
        @DisplayName("Should create log entry successfully with valid params")
        void shouldCreateLogEntrySuccessfully() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            params.put("${CUSTOM_PARAM}", "custom-value");

            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                // Mock ResourceHelper
                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                // Mock SOAP infrastructure
                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);
                SOAPMessage requestMessage = mock(SOAPMessage.class);
                SOAPMessage responseMessage = createMockedSuccessResponse();

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenReturn(requestMessage);
                when(soapConnection.call(any(SOAPMessage.class), eq(TEST_XLOG_SERVICE_URL)))
                        .thenReturn(responseMessage);

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.ProcessingCompleted);
                assertThat(response.getXlogId()).isEqualTo("9000000000000000000221887237");
                assertThat(response.getErrorText()).isNull();

                verify(soapConnection, times(1)).close();
            }
        }

        @Test
        @DisplayName("Should handle null params gracefully")
        void shouldHandleNullParamsGracefully() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);
                SOAPMessage requestMessage = mock(SOAPMessage.class);
                SOAPMessage responseMessage = createMockedSuccessResponse();

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenReturn(requestMessage);
                when(soapConnection.call(any(SOAPMessage.class), eq(TEST_XLOG_SERVICE_URL)))
                        .thenReturn(responseMessage);

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, null);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.ProcessingCompleted);
            }
        }

        @Test
        @DisplayName("Should handle empty params map")
        void shouldHandleEmptyParamsMap() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);
                SOAPMessage requestMessage = mock(SOAPMessage.class);
                SOAPMessage responseMessage = createMockedSuccessResponse();

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenReturn(requestMessage);
                when(soapConnection.call(any(SOAPMessage.class), eq(TEST_XLOG_SERVICE_URL)))
                        .thenReturn(responseMessage);

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.ProcessingCompleted);
            }
        }

        @Test
        @DisplayName("Should handle SOAP fault response")
        void shouldHandleSoapFaultResponse() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);
                SOAPMessage requestMessage = mock(SOAPMessage.class);
                SOAPMessage responseMessage = createMockFaultResponseMessage();

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenReturn(requestMessage);
                when(soapConnection.call(any(SOAPMessage.class), eq(TEST_XLOG_SERVICE_URL)))
                        .thenReturn(responseMessage);

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.XlogFailure);
                assertThat(response.getErrorText()).isEqualTo("SOAP Fault: Authentication failed");
            }
        }

        @Test
        @DisplayName("Should handle invalid request message key")
        void shouldHandleInvalidRequestMessageKey() throws Exception {
            // Arrange
            String requestMessageKey = "Invalid_Key";
            Map<String, String> params = new HashMap<>();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class)) {
                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.XlogFailure);
                assertThat(response.getErrorText()).contains("Error occurred during XlogService createLog");
            }
        }

        @Test
        @DisplayName("Should handle resource loading exception")
        void shouldHandleResourceLoadingException() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class)) {
                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenThrow(new IOException("Resource not found"));

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.XlogFailure);
                assertThat(response.getErrorText()).contains("Error occurred during XlogService createLog");
            }
        }

        @Test
        @DisplayName("Should handle SOAP connection exception")
        void shouldHandleSoapConnectionException() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                soapFactoryMock.when(SOAPConnectionFactory::newInstance)
                        .thenThrow(new SOAPException("Connection failed"));

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.XlogFailure);
                assertThat(response.getErrorText()).contains("Error occurred during XlogService createLog");
            }
        }

        @Test
        @DisplayName("Should handle SOAP connection close exception gracefully")
        void shouldHandleSoapConnectionCloseException() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);
                SOAPMessage requestMessage = mock(SOAPMessage.class);
                SOAPMessage responseMessage = createMockedSuccessResponse();

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenReturn(requestMessage);
                when(soapConnection.call(any(SOAPMessage.class), eq(TEST_XLOG_SERVICE_URL)))
                        .thenReturn(responseMessage);
                doThrow(new SOAPException("Failed to close connection")).when(soapConnection).close();

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.ProcessingCompleted);
                verify(soapConnection, times(1)).close();
            }
        }

        @Test
        @DisplayName("Should handle null response message")
        void shouldHandleNullResponseMessage() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);
                SOAPMessage requestMessage = mock(SOAPMessage.class);

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenReturn(requestMessage);
                when(soapConnection.call(any(SOAPMessage.class), eq(TEST_XLOG_SERVICE_URL)))
                        .thenReturn(null);

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNull();
            }
        }

        @Test
        @DisplayName("Should handle response with null SOAP body")
        void shouldHandleResponseWithNullSoapBody() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);
                SOAPMessage requestMessage = mock(SOAPMessage.class);
                SOAPMessage responseMessage = mock(SOAPMessage.class);

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenReturn(requestMessage);
                when(soapConnection.call(any(SOAPMessage.class), eq(TEST_XLOG_SERVICE_URL)))
                        .thenReturn(responseMessage);
                when(responseMessage.getSOAPBody()).thenReturn(null);

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNull();
            }
        }

        @Test
        @DisplayName("Should handle response with no LogEntryID")
        void shouldHandleResponseWithNoLogEntryId() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);
                SOAPMessage requestMessage = mock(SOAPMessage.class);
                SOAPMessage responseMessage = createMockedResponseWithoutLogEntryId();

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenReturn(requestMessage);
                when(soapConnection.call(any(SOAPMessage.class), eq(TEST_XLOG_SERVICE_URL)))
                        .thenReturn(responseMessage);

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.ProcessingCompleted);
                assertThat(response.getXlogId()).isNull();
            }
        }

        @Test
        @DisplayName("Should handle response with no ResponseStatus defaults to XlogFailure")
        void shouldHandleResponseWithNoResponseStatus() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);
                SOAPMessage requestMessage = mock(SOAPMessage.class);
                SOAPMessage responseMessage = createMockedResponseWithoutResponseStatus();

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenReturn(requestMessage);
                when(soapConnection.call(any(SOAPMessage.class), eq(TEST_XLOG_SERVICE_URL)))
                        .thenReturn(responseMessage);

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.XlogFailure);
            }
        }

        @Test
        @DisplayName("Should handle MessageFactory exception")
        void shouldHandleMessageFactoryException() throws Exception {
            // Arrange
            String requestMessageKey = "Registration_CreateLog";
            Map<String, String> params = new HashMap<>();
            String mockSoapRequest = buildMockSoapRequest();

            try (MockedStatic<ResourceHelper> resourceHelperMock = mockStatic(ResourceHelper.class);
                 MockedStatic<SOAPConnectionFactory> soapFactoryMock = mockStatic(SOAPConnectionFactory.class);
                 MockedStatic<MessageFactory> messageFactoryMock = mockStatic(MessageFactory.class)) {

                resourceHelperMock.when(() -> ResourceHelper.getResourceAsString(anyString()))
                        .thenReturn(mockSoapRequest);

                SOAPConnectionFactory soapConnectionFactory = mock(SOAPConnectionFactory.class);
                SOAPConnection soapConnection = mock(SOAPConnection.class);
                MessageFactory messageFactory = mock(MessageFactory.class);

                soapFactoryMock.when(SOAPConnectionFactory::newInstance).thenReturn(soapConnectionFactory);
                messageFactoryMock.when(MessageFactory::newInstance).thenReturn(messageFactory);

                when(soapConnectionFactory.createConnection()).thenReturn(soapConnection);
                when(messageFactory.createMessage(any(), any())).thenThrow(new SOAPException("Message creation failed"));

                // Act
                CreateXlogEntryResponse response = xlogService.createLogEntry(requestMessageKey, params);

                // Assert
                assertThat(response).isNotNull();
                assertThat(response.getResponseStatus()).isEqualTo(ResponseStatusTypeValues.XlogFailure);
                assertThat(response.getErrorText()).contains("Error occurred during XlogService createLog");
                verify(soapConnection, times(1)).close();
            }
        }
    }

    // Helper methods to create mock SOAP messages
    private String buildMockSoapRequest() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
                "<soapenv:Header>" +
                "<soapenv:securitykey>${APP_SECURITY_KEY}</soapenv:securitykey>" +
                "<soapenv:guid>${APP_GUID}</soapenv:guid>" +
                "</soapenv:Header>" +
                "<soapenv:Body>" +
                "<ns:CreateLogEntryRequest xmlns:ns=\"http://xml.inttra.com/log/services/01\">" +
                "<WebServiceID>${WEBSERVICEID}</WebServiceID>" +
                "</ns:CreateLogEntryRequest>" +
                "</soapenv:Body>" +
                "</soapenv:Envelope>";
    }

    private String buildMockSuccessResponse() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<env:Envelope xmlns:env=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
                "<env:Body>" +
                "<ns3:CreateLogEntryResponse xmlns:ns3=\"http://xml.inttra.com/log/services/01\">" +
                "<ResponseHeader>" +
                "<ResponseStatus>ProcessingCompleted</ResponseStatus>" +
                "</ResponseHeader>" +
                "<Results>" +
                "<LogEntryID>9000000000000000000221887237</LogEntryID>" +
                "</Results>" +
                "</ns3:CreateLogEntryResponse>" +
                "</env:Body>" +
                "</env:Envelope>";
    }

    // Helper method to create fully mocked SOAP message with expected structure
    private SOAPMessage createMockedSuccessResponse() throws Exception {
        SOAPMessage message = mock(SOAPMessage.class);
        SOAPBody body = mock(SOAPBody.class);
        
        // Create mock nodes for response
        org.w3c.dom.NodeList bodyChildren = mock(org.w3c.dom.NodeList.class);
        org.w3c.dom.Node responseNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        org.w3c.dom.NodeList responseChildren = mock(org.w3c.dom.NodeList.class);
        
        // ResponseHeader node
        org.w3c.dom.Node responseHeaderNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        org.w3c.dom.NodeList headerChildren = mock(org.w3c.dom.NodeList.class);
        org.w3c.dom.Node responseStatusNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        
        // Results node
        org.w3c.dom.Node resultsNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        org.w3c.dom.NodeList resultsChildren = mock(org.w3c.dom.NodeList.class);
        org.w3c.dom.Node logEntryIdNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        
        // Setup ResponseStatus node (leaf node with value)
        when(responseStatusNode.getLocalName()).thenReturn("ResponseStatus");
        when(((javax.xml.soap.Node) responseStatusNode).getValue()).thenReturn("ProcessingCompleted");
        when(responseStatusNode.getNodeType()).thenReturn((short) 1); // ELEMENT_NODE
        when(responseStatusNode.getChildNodes()).thenReturn(mock(org.w3c.dom.NodeList.class));
        when(responseStatusNode.getChildNodes().getLength()).thenReturn(1); // Has text content child
        
        // Setup LogEntryID node (leaf node with value)
        when(logEntryIdNode.getLocalName()).thenReturn("LogEntryID");
        when(((javax.xml.soap.Node) logEntryIdNode).getValue()).thenReturn("9000000000000000000221887237");
        when(logEntryIdNode.getNodeType()).thenReturn((short) 1); // ELEMENT_NODE
        when(logEntryIdNode.getChildNodes()).thenReturn(mock(org.w3c.dom.NodeList.class));
        when(logEntryIdNode.getChildNodes().getLength()).thenReturn(1); // Has text content child
        
        // Setup ResponseHeader children
        when(headerChildren.getLength()).thenReturn(1);
        when(headerChildren.item(0)).thenReturn(responseStatusNode);
        when(responseHeaderNode.getNodeType()).thenReturn((short) 1);
        when(responseHeaderNode.getChildNodes()).thenReturn(headerChildren);
        when(((javax.xml.soap.Node) responseHeaderNode).getValue()).thenReturn(null); // Container node - no value
        
        // Setup Results children
        when(resultsChildren.getLength()).thenReturn(1);
        when(resultsChildren.item(0)).thenReturn(logEntryIdNode);
        when(resultsNode.getNodeType()).thenReturn((short) 1);
        when(resultsNode.getChildNodes()).thenReturn(resultsChildren);
        when(((javax.xml.soap.Node) resultsNode).getValue()).thenReturn(null); // Container node - no value
        
        // Setup response node children (ResponseHeader and Results)
        when(responseChildren.getLength()).thenReturn(2);
        when(responseChildren.item(0)).thenReturn(responseHeaderNode);
        when(responseChildren.item(1)).thenReturn(resultsNode);
        when(responseNode.getNodeType()).thenReturn((short) 1);
        when(responseNode.getChildNodes()).thenReturn(responseChildren);
        when(((javax.xml.soap.Node) responseNode).getValue()).thenReturn(null); // Container node - no value
        
        // Setup body children
        when(bodyChildren.getLength()).thenReturn(1);
        when(bodyChildren.item(0)).thenReturn(responseNode);
        
        when(body.getChildNodes()).thenReturn(bodyChildren);
        when(body.getFault()).thenReturn(null);
        when(message.getSOAPBody()).thenReturn(body);
        
        return message;
    }

    private SOAPMessage createMockedResponseWithoutLogEntryId() throws Exception {
        SOAPMessage message = mock(SOAPMessage.class);
        SOAPBody body = mock(SOAPBody.class);
        
        org.w3c.dom.NodeList bodyChildren = mock(org.w3c.dom.NodeList.class);
        org.w3c.dom.Node responseNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        org.w3c.dom.NodeList responseChildren = mock(org.w3c.dom.NodeList.class);
        
        // ResponseHeader node
        org.w3c.dom.Node responseHeaderNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        org.w3c.dom.NodeList headerChildren = mock(org.w3c.dom.NodeList.class);
        org.w3c.dom.Node responseStatusNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        
        // Results node (empty)
        org.w3c.dom.Node resultsNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        org.w3c.dom.NodeList resultsChildren = mock(org.w3c.dom.NodeList.class);
        
        // Setup ResponseStatus node
        when(responseStatusNode.getLocalName()).thenReturn("ResponseStatus");
        when(((javax.xml.soap.Node) responseStatusNode).getValue()).thenReturn("ProcessingCompleted");
        when(responseStatusNode.getNodeType()).thenReturn((short) 1);
        when(responseStatusNode.getChildNodes()).thenReturn(mock(org.w3c.dom.NodeList.class));
        when(responseStatusNode.getChildNodes().getLength()).thenReturn(1);
        
        // Setup ResponseHeader children
        when(headerChildren.getLength()).thenReturn(1);
        when(headerChildren.item(0)).thenReturn(responseStatusNode);
        when(responseHeaderNode.getNodeType()).thenReturn((short) 1);
        when(responseHeaderNode.getChildNodes()).thenReturn(headerChildren);
        when(((javax.xml.soap.Node) responseHeaderNode).getValue()).thenReturn(null);
        
        // Setup empty Results children
        when(resultsChildren.getLength()).thenReturn(0);
        when(resultsNode.getNodeType()).thenReturn((short) 1);
        when(resultsNode.getChildNodes()).thenReturn(resultsChildren);
        when(((javax.xml.soap.Node) resultsNode).getValue()).thenReturn(null);
        
        // Setup response node children
        when(responseChildren.getLength()).thenReturn(2);
        when(responseChildren.item(0)).thenReturn(responseHeaderNode);
        when(responseChildren.item(1)).thenReturn(resultsNode);
        when(responseNode.getNodeType()).thenReturn((short) 1);
        when(responseNode.getChildNodes()).thenReturn(responseChildren);
        when(((javax.xml.soap.Node) responseNode).getValue()).thenReturn(null);
        
        // Setup body children
        when(bodyChildren.getLength()).thenReturn(1);
        when(bodyChildren.item(0)).thenReturn(responseNode);
        
        when(body.getChildNodes()).thenReturn(bodyChildren);
        when(body.getFault()).thenReturn(null);
        when(message.getSOAPBody()).thenReturn(body);
        
        return message;
    }

    private SOAPMessage createMockedResponseWithoutResponseStatus() throws Exception {
        SOAPMessage message = mock(SOAPMessage.class);
        SOAPBody body = mock(SOAPBody.class);
        
        org.w3c.dom.NodeList bodyChildren = mock(org.w3c.dom.NodeList.class);
        org.w3c.dom.Node responseNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        org.w3c.dom.NodeList responseChildren = mock(org.w3c.dom.NodeList.class);
        
        // ResponseHeader node (empty)
        org.w3c.dom.Node responseHeaderNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        org.w3c.dom.NodeList headerChildren = mock(org.w3c.dom.NodeList.class);
        
        // Results node
        org.w3c.dom.Node resultsNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        org.w3c.dom.NodeList resultsChildren = mock(org.w3c.dom.NodeList.class);
        org.w3c.dom.Node logEntryIdNode = mock(org.w3c.dom.Node.class, withSettings().extraInterfaces(javax.xml.soap.Node.class));
        
        // Setup LogEntryID node
        when(logEntryIdNode.getLocalName()).thenReturn("LogEntryID");
        when(((javax.xml.soap.Node) logEntryIdNode).getValue()).thenReturn("9000000000000000000221887237");
        when(logEntryIdNode.getNodeType()).thenReturn((short) 1);
        when(logEntryIdNode.getChildNodes()).thenReturn(mock(org.w3c.dom.NodeList.class));
        when(logEntryIdNode.getChildNodes().getLength()).thenReturn(1);
        
        // Setup empty ResponseHeader children
        when(headerChildren.getLength()).thenReturn(0);
        when(responseHeaderNode.getNodeType()).thenReturn((short) 1);
        when(responseHeaderNode.getChildNodes()).thenReturn(headerChildren);
        when(((javax.xml.soap.Node) responseHeaderNode).getValue()).thenReturn(null);
        
        // Setup Results children
        when(resultsChildren.getLength()).thenReturn(1);
        when(resultsChildren.item(0)).thenReturn(logEntryIdNode);
        when(resultsNode.getNodeType()).thenReturn((short) 1);
        when(resultsNode.getChildNodes()).thenReturn(resultsChildren);
        when(((javax.xml.soap.Node) resultsNode).getValue()).thenReturn(null);
        
        // Setup response node children
        when(responseChildren.getLength()).thenReturn(2);
        when(responseChildren.item(0)).thenReturn(responseHeaderNode);
        when(responseChildren.item(1)).thenReturn(resultsNode);
        when(responseNode.getNodeType()).thenReturn((short) 1);
        when(responseNode.getChildNodes()).thenReturn(responseChildren);
        when(((javax.xml.soap.Node) responseNode).getValue()).thenReturn(null);
        
        // Setup body children
        when(bodyChildren.getLength()).thenReturn(1);
        when(bodyChildren.item(0)).thenReturn(responseNode);
        
        when(body.getChildNodes()).thenReturn(bodyChildren);
        when(body.getFault()).thenReturn(null);
        when(message.getSOAPBody()).thenReturn(body);
        
        return message;
    }

    private SOAPMessage createMockFaultResponseMessage() throws Exception {
        SOAPMessage message = mock(SOAPMessage.class);
        SOAPBody body = mock(SOAPBody.class);
        SOAPFault fault = mock(SOAPFault.class);

        when(message.getSOAPBody()).thenReturn(body);
        when(body.getFault()).thenReturn(fault);
        when(fault.getFaultString()).thenReturn("SOAP Fault: Authentication failed");

        return message;
    }
}
