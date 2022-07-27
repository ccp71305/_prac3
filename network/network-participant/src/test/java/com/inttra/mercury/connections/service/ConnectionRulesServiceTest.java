package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.GLVParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import javax.validation.ValidationException;
import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ConnectionRulesServiceTest {

    private NetworkParticipantService networkParticipantService;
    private GeographyService geographyService;
    private ConnectionRulesService rulesService;
    private SecurityContext securityContext;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(
                    NetworkParticipantMapper.class,
                    NetworkParticipantReadOnlyMapper.class,
                    CountryMapper.class,
                    CountryMapperReadOnly.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.GEOGRAPHY
    );

    @Before
    public void setUp() throws Exception {
        networkParticipantService = new NetworkParticipantService(databaseRule.getInstance(NetworkParticipantDao.class), mock(EntitlementsDao.class), mock(GLVParticipantDao.class));
        geographyService = new GeographyService(mock(GeographyDao.class), mock(SubdivisionDao.class), databaseRule.getInstance(CountryDao.class));
        rulesService = new ConnectionRulesService(networkParticipantService, geographyService);
        securityContext = mock(SecurityContext.class);

        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("NETWORK_ADMIN")).companyId(1000).firstName("admin").build());

        JsonSupport.toJson(ParticipantExcludedCountries.builder()
                .networkParticipantId(120)
                .excludedCountries(Collections.singletonList(2075))
                .build());
        // create sample
        rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(), ParticipantExcludedCountries.builder()
                .networkParticipantId(120)
                .excludedCountries(Collections.singletonList(2075))
                .build());
    }

    @Test
    public void getParticipantExcludedCountries() {
        ParticipantExcludedCountries participantExcludedCountries = rulesService.getParticipantExcludedCountries(120);
        Assert.assertNotNull(participantExcludedCountries);
        Assert.assertEquals(120, participantExcludedCountries.getNetworkParticipantId());
        Assert.assertEquals(1, participantExcludedCountries.getExcludedCountries().size());
        Assert.assertEquals(2075, (int)participantExcludedCountries.getExcludedCountries().get(0));
    }

    @Test
    public void getParticipantWithOutExcludedCountries() {
        ParticipantExcludedCountries participantExcludedCountries = rulesService.getParticipantExcludedCountries(121);
        Assert.assertNotNull(participantExcludedCountries);
        Assert.assertEquals(121, participantExcludedCountries.getNetworkParticipantId());
        Assert.assertNull(participantExcludedCountries.getExcludedCountries());
    }

    @Test(expected = NotFoundException.class)
    public void getParticipantExcludedCountriesEx1() {
        rulesService.getParticipantExcludedCountries(0);
    }


    @Test
    public void refreshParticipantExcludedCountries() {
        ParticipantExcludedCountries participantExcludedCountries = rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(), ParticipantExcludedCountries.builder()
                .networkParticipantId(120)
                .excludedCountries(Arrays.asList(2075, 1947))
                .build());
        Assert.assertNotNull(participantExcludedCountries);
        Assert.assertEquals(120, participantExcludedCountries.getNetworkParticipantId());
        Assert.assertEquals(2, participantExcludedCountries.getExcludedCountries().size());
        Assert.assertTrue(CollectionSupport.collectionHas(participantExcludedCountries.getExcludedCountries(), 2075));
        Assert.assertTrue(CollectionSupport.collectionHas(participantExcludedCountries.getExcludedCountries(), 1947));
    }
    @Test
    public void refreshParticipantExcludedCountriesRemoveAll() {
        // No Excluded Countries in the list
        ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                .networkParticipantId(120)
                .build();
        rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(), request);
        ParticipantExcludedCountries response = rulesService.getParticipantExcludedCountries(120);
        Assert.assertNotNull(response);
        Assert.assertEquals(120, response.getNetworkParticipantId());
        Assert.assertNull(response.getExcludedCountries());
    }

    @Test(expected = ForbiddenException.class)
    public void refreshParticipantExcludedCountriesEx1() {
        // Network_User is not allowed
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("NETWORK_USER")).companyId(1000).firstName("admin").build());
        ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                .networkParticipantId(120)
                .excludedCountries(Arrays.asList(2075, 1947))
                .build();
        rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(), request);
    }

    @Test(expected = ForbiddenException.class)
    public void refreshParticipantExcludedCountriesEx2() {
        // CompanyAdminRole with different company
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN")).companyId(802441).firstName("admin").build());
        ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                .networkParticipantId(120)
                .excludedCountries(Arrays.asList(2075, 1947))
                .build();
        rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(), request);
    }

    @Test(expected = NotFoundException.class)
    public void refreshParticipantExcludedCountriesEx3() {
        ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                .networkParticipantId(120)
                .excludedCountries(Arrays.asList(2075, 1947, 9999999)) // Invalid countryId
                .build();
        rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(), request);
    }

    @Test(expected = ValidationException.class)
    public void refreshParticipantExcludedCountriesEx4() {
        // Missing NetworkParticipantID
        ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                .excludedCountries(Arrays.asList(2075, 1947))
                .build();
        rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(), request);
    }
}