package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.GeographyDao;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.ReportRequestDao;
import com.inttra.mercury.selfservicereportsengine.engine.utils.ResourceHelper;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.BadRequestException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class ReportRequestServiceTest {

    private ReportRequestService reportRequestService;
    private ReportRequestDao reportRequestDao;
    private GeographyDao geographyDao;

    @Before
    public void setup(){
        reportRequestDao = mock(ReportRequestDao.class);
        geographyDao = mock(GeographyDao.class);
        reportRequestService = new ReportRequestService(reportRequestDao, geographyDao);
    }

    @Test
    public void getNewRequests() {

        ReportRequest request1 =  ReportRequest.builder()
                .reportShortName("BK_DETAIL")
                .requestId(10001L)
                .reportName("Booking request detail")
                .build();
        ReportRequest request2 =  ReportRequest.builder()
                .reportShortName("BK_DETAIL")
                .requestId(10002L)
                .reportName("Booking request detail")
                .build();

        when(reportRequestDao.getNewRequests(anyInt())).thenReturn(Arrays.asList(request1, request2));

        List<ReportRequest> reportRequestList =  reportRequestService.getNewRequests(2);
        Assert.assertNotNull(reportRequestList);
        Assert.assertEquals(2, reportRequestList.size());
        Assert.assertTrue(reportRequestList.stream().anyMatch(request -> request.getRequestId().longValue() == 10001L));
        Assert.assertTrue(reportRequestList.stream().anyMatch(request -> request.getRequestId().longValue() == 10002L));

        when(reportRequestDao.getNewRequests(anyInt())).thenReturn(Collections.emptyList());
        List<ReportRequest> reportRequestListEmpty =  reportRequestService.getNewRequests(2);
        Assert.assertNotNull(reportRequestListEmpty);
        Assert.assertTrue(reportRequestListEmpty.isEmpty());
        verify(reportRequestDao, times(2)).getNewRequests(anyInt());
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void getRequestParameters() throws Exception {
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/requestparameters.json"), RequestParameters.class);
        when(reportRequestDao.getRequestParameters(eq(10001L))).thenReturn(testRequestParameters);

        RequestParameters requestParameters = reportRequestService.getRequestParameters(10001L);
        Assert.assertNotNull(requestParameters);
        Assert.assertNotNull(requestParameters.getRequestParameterList());
        Assert.assertEquals(20, requestParameters.getRequestParameterList().size());
        verify(reportRequestDao, times(1)).getRequestParameters(eq(10001L));
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getRequestParametersEx1() {
        RequestParameters testRequestParameters = null;
        when(reportRequestDao.getRequestParameters(eq(10001L))).thenReturn(testRequestParameters);
        RequestParameters requestParameters = reportRequestService.getRequestParameters(10001L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getRequestParametersEx2() throws IOException {
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/requestparameters.json"), RequestParameters.class);
        testRequestParameters.setRequestParameterList(Collections.emptyList());
        when(reportRequestDao.getRequestParameters(eq(10001L))).thenReturn(testRequestParameters);
        RequestParameters requestParameters = reportRequestService.getRequestParameters(10001L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getRequestParametersEx3() throws IOException {
        RequestParameters testRequestParameters = JsonSupport.fromJson(ResourceHelper.getResourceAsString("samples/requestparameters.json"), RequestParameters.class);
        testRequestParameters.setReportName(null);
        when(reportRequestDao.getRequestParameters(eq(10001L))).thenReturn(testRequestParameters);
        RequestParameters requestParameters = reportRequestService.getRequestParameters(10001L);
    }

    @Test
    public void updateStatusToBeginProcessing() {
        reportRequestService.updateStatusToBeginProcessing(10001L);
        verify(reportRequestDao, times(1)).updateRequestStatusToBeginProcessing(eq(10001L));
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void updateStatusToEndProcessing() {
        reportRequestService.updateStatusToEndProcessing(10001L);
        verify(reportRequestDao, times(1)).updateRequestStatusToEndProcessing(eq(10001L));
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void updateStatusToErrored() {
        reportRequestService.updateStatusToErrored(10001L);
        verify(reportRequestDao, times(1)).updateRequestStatusToErrored(eq(10001L));
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void persistReportResults() {
        reportRequestService.persistReportResults(10001L, "XLSX", "testcontent".getBytes());
        verify(reportRequestDao, times(1)).persistResults(anyLong(), anyString(), anyLong(), any());
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test
    public void reprocessRequest() {
        when(reportRequestDao.isRequestPresent(anyLong())).thenReturn(true);
        when(reportRequestDao.getReprocessCount(anyLong())).thenReturn(2);
        reportRequestService.reprocessRequest(10001L);
        verify(reportRequestDao, times(1)).isRequestPresent(anyLong());
        verify(reportRequestDao, times(1)).getReprocessCount(anyLong());
        verify(reportRequestDao, times(1)).reprocessRequest(anyLong());
        verifyNoMoreInteractions(reportRequestDao);
    }

    @Test(expected = BadRequestException.class)
    public void reprocessRequestEx1() {
        when(reportRequestDao.isRequestPresent(anyLong())).thenReturn(false);
        reportRequestService.reprocessRequest(10001L);
    }

    @Test(expected = BadRequestException.class)
    public void reprocessRequestEx2() {
        when(reportRequestDao.isRequestPresent(anyLong())).thenReturn(true);
        when(reportRequestDao.getReprocessCount(anyLong())).thenReturn(9);
        reportRequestService.reprocessRequest(10001L);
    }
}