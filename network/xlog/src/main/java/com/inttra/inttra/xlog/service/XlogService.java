package com.inttra.inttra.xlog.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.inttra.xlog.model.Service;
import com.inttra.inttra.xlog.model.Xlog;
import com.inttra.inttra.xlog.model.XlogRevision;
import com.inttra.inttra.xlog.model.XlogTransaction;
import com.inttra.inttra.xlog.persistence.XlogDao;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
public class XlogService {

    private XlogDao xlogDao;

    @Inject
    public XlogService(XlogDao xlogDao) {
        this.xlogDao = xlogDao;
    }


    private void insertOrUpdateXlogTransaction(Xlog xlog) {
        XlogTransaction xlogTransaction = xlog.getXlogTransaction();
        if (xlogTransaction != null && xlogTransaction.getXlogTransactionId() != null &&
                !Strings.isNullOrEmpty(xlogTransaction.getTransactionId()) && Service.Unknown != Service.resolve(xlog.getServiceId())) {

            XlogTransaction xlogTransactionFromDB = xlogDao.getXlogTransactionByTransactionID(xlogTransaction.getTransactionId(), xlog.getServiceId());
            if (xlogTransactionFromDB != null) {
                xlog.setTransactionId(xlogTransactionFromDB.getXlogTransactionId());
            }
            else {
                BigDecimal newXlogTransactionId = xlogDao.getXlogTransactionSequenceFromDB();
                xlogDao.insertXlogTransaction(XlogTransaction.builder().xlogTransactionId(newXlogTransactionId)
                        .transactionId(xlogTransaction.getTransactionId())
                        .serviceId(xlog.getServiceId())
                        .build());
                xlog.setTransactionId(newXlogTransactionId);
            }

        }
    }

    private void insertOrUpdateLogRevision(Xlog xlog) {
        XlogRevision xlogRevision = xlog.getXlogRevision();
        if (xlogRevision != null &&  Strings.isNullOrEmpty(xlogRevision.getRevisionId()) && xlog.getTransactionId() != null) {
            XlogRevision xlogRevisionFromDB = xlogDao.getXlogRevisionByRevisionId(xlogRevision.getRevisionId(), xlog.getTransactionId());
            if (xlogRevisionFromDB != null) {
                xlog.setRevisionId(xlogRevisionFromDB.getXlogRevisionId());
            }
            else {
                BigDecimal nextXlogRevisionId = xlogDao.getXlogRevisionSequenceFromDB();
                xlogDao.insertXlogRevision(XlogRevision.builder().xlogRevisionId(nextXlogRevisionId)
                .revisionId(xlogRevision.getRevisionId())
                .xlogTransactionId(xlog.getTransactionId()).build());
                xlog.setRevisionId(nextXlogRevisionId);
            }
        }
    }

    private void updateXlog(Xlog xlog) {
        xlogDao.updateXlog(xlog);
    }

    private void insertXlog(Xlog xlog) {
        BigDecimal newXlogId = xlogDao.getXlogSequenceFromDB();
        xlog.setId(newXlogId);
        xlogDao.insertXlog(xlog);
    }
}
