package com.inttra.mercury.cam.bookingnotice.service;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.common.collect.Lists;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.core.service.AuditService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@Singleton
@Slf4j
public class BookingNoticeSubmitterService {

    private final int WRITE_ITEM_COUNT = 20;
    private final BookingNoticeValidator bookingNoticeValidator;
    private final BookingNoticeMatcher bookingNoticeMatcher;
    private final BookingNoticeDao bookingNoticeDao;
    private final AuditService auditService;
    private final Executor asyncExecutor;
    private final Retryer<Boolean> retryer = RetryerBuilder.<Boolean>newBuilder()
            .retryIfException()
            .withStopStrategy(StopStrategies.stopAfterAttempt(3))
            .withWaitStrategy(WaitStrategies.fixedWait(1, TimeUnit.SECONDS))
            .build();

    @Inject
    public BookingNoticeSubmitterService(final BookingNoticeValidator bookingNoticeValidator,
                                         final AuditService auditService,
                                         final BookingNoticeMatcher bookingNoticeMatcher,
                                         final BookingNoticeDao bookingNoticeDao,
                                         final Executor asyncExecutor
    ) {
        this.bookingNoticeValidator = bookingNoticeValidator;
        this.auditService = auditService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.bookingNoticeMatcher = bookingNoticeMatcher;
        this.asyncExecutor = asyncExecutor;
    }

    public List<BookingNotice> getBookingNoticesByFreightForwarderRef(String freightForwardReference) {
        return bookingNoticeDao.getBookingNoticesByFreightForwarderRef(freightForwardReference);
    }

    public String submitBookingNoticesSync(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        String trackingId = persist(bookingNotices, inttraPrincipal);
        bookingNoticeMatcher.matchAllocations(inttraPrincipal, bookingNotices);
        return trackingId;
    }

    public String submitBookingNoticesAsync(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        String trackingId = storeNotices(inttraPrincipal, bookingNotices);
        asyncExecutor.execute(() -> {
            try {
                retryer.call(() -> {
                    bookingNoticeMatcher.matchAllocations(inttraPrincipal, bookingNotices);
                    return true;
                });
            } catch (ExecutionException | RetryException e) {
                log.error(e.getMessage(), e);
            }
        });
        return trackingId;
    }

    protected List<BookingNoticeError> validate(List<BookingNotice> bookingNotices) {
        return bookingNoticeValidator.validate(bookingNotices);
    }

    private String persist(List<BookingNotice> bookingNotices, final InttraPrincipal principal) {
        String trackingId = UUID.randomUUID().toString();
        bookingNotices.forEach(bookingNotice -> {
            bookingNotice.setTrackingId(trackingId);
            if (bookingNotice.getSource() == null) {
                bookingNotice.setSource(BookingNoticeSourceType.External.toString());
            }
            if (bookingNotice.getBookerParticipantId() == null) {
                bookingNotice.setBookerParticipantId(principal.getNetworkParticipantId());
            }
            bookingNotice.setAudit(auditService.generateAudit(bookingNotice, principal.getName()));
        });
        List<List<BookingNotice>> bookingNoticesList = Lists.partition(bookingNotices, WRITE_ITEM_COUNT);
        for (List<BookingNotice> bnList : bookingNoticesList) {
            bookingNoticeDao.saveAll(bnList);
        }
        return trackingId;
    }

    private String storeNotices(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        List<BookingNoticeError> responseErrors = validate(bookingNotices);
        if (!responseErrors.isEmpty()) {
            throw new ValidationException(responseErrors);
        }
        return persist(bookingNotices, inttraPrincipal);
    }
}
