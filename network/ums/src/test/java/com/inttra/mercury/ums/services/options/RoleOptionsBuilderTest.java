package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import com.inttra.mercury.ums.model.user.UserRole;
import com.inttra.mercury.ums.services.client.user.UserClient;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RoleOptionsBuilderTest {

    private UserClient userClient = mock(UserClient.class);
    private RoleOptionsBuilder builder;
    private String inttraCompanyId1 = "80000";
    private Selections previousSelections;
    private Selections adminSelections;
    private String TESTROLE1 = "TESTROLE1";
    private String TESTROLE2 = "TESTROLE2";

    @Before
    public void setUp() throws Exception {
        builder = new RoleOptionsBuilder(userClient);

        previousSelections = new Selections();
        AttributeSelection attributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.PrimaryCompany.getIdValue()).options(Arrays.asList(inttraCompanyId1)).build();
        previousSelections.add(Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(Arrays.asList(attributeSelection)).build());

        adminSelections = new Selections();
        AttributeSelection roleAttributeSelection = AttributeSelection.builder().attributeId(AttributeIdValues.Role.getIdValue()).options(Arrays.asList(TESTROLE2)).build();
        adminSelections.add(Selection.builder().appRefId(UUID.randomUUID().toString()).workflowId(UUID.randomUUID().toString()).attributes(Arrays.asList(roleAttributeSelection)).build());

        List<UserRole> userRoles = new ArrayList<>();
        userRoles.add(UserRole.builder().role(TESTROLE1).name(TESTROLE1).build());
        userRoles.add(UserRole.builder().role(TESTROLE2).name(TESTROLE2).build());
        when(userClient.getUserRolesForCompany(Mockito.eq(inttraCompanyId1))).thenReturn(userRoles);
    }

    @Test
    public void getFormat() {
        Assert.assertEquals(Format.MultiValued.getIdValue(), builder.getFormat());
    }

    @Test
    public void buildOptionList() {
        List<Option> userOptions = builder.buildOptionList(adminSelections, previousSelections, false);
        Assert.assertNotNull(userOptions);
        Assert.assertEquals(2, userOptions.size());
        Assert.assertTrue(userOptions.stream().anyMatch(ur -> ur.getId() == TESTROLE1));
        Assert.assertTrue(userOptions.stream().anyMatch(ur -> ur.getId() == TESTROLE2));

        List<Option> userOptionsAdmin = builder.buildOptionList(adminSelections, previousSelections, true);
        Assert.assertNotNull(userOptionsAdmin);
        Assert.assertEquals(1, userOptionsAdmin.size());
        Assert.assertFalse(userOptionsAdmin.stream().anyMatch(ur -> ur.getId() == TESTROLE1));
        Assert.assertTrue(userOptionsAdmin.stream().anyMatch(ur -> ur.getId() == TESTROLE2));
    }
}
