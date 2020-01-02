package com.inttra.inttra.xlog.persistence;

import com.google.inject.Inject;
import com.inttra.inttra.xlog.model.Xlog;
import com.inttra.inttra.xlog.persistence.mapper.XlogMapper;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
public class XlogDao {

    private XlogMapper xlogMapper;

    @Inject
    public XlogDao(XlogMapper xlogMapper) {
        this.xlogMapper = xlogMapper;
    }


    public Xlog getXlog(BigDecimal xlogId) {
        Xlog resultXlog = xlogMapper.getXlog(xlogId);
        if(resultXlog != null) {
            resultXlog.setXlogEntityList(xlogMapper.getXlogEntitiesByXlogId(xlogId));
            resultXlog.setXlogAttributeList(xlogMapper.getXlogAttributeByXlogId(xlogId));
            resultXlog.setXlogEventList(xlogMapper.getXlogEventByXlogId(xlogId));
            resultXlog.setXlogTransaction(xlogMapper.getXlogTransactionById(resultXlog.getTransactionId())));
        }
    }
}
