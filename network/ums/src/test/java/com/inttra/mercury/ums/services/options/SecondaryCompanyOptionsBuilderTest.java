package com.inttra.mercury.ums.services.options;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.service.UserService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SecondaryCompanyOptionsBuilderTest {

    private NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    private UserService userService = mock(UserService.class);
    private SecondaryCompanyOptionsBuilder builder;
    private String inttraCompanyId1 = "80000";
    private String inttraCompanyId2 = "90000";
    private String primaryCompanyId = "888888";
    private Selections previousSelections;
    private Selection adminSelections;
    private Integer primaryCompanyGlobalId = 100;

    @Before
    public void setUp() throws Exception {
        builder = new SecondaryCompanyOptionsBuilder(networkParticipantService, userService);

        AttributeSelection attributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.PrimaryCompany.getIdValue()).options(ImmutableSet.of(primaryCompanyId)).build();
        Selection previousSelection = Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(ImmutableSet.of(attributeSelection)).build();
        previousSelections = Selections.builder().selections(Collections.singletonList(previousSelection)).build();

        AttributeSelection roleAttributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.SecondaryCompany.getIdValue()).options(ImmutableSet.of(inttraCompanyId1)).build();
        adminSelections = Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(ImmutableSet.of(roleAttributeSelection)).build();

        NetworkParticipant networkParticipantPrimaryCompany = NetworkParticipant.builder().id(primaryCompanyGlobalId).inttraCompanyId(Integer.parseInt(primaryCompanyId)).build();
        when(networkParticipantService.findNetworkParticipant(eq(Integer.parseInt(primaryCompanyId)))).thenReturn(Optional.ofNullable(networkParticipantPrimaryCompany));

        NetworkParticipant relatedCompany1 = NetworkParticipant.builder().inttraCompanyId(Integer.parseInt(inttraCompanyId1)).build();
        NetworkParticipant relatedCompany2 = NetworkParticipant.builder().inttraCompanyId(Integer.parseInt(inttraCompanyId2)).build();
        when(networkParticipantService.searchNetworkParticipant(any(NetworkParticipantSearchAttributes.class)))
                .thenReturn(Arrays.asList(relatedCompany1, relatedCompany2));
    }

    @Test
    public void getFormat() {
        Assert.assertEquals(Format.MultiValued.getIdValue(), builder.getFormat(false));
        Assert.assertEquals(Format.MultiValued.getIdValue(), builder.getFormat(true));
    }

    @Test
    public void buildOptionList() {
        String token = UUID.randomUUID().toString();
        Set<Option> resultOptions = builder.buildOptionList(token, null, previousSelections);
        Assert.assertNotNull(resultOptions);
        Assert.assertEquals(2, resultOptions.size());
        Assert.assertTrue(resultOptions.stream().anyMatch(option -> option.getId().equals(inttraCompanyId1)));
        Assert.assertTrue(resultOptions.stream().anyMatch(option -> option.getId().equals(inttraCompanyId2)));

        Set<Option> resultOptionsAdmin = builder.buildOptionList(token, adminSelections, previousSelections);
        Assert.assertNotNull(resultOptionsAdmin);
        Assert.assertEquals(1, resultOptionsAdmin.size());
        Assert.assertEquals(inttraCompanyId1, Iterables.get(resultOptionsAdmin, 0).getId());

    }

    @Test
    public void getOptionForUser() {
        String token = UUID.randomUUID().toString();
        Set<Integer> relatedCompanies = new HashSet<>();
        relatedCompanies.add(Integer.parseInt(primaryCompanyId));
        when(userService.getUserCompanies(eq(101))).thenReturn(Arrays.asList(
                UserCompany.builder().preferred(false).inttraCompanyId(Integer.parseInt(inttraCompanyId1)).build(),
                UserCompany.builder().preferred(false).inttraCompanyId(Integer.parseInt(inttraCompanyId2)).build()));
        Set<Option> resultOptions = builder.getOptionForUser(token, User.builder().userId(101).companyId(Integer.parseInt(primaryCompanyId)).linkedCompanies(relatedCompanies).build());
        Assert.assertNotNull(resultOptions);
        Assert.assertEquals(2, resultOptions.size());
        List<String> companyIds = resultOptions.stream().map(Option::getId).collect(Collectors.toList());
        Assert.assertTrue(companyIds.contains(inttraCompanyId1));
        Assert.assertTrue(companyIds.contains(inttraCompanyId2));
    }
}
