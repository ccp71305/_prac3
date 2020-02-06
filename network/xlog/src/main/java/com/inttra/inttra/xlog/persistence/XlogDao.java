package com.inttra.inttra.xlog.persistence;

import com.google.inject.Inject;
import com.inttra.inttra.xlog.model.Xlog;
import com.inttra.inttra.xlog.model.XlogAttribute;
import com.inttra.inttra.xlog.model.XlogEntity;
import com.inttra.inttra.xlog.model.XlogEvent;
import com.inttra.inttra.xlog.model.XlogRevision;
import com.inttra.inttra.xlog.model.XlogTransaction;
import com.inttra.inttra.xlog.persistence.mapper.XlogMapper;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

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
            if( resultXlog.getTransactionId() != null) {
                resultXlog.setXlogTransaction(xlogMapper.getXlogTransactionById(resultXlog.getTransactionId()));
            }
        }
        return resultXlog;
    }


    public XlogEvent getXlogEvent(BigDecimal xlogEventId) {
        return xlogMapper.getXlogEventByXlogEventId(xlogEventId);
    }


    public BigDecimal getXlogSequenceFromDB() {
        return xlogMapper.getXlogSequenceFromDB();
    }

    public BigDecimal getXlogTransactionSequenceFromDB() {
        return xlogMapper.getXlogTransactionSequenceFromDB();
    }

    public XlogTransaction getXlogTransactionByTransactionID(String transactionId, int serviceCode) {
        List<XlogTransaction> resultList = xlogMapper.getXlogTransactionsByTransactionId(transactionId, serviceCode);
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        }
        return null;
    }

    public void insertXlogTransaction(XlogTransaction xlogTransaction){
        xlogMapper.insertXlogTransaction(xlogTransaction);
    }

    public XlogRevision getXlogRevisionByRevisionId(String revisionId, BigDecimal xlogTransactionId) {
        List<XlogRevision> xlogRevisions = xlogMapper.getXlogRevisionsByRevisionId(revisionId, xlogTransactionId);
        if (xlogRevisions !=  null && !xlogRevisions.isEmpty()) {
            return xlogRevisions.get(0);
        }
        return null;
    }

    public BigDecimal getXlogRevisionSequenceFromDB() {
        return xlogMapper.getXlogRevisionSequenceFromDB();
    }

    public void insertXlogRevision(XlogRevision xlogRevision) {
        xlogMapper.insertXlogRevision(xlogRevision);
    }

    public void updateXlog(Xlog xlog) {
        xlogMapper.updateXlog(xlog);
    }

    public void insertXlog(Xlog xlog) {
        xlogMapper.insertXlog(xlog);
    }

    public void insertXlogAttribute(XlogAttribute xlogAttribute) {
        xlogMapper.insertXlogAttribute(xlogAttribute);
    }

    public void updateXlogAttribute(XlogAttribute xlogAttribute) {
        xlogMapper.updateXlogAttribute(xlogAttribute);
    }

    public BigDecimal getXlogAttributeSequenceFromDB() {
        return xlogMapper.getXlogAttributeSequenceFromDB();
    }

    public void insertXlogEntity(XlogEntity xlogEntity) {
        xlogMapper.insertXlogEntity(xlogEntity);
    }

    public void insertXlogEvent(XlogEvent xlogEvent) {
        xlogMapper.insertXlogEvent(xlogEvent);
    }

}
