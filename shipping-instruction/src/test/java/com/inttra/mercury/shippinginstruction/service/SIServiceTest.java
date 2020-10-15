package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.shippinginstruction.dao.EDIReconcile;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.resources.SummaryResponse;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SIServiceTest {

    private SIService siService;
    @Mock
    private EDIReconcileDao ediReconcileDao;
    @Mock
    private SIElasticSearchService SIElasticSearchService;
    @Mock
    private SIDraftDao siDraftDao;

    @Before
    public void setUp() {
        siService = new SIService(SIElasticSearchService, ediReconcileDao, siDraftDao);
        when(SIElasticSearchService.getSISummary(any(), any())).thenReturn(new ElasticSearchResponse(1, 1, Arrays.asList("12345")));
        when(ediReconcileDao.getEDIReconcile(any())).thenReturn(Arrays.asList(
                new EDIReconcile("", "ACCEPTED", ""),
                new EDIReconcile("", "REJECTED", ""),
                new EDIReconcile("", "PENDING", ""),
                new EDIReconcile("", "PENDING", "")
        ));
        SIDraftResponse response = new SIDraftResponse();
        //when(siService.save(any())).thenReturn(any());
    }

    @Test
    public void shouldInvokeESService() {
        siService.getSISummary(12345, 7);
        verify(SIElasticSearchService).getSISummary(any(), any());
    }

    @Test
    public void shouldInvokeDBService() {
        siService.getSISummary(12345, 7);
        verify(ediReconcileDao).getEDIReconcile(any());
    }

    @Test
    public void shouldMatchSummaryResponse() {
        SummaryResponse response = siService.getSISummary(12345, 7);
        Assertions.assertThat(response.getAcceptedStatusCount()).isEqualTo(1);
        Assertions.assertThat(response.getSubmittedStatusCount()).isEqualTo(1);
    }

    @Test
    public void createSIDraft() {
        SIDraft siDraft = new SIDraft();
        SIDraftResponse response = siService.save(siDraft);
        System.out.println("response.getSiDraftID() value:"+response);
        Assertions.assertThat(response.getSiDraftID()).isNotBlank();
    }
}
