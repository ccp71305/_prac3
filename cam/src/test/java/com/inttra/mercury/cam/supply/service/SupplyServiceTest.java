package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.NotFoundException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SupplyServiceTest {
    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;

    @Mock
    private SupplyDao supplyDao;

    @Mock
    private SupplyExternalDataCollector collector;

    @Mock
    private SupplyExternalDataValidator validator;

    @Mock
    private User user;

    private final AuditService auditService = new AuditService();

    private SupplyService supplyService;

    @Before
    public void before() {
        supplyService = new SupplyService(
                supplyDao,
                networkParticipantServiceClient,
                collector,
                validator,
                new SupplyFactory(auditService),
                auditService);
    }

    @Test
    public void shouldCallDeleteSupply() throws Exception {
        //given
        final String supplyId = "hashkey";
        when(supplyDao.findOne(supplyId)).thenReturn(Optional.of(Supply.builder().uniqueId(supplyId).build()));

        //when
        supplyService.delete(supplyId, user);

        //then
        verify(supplyDao).delete(supplyId);
    }

    @Test
    public void shouldNotDeleteNonExistingSupply() throws Exception {
        //when/then
        assertThatThrownBy(() -> supplyService.delete("non-existing-supply-id", user))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    public void shouldNotDeleteAllocatedSupply() throws Exception {
        final String supplyId = "hashkey";

        when(supplyDao.findOne(supplyId)).thenReturn(Optional.of(Supply.builder()
                .uniqueId(supplyId)
                .teuQuantity(50)
                .teuAllocated(20)
                .build()));

        //then
        assertThatThrownBy(() -> supplyService.delete(supplyId, user))
                .isInstanceOf(SupplyService.CannotDeleteSupplyException.class);
    }
}
