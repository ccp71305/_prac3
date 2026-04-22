package com.inttra.mercury.connections.service;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.model.connectionrules.CustomField;
import com.inttra.mercury.connections.model.connectionrules.CustomFields;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRulesStatus;
import com.inttra.mercury.connections.model.connectionrules.ParticipantCustomFields;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.connections.model.connectionrules.ParticipantLOA;
import com.inttra.mercury.connections.persistence.ConnectionRuleDao;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.geography.model.CountryBasics;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.services.CountrySearchService;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.integrationprofile.service.IntegrationProfileService;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.GLVParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import jakarta.validation.ValidationException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@Category(IntegrationTest.class)
public class ConnectionRulesServiceTest extends NetworkParticipantIntegrationTestBase {

        private NetworkParticipantService networkParticipantService;
        private GeographyService geographyService;
        private ConnectionRulesService rulesService;
        private ConnectionsAuditTrailService connAuditTrailService;
        private SecurityContext securityContext;
        private ConnectionRuleDao connRulesDao;

        @Before
        public void setUp() throws Exception {
                networkParticipantService = new NetworkParticipantService(getInstance(NetworkParticipantDao.class),
                                mock(EntitlementsDao.class), mock(GLVParticipantDao.class),
                                mock(IntegrationProfileService.class), mock(AuditTrailService.class));
                geographyService = new GeographyService(mock(GeographyDao.class), mock(SubdivisionDao.class),
                                getInstance(CountryDao.class), getInstance(CountrySearchService.class),
                                mock(LocationDao.class));
                connAuditTrailService = mock(ConnectionsAuditTrailService.class);
                connRulesDao = mock(ConnectionRuleDao.class);
                rulesService = new ConnectionRulesService(networkParticipantService, geographyService,
                                connAuditTrailService, connRulesDao);
                securityContext = mock(SecurityContext.class);

                when(securityContext.getUserPrincipal())
                                .thenReturn(User.builder().roles(Collections.singleton("NETWORK_ADMIN")).companyId(1000)
                                                .firstName("admin").build());
                // Sample data created using DBMigration Test set up
        }

        @Test
        public void getParticipantExcludedCountries() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                rulesService.refreshParticipantExcludedCountries(
                                (InttraPrincipal) securityContext.getUserPrincipal(),
                                ParticipantExcludedCountries.builder()
                                                .networkParticipantId(120)
                                                .excludedCountries(Arrays.asList(2075))
                                                .build(),
                                Collections.emptyList());
                ParticipantExcludedCountries participantExcludedCountries = rulesService
                                .getParticipantExcludedCountries(inttraPrincipal, 120, Collections.emptyList());
                assertNotNull(participantExcludedCountries);
                Assert.assertEquals(120, participantExcludedCountries.getNetworkParticipantId());
                Assert.assertEquals(1, participantExcludedCountries.getExcludedCountries().size());
                Assert.assertEquals(2075, (int) participantExcludedCountries.getExcludedCountries().get(0));
        }

        @Test
        public void getParticipantCustomFields() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

                // Prep
                ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                                .networkParticipantId(120)
                                .customFields(CustomFields.builder()
                                                .field01(CustomField.builder()
                                                                .displayName("CUSTOM_FIELD_001")
                                                                .build())
                                                .field02(CustomField.builder()
                                                                .displayName("CUSTOM_FIELD_002")
                                                                .build())
                                                .build())
                                .build();
                rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(),
                                requestCustomFields, Collections.emptyList());

                ParticipantCustomFields participantCustomFields = rulesService
                                .getParticipantCustomFields(inttraPrincipal, 120, Collections.emptyList());
                assertNotNull(participantCustomFields);
                assertNotNull(participantCustomFields.getCustomFields());
                assertNotNull(participantCustomFields.getCustomFields().getField01());
                assertNotNull(participantCustomFields.getCustomFields().getField02());
                Assert.assertNull(participantCustomFields.getCustomFields().getField03());
                Assert.assertNull(participantCustomFields.getCustomFields().getField04());
                Assert.assertNull(participantCustomFields.getCustomFields().getField05());
                Assert.assertEquals(120, participantCustomFields.getNetworkParticipantId());
                Assert.assertEquals("CUSTOM_FIELD_001",
                                participantCustomFields.getCustomFields().getField01().getDisplayName());
                Assert.assertEquals("CUSTOM_FIELD_002",
                                participantCustomFields.getCustomFields().getField02().getDisplayName());

        }

        @Test
        public void getParticipantWithOutExcludedCountries() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                ParticipantExcludedCountries participantExcludedCountries = rulesService
                                .getParticipantExcludedCountries(inttraPrincipal, 121, Collections.emptyList());
                assertNotNull(participantExcludedCountries);
                Assert.assertEquals(121, participantExcludedCountries.getNetworkParticipantId());
                Assert.assertNull(participantExcludedCountries.getExcludedCountries());
        }

        @Test
        public void getParticipantWithoutCustomFields() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                ParticipantCustomFields participantCustomFields = rulesService
                                .getParticipantCustomFields(inttraPrincipal, 121, Collections.emptyList());
                assertNotNull(participantCustomFields);
                assertNotNull(participantCustomFields.getCustomFields());
                Assert.assertNull(participantCustomFields.getCustomFields().getField01());
                Assert.assertNull(participantCustomFields.getCustomFields().getField02());
                Assert.assertNull(participantCustomFields.getCustomFields().getField03());
                Assert.assertNull(participantCustomFields.getCustomFields().getField04());
                Assert.assertNull(participantCustomFields.getCustomFields().getField05());
        }

        @Test(expected = NotFoundException.class)
        public void getParticipantExcludedCountriesEx1() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                rulesService.getParticipantExcludedCountries(inttraPrincipal, 0, Collections.emptyList());
        }

        @Test(expected = NotFoundException.class)
        public void getParticipantCustomFieldsEx1() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                rulesService.getParticipantCustomFields(inttraPrincipal, 0, Collections.emptyList());
        }

        @Test(expected = ForbiddenException.class)
        public void getParticipantCustomFieldsEx2() {
                // CompanyAdminRole with different company
                when(securityContext.getUserPrincipal())
                                .thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN"))
                                                .companyId(802441).firstName("admin").build());
                rulesService.getParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(), 121,
                                Collections.emptyList());
        }

        @Test
        public void refreshParticipantExcludedCountries() {
                ParticipantExcludedCountries participantExcludedCountries = rulesService
                                .refreshParticipantExcludedCountries(
                                                (InttraPrincipal) securityContext.getUserPrincipal(),
                                                ParticipantExcludedCountries.builder()
                                                                .networkParticipantId(120)
                                                                .excludedCountries(Arrays.asList(2075, 1947))
                                                                .build(),
                                                Collections.emptyList());
                assertNotNull(participantExcludedCountries);
                Assert.assertEquals(120, participantExcludedCountries.getNetworkParticipantId());
                Assert.assertEquals(2, participantExcludedCountries.getExcludedCountries().size());
                Assert.assertTrue(CollectionSupport.collectionHas(participantExcludedCountries.getExcludedCountries(),
                                2075));
                Assert.assertTrue(CollectionSupport.collectionHas(participantExcludedCountries.getExcludedCountries(),
                                1947));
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
                ParticipantCustomFields newCustomFields = rulesService.refreshParticipantCustomFields(
                                (InttraPrincipal) securityContext.getUserPrincipal(), requestCustomFields,
                                Collections.emptyList());
                assertNotNull(newCustomFields);
                assertNotNull(newCustomFields.getCustomFields());
                assertNotNull(newCustomFields.getCustomFields().getField01());
                assertNotNull(newCustomFields.getCustomFields().getField02());
                assertNotNull(newCustomFields.getCustomFields().getField03());
                Assert.assertEquals("CUSTOM_FIELD_001",
                                newCustomFields.getCustomFields().getField01().getDisplayName());
                Assert.assertEquals("CUSTOM_FIELD_002",
                                newCustomFields.getCustomFields().getField02().getDisplayName());
                Assert.assertEquals("CUSTOM_FIELD_003",
                                newCustomFields.getCustomFields().getField03().getDisplayName());
        }

        @Test
        public void refreshParticipantExcludedCountriesRemoveAll() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                // No Excluded Countries in the list
                ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                                .networkParticipantId(120)
                                .build();
                rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(),
                                request, Collections.emptyList());
                ParticipantExcludedCountries response = rulesService.getParticipantExcludedCountries(inttraPrincipal,
                                120, Collections.emptyList());
                assertNotNull(response);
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
                ParticipantCustomFields newCustomFields = rulesService.refreshParticipantCustomFields(
                                (InttraPrincipal) securityContext.getUserPrincipal(), requestCustomFields,
                                Collections.emptyList());
                assertNotNull(newCustomFields);
                assertNotNull(newCustomFields.getCustomFields());
                Assert.assertNull(newCustomFields.getCustomFields().getField01());
                Assert.assertNull(newCustomFields.getCustomFields().getField02());
                Assert.assertNull(newCustomFields.getCustomFields().getField03());
                Assert.assertNull(newCustomFields.getCustomFields().getField04());
                Assert.assertNull(newCustomFields.getCustomFields().getField05());
        }

        @Test
        public void getLOAEnabledAttribute() {
                ParticipantLOA participantLOA = rulesService
                                .getParticipantLOA((InttraPrincipal) securityContext.getUserPrincipal(), 120);
                assertNotNull(participantLOA);
                Assert.assertEquals(120, participantLOA.getNetworkParticipantId());
                Assert.assertTrue(participantLOA.isLoaRequired());
                Assert.assertTrue(participantLOA.isLoaRequirementsDefined());
                Assert.assertEquals("8b4508d6-2492-11ed-861d-0242ac120002", participantLOA.getAuditTrailId());
        }

        @Test
        public void getLOAEnabledAttributeNotSet() {
                ParticipantLOA participantLOA = rulesService
                                .getParticipantLOA((InttraPrincipal) securityContext.getUserPrincipal(), 121);
                assertNotNull(participantLOA);
                Assert.assertEquals(121, participantLOA.getNetworkParticipantId());
                Assert.assertFalse(participantLOA.isLoaRequired());
                Assert.assertFalse(participantLOA.isLoaRequirementsDefined());
                Assert.assertNull(participantLOA.getAuditTrailId());
        }

        @Test
        public void setLOA() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                when(connAuditTrailService.save(eq(inttraPrincipal), eq(Feature.LOA_UPDATES), any(List.class)))
                                .thenReturn(ConnectionsAuditTrail.builder()
                                                .auditTrailId("8b4508d6-2492-11ed-861d-0242ac120002").build());
                ParticipantLOA participantLOA = rulesService.setParticipantLOA(inttraPrincipal,
                                ParticipantLOA.builder().networkParticipantId(121).loaRequired(true).build(),
                                Collections.emptyList());
                assertNotNull(participantLOA);
                Assert.assertEquals(121, participantLOA.getNetworkParticipantId());
                Assert.assertTrue(participantLOA.isLoaRequired());
                Assert.assertTrue(participantLOA.isLoaRequirementsDefined());
                Assert.assertEquals("8b4508d6-2492-11ed-861d-0242ac120002", participantLOA.getAuditTrailId());
        }

        @Test
        public void getConnectionRulesAttributes() {
                ParticipantConnectionRulesStatus connectionRulesStatus = rulesService
                                .getParticipantConnectionRulesStatus(
                                                (InttraPrincipal) securityContext.getUserPrincipal(), 120,
                                                Collections.emptyList());
                assertNotNull(connectionRulesStatus);
                Assert.assertEquals(120, connectionRulesStatus.getNetworkParticipantId());
                Assert.assertTrue(connectionRulesStatus.isStatus());
                Assert.assertTrue(connectionRulesStatus.isStatusDefined());
                Assert.assertEquals("725b89ee-2492-11ed-861d-0242ac120002", connectionRulesStatus.getAuditTrailId());
        }

        @Test
        public void getConnectionRulesAttributesNotFound() {
                ParticipantConnectionRulesStatus connectionRulesStatus = rulesService
                                .getParticipantConnectionRulesStatus(
                                                (InttraPrincipal) securityContext.getUserPrincipal(), 123,
                                                Collections.emptyList());
                assertNotNull(connectionRulesStatus);
                Assert.assertEquals(123, connectionRulesStatus.getNetworkParticipantId());
                Assert.assertTrue(connectionRulesStatus.isStatus());
                Assert.assertFalse(connectionRulesStatus.isStatusDefined());
                Assert.assertNull(connectionRulesStatus.getAuditTrailId());
        }

        @Test
        public void setConnectionRulesStatus() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                when(connAuditTrailService.save(eq(inttraPrincipal), eq(Feature.ENABLE_CONNECTION_RULE),
                                any(List.class)))
                                .thenReturn(ConnectionsAuditTrail.builder()
                                                .auditTrailId("725b89ee-2492-11ed-861d-0242ac120002").build());
                ParticipantConnectionRulesStatus connectionRulesStatus = rulesService
                                .setParticipantConnectionRulesStatus(inttraPrincipal,
                                                ParticipantConnectionRulesStatus.builder().networkParticipantId(121)
                                                                .status(true).build(),
                                                Collections.emptyList());
                assertNotNull(connectionRulesStatus);
                Assert.assertEquals(121, connectionRulesStatus.getNetworkParticipantId());
                Assert.assertTrue(connectionRulesStatus.isStatus());
                Assert.assertTrue(connectionRulesStatus.isStatusDefined());
                Assert.assertEquals("725b89ee-2492-11ed-861d-0242ac120002", connectionRulesStatus.getAuditTrailId());

        }

        @Test(expected = ForbiddenException.class)
        public void refreshParticipantExcludedCountriesEx1() {
                // Network_User is not allowed
                when(securityContext.getUserPrincipal())
                                .thenReturn(User.builder().roles(Collections.singleton("NETWORK_USER")).companyId(1000)
                                                .firstName("admin").build());
                ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                                .networkParticipantId(120)
                                .excludedCountries(Arrays.asList(2075, 1947))
                                .build();
                rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(),
                                request, Collections.emptyList());
        }

        @Test(expected = ForbiddenException.class)
        public void refreshParticipantExcludedCountriesEx2() {
                // CompanyAdminRole with different company
                when(securityContext.getUserPrincipal())
                                .thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN"))
                                                .companyId(802441).firstName("admin").build());
                ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                                .networkParticipantId(120)
                                .excludedCountries(Arrays.asList(2075, 1947))
                                .build();
                rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(),
                                request, Collections.emptyList());
        }

        @Test(expected = NotFoundException.class)
        public void refreshParticipantExcludedCountriesEx3() {
                ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                                .networkParticipantId(120)
                                .excludedCountries(Arrays.asList(2075, 1947, 9999999)) // Invalid countryId
                                .build();
                rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(),
                                request, Collections.emptyList());
        }

        @Test(expected = ValidationException.class)
        public void refreshParticipantExcludedCountriesEx4() {
                // Missing NetworkParticipantID
                ParticipantExcludedCountries request = ParticipantExcludedCountries.builder()
                                .excludedCountries(Arrays.asList(2075, 1947))
                                .build();
                rulesService.refreshParticipantExcludedCountries((InttraPrincipal) securityContext.getUserPrincipal(),
                                request, Collections.emptyList());
        }

        @Test(expected = ForbiddenException.class)
        public void refreshParticipantCustomFieldsEx1() {
                // Network_User is not allowed
                when(securityContext.getUserPrincipal())
                                .thenReturn(User.builder().roles(Collections.singleton("NETWORK_USER")).companyId(1000)
                                                .firstName("admin").build());
                ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                                .networkParticipantId(120)
                                .customFields(CustomFields.builder()
                                                .field01(CustomField.builder()
                                                                .displayName("CUSTOM_FIELD_001")
                                                                .build())
                                                .build())
                                .build();
                rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(),
                                requestCustomFields, Collections.emptyList());
        }

        @Test(expected = ForbiddenException.class)
        public void refreshParticipantCustomFieldsEx2() {
                // CompanyAdminRole with different company
                when(securityContext.getUserPrincipal())
                                .thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN"))
                                                .companyId(802441).firstName("admin").build());
                ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                                .networkParticipantId(120)
                                .customFields(CustomFields.builder()
                                                .field01(CustomField.builder()
                                                                .displayName("CUSTOM_FIELD_001")
                                                                .build())
                                                .build())
                                .build();
                rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(),
                                requestCustomFields, Collections.emptyList());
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
                rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(),
                                requestCustomFields, Collections.emptyList());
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
                rulesService.refreshParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(),
                                requestCustomFields, Collections.emptyList());
        }

        @Test
        public void getParticipantMasterFields() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

                // refresh Custom Fields
                ParticipantCustomFields requestCustomFields = ParticipantCustomFields.builder()
                                .networkParticipantId(120)
                                .customFields(CustomFields.builder()
                                                .field01(CustomField.builder()
                                                                .displayName("Duns Number")
                                                                .build())
                                                .field02(CustomField.builder()
                                                                .displayName("Party Alias Name")
                                                                .build())
                                                .field03(CustomField.builder()
                                                                .displayName("Tax year")
                                                                .build())
                                                .build())
                                .build();
                rulesService.refreshParticipantCustomFields(inttraPrincipal, requestCustomFields,
                                Collections.emptyList());

                List<DataField> dataFieldList = rulesService.getParticipantMasterDataFields(inttraPrincipal, 120,
                                Collections.emptyList());
                assertNotNull(dataFieldList);
                assertEquals(8, dataFieldList.size());
                assertEquals(5, dataFieldList.stream()
                                .filter(field -> DataFieldType.Static.equals(field.getFieldType())).count());
                assertEquals(3, dataFieldList.stream()
                                .filter(field -> DataFieldType.Custom.equals(field.getFieldType())).count());
        }

        @Test
        public void getParticipantMasterFieldsWithNoCustomFields() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                List<DataField> dataFieldList = rulesService.getParticipantMasterDataFields(inttraPrincipal, 123,
                                Collections.emptyList());
                assertNotNull(dataFieldList);
                assertEquals(5, dataFieldList.size());
                assertEquals(5, dataFieldList.stream()
                                .filter(field -> DataFieldType.Static.equals(field.getFieldType())).count());
                assertEquals(0, dataFieldList.stream()
                                .filter(field -> DataFieldType.Custom.equals(field.getFieldType())).count());
        }

        @Test
        public void searchCountries() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

                // Refresh list to add UnitedStates to the excluded country list
                rulesService.refreshParticipantExcludedCountries(inttraPrincipal, ParticipantExcludedCountries.builder()
                                .networkParticipantId(120)
                                .excludedCountries(Arrays.asList(2075))
                                .build(), Collections.emptyList());

                // Search for United States
                List<CountryBasics> countryList = rulesService.getCountries(inttraPrincipal, 120, null,
                                Collections.emptyList());
                assertNotNull(countryList);
                assertFalse(countryList.stream().anyMatch(country -> country.getId() == 2075));

                // Refresh to remove all the countries from the exclusion list.
                rulesService.refreshParticipantExcludedCountries(inttraPrincipal, ParticipantExcludedCountries.builder()
                                .networkParticipantId(120)
                                .excludedCountries(Collections.emptyList())
                                .build(), Collections.emptyList());

                countryList = rulesService.getCountries(inttraPrincipal, 120, null, Collections.emptyList());
                assertNotNull(countryList);
                assertTrue(countryList.stream().anyMatch(country -> country.getId() == 2075));
        }

        @Test
        public void getParticipantConnectionRules() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

                ConnectionRule connRule1 = getTestConnectionRule(120);
                connRule1.setRuleId(UUID.randomUUID().toString());

                ConnectionRule connRule2 = getTestConnectionRule(120);
                connRule2.setRuleId(UUID.randomUUID().toString());

                when(connRulesDao.find(eq(120), eq(null), eq(true))).thenReturn(Arrays.asList(connRule1, connRule2));
                List<ConnectionRule> connectionRuleList = rulesService.getParticipantConnectionRules(inttraPrincipal,
                                120, null, true, Collections.emptyList());
                Assert.assertNotNull(connectionRuleList);
                Assert.assertEquals(2, connectionRuleList.size());
        }

        @Test
        public void getParticipantRule() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                String ruleId = UUID.randomUUID().toString();
                ConnectionRule connRule1 = getTestConnectionRule(120);
                connRule1.setRuleId(ruleId);

                when(connRulesDao.findByRuleId(eq(ruleId))).thenReturn(Optional.of(connRule1));
                ConnectionRule connectionRuleResult = rulesService.getConnectionRuleById(inttraPrincipal, 120, ruleId,
                                Collections.emptyList());
                assertNotNull(connectionRuleResult);
                assertEquals(ruleId, connectionRuleResult.getRuleId());
        }

        @Test
        public void createConnectionRule() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                String ruleId = UUID.randomUUID().toString();
                ConnectionRule connRule1 = getTestConnectionRule(120);
                connRule1.setRuleId(ruleId);

                when((connRulesDao.findByRuleId(eq(ruleId)))).thenReturn(Optional.empty());
                when(connRulesDao.add(any(ConnectionRule.class))).thenReturn(connRule1);
                when(connAuditTrailService.save(eq(inttraPrincipal), eq(Feature.CONNECTION_RULE_UPDATES),
                                any(List.class)))
                                .thenReturn(ConnectionsAuditTrail.builder().auditTrailId(UUID.randomUUID().toString())
                                                .build());

                ConnectionRule connectionRuleResult = rulesService.upsertConnectionRule(inttraPrincipal, 120,
                                getTestConnectionRule(120), Collections.emptyList());
                assertNotNull(connectionRuleResult);
                assertEquals(ruleId, connectionRuleResult.getRuleId());

                verify(connRulesDao, times(1)).find(eq(120));
                verify(connRulesDao, times(1)).add(any(ConnectionRule.class));
                verify(connAuditTrailService, times(1)).save(any(InttraPrincipal.class), any(Feature.class),
                                any(List.class));
                verifyNoInteractions(connRulesDao, connAuditTrailService);
        }

        @Test
        public void testRefreshExcludedCountryWithConnectionRuleValidation_UpdateConnectionRule() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                String ruleId = UUID.randomUUID().toString();
                String auditTrailId = UUID.randomUUID().toString();
                ConnectionRule connRule1 = getTestConnectionRule(122);
                connRule1.setRuleId(ruleId);
                connRule1.setAuditTrailId(auditTrailId);
                connRule1.setCountriesWhereRulesApplied(Arrays.asList(ConnectionRuleCountry.builder().id(1947).build(),
                                ConnectionRuleCountry.builder().id(2075).build()));

                when(connRulesDao.findByRuleId(ruleId)).thenReturn(Optional.of(connRule1));
                when(connRulesDao.find(122)).thenReturn(Arrays.asList(connRule1));
                when(connRulesDao.update(any(ConnectionRule.class))).thenAnswer(new Answer<Object>() {
                        @Override
                        public Object answer(InvocationOnMock invocation) throws Throwable {
                                ConnectionRule connectionRuleToUpdate = invocation.getArgument(0);
                                Assert.assertNotNull(connectionRuleToUpdate);
                                Assert.assertNotNull(connectionRuleToUpdate.getCountriesWhereRulesApplied());
                                Assert.assertEquals(1, connectionRuleToUpdate.getCountriesWhereRulesApplied().size());
                                return null;
                        }
                });
                when(connAuditTrailService.save(anyString(), any(InttraPrincipal.class),
                                eq(Feature.CONNECTION_RULE_UPDATES), any(List.class)))
                                .thenReturn(ConnectionsAuditTrail.builder().auditTrailId(auditTrailId).build());

                ParticipantExcludedCountries participantExcludedCountries = rulesService
                                .refreshParticipantExcludedCountries(
                                                (InttraPrincipal) securityContext.getUserPrincipal(),
                                                ParticipantExcludedCountries.builder()
                                                                .networkParticipantId(122)
                                                                .excludedCountries(Arrays.asList(2075))
                                                                .build(),
                                                Collections.emptyList());
                assertNotNull(participantExcludedCountries);
                Assert.assertEquals(122, participantExcludedCountries.getNetworkParticipantId());
                Assert.assertEquals(1, participantExcludedCountries.getExcludedCountries().size());
                Assert.assertTrue(CollectionSupport.collectionHas(participantExcludedCountries.getExcludedCountries(),
                                2075));

                verify(connRulesDao, times(1)).findByRuleId(eq(ruleId));
                verify(connRulesDao, times(2)).find(eq(122));
                verify(connRulesDao, times(1)).update(any(ConnectionRule.class));
                verify(connAuditTrailService, times(1)).save(anyString(), eq(inttraPrincipal), any(Feature.class),
                                anyList());
                verifyNoMoreInteractions(connRulesDao, connAuditTrailService);
        }

        @Test
        public void testRefreshExcludedCountryWithConnectionRuleValidation_DeleteConnectionRule() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                String ruleId = UUID.randomUUID().toString();
                String auditTrailId = UUID.randomUUID().toString();
                ConnectionRule connRule1 = getTestConnectionRule(122);
                connRule1.setRuleId(ruleId);
                connRule1.setAuditTrailId(auditTrailId);
                connRule1.setCountriesWhereRulesApplied(Arrays.asList(ConnectionRuleCountry.builder().id(1947).build(),
                                ConnectionRuleCountry.builder().id(2075).build()));

                when(connRulesDao.findByRuleId(ruleId)).thenReturn(Optional.of(connRule1));
                when(connRulesDao.find(122)).thenReturn(Arrays.asList(connRule1));
                when(connRulesDao.update(any(ConnectionRule.class))).thenAnswer(new Answer<Object>() {
                        @Override
                        public Object answer(InvocationOnMock invocation) throws Throwable {
                                ConnectionRule connectionRuleToUpdate = invocation.getArgument(0);
                                Assert.assertNotNull(connectionRuleToUpdate);
                                Assert.assertNotNull(connectionRuleToUpdate.getCountriesWhereRulesApplied());
                                Assert.assertEquals(1, connectionRuleToUpdate.getCountriesWhereRulesApplied().size());
                                return null;
                        }
                });
                when(connAuditTrailService.save(anyString(), any(InttraPrincipal.class),
                                eq(Feature.CONNECTION_RULE_UPDATES), any(List.class)))
                                .thenReturn(ConnectionsAuditTrail.builder().auditTrailId(auditTrailId).build());

                ParticipantExcludedCountries participantExcludedCountries = rulesService
                                .refreshParticipantExcludedCountries(inttraPrincipal,
                                                ParticipantExcludedCountries.builder()
                                                                .networkParticipantId(122)
                                                                .excludedCountries(Arrays.asList(2075, 1947))
                                                                .build(),
                                                Collections.emptyList());
                assertNotNull(participantExcludedCountries);
                Assert.assertEquals(122, participantExcludedCountries.getNetworkParticipantId());
                Assert.assertEquals(2, participantExcludedCountries.getExcludedCountries().size());
                Assert.assertTrue(CollectionSupport.collectionHas(participantExcludedCountries.getExcludedCountries(),
                                2075));
                Assert.assertTrue(CollectionSupport.collectionHas(participantExcludedCountries.getExcludedCountries(),
                                1947));

                verify(connRulesDao, times(1)).findByRuleId(eq(ruleId));
                verify(connRulesDao, times(1)).find(eq(122));
                verify(connRulesDao, times(1)).deleteConnectionRule(eq(ruleId));
                verifyNoMoreInteractions(connRulesDao, connAuditTrailService);
        }

        @Test
        public void testDeleteConnectionRule() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                String ruleId = UUID.randomUUID().toString();
                ConnectionRule connRule1 = getTestConnectionRule(120);
                connRule1.setRuleId(ruleId);

                when((connRulesDao.findByRuleId(eq(ruleId)))).thenReturn(Optional.empty());
                when(connRulesDao.add(any(ConnectionRule.class))).thenReturn(connRule1);
                when(connAuditTrailService.save(eq(inttraPrincipal), eq(Feature.CONNECTION_RULE_UPDATES),
                                any(List.class)))
                                .thenReturn(ConnectionsAuditTrail.builder().auditTrailId(UUID.randomUUID().toString())
                                                .build());

                ConnectionRule connectionRuleResult = rulesService.upsertConnectionRule(inttraPrincipal, 120,
                                getTestConnectionRule(120), Collections.emptyList());
                assertNotNull(connectionRuleResult);
                when((connRulesDao.findByRuleId(eq(ruleId)))).thenReturn(Optional.of(connectionRuleResult));
                rulesService.deleteConnectionRule(inttraPrincipal, 120, connectionRuleResult.getRuleId(),
                                Collections.emptyList());
                verify(connRulesDao, times(1)).find(eq(120));
                verify(connRulesDao, times(1)).add(any(ConnectionRule.class));
                verify(connAuditTrailService, times(1)).save(any(InttraPrincipal.class), any(Feature.class),
                                any(List.class));
                verify(connRulesDao, times(1)).deleteConnectionRule(eq(connectionRuleResult.getRuleId()));
                verify(connRulesDao, times(1)).findByRuleId(eq(ruleId));
                verifyNoInteractions(connRulesDao, connAuditTrailService);

        }

        @Test
        public void updateConnectionRule() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                ConnectionRule connRule1 = getTestConnectionRule(120);
                connRule1.setRuleId(UUID.randomUUID().toString());

                when((connRulesDao.findByRuleId(eq(connRule1.getRuleId())))).thenReturn(Optional.of(connRule1));
                when(connRulesDao.update(any(ConnectionRule.class))).thenReturn(connRule1);
                when(connAuditTrailService.save(eq(inttraPrincipal), eq(Feature.CONNECTION_RULE_UPDATES),
                                any(List.class)))
                                .thenReturn(ConnectionsAuditTrail.builder().auditTrailId(UUID.randomUUID().toString())
                                                .build());

                ConnectionRule connectionRuleResult = rulesService.upsertConnectionRule(inttraPrincipal, 120, connRule1,
                                Collections.emptyList());
                assertNotNull(connectionRuleResult);

                verify(connRulesDao, times(1)).find(eq(120));
                verify(connRulesDao, times(1)).findByRuleId(eq(connRule1.getRuleId()));
                verify(connRulesDao, times(1)).update(any(ConnectionRule.class));
                verify(connAuditTrailService, times(1)).save(any(InttraPrincipal.class), any(Feature.class),
                                any(List.class));
                verifyNoInteractions(connRulesDao, connAuditTrailService);
        }

        @Test(expected = IllegalArgumentException.class)
        public void testConnectionRuleNotificationValidation1() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                ConnectionRule connRule1 = getTestConnectionRule(120);
                connRule1.setNotificationEmailAddresses(Collections.emptyList());
                connRule1.setSendNotificationForNewRequests(true);
                rulesService.upsertConnectionRule(inttraPrincipal, 120, connRule1, Collections.emptyList());

        }

        @Test(expected = IllegalArgumentException.class)
        public void testConnectionRuleNotificationValidation2() {
                InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
                ConnectionRule connRule1 = getTestConnectionRule(120);
                connRule1.setNotificationEmailAddresses(Arrays.asList("a", "b@c"));
                connRule1.setSendNotificationForNewRequests(true);
                rulesService.upsertConnectionRule(inttraPrincipal, 120, connRule1, Collections.emptyList());
        }

        private ConnectionRule getTestConnectionRule(int networkParticipantId) {
                List<DataField> dataFieldList = new ArrayList<>();
                dataFieldList.addAll(DataField.getDefaultDataFieldsForSelection());
                dataFieldList.addAll(rulesService
                                .getParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(),
                                                networkParticipantId, Collections.emptyList())
                                .getDefinedDataFieldList());

                return ConnectionRule.builder()
                                .ruleName("Test Rule Name " + String.valueOf(new Random().nextLong()))
                                .networkParticipantId(networkParticipantId)
                                .fields(dataFieldList)
                                .countriesWhereRulesApplied(Arrays.asList(ConnectionRuleCountry.builder().id(2075)
                                                .name("UNITED STATES").code("US").build()))
                                .sendNotificationForNewRequests(true)
                                .notificationEmailAddresses(Arrays.asList("test1@test.com", "test2@test.com"))
                                .active(true)
                                .build();
        }
}