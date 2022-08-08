package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.connections.model.connectionrules.CustomField;
import com.inttra.mercury.connections.model.connectionrules.CustomFields;
import com.inttra.mercury.connections.model.connectionrules.ParticipantCustomFields;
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

        rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(), ParticipantCustomFields.builder()
                .networkParticipantId(120)
                .customFields(CustomFields.builder()
                        .field01(CustomField.builder()
                                .displayName("CUSTOM_FIELD_001")
                                .build())
                        .field02(CustomField.builder()
                                .displayName("CUSTOM_FIELD_002")
                                .build())
                        .build())
                .build());
    }

    @Test
    public void getParticipantExcludedCountries() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        ParticipantExcludedCountries participantExcludedCountries = rulesService.getParticipantExcludedCountries( inttraPrincipal, 120);
        Assert.assertNotNull(participantExcludedCountries);
        Assert.assertEquals(120, participantExcludedCountries.getNetworkParticipantId());
        Assert.assertEquals(1, participantExcludedCountries.getExcludedCountries().size());
        Assert.assertEquals(2075, (int)participantExcludedCountries.getExcludedCountries().get(0));
    }

    @Test
    public void getParticipantCustomFields() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        ParticipantCustomFields participantCustomFields = rulesService.getParticipantCustomFields(inttraPrincipal, 120);
        Assert.assertNotNull(participantCustomFields);
        Assert.assertNotNull(participantCustomFields.getCustomFields());
        Assert.assertNotNull(participantCustomFields.getCustomFields().getField01());
        Assert.assertNotNull(participantCustomFields.getCustomFields().getField02());
        Assert.assertNull(participantCustomFields.getCustomFields().getField03());
        Assert.assertNull(participantCustomFields.getCustomFields().getField04());
        Assert.assertNull(participantCustomFields.getCustomFields().getField05());
        Assert.assertEquals(120, participantCustomFields.getNetworkParticipantId());
        Assert.assertEquals("CUSTOM_FIELD_001", participantCustomFields.getCustomFields().getField01().getDisplayName());
        Assert.assertEquals("CUSTOM_FIELD_002", participantCustomFields.getCustomFields().getField02().getDisplayName());

    }

    @Test
    public void getParticipantWithOutExcludedCountries() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        ParticipantExcludedCountries participantExcludedCountries = rulesService.getParticipantExcludedCountries(inttraPrincipal,121);
        Assert.assertNotNull(participantExcludedCountries);
        Assert.assertEquals(121, participantExcludedCountries.getNetworkParticipantId());
        Assert.assertNull(participantExcludedCountries.getExcludedCountries());
    }

    @Test
    public void getParticipantWithoutCustomFields() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        ParticipantCustomFields participantCustomFields = rulesService.getParticipantCustomFields(inttraPrincipal,121);
        Assert.assertNotNull(participantCustomFields);
        Assert.assertNotNull(participantCustomFields.getCustomFields());
        Assert.assertNull(participantCustomFields.getCustomFields().getField01());
        Assert.assertNull(participantCustomFields.getCustomFields().getField02());
        Assert.assertNull(participantCustomFields.getCustomFields().getField03());
        Assert.assertNull(participantCustomFields.getCustomFields().getField04());
        Assert.assertNull(participantCustomFields.getCustomFields().getField05());
    }

    @Test(expected = NotFoundException.class)
    public void getParticipantExcludedCountriesEx1() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        rulesService.getParticipantExcludedCountries(inttraPrincipal,0);
    }

    @Test(expected = NotFoundException.class)
    public void getParticipantCustomFieldsEx1() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        rulesService.getParticipantCustomFields(inttraPrincipal,0);
    }

    @Test(expected = ForbiddenException.class)
    public void getParticipantCustomFieldsEx2() {
        // CompanyAdminRole with different company
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN")).companyId(802441).firstName("admin").build());
        rulesService.getParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(), 121);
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
    public void refreshParticipantCustomFields() {
        ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(120)
                .customFields(CustomFields.builder()
                        .field01(CustomField.builder()
                                .displayName("CUSTOM_FIELD_001")
                                .build())
                        .field02(CustomField.builder()
                                .displayName("CUSTOM_FIELD_002")
                                .build())
                        .field03(CustomField.builder()
                                .displayName("CUSTOM_FIELD_003")
                                .build())
                        .build())
                .build();
        ParticipantCustomFields newCustomFields = rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(), requestCustomFields);
        Assert.assertNotNull(newCustomFields);
        Assert.assertNotNull(newCustomFields.getCustomFields());
        Assert.assertNotNull(newCustomFields.getCustomFields().getField01());
        Assert.assertNotNull(newCustomFields.getCustomFields().getField02());
        Assert.assertNotNull(newCustomFields.getCustomFields().getField03());
        Assert.assertEquals("CUSTOM_FIELD_001", newCustomFields.getCustomFields().getField01().getDisplayName());
        Assert.assertEquals("CUSTOM_FIELD_002", newCustomFields.getCustomFields().getField02().getDisplayName());
        Assert.assertEquals("CUSTOM_FIELD_003", newCustomFields.getCustomFields().getField03().getDisplayName());
    }

    @Test
    public void refreshParticipantExcludedCountriesRemoveAll() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        // No Excluded Countries in the list
        ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                .networkParticipantId(120)
                .build();
        rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(), request);
        ParticipantExcludedCountries response = rulesService.getParticipantExcludedCountries(inttraPrincipal,120);
        Assert.assertNotNull(response);
        Assert.assertEquals(120, response.getNetworkParticipantId());
        Assert.assertNull(response.getExcludedCountries());
    }

    @Test
    public void refreshParticipantCustomFieldsRemoveAll() {
        ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(120)
                .customFields(CustomFields.builder()
                        .build())
                .build();
        ParticipantCustomFields newCustomFields = rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(), requestCustomFields);
        Assert.assertNotNull(newCustomFields);
        Assert.assertNotNull(newCustomFields.getCustomFields());
        Assert.assertNull(newCustomFields.getCustomFields().getField01());
        Assert.assertNull(newCustomFields.getCustomFields().getField02());
        Assert.assertNull(newCustomFields.getCustomFields().getField03());
        Assert.assertNull(newCustomFields.getCustomFields().getField04());
        Assert.assertNull(newCustomFields.getCustomFields().getField05());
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


    @Test(expected = ForbiddenException.class)
    public void refreshParticipantCustomFieldsEx1() {
        // Network_User is not allowed
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("NETWORK_USER")).companyId(1000).firstName("admin").build());
        ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(120)
                .customFields(CustomFields.builder()
                        .field01(CustomField.builder()
                                .displayName("CUSTOM_FIELD_001")
                                .build())
                        .build())
                .build();
        rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(), requestCustomFields);
    }

    @Test(expected = ForbiddenException.class)
    public void refreshParticipantCustomFieldsEx2() {
        // CompanyAdminRole with different company
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN")).companyId(802441).firstName("admin").build());
        ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(120)
                .customFields(CustomFields.builder()
                        .field01(CustomField.builder()
                                .displayName("CUSTOM_FIELD_001")
                                .build())
                        .build())
                .build();
        rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(), requestCustomFields);
    }

    @Test(expected = ValidationException.class)
    public void refreshParticipantCustomFieldsEx3() {
        ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                .networkParticipantId(120)
                .customFields(CustomFields.builder()
                        .field01(CustomField.builder()
                                .build())
                        .build())
                .build();
        rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(), requestCustomFields);
    }

    @Test(expected = ValidationException.class)
    public void refreshParticipantCustomFieldsEx4() {
        // Missing NetworkParticipantID
        ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                .customFields(CustomFields.builder()
                        .field01(CustomField.builder()
                                .displayName("CUSTOM_FIELD_001")
                                .build())
                        .build())
                .build();
        rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(), requestCustomFields);
    }
}