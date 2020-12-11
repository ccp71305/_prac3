package com.inttra.mercury.ums.services.options;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.services.client.UserClient;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class RoleOptionsBuilderTest {

    private UserClient userClient = mock(UserClient.class);
    private RoleOptionsBuilder builder;
    private String inttraCompanyId1 = "80000";
    private Selections previousSelections;
    private Selection adminSelections;
    private String TESTROLE1 = "TESTROLE1";
    private String TESTROLE2 = "TESTROLE2";

    @Before
    public void setUp() throws Exception {
        builder = new RoleOptionsBuilder(userClient);
        AttributeSelection attributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.PrimaryCompany.getIdValue()).options(ImmutableSet.of(inttraCompanyId1)).build();
        Selection previousSelection = Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(ImmutableSet.of(attributeSelection)).build();
        previousSelections = Selections.builder().selections(Collections.singletonList(previousSelection)).build();

        AttributeSelection roleAttributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.Role.getIdValue()).options(ImmutableSet.of(TESTROLE2)).build();
        adminSelections = Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(ImmutableSet.of(roleAttributeSelection)).build();

        List<UserRole> userRoles = new ArrayList<>();
        userRoles.add(UserRole.builder().role(TESTROLE1).name(TESTROLE1).build());
        userRoles.add(UserRole.builder().role(TESTROLE2).name(TESTROLE2).build());
        when(userClient.getUserRolesForCompany(Mockito.anyString(), Mockito.eq(inttraCompanyId1))).thenReturn(userRoles);
        when(userClient.getRolesForUserId(Mockito.anyString(), anyInt())).thenReturn(userRoles);
    }

    @Test
    public void getFormat() {
        Assert.assertEquals(Format.MultiValued.getIdValue(), builder.getFormat(false));
        Assert.assertEquals(Format.MultiValued.getIdValue(), builder.getFormat(true));
    }

    @Test
    public void buildOptionList() {
        String dummyToken = UUID.randomUUID().toString();
        Set<Option> userOptions = builder.buildOptionList(dummyToken, null, previousSelections);
        Assert.assertNotNull(userOptions);
        Assert.assertEquals(2, userOptions.size());
        Assert.assertTrue(userOptions.stream().anyMatch(ur -> ur.getId() == TESTROLE1));
        Assert.assertTrue(userOptions.stream().anyMatch(ur -> ur.getId() == TESTROLE2));

        Set<Option> userOptionsAdmin = builder.buildOptionList(dummyToken, adminSelections, previousSelections);
        Assert.assertNotNull(userOptionsAdmin);
        Assert.assertEquals(1, userOptionsAdmin.size());
        Assert.assertFalse(userOptionsAdmin.stream().anyMatch(ur -> ur.getId() == TESTROLE1));
        Assert.assertTrue(userOptionsAdmin.stream().anyMatch(ur -> ur.getId() == TESTROLE2));
    }

    @Test
    public void getOptionForUser() {
        String dummyToken = UUID.randomUUID().toString();
        User user = User.builder().userId(1928).build();
        Set<Option> roleOptions = builder.getOptionForUser(dummyToken, user);
        Assert.assertNotNull(roleOptions);
        Assert.assertEquals(2, roleOptions.size());
        verify(userClient, times(1)).getRolesForUserId(eq(dummyToken), eq(user.getUserId()));
        verifyNoMoreInteractions(userClient);
    }
}
