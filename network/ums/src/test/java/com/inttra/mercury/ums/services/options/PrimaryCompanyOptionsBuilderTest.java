package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PrimaryCompanyOptionsBuilderTest {

    private NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    private PrimaryCompanyOptionsBuilder builder;
    private String inttraCompanyId1 = "80000";
    private String inttraCompanyId2 = "90000";

    @Before
    public void setUp() {
        builder = new PrimaryCompanyOptionsBuilder(networkParticipantService);
        GLVParticipantModule glvParticipantModule1 = GLVParticipantModule.builder().inttraCompanyId(inttraCompanyId1).name("TestCompanyOne").active(true).build();
        GLVParticipantModule glvParticipantModule2 = GLVParticipantModule.builder().inttraCompanyId(inttraCompanyId2).name("TestCompanyTwo").active(true).build();
        when(networkParticipantService.getAllActiveGLVParticipants()).thenReturn(Arrays.asList(glvParticipantModule1, glvParticipantModule2));
        NetworkParticipant participant = NetworkParticipant.builder().inttraCompanyId(Integer.parseInt(inttraCompanyId1)).name("TestParticipant").build();
        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(inttraCompanyId1))).thenReturn(Optional.ofNullable(participant));
    }

    @Test
    public void getFormat() {
        String format = builder.getFormat();
        Assert.assertEquals(Format.MultiValued.getIdValue(), format);
    }

    @Test
    public void buildOptionList() {
        String dummyToken = UUID.randomUUID().toString();
        Selections adminSelections = new Selections();
        AttributeSelection attributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.PrimaryCompany.getIdValue()).options(Set.of(inttraCompanyId1)).build();
        adminSelections.add(Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(Set.of(attributeSelection)).build());

        List<Option> optionList = builder.buildOptionList(dummyToken, adminSelections, null, false);
        Assert.assertNotNull(optionList);
        Assert.assertEquals(2, optionList.size());
        Assert.assertTrue(optionList.stream().anyMatch(op -> op.getId() == inttraCompanyId1));
        Assert.assertTrue(optionList.stream().anyMatch(op -> op.getId() == inttraCompanyId2));

        List<Option> optionAdminList = builder.buildOptionList(dummyToken, adminSelections, null, true);
        Assert.assertNotNull(optionAdminList);
        Assert.assertEquals(1, optionAdminList.size());
        Assert.assertTrue(optionAdminList.stream().anyMatch(op -> op.getId() == inttraCompanyId1));
        Assert.assertFalse(optionAdminList.stream().anyMatch(op -> op.getId() == inttraCompanyId2));
    }

    @Test
    public void getOptionForUser() {
        String dummyToken = UUID.randomUUID().toString();
        User user = User.builder().companyId(Integer.parseInt(inttraCompanyId1)).build();
        List<Option> optionListForUser = builder.getOptionForUser(dummyToken, user);
        Assert.assertNotNull(optionListForUser);
        Assert.assertEquals(1, optionListForUser.size());
        Assert.assertEquals(inttraCompanyId1, optionListForUser.get(0).getId());
    }
}
