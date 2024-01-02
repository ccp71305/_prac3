package com.inttra.mercury.ums.services.client;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.ums.model.user.UserCompany;
import com.inttra.mercury.ums.model.user.UserRole;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import jakarta.ws.rs.core.GenericType;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserClientTest {

    private ServiceDefinition serviceDefinition;
    private String serviceName = "users";
    private String serviceEndpoint  = "http://localhost/auth/users";
    private UserClient userClient;
    private ServiceClient serviceClient;
    private Integer TEST_INTTRACOMPANY_ID = 800000;
    private String TEST_LOGIN_NAME = "test@test.com";
    private final String token = UUID.randomUUID().toString();

    @Before
    public void setUp() throws Exception {
        serviceClient = mock(ServiceClient.class);
        serviceDefinition = new ServiceDefinition(serviceName, serviceEndpoint);
        userClient = new UserClient(serviceDefinition, serviceClient);
    }

    @Test
    public void getAllUsers() {
        List<User> userList = Collections.singletonList(User.builder().companyId(TEST_INTTRACOMPANY_ID).build());
        when(serviceClient.get(Mockito.eq(token), any(), any(), any(GenericType.class))).thenReturn(Optional.ofNullable(userList));
        List<User> resultList = userClient.getAllUsersForCompanyId(token, TEST_INTTRACOMPANY_ID);
        Assert.assertNotNull(resultList);
        Assert.assertEquals(1, resultList.size());
        Assert.assertEquals(TEST_INTTRACOMPANY_ID, resultList.get(0).getCompanyId());
    }

    @Test
    public void getInttraUser() {
        List<User> requestUserList = Collections.singletonList(User.builder().loginName(TEST_LOGIN_NAME).idpProvider("E2OPEN").build());
        when(serviceClient.get(Mockito.eq(token), any(), any(), any(GenericType.class))).thenReturn(Optional.ofNullable(requestUserList));
        User user = userClient.getInttraUser(token, TEST_LOGIN_NAME);
        Assert.assertNotNull(user);
        Assert.assertEquals(TEST_LOGIN_NAME, user.getLoginName());
    }

    @Test
    public void getInttraUserNonSSO() {
        List<User> requestUserList = Collections.singletonList(User.builder().loginName(TEST_LOGIN_NAME).idpProvider("INTTRA").build());
        when(serviceClient.get(Mockito.eq(token), any(), any(), any(GenericType.class))).thenReturn(Optional.ofNullable(requestUserList));
        User user = userClient.getInttraUser(token, TEST_LOGIN_NAME);
        Assert.assertNull(user);
    }

    @Test
    public void getLinkedCompaniesForUser() {
        List<UserCompany> companies = Collections.singletonList(UserCompany.builder().inttraCompanyId(TEST_INTTRACOMPANY_ID.toString()).build());
        when(serviceClient.get(Mockito.eq(token), any(), any(), any(GenericType.class))).thenReturn(Optional.ofNullable(companies));
        List<UserCompany> resultCompanies = userClient.getLinkedCompaniesForUser(token, User.builder().companyId(TEST_INTTRACOMPANY_ID).build());
        Assert.assertNotNull(resultCompanies);
        Assert.assertEquals(1, resultCompanies.size());
        Assert.assertEquals(TEST_INTTRACOMPANY_ID.toString(), resultCompanies.get(0).getInttraCompanyId());
    }

    @Test
    public void getUserRolesForCompany() {
        List<UserRole> userRoleList = Collections.singletonList(UserRole.builder().role("TEST_ROLE").build());
        when(serviceClient.get(Mockito.eq(token), any(), any(), any(GenericType.class))).thenReturn(Optional.ofNullable(userRoleList));
        List<UserRole> resultUserRoleList = userClient.getUserRolesForCompany(token, TEST_INTTRACOMPANY_ID.toString());
        Assert.assertNotNull(resultUserRoleList);
        Assert.assertEquals(1, resultUserRoleList.size());
        Assert.assertEquals("TEST_ROLE", resultUserRoleList.get(0).getRole());
    }
}
