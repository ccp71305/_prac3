package com.inttra.mercury.xlog.service;

import com.inttra.mercury.xlog.ResourceHelper;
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
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class XlogServiceTest {

    private XlogDao xlogDao = mock(XlogDao.class);
    private XlogService xlogService;

    private static final String XLOG_SAMPLES_PATH_PATTERN = "xlogSamples/%s";


    @Before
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
        return ResourceHelper.getResourceAsObject(String.format(XLOG_SAMPLES_PATH_PATTERN, jsonFile), tClass);
    }

}
