package com.inttra.mercury.xlog.service;

import com.inttra.mercury.xlog.ResourceHelper;
import com.inttra.mercury.xlog.model.Xlog;
import com.inttra.mercury.xlog.model.XlogAttribute;
import com.inttra.mercury.xlog.model.XlogEntity;
import com.inttra.mercury.xlog.model.XlogEvent;
import com.inttra.mercury.xlog.model.XlogRevision;
import com.inttra.mercury.xlog.model.XlogTransaction;
import com.inttra.mercury.xlog.persistence.XlogDao;
import com.inttra.mercury.xlog.persistence.mapper.XlogMapper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class XlogServiceTest {

    private XlogMapper xlogMapper = mock(XlogMapper.class);
    private XlogDao xlogDao;

    private static final String XLOG_SAMPLES_PATH_PATTERN = "xlogSamples/%s";


    @Before
    public void setUp() throws Exception {


        when(xlogMapper.getXlog(any())).thenReturn(getXlogMockObject("xlog.json", Xlog.class));
        when(xlogMapper.getXlogEntitiesByXlogId(any()))
                .thenReturn(Collections.singletonList(getXlogMockObject("xlogentity.json", XlogEntity.class)));
        when(xlogMapper.getXlogAttributeByXlogId(any()))
                .thenReturn(Collections.singletonList(getXlogMockObject("xlogattribute.json", XlogAttribute.class)));
        when(xlogMapper.getXlogEventByXlogId(any()))
                .thenReturn(Collections.singletonList(getXlogMockObject("xlogevent.json", XlogEvent.class)));
        when(xlogMapper.getXlogTransactionById(any())).thenReturn(getXlogMockObject("xlogtransaction.json", XlogTransaction.class));
        when(xlogMapper.getXlogRevisionById(any())).thenReturn(getXlogMockObject("xlogrevision.json", XlogRevision.class));

        xlogDao = new XlogDao(xlogMapper);
    }


    @Test
    public void getXlog() {
        Xlog xlog = xlogDao.getXlog(new BigDecimal( 12344));
        Assert.assertNotNull(xlog);

    }


    private <T> T getXlogMockObject(String jsonFile, Class<T> tClass) throws IOException {
        return ResourceHelper.getResourceAsObject(String.format(XLOG_SAMPLES_PATH_PATTERN, jsonFile), tClass);
    }

}
