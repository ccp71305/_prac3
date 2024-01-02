package com.inttra.mercury.alias.resources;

import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.resource.LocationAliasResource;
import com.inttra.mercury.alias.service.LocationAliasService;
import com.inttra.mercury.alias.service.LocationAliasMercuryService;
import com.inttra.mercury.auth.model.User;
import org.junit.*;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class LocationAliasResourceTest {

    private static LocationAliasResource locationAliasResource;
    private static SecurityContext securityContext = null;

    @Before
    public void before() {
        LocationAliasService aliasService = mock(LocationAliasService.class);
        LocationAliasMercuryService locationAliasMercuryService = mock(LocationAliasMercuryService.class);
        locationAliasResource = new LocationAliasResource(aliasService, locationAliasMercuryService);

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(1000).networkParticipantId(119).build());
    }


    @Test(expected = WebApplicationException.class)
    public void createAliasShouldNotHaveAnySpace() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(securityContext.isUserInRole("COMPANY_USER_ADMIN")).thenReturn(true);

        LocationAlias newAlias = new LocationAlias();
        newAlias.setAlias("Alias Test");

        locationAliasResource.addAlias(securityContext, newAlias);
    }


    @Test(expected = WebApplicationException.class)
    public void updateAliasShouldNotHaveAnySpace() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(securityContext.isUserInRole("COMPANY_USER_ADMIN")).thenReturn(true);

        LocationAlias newAlias = new LocationAlias();
        newAlias.setAlias("Alias Test");

        locationAliasResource.updateAlias(securityContext, newAlias,111);
    }

    @Test(expected = WebApplicationException.class)
    public void deleteAliasShouldNotNull() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(securityContext.isUserInRole("COMPANY_USER_ADMIN")).thenReturn(true);

        locationAliasResource.deleteAlias(securityContext,0);
    }

    @Test(expected = WebApplicationException.class)
    public void deleteAliasShouldNotDefaultCompany() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(securityContext.isUserInRole("COMPANY_USER_ADMIN")).thenReturn(true);

        locationAliasResource.deleteAlias(securityContext,11);
    }

}
