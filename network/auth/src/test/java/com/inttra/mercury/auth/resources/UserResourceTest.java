package com.inttra.mercury.auth.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserRole;
import com.inttra.mercury.auth.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class UserResourceTest {

    private static UserResource instance;

    private static User expectedUserResult;

    private static List<String> userRoles = new ArrayList<>();

    private static List<Integer> userIds;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(UserMapper.class),
            Collections.emptyList(),
            ServiceName.AUTH, ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void setUp() throws Exception {
        instance = databaseRule.getInstance(UserResource.class);
        User user = User.builder().firstName("Joe").surName("Coder").networkParticipantId(1).loginName("joecoder@dev.org")
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").build();

        expectedUserResult = instance.addUser(user);
        userIds = Arrays.asList(expectedUserResult.getUserId());

        UserRole role1 = UserRole.builder().userId(expectedUserResult.getUserId()).role("NETWORK_USER").build();
        userRoles.add(role1.getRole());

        UserRole role2 = UserRole.builder().userId(expectedUserResult.getUserId()).role("OCEANSCHEDULE_USER").build();
        userRoles.add(role2.getRole());

        instance.addUserRole(expectedUserResult.getUserId(), Arrays.asList(role1,role2));

    }
    @Test
    public void getUser() throws Exception {
        User user = instance.getUser(expectedUserResult.getUserId());
        assertEquals(expectedUserResult.getLoginName(), user.getLoginName());
    }

    @Test
    public void getUserRoles() throws Exception {
        List<UserRole> userRolesResult = instance.getUserRoles(expectedUserResult.getUserId());
        assertEquals(userRoles.size(), userRolesResult.size());
        for (UserRole role : userRolesResult) {
            assertTrue(userRoles.contains(role.getRole()));
        }
    }

    @AfterClass
    public static void after() throws Exception {
        instance.deleteUserRoles(expectedUserResult.getUserId());
    }

}