package com.inttra.mercury.users.providers.ptui.services;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.PTUIConfig;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;


import java.util.Arrays;
import java.util.HashSet;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PTUIUserMgmtServiceTest {

    private PTUIUserMgmtService instance;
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
        instance = new PTUIUserMgmtService(applicationConfiguration, jerseyClient);
    }

    @Test
    public void createUserRolesTest() {

    }
}
