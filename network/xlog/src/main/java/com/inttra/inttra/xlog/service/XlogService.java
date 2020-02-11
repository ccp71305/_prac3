package com.inttra.inttra.xlog.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.inttra.xlog.model.Service;
import com.inttra.inttra.xlog.model.Xlog;
import com.inttra.inttra.xlog.model.XlogEvent;
import com.inttra.inttra.xlog.model.XlogRevision;
import com.inttra.inttra.xlog.model.XlogTransaction;
import com.inttra.inttra.xlog.persistence.XlogDao;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Slf4j
public class XlogService {

    private XlogDao xlogDao;

    @Inject
    public XlogService(XlogDao xlogDao) {
        this.xlogDao = xlogDao;
    }


    public void createXLOG(Xlog xlog) {
        insertOrUpdateXlogTransaction(xlog);
        insertOrUpdateLogRevision(xlog);
        insertXlog(xlog);
        insertOrUpdateXlogAttributes(xlog);
        insertXlogEntities(xlog);
        insertXlogEvents(xlog);
    }


    public void updateXLOG(Xlog xlog) {
        insertOrUpdateXlogTransaction(xlog);
        insertOrUpdateLogRevision(xlog);
        updateXlog(xlog);
        insertOrUpdateXlogAttributes(xlog);
        insertXlogEntities(xlog);
        insertXlogEvents(xlog);
    }

    public void addEventsToXlog(List<XlogEvent> xlogEvents, Xlog xlog) {
       if(xlogEvents != null && xlogEvents.isEmpty() && xlog != null) {
           insertXlogEvents(xlogEvents);
           updateXlog(xlog);
       }
    }

    public Xlog getXlog(BigDecimal xlogId) {
        return xlogDao.getXlog(xlogId);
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
        if (xlog.getId() == null) {
            throw new IllegalArgumentException("Xlog ID cannot be null");
        }
        xlogDao.updateXlog(xlog);
    }

    private void insertXlog(Xlog xlog) {
        BigDecimal newXlogId = xlogDao.getXlogSequenceFromDB();
        xlog.setId(newXlogId);
        xlogDao.insertXlog(xlog);
    }

    private void insertOrUpdateXlogAttributes(Xlog xlog) {
        if(xlog != null && xlog.getXlogAttributeList() != null) {
            xlog.getXlogAttributeList().stream()
                    .filter(Objects::nonNull)
                    .forEach(xlogAttribute -> {
                        if (xlogAttribute.getAttributeId() == null) {
                            xlogAttribute.setAttributeId(xlogDao.getXlogAttributeSequenceFromDB());
                            xlogDao.insertXlogAttribute(xlogAttribute);
                        } else {
                            if (xlogAttribute.isUpdated()) {
                                xlogDao.updateXlogAttribute(xlogAttribute);
                            }
                        }
                    });
        }
    }

    private void insertXlogEntities(Xlog xlog) {
        if (xlog != null && xlog.getXlogEntityList() != null) {
            xlog.getXlogEntityList().stream()
                    .filter(Objects::nonNull)
                    .forEach(xlogEntity -> {
                        xlogDao.insertXlogEntity(xlogEntity);
                    });
        }
    }

    private void insertXlogEvents(Xlog xlog) {
        if (xlog != null && xlog.getXlogEventList() != null) {
            xlog.getXlogEventList().stream()
                    .filter(Objects::nonNull)
                    .forEach(xlogEvent -> xlogDao.insertXlogEvent(xlogEvent));
        }
    }


    private void insertXlogEvents(List<XlogEvent> xlogEventList) {
        if (xlogEventList != null) {
            xlogEventList.stream()
                    .filter(Objects::nonNull)
                    .forEach(xlogEvent -> xlogDao.insertXlogEvent(xlogEvent));
        }
    }
}
