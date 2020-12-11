package com.inttra.mercury.ums.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.misc.ResourceHelper;
import com.inttra.mercury.ums.model.user.Users;
import com.inttra.mercury.ums.services.client.UserClient;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class UserServiceTest {

    String testUserLogin = "test@test.com";
    String userResourcePath = "users/users.json";
    int testInttraCompanyId = 1000;

    private UserClient userClient = mock(UserClient.class);
    private WorkflowService workflowService = new WorkflowService();
    private OptionsService optionsService = mock(OptionsService.class);
    private UserService userService;
    private NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);

    @Before
    public void setUp() throws Exception {
        when(userClient.getInttraUser(Mockito.anyString(), Mockito.eq(testUserLogin))).thenReturn(User.builder().loginName(testUserLogin).userId(1000).companyId(1000).build());
        List<User> managedTestUsers = ResourceHelper.getResourceAsObject(userResourcePath, new TypeReference<List<User>>(){});
        when(userClient.getAllUsersForCompanyId(Mockito.anyString(), Mockito.eq(testInttraCompanyId))).thenReturn(managedTestUsers);
        when(networkParticipantService.getAllActiveGLVParticipants()).thenReturn(Arrays.asList(GLVParticipantModule.builder().inttraCompanyId( String.valueOf(testInttraCompanyId)).build()));
        userService = new UserService(userClient, workflowService, optionsService, networkParticipantService);
    }

    @Test
    public void getAllManagedUsers() {
        String token = UUID.randomUUID().toString();
        Users users = userService.getAllManagedUsers(token, testUserLogin, null);
        Assert.assertNotNull(users);
        Assert.assertEquals(2, users.getUsers().size());
        Assert.assertTrue(users.getUsers().contains("2@2.co"));
    }

    @Test
    public void deleteSelections() {
        String token = UUID.randomUUID().toString();
        userService.deleteSelections(token, null, null, testUserLogin, false, null);
        verify(userClient, times(1)).getInttraUser(token, testUserLogin);
        verify(userClient, times(1)).removeUser(token, 1000);
        verifyNoMoreInteractions(userClient);
    }
}
