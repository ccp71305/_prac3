package com.inttra.mercury.xlog.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.xlog.model.Service;
import com.inttra.mercury.xlog.model.Xlog;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.model.XlogEvent;
import com.inttra.mercury.xlog.model.XlogEventArchive;
import com.inttra.mercury.xlog.model.XlogEventAttribute;
import com.inttra.mercury.xlog.model.XlogEventDetail;
import com.inttra.mercury.xlog.model.XlogRevision;
import com.inttra.mercury.xlog.model.XlogStatus;
import com.inttra.mercury.xlog.model.XlogTransaction;
import com.inttra.mercury.xlog.persistence.XlogDao;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.beans.IntrospectionException;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Slf4j
public class XlogService {

    private XlogDao xlogDao;

    @Inject
    public XlogService(XlogDao xlogDao) {
        this.xlogDao = xlogDao;
    }


    @Transactional
    public BigDecimal createXLOG(XlogDetail xlogDetail) {
        insertOrUpdateXlogTransaction(xlogDetail);
        insertOrUpdateLogRevision(xlogDetail);
        BigDecimal xlogId = insertXlog(xlogDetail.getXlog());
        insertOrUpdateXlogAttributes(xlogDetail);
        insertXlogEntities(xlogDetail);
        insertXlogEvents(xlogDetail);
        return xlogId;
    }


    @Transactional
    public void updateXLOG(XlogDetail xlogDetail) {
        insertOrUpdateXlogTransaction(xlogDetail);
        insertOrUpdateLogRevision(xlogDetail);
        updateXlog(xlogDetail.getXlog());
        insertOrUpdateXlogAttributes(xlogDetail);
        insertXlogEntities(xlogDetail);
        insertXlogEvents(xlogDetail);
    }


    public XlogDetail getXlogDetail(BigDecimal xlogId) {
        Xlog xlog = xlogDao.getXlog(xlogId);
        if (xlog != null) {
            return XlogDetail.builder()
                    .xlog(xlog)
                    .xlogEntityList(xlogDao.getXlogEntityListByXlogId(xlogId))
                    .xlogAttributeList(xlogDao.getXlogAttributelistByXlogId(xlogId))
                    .xlogEventList(getXlogEvents(xlogId))
                    .xlogTransaction(xlog.getTransactionId() != null ? xlogDao.getXlogTransactionByTransactionId(xlog.getTransactionId()) : null)
                    .xlogRevision(xlog.getRevisionId() != null ? xlogDao.getXlogRevisionByRevisionId(xlog.getRevisionId()) : null)
                    .xlogStatus(XlogStatus.resolve(xlog.getStatusId()))
                    .build();
        }
        return null;
    }

    private void insertOrUpdateXlogTransaction(XlogDetail xlogDetail) {
        if (xlogDetail != null && xlogDetail.getXlog() != null && xlogDetail.getXlogTransaction() != null) {
            Xlog xlog = xlogDetail.getXlog();
            XlogTransaction xlogTransaction = xlogDetail.getXlogTransaction();
            if (!Strings.isNullOrEmpty(xlogTransaction.getTransactionId()) && xlog.getServiceId() != null && !Service.Unknown.equals(xlog.getServiceId())) {
                XlogTransaction xlogTransactionFromDB = getXlogTransaction(xlogTransaction.getTransactionId(), xlog.getServiceId());
                if (xlogTransactionFromDB == null) {
                    xlogTransactionFromDB = createXlogTransaction(xlogTransaction.getTransactionId(), xlog.getServiceId());
                }
                xlog.setTransactionId(xlogTransactionFromDB.getXlogTransactionId());
                xlogDetail.setXlogTransaction(xlogTransactionFromDB);
            }
        }
    }

    private void insertOrUpdateLogRevision(XlogDetail xlogDetail) {
        if (xlogDetail != null && xlogDetail.getXlogRevision() != null && xlogDetail.getXlog() != null) {
            Xlog xlog = xlogDetail.getXlog();
            XlogRevision xlogRevision = xlogDetail.getXlogRevision();
            if (!Strings.isNullOrEmpty(xlogRevision.getRevisionId()) && xlog.getTransactionId() != null) {
                XlogRevision xlogRevisionFromDB = getXlogRevision(xlogRevision.getRevisionId(), xlog.getTransactionId());
                if (xlogRevisionFromDB == null) {
                    xlogRevisionFromDB = createXlogRevision(xlogRevision.getRevisionId(), xlog.getTransactionId());
                }
                xlog.setRevisionId(xlogRevisionFromDB.getXlogRevisionId());
                xlogDetail.setXlogRevision(xlogRevisionFromDB);
            }
        }
    }

    private XlogRevision getXlogRevision(String revisionId, BigDecimal xlogTransactionId) {
        return xlogDao.getXlogRevisionByRevisionId(revisionId, xlogTransactionId);
    }

    private XlogRevision createXlogRevision(String revisionId, BigDecimal xlogTransactionId) {
        XlogRevision xlogRevision = XlogRevision.builder().xlogRevisionId(xlogDao.getXlogRevisionSequenceFromDB())
                .revisionId(revisionId)
                .xlogTransactionId(xlogTransactionId)
                .createdDate(new Date())
                .build();
        fieldValidations(xlogRevision);
        xlogDao.insertXlogRevision(xlogRevision);
        return getXlogRevision(revisionId, xlogTransactionId);
    }


    private XlogTransaction getXlogTransaction(String transactionId, int serviceId) {
        return xlogDao.getXlogTransactionByTransactionId(transactionId, serviceId);
    }

    private XlogTransaction createXlogTransaction(String transactionId, int serviceId) {
        XlogTransaction xlogTransaction = XlogTransaction.builder()
                .xlogTransactionId(xlogDao.getXlogTransactionSequenceFromDB())
                .transactionId(transactionId)
                .serviceId(serviceId)
                .createdDate(new Date())
                .build();
        fieldValidations(xlogTransaction);
        xlogDao.insertXlogTransaction(xlogTransaction);
        return getXlogTransaction(transactionId, serviceId);
    }


    private void updateXlog(Xlog xlog) {
        if (xlog != null && xlog.getId() == null) {
            throw new IllegalArgumentException("Xlog ID cannot be null");
        }
        fieldRestrictionCheck(xlog);
        fieldValidations(xlog);
        xlogDao.updateXlog(xlog);
    }

    private BigDecimal insertXlog(Xlog xlog) {
        BigDecimal newXlogId = xlogDao.getXlogSequenceFromDB();
        xlog.setId(newXlogId);
        fieldRestrictionCheck(xlog);
        fieldValidations(xlog);
        xlogDao.insertXlog(xlog);
        return newXlogId;
    }

    private void insertOrUpdateXlogAttributes(XlogDetail xlogDetail) {
        if (xlogDetail != null && xlogDetail.getXlogAttributeList() != null) {
            xlogDetail.getXlogAttributeList().stream()
                    .filter(Objects::nonNull)
                    .forEach(xlogAttribute -> {
                        fieldRestrictionCheck(xlogAttribute);
                        if (xlogAttribute.getAttributeId() == null) {
                            xlogAttribute.setXlogId(xlogDetail.getXlog().getId());
                            xlogAttribute.setAttributeId(xlogDao.getXlogAttributeSequenceFromDB());
                            fieldValidations(xlogAttribute);
                            xlogDao.insertXlogAttribute(xlogAttribute);
                        } else {
                            fieldValidations(xlogAttribute);
                            xlogDao.updateXlogAttribute(xlogAttribute);
                        }
                    });
        }
    }

    private void insertXlogEntities(XlogDetail xlogDetail) {
        if (xlogDetail != null && xlogDetail.getXlogEntityList() != null && xlogDetail.getXlog() != null) {
            xlogDetail.getXlogEntityList().stream()
                    .filter(Objects::nonNull)
                    .filter(xlogEntity -> xlogEntity.getXlogEntityId() == null) // add only new ones
                    .forEach(xlogEntity -> {
                        xlogEntity.setXlogEntityId(xlogDao.getXlogEntitySequenceFromDB());
                        xlogEntity.setXlogId(xlogDetail.getXlog().getId());
                        fieldValidations(xlogEntity);
                        xlogDao.insertXlogEntity(xlogEntity);
                    });
        }
    }

    private void insertXlogEvents(XlogDetail xlogDetail) {
        if (xlogDetail != null && xlogDetail.getXlogEventList() != null && xlogDetail.getXlog() != null) {
            xlogDetail.getXlogEventList().stream()
                    .filter(Objects::nonNull)
                    .filter(xlogEvent -> xlogEvent.getXlogId() == null)
                    .forEach(xlogEvent -> {
                        xlogEvent.setXlogEventId(xlogDao.getXlogEventSequenceFromDB());
                        xlogEvent.setDetailCount(xlogEvent.getXlogEventDetailList() == null ? 0 : xlogEvent.getXlogEventDetailList().size());
                        xlogEvent.setXlogId(xlogDetail.getXlog().getId());
                        fieldValidations(xlogEvent);
                        xlogDao.insertXlogEvent(xlogEvent);

                        // insert xlogEventDetail, xlogEventAttribute, xlogEventArchive
                        insertXlogEventDetail(xlogEvent);
                        insertXlogEventArchive(xlogEvent);
                        insertXlogEventAttribute(xlogEvent);
                    });
        }
    }


    private void insertXlogEventDetail(XlogEvent xlogEvent) {
        if (xlogEvent != null && xlogEvent.getXlogEventDetailList() != null) {
            for (XlogEventDetail xlogEventDetail : xlogEvent.getXlogEventDetailList()) {
                fieldRestrictionCheck(xlogEventDetail);
                xlogEventDetail.setXlogEventDetailId(xlogDao.getXlogEventDetailSequenceFromDB());
                xlogEventDetail.setXlogEventId(xlogEvent.getXlogEventId());
                xlogEventDetail.setXlogEventTypeId(xlogEvent.getEventTypeId());
                xlogEventDetail.setXlogId(xlogEvent.getXlogId());
                fieldValidations(xlogEventDetail);
                xlogDao.insertXlogEventDetail(xlogEventDetail);
            }
        }

    }

    private void insertXlogEventAttribute(XlogEvent xlogEvent) {
        if (xlogEvent != null && xlogEvent.getXlogEventAttributeList() != null) {
            for (XlogEventAttribute xlogEventAttribute  : xlogEvent.getXlogEventAttributeList()) {
                fieldRestrictionCheck(xlogEventAttribute);
                xlogEventAttribute.setXlogEventAttributeId(xlogDao.getXlogEventAttributeSequenceFromDB());
                xlogEventAttribute.setXlogEventId(xlogEvent.getXlogEventId());
                xlogEventAttribute.setXlogEventTypeId(xlogEvent.getEventTypeId());
                xlogEventAttribute.setXlogId(xlogEvent.getXlogId());
                fieldValidations(xlogEventAttribute);
                xlogDao.insertXlogEventAttribute(xlogEventAttribute);
            }
        }
    }


    private void insertXlogEventArchive(XlogEvent xlogEvent) {
        if (xlogEvent != null && xlogEvent.getXlogEventArchiveList() != null) {
            for (XlogEventArchive xlogEventArchive  : xlogEvent.getXlogEventArchiveList()) {
                fieldRestrictionCheck(xlogEventArchive);
                xlogEventArchive.setXlogEventArchiveId(xlogDao.getXlogEventArchiveSequenceFromDB());
                xlogEventArchive.setXlogEventId(xlogEvent.getXlogEventId());
                xlogEventArchive.setXlogEventTypeId(xlogEvent.getEventTypeId());
                xlogEventArchive.setXlogId(xlogEvent.getXlogId());
                fieldValidations(xlogEventArchive);
                xlogDao.insertXlogEventArchive(xlogEventArchive);
            }
        }
    }

    private List<XlogEvent> getXlogEvents(BigDecimal xlogId) {
        List<XlogEvent> xlogEventList = xlogDao.getXlogEventListByXlogId(xlogId);
        xlogEventList.forEach(xlogEvent -> {
            xlogEvent.setXlogEventDetailList(xlogDao.getXlogEventDetailListByEventId(xlogEvent.getXlogEventId()));
            xlogEvent.setXlogEventAttributeList(xlogDao.getXlogEventAttributeListByEventId(xlogEvent.getXlogEventId()));
            xlogEvent.setXlogEventArchiveList(xlogDao.getXlogEventArchiveListByEventId(xlogEvent.getXlogEventId()));
        });

        return xlogEventList;
    }

    public void fieldRestrictionCheck(Object object) {
        if (object != null) {
            for (Field field: object.getClass().getDeclaredFields()) {
                Size sizeAnnotation = field.getDeclaredAnnotation(Size.class);
                if (sizeAnnotation != null && String.class.equals(field.getType())) {
                    String value = (String) invokeGetter(field, object);
                    if (!Strings.isNullOrEmpty(value) && value.length() > sizeAnnotation.max()) {
                        value = value.substring(0, sizeAnnotation.max());
                        invokeSetter(field, object, value);
                    }
                }
            }
        }
    }


    public void fieldValidations(Object object) {
        if (object != null) {
            Arrays.stream(object.getClass().getDeclaredFields()).forEach(field -> checkFieldForNullValues(field, object));
        }
    }

    private void checkFieldForNullValues(Field field, Object object) {
        if (field != null && field.isAnnotationPresent(NotNull.class) && invokeGetter(field, object) == null) {
            throw new IllegalArgumentException(String.format("%s value cannot be null in %s." , field.getName() , object.getClass().getSimpleName()));
        }
    }

    private Object invokeGetter(Field field, Object object) {
        try {
            PropertyDescriptor propertyDescriptor = new PropertyDescriptor(field.getName(), object.getClass());
            return propertyDescriptor.getReadMethod().invoke(object);
        } catch (IntrospectionException e) {
            log.debug("Error while field restriction check - Getter: " , e);
            return null;
        } catch (IllegalAccessException e) {
            log.debug("Error while field restriction check - Getter: " , e);
            return null;
        } catch (InvocationTargetException e) {
            log.debug("Error while field restriction check - Getter: " , e);
            return null;
        }
    }

    private void invokeSetter(Field field, Object object, Object newFieldValue) {
        try {
            PropertyDescriptor propertyDescriptor = new PropertyDescriptor(field.getName(), object.getClass());
            propertyDescriptor.getWriteMethod().invoke(object, newFieldValue);
        } catch (IntrospectionException e) {
            log.debug("Error while field restriction check - Setter: " , e);
            // do Nothing
        } catch (IllegalAccessException e) {
            log.debug("Error while field restriction check - Setter: " , e);
            // do Nothing
        } catch (InvocationTargetException e) {
            log.debug("Error while field restriction check - Setter: " , e);
            // do Nothing
        }
    }
}
