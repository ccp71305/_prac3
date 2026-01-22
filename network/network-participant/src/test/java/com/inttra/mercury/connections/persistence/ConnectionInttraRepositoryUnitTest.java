package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMapper;
import com.inttra.mercury.connections.persistence.mapper.ConnectionInttraMigrationMapper;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartner;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerDetail;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerService;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.PartnershipRequestAttributeType;
import com.inttra.mercury.connections.persistence.model.inttra.PartnershipRequestConnectionDetail;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionInttraRepositoryUnitTest {

    @Mock
    private ConnectionInttraMapper mapper;

    @Mock
    private ConnectionInttraMigrationMapper migrationMapper;

    private ConnectionInttraRepository uut;

    @BeforeEach
    void setUp() {
        uut = new ConnectionInttraRepository(mapper, migrationMapper);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_withMappers_createsInstance() {
        assertDoesNotThrow(() -> {
            ConnectionInttraRepository repo = new ConnectionInttraRepository(mapper, migrationMapper);
            assertNotNull(repo);
        });
    }

    // ========== Tests for getConnectionServices(String, String) ==========

    @Test
    void getConnectionServices_withCompanyAndCarrierId_returnsServices() {
        String companyId = "100";
        String carrierId = "200";
        Service service1 = new Service();
        service1.setServiceId(1);
        Service service2 = new Service();
        service2.setServiceId(2);
        List<Service> expectedServices = Arrays.asList(service1, service2);

        when(mapper.getConnectionServices(companyId, carrierId)).thenReturn(expectedServices);

        List<Service> result = uut.getConnectionServices(companyId, carrierId);

        assertEquals(expectedServices, result);
        assertEquals(2, result.size());
        verify(mapper, times(1)).getConnectionServices(companyId, carrierId);
    }

    @Test
    void getConnectionServices_withNullIds_returnsResult() {
        when(mapper.getConnectionServices(null, null)).thenReturn(Collections.emptyList());

        List<Service> result = uut.getConnectionServices(null, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getConnectionServices(null, null);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "100", "999"})
    void getConnectionServices_withVariousCompanyIds_works(String companyId) {
        String carrierId = "200";
        List<Service> mockServices = Arrays.asList(new Service());

        when(mapper.getConnectionServices(companyId, carrierId)).thenReturn(mockServices);

        List<Service> result = uut.getConnectionServices(companyId, carrierId);

        assertEquals(mockServices, result);
        verify(mapper, times(1)).getConnectionServices(companyId, carrierId);
    }

    // ========== Tests for getConnectionServices(List<Integer>) ==========

    @Test
    void getConnectionServices_withServiceIdList_returnsServices() {
        List<Integer> serviceIdList = Arrays.asList(1, 2, 3);
        List<Service> expectedServices = Arrays.asList(new Service(), new Service());

        when(mapper.getConnectionServicesByIds(serviceIdList)).thenReturn(expectedServices);

        List<Service> result = uut.getConnectionServices(serviceIdList);

        assertEquals(expectedServices, result);
        assertEquals(2, result.size());
        verify(mapper, times(1)).getConnectionServicesByIds(serviceIdList);
    }

    @Test
    void getConnectionServices_withEmptyList_returnsEmptyResult() {
        List<Integer> serviceIdList = Collections.emptyList();

        when(mapper.getConnectionServicesByIds(serviceIdList)).thenReturn(Collections.emptyList());

        List<Service> result = uut.getConnectionServices(serviceIdList);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getConnectionServicesByIds(serviceIdList);
    }

    @Test
    void getConnectionServices_withNullList_returnsResult() {
        when(mapper.getConnectionServicesByIds(null)).thenReturn(null);

        List<Service> result = uut.getConnectionServices(null);

        verify(mapper, times(1)).getConnectionServicesByIds(null);
    }

    // ========== Tests for updatePartnerMapping() ==========

    @Test
    void updatePartnerMapping_withValidMapping_updatesMapping() {
        PartnerMapping partnerMapping = new PartnerMapping();
        partnerMapping.setCompanyId("100");
        partnerMapping.setPartnerCompanyId("200");

        uut.updatePartnerMapping(partnerMapping);

        verify(mapper, times(1)).updatePartnerMapping(partnerMapping);
    }

    @Test
    void updatePartnerMapping_withNullMapping_passesToMapper() {
        uut.updatePartnerMapping(null);

        verify(mapper, times(1)).updatePartnerMapping(null);
    }

    // ========== Tests for getServiceCode() ==========

    @Test
    void getServiceCode_withValidIds_returnsServiceCodes() {
        Integer customerCompanyId = 100;
        Integer carrierCompanyId = 200;
        List<String> expectedCodes = Arrays.asList("CODE1", "CODE2");

        when(mapper.getServiceCodes(customerCompanyId, carrierCompanyId)).thenReturn(expectedCodes);

        List<String> result = uut.getServiceCode(customerCompanyId, carrierCompanyId);

        assertEquals(expectedCodes, result);
        assertEquals(2, result.size());
        verify(mapper, times(1)).getServiceCodes(customerCompanyId, carrierCompanyId);
    }

    @Test
    void getServiceCode_withNullIds_returnsResult() {
        when(mapper.getServiceCodes(null, null)).thenReturn(Collections.emptyList());

        List<String> result = uut.getServiceCode(null, null);

        assertNotNull(result);
        verify(mapper, times(1)).getServiceCodes(null, null);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void getServiceCode_withVariousCustomerIds_works(int customerCompanyId) {
        Integer carrierCompanyId = 200;
        List<String> mockCodes = Arrays.asList("CODE");

        when(mapper.getServiceCodes(customerCompanyId, carrierCompanyId)).thenReturn(mockCodes);

        List<String> result = uut.getServiceCode(customerCompanyId, carrierCompanyId);

        assertEquals(mockCodes, result);
        verify(mapper, times(1)).getServiceCodes(customerCompanyId, carrierCompanyId);
    }

    // ========== Tests for getBusinessPartner() ==========

    @Test
    void getBusinessPartner_withValidIds_returnsBusinessPartner() {
        Integer companyId = 100;
        Integer partnerCompanyId = 200;
        BusinessPartner expectedPartner = new BusinessPartner();
        expectedPartner.setBusinessPartnerId(1L);

        when(mapper.getBusinessPartner(companyId, partnerCompanyId)).thenReturn(expectedPartner);

        BusinessPartner result = uut.getBusinessPartner(companyId, partnerCompanyId);

        assertEquals(expectedPartner, result);
        assertEquals(1L, result.getBusinessPartnerId());
        verify(mapper, times(1)).getBusinessPartner(companyId, partnerCompanyId);
    }

    @Test
    void getBusinessPartner_withNullIds_returnsResult() {
        when(mapper.getBusinessPartner(null, null)).thenReturn(null);

        BusinessPartner result = uut.getBusinessPartner(null, null);

        assertNull(result);
        verify(mapper, times(1)).getBusinessPartner(null, null);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void getBusinessPartner_withVariousCompanyIds_works(int companyId) {
        Integer partnerCompanyId = 200;
        BusinessPartner mockPartner = new BusinessPartner();

        when(mapper.getBusinessPartner(companyId, partnerCompanyId)).thenReturn(mockPartner);

        BusinessPartner result = uut.getBusinessPartner(companyId, partnerCompanyId);

        assertEquals(mockPartner, result);
        verify(mapper, times(1)).getBusinessPartner(companyId, partnerCompanyId);
    }

    // ========== Tests for upsertBusinessPartner() ==========

    @Test
    void upsertBusinessPartner_withExistingId_updatesBusinessPartner() {
        BusinessPartner businessPartner = new BusinessPartner();
        businessPartner.setBusinessPartnerId(100L);
        businessPartner.setCompanyId(1);

        uut.upsertBusinessPartner(businessPartner);

        verify(mapper, times(1)).updateBusinessPartner(businessPartner);
        verify(mapper, never()).insertBusinessPartner(any());
    }

    @Test
    void upsertBusinessPartner_withNullId_insertsBusinessPartner() {
        BusinessPartner businessPartner = new BusinessPartner();
        businessPartner.setBusinessPartnerId(null);
        businessPartner.setCompanyId(1);

        uut.upsertBusinessPartner(businessPartner);

        verify(mapper, times(1)).insertBusinessPartner(businessPartner);
        verify(mapper, never()).updateBusinessPartner(any());
    }

    @Test
    void upsertBusinessPartner_withZeroId_insertsBusinessPartner() {
        BusinessPartner businessPartner = new BusinessPartner();
        businessPartner.setBusinessPartnerId(0L);
        businessPartner.setCompanyId(1);

        uut.upsertBusinessPartner(businessPartner);

        verify(mapper, times(1)).insertBusinessPartner(businessPartner);
        verify(mapper, never()).updateBusinessPartner(any());
    }

    @Test
    void upsertBusinessPartner_withNegativeId_insertsBusinessPartner() {
        BusinessPartner businessPartner = new BusinessPartner();
        businessPartner.setBusinessPartnerId(-1L);
        businessPartner.setCompanyId(1);

        uut.upsertBusinessPartner(businessPartner);

        verify(mapper, times(1)).insertBusinessPartner(businessPartner);
        verify(mapper, never()).updateBusinessPartner(any());
    }

    @Test
    void upsertBusinessPartner_withPositiveId_updatesBusinessPartner() {
        BusinessPartner businessPartner = new BusinessPartner();
        businessPartner.setBusinessPartnerId(1L);

        uut.upsertBusinessPartner(businessPartner);

        verify(mapper, times(1)).updateBusinessPartner(businessPartner);
        verify(mapper, never()).insertBusinessPartner(any());
    }

    // ========== Tests for upsertBusinessPartnerService() ==========

    @Test
    void upsertBusinessPartnerService_withExistingId_updatesService() {
        BusinessPartnerService service = new BusinessPartnerService();
        service.setBusinessPartnerServiceId(100L);

        uut.upsertBusinessPartnerService(service);

        verify(mapper, times(1)).updateBusinessPartnerService(service);
        verify(mapper, never()).insertBusinessPartnerService(any());
    }

    @Test
    void upsertBusinessPartnerService_withNullId_insertsService() {
        BusinessPartnerService service = new BusinessPartnerService();
        service.setBusinessPartnerServiceId(null);

        uut.upsertBusinessPartnerService(service);

        verify(mapper, times(1)).insertBusinessPartnerService(service);
        verify(mapper, never()).updateBusinessPartnerService(any());
    }

    @Test
    void upsertBusinessPartnerService_withZeroId_insertsService() {
        BusinessPartnerService service = new BusinessPartnerService();
        service.setBusinessPartnerServiceId(0L);

        uut.upsertBusinessPartnerService(service);

        verify(mapper, times(1)).insertBusinessPartnerService(service);
        verify(mapper, never()).updateBusinessPartnerService(any());
    }

    @Test
    void upsertBusinessPartnerService_withNegativeId_insertsService() {
        BusinessPartnerService service = new BusinessPartnerService();
        service.setBusinessPartnerServiceId(-1L);

        uut.upsertBusinessPartnerService(service);

        verify(mapper, times(1)).insertBusinessPartnerService(service);
        verify(mapper, never()).updateBusinessPartnerService(any());
    }

    @Test
    void upsertBusinessPartnerService_withPositiveId_updatesService() {
        BusinessPartnerService service = new BusinessPartnerService();
        service.setBusinessPartnerServiceId(1L);

        uut.upsertBusinessPartnerService(service);

        verify(mapper, times(1)).updateBusinessPartnerService(service);
        verify(mapper, never()).insertBusinessPartnerService(any());
    }

    // ========== Tests for getBusinessPartnerService() ==========

    @Test
    void getBusinessPartnerService_withValidIds_returnsService() {
        Integer companyId = 100;
        Integer partnerCompanyId = 200;
        Integer serviceId = 300;
        BusinessPartnerService expectedService = new BusinessPartnerService();
        expectedService.setBusinessPartnerServiceId(1L);

        when(mapper.getBusinessPartnerService(companyId, partnerCompanyId, serviceId))
                .thenReturn(expectedService);

        BusinessPartnerService result = uut.getBusinessPartnerService(companyId, partnerCompanyId, serviceId);

        assertEquals(expectedService, result);
        verify(mapper, times(1)).getBusinessPartnerService(companyId, partnerCompanyId, serviceId);
    }

    @Test
    void getBusinessPartnerService_withNullIds_returnsResult() {
        when(mapper.getBusinessPartnerService(null, null, null)).thenReturn(null);

        BusinessPartnerService result = uut.getBusinessPartnerService(null, null, null);

        assertNull(result);
        verify(mapper, times(1)).getBusinessPartnerService(null, null, null);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void getBusinessPartnerService_withVariousServiceIds_works(int serviceId) {
        Integer companyId = 100;
        Integer partnerCompanyId = 200;
        BusinessPartnerService mockService = new BusinessPartnerService();

        when(mapper.getBusinessPartnerService(companyId, partnerCompanyId, serviceId))
                .thenReturn(mockService);

        BusinessPartnerService result = uut.getBusinessPartnerService(companyId, partnerCompanyId, serviceId);

        assertEquals(mockService, result);
        verify(mapper, times(1)).getBusinessPartnerService(companyId, partnerCompanyId, serviceId);
    }

    // ========== Tests for getServiceSubscriptionOfCompanyByServiceId() ==========

    @Test
    void getServiceSubscriptionOfCompanyByServiceId_withValidIds_returnsSubscriptionId() {
        Integer companyId = 100;
        Integer serviceId = 200;
        Long expectedSubscriptionId = 123L;

        when(mapper.getServiceSubscriptionOfCompanyByServiceId(companyId, serviceId))
                .thenReturn(expectedSubscriptionId);

        Long result = uut.getServiceSubscriptionOfCompanyByServiceId(companyId, serviceId);

        assertEquals(expectedSubscriptionId, result);
        verify(mapper, times(1)).getServiceSubscriptionOfCompanyByServiceId(companyId, serviceId);
    }

    @Test
    void getServiceSubscriptionOfCompanyByServiceId_withNullIds_returnsResult() {
        when(mapper.getServiceSubscriptionOfCompanyByServiceId(null, null)).thenReturn(null);

        Long result = uut.getServiceSubscriptionOfCompanyByServiceId(null, null);

        assertNull(result);
        verify(mapper, times(1)).getServiceSubscriptionOfCompanyByServiceId(null, null);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void getServiceSubscriptionOfCompanyByServiceId_withVariousCompanyIds_works(int companyId) {
        Integer serviceId = 200;
        Long mockSubscriptionId = 100L;

        when(mapper.getServiceSubscriptionOfCompanyByServiceId(companyId, serviceId))
                .thenReturn(mockSubscriptionId);

        Long result = uut.getServiceSubscriptionOfCompanyByServiceId(companyId, serviceId);

        assertEquals(mockSubscriptionId, result);
        verify(mapper, times(1)).getServiceSubscriptionOfCompanyByServiceId(companyId, serviceId);
    }

    // ========== Tests for getBusinessPartnerDetail() ==========

    @Test
    void getBusinessPartnerDetail_withValidId_returnsDetail() {
        Long businessPartnerId = 100L;
        BusinessPartnerDetail expectedDetail = new BusinessPartnerDetail();
        expectedDetail.setBusinessPartnerDetailId(1L);

        when(mapper.getBusinessPartnerDetail(businessPartnerId)).thenReturn(expectedDetail);

        BusinessPartnerDetail result = uut.getBusinessPartnerDetail(businessPartnerId);

        assertEquals(expectedDetail, result);
        verify(mapper, times(1)).getBusinessPartnerDetail(businessPartnerId);
    }

    @Test
    void getBusinessPartnerDetail_withNullId_returnsResult() {
        when(mapper.getBusinessPartnerDetail(null)).thenReturn(null);

        BusinessPartnerDetail result = uut.getBusinessPartnerDetail(null);

        assertNull(result);
        verify(mapper, times(1)).getBusinessPartnerDetail(null);
    }

    // ========== Tests for upsertBusinessPartnerDetail() ==========

    @Test
    void upsertBusinessPartnerDetail_withExistingId_updatesDetail() {
        BusinessPartnerDetail detail = new BusinessPartnerDetail();
        detail.setBusinessPartnerDetailId(100L);

        uut.upsertBusinessPartnerDetail(detail);

        verify(mapper, times(1)).updateBusinessPartnerDetail(detail);
        verify(mapper, never()).insertBusinessPartnerDetail(any());
    }

    @Test
    void upsertBusinessPartnerDetail_withNullId_insertsDetail() {
        BusinessPartnerDetail detail = new BusinessPartnerDetail();
        detail.setBusinessPartnerDetailId(null);

        uut.upsertBusinessPartnerDetail(detail);

        verify(mapper, times(1)).insertBusinessPartnerDetail(detail);
        verify(mapper, never()).updateBusinessPartnerDetail(any());
    }

    @Test
    void upsertBusinessPartnerDetail_withZeroId_insertsDetail() {
        BusinessPartnerDetail detail = new BusinessPartnerDetail();
        detail.setBusinessPartnerDetailId(0L);

        uut.upsertBusinessPartnerDetail(detail);

        verify(mapper, times(1)).insertBusinessPartnerDetail(detail);
        verify(mapper, never()).updateBusinessPartnerDetail(any());
    }

    @Test
    void upsertBusinessPartnerDetail_withNegativeId_insertsDetail() {
        BusinessPartnerDetail detail = new BusinessPartnerDetail();
        detail.setBusinessPartnerDetailId(-1L);

        uut.upsertBusinessPartnerDetail(detail);

        verify(mapper, times(1)).insertBusinessPartnerDetail(detail);
        verify(mapper, never()).updateBusinessPartnerDetail(any());
    }

    @Test
    void upsertBusinessPartnerDetail_withPositiveId_updatesDetail() {
        BusinessPartnerDetail detail = new BusinessPartnerDetail();
        detail.setBusinessPartnerDetailId(1L);

        uut.upsertBusinessPartnerDetail(detail);

        verify(mapper, times(1)).updateBusinessPartnerDetail(detail);
        verify(mapper, never()).insertBusinessPartnerDetail(any());
    }

    // ========== Tests for deletePartnerRequestConnectionDetail() ==========

    @Test
    void deletePartnerRequestConnectionDetail_withValidIds_deletesDetail() {
        Integer customerCompanyId = 100;
        Integer carrierCompanyId = 200;

        uut.deletePartnerRequestConnectionDetail(customerCompanyId, carrierCompanyId);

        verify(mapper, times(1)).deletePartnerRequestConnectionDetail(customerCompanyId, carrierCompanyId);
    }

    @Test
    void deletePartnerRequestConnectionDetail_withNullIds_passesToMapper() {
        uut.deletePartnerRequestConnectionDetail(null, null);

        verify(mapper, times(1)).deletePartnerRequestConnectionDetail(null, null);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void deletePartnerRequestConnectionDetail_withVariousCustomerIds_works(int customerCompanyId) {
        Integer carrierCompanyId = 200;

        uut.deletePartnerRequestConnectionDetail(customerCompanyId, carrierCompanyId);

        verify(mapper, times(1)).deletePartnerRequestConnectionDetail(customerCompanyId, carrierCompanyId);
    }

    // ========== Tests for insertPartnerRequestConnectionDetail() ==========

    @Test
    void insertPartnerRequestConnectionDetail_withValidDetail_insertsDetail() {
        PartnershipRequestConnectionDetail detail = new PartnershipRequestConnectionDetail();

        uut.insertPartnerRequestConnectionDetail(detail);

        verify(mapper, times(1)).insertPartnerRequestConnectionDetail(detail);
    }

    @Test
    void insertPartnerRequestConnectionDetail_withNullDetail_passesToMapper() {
        uut.insertPartnerRequestConnectionDetail(null);

        verify(mapper, times(1)).insertPartnerRequestConnectionDetail(null);
    }

    // ========== Tests for updateCompanyGovernmentTaxId() ==========

    @Test
    void updateCompanyGovernmentTaxId_withValidData_updatesCompany() {
        Integer companyId = 100;
        String governmentTaxId = "TAX123";

        uut.updateCompanyGovernmentTaxId(companyId, governmentTaxId);

        verify(mapper, times(1)).updateCompanyGovernmentTaxId(companyId, governmentTaxId);
    }

    @Test
    void updateCompanyGovernmentTaxId_withNullData_passesToMapper() {
        uut.updateCompanyGovernmentTaxId(null, null);

        verify(mapper, times(1)).updateCompanyGovernmentTaxId(null, null);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "TAX123", "GST456"})
    void updateCompanyGovernmentTaxId_withVariousTaxIds_works(String governmentTaxId) {
        Integer companyId = 100;

        uut.updateCompanyGovernmentTaxId(companyId, governmentTaxId);

        verify(mapper, times(1)).updateCompanyGovernmentTaxId(companyId, governmentTaxId);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void updateCompanyGovernmentTaxId_withVariousCompanyIds_works(int companyId) {
        String governmentTaxId = "TAX123";

        uut.updateCompanyGovernmentTaxId(companyId, governmentTaxId);

        verify(mapper, times(1)).updateCompanyGovernmentTaxId(companyId, governmentTaxId);
    }

    // ========== Tests for getBusinessPartnershipAsConnectionRequest() ==========

    @Test
    void getBusinessPartnershipAsConnectionRequest_withValidIds_returnsConnectionRequest() {
        Integer customerCompanyId = 100;
        Integer carrierCompanyId = 200;
        
        CarrierConnectionRequest mockRequest = CarrierConnectionRequest.builder()
                .id(123)
                .sendNotification(true)
                .notificationEmailAddresses(Arrays.asList("test@example.com"))
                .build();

        when(migrationMapper.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId))
                .thenReturn(mockRequest);
        when(migrationMapper.getDataFieldAttribute(eq(customerCompanyId), eq(carrierCompanyId), anyInt()))
                .thenReturn("value");
        when(migrationMapper.getCustomerComments(123)).thenReturn("customer comment");
        when(migrationMapper.getCarrierComments(123)).thenReturn("carrier comment");
        when(migrationMapper.getAlias(customerCompanyId, carrierCompanyId)).thenReturn("alias");
        when(migrationMapper.getSharedAlias(customerCompanyId, carrierCompanyId)).thenReturn("shared alias");
        when(migrationMapper.getServices(123)).thenReturn(Arrays.asList("SI", "BL"));

        CarrierConnectionRequest result = uut.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);

        assertNotNull(result);
        assertEquals(0, result.getId()); // ID should be reset to 0
        assertTrue(result.isActive());
        assertNotNull(result.getFields());
        assertFalse(result.getFields().isEmpty());
        assertNotNull(result.getModules());
        
        verify(migrationMapper, times(1)).getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);
        verify(migrationMapper, times(5)).getDataFieldAttribute(eq(customerCompanyId), eq(carrierCompanyId), anyInt());
        verify(migrationMapper, times(1)).getCustomerComments(123);
        verify(migrationMapper, times(1)).getCarrierComments(123);
        verify(migrationMapper, times(1)).getAlias(customerCompanyId, carrierCompanyId);
        verify(migrationMapper, times(1)).getSharedAlias(customerCompanyId, carrierCompanyId);
        verify(migrationMapper, times(1)).getServices(123);
    }

    @Test
    void getBusinessPartnershipAsConnectionRequest_withSendNotificationFalse_clearsEmailAddresses() {
        Integer customerCompanyId = 100;
        Integer carrierCompanyId = 200;
        
        CarrierConnectionRequest mockRequest = CarrierConnectionRequest.builder()
                .id(123)
                .sendNotification(false)
                .notificationEmailAddresses(Arrays.asList("test@example.com"))
                .build();

        when(migrationMapper.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId))
                .thenReturn(mockRequest);
        when(migrationMapper.getDataFieldAttribute(anyInt(), anyInt(), anyInt())).thenReturn("value");
        when(migrationMapper.getCustomerComments(anyInt())).thenReturn(null);
        when(migrationMapper.getCarrierComments(anyInt())).thenReturn(null);
        when(migrationMapper.getAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getSharedAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getServices(anyInt())).thenReturn(null);

        CarrierConnectionRequest result = uut.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);

        assertNotNull(result);
        assertNotNull(result.getNotificationEmailAddresses());
        assertTrue(result.getNotificationEmailAddresses().isEmpty());
    }

    @Test
    void getBusinessPartnershipAsConnectionRequest_withNullEmailAddresses_handlesGracefully() {
        Integer customerCompanyId = 100;
        Integer carrierCompanyId = 200;
        
        CarrierConnectionRequest mockRequest = CarrierConnectionRequest.builder()
                .id(123)
                .sendNotification(true)
                .notificationEmailAddresses(null)
                .build();

        when(migrationMapper.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId))
                .thenReturn(mockRequest);
        when(migrationMapper.getDataFieldAttribute(anyInt(), anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getCustomerComments(anyInt())).thenReturn(null);
        when(migrationMapper.getCarrierComments(anyInt())).thenReturn(null);
        when(migrationMapper.getAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getSharedAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getServices(anyInt())).thenReturn(null);

        CarrierConnectionRequest result = uut.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);

        assertNotNull(result);
        assertNotNull(result.getFields());
    }

    @Test
    void getBusinessPartnershipAsConnectionRequest_withEmptyServices_handlesGracefully() {
        Integer customerCompanyId = 100;
        Integer carrierCompanyId = 200;
        
        CarrierConnectionRequest mockRequest = CarrierConnectionRequest.builder()
                .id(123)
                .sendNotification(true)
                .build();

        when(migrationMapper.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId))
                .thenReturn(mockRequest);
        when(migrationMapper.getDataFieldAttribute(anyInt(), anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getCustomerComments(anyInt())).thenReturn(null);
        when(migrationMapper.getCarrierComments(anyInt())).thenReturn(null);
        when(migrationMapper.getAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getSharedAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getServices(anyInt())).thenReturn(Collections.emptyList());

        CarrierConnectionRequest result = uut.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);

        assertNotNull(result);
        assertNotNull(result.getModules());
        assertTrue(result.getModules().isEmpty());
    }

    @Test
    void getBusinessPartnershipAsConnectionRequest_withNullServiceCodes_handlesGracefully() {
        Integer customerCompanyId = 100;
        Integer carrierCompanyId = 200;
        
        CarrierConnectionRequest mockRequest = CarrierConnectionRequest.builder()
                .id(123)
                .sendNotification(true)
                .build();

        when(migrationMapper.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId))
                .thenReturn(mockRequest);
        when(migrationMapper.getDataFieldAttribute(anyInt(), anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getCustomerComments(anyInt())).thenReturn(null);
        when(migrationMapper.getCarrierComments(anyInt())).thenReturn(null);
        when(migrationMapper.getAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getSharedAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getServices(anyInt())).thenReturn(Arrays.asList("SI", null, "BL"));

        CarrierConnectionRequest result = uut.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);

        assertNotNull(result);
        assertNotNull(result.getModules());
        assertEquals(2, result.getModules().size()); // null should be filtered out
    }

    @Test
    void getBusinessPartnershipAsConnectionRequest_setsIdToZero() {
        Integer customerCompanyId = 100;
        Integer carrierCompanyId = 200;
        
        CarrierConnectionRequest mockRequest = CarrierConnectionRequest.builder()
                .id(999)
                .sendNotification(true)
                .build();

        when(migrationMapper.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId))
                .thenReturn(mockRequest);
        when(migrationMapper.getDataFieldAttribute(anyInt(), anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getCustomerComments(anyInt())).thenReturn(null);
        when(migrationMapper.getCarrierComments(anyInt())).thenReturn(null);
        when(migrationMapper.getAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getSharedAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getServices(anyInt())).thenReturn(null);

        CarrierConnectionRequest result = uut.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);

        assertEquals(0, result.getId());
    }

    @Test
    void getBusinessPartnershipAsConnectionRequest_setsActiveToTrue() {
        Integer customerCompanyId = 100;
        Integer carrierCompanyId = 200;
        
        CarrierConnectionRequest mockRequest = CarrierConnectionRequest.builder()
                .id(123)
                .sendNotification(true)
                .build();

        when(migrationMapper.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId))
                .thenReturn(mockRequest);
        when(migrationMapper.getDataFieldAttribute(anyInt(), anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getCustomerComments(anyInt())).thenReturn(null);
        when(migrationMapper.getCarrierComments(anyInt())).thenReturn(null);
        when(migrationMapper.getAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getSharedAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getServices(anyInt())).thenReturn(null);

        CarrierConnectionRequest result = uut.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);

        assertTrue(result.isActive());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void getBusinessPartnershipAsConnectionRequest_withVariousCustomerIds_works(int customerCompanyId) {
        Integer carrierCompanyId = 200;
        
        CarrierConnectionRequest mockRequest = CarrierConnectionRequest.builder()
                .id(123)
                .sendNotification(true)
                .build();

        when(migrationMapper.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId))
                .thenReturn(mockRequest);
        when(migrationMapper.getDataFieldAttribute(anyInt(), anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getCustomerComments(anyInt())).thenReturn(null);
        when(migrationMapper.getCarrierComments(anyInt())).thenReturn(null);
        when(migrationMapper.getAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getSharedAlias(anyInt(), anyInt())).thenReturn(null);
        when(migrationMapper.getServices(anyInt())).thenReturn(null);

        CarrierConnectionRequest result = uut.getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);

        assertNotNull(result);
        verify(migrationMapper, times(1)).getBusinessPartnershipAsConnectionRequest(customerCompanyId, carrierCompanyId);
    }

    // ========== Tests for getBusinessPartners() ==========

    @Test
    void getBusinessPartners_withValidCustomerId_returnsPartnerList() {
        Integer customerCompanyId = 100;
        List<Integer> expectedPartners = Arrays.asList(200, 300, 400);

        when(migrationMapper.getBusinessPartners(customerCompanyId)).thenReturn(expectedPartners);

        List<Integer> result = uut.getBusinessPartners(customerCompanyId);

        assertEquals(expectedPartners, result);
        assertEquals(3, result.size());
        verify(migrationMapper, times(1)).getBusinessPartners(customerCompanyId);
    }

    @Test
    void getBusinessPartners_withNullId_returnsResult() {
        when(migrationMapper.getBusinessPartners(null)).thenReturn(Collections.emptyList());

        List<Integer> result = uut.getBusinessPartners(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(migrationMapper, times(1)).getBusinessPartners(null);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 100, 999})
    void getBusinessPartners_withVariousCustomerIds_works(int customerCompanyId) {
        List<Integer> mockPartners = Arrays.asList(200, 300);

        when(migrationMapper.getBusinessPartners(customerCompanyId)).thenReturn(mockPartners);

        List<Integer> result = uut.getBusinessPartners(customerCompanyId);

        assertEquals(mockPartners, result);
        verify(migrationMapper, times(1)).getBusinessPartners(customerCompanyId);
    }

    @Test
    void getBusinessPartners_withEmptyResult_returnsEmptyList() {
        Integer customerCompanyId = 100;

        when(migrationMapper.getBusinessPartners(customerCompanyId)).thenReturn(Collections.emptyList());

        List<Integer> result = uut.getBusinessPartners(customerCompanyId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(migrationMapper, times(1)).getBusinessPartners(customerCompanyId);
    }

    // ========== Combined integration-style tests ==========

    @Test
    void multipleOperations_workTogetherCorrectly() {
        // Get services
        when(mapper.getConnectionServices("100", "200")).thenReturn(Arrays.asList(new Service()));
        List<Service> services = uut.getConnectionServices("100", "200");
        assertNotNull(services);

        // Get business partner
        BusinessPartner partner = new BusinessPartner();
        partner.setBusinessPartnerId(50L);
        when(mapper.getBusinessPartner(100, 200)).thenReturn(partner);
        BusinessPartner retrievedPartner = uut.getBusinessPartner(100, 200);
        assertNotNull(retrievedPartner);

        // Upsert business partner
        uut.upsertBusinessPartner(partner);

        // Update partner mapping
        PartnerMapping mapping = new PartnerMapping();
        uut.updatePartnerMapping(mapping);

        // Verify all operations
        verify(mapper, times(1)).getConnectionServices("100", "200");
        verify(mapper, times(1)).getBusinessPartner(100, 200);
        verify(mapper, times(1)).updateBusinessPartner(partner);
        verify(mapper, times(1)).updatePartnerMapping(mapping);
    }
}
