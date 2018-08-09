package com.inttra.mercury.menus.resources;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.OktaConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import io.dropwizard.auth.Auth;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class MenuResourceTest {

    private static MenuResource menuResource;
    private static SecurityContext securityContext;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(UserMapper.class, EntitlementsMapper.class, TokenMapper.class, LegalAgreementMapper.class, PTUIUserMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() throws Exception {
        OktaConfig oktaConfig = new OktaConfig("https://dev-931225-admin.oktapreview.com", "00KLFCs2_d1ru4n8c6oIpj2ZVM8ka9dOY-gN24-IGG", "/api/v1/users/loginName/lifecycle/reset_password?sendEmail=true", "/api/v1/authn/recovery/unlock", "/api/v1/users/loginName/credentials/change_password", "/api/v1/users/loginName", "/api/v1/users/loginName/lifecycle/suspend", "/api/v1/users/loginName/lifecycle/unsuspend", "/api/v1/users/loginName/lifecycle/activate?sendEmail=false");

        OktaUserService oktaUserService = mock(OktaUserService.class);
        when(oktaUserService.getUser("joecoder@dev.org")).thenReturn(User.builder().loginName("joecoder@dev.org").lastLogin(new Date()).userStatus("ACTIVE").build());
        when(oktaUserService.getUser("devtest@inttra.com")).thenReturn(User.builder().loginName("devtest@inttra.com").lastLogin(new Date()).userStatus("ACTIVE").build());

        AuthServiceConfig applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "uri", "7", "uri", "7", "", "", ""));
        when(applicationConfiguration.getOktaConfig()).thenReturn(oktaConfig);
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        EnvironmentConfig environmentConfig = EnvironmentConfig.builder().shipmentPortalURL("https://ship.inttra.com").bookingPortalURL("https://booking.inttra.com").cfastPortalURL("https://cfast.inttra.com").myAccountPortalURL("https://myaccount.inttra.com").myAdminPortalURL("https://myadmin.inttra.com").osPortalURL("https://os.inttra.com").build();
        when(applicationConfiguration.getEnvironmentConfig()).thenReturn(environmentConfig);

        PTUIUserMgmtService ptuiUserMgmtService = mock(PTUIUserMgmtService.class);

        when(ptuiUserMgmtService.getUserRoles(new Integer(100000), new Integer(100000), new Integer(1000))).thenReturn(Arrays.asList(UserRole.builder().role("800150").build(), UserRole.builder().role("3009").build()));

        UserDao userDao = databaseRule.getInstance(UserDao.class);
        UserService userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class),
                mock(PTUIUserService.class), ptuiUserMgmtService , mock(TokenService.class),
                mock(AccuityValidationService.class), mock(EmailSender.class), mock(EmailValidator.class),
                mock(PasswordValidationService.class), new CryptoLib());

        menuResource = new MenuResource(applicationConfiguration, databaseRule.getInstance(TemplateEngine.class), userService);

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100000).legacyUserId(100000).companyId(1000).companyName("Inttra").firstName("Test").surName("User").entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking"))).roles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER", "BOOKING_RAC"))).build());
    }

    @Test
    public void getMenuItems() {
        System.out.println(menuResource.getMenuItems(securityContext));
    }

    @Test
    public void getHeaderItems() {
        System.out.println(menuResource.getHeaderItems(securityContext));
    }
}