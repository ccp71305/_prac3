package com.inttra.mercury.connections.service;

import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class InvitationValidationServiceTest {
    public static final int INTTRA_COMPANY_ID = 123;
    public static final int MANAGING_BRANCH_ID = 23454;
    public static final int JAS_GLOBAL_ID = 76098;
    public static final int ANOTHER_COMPANY_ID = 764356;

    @Mock
    private AliasServiceClient aliasService;
    @Mock
    private NetworkParticipantService networkParticipantService;

    @InjectMocks
    private InvitationValidationService invitationValidationService;

    @Test
    public void shouldValidateInttraCompanyIdParticipantExists() {
        //when
        ParticipantInvitation invitation = new ParticipantInvitation();
        invitation.setGlobalParent(true);
        Set<String> violations = invitationValidationService.validate(INTTRA_COMPANY_ID, invitation, "token");

        //then
        assertThat(violations).containsOnly("NetworkParticipant with identifier inttraCompanyId = " + INTTRA_COMPANY_ID + " does not exist");
    }

    @Test
    public void shouldValidateManagingBranchExists() {
        NetworkParticipant client = new NetworkParticipant();
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID)).willReturn(Optional.of(client));
        given(networkParticipantService.getNetworkParticipantById(MANAGING_BRANCH_ID)).willReturn(null);

        //when
        ParticipantInvitation invitation = new ParticipantInvitation();
        invitation.setGlobalParent(true);
        invitation.setManagingParticipantId(MANAGING_BRANCH_ID);
        Set<String> violations = invitationValidationService.validate(INTTRA_COMPANY_ID, invitation, "token");

        //then
        assertThat(violations).containsOnly("NetworkParticipant#" + MANAGING_BRANCH_ID + " does not exist");
    }

    @Test
    public void shouldValidateManagingBranchIsInSameParticipantsTree() {
        //given
        NetworkParticipant client = new NetworkParticipant();
        client.setGlobalParentId(JAS_GLOBAL_ID);
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID)).willReturn(Optional.of(client));

        NetworkParticipant managingBranch = new NetworkParticipant();
        managingBranch.setId(ANOTHER_COMPANY_ID);
        given(networkParticipantService.getNetworkParticipantById(MANAGING_BRANCH_ID)).willReturn(managingBranch);

        //when
        ParticipantInvitation invitation = new ParticipantInvitation();
        invitation.setGlobalParent(true);
        invitation.setManagingParticipantId(MANAGING_BRANCH_ID);
        Set<String> violations = invitationValidationService.validate(INTTRA_COMPANY_ID, invitation, "token");

        //then
        assertThat(violations).containsOnly("Cannot set the managing branch. NetworkParticipant#0 and #" + ANOTHER_COMPANY_ID + " are in different trees");
    }

    @Test
    public void shouldValidateAliasIfCustomerIsGlobal() {
        NetworkParticipant client = new NetworkParticipant();
        client.setId(JAS_GLOBAL_ID);
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID)).willReturn(Optional.of(client));
        NetworkParticipant branch = new NetworkParticipant();
        branch.setGlobalParentId(JAS_GLOBAL_ID);
        given(networkParticipantService.getNetworkParticipantById(MANAGING_BRANCH_ID)).willReturn(branch);
        given(aliasService.getNetworkParticipantByAlias(JAS_GLOBAL_ID, "ExistingAlias", "token"))
                .willReturn(Optional.of(new Alias(JAS_GLOBAL_ID, ANOTHER_COMPANY_ID, "ExistingAlias", true, true)));

        //when
        ParticipantInvitation invitation = new ParticipantInvitation();
        invitation.setAlias("ExistingAlias");
        invitation.setGlobalParent(true);
        invitation.setManagingParticipantId(MANAGING_BRANCH_ID);
        Set<String> violations = invitationValidationService.validate(INTTRA_COMPANY_ID, invitation, "token");

        //then
        assertThat(violations).containsOnly("Global patricipant#76098 has already alias ExistingAlias for participant#764356");
    }

    @Test
    public void shouldValidateGlobalParentExists() {
        NetworkParticipant client = new NetworkParticipant();
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID)).willReturn(Optional.of(client));
        given(networkParticipantService.getNetworkParticipantById(MANAGING_BRANCH_ID)).willReturn(client);

        //when
        ParticipantInvitation invitation = new ParticipantInvitation();
        invitation.setManagingParticipantId(MANAGING_BRANCH_ID);
        invitation.setGlobalParticipantId(JAS_GLOBAL_ID);
        Set<String> violations = invitationValidationService.validate(INTTRA_COMPANY_ID, invitation, "token");

        //then
        assertThat(violations).containsOnly("NetworkParticipant#" + JAS_GLOBAL_ID + " does not exist");
    }


    @Test
    public void shouldValidateGlobalParentIsGlobal() {
        NetworkParticipant client = new NetworkParticipant();
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID)).willReturn(Optional.of(client));
        given(networkParticipantService.getNetworkParticipantById(MANAGING_BRANCH_ID)).willReturn(client);
        NetworkParticipant notGlobal = new NetworkParticipant();
        notGlobal.setGlobalParentId(100000);
        given(networkParticipantService.getNetworkParticipantById(JAS_GLOBAL_ID)).willReturn(notGlobal);

        //when
        ParticipantInvitation invitation = new ParticipantInvitation();
        invitation.setManagingParticipantId(MANAGING_BRANCH_ID);
        invitation.setGlobalParticipantId(JAS_GLOBAL_ID);
        Set<String> violations = invitationValidationService.validate(INTTRA_COMPANY_ID, invitation, "token");

        //then
        assertThat(violations).containsOnly("NetworkParticipant#0 is not global, it has parent id = 100000");
    }

    @Test
    public void shouldValidateAliasDoesNotExist() {
        NetworkParticipant client = new NetworkParticipant();
        given(networkParticipantService.findNetworkParticipant(INTTRA_COMPANY_ID)).willReturn(Optional.of(client));
        given(networkParticipantService.getNetworkParticipantById(MANAGING_BRANCH_ID)).willReturn(client);
        NetworkParticipant global = new NetworkParticipant();
        global.setId(JAS_GLOBAL_ID);
        given(networkParticipantService.getNetworkParticipantById(JAS_GLOBAL_ID)).willReturn(global);
        given(aliasService.getNetworkParticipantByAlias(JAS_GLOBAL_ID, "ExistingAlias", "token"))
                .willReturn(Optional.of(new Alias(JAS_GLOBAL_ID, ANOTHER_COMPANY_ID, "ExistingAlias", true, true)));

        //when
        ParticipantInvitation invitation = new ParticipantInvitation();
        invitation.setManagingParticipantId(MANAGING_BRANCH_ID);
        invitation.setGlobalParticipantId(JAS_GLOBAL_ID);
        invitation.setAlias("ExistingAlias");
        Set<String> violations = invitationValidationService.validate(INTTRA_COMPANY_ID, invitation, "token");

        //then
        assertThat(violations).containsOnly("Global patricipant#" + JAS_GLOBAL_ID + " has already alias ExistingAlias for participant#" + ANOTHER_COMPANY_ID);
    }
}
