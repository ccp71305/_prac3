package networkservice.user;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.networkservices.user.UserService;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;

public class UserServiceTest {

    private ServiceClient client;
    private ServiceDefinition serviceDefinition;
    private UserService userService;

    @Before
    public void setUp() {
        client = mock(ServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://dummy-uri");
        userService = new UserService(serviceDefinition, client);
    }

    @Test
    public void testCreateUser_Success() {
        User userRequest = new User();
        User userResponse = new User();
        Response response = mock(Response.class);

        when(client.post(anyString(), eq(userRequest), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.OK.getStatusCode());
        when(response.readEntity(User.class)).thenReturn(userResponse);

        User result = userService.createUser(userRequest);

        assertNotNull(result);
        assertEquals(userResponse, result);
        verify(client).post(anyString(), eq(userRequest), eq(Response.class));
    }

    @Test(expected = RuntimeException.class)
    public void testCreateUser_Failure() {
        User userRequest = new User();
        Response response = mock(Response.class);

        when(client.post(anyString(), eq(userRequest), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.BAD_REQUEST.getStatusCode());
        when(response.readEntity(String.class)).thenReturn("error");

        try {
            userService.createUser(userRequest);
        } finally {
            verify(client).post(anyString(), eq(userRequest), eq(Response.class));
        }
    }
}
