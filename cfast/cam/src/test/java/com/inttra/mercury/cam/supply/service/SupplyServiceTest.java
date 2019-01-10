package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.NotFoundException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SupplyServiceTest {

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;

    @Mock
    private SupplyDao supplyDao;

    @Mock
    private ContractService contractService;

    @Mock
    private SupplyExternalDataCollector collector;

    @Mock
    private SupplyExternalDataValidator validator;

    @Mock
    private TenantContext tenantContext;

    @Mock
    private SupplyOutboundEnricher supplyEnricher;

    @Mock
    private ContractTrackerService contractTrackerService;

    @Mock
    private AuditService auditServiceMock;

    @Mock
    private AuditFactory auditFactory;

    private SupplyService supplyService;

    @Before
    public void before() {
        given(tenantContext.test(any())).willReturn(true);
        SupplyFactory supplyFactory = new SupplyFactory(auditFactory, collector, validator, new RandomIdFactory());
        supplyService = new SupplyService(
                supplyDao,
                networkParticipantServiceClient,
                supplyEnricher,
                contractTrackerService,
                contractService,
                auditServiceMock, auditFactory,
                new SupplySaveService(supplyDao, supplyFactory, contractTrackerService));
    }

    @Test
    public void shouldCallDeleteSupply() throws Exception {
        //given
        final String supplyId = "hashkey";
        when(supplyDao.findOne(supplyId)).thenReturn(Optional.of(Supply.builder()
                .uniqueId(supplyId)
                .details(SupplyDetails.builder().contractId("contractId").build())
                .build()));

        //when
        supplyService.delete(tenantContext, supplyId);

        //then
        verify(supplyDao).delete(supplyId);
    }

    @Test
    public void shouldNotDeleteNonExistingSupply() throws Exception {
        //when/then
        assertThatThrownBy(() -> supplyService.delete(tenantContext,"non-existing-supply-id"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    public void shouldNotDeleteAllocatedSupply() throws Exception {
        final String supplyId = "hashkey";

        when(supplyDao.findOne(supplyId)).thenReturn(Optional.of(Supply.builder()
                .uniqueId(supplyId)
                .teuQuantity(50)
                .allocations(ImmutableList.of(Allocation.builder()
                        .quantity(20)
                        .build()))
                .build()));

        //then
        assertThatThrownBy(() -> supplyService.delete(tenantContext, supplyId))
                .isInstanceOf(SupplyService.CannotDeleteSupplyException.class);
    }

    @Test
    public void shouldEnrichSearchWithPortsIfSupplyIsByService() {
        //when
        supplyService.findRange(tenantContext,
                YearAndWeek.valueOf(201740), YearAndWeek.valueOf(201742));

        //then
        verify(supplyEnricher).enrich(anyList());
    }

    @Test
    public void shouldEnrichSupplyPortsIfSupplyIsByService() {
        //given
        when(supplyDao.findOne("hash")).thenReturn(Optional.of(Supply.builder()
                .uniqueId("hash").build()));

        //when
        supplyService.findOne(tenantContext, "hash");

        //then
        verify(supplyEnricher).enrich(any(Supply.class));
    }

}
