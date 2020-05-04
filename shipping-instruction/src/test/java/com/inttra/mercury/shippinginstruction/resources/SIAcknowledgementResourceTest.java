package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.shippinginstruction.service.SIService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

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
    private SIService siService;

    @Mock
    private SIDao siDao;

    private SIAcknowledgementRequest request;

    @Mock
    SecurityContext securityContext;

    @Before
    public void setUp() {
        request = new SIAcknowledgementRequest();
        request.setSiInttraReference("12345");
        request.setStatus("accepted");

        InttraPrincipal actor = new InttraPrincipal();
        actor.setCompanyId(12345);
        when(securityContext.getUserPrincipal()).thenReturn(actor);
    }

    @Test
    public void shouldUpdateAcknowledgement() {
        //given
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService, siDao);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("12345");
        when(siDao.findByInttraReferenceNumber(any())).thenReturn(Collections.singletonList(siVersion));
        when(siService.updateSIAcknowledge(eq("12345"), eq("accepted"))).thenReturn(true);

        //when
        Boolean response = siAcknowledgementResource.updateSIAcknowledge(securityContext, request);

        //then
        assertThat(response).isTrue();
    }

    @Test(expected = ForbiddenException.class)
    public void shouldReturmForbiddenError() {
        //given
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService, siDao);
        SIVersion siVersion = new SIVersion();
        siVersion.setCarrierId("54321");
        when(siDao.findByInttraReferenceNumber(any())).thenReturn(Collections.singletonList(siVersion));

        //when then
        siAcknowledgementResource.updateSIAcknowledge(securityContext, request);
    }

    @Test(expected = NotFoundException.class)
    public void shouldReturmNotFoundError() {
        //given
        SIAcknowledgementResource siAcknowledgementResource = new SIAcknowledgementResource(siService, siDao);
        when(siDao.findByInttraReferenceNumber(any())).thenReturn(Collections.emptyList());

        //when then
        siAcknowledgementResource.updateSIAcknowledge(securityContext, request);
    }
}
