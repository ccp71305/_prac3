package com.inttra.mercury.users.service;

import com.accuity.facfilter.webservice.FilterServiceSoap11BindingStub;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.AccuityConfig;
import org.apache.axis.AxisFault;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.MockitoJUnitRunner;

import java.net.MalformedURLException;
import java.net.URL;
import java.rmi.RemoteException;

import static org.junit.Assert.*;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AccuityValidationServiceUnitTest {

    @Mock
    private AuthServiceConfig authServiceConfig;
    
    @Mock
    private AccuityConfig accuityConfig;

    private AccuityValidationService accuityValidationService;

    private static final String TEST_URL = "https://test.compliance-link.com/ComplianceLinkWS/services/FilterService";
    private static final String TEST_CLIENT_ID = "test-client-id";
    private static final String TEST_FIRST_NAME = "John";
    private static final String TEST_MIDDLE_NAME = "Robert";
    private static final String TEST_LAST_NAME = "Smith";
    private static final Integer TEST_USER_ID = 12345;

    @Before
    public void setUp() {
        when(authServiceConfig.getAccuityConfig()).thenReturn(accuityConfig);
        when(accuityConfig.getAccuityURL()).thenReturn(TEST_URL);
        when(accuityConfig.getAccuityClientId()).thenReturn(TEST_CLIENT_ID);
        accuityValidationService = new AccuityValidationService(authServiceConfig);
    }

    @Test
    public void checkOFACHit_noHitResponse_returnsFalse() throws Exception {
        String noHitResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><Results IsHit=\"N\"/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> {
                    assertEquals(2, context.arguments().size());
                    assertTrue(context.arguments().get(0) instanceof URL);
                    assertNull(context.arguments().get(1));
                    when(mock.filterDoc(anyString())).thenReturn(noHitResponse);
                })) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);

            assertFalse(result);
            assertEquals(1, mockConstruction.constructed().size());
            verify(mockConstruction.constructed().get(0)).filterDoc(anyString());
        }
    }

    @Test
    public void checkOFACHit_hitResponseWithY_returnsTrue() throws Exception {
        String hitResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><Results IsHit=\"Y\"/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(hitResponse))) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);

            assertTrue(result);
            verify(mockConstruction.constructed().get(0)).filterDoc(anyString());
        }
    }

    @Test
    public void checkOFACHit_missingIsHitAttribute_returnsTrue() throws Exception {
        String responseWithoutIsHit = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><Results/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(responseWithoutIsHit))) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);

            assertTrue(result);
        }
    }

    @Test
    public void checkOFACHit_withMiddleAndLastName_success() throws Exception {
        String noHitResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><Results IsHit=\"N\"/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(noHitResponse))) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);

            assertFalse(result);
            verify(mockConstruction.constructed().get(0)).filterDoc(anyString());
        }
    }

    @Test
    public void checkOFACHit_withoutMiddleName_success() throws Exception {
        String noHitResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><Results IsHit=\"N\"/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(noHitResponse))) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, null, TEST_LAST_NAME, TEST_USER_ID);

            assertFalse(result);
            verify(mockConstruction.constructed().get(0)).filterDoc(anyString());
        }
    }

    @Test
    public void checkOFACHit_withEmptyMiddleName_success() throws Exception {
        String noHitResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><Results IsHit=\"N\"/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(noHitResponse))) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, "", TEST_LAST_NAME, TEST_USER_ID);

            assertFalse(result);
            verify(mockConstruction.constructed().get(0)).filterDoc(anyString());
        }
    }

    @Test
    public void checkOFACHit_withoutLastName_success() throws Exception {
        String noHitResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><Results IsHit=\"N\"/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(noHitResponse))) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, null, TEST_USER_ID);

            assertFalse(result);
            verify(mockConstruction.constructed().get(0)).filterDoc(anyString());
        }
    }

    @Test
    public void checkOFACHit_withEmptyLastName_success() throws Exception {
        String noHitResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><Results IsHit=\"N\"/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(noHitResponse))) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, "", TEST_USER_ID);

            assertFalse(result);
            verify(mockConstruction.constructed().get(0)).filterDoc(anyString());
        }
    }

    @Test
    public void checkOFACHit_onlyFirstName_success() throws Exception {
        String noHitResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><Results IsHit=\"N\"/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(noHitResponse))) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, null, null, TEST_USER_ID);

            assertFalse(result);
            verify(mockConstruction.constructed().get(0)).filterDoc(anyString());
        }
    }

    @Test(expected = MalformedURLException.class)
    public void checkOFACHit_malformedURLException_throwsException() throws Exception {
        when(accuityConfig.getAccuityURL()).thenReturn("invalid-url");
        AccuityValidationService serviceWithBadUrl = new AccuityValidationService(authServiceConfig);

        serviceWithBadUrl.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);
    }

    @Test
    public void checkOFACHit_remoteException_throwsException() throws Exception {
        RemoteException remoteException = new RemoteException("Service unavailable");

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenThrow(remoteException))) {

            try {
                accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);
                fail("Expected RemoteException to be thrown");
            } catch (RemoteException thrown) {
                assertEquals("Service unavailable", thrown.getMessage());
            }
        }
    }

    @Test(expected = AxisFault.class)
    public void checkOFACHit_axisFault_throwsRemoteException() throws Exception {
        AxisFault axisFault = new AxisFault("SOAP Fault");

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenThrow(axisFault))) {

            accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);
        }
    }

    @Test(expected = IllegalStateException.class)
    public void checkOFACHit_nullResponse_throwsIllegalStateException() throws Exception {
        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(null))) {

            accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);
        }
    }

    @Test(expected = IllegalStateException.class)
    public void checkOFACHit_emptyResponse_throwsIllegalStateException() throws Exception {
        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(""))) {

            accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);
        }
    }

    @Test(expected = IllegalStateException.class)
    public void checkOFACHit_invalidXMLResponse_throwsIllegalStateException() throws Exception {
        String invalidXml = "This is not XML";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(invalidXml))) {

            accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);
        }
    }

    @Test(expected = IllegalStateException.class)
    public void checkOFACHit_malformedXMLResponse_throwsIllegalStateException() throws Exception {
        String malformedXml = "<?xml version=\"1.0\"?><Response><Results>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(malformedXml))) {

            accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);
        }
    }

    @Test
    public void checkOFACHit_responseWithoutResultsElement_returnsTrue() throws Exception {
        String responseWithoutResults = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Response><SomeOtherElement/></Response>";

        try (MockedConstruction<FilterServiceSoap11BindingStub> mockConstruction = mockConstruction(
                FilterServiceSoap11BindingStub.class,
                (mock, context) -> when(mock.filterDoc(anyString())).thenReturn(responseWithoutResults))) {

            boolean result = accuityValidationService.checkOFACHit(TEST_FIRST_NAME, TEST_MIDDLE_NAME, TEST_LAST_NAME, TEST_USER_ID);

            assertTrue(result);
        }
    }
}
