package com.inttra.mercury.cam.bookingnotice;

import com.amazonaws.services.dynamodbv2.LockItem;
import com.google.inject.Inject;
import com.inttra.mercury.cam.audit.mapper.AuditRepository;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingLoaderService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.config.BookingNoticePollerConfig;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static com.google.common.base.Functions.identity;
import static java.util.Comparator.comparing;

@Slf4j
public class BookingNoticePoller {

    public static final String LOCK_NAME = "bookingNoticePollerLock";
    private static final String AUDIT_PROCESS_LOAD_TYPE = "S3_TO_REDSHIFT";
    private static final String AUDIT_PROCESS_TARGET_NAME = "UDL_BOOKING";
    private static final String AUDIT_BATCH_LOAD_STATUS = "S3_TO_REDSHIFT_COMPLETE";
    private static final String AUDIT_BATCH_NAME = "BK2";
    private final LockClient lockClient;
    private final AuditRepository auditProcessRepository;
    private final BookingLoaderService bookingLoaderService;
    private final BookingNoticeSubmitterService bookingSubmitService;
    private final BookingNoticePollerConfig config;
    private final TenantContextFactory tenantContextFactory;

    @Inject
    public BookingNoticePoller(final LockClient lockClient,
                               final AuditRepository auditProcessRepository,
                               final BookingLoaderService bookingLoaderService,
                               final BookingNoticeSubmitterService bookingSubmitService,
                               final BookingNoticePollerConfig config, TenantContextFactory tenantContextFactory) {
        this.lockClient = lockClient;
        this.auditProcessRepository = auditProcessRepository;
        this.bookingLoaderService = bookingLoaderService;
        this.bookingSubmitService = bookingSubmitService;
        this.config = config;
        this.tenantContextFactory = tenantContextFactory;
    }

    public void loadNewBookingNotices() {
        Optional<LockItem> lockOptional = lockClient.tryAcquireLock(LOCK_NAME);

        if (lockOptional.isPresent()) {
            LockItem lock = lockOptional.get();
            try {
                Optional<String> lockData = lockClient.getLockData(lock);

                Integer lastProcessId = Integer.valueOf(lockData.orElse(String.valueOf(config.getDefaultLastAuditProcessId())));
                Optional<Integer> newLastProcessId = loadBookings(lastProcessId);

                if (newLastProcessId.isPresent()) {
                    lockClient.release(lock, newLastProcessId.get().toString());
                } else {
                    lockClient.release(lock);
                }
            } finally {
                if (!lock.isExpired()) {
                    lockClient.release(lock);
                }
            }
        }
    }

    private Optional<Integer> loadBookings(Integer lastProcessId) {

        List<Integer> processIdList = loadProcessIds(lastProcessId, config.getAuditProcessQueryLimit());

        List<BookingNotice> notices = bookingLoaderService.loadBookings(processIdList);

        for (BookingNotice notice : notices) {
            bookingSubmitService.submitBookingNoticesSync(tenantContextFactory.getSystemContext(notice.getGlobalParticipantId()), Collections.singletonList(notice));
        }


        return getLastProcessId(processIdList);
    }

    private List<Integer> loadProcessIds(Integer lastProcessId, Integer limit) {
        List<Integer> processIdList = auditProcessRepository
                .queryProcessIdList(lastProcessId, AUDIT_PROCESS_LOAD_TYPE, AUDIT_PROCESS_TARGET_NAME, AUDIT_BATCH_LOAD_STATUS, AUDIT_BATCH_NAME);
        processIdList.sort(Comparator.comparingInt(o -> o));

        return processIdList.subList(0, Math.min(processIdList.size(), limit));
    }

    private Optional<Integer> getLastProcessId(List<Integer> processIdList) {
        return processIdList.stream().max(comparing(identity()));
    }
}
