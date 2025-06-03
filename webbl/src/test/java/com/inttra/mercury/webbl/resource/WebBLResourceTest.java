package com.inttra.mercury.webbl.resource;


import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.webbl.dao.BLDao;
import com.inttra.mercury.webbl.elasticsearch.ElasticSearchService;
import com.inttra.mercury.webbl.elasticsearch.model.BLSearchResult;
import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.model.BLContract;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.util.Json;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebBLResourceTest {

    private ElasticSearchService elasticSearchService;
    private BLDao dao;
    private WebBLPDFInboundProcessorTask processorTask;
    private WebBLResource resource;
    private SecurityContext securityContext;
    private InttraPrincipal principal;

    @BeforeEach
    void setUp() {
        elasticSearchService = mock(ElasticSearchService.class);
        dao = mock(BLDao.class);
        processorTask = mock(WebBLPDFInboundProcessorTask.class);
        resource = new WebBLResource(processorTask, elasticSearchService, dao);
        securityContext = mock(SecurityContext.class);
        principal = mock(InttraPrincipal.class);
    }

    @Test
    void getBillofLading_shouldReturnForbidden_whenCompanyIdNot1000() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(2000);

        Response response = resource.getBillofLading(securityContext, "BL123", 1);

        assertThat(response.getStatus()).isEqualTo(Response.Status.FORBIDDEN.getStatusCode());
    }

    @Test
    void getBillofLading_shouldReturnNotFound_whenNoSearchResult() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(1000);
        when(elasticSearchService.findBillOfLadingIdByReference(any(Reference.class), anyInt()))
                .thenReturn(Optional.empty());

        Response response = resource.getBillofLading(securityContext, "BL123", 1);

        assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void getBillofLading_shouldReturnNotFound_whenNoBLVersion() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(1000);

        BLSearchResult searchResult = new BLSearchResult();
        searchResult.setId("id1");
        when(elasticSearchService.findBillOfLadingIdByReference(any(Reference.class), anyInt()))
                .thenReturn(Optional.of(searchResult));
        when(dao.load("id1")).thenReturn(List.of());

        Response response = resource.getBillofLading(securityContext, "BL123", 1);

        assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());
    }

    @Test
    void getBillofLading_shouldReturnOk_whenBLVersionFound() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(1000);

        BLSearchResult searchResult = new BLSearchResult();
        searchResult.setId("id1");
        when(elasticSearchService.findBillOfLadingIdByReference(any(Reference.class), anyInt()))
                .thenReturn(Optional.of(searchResult));

        BLContract contract = new BLContract();
        BLVersion blVersion = new BLVersion();
        blVersion.setMessage(Json.toJsonString(contract));
        blVersion.setSequenceNumber("FinalTransmission");
        blVersion.setExpiresOn(Date.from(Instant.now()));
        when(dao.load("id1")).thenReturn(List.of(blVersion));

        Response response = resource.getBillofLading(securityContext, "BL123", 1);

        assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());
        assertThat(response.getEntity()).isInstanceOf(BLContract.class);
    }

    @Test
    void getRelavantBLVersion_shouldReturnFinalTransmissionIfExists() throws Exception {
        BLVersion v1 = new BLVersion();
        v1.setSequenceNumber("Draft");
        v1.setExpiresOn(Date.from(Instant.now().minusSeconds(100)));
        BLVersion v2 = new BLVersion();
        v2.setSequenceNumber("FinalTransmission");
        v2.setExpiresOn(Date.from(Instant.now()));

        var method = WebBLResource.class.getDeclaredMethod("getRelavantBLVersion", List.class);
        method.setAccessible(true);
        BLVersion result = (BLVersion) method.invoke(resource, List.of(v1, v2));
        assertThat(result.getSequenceNumber()).isEqualTo("FinalTransmission");
    }

    @Test
    void getRelavantBLVersion_shouldReturnLatestIfNoFinalTransmission() throws Exception {
        BLVersion v1 = new BLVersion();
        v1.setSequenceNumber("Draft");
        v1.setExpiresOn(Date.from(Instant.now().minusSeconds(100)));
        BLVersion v2 = new BLVersion();
        v2.setSequenceNumber("Draft");
        v2.setExpiresOn(Date.from(Instant.now()));
        List<BLVersion> version = List.of(v1, v2);

        var method = WebBLResource.class.getDeclaredMethod("getRelavantBLVersion", List.class);
        method.setAccessible(true);
        BLVersion result = (BLVersion) method.invoke(resource, version);
        assertThat(result.getExpiresOn()).isEqualTo(v2.getExpiresOn());

        version = null;
         result = (BLVersion) method.invoke(resource, version);
         assertThat(result).isNull();
    }


    @Test
    void getRelavantBLVersionExceptionCases() {
        InttraPrincipal principal = mock(InttraPrincipal.class);
        when(principal.getCompanyId()).thenReturn(802442);
        doReturn(principal).when(securityContext).getUserPrincipal();
        Response response = resource.getBillofLading(securityContext, "BL123", 1);
        assertThat(response.getStatus()).isEqualTo(Response.Status.FORBIDDEN.getStatusCode());


        when(principal.getCompanyId()).thenReturn(1000);
        doReturn(principal).when(securityContext).getUserPrincipal();
        resource.getBillofLading(securityContext, "BL123", 1);
        verify(principal, times(2)).getCompanyId();

        doReturn(null).when(securityContext).getUserPrincipal();
        resource.getBillofLading(securityContext, "BL123", 1);
        verify(principal, times(2)).getCompanyId();
    }
}