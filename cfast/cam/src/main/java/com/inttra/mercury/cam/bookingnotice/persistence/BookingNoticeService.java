package com.inttra.mercury.cam.bookingnotice.persistence;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.ExceptionIndexKeyFactory;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class BookingNoticeService {
    private final BookingNoticeDao bookingNoticeDao;
    private final IdFactory idFactory;
    private final AuditFactory auditFactory;
    private final ExceptionIndexKeyFactory exceptionIndexKeyFactory;

    @Inject
    public BookingNoticeService(
            BookingNoticeDao bookingNoticeDao,
            IdFactory idFactory,
            AuditFactory auditFactory,
            ExceptionIndexKeyFactory exceptionIndexKeyFactory) {
        this.bookingNoticeDao = bookingNoticeDao;
        this.idFactory = idFactory;
        this.auditFactory = auditFactory;
        this.exceptionIndexKeyFactory = exceptionIndexKeyFactory;
    }

    public Optional<BookingNotice> findById(TenantContext tenantContext, String bookingNoticeId) {
        return bookingNoticeDao.findOne(bookingNoticeId)
                .filter(tenantContext);
    }

    public List<BookingNotice> findByFreightForwarderRef(TenantContext tenantContext, String freightForwarderReference) {
        return bookingNoticeDao.getBookingNoticesByFreightForwarderRef(freightForwarderReference).stream()
                .filter(tenantContext)
                .collect(Collectors.toList());
    }

    public List<BookingNotice> findByINTTRARef(TenantContext tenantContext, String inttraReference) {
        return bookingNoticeDao.getBookingNoticesByINTTRARef(inttraReference).stream()
                .filter(tenantContext)
                .collect(Collectors.toList());
    }

    public List<BookingNotice> findByCarrierBookingNumber(TenantContext tenantContext, String carrierBookingNumber) {
        return bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(carrierBookingNumber).stream()
                .filter(tenantContext)
                .collect(Collectors.toList());
    }

    public List<BookingNotice> findByTrackingId(TenantContext tenantContext, String trackingId) {
        return bookingNoticeDao.getBookingNoticesByTrackingId(trackingId).stream()
                .filter(tenantContext)
                .collect(Collectors.toList());
    }

    public PaginatedResult<List<BookingNotice>> findExceptionsByYearAndWeek(
            TenantContext tenantContext, LocalDate from, LocalDate to,
            Optional<Integer> pageSize, Optional<String> pageCursor) {
        return bookingNoticeDao.findExceptionsByYearAndWeek(tenantContext, from, to, pageSize, pageCursor);
    }

    public BookingNotice save(TenantContext tenantContext, BookingNotice bookingNotice) {
        prepare(tenantContext, bookingNotice);
        try {
            return bookingNoticeDao.save(bookingNotice);
        } catch (ConditionalCheckFailedException e) {
            throw new StaleDataException("Booking notice has been modified in the meantime.");
        }
    }

    public List<BookingNotice> saveAll(TenantContext tenantContext, List<BookingNotice> bookingNotices) {
        bookingNotices.forEach(bookingNotice -> prepare(tenantContext, bookingNotice));
        return bookingNoticeDao.saveAll(bookingNotices);
    }

    private void prepare(TenantContext tenantContext, BookingNotice bookingNotice) {
        if (bookingNotice.getUniqueId() == null) {
            bookingNotice.setUniqueId(idFactory.get());
        }
        bookingNotice.setExceptionsIndexHashKey(exceptionIndexKeyFactory.createHashKeyFromBookingNotice(bookingNotice));
        bookingNotice.setGlobalParticipantId(tenantContext.getGlobalParticipantId());
        auditFactory.populate(tenantContext, bookingNotice);
    }
}
