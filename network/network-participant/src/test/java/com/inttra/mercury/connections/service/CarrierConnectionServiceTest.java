package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequests;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.ServiceModule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRuleCountry;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldRequiredType;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.connections.paymentproviders.PaymentProviderFactoryService;
import com.inttra.mercury.connections.paymentproviders.paycargo.StubbedPaymentProvider;
import com.inttra.mercury.connections.persistence.CarrierConnectionDao;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.connections.persistence.ConnectionRuleDao;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.services.CountrySearchService;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.integrationprofile.service.IntegrationProfileService;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.GLVParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.service.Utils.addCarrierCommentsDataFieldToConnectionRequest;
import static com.inttra.mercury.connections.service.Utils.addCompanyAliasDataFieldToConnectionRequest;
import static com.inttra.mercury.connections.service.Utils.addSharedAliasDataFieldToConnectionRequest;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
@Category(IntegrationTest.class)
public class CarrierConnectionServiceTest extends NetworkParticipantIntegrationTestBase {

    private NetworkParticipantService networkParticipantService;
    private ConnectionRulesService connRulesService;
    private ConnectionInttraRepository connInttraDao;
    private CarrierConnectionDao carrierConnectionDao;
    private GeographyService geographyService;
    private SecurityContext securityContext;
    private CarrierConnectionService carrierConnectionService;
    private ConnectionsAuditTrailService connectionsAuditTrailService;
    private EmailSender emailSender;
    private PaymentProviderFactoryService paymentProviderFactoryService;
    private PaymentProvider paymentProvider;
    private int loaId;

    @Before
    public void setUp() throws Exception {
        networkParticipantService = new NetworkParticipantService(getInstance(NetworkParticipantDao.class),
                mock(EntitlementsDao.class), mock(GLVParticipantDao.class), mock(IntegrationProfileService.class),
                mock(AuditTrailService.class));
        geographyService = new GeographyService(mock(GeographyDao.class), mock(SubdivisionDao.class),
                getInstance(CountryDao.class), getInstance(CountrySearchService.class), mock(LocationDao.class));
        connectionsAuditTrailService = mock(ConnectionsAuditTrailService.class);
        connRulesService = new ConnectionRulesService(networkParticipantService, geographyService,
                connectionsAuditTrailService, getInstance(ConnectionRuleDao.class));
        connInttraDao = mock(ConnectionInttraRepository.class);
        carrierConnectionDao = getInstance(CarrierConnectionDao.class);
        emailSender = mock(EmailSender.class);
        paymentProvider = mock(StubbedPaymentProvider.class);
        paymentProviderFactoryService = new PaymentProviderFactoryService(Collections.singleton(paymentProvider));
        carrierConnectionService = new CarrierConnectionService(networkParticipantService, connInttraDao,
                connRulesService, carrierConnectionDao, geographyService, connectionsAuditTrailService, emailSender,
                paymentProviderFactoryService);

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("NETWORK_ADMIN"))
                .companyId(1000).firstName("admin").networkParticipantId(119).build());
        when(connectionsAuditTrailService.save(any(InttraPrincipal.class), any(Feature.class), any(List.class)))
                .thenReturn(ConnectionsAuditTrail.builder().auditTrailId(UUID.randomUUID().toString()).build());
        when(connectionsAuditTrailService.save(anyString(), any(InttraPrincipal.class), any(Feature.class),
                any(List.class)))
                .thenReturn(ConnectionsAuditTrail.builder().auditTrailId(UUID.randomUUID().toString()).build());
        LOAFile loaFile = carrierConnectionDao.addLoaFile(LOAFile.builder()
                .file("Test File".getBytes())
                .fileName("TestFile.json")
                .build());
        loaId = loaFile.getId();
    }

    @Test
    public void getAvailableCarriers() {
        int customerNetworkParticipantId = 200;
        int testCarrierNetworkParticipantId = 199;
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN")).companyId(802441)
                        .firstName("admin").networkParticipantId(200).build());
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        List<NetworkParticipant> availableCarriers = carrierConnectionService.getAvailableCarriers(inttraPrincipal,
                customerNetworkParticipantId);
        Assert.assertNotNull(availableCarriers);
        Assert.assertFalse(availableCarriers.isEmpty());
        Assert.assertTrue(availableCarriers.stream().anyMatch(np -> np.getId() == testCarrierNetworkParticipantId));
    }

    @Test
    public void getAvailableCarriersByParentForItself() {
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN")).companyId(802443)
                        .firstName("admin").networkParticipantId(202).build());
        int customerNetworkParticipantId = 202;
        int testCarrierNetworkParticipantId = 199;
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        List<NetworkParticipant> availableCarriers = carrierConnectionService.getAvailableCarriers(inttraPrincipal,
                customerNetworkParticipantId);
        Assert.assertNotNull(availableCarriers);
        Assert.assertFalse(availableCarriers.isEmpty());
        Assert.assertTrue(availableCarriers.stream().anyMatch(np -> np.getId() == testCarrierNetworkParticipantId));
    }

    @Test
    public void getAvailableCarriersByParentForChildCompany() {
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN")).companyId(802443)
                        .firstName("admin").networkParticipantId(202).build());
        int customerNetworkParticipantId = 203;
        int testCarrierNetworkParticipantId = 199;
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        List<NetworkParticipant> availableCarriers = carrierConnectionService.getAvailableCarriers(inttraPrincipal,
                customerNetworkParticipantId);
        Assert.assertNotNull(availableCarriers);
        Assert.assertFalse(availableCarriers.isEmpty());
        Assert.assertTrue(availableCarriers.stream().anyMatch(np -> np.getId() == testCarrierNetworkParticipantId));
    }

    @Test
    public void getAvailableCarriersExcludedCountryMatching() {
        int customerNetworkParticipantId = 200;
        int testCarrierNetworkParticipantId = 120;

        // set up exclusion country as Carrier User.
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN")).companyId(800000)
                        .firstName("admin").networkParticipantId(120).build());
        refreshCountryExclusion((InttraPrincipal) securityContext.getUserPrincipal(), testCarrierNetworkParticipantId,
                Arrays.asList(1947)); // Add India as excluded country -> customer reg country = INDIA

        // Login as Customer User
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN")).companyId(802441)
                        .firstName("admin").networkParticipantId(200).build());
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        List<NetworkParticipant> availableCarriers = carrierConnectionService.getAvailableCarriers(inttraPrincipal,
                customerNetworkParticipantId);
        Assert.assertNotNull(availableCarriers);
        Assert.assertFalse(availableCarriers.isEmpty());
        // Test carrier is excluded as it matches the customer registered country
        Assert.assertFalse(availableCarriers.stream().anyMatch(np -> np.getId() == testCarrierNetworkParticipantId));
    }

    @Test
    public void getModules() {
        int customerNetworkParticipantId = 200;
        int testCarrierNetworkParticipantId = 120;
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(connInttraDao.getServiceCode(eq(802441), eq(800000))).thenReturn(Arrays.asList("BOOKING", "TRACK"));
        List<ServiceModule> serviceModuleList = carrierConnectionService.getModules(inttraPrincipal,
                customerNetworkParticipantId, testCarrierNetworkParticipantId);
        Assert.assertNotNull(serviceModuleList);
        Assert.assertEquals(5, serviceModuleList.size());
        Assert.assertTrue(serviceModuleList.stream().anyMatch(
                serviceModule -> ModuleType.Booking.equals(serviceModule.getModule()) && serviceModule.isEnabled()));
        Assert.assertTrue(serviceModuleList.stream()
                .anyMatch(serviceModule -> ModuleType.ContainerEvent.equals(serviceModule.getModule())
                        && serviceModule.isEnabled()));
        Assert.assertTrue(serviceModuleList.stream()
                .anyMatch(serviceModule -> ModuleType.ShippingInstruction.equals(serviceModule.getModule())
                        && !serviceModule.isEnabled()));
        Assert.assertTrue(serviceModuleList.stream().anyMatch(
                serviceModule -> ModuleType.WebBL.equals(serviceModule.getModule()) && !serviceModule.isEnabled()));
        Assert.assertTrue(serviceModuleList.stream().anyMatch(
                serviceModule -> ModuleType.eInvoice.equals(serviceModule.getModule()) && !serviceModule.isEnabled()));
    }

    @Test
    public void getModulesNoSubscription() {
        int customerNetworkParticipantId = 200;
        int testCarrierNetworkParticipantId = 120;
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(connInttraDao.getServiceCode(eq(802441), eq(800000))).thenReturn(Collections.emptyList());
        List<ServiceModule> serviceModuleList = carrierConnectionService.getModules(inttraPrincipal,
                customerNetworkParticipantId, testCarrierNetworkParticipantId);
        Assert.assertNotNull(serviceModuleList);
        Assert.assertEquals(5, serviceModuleList.size());
        Assert.assertFalse(serviceModuleList.stream().anyMatch(serviceModule -> serviceModule.isEnabled()));

    }

    @Test
    public void getDataFields() {
        int customerNetworkParticipantId = 200;
        int testCarrierNetworkParticipantId = 120;
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        // set connection Rule
        when(connectionsAuditTrailService.save(eq(inttraPrincipal), eq(Feature.CONNECTION_RULE_UPDATES),
                any(List.class)))
                .thenReturn(ConnectionsAuditTrail.builder().auditTrailId(UUID.randomUUID().toString()).build());
        refreshCountryExclusion(inttraPrincipal, testCarrierNetworkParticipantId, Collections.emptyList()); // No
                                                                                                            // exclusion
                                                                                                            // list
        ConnectionRule connectionRule1 = getTestConnectionRule(120);
        connRulesService.upsertConnectionRule(inttraPrincipal, testCarrierNetworkParticipantId, connectionRule1,
                Collections.emptyList());

        List<DataField> masterDataFieldList = carrierConnectionService.getDataFields(inttraPrincipal,
                customerNetworkParticipantId, testCarrierNetworkParticipantId);
        Assert.assertNotNull(masterDataFieldList);
        Assert.assertEquals(13, masterDataFieldList.size());
        Assert.assertTrue(masterDataFieldList.stream()
                .anyMatch(dataField -> "blNumber".equalsIgnoreCase(dataField.getFieldName())));
        Assert.assertTrue(masterDataFieldList.stream()
                .anyMatch(dataField -> "bookingNumber".equalsIgnoreCase(dataField.getFieldName())));
        Assert.assertTrue(masterDataFieldList.stream()
                .anyMatch(dataField -> "governmentTaxId".equalsIgnoreCase(dataField.getFieldName())));
        Assert.assertTrue(masterDataFieldList.stream()
                .anyMatch(dataField -> "customerComments".equalsIgnoreCase(dataField.getFieldName())));
        Assert.assertTrue(masterDataFieldList.stream()
                .anyMatch(dataField -> "governmentTaxId".equalsIgnoreCase(dataField.getFieldName())
                        && !Strings.isNullOrEmpty(dataField.getValidationRegex())));
        Assert.assertEquals(2, masterDataFieldList.stream()
                .filter(dField -> dField.getFieldType().equals(DataFieldType.Custom)).count());
    }

    @Test
    public void getDataFieldsDefault() {
        int customerNetworkParticipantId = 201;
        int testCarrierNetworkParticipantId = 120;
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

        // set connection Rule
        when(connectionsAuditTrailService.save(eq(inttraPrincipal), eq(Feature.CONNECTION_RULE_UPDATES),
                any(List.class)))
                .thenReturn(ConnectionsAuditTrail.builder().auditTrailId(UUID.randomUUID().toString()).build());
        refreshCountryExclusion(inttraPrincipal, testCarrierNetworkParticipantId, Collections.emptyList()); // No
                                                                                                            // exclusion
                                                                                                            // list
        ConnectionRule connectionRule1 = getTestConnectionRule(120);
        connRulesService.upsertConnectionRule(inttraPrincipal, testCarrierNetworkParticipantId, connectionRule1,
                Collections.emptyList());

        List<DataField> masterDataFieldList = carrierConnectionService.getDataFields(inttraPrincipal,
                customerNetworkParticipantId, testCarrierNetworkParticipantId);
        Assert.assertNotNull(masterDataFieldList);
        Assert.assertEquals(11, masterDataFieldList.size());
    }

    private void refreshCountryExclusion(InttraPrincipal inttraPrincipal, int testCarrierNetworkParticipantId,
            List<Integer> countryIdList) {
        // Refresh and add country exclusion
        ParticipantExcludedCountries participantExcludedCountriesRequest = ParticipantExcludedCountries.builder()
                .networkParticipantId(testCarrierNetworkParticipantId)
                .excludedCountries(countryIdList)
                .build();
        connRulesService.refreshParticipantExcludedCountries(inttraPrincipal, participantExcludedCountriesRequest,
                Collections.emptyList());
    }

    private ConnectionRule getTestConnectionRule(int networkParticipantId) {

        List<DataField> dataFieldList = new ArrayList<>();
        dataFieldList.addAll(DataField.getDefaultDataFieldsForSelection());
        dataFieldList.addAll(
                connRulesService.getParticipantCustomFields((InttraPrincipal) securityContext.getUserPrincipal(),
                        networkParticipantId, Collections.emptyList()).getDefinedDataFieldList());

        return ConnectionRule.builder()
                .ruleName("Test Rule Name " + String.valueOf(new Random().nextLong()))
                .networkParticipantId(networkParticipantId)
                .fields(dataFieldList)
                .countriesWhereRulesApplied(
                        Arrays.asList(ConnectionRuleCountry.builder().id(1947).name("INDIA").code("IN").build()))
                .sendNotificationForNewRequests(true)
                .notificationEmailAddresses(Arrays.asList("test1@test.com", "test2@test.com"))
                .active(true)
                .build();
    }

    @Test
    public void deleteLoaFile() throws IOException {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        // Add File
        byte[] fileAsByteArr = getTestLOAFileAsByteArr();
        LOAFile loaFile = carrierConnectionService.addLoaFile(inttraPrincipal, fileAsByteArr, "TestFile.pdf");

        carrierConnectionService.deleteLoaFile(inttraPrincipal, loaFile.getId());
    }

    @Test
    public void updateLOAFile() throws IOException {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        // Add File
        byte[] fileAsByteArr = getTestLOAFileAsByteArr();
        LOAFile loaFile = carrierConnectionService.addLoaFile(inttraPrincipal, fileAsByteArr, "TestFile.pdf");

        // update filename
        loaFile.setFileName("NewFileName.pdf");
        LOAFile newUpdateFile = carrierConnectionService.updateLOAFile(inttraPrincipal, loaFile.getFile(),
                loaFile.getFileName(), loaFile.getId());
        Assert.assertNotNull(newUpdateFile);
        Assert.assertEquals(loaFile.getFileName(), newUpdateFile.getFileName());
    }

    @Test
    public void addLoaFile() throws IOException {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        // Add File
        byte[] fileAsByteArr = getTestLOAFileAsByteArr();
        LOAFile loaFile = carrierConnectionService.addLoaFile(inttraPrincipal, fileAsByteArr, "TestFile.pdf");
        Assert.assertNotNull(loaFile);
        Assert.assertEquals("TestFile.pdf", loaFile.getFileName());
    }

    @Test
    public void getLOAFile() throws IOException {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        // Add File
        byte[] fileAsByteArr = getTestLOAFileAsByteArr();
        LOAFile loaFile = carrierConnectionService.addLoaFile(inttraPrincipal, fileAsByteArr, "TestFile.pdf");

        LOAFile loaFileFromDB = carrierConnectionService.getLOAFile(inttraPrincipal, loaFile.getId());
        Assert.assertNotNull(loaFileFromDB);
        Assert.assertEquals(loaFile.getFileName(), loaFileFromDB.getFileName());
        Assert.assertEquals(loaFile.getId(), loaFileFromDB.getId());
    }

    @Test
    public void addNewConnectionRequestByCustomer() {
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().userId(1232).roles(Collections.singleton("COMPANY_USER_ADMIN"))
                        .companyId(802441).firstName("admin").networkParticipantId(200).build());
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setCustomerNetworkParticipantId(200);
        carrierConnectionRequest.setCarrierNetworkParticipantId(120);
        carrierConnectionRequest.setLoaId(loaId);
        CarrierConnectionRequest carrierConnectionRequestFromDB = carrierConnectionService
                .upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest);
        Assert.assertNotNull(carrierConnectionRequestFromDB);
        Assert.assertTrue(carrierConnectionRequestFromDB.getId() > 0);
        Assert.assertTrue(carrierConnectionRequestFromDB.isActive());
        Assert.assertEquals(200, carrierConnectionRequestFromDB.getCustomerNetworkParticipantId());
        Assert.assertEquals(120, carrierConnectionRequestFromDB.getCarrierNetworkParticipantId());
        verify(emailSender, times(0)).sendConnectionRequestCarrierEmail(any(CarrierConnectionRequest.class), anyList());
        verify(paymentProvider, times(1)).registerForPayment(any(PaymentRegistrationRequest.class));

        List<NetworkParticipant> carriersList = carrierConnectionService.getAvailableCarriers(inttraPrincipal, 200);
        Assert.assertNotNull(carriersList);
        Assert.assertFalse(carriersList.stream().anyMatch(np -> np.getId() == 120)); // Carrier 120 already has
                                                                                     // connections created. hence it
                                                                                     // will be omitted.
    }

    @Test
    public void addNewConnectionRequestToChildCompany() {

        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().userId(1234).roles(Collections.singleton("COMPANY_USER_ADMIN"))
                        .companyId(802443).firstName("admin").networkParticipantId(202).build());
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setCustomerNetworkParticipantId(203);
        carrierConnectionRequest.setCarrierNetworkParticipantId(130);
        CarrierConnectionRequest carrierConnectionRequestFromDB = carrierConnectionService
                .upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest);
        Assert.assertNotNull(carrierConnectionRequestFromDB);
        Assert.assertTrue(carrierConnectionRequestFromDB.getId() > 0);
        Assert.assertTrue(carrierConnectionRequestFromDB.isActive());
        Assert.assertEquals(203, carrierConnectionRequestFromDB.getCustomerNetworkParticipantId());
        Assert.assertEquals(130, carrierConnectionRequestFromDB.getCarrierNetworkParticipantId());
        verify(emailSender, times(0)).sendConnectionRequestCarrierEmail(any(CarrierConnectionRequest.class), anyList());

        List<NetworkParticipant> carriersList = carrierConnectionService.getAvailableCarriers(inttraPrincipal, 203);
        Assert.assertNotNull(carriersList);
        Assert.assertFalse(carriersList.stream().anyMatch(np -> np.getId() == 130)); // Carrier 120 already has
                                                                                     // connections created. hence it
                                                                                     // will be omitted.
    }

    @Test(expected = IllegalArgumentException.class)
    public void addNewConnectionRequestDuplicate() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setCustomerNetworkParticipantId(200);
        carrierConnectionRequest.setCarrierNetworkParticipantId(121);
        CarrierConnectionRequest carrierConnectionRequestFromDB = carrierConnectionService
                .upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest);

        CarrierConnectionRequest duplicateRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        duplicateRequest.setCustomerNetworkParticipantId(200);
        duplicateRequest.setCarrierNetworkParticipantId(121);

        carrierConnectionRequestFromDB = carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal,
                duplicateRequest);
    }

    @Test
    public void updateConnectionRequest() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setCustomerNetworkParticipantId(200);
        carrierConnectionRequest.setCarrierNetworkParticipantId(122);
        CarrierConnectionRequest carrierConnectionRequestFromDB = carrierConnectionService
                .upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest);
        carrierConnectionRequestFromDB = carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal,
                carrierConnectionRequest);
        Assert.assertNotNull(carrierConnectionRequestFromDB);
        Assert.assertTrue(carrierConnectionRequestFromDB.getId() > 0);
        Assert.assertTrue(carrierConnectionRequestFromDB.isActive());
        Assert.assertEquals(ConnectionRequestStatusType.PENDING_APPROVAL,
                carrierConnectionRequestFromDB.getStatus().getType());
    }

    @Test(expected = NotFoundException.class)
    public void updateConnectionRequestEx() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setCustomerNetworkParticipantId(200);
        carrierConnectionRequest.setCarrierNetworkParticipantId(122);
        carrierConnectionRequest.setId(9999);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest);
    }

    @Test
    public void getConnectionRequestById() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setCustomerNetworkParticipantId(200);
        carrierConnectionRequest.setCarrierNetworkParticipantId(123);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest);
        CarrierConnectionRequest carrierConnectionRequestFromDB = carrierConnectionService
                .getCarrierConnectionRequestById(inttraPrincipal, carrierConnectionRequest.getId());
        Assert.assertNotNull(carrierConnectionRequestFromDB);
        Assert.assertEquals(carrierConnectionRequestFromDB.getId(), carrierConnectionRequestFromDB.getId());
        Assert.assertTrue(carrierConnectionRequestFromDB.isActive());
        Assert.assertEquals(200, carrierConnectionRequestFromDB.getCustomerNetworkParticipantId());
        Assert.assertEquals(123, carrierConnectionRequestFromDB.getCarrierNetworkParticipantId());
    }

    @Test
    public void getConnectionRequestsForCustomer() {
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().userId(1234).roles(Collections.singleton("COMPANY_USER_ADMIN"))
                        .companyId(802443).firstName("admin").networkParticipantId(202).build());
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setCustomerNetworkParticipantId(203);

        // Request 01 for child
        CarrierConnectionRequest carrierConnectionRequest01 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest01.setCarrierNetworkParticipantId(120);
        carrierConnectionRequest01.setLoaId(loaId);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest01);

        // Request 02 for child
        CarrierConnectionRequest carrierConnectionRequest02 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest02.setCarrierNetworkParticipantId(121);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest02);

        // Request 03 for child
        CarrierConnectionRequest carrierConnectionRequest03 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest03.setCarrierNetworkParticipantId(122);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest03);

        // Request 04 for child
        CarrierConnectionRequest carrierConnectionRequest04 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest04.setCarrierNetworkParticipantId(123);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest04);

        // Request 05 from parent
        CarrierConnectionRequest carrierConnectionRequest05 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest05.setCustomerNetworkParticipantId(202);
        carrierConnectionRequest05.setCarrierNetworkParticipantId(130);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest05);

        // Request 06 from parent
        CarrierConnectionRequest carrierConnectionRequest06 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest06.setCustomerNetworkParticipantId(202);
        carrierConnectionRequest06.setCarrierNetworkParticipantId(131);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest06);

        CarrierConnectionRequests carrierConnectionRequestsFromDB = carrierConnectionService
                .getCarrierConnectionRequestsForCustomer(inttraPrincipal, 202,
                        null, null, Collections.emptyList(), null, null, null, null, 0, 10);
        Assert.assertNotNull(carrierConnectionRequestsFromDB);
        Assert.assertEquals(6, (int) carrierConnectionRequestsFromDB.getTotal());
        Assert.assertNotNull(carrierConnectionRequestsFromDB.getRequests());
        Assert.assertEquals(6, carrierConnectionRequestsFromDB.getRequests().size());

        // search by Parent and filter by child
        carrierConnectionRequestsFromDB = carrierConnectionService.getCarrierConnectionRequestsForCustomer(
                inttraPrincipal, 202, Arrays.asList(203), null,
                Arrays.asList("carrier"), null, null, null, "asc", 0, 10);
        Assert.assertNotNull(carrierConnectionRequestsFromDB);
        Assert.assertEquals(4, (int) carrierConnectionRequestsFromDB.getTotal());
        Assert.assertNotNull(carrierConnectionRequestsFromDB.getRequests());
        Assert.assertEquals(4, carrierConnectionRequestsFromDB.getRequests().size());

        // search by Carriers
        carrierConnectionRequestsFromDB = carrierConnectionService.getCarrierConnectionRequestsForCustomer(
                inttraPrincipal, 202, null, Arrays.asList(130),
                Arrays.asList("carrier"), null, null, null, "asc", 0, 2);
        Assert.assertNotNull(carrierConnectionRequestsFromDB);
        Assert.assertEquals(1, (int) carrierConnectionRequestsFromDB.getTotal());
        Assert.assertNotNull(carrierConnectionRequestsFromDB.getRequests());
        Assert.assertEquals(1, carrierConnectionRequestsFromDB.getRequests().size());

        // search by Child
        when(securityContext.getUserPrincipal())
                .thenReturn(User.builder().roles(Collections.singleton("COMPANY_USER_ADMIN")).companyId(802444)
                        .firstName("admin").networkParticipantId(203).build());
        inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        carrierConnectionRequestsFromDB = carrierConnectionService.getCarrierConnectionRequestsForCustomer(
                inttraPrincipal, 203, null, null,
                Arrays.asList("carrier"), null, null, null, "asc", 0, 10);
        Assert.assertNotNull(carrierConnectionRequestsFromDB);
        Assert.assertEquals(4, (int) carrierConnectionRequestsFromDB.getTotal());
        Assert.assertNotNull(carrierConnectionRequestsFromDB.getRequests());
        Assert.assertEquals(4, carrierConnectionRequestsFromDB.getRequests().size());

    }

    @Test
    public void testGetConnectionRequestsByCarrier() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);

        // Request 01
        CarrierConnectionRequest carrierConnectionRequest01 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest01.setCustomerNetworkParticipantId(200);
        carrierConnectionRequest01.setCarrierNetworkParticipantId(172);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest01);

        // Request 02
        CarrierConnectionRequest carrierConnectionRequest02 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest02.setCustomerNetworkParticipantId(201);
        carrierConnectionRequest02.setCarrierNetworkParticipantId(180);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest02);

        // Request 03
        CarrierConnectionRequest carrierConnectionRequest03 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest03.setCustomerNetworkParticipantId(202);
        carrierConnectionRequest03.setCarrierNetworkParticipantId(180);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest03);

        // Request 04
        CarrierConnectionRequest carrierConnectionRequest04 = JsonSupport.deepCopy(carrierConnectionRequest);
        carrierConnectionRequest04.setCustomerNetworkParticipantId(203);
        carrierConnectionRequest04.setCarrierNetworkParticipantId(180);
        carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest04);

        // Open Search
        CarrierConnectionRequests carrierConnectionRequestsFromDB = carrierConnectionService
                .getCarrierConnectionRequestsForCarrier(inttraPrincipal, 172,
                        null, null, null, null, null, null, null, null, 0, 10);
        Assert.assertNotNull(carrierConnectionRequestsFromDB);
        Assert.assertNotNull(carrierConnectionRequestsFromDB.getRequests());
        Assert.assertEquals(4, carrierConnectionRequestsFromDB.getRequests().size());

        // Open Search With Carrier Role Role -Carrier Account approval role
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().roles(Collections.singleton("3034"))
                .companyId(802444).firstName("admin").networkParticipantId(203).build());
        carrierConnectionRequestsFromDB = carrierConnectionService.getCarrierConnectionRequestsForCarrier(
                inttraPrincipal, 172,
                null, null, null, null, null, null, null, null, 0, 10);
        Assert.assertNotNull(carrierConnectionRequestsFromDB);
        Assert.assertNotNull(carrierConnectionRequestsFromDB.getRequests());
        Assert.assertEquals(4, carrierConnectionRequestsFromDB.getRequests().size());

        // Search with CustomerID
        carrierConnectionRequestsFromDB = carrierConnectionService.getCarrierConnectionRequestsForCarrier(
                inttraPrincipal, 172,
                null, Collections.singletonList(200), null, null, null, null, null, null, 0, 10);
        Assert.assertNotNull(carrierConnectionRequestsFromDB);
        Assert.assertNotNull(carrierConnectionRequestsFromDB.getRequests());
        Assert.assertEquals(1, carrierConnectionRequestsFromDB.getRequests().size());

        // Search with CarrierId
        carrierConnectionRequestsFromDB = carrierConnectionService.getCarrierConnectionRequestsForCarrier(
                inttraPrincipal, 172,
                Collections.singletonList(180), null, null, null, null, null, null, null, 0, 10);
        Assert.assertNotNull(carrierConnectionRequestsFromDB);
        Assert.assertNotNull(carrierConnectionRequestsFromDB.getRequests());
        Assert.assertEquals(3, carrierConnectionRequestsFromDB.getRequests().size());

        // Search with CustomerCountry
        carrierConnectionRequestsFromDB = carrierConnectionService.getCarrierConnectionRequestsForCarrier(
                inttraPrincipal, 172,
                null, null, null, null, null, null, "INDIA", null, 0, 10);
        Assert.assertNotNull(carrierConnectionRequestsFromDB);
        Assert.assertNotNull(carrierConnectionRequestsFromDB.getRequests());
        Assert.assertEquals(2, carrierConnectionRequestsFromDB.getRequests().size());
    }

    @Test
    public void testDataValidation() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setCarrierNetworkParticipantId(170);
        carrierConnectionRequest.setCustomerNetworkParticipantId(200);

        CarrierConnectionRequest carrierConnectionRequestTest = JsonSupport.deepCopy(carrierConnectionRequest);
        List<DataField> dataFieldList = List.copyOf(carrierConnectionRequestTest.getFields());
        List<DataField> dataFields = new ArrayList<>();
        try {
            carrierConnectionRequestTest.setFields(Collections.emptyList());
            carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequestTest);
            Assert.fail("No Data Fields");
        } catch (ConstraintViolationException ex1) {

        }

        // Empty Contact Email
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.CUSTOMER_CONTACT_EMAIL.getFieldName(), null,
                carrierConnectionRequestTest);

        // Invalid Contact Email
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.CUSTOMER_CONTACT_EMAIL.getFieldName(), "john.smith",
                carrierConnectionRequestTest);

        // Invalid Contact Email (Max Length)
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.CUSTOMER_CONTACT_EMAIL.getFieldName(),
                RandomStringUtils.randomAlphanumeric(150), carrierConnectionRequestTest);

        // Empty Requestor First Name
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.REQUESTOR_FIRST_NAME.getFieldName(), null, carrierConnectionRequestTest);

        // Invalid Requestor First Name
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.REQUESTOR_FIRST_NAME.getFieldName(),
                RandomStringUtils.randomAlphanumeric(150), carrierConnectionRequestTest);

        // Empty Requestor Last Name
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.REQUESTOR_LAST_NAME.getFieldName(), null, carrierConnectionRequestTest);

        // Invalid Requestor Last Name
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.REQUESTOR_LAST_NAME.getFieldName(),
                RandomStringUtils.randomAlphanumeric(150), carrierConnectionRequestTest);

        // Empty Requestor Contact Number
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.REQUESTOR_CONTACT_NUMBER.getFieldName(), null,
                carrierConnectionRequestTest);

        // Invalid Requestor Contact Number
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.REQUESTOR_CONTACT_NUMBER.getFieldName(),
                RandomStringUtils.randomNumeric(20), carrierConnectionRequestTest);

        // Invalid Requestor First Name
        carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
        dataFieldMustFailValidation(DataField.REQUESTOR_CONTACT_NUMBER.getFieldName(),
                RandomStringUtils.randomAlphanumeric(5), carrierConnectionRequestTest);

        try {

            dataFields = List.copyOf(dataFieldList).stream()
                    .filter(dataField -> !dataField.getFieldName()
                            .equalsIgnoreCase(DataField.GOVT_TAX_ID.getFieldName()))
                    .collect(Collectors.toList());
            DataField govTaxId = DataField.GOVT_TAX_ID;
            govTaxId.setIsRequired(DataFieldRequiredType.R);
            govTaxId.setFieldValue("");
            dataFields.add(govTaxId);
            carrierConnectionRequestTest.setFields(dataFields);
            carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequestTest);
            Assert.fail("Set the Govt Tax Id to Null");
        } catch (IllegalArgumentException ex1) {

        }

        try {
            dataFields = List.copyOf(dataFieldList).stream()
                    .filter(dataField -> !dataField.getFieldName()
                            .equalsIgnoreCase(DataField.GOVT_TAX_ID.getFieldName()))
                    .collect(Collectors.toList());

            Country indiaAsCountry = geographyService.getCountry(Country.builder().standardName("India").build());
            DataField govTaxId = DataField.getGovtTaxId(() -> Optional.of(indiaAsCountry));
            govTaxId.setFieldValue("ABC12345");
            dataFields.add(govTaxId);
            carrierConnectionRequestTest.setFields(dataFields);
            carrierConnectionService.upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequestTest);
            Assert.fail("Set the Govt Tax Id to Invalid (non-gst)");
        } catch (IllegalArgumentException ex1) {

        }

        // Check for max length
        for (DataField dField : Arrays.asList(DataField.BOOKING_NUMBER,
                DataField.TEU_VOLUME,
                DataField.CONTRACT_NUMBER,
                DataField.CUSTOMER_NUMBER,
                DataField.BILL_OF_LADING_NUMBER,
                DataField.GOVT_TAX_ID,
                DataField.CUSTOMER_CONTACT_EMAIL)) {

            // Invalid Contact Email
            carrierConnectionRequestTest.setFields(dataFieldList); // reset datafields
            dataFieldMustFailValidation(dField.getFieldName(), RandomStringUtils.randomAlphanumeric(150),
                    carrierConnectionRequestTest);
        }
    }

    private void dataFieldMustFailValidation(String dataFieldName, String dataFieldValue,
            CarrierConnectionRequest carrierConnectionRequest) {
        try {
            DataField dataFieldToTest = DataField.getNamedField(dataFieldName).map(dField -> (DataField) dField.clone())
                    .orElseThrow(() -> new IllegalStateException("Invalid field name " + dataFieldName));
            List<DataField> allButTestDataFields = List.copyOf(carrierConnectionRequest.getFields()).stream()
                    .filter(dField -> !dataFieldName.equalsIgnoreCase(dField.getFieldName()))
                    .collect(Collectors.toList());
            dataFieldToTest.setFieldValue(dataFieldValue);
            carrierConnectionRequest.setFields(allButTestDataFields);
            carrierConnectionRequest.getFields().add(dataFieldToTest);
            carrierConnectionService.upsertCarrierConnectionRequest(
                    (InttraPrincipal) securityContext.getUserPrincipal(), carrierConnectionRequest);
            Assert.fail("Data Field Validation failed");
        } catch (IllegalArgumentException ex) {
            log.error("Error while validating data fields", ex);
        }
    }

    @Test
    public void testStatusReason() {
        Assert.assertEquals(0,
                carrierConnectionService.getStatusReasonList(ConnectionRequestStatusType.APPROVED).size());
        Assert.assertEquals(10, carrierConnectionService
                .getStatusReasonList(ConnectionRequestStatusType.PENDING_ADDITIONAL_INFO).size());
        Assert.assertEquals(7,
                carrierConnectionService.getStatusReasonList(ConnectionRequestStatusType.DECLINED).size());
        Assert.assertEquals(4,
                carrierConnectionService.getStatusReasonList(ConnectionRequestStatusType.DE_MAPPED).size());
    }

    @Test
    public void testUpdateConnectionStatus() {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        CarrierConnectionRequest carrierConnectionRequest = ResourceHelper.getJsonResource(
                "connections/carrierconnections/carrierconnectionrequest.json", CarrierConnectionRequest.class);
        carrierConnectionRequest.setCustomerNetworkParticipantId(200);
        carrierConnectionRequest.setCarrierNetworkParticipantId(198);
        CarrierConnectionRequest carrierConnectionRequestFromDB = carrierConnectionService
                .upsertCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequest);
        carrierConnectionRequestFromDB
                .setStatus(ConnectionRequestStatus.statusBuilder(ConnectionRequestStatusType.APPROVED).build());

        addCarrierCommentsDataFieldToConnectionRequest(carrierConnectionRequestFromDB, "CarrierComments");
        addCompanyAliasDataFieldToConnectionRequest(carrierConnectionRequestFromDB, "COMPANY_ALIAS");
        addSharedAliasDataFieldToConnectionRequest(carrierConnectionRequestFromDB, "SHAREDALIAS");
        carrierConnectionService.updateCarrierConnectionStatus(inttraPrincipal, carrierConnectionRequestFromDB);

        CarrierConnectionRequest updatedCarrierConnectionRequest = carrierConnectionService
                .getCarrierConnectionRequestById(carrierConnectionRequestFromDB.getId());
        Assert.assertNotNull(updatedCarrierConnectionRequest);
        Assert.assertEquals(ConnectionRequestStatusType.APPROVED,
                updatedCarrierConnectionRequest.getStatus().getType());
        Assert.assertTrue(updatedCarrierConnectionRequest.getFields().stream()
                .anyMatch(field -> field.getFieldName().equalsIgnoreCase(DataField.CARRIER_COMMENTS.getFieldName())));
        Assert.assertTrue(updatedCarrierConnectionRequest.getFields().stream()
                .anyMatch(field -> field.getFieldName().equalsIgnoreCase(DataField.SHARED_ALIAS.getFieldName())));
        Assert.assertTrue(updatedCarrierConnectionRequest.getFields().stream()
                .anyMatch(field -> field.getFieldName().equalsIgnoreCase(DataField.COMPANY_ALIAS.getFieldName())));
    }

    private byte[] getTestLOAFileAsByteArr() throws IOException {
        return ResourceHelper.getResource("connections/TestPDF.pdf").readAllBytes();
    }
}