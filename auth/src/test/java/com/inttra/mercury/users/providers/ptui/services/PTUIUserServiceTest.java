package com.inttra.mercury.users.providers.ptui.services;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapperReadOnly;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapperReadOnly;
import jakarta.ws.rs.WebApplicationException;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class PTUIUserServiceTest {

    private static PTUIUserService instance;
    private static User user;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
        Arrays.asList(UserMapper.class, UserMapperReadOnly.class, PTUIUserMapper.class, PTUIUserMapperReadOnly.class, EntitlementsMapper.class),
        Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() throws Exception {
        instance = databaseRule.getInstance(PTUIUserService.class);
        user = User.builder().userId(1).legacyUserId(199999).firstName("Joe").middleName("Avg").surName("Coder").companyId(1000).loginName("joecoder@dev.org")
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE").build();
    }

    @Test
    public void getUserDetailsByLogin() {
        PTUIUserDetails ptuiUserDetails = instance.getUserDetailsByLogin("CU200000");
        Assert.assertTrue(ptuiUserDetails != null);
        Assert.assertTrue(ptuiUserDetails.getLoginName().equals("CU200000"));
        Assert.assertEquals(ptuiUserDetails.getNetworkParticipantId(), new Integer(119));
    }

    @Test
    public void validateUserLogin() {
        User ptuiUserDetails = instance.validateLogin("CU200000", "password");
        Assert.assertTrue(ptuiUserDetails != null);
        Assert.assertTrue(ptuiUserDetails.getLoginName().equals("CU200000"));

        try {
            instance.validateLogin("CU200000", "Password");
            Assert.assertTrue(false);
        } catch (WebApplicationException wae) {
            Assert.assertTrue(true);
        }
    }

    @Test
    public void createUser() {
        user.setLegacyUserId(200000);
        PTUIUserDetails ptuiUserDetails = instance.createUser(user);
        Assert.assertEquals(user.getFirstName(), ptuiUserDetails.getFirstName());
        Assert.assertEquals(user.getMiddleName(), ptuiUserDetails.getMiddleName());
        Assert.assertEquals(user.getSurName(), ptuiUserDetails.getSurname());
        Assert.assertEquals(user.getPrimaryPhone(), ptuiUserDetails.getPrimaryPhone());
    }

    @Test
    public void updateUser() {
        user.setLegacyUserId(200001);
        PTUIUserDetails ptuiUserDetails = instance.createUser(user);
        user.setFirstName("Moe");
        user.setLegacyUserId(ptuiUserDetails.getUserId());
        User updatedPtuiUserDetails = instance.updateUser(user);
        Assert.assertEquals(user.getFirstName(), updatedPtuiUserDetails.getFirstName());
    }

    @Test
    public void createUserWithRoles() {
        user.setLegacyUserId(200002);
        user.setLegacyRoles(Collections.singleton("3000"));
        PTUIUserDetails ptuiUserDetails = instance.createUser(user);
        Assert.assertNotNull(ptuiUserDetails);
        List<UserRole> roles = instance.getUserRoles(200002);
        Assert.assertNotNull(roles);
        Assert.assertEquals(1, roles.size());
        Assert.assertEquals("3000", roles.get(0).getRole());
    }
}
