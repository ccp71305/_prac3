package com.inttra.mercury.ums.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.user.UserProvisioningRequest;
import com.inttra.mercury.ums.model.user.UserSelections;
import com.inttra.mercury.ums.model.user.Users;
import com.inttra.mercury.ums.services.client.UserClient;
import com.inttra.mercury.user.persistence.mercury.model.OfacStatusType;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import jakarta.ws.rs.NotFoundException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class UserMgmtServiceTest {

    String testUserLogin = "test@test.com";
    String userResourcePath = "users/users.json";
    int testInttraCompanyId = 1000;

    private UserClient userClient = mock(UserClient.class);
    private WorkflowService workflowService = new WorkflowService();
    private OptionsService optionsService = mock(OptionsService.class);
    private UserMgmtService userMgmtService;
    private NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    private UserService mercuryUserService = mock(UserService.class);
    private List<User> managedTestUsers;

    @Before
    public void setUp() throws Exception {
        when(userClient.getInttraUser(Mockito.anyString(), Mockito.eq(testUserLogin))).thenReturn(User.builder().loginName(testUserLogin).userId(1000).companyId(1000).build());
        managedTestUsers = ResourceHelper.getJsonResource(userResourcePath, new TypeReference<List<User>>(){});
        when(userClient.getAllUsersForCompanyId(Mockito.anyString(), Mockito.eq(testInttraCompanyId))).thenReturn(managedTestUsers);
        when(networkParticipantService.getAllActiveGLVParticipants()).thenReturn(Arrays.asList(GLVParticipantModule.builder().inttraCompanyId( String.valueOf(testInttraCompanyId)).build()));
        userMgmtService = new UserMgmtService(userClient, workflowService, optionsService, networkParticipantService, mercuryUserService);
    }

    @Test
    public void getAllManagedUsers() {
        String token = UUID.randomUUID().toString();
        Users users = userMgmtService.getAllManagedUsers(token, testUserLogin, null);
        Assert.assertNotNull(users);
        Assert.assertEquals(2, users.getUsers().size());
        Assert.assertTrue(users.getUsers().contains("2@2.co"));
    }

    @Test
    public void deleteSelections() {
        String token = UUID.randomUUID().toString();
        userMgmtService.deleteSelections(token, null, null, testUserLogin, false, null);
        verify(userClient, times(1)).getInttraUser(token, testUserLogin);
        verify(userClient, times(1)).removeUser(token, 1000);
        verifyNoMoreInteractions(userClient);
    }

    @Test(expected = Exception.class)
    public void addUserEx1() {
        UserProvisioningRequest userProvisioningRequest = ResourceHelper.getJsonResource("samples/userprovisioningrequest.json", UserProvisioningRequest.class);
        InttraPrincipal inttraPrincipal = mock(InttraPrincipal.class);
        String token = UUID.randomUUID().toString();

        User userWithOfacCheckError = User.builder().userId(100).userOfacStatus(OfacStatusType.OFAC_CHECK_ERROR.name()).build();
        when(mercuryUserService.createSSOUser(eq(inttraPrincipal),any(User.class), eq(token))).thenReturn(userWithOfacCheckError);
        userMgmtService.addUser(inttraPrincipal, token, testUserLogin, null, false, "ofacFailedUser001", userProvisioningRequest);
        verify(mercuryUserService, times(1)).createSSOUser(eq(inttraPrincipal),any(User.class), eq(token));
        verify(mercuryUserService, times(1)).removeUser(eq(100));
        verifyNoMoreInteractions(mercuryUserService);
    }

    @Test
    public void addUserWithOfacFailed() {
        UserProvisioningRequest userProvisioningRequest = ResourceHelper.getJsonResource("samples/userprovisioningrequest.json", UserProvisioningRequest.class);
        InttraPrincipal inttraPrincipal = mock(InttraPrincipal.class);
        String token = UUID.randomUUID().toString();

        User userWithOfacfailed = User.builder().userOfacStatus(OfacStatusType.USER_REJECTED.name()).build();
        when(mercuryUserService.createSSOUser(eq(inttraPrincipal),any(User.class), eq(token))).thenReturn(userWithOfacfailed);
        userMgmtService.addUser(inttraPrincipal, token, testUserLogin, null, false, "ofacFailedUser001", userProvisioningRequest);
        verify(mercuryUserService, times(1)).createSSOUser(eq(inttraPrincipal),any(User.class), eq(token));
        verifyNoMoreInteractions(mercuryUserService);
    }

    @Test
    public void getUserSelections() {
        String token = UUID.randomUUID().toString();
        String userId = "2@2.co";
        User user = managedTestUsers.stream().filter(usr -> userId.equalsIgnoreCase(usr.getLoginName())).findFirst().orElse(null);
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        UserSelections userSelections = userMgmtService.getUserSelections(token, null, null, UUID.randomUUID().toString(),userId);
        Assert.assertNotNull(userSelections);
        Assert.assertNotNull(userSelections.getSelections());
        Assert.assertEquals (1,userSelections.getSelections().size());
        Assert.assertEquals ("E2open-to-INTTRA-user-workflow",userSelections.getSelections().get(0).getWorkflowId());
    }

    @Test(expected = NotFoundException.class)
    public void getUserSelectionsEx() {
        String token = UUID.randomUUID().toString();
        String userId = "qacloud2+Admin_1000@inttra.com";
        User user = managedTestUsers.stream().filter(usr -> userId.equalsIgnoreCase(usr.getLoginName())).findFirst().orElse(null);
        when(userClient.getInttraUser(eq(token), eq(userId))).thenReturn(user);
        userMgmtService.getUserSelections(token, null, null, UUID.randomUUID().toString(),userId);
    }
}
