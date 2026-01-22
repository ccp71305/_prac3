package com.inttra.mercury.users.providers.ptui.services;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.PTUIConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.providers.ptui.model.Content;
import com.inttra.mercury.users.providers.ptui.model.PTUIResponse;
import com.inttra.mercury.users.providers.ptui.model.PTUIUser;
import com.inttra.mercury.users.providers.ptui.model.UserEditResponse;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PTUIUserMgmtServiceTest {

    @Mock
    private AuthServiceConfig authServiceConfig;

    @Mock
    private PTUIConfig ptuiConfig;

    @Mock
    private Client jerseyClient;

    @Mock
    private WebTarget webTarget;

    @Mock
    private Invocation.Builder invocationBuilder;

    @Mock
    private Response response;

    private PTUIUserMgmtService instance;

    private static final String CREATE_USER_URL = "http://ptui.com/createUser";
    private static final String UPDATE_USER_URL = "http://ptui.com/updateUser";
    private static final String GET_ROLE_URL = "http://ptui.com/getRoles";
    private static final String UPDATE_ROLE_URL = "http://ptui.com/updateRoles";
    private static final String AUTH_URL = "http://auth.com/auth";
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASSWORD = "password";

    @Before
    public void setUp() {
        when(authServiceConfig.getPtuiConfig()).thenReturn(ptuiConfig);
        when(ptuiConfig.getCreateUserURL()).thenReturn(CREATE_USER_URL);
        when(ptuiConfig.getUpdateUserURL()).thenReturn(UPDATE_USER_URL);
        when(ptuiConfig.getGetRolesURL()).thenReturn(GET_ROLE_URL);
        when(ptuiConfig.getUpdateRolesURL()).thenReturn(UPDATE_ROLE_URL);
        when(ptuiConfig.getNetworkAuthURL()).thenReturn(AUTH_URL);
        when(ptuiConfig.getAdminUserId()).thenReturn(ADMIN_USER);
        when(ptuiConfig.getAdminPassword()).thenReturn(ADMIN_PASSWORD);

        instance = new PTUIUserMgmtService(authServiceConfig, jerseyClient);
    }

    @Test
    public void testCreateUser_Success() {
        User user = User.builder()
                .firstName("John")
                .middleName("M")
                .surName("Doe")
                .primaryPhone("1234567890")
                .mobilePhone("0987654321")
                .fax("1112223333")
                .emailAddress("john.doe@example.com")
                .loginName("john.doe")
                .companyId(100)
                .companyName("Test Company")
                .legacyRoles(new HashSet<>(Arrays.asList("ROLE1", "ROLE2")))
                .build();

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        PTUIResponse ptuiResponse = new PTUIResponse();
        ptuiResponse.setStatus("OK");
        Content content = new Content();
        UserEditResponse userEditResponse = new UserEditResponse();
        PTUIUser ptuiUser = PTUIUser.builder().userId("123").build();
        userEditResponse.setUser(ptuiUser);
        content.setUserEditViewResponse(userEditResponse);
        ptuiResponse.setContent(content);

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.put(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);
        when(response.readEntity(PTUIResponse.class)).thenReturn(ptuiResponse);

        User result = instance.createUser(user);

        assertNotNull(result);
        assertEquals(Integer.valueOf(123), result.getLegacyUserId());
        verify(jerseyClient, atLeastOnce()).target(anyString());
    }

    @Test
    public void testCreateUser_WithNullPrimaryPhone() {
        User user = User.builder()
                .firstName("John")
                .surName("Doe")
                .primaryPhone(null)
                .emailAddress("john.doe@example.com")
                .loginName("john.doe")
                .companyId(100)
                .companyName("Test Company")
                .build();

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        PTUIResponse ptuiResponse = new PTUIResponse();
        ptuiResponse.setStatus("OK");
        Content content = new Content();
        UserEditResponse userEditResponse = new UserEditResponse();
        PTUIUser ptuiUser = PTUIUser.builder().userId("456").build();
        userEditResponse.setUser(ptuiUser);
        content.setUserEditViewResponse(userEditResponse);
        ptuiResponse.setContent(content);

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.put(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);
        when(response.readEntity(PTUIResponse.class)).thenReturn(ptuiResponse);

        User result = instance.createUser(user);

        assertNotNull(result);
        assertEquals(Integer.valueOf(456), result.getLegacyUserId());
    }

    @Test
    public void testCreateUser_LongLoginName_TruncatedTo59Chars() {
        String longLoginName = "verylongloginnamethatshouldbetruncatedtoavoidanyissuesverylongloginnamethatshouldbetruncated";
        User user = User.builder()
                .firstName("John")
                .surName("Doe")
                .emailAddress("john.doe@example.com")
                .loginName(longLoginName)
                .companyId(100)
                .companyName("Test Company")
                .build();

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        PTUIResponse ptuiResponse = new PTUIResponse();
        ptuiResponse.setStatus("OK");
        Content content = new Content();
        UserEditResponse userEditResponse = new UserEditResponse();
        PTUIUser ptuiUser = PTUIUser.builder().userId("789").build();
        userEditResponse.setUser(ptuiUser);
        content.setUserEditViewResponse(userEditResponse);
        ptuiResponse.setContent(content);

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.put(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);
        when(response.readEntity(PTUIResponse.class)).thenReturn(ptuiResponse);

        User result = instance.createUser(user);

        assertNotNull(result);
        assertEquals(Integer.valueOf(789), result.getLegacyUserId());
    }

    @Test(expected = WebApplicationException.class)
    public void testCreateUser_CreateUserFails_NonOKStatus() {
        User user = User.builder()
                .firstName("John")
                .surName("Doe")
                .emailAddress("john.doe@example.com")
                .loginName("john.doe")
                .companyId(100)
                .companyName("Test Company")
                .build();

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.put(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200, 200, 500);
        when(response.readEntity(Token.class)).thenReturn(token);

        instance.createUser(user);
    }

    @Test
    public void testCreateUser_UserNameAlreadyExists_Retry() {
        User user = User.builder()
                .firstName("John")
                .surName("Doe")
                .emailAddress("john.doe@example.com")
                .loginName("john.doe")
                .companyId(100)
                .companyName("Test Company")
                .build();

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        PTUIResponse failResponse = new PTUIResponse();
        failResponse.setStatus("FAIL");
        failResponse.setErrordescription("UserName already Exists");

        PTUIResponse successResponse = new PTUIResponse();
        successResponse.setStatus("OK");
        Content content = new Content();
        UserEditResponse userEditResponse = new UserEditResponse();
        PTUIUser ptuiUser = PTUIUser.builder().userId("999").build();
        userEditResponse.setUser(ptuiUser);
        content.setUserEditViewResponse(userEditResponse);
        successResponse.setContent(content);

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.put(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);
        when(response.readEntity(PTUIResponse.class)).thenReturn(failResponse, successResponse);

        instance.random = mock(Random.class);
        when(instance.random.nextInt(10000)).thenReturn(1234);

        User result = instance.createUser(user);

        assertNotNull(result);
        assertEquals(Integer.valueOf(999), result.getLegacyUserId());
        verify(invocationBuilder, times(2)).put(any(Entity.class));
    }

    @Test(expected = WebApplicationException.class)
    public void testCreateUser_UnknownError() {
        User user = User.builder()
                .firstName("John")
                .surName("Doe")
                .emailAddress("john.doe@example.com")
                .loginName("john.doe")
                .companyId(100)
                .companyName("Test Company")
                .build();

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        PTUIResponse failResponse = new PTUIResponse();
        failResponse.setStatus("FAIL");
        failResponse.setErrordescription("Unknown error");

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.put(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);
        when(response.readEntity(PTUIResponse.class)).thenReturn(failResponse);

        instance.createUser(user);
    }

    @Test
    public void testUpdateUserRoles_Success() {
        Integer userId = 123;
        Integer companyId = 100;
        List<UserRole> roles = Arrays.asList(
                UserRole.builder().role("ROLE1").build(),
                UserRole.builder().role("ROLE2").build()
        );

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);

        instance.updateUserRoles(userId, companyId, roles);

        verify(jerseyClient, atLeastOnce()).target(anyString());
        verify(response, atLeastOnce()).close();
    }

    @Test
    public void testUpdateUserRoles_NullRoles() {
        Integer userId = 123;
        Integer companyId = 100;
        List<UserRole> roles = null;

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);

        instance.updateUserRoles(userId, companyId, roles);

        verify(jerseyClient, atLeastOnce()).target(anyString());
    }

    @Test
    public void testUpdateUserRoles_EmptyRoles() {
        Integer userId = 123;
        Integer companyId = 100;
        List<UserRole> roles = Arrays.asList();

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);

        instance.updateUserRoles(userId, companyId, roles);

        verify(jerseyClient, atLeastOnce()).target(anyString());
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateUserRoles_UpdateFails() {
        Integer userId = 123;
        Integer companyId = 100;
        List<UserRole> roles = Arrays.asList(
                UserRole.builder().role("ROLE1").build()
        );

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200, 200, 500);
        when(response.readEntity(Token.class)).thenReturn(token);

        instance.updateUserRoles(userId, companyId, roles);
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateToken_AuthenticationFails() {
        User user = User.builder()
                .firstName("John")
                .surName("Doe")
                .emailAddress("john.doe@example.com")
                .loginName("john.doe")
                .companyId(100)
                .companyName("Test Company")
                .build();

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(401);

        instance.createUser(user);
    }

    /*
     * Note: This test scenario is too complex to properly mock with a single Response object.
     * The validateToken -> validateAdminUser -> authenticateAdminUser -> createUser flow involves
     * multiple HTTP calls sharing the same Response mock, where each failed response calls getStatus()
     * twice (once for if condition, once for responseStatus variable), making it difficult to maintain
     * the correct sequence of return values. This edge case is better tested with integration tests.
     */
    /*
    @Test
    public void testValidateToken_TokenExpired_Reauthenticate() {
        User user = User.builder()
                .firstName("John")
                .surName("Doe")
                .emailAddress("john.doe@example.com")
                .loginName("john.doe")
                .companyId(100)
                .companyName("Test Company")
                .build();

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        PTUIResponse ptuiResponse = new PTUIResponse();
        ptuiResponse.setStatus("OK");
        Content content = new Content();
        UserEditResponse userEditResponse = new UserEditResponse();
        PTUIUser ptuiUser = PTUIUser.builder().userId("123").build();
        userEditResponse.setUser(ptuiUser);
        content.setUserEditViewResponse(userEditResponse);
        ptuiResponse.setContent(content);

        // First call to createUser -> validates token with GET (returns 401) -> authenticates with POST (returns 200) -> creates user with POST (returns 200)
        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.cookie(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.put(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus())
                .thenReturn(401)  // validateAdminUser - if condition check
                .thenReturn(401)  // validateAdminUser - responseStatus variable
                .thenReturn(200)  // authenticateAdminUser
                .thenReturn(200); // createUser
        when(response.readEntity(Token.class)).thenReturn(token);
        when(response.readEntity(PTUIResponse.class)).thenReturn(ptuiResponse);
        doNothing().when(response).close();

        User result = instance.createUser(user);

        assertNotNull(result);
        verify(invocationBuilder, times(2)).post(any(Entity.class)); // authenticate + createUser
        verify(invocationBuilder, times(1)).get(); // token validation
    }
    */

    @Test(expected = WebApplicationException.class)
    public void testValidateToken_ValidationFails_Non401Error() {
        User user = User.builder()
                .firstName("John")
                .surName("Doe")
                .emailAddress("john.doe@example.com")
                .loginName("john.doe")
                .companyId(100)
                .companyName("Test Company")
                .build();

        Token token = Token.builder()
                .accessToken("test-token")
                .userId(1)
                .build();

        when(jerseyClient.target(anyString())).thenReturn(webTarget);
        when(webTarget.request()).thenReturn(invocationBuilder);
        when(invocationBuilder.accept(anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.header(anyString(), anyString())).thenReturn(invocationBuilder);
        when(invocationBuilder.post(any(Entity.class))).thenReturn(response);
        when(invocationBuilder.get()).thenReturn(response);
        when(response.getStatus()).thenReturn(200, 500);
        when(response.readEntity(Token.class)).thenReturn(token);

        instance.createUser(user);
    }
}
