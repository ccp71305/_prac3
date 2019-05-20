package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.AdditionalAnswers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SupplyUpdaterTest {
    @Mock
    private SupplyDao supplyDao;

    @Mock
    private TenantContext tenantContext;

    @Mock
    private SupplyOutboundEnricher supplyEnricher;

    @Mock
    private AuditFactory auditFactory;

    private SupplyUpdater supplyUpdater;

    @Before
    public void before() {
        given(tenantContext.test(any())).willReturn(true);
        supplyUpdater = new SupplyUpdater(
                supplyDao,
                supplyEnricher,
                auditFactory);
    }

    @Test
    public void shouldReturnSupplyWithUpdatedComments() throws Exception {
        //given
        final String supplyId = "hashkey";
        when(supplyDao.findOne(supplyId)).thenReturn(Optional.of(createSupply(supplyId, "Abracadabra")));
        when(supplyDao.save(any())).then(AdditionalAnswers.returnsFirstArg());

        //when
        String comment = "Bibbidi-Bobbidi-Boo";
        Supply updated = supplyUpdater.update(tenantContext, createSupply(supplyId, comment));

        //then
        assertThat(updated.getDetails().getComments()).isEqualTo(comment);
    }

    private Supply createSupply(String supplyId, String comments) {
        return Supply.builder()
                .uniqueId(supplyId)
                .details(SupplyDetails.builder()
                        .contractId("contractId")
                        .comments(comments)
                        .build())
                .build();
    }
}