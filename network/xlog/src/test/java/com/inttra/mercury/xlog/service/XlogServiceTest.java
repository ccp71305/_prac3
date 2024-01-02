package com.inttra.mercury.xlog.service;

import com.inttra.mercury.util.ResourceHelper;
import com.inttra.mercury.xlog.model.Xlog;
import com.inttra.mercury.xlog.model.XlogAttribute;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.model.XlogEntity;
import com.inttra.mercury.xlog.model.XlogEvent;
import com.inttra.mercury.xlog.model.XlogEventArchive;
import com.inttra.mercury.xlog.model.XlogEventAttribute;
import com.inttra.mercury.xlog.model.XlogEventDetail;
import com.inttra.mercury.xlog.model.XlogRevision;
import com.inttra.mercury.xlog.model.XlogTransaction;
import com.inttra.mercury.xlog.persistence.XlogDao;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collections;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class XlogServiceTest {

    private XlogDao xlogDao = mock(XlogDao.class);
    private XlogService xlogService;

    private static final String XLOG_SAMPLES_PATH_PATTERN = "xlogSamples/%s";

    @BeforeEach
    public void setUp() throws Exception {
        when(xlogDao.getXlog(any())).thenReturn(getXlogMockObject("xlog.json", Xlog.class));
        when(xlogDao.getXlogAttributelistByXlogId(any())).thenReturn(Collections.singletonList(getXlogMockObject("xlogattribute.json", XlogAttribute.class)));
        when(xlogDao.getXlogEntityListByXlogId(any())).thenReturn(Collections.singletonList(getXlogMockObject("xlogentity.json", XlogEntity.class)));
        when(xlogDao.getXlogEventListByXlogId(any())).thenReturn(Collections.singletonList(getXlogMockObject("xlogevent.json", XlogEvent.class)));
        when(xlogDao.getXlogEventArchiveListByEventId(any())).thenReturn(Collections.singletonList(getXlogMockObject("xlogeventarchive.json", XlogEventArchive.class)));
        when(xlogDao.getXlogEventAttributeListByEventId(any())).thenReturn(Collections.singletonList(getXlogMockObject("xlogeventattribute.json", XlogEventAttribute.class)));
        when(xlogDao.getXlogEventDetailListByEventId(any())).thenReturn(Collections.singletonList(getXlogMockObject("xlogeventdetail.json", XlogEventDetail.class)));
        when(xlogDao.getXlogRevisionByRevisionId(any())).thenReturn(getXlogMockObject("xlogrevision.json", XlogRevision.class));
        when(xlogDao.getXlogRevisionByRevisionId(anyString(), any())).thenReturn(getXlogMockObject("xlogrevision.json", XlogRevision.class));
        when(xlogDao.getXlogTransactionByTransactionId(anyString(), anyInt())).thenReturn(getXlogMockObject("xlogtransaction.json", XlogTransaction.class));
        when(xlogDao.getXlogTransactionByTransactionId(any())).thenReturn(getXlogMockObject("xlogtransaction.json", XlogTransaction.class));

        when(xlogDao.getXlogAttributeSequenceFromDB()).thenReturn(getRandomNumber());
        when(xlogDao.getXlogEntitySequenceFromDB()).thenReturn(getRandomNumber());
        when(xlogDao.getXlogEventArchiveSequenceFromDB()).thenReturn(getRandomNumber());
        when(xlogDao.getXlogEventAttributeSequenceFromDB()).thenReturn(getRandomNumber());
        when(xlogDao.getXlogEventDetailSequenceFromDB()).thenReturn(getRandomNumber());
        when(xlogDao.getXlogEventSequenceFromDB()).thenReturn(getRandomNumber());
        when(xlogDao.getXlogRevisionSequenceFromDB()).thenReturn(getRandomNumber());
        when(xlogDao.getXlogSequenceFromDB()).thenReturn(getRandomNumber());
        when(xlogDao.getXlogTransactionSequenceFromDB()).thenReturn(getRandomNumber());

        xlogService = new XlogService(xlogDao);
    }


    @Test
    public void getXlogDetail() {
        XlogDetail xlogDetail = xlogService.getXlogDetail(new BigDecimal( 12344));
        assertNotNull(xlogDetail);
        assertNotNull(xlogDetail.getXlog());
        assertNotNull(xlogDetail.getXlogAttributeList());
        assertEquals(1, xlogDetail.getXlogAttributeList().size());
        assertNotNull(xlogDetail.getXlogEntityList());
        assertEquals(1, xlogDetail.getXlogEntityList().size());
        assertNotNull(xlogDetail.getXlogEventList());
        assertEquals(1, xlogDetail.getXlogEventList().size());
        assertNotNull(xlogDetail.getXlogRevision());
        assertNotNull(xlogDetail.getXlogTransaction());
        assertNotNull(xlogDetail.getXlogStatus());
    }

    @Test
    public void fieldRestrictionCheck() {
        Xlog xlog = Xlog.builder().customerCompanyName("customerCompanyNamecustomerCompanyNamecustomerCompanyNamecustomerCompanyNamecustomerCompanyNamecustomerCompanyName")
                .carrierCompanyName("carrierCompanyName99carrierCompanyName99carrierCompanyName99")
                .build();
        xlogService.fieldRestrictionCheck(xlog);
        assertNotNull(xlog);
        assertNotNull(xlog.getCustomerCompanyName());
        assertEquals(80, xlog.getCustomerCompanyName().length());
        assertNotNull(xlog.getCarrierCompanyName());
        assertEquals(60, xlog.getCarrierCompanyName().length());
    }

    private <T> T getXlogMockObject(String jsonFile, Class<T> tClass) throws IOException {
        return ResourceHelper.getJsonResource(String.format(XLOG_SAMPLES_PATH_PATTERN, jsonFile), tClass);
    }

    private BigDecimal getRandomNumber() {
        return new BigDecimal(new BigInteger(64, new Random()));
    }


    @Test
    public void createXlg() throws IOException {
        XlogDetail detail = getXlogMockObject("xlogdetail-create.json", XlogDetail.class);

        Mockito.doReturn(null).doReturn(getXlogMockObject("xlogtransaction.json", XlogTransaction.class))
                .when(xlogDao).getXlogTransactionByTransactionId(anyString(), anyInt());

        Mockito.doReturn(null).doReturn(getXlogMockObject("xlogrevision.json", XlogRevision.class))
                .when(xlogDao).getXlogRevisionByRevisionId(anyString(), any());

        xlogService.createXLOG(detail);
        verify(xlogDao, times(2)).getXlogTransactionByTransactionId(anyString(), anyInt());
        verify(xlogDao).getXlogTransactionSequenceFromDB();
        verify(xlogDao).insertXlogTransaction(any(XlogTransaction.class));


        verify(xlogDao, times(2)).getXlogRevisionByRevisionId(anyString(), any());
        verify(xlogDao).getXlogRevisionSequenceFromDB();
        verify(xlogDao).insertXlogRevision(any(XlogRevision.class));

        verify(xlogDao).getXlogSequenceFromDB();
        verify(xlogDao).insertXlog(any(Xlog.class));

        verify(xlogDao).getXlogAttributeSequenceFromDB();
        verify(xlogDao).insertXlogAttribute(any(XlogAttribute.class));

        verify(xlogDao).getXlogEntitySequenceFromDB();
        verify(xlogDao).insertXlogEntity(any(XlogEntity.class));

        verify(xlogDao).getXlogEventSequenceFromDB();
        verify(xlogDao).insertXlogEvent(any(XlogEvent.class));

        verify(xlogDao).getXlogEventDetailSequenceFromDB();
        verify(xlogDao).insertXlogEventDetail(any(XlogEventDetail.class));

        verify(xlogDao).getXlogEventAttributeSequenceFromDB();
        verify(xlogDao).insertXlogEventAttribute(any(XlogEventAttribute.class));

        verify(xlogDao).getXlogEventArchiveSequenceFromDB();
        verify(xlogDao).insertXlogEventArchive(any(XlogEventArchive.class));

        verifyNoMoreInteractions(xlogDao);

    }

    @Test
    public void updateXlog() throws IOException {
        XlogDetail detail = getXlogMockObject("xlogdetail-update.json", XlogDetail.class);
        xlogService.updateXLOG(detail);

        verify(xlogDao).getXlogTransactionByTransactionId(anyString(), anyInt());
        verify(xlogDao).getXlogRevisionByRevisionId(anyString(), any());
        verify(xlogDao).updateXlog(any(Xlog.class));
        verify(xlogDao).updateXlogAttribute(any(XlogAttribute.class));

        verify(xlogDao).getXlogEntitySequenceFromDB();
        verify(xlogDao).insertXlogEntity(any(XlogEntity.class));

        verify(xlogDao).getXlogEventSequenceFromDB();
        verify(xlogDao).insertXlogEvent(any(XlogEvent.class));

        verify(xlogDao).getXlogEventDetailSequenceFromDB();
        verify(xlogDao).insertXlogEventDetail(any(XlogEventDetail.class));

        verify(xlogDao).getXlogEventAttributeSequenceFromDB();
        verify(xlogDao).insertXlogEventAttribute(any(XlogEventAttribute.class));

        verify(xlogDao).getXlogEventArchiveSequenceFromDB();
        verify(xlogDao).insertXlogEventArchive(any(XlogEventArchive.class));

        verifyNoMoreInteractions(xlogDao);

    }

    @Test
    public void fieldValidations() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            xlogService.fieldValidations(Xlog.builder().build());
        });
    }

}
