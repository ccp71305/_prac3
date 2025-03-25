package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.paymentterms.model.PaymentTermStatusType;
import com.inttra.mercury.paymentterms.model.PaymentTerms;
import com.inttra.mercury.paymentterms.model.PaymentTermsPopup;
import com.inttra.mercury.paymentterms.persistence.PaymentTermsDao;
import com.inttra.mercury.paymentterms.service.PaymentTermsService;
import com.inttra.mercury.user.service.MercuryUserService;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)

public class PaymentTermsServiceTest {
    private static SecurityContext securityContext;

    private PaymentTermsService paymentTermsService;
    @Mock
    private PaymentTermsDao paymentTermsDao;
    @Mock
    private AuditTrailService auditTrailService;
    @Mock
    private MercuryUserService mercuryUserService;

    @BeforeClass
    public static void before() {
        securityContext = mock(SecurityContext.class);
    }

    @Before
    public void setUp() {
        paymentTermsService = new PaymentTermsService(paymentTermsDao, auditTrailService, mercuryUserService);
    }

    @Test
    public void getPaymentTerms() {
        PaymentTerms paymentTerms = new PaymentTerms();
        paymentTerms.setEnrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus());
        paymentTerms.setDeadlineDate(new Date());
        paymentTerms.setEnrolledDate(new Date());
        when(paymentTermsDao.getPaymentTerms(anyInt(), anyInt(), anyBoolean())).thenReturn(paymentTerms);
        PaymentTermsPopup paymentTermsPopup = paymentTermsService.getPaymentTerms(1, 1, false);
        Assert.assertEquals(paymentTermsPopup.isDisplayPaymentTerms(),true);

    }
}
