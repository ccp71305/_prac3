package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.shippinginstruction.service.SIService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;

import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SIAcknowledgementResourceTest {

    @Mock
    private SIDao siDao;

    private SIAcknowledgementRequest request;

    @Mock
    SecurityContext securityContext;

    @Before
    public void setUp() {
        request = new SIAcknowledgementRequest();
        request.setSiInttraReference("12345");
        request.setStatus(SIAcknowledgementStatus.ACCEPTED);

        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(actor);
    }

    @Test
    public void shouldUpdateAcknowledgement() {
        //given
        EDIReconcileDao ediReconcileDao = Mockito.mock(EDIReconcileDao.class);
        SIService siService = new SIService(null, ediReconcileDao, null, null, null, siDao);
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        request.setSiInttraReference("123");
        request.setStatus(SIAcknowledgementStatus.ACCEPTED);
        when(siDao.findByInttraReferenceNumber("123")).thenReturn(Collections.singletonList(siVersion));
        when(ediReconcileDao.updateReconcile("123", SIAcknowledgementStatus.ACCEPTED)).thenReturn(true);

        //when
        Boolean response = siAcknowledgementResource.updateSIAcknowledge(securityContext, request);

        //then
        assertThat(response).isTrue();
    }

    @Test(expected = ForbiddenException.class)
    public void shouldReturmForbiddenError() {
        //given
        SIService siService = new SIService(null, null, null, null, null, siDao);
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("54321");
        when(siDao.findByInttraReferenceNumber(any())).thenReturn(Collections.singletonList(siVersion));

        //when then
        siAcknowledgementResource.updateSIAcknowledge(securityContext, request);
    }

    @Test(expected = NotFoundException.class)
    public void shouldReturmNotFoundError() {
        //given
        SIService siService = new SIService(null, null, null, null, null, siDao);
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService);
        //when(siService.updateSIAcknowledge("12345", (InttraPrincipal) securityContext.getUserPrincipal(), request)).thenReturn(true);
        when(siDao.findByInttraReferenceNumber(any())).thenReturn(Collections.emptyList());

        //when then
        siAcknowledgementResource.updateSIAcknowledge(securityContext, request);
    }
}
