package com.inttra.mercury.users.persistence;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.users.model.OfacStatusType;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapperReadOnly;
import org.junit.After;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class UserDaoTest {

    private static UserDao persistenceLayer;

    private static User expectedUserResult;

    private static List<String> userRoles = new ArrayList<>();

    private static List<Integer> userIds;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(UserMapper.class, UserMapperReadOnly.class, EntitlementsMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() throws Exception {
        persistenceLayer = databaseRule.getInstance(UserDao.class);
        User user = User.builder().firstName("Joe").surName("Coder").networkParticipantId(1).loginName("joecoder@dev.org").companyId(1000)
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").build();

        expectedUserResult = persistenceLayer.addUser(user);
        userIds = Arrays.asList(expectedUserResult.getUserId());

        UserRole role1 = UserRole.builder().userId(expectedUserResult.getUserId()).inttraCompanyId(1000).role("NETWORK_USER").build();
        persistenceLayer.addUserRole(role1);
        userRoles.add(role1.getRole());

        UserRole role2 = UserRole.builder().userId(expectedUserResult.getUserId()).inttraCompanyId(1000).role("OCEANSCHEDULE_USER").build();
        persistenceLayer.addUserRole(role2);
        userRoles.add(role2.getRole());
    }

    @Test
    public void getUserById() throws Exception {
        User user = persistenceLayer.getUserById(userIds.get(0));
        assertEquals(expectedUserResult.getLoginName(), user.getLoginName());
    }

    @Test
    public void getUserbyLogin() throws Exception {
        User user = persistenceLayer.getUserbyLogin(expectedUserResult.getLoginName());
        assertEquals(expectedUserResult.getLoginName(), user.getLoginName());
    }

    @Test
    public void getUserRoles() throws Exception {
        List<UserRole> userRolesResult = persistenceLayer.getUserRoles(expectedUserResult.getUserId());
        assertEquals(userRoles.size(), userRolesResult.size());
        for (UserRole role : userRolesResult) {
            assertTrue(userRoles.contains(role.getRole()));
        }
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void getUserOfacStatus() {

    }

    @Test
    public void addUserOfacStatus() {
        persistenceLayer.addUserOfacStatus(UserOfacStatus.builder().userId(100000).login("a@b.com").firstName("Test").middleName("The").surName("OFAC").ofacStatus(OfacStatusType.USER_DENIED).lastModifiedBy("10101").build());
        Assert.assertEquals("Test", persistenceLayer.getUserOfacStatusForUserId(100000).get(0).getFirstName());
        Assert.assertTrue(persistenceLayer.getUserOfacStatus().size() > 0);
    }

    @Test
    public void updateUserOfacStatus() {
        persistenceLayer.addUserOfacStatus(UserOfacStatus.builder().userId(100001).login("a@b.com").firstName("Test").middleName("The").surName("OFAC").ofacStatus(OfacStatusType.USER_DENIED).lastModifiedBy("10101").build());
        UserOfacStatus userOfacStatus = persistenceLayer.getUserOfacStatusForUserId(100001).get(0);
        UserOfacStatus ofacStatus = persistenceLayer.getUserOfacStatusById(userOfacStatus.getId());
        ofacStatus.setOfacStatus(OfacStatusType.USER_APPROVED);
        persistenceLayer.updateUserOfacStatus(ofacStatus);
        Assert.assertEquals(OfacStatusType.USER_APPROVED, persistenceLayer.getUserOfacStatusForUserId(100001).get(0).getOfacStatus());
    }

    @Test
    public void validateRelatedCompany() {
        Assert.assertTrue(persistenceLayer.validateRelatedCompany(190, 190));
        Assert.assertTrue(persistenceLayer.validateRelatedCompany(190, 191));
        Assert.assertTrue(persistenceLayer.validateRelatedCompany(191, 192));
        Assert.assertTrue(persistenceLayer.validateRelatedCompany(191, 190));
        Assert.assertTrue(persistenceLayer.validateRelatedCompany(191, 191));
        Assert.assertFalse(persistenceLayer.validateRelatedCompany(191, 119));
        Assert.assertFalse(persistenceLayer.validateRelatedCompany(190, 119));
        Assert.assertFalse(persistenceLayer.validateRelatedCompany(119, 190));
        Assert.assertFalse(persistenceLayer.validateRelatedCompany(119, 191));
    }


    @Test
    public void testGetAllRoles() {
        List<String> adminRoles = Arrays.asList("NETWORK_ADMIN", "SSO_ADMIN");

        List<UserRole> userRolesWhenDisplayOnlyTrue = persistenceLayer.getAllRoles(true);
        Assert.assertNotNull(userRolesWhenDisplayOnlyTrue);
        Assert.assertFalse(userRolesWhenDisplayOnlyTrue.stream().anyMatch(role -> adminRoles.contains(role.getRole())));

        List<UserRole> userRolesWhenDisplayOnlyFalse = persistenceLayer.getAllRoles(false);
        Assert.assertNotNull(userRolesWhenDisplayOnlyFalse);
        Assert.assertTrue(adminRoles.stream().allMatch(adminRole -> userRolesWhenDisplayOnlyFalse.stream().anyMatch(role -> role.getRole().equalsIgnoreCase(adminRole))));
    }
}
