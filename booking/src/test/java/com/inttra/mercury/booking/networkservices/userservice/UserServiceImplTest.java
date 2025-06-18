package com.inttra.mercury.booking.networkservices.userservice;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    private UserServiceImpl userService;
    private NetworkServiceClient client;
    private ServiceDefinition serviceDefinition;
    private ServiceDefinition userServiceDefinition;

    @BeforeEach
    void setUp() {
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        userServiceDefinition = mock(ServiceDefinition.class);

        when(serviceDefinition.getUri()).thenReturn("http://service-definition");
        when(userServiceDefinition.getUri()).thenReturn("http://user-service");

        userService = new UserServiceImpl(serviceDefinition, userServiceDefinition, client);
    }

    @Test
    void getUserCompanyId_returnsCompanyId() {
        when(client.get(eq("http://service-definition/usercompany"), any(), eq(String.class)))
                .thenReturn(Optional.of("1000"));

        String result = userService.getUserCompanyId("test@inttra.com");

        assertEquals("1000", result);
    }

    @Test
    void getUserCompanyId_returnsEmptyStringWhenNotFound() {
        when(client.get(eq("http://service-definition/usercompany"), any(), eq(String.class)))
                .thenReturn(Optional.empty());

        String result = userService.getUserCompanyId("invalid@inttra.com");

        assertEquals("", result);
    }

    @Test
    void getUserCompanyId_handlesNotFoundException() {
        when(client.get(eq("http://service-definition/usercompany"), any(), eq(String.class)))
                .thenThrow(new NotFoundException());

        String result = userService.getUserCompanyId("notfound@inttra.com");

        assertEquals("", result);
    }

    @Test
    void getUserById_returnsUser() {
        User mockUser = new User();
        when(client.get(eq("http://user-service/123"), isNull(), eq(User.class)))
                .thenReturn(Optional.of(mockUser));

        User result = userService.getUserById("123");

        assertNotNull(result);
        assertEquals(mockUser, result);
    }

    @Test
    void getUserById_returnsNullWhenNotFound() {
        when(client.get(eq("http://user-service/123"), isNull(), eq(User.class)))
                .thenReturn(Optional.empty());

        User result = userService.getUserById("123");

        assertNull(result);
    }
}