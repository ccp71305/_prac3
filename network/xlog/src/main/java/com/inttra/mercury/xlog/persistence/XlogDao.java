package com.inttra.mercury.xlog.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.xlog.model.Xlog;
import com.inttra.mercury.xlog.model.XlogAttribute;
import com.inttra.mercury.xlog.model.XlogEntity;
import com.inttra.mercury.xlog.model.XlogEvent;
import com.inttra.mercury.xlog.model.XlogEventArchive;
import com.inttra.mercury.xlog.model.XlogEventAttribute;
import com.inttra.mercury.xlog.model.XlogEventDetail;
import com.inttra.mercury.xlog.model.XlogRevision;
import com.inttra.mercury.xlog.model.XlogTransaction;
import com.inttra.mercury.xlog.persistence.mapper.XlogMapper;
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
        return xlogMapper.getXlog(xlogId);
    }

    public List<XlogEntity> getXlogEntityListByXlogId(BigDecimal xlogId) {
        return xlogMapper.getXlogEntitiesByXlogId(xlogId);
    }

    public List<XlogAttribute> getXlogAttributelistByXlogId(BigDecimal xlogId) {
        return xlogMapper.getXlogAttributeByXlogId(xlogId);
    }

    public List<XlogEvent> getXlogEventListByXlogId(BigDecimal xlogId) {
        return xlogMapper.getXlogEventByXlogId(xlogId);
    }

    public XlogTransaction getXlogTransactionByTransactionId(BigDecimal xlogTransactionId) {
        return xlogMapper.getXlogTransactionById(xlogTransactionId);
    }

    public XlogRevision getXlogRevisionByRevisionId(BigDecimal xlogRevisionId) {
        return xlogMapper.getXlogRevisionById(xlogRevisionId);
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

    public XlogTransaction getXlogTransactionByTransactionId(String transactionId, int serviceCode) {
        return xlogMapper.getXlogTransactionByTransactionId(transactionId, serviceCode);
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

    public BigDecimal getXlogEntitySequenceFromDB() { return  xlogMapper.getXlogEntitySequenceFromDB(); }

    public BigDecimal getXlogEventDetailSequenceFromDB() {
        return xlogMapper.getXlogEventDetailSequenceFromDB();
    }

    public List<XlogEventDetail> getXlogEventDetailListByEventId(BigDecimal xlogEventId) {
        return xlogMapper.getXlogEventDetailListByEventId(xlogEventId);
    }

    public void insertXlogEventDetail(XlogEventDetail xlogEventDetail) {
        xlogMapper.insertXlogEventDetail(xlogEventDetail);
    }

    public BigDecimal getXlogEventAttributeSequenceFromDB() {
        return xlogMapper.getXlogEventAttributeSequenceFromDB();
    }

    public List<XlogEventAttribute> getXlogEventAttributeListByEventId(BigDecimal xlogEventId) {
        return xlogMapper.getXlogEventAttributeListByEventId(xlogEventId);
    }

    public void insertXlogEventAttribute(XlogEventAttribute xlogEventAttribute) {
        xlogMapper.insertXlogEventAttribute(xlogEventAttribute);
    }

    public BigDecimal getXlogEventArchiveSequenceFromDB() {
        return xlogMapper.getXlogEventArchiveSequenceFromDB();
    }

    public List<XlogEventArchive> getXlogEventArchiveListByEventId(BigDecimal xlogEventId) {
        return xlogMapper.getXlogEventArchiveListByEventId(xlogEventId);
    }

    public void insertXlogEventArchive(XlogEventArchive xlogEventArchive) {
        xlogMapper.insertXlogEventArchive(xlogEventArchive);
    }

    public BigDecimal getXlogEventSequenceFromDB() {
        return xlogMapper.getXlogEventSequenceFromDB();
    }

}
