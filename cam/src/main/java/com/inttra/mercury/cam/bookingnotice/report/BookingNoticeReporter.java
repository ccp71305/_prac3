package com.inttra.mercury.cam.bookingnotice.report;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Singleton
public class BookingNoticeReporter {
    private static final int ONE_DAY = 1;

    private final BookingNoticeService bookingNoticeService;
    private final BookingNoticeToReportItemMapper bookingNoticeToReportItemMapper;

    @Inject
    public BookingNoticeReporter(BookingNoticeService bookingNoticeService, BookingNoticeToReportItemMapper bookingNoticeToReportItemMapper) {
        this.bookingNoticeService = bookingNoticeService;
        this.bookingNoticeToReportItemMapper = bookingNoticeToReportItemMapper;
    }

    public InputStream createDailyReport(TenantContext tenantContext, LocalDateTime dateFrom) {
        final List<BookingNotice> bookingNotices = getBookingNoticesForDailyReport(tenantContext, dateFrom);

        final List<ReportItem> reportItems = bookingNotices.stream()
                .map(bookingNoticeToReportItemMapper::toReportItem)
                .collect(toList());

        final Map<String, List<ReportItem>> reportItemsByFFRef = reportItems.stream()
                .collect(groupingBy(ReportItem::getFreightForwarderRef));

        final List<ReportItem> reconciledReportItems = filterByRecordType(reportItemsByFFRef, ReportItem.ReportRecordType.RECONCILED);
        final List<ReportItem> exceptionReportItems = filterByRecordType(reportItemsByFFRef, ReportItem.ReportRecordType.EXCEPTION);

        DailyReportPresenter dailyReportPresenter = new ExcelDailyDailyReportPresenter();
        return dailyReportPresenter.createReport(reconciledReportItems, exceptionReportItems);
    }

    private List<ReportItem> filterByRecordType(Map<String, List<ReportItem>> reportItemsByFFRef,
                                                ReportItem.ReportRecordType reportRecordType) {
        return reportItemsByFFRef.values().stream()
                .filter(reportItemGroup -> filterByRecordTypePredicate(reportItemGroup, reportRecordType))
                .flatMap(Collection::stream)
                .sorted(comparing(ReportItem::getReceived))
                .collect(toList());
    }

    private boolean filterByRecordTypePredicate(List<ReportItem> reportItems, ReportItem.ReportRecordType reportRecordType) {
        boolean isReconciled = reportItems.stream()
                .anyMatch(reportItem -> reportItem.getReportRecordType() == ReportItem.ReportRecordType.RECONCILED);
        return (reportRecordType == ReportItem.ReportRecordType.RECONCILED) == isReconciled;
    }

    private List<BookingNotice> getBookingNoticesForDailyReport(TenantContext tenantContext, LocalDateTime dateFrom) {
        LocalDateTime dateTo = dateFrom.plusDays(ONE_DAY);

        final List<BookingNotice> bookingNoticesByDate = bookingNoticeService
                .findByDate(tenantContext, dateFrom, dateTo);

        final List<BookingNotice> relatedBookingNotices = bookingNoticesByDate.stream()
                .map(BookingNotice::getFreightForwarderReference)
                .filter(Objects::nonNull)
                .distinct()
                .map(ffRef -> bookingNoticeService.findByFreightForwarderRef(tenantContext, ffRef))
                .flatMap(Collection::stream)
                .collect(toList());

        return Stream.of(bookingNoticesByDate, relatedBookingNotices)
                .flatMap(Collection::stream)
                .distinct()
                .collect(toList());
    }
}
