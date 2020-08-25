package com.inttra.mercury.users.providers.ptui.services;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.PTUIConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.providers.ptui.persistence.PTUIUserDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class PTUIUserMgmtServiceTest {

    private PTUIUserMgmtService instance;
    private PTUIUserDao ptuiUserDao;
    private Client jerseyClient;

    @Before
    public void setUp() throws Exception {
        AuthServiceConfig applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getPtuiConfig()).thenReturn(PTUIConfig.builder().createUserURL("https://www.alpha.inttra.com/portal/delphi/user/create")
                .updateUserURL("https://www.alpha.inttra.com/portal/delphi/userRoles/{userId}")
                .getRolesURL("https://www.alpha.inttra.com/portal/delphi/userRoles/{userId}")
                .updateRolesURL("https://www.alpha.inttra.com/portal/delphi/userRoles/{userId}")
                .adminUserId("qaadmin")
                .adminPassword("password")
                .networkAuthURL("http://develop.inttra.com/auth").build());

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(1000).companyName("Inttra").firstName("Test").surName("User").entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking"))).build());

        jerseyClient = mock(Client.class);
        ptuiUserDao = mock(PTUIUserDao.class);
        instance = new PTUIUserMgmtService(applicationConfiguration, jerseyClient, ptuiUserDao);
    }

    @Test
    public void getLegacyRoles() {

        when(ptuiUserDao.getLegacyUserRoleForId(1000)).thenReturn(Collections.singletonList(UserRole.builder().userId(1000).role("30001").build()));
        List<UserRole> userRoleList = instance.getUserRoles(1000);

        Assert.assertNotNull(userRoleList);
        Assert.assertEquals(1, userRoleList.size());
        Assert.assertEquals(1000, userRoleList.get(0).getUserId());
        verify(ptuiUserDao, times(1)).getLegacyUserRoleForId(1000);
    }


    @Test
    public void updateUserRolesTest() {
        List<UserRole> rolesToUpdate = Arrays.asList(UserRole.builder().userId(1000).role("30001").inttraCompanyId(10001).build(),
                UserRole.builder().userId(1000).role("30002").inttraCompanyId(10001).build());

        Token token = Token.builder().grantType("Password").tokenExpiryType("FixedTimeout").accessToken(UUID.randomUUID().toString()).userId(100001).build();
        Response response = mock(Response.class);

        WebTarget mockWebTarget = mock(WebTarget.class);
        Invocation.Builder builder = mock(Invocation.Builder.class);
        when(jerseyClient.target(anyString())).thenReturn(mockWebTarget);
        when(mockWebTarget.request()).thenReturn(builder);
        when(builder.accept(anyString())).thenReturn(builder);
        when(builder.header(anyString(), any())).thenReturn(builder);
        when(builder.post(any(Entity.class))).thenReturn(response);
        when(builder.get()).thenReturn(response);
        when(builder.cookie(anyString(), anyString())).thenReturn(builder);
        when(response.getStatus()).thenReturn(200);
        when(response.readEntity(Token.class)).thenReturn(token);


        instance.updateUserRoles(1000, 1001, rolesToUpdate);

        verify(jerseyClient, times(1)).target("http://develop.inttra.com/auth/validate");
        verify(jerseyClient, times(1)).target("http://develop.inttra.com/auth");
        verify(jerseyClient, times(1)).target("https://www.alpha.inttra.com/portal/delphi/userRoles/{userId}");

        verify(ptuiUserDao, times(1)).updateLegacyUserRoles(rolesToUpdate, 1000);
        verifyNoMoreInteractions(jerseyClient, ptuiUserDao);
    }

    @Test
    public void createUserRolesTest() {

    }
}
