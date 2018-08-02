package com.inttra.mercury.users.providers.ptui.services;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.PTUIConfig;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.utils.email.EmailSender;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.SecurityContext;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PTUIUserMgmtServiceTest {

    private static PTUIUserMgmtService instance;

    @BeforeClass
    public static void setUp() throws Exception {
        AuthServiceConfig applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "uri", "7", "uri", "7", "", "", ""));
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

        Client client = ClientBuilder.newClient();
       //userResource = new PTUIUserMgmtService(applicationConfiguration, client);
    }

    @Test
    public void  PTUIUserMgmtTest() {

        //TODO: Need to mock and test.
/*        User user = User.builder().loginName("test20002").companyId(1000).companyName("INTTRA")
                .firstName("Test").middleName("User").surName("Creation")
                .emailAddress("test@user.com").primaryPhone("1234567890")
                .legacyRoles(new HashSet<>(Arrays.asList("3009", "3030", "800149", "3024"))).build();

        User user1 = userResource.createUser(user);
        List<UserRole> userRoleList = userResource.getUserRoles(800676);

        System.out.println(userRoleList);
  //      userResource.updateUserRoles(802287, 1000, userRoleList);*/
    }
}