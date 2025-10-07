package com.inttra.mercury.ums.services.options;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.user.service.UserService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PrimaryCompanyOptionsBuilderTest {

    private NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    private UserService userService = mock(UserService.class);
    private PrimaryCompanyOptionsBuilder builder;
    private String inttraCompanyId1 = "80000";
    private String inttraCompanyId2 = "90000";

    @Before
    public void setUp() {
        builder = new PrimaryCompanyOptionsBuilder(networkParticipantService, userService);

        // Create mocks instead of real instances
        NetworkParticipant ParticipantModule1 = mock(NetworkParticipant.class);
        NetworkParticipant ParticipantModule2 = mock(NetworkParticipant.class);

        // Configure the mock behavior
        when(ParticipantModule1.getInttraCompanyId()).thenReturn(Integer.valueOf(inttraCompanyId1));
        when(ParticipantModule1.getName()).thenReturn("TestCompanyOne");
        when(ParticipantModule1.getStatus()).thenReturn("Active");
        when(ParticipantModule1.toString()).thenReturn("TestCompanyOne:" + inttraCompanyId1);

        when(ParticipantModule2.getInttraCompanyId()).thenReturn(Integer.valueOf(inttraCompanyId2));
        when(ParticipantModule2.getName()).thenReturn("TestCompanyTwo");
        when(ParticipantModule2.getStatus()).thenReturn("Active");
        when(ParticipantModule2.toString()).thenReturn("TestCompanyTwo:" + inttraCompanyId2);

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(ParticipantModule1, ParticipantModule2));

        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(participant.getInttraCompanyId()).thenReturn(Integer.parseInt(inttraCompanyId1));
        when(participant.getName()).thenReturn("TestParticipant");
        when(participant.toString()).thenReturn("TestParticipant:" + inttraCompanyId1);

        when(networkParticipantService.findNetworkParticipant(Integer.parseInt(inttraCompanyId1)))
            .thenReturn(Optional.ofNullable(participant));

        // Mock getAllActiveGLVParticipants to return GLVParticipantModule list
        GLVParticipantModule glvParticipant1 = GLVParticipantModule.builder()
            .id(1)
            .inttraCompanyId(inttraCompanyId1)
            .name("GLV TestCompanyOne")
            .active(true)
            .lastModifiedBy("TestUser")
            .build();

        GLVParticipantModule glvParticipant2 = GLVParticipantModule.builder()
            .id(2)
            .inttraCompanyId(inttraCompanyId2)
            .name("GLV TestCompanyTwo")
            .active(true)
            .lastModifiedBy("TestUser")
            .build();

        when(networkParticipantService.getAllActiveGLVParticipants())
            .thenReturn(Arrays.asList(glvParticipant1, glvParticipant2));
    }

    @Test
    public void getFormat() {
        Assert.assertEquals(Format.SingleValued.getIdValue(), builder.getFormat(true));
    }

    @Test
    public void buildOptionList() {
        String dummyToken = UUID.randomUUID().toString();
        AttributeSelection attributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.PrimaryCompany.getIdValue()).options(ImmutableSet.of(inttraCompanyId1)).build();
        Selection adminSelections = Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(ImmutableSet.of(attributeSelection)).build();

        Set<Option> optionSet = builder.buildOptionList(dummyToken, null, null,100,0, null);
        Assert.assertNotNull(optionSet);
        Assert.assertEquals(2, optionSet.size());
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId1)));
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId2)));

        Set<Option> optionAdminSet = builder.buildOptionList(dummyToken, adminSelections, null, 100, 0, null);
        Assert.assertNotNull(optionAdminSet);
        Assert.assertEquals(1, optionAdminSet.size());
        Assert.assertTrue(optionAdminSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId1)));
        Assert.assertFalse(optionAdminSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId2)));
    }

    @Test
    public void getOptionForUser() {
        String dummyToken = UUID.randomUUID().toString();
        User user = User.builder().companyId(Integer.parseInt(inttraCompanyId1)).build();
        Set<Option> optionSetForUser = builder.getOptionForUser(dummyToken, user);
        Assert.assertNotNull(optionSetForUser);
        Assert.assertEquals(1, optionSetForUser.size());
        Assert.assertEquals(inttraCompanyId1, optionSetForUser.iterator().next().getId());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withoutSearchText() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = null;

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId1))));
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId2))));
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withEmptySearchText() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "";

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId1))));
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId2))));
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withNumericSearchText() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = inttraCompanyId1; // "80000"

        // Mock specific search with company ID
        NetworkParticipant searchResult = mock(NetworkParticipant.class);
        when(searchResult.getInttraCompanyId()).thenReturn(Integer.valueOf(inttraCompanyId1));
        when(searchResult.getName()).thenReturn("TestCompanyOne");
        when(searchResult.getStatus()).thenReturn("Active");
        when(searchResult.toString()).thenReturn("TestCompanyOne:" + inttraCompanyId1);

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId1), result.get(0).getInttraCompanyId());
        Assert.assertEquals("GLV TestCompanyOne", result.get(0).getName());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withTextSearchText() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "TestCompany";
        boolean e2ProxyEnabledStatus = true;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        // Mock specific search with company name
        NetworkParticipant searchResult = mock(NetworkParticipant.class);
        when(searchResult.getInttraCompanyId()).thenReturn(Integer.valueOf(inttraCompanyId2));
        when(searchResult.getName()).thenReturn("TestCompanyTwo");
        when(searchResult.getStatus()).thenReturn("Active");
        when(searchResult.toString()).thenReturn("TestCompanyTwo:" + inttraCompanyId2);

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId2), result.get(0).getInttraCompanyId());
        Assert.assertEquals("TestCompanyTwo", result.get(0).getName());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withTextSearchText_e2ProxyDisabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "TestCompany";
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        // Mock specific search with company name
        NetworkParticipant searchResult = mock(NetworkParticipant.class);
        when(searchResult.getInttraCompanyId()).thenReturn(Integer.valueOf(inttraCompanyId2));
        when(searchResult.getName()).thenReturn("TestCompanyTwo");
        when(searchResult.getStatus()).thenReturn("Active");
        when(searchResult.toString()).thenReturn("TestCompanyTwo:" + inttraCompanyId2);

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId1), result.get(0).getInttraCompanyId());
        Assert.assertEquals("GLV TestCompanyOne", result.get(0).getName());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withWhitespaceSearchText() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "  " + inttraCompanyId1 + "  "; // "  80000  "

        // Mock specific search with trimmed company ID
        NetworkParticipant searchResult = mock(NetworkParticipant.class);
        when(searchResult.getInttraCompanyId()).thenReturn(Integer.valueOf(inttraCompanyId1));
        when(searchResult.getName()).thenReturn("TestCompanyOne");
        when(searchResult.getStatus()).thenReturn("Active");
        when(searchResult.toString()).thenReturn("TestCompanyOne:" + inttraCompanyId1);

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId1), result.get(0).getInttraCompanyId());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withNoMatchingResults_e2ProxyDisabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "NonExistentCompany";
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withInvalidNumericSearch_e2ProxyDisabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "99999"; // Non-existent company ID
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }

    @Test
    public void buildOptionList_e2ProxyEnabled() {
        String dummyToken = UUID.randomUUID().toString();
        boolean e2ProxyEnabledStatus = true;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        Set<Option> optionSet = builder.buildOptionList(dummyToken, null, null, 100, 0, null);
        Assert.assertNotNull(optionSet);
        Assert.assertEquals(2, optionSet.size());
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId1)));
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId2)));
    }

    @Test
    public void buildOptionList_e2ProxyDisabled() {
        String dummyToken = UUID.randomUUID().toString();
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        Set<Option> optionSet = builder.buildOptionList(dummyToken, null, null, 100, 0, null);
        Assert.assertNotNull(optionSet);
        Assert.assertEquals(2, optionSet.size());
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId1)));
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId2)));
        // Verify descriptions come from GLV participants
        Assert.assertTrue(optionSet.stream().anyMatch(op -> "GLV TestCompanyOne".equals(op.getDescription())));
        Assert.assertTrue(optionSet.stream().anyMatch(op -> "GLV TestCompanyTwo".equals(op.getDescription())));
    }

    @Test
    public void getAllOptions_e2ProxyEnabled() {
        String dummyToken = UUID.randomUUID().toString();
        boolean e2ProxyEnabledStatus = true;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        Set<Option> optionSet = builder.getAllOptions(dummyToken, Collections.emptyList(), 100, 0, null);
        Assert.assertNotNull(optionSet);
        Assert.assertEquals(2, optionSet.size());
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId1)));
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId2)));
    }

    @Test
    public void getAllOptions_e2ProxyDisabled() {
        String dummyToken = UUID.randomUUID().toString();
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        Set<Option> optionSet = builder.getAllOptions(dummyToken, Collections.emptyList(), 100, 0, null);
        Assert.assertNotNull(optionSet);
        Assert.assertEquals(2, optionSet.size());
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId1)));
        Assert.assertTrue(optionSet.stream().anyMatch(op -> op.getId().equals(inttraCompanyId2)));
        // Verify descriptions come from GLV participants
        Assert.assertTrue(optionSet.stream().anyMatch(op -> "GLV TestCompanyOne".equals(op.getDescription())));
        Assert.assertTrue(optionSet.stream().anyMatch(op -> "GLV TestCompanyTwo".equals(op.getDescription())));
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withoutSearchText_e2ProxyEnabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = null;
        boolean e2ProxyEnabledStatus = true;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId1))));
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId2))));
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withoutSearchText_e2ProxyDisabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = null;
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId1))));
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId2))));
        // Verify names come from GLV participants
        Assert.assertTrue(result.stream().anyMatch(p -> "GLV TestCompanyOne".equals(p.getName())));
        Assert.assertTrue(result.stream().anyMatch(p -> "GLV TestCompanyTwo".equals(p.getName())));
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withEmptySearchText_e2ProxyEnabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "";
        boolean e2ProxyEnabledStatus = true;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId1))));
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId2))));
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withEmptySearchText_e2ProxyDisabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "";
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId1))));
        Assert.assertTrue(result.stream().anyMatch(p -> p.getInttraCompanyId().equals(Integer.valueOf(inttraCompanyId2))));
        // Verify names come from GLV participants
        Assert.assertTrue(result.stream().anyMatch(p -> "GLV TestCompanyOne".equals(p.getName())));
        Assert.assertTrue(result.stream().anyMatch(p -> "GLV TestCompanyTwo".equals(p.getName())));
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withNumericSearchText_e2ProxyEnabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = inttraCompanyId1; // "80000"
        boolean e2ProxyEnabledStatus = true;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        // Mock specific search with company ID
        NetworkParticipant searchResult = mock(NetworkParticipant.class);
        when(searchResult.getInttraCompanyId()).thenReturn(Integer.valueOf(inttraCompanyId1));
        when(searchResult.getName()).thenReturn("TestCompanyOne");
        when(searchResult.getStatus()).thenReturn("Active");
        when(searchResult.toString()).thenReturn("TestCompanyOne:" + inttraCompanyId1);

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId1), result.get(0).getInttraCompanyId());
        Assert.assertEquals("TestCompanyOne", result.get(0).getName());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withNumericSearchText_e2ProxyDisabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = inttraCompanyId1; // "80000"
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId1), result.get(0).getInttraCompanyId());
        Assert.assertEquals("GLV TestCompanyOne", result.get(0).getName());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withTextSearchText_e2ProxyEnabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "TestCompany";
        boolean e2ProxyEnabledStatus = true;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        // Mock specific search with company name
        NetworkParticipant searchResult = mock(NetworkParticipant.class);
        when(searchResult.getInttraCompanyId()).thenReturn(Integer.valueOf(inttraCompanyId2));
        when(searchResult.getName()).thenReturn("TestCompanyTwo");
        when(searchResult.getStatus()).thenReturn("Active");
        when(searchResult.toString()).thenReturn("TestCompanyTwo:" + inttraCompanyId2);

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId2), result.get(0).getInttraCompanyId());
        Assert.assertEquals("TestCompanyTwo", result.get(0).getName());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withPartialTextSearch_e2ProxyDisabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "GLV Test"; // Should match both GLV participants
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertTrue(result.stream().anyMatch(p -> "GLV TestCompanyOne".equals(p.getName())));
        Assert.assertTrue(result.stream().anyMatch(p -> "GLV TestCompanyTwo".equals(p.getName())));
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withCaseInsensitiveTextSearch_e2ProxyDisabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "glv testcompanyone"; // lowercase search
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId1), result.get(0).getInttraCompanyId());
        Assert.assertEquals("GLV TestCompanyOne", result.get(0).getName());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withWhitespaceSearchText_e2ProxyEnabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "  " + inttraCompanyId1 + "  "; // "  80000  "
        boolean e2ProxyEnabledStatus = true;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        // Mock specific search with trimmed company ID
        NetworkParticipant searchResult = mock(NetworkParticipant.class);
        when(searchResult.getInttraCompanyId()).thenReturn(Integer.valueOf(inttraCompanyId1));
        when(searchResult.getName()).thenReturn("TestCompanyOne");
        when(searchResult.getStatus()).thenReturn("Active");
        when(searchResult.toString()).thenReturn("TestCompanyOne:" + inttraCompanyId1);

        when(networkParticipantService.searchNetworkParticipantForUMS(any(NetworkParticipantSearchAttributes.class)))
            .thenReturn(Arrays.asList(searchResult));

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId1), result.get(0).getInttraCompanyId());
    }

    @Test
    public void getAllOptionsForPrimaryCompany_withWhitespaceSearchText_e2ProxyDisabled() {
        Integer limit = 100;
        Integer offset = 0;
        String searchText = "  " + inttraCompanyId1 + "  "; // "  80000  "
        boolean e2ProxyEnabledStatus = false;

        when(userService.getE2ProxyEnabledStatus()).thenReturn(e2ProxyEnabledStatus);

        List<NetworkParticipant> result = builder.getAllOptionsForPrimaryCompany(limit, offset, searchText);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Integer.valueOf(inttraCompanyId1), result.get(0).getInttraCompanyId());
        Assert.assertEquals("GLV TestCompanyOne", result.get(0).getName());
    }
}
