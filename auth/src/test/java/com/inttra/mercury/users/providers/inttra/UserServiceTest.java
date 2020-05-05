package com.inttra.mercury.users.providers.inttra;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.model.GLVParticipantModule;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.ValidateEmailAddressResponse;
import com.inttra.mercury.users.persistence.InttraUserDao;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.xlog.service.XlogService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class UserServiceTest {


    private UserService userService;
    private EmailValidator emailValidator;
    private UserDao userDao;
    private ApplicationConfiguration applicationConfiguration;
    private PTUIUserService ptuiUserService;
    private PTUIUserMgmtService ptuiUserMgmtService;
    private EntitlementsService entitlementsService;

    private final String emailAddress1 = "testOne@email.com";
    private final String emailAddress2 = "testTwo@email.com";
    private final String emailAddress3 = "testThree@email.com";
    private final int migratedCompany = 834286;
    private final int nonMigratedCompany = 834288;


    @Before
    public void setUp() throws Exception {

        emailValidator = mock(EmailValidator.class);
        userDao = mock(UserDao.class);
        applicationConfiguration = mock(ApplicationConfiguration.class);
        ptuiUserService = mock(PTUIUserService.class);
        ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
        entitlementsService = mock(EntitlementsService.class);
        when(emailValidator.validate(emailAddress1)).thenReturn(true);
        when(emailValidator.validate(emailAddress2)).thenReturn(false);
        when(emailValidator.validate(emailAddress3)).thenReturn(true);
        when(userDao.validateLoginName(emailAddress1)).thenReturn(new User());
        when(userDao.getUserById(1000)).thenReturn(User.builder().userId(1000).build());
        when(userDao.getUserCompanies(1000)).thenReturn(Collections.singletonList(UserCompany.builder()
                .inttraCompanyId(80000).networkParticipantId(123).preferred(true).build()));
        when(userDao.validateLoginName(emailAddress3)).thenReturn(null);
        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("testOne@inttra.com").build());
        when(userDao.getGLVParticipant(anyInt())).thenReturn(GLVParticipantModule.builder().active(true).build());
        when(userDao.getEntityIdForLoginName(anyString())).thenReturn("TEST.IDP.COM");

        userService = new UserService(applicationConfiguration, userDao,
                entitlementsService, ptuiUserService, ptuiUserMgmtService,
                mock(TokenService.class), mock(AccuityValidationService.class), mock(EmailSender.class),
                emailValidator, mock(PasswordValidationService.class), new CryptoLib(), mock(XlogService.class), mock(InttraUserDao.class));
    }
    
    @Test
    public void getRolesForMigratedUser_MigratedBookingRoles() {
        List<String> migratedModules = Collections.singletonList(UserService.BOOKING_MODULE);

        when(userDao.getMigratedModulesForCompany(migratedCompany)).thenReturn(migratedModules);
        
        
        when(userDao.getUserCompanyFunctions(migratedCompany)).thenReturn(Collections.emptyList());
        Set<String> roles = userService.getRolesForMigratedUser(migratedCompany, false);
        
        Assert.assertTrue(roles.contains(UserService.BOOKING_RAC_ROLE));
        
        when(userDao.getMigratedModulesForCompany(nonMigratedCompany)).thenReturn(Collections.emptyList());

        when(userDao.getUserCompanyFunctions(migratedCompany)).thenReturn(Collections.singletonList(UserService.CARRIER_VO_FUNCTION));
        roles = userService.getRolesForMigratedUser(migratedCompany, false);

        Assert.assertTrue(roles.contains(UserService.BOOKING_CPD_ROLE));

        when(userDao.getUserCompanyFunctions(migratedCompany)).thenReturn(Collections.singletonList(UserService.CARRIER_NVO_FUNCTION));
        roles = userService.getRolesForMigratedUser(migratedCompany, false);

        Assert.assertTrue(roles.contains(UserService.BOOKING_CPD_ROLE));
    }

    @Test
    public void validateEmailAddressForRegistration_UserExist() {
        ValidateEmailAddressResponse response = userService.validateEmailAddressForRegistration(emailAddress1);
        Assert.assertNotNull(response);
        Assert.assertTrue(!response.isValid());
    }

    @Test(expected = WebApplicationException.class)
    public void validateEmailAddressForRegistration_InvalidEmail() {
        ValidateEmailAddressResponse response = userService.validateEmailAddressForRegistration(emailAddress2);
    }

    @Test
    public void validateEmailAddressForRegistration() {
        ValidateEmailAddressResponse response = userService.validateEmailAddressForRegistration(emailAddress3);
        Assert.assertNotNull(response);
        Assert.assertTrue(response.isValid());
    }

    @Test
    public void isGLVEnabled() {
        Assert.assertEquals(true, userService.isGLVEnabled(User.builder().companyId(1000).build()));
    }

    @Test
    public void getEntityIdForLoginName() {
        Assert.assertEquals("TEST.IDP.COM", userService.getEntityIdForLoginName("TestLoginName"));
    }

    @Test(expected = WebApplicationException.class)
    public void validateEmptyLoginName() {
        userService.validateUserBeforeAdd(User.builder().loginName(" ").build());
    }

    @Test
    public void getUserById() {
        int userId = 1000;
        User user = userService.getUserById(userId);
        Assert.assertNotNull(user);
        verify(ptuiUserService).getUserDetailsByUserId(userId);
        verify(userDao).getUserById(userId);
        verify(userDao).getUserCompanies(userId);
        verify(entitlementsService).getEntitlements(123);
        verify(userDao).getUserRoles(userId);
        verifyNoMoreInteractions(userDao, ptuiUserService, entitlementsService);
    }
}
