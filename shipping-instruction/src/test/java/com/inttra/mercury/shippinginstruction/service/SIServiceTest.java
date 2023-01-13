package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.shippinginstruction.dao.EDIReconcile;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Reference;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransportDetail;
import com.inttra.mercury.shippinginstruction.model.Common.Cargo;
import com.inttra.mercury.shippinginstruction.model.Common.Party;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.resources.SIResource;
import com.inttra.mercury.shippinginstruction.resources.SummaryResponse;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.stubbing.Answer;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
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

    private SIDraft siDraft;

    private SIDraftResponse siDraftResponse;
    @Mock
    private  NetworkService networkService;
    @Mock
    private SIInttraService siInttraService;

    @Before
    public void setUp() {
        siService = new SIService(SIElasticSearchService, ediReconcileDao, siDraftDao,networkService,siInttraService, null);
        when(SIElasticSearchService.getSISummary(any(), any())).thenReturn(new ElasticSearchResponse(1, 1, Arrays.asList("12345")));
        when(ediReconcileDao.getEDIReconcile(any())).thenReturn(Arrays.asList(
                new EDIReconcile("", "ACCEPTED", ""),
                new EDIReconcile("", "REJECTED", ""),
                new EDIReconcile("", "PENDING", ""),
                new EDIReconcile("", "PENDING", "")
        ));

        siDraft = prepSIDraft();
        siDraftResponse = SIDraftResponse.builder().siDraft(siDraft).build();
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
        siDraftResponse.setSiDraftID("1234");
        given(siDraftDao.save(any(),any(SIDraft.class))).willReturn(siDraftResponse);
        SIDraftResponse response = siService.save(siDraft);
        assertEquals("1234",response.getSiDraftID());
    }

    @Test
    public void getSIDraftByID() {
        siDraftResponse.setSiDraftID("1234");
        when(siDraftDao.getSIDraftByID("1234")).thenReturn(siDraftResponse);
        SIDraftResponse response = siService.getSIDraftByID("1234");
        assertEquals("1234",response.getSiDraftID());
    }

    @Test
    public void updateSIID() {
        siDraftResponse.setSiID("1234567");
        when(siDraftDao.updateSIID("1234","1234567")).thenReturn(siDraftResponse);
        SIDraftResponse response = siService.updateSIID("1234","1234567");
        assertEquals("1234567",response.getSiID());
    }

    private SIDraft prepSIDraft(){
        Cargo cargo = mock(Cargo.class);
        Party party = mock(Party.class);
        Reference reference = mock(Reference.class);
        TransportDetail transportDetail = mock(TransportDetail.class);

        SIDraft request = new SIDraft();
        request.setCargo(Arrays.asList(cargo));
        request.setParties(Arrays.asList(party));
        request.setReferences(Arrays.asList(reference));
        request.setTransportDetail(transportDetail);
        return request;
    }
}
