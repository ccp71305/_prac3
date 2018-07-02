package com.inttra.mercury.users.providers.ptui.services;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.utils.MD5Util;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.Arrays;
import java.util.Collections;

public class PTUIUserServiceTest {

    private static PTUIUserService instance;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
        Arrays.asList(UserMapper.class, PTUIUserMapper.class),
        Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() throws Exception {
        instance = databaseRule.getInstance(PTUIUserService.class);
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
        PTUIUserDetails ptuiUserDetails = instance.validateUserLogin("CU200000", "password");
        Assert.assertTrue(ptuiUserDetails != null);
        Assert.assertTrue(ptuiUserDetails.getLoginName().equals("CU200000"));

        try {
            instance.validateUserLogin("CU200000", "Password");
            Assert.assertTrue(false);
        } catch (WebApplicationException wae) {
            Assert.assertTrue(true);
        }
    }
}