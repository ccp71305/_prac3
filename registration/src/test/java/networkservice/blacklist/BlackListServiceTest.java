package networkservice.blacklist;

import com.inttra.mercury.registration.networkservices.blacklist.BlackListService;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.networkservices.company.model.EmailBlacklist;
import com.inttra.mercury.registration.model.ExceptionResponse;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.verify;

public class BlackListServiceTest {

    private ServiceClient client;
    private ServiceDefinition serviceDefinition;
    private BlackListService blackListService;

    @Before
    public void setUp() {
        client = mock(ServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://dummy-uri");
        blackListService = new BlackListService(serviceDefinition, client);
    }

    @Test
    public void testIsEmailBlackListed_ReturnsTrue_WhenEmailIsBlacklisted() {
        String email = "blacklisted@example.com";
        Response response = mock(Response.class);
        EmailBlacklist emailBlacklist = mock(EmailBlacklist.class);

        when(client.post(anyString(), eq(email), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.OK.getStatusCode());
        when(response.readEntity(EmailBlacklist.class)).thenReturn(emailBlacklist);
        when(emailBlacklist.getEmailAddress()).thenReturn(email);

        boolean result = blackListService.isEmailBlackListed(email);

        assertTrue(result);
        verify(client).post(anyString(), eq(email), eq(Response.class));
    }

    @Test
    public void testIsEmailBlackListed_ReturnsFalse_WhenEmailNotBlacklisted() {
        String email = "notblacklisted@example.com";
        Response response = mock(Response.class);
        EmailBlacklist emailBlacklist = mock(EmailBlacklist.class);

        when(client.post(anyString(), eq(email), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.OK.getStatusCode());
        when(response.readEntity(EmailBlacklist.class)).thenReturn(emailBlacklist);
        when(emailBlacklist.getEmailAddress()).thenReturn("");

        boolean result = blackListService.isEmailBlackListed(email);

        assertFalse(result);
    }

    @Test(expected = RuntimeException.class)
    public void testIsEmailBlackListed_ThrowsException_WhenResponseStatusNotOK() {
        String email = "any@example.com";
        Response response = mock(Response.class);
        ExceptionResponse errorResponse = new ExceptionResponse();
        errorResponse.setErrorMessages(java.util.Arrays.asList("Some error"));

        when(client.post(anyString(), eq(email), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.BAD_REQUEST.getStatusCode());
        when(response.readEntity(ExceptionResponse.class)).thenReturn(errorResponse);

        try {
            blackListService.isEmailBlackListed(email);
        } finally {
            verify(client).post(anyString(), eq(email), eq(Response.class));
        }
    }

    @Test
    public void testIsEmailBlackListed_ReturnsFalse_WhenEmailAddressIsNull() {
        String email = "null@example.com";
        Response response = mock(Response.class);
        EmailBlacklist emailBlacklist = mock(EmailBlacklist.class);

        when(client.post(anyString(), eq(email), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.OK.getStatusCode());
        when(response.readEntity(EmailBlacklist.class)).thenReturn(emailBlacklist);
        when(emailBlacklist.getEmailAddress()).thenReturn(null);

        boolean result = blackListService.isEmailBlackListed(email);

        assertFalse(result);
    }
}
