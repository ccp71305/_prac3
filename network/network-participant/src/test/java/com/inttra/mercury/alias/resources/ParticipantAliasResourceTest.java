package com.inttra.mercury.alias.resources;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.resource.ParticipantAliasResource;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.auth.model.User;
import org.junit.Before;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ParticipantAliasResourceTest {

    private static ParticipantAliasResource participantAliasResource;
    private static SecurityContext securityContext = null;

    @Before
    public void before() {
        ParticipantAliasService aliasService = mock(ParticipantAliasService.class);
        ParticipantAliasMercuryService participantAliasMercuryService = mock(ParticipantAliasMercuryService.class);
        participantAliasResource = new ParticipantAliasResource(aliasService, participantAliasMercuryService);

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(1000).networkParticipantId(119).build());
    }


    @Test(expected = WebApplicationException.class)
    public void createAliasShouldNotHaveAnySpace() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(securityContext.isUserInRole("COMPANY_USER_ADMIN")).thenReturn(true);

        Alias newAlias = Alias.builder().alias("Alias Test").build();

        participantAliasResource.addAlias(securityContext, newAlias);
    }


    @Test(expected = WebApplicationException.class)
    public void updateAliasShouldNotHaveAnySpace() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(securityContext.isUserInRole("COMPANY_USER_ADMIN")).thenReturn(true);

        Alias newAlias = Alias.builder().alias("Alias Test").build();

        participantAliasResource.updateAlias(securityContext, newAlias,111);
    }

    @Test(expected = WebApplicationException.class)
    public void deleteAliasShouldNotNull() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(securityContext.isUserInRole("COMPANY_USER_ADMIN")).thenReturn(true);

        participantAliasResource.deleteAlias(securityContext,0);
    }

    @Test(expected = WebApplicationException.class)
    public void deleteAliasShouldNotDefaultCompany() {
        when(securityContext.isUserInRole("NETWORK_ADMIN")).thenReturn(true);
        when(securityContext.isUserInRole("COMPANY_USER_ADMIN")).thenReturn(true);

        participantAliasResource.deleteAlias(securityContext,11);
    }

}
