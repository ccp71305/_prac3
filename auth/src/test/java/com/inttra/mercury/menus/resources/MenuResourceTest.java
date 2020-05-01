package com.inttra.mercury.menus.resources;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.config.SamlConfig;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.menus.model.Menu;
import com.inttra.mercury.menus.service.I18nService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.InttraUserDao;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapperReadOnly;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapperReadOnly;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import com.inttra.mercury.xlog.service.XlogService;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class MenuResourceTest {

    private static MenuResource menuResource;
    private static SecurityContext securityContext;
    private static PTUIUserMgmtService ptuiUserMgmtService;
    private static AuthServiceConfig applicationConfiguration;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(UserMapper.class, UserMapperReadOnly.class, EntitlementsMapper.class,
                    LegalAgreementMapper.class, PTUIUserMapper.class,
                    PTUIUserMapperReadOnly.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() throws Exception {
        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "7", "uri", "7", "", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getSamlConfig()).thenReturn(SamlConfig.builder().build());

        EnvironmentConfig environmentConfig = EnvironmentConfig.builder().shipmentPortalURL("https://ship.inttra.com").bookingPortalURL("https://booking.inttra.com").cfastPortalURL("https://cfast.inttra.com").myAccountPortalURL("https://myaccount.inttra.com").myAdminPortalURL("https://myadmin.inttra.com").osPortalURL("https://os.inttra.com").authApiURL("https://api.inttra.com").build();
        when(applicationConfiguration.getEnvironmentConfig()).thenReturn(environmentConfig);

        ptuiUserMgmtService = mock(PTUIUserMgmtService.class);

        when(ptuiUserMgmtService.getUserRoles(new Integer(100000), new Integer(100000), new Integer(1000))).thenReturn(Arrays.asList(UserRole.builder().role("800150").build(), UserRole.builder().role("3009").build()));

        UserDao userDao = databaseRule.getInstance(UserDao.class);
        UserService userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class),
                mock(PTUIUserService.class), ptuiUserMgmtService , mock(TokenService.class),
                mock(AccuityValidationService.class), mock(EmailSender.class), mock(EmailValidator.class),
                mock(PasswordValidationService.class), new CryptoLib(), mock(XlogService.class), mock(InttraUserDao.class));

        menuResource = new MenuResource(applicationConfiguration, databaseRule.getInstance(TemplateEngine.class), userService, new I18nService());

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100000).legacyUserId(100000)
                .companyId(1000).companyName("Inttra").firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER", "BOOKING_RAC")))
                .legacyRoles(new HashSet<>(Arrays.asList("800150","3009")))
                .build());
    }

    @Test
    public void getMenuItems() {
        Assert.assertEquals(4, menuResource.getMenuItems(securityContext, "1", "en").size());
        Assert.assertEquals(4, menuResource.getMenuItems(securityContext, "1", "en").size());
    }

    @Test
    public void getMenuItemsWithPTUIServiceFailure() {
        when(ptuiUserMgmtService.getUserRoles(new Integer(100000), new Integer(100000), new Integer(1000))).thenReturn(Collections.EMPTY_LIST);
        List<Menu> menuList = menuResource.getMenuItems(securityContext, "1", "en");
        Assert.assertEquals(4, menuList.size());
    }



    @Test
    public void getHeaderItems() {
        Assert.assertEquals(3, menuResource.getHeaderItems(securityContext, "1", "en").size());
        Assert.assertEquals(3, menuResource.getHeaderItems(securityContext, "1", "en").size());
    }
}
