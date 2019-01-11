package com.inttra.mercury.cam.bookingnotice.report;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.apache.commons.lang.StringUtils;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Singleton
public class BookingNoticeReportService {
    private static final int ONE_DAY = 1;

    private final BookingNoticeService bookingNoticeService;
    private final BookingNoticeToReportItemMapper bookingNoticeToReportItemMapper;
    private final ReportPresenterFactory reportPresenterFactory;

    @Inject
    public BookingNoticeReportService(BookingNoticeService bookingNoticeService,
                                      BookingNoticeToReportItemMapper bookingNoticeToReportItemMapper,
                                      ReportPresenterFactory reportPresenterFactory) {
        this.bookingNoticeService = bookingNoticeService;
        this.bookingNoticeToReportItemMapper = bookingNoticeToReportItemMapper;
        this.reportPresenterFactory = reportPresenterFactory;
    }

    public InputStream createDailyReport(TenantContext tenantContext, LocalDateTime date) {
        final List<BookingNotice> bookingNotices = getBookingNoticesForDailyReport(tenantContext, date);

        final List<ReportItem> reportItems = toReportItems(bookingNotices);
        final List<ReportItemGroup> groups = groupByFFRef(reportItems);

        final List<ReportItemGroup> reconciledGroups = groups.stream()
                .filter(ReportItemGroup::isReconciled).collect(toList());
        final List<ReportItemGroup> exceptionGroups = groups.stream()
                .filter(ReportItemGroup::isException).collect(toList());

        final DailyReportPresenter dailyReportPresenter = reportPresenterFactory.createDailyReportPresenter();
        return dailyReportPresenter.createReport(flattenGroups(reconciledGroups), flattenGroups(exceptionGroups));
    }

    private List<ReportItem> toReportItems(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .map(bookingNoticeToReportItemMapper::toReportItem)
                .collect(toList());
    }

    private List<ReportItemGroup> groupByFFRef(List<ReportItem> reportItems) {
        return reportItems.stream()
                .collect(groupingBy(ReportItem::getFreightForwarderRef)).values().stream()
                .map(ReportItemGroup::new).collect(Collectors.toList());
    }

    private List<ReportItem> flattenGroups(List<ReportItemGroup> groups) {
        final Comparator<ReportItem> comparator = comparing(ReportItem::getFreightForwarderRef)
                .thenComparing(comparing(ReportItem::getReceived).reversed())
                .thenComparing(reportItem -> BookingState.getByCode(reportItem.getStatus()).ordinal());
        return groups.stream()
                .map(ReportItemGroup::getRelatedReportItems)
                .flatMap(Collection::stream)
                .sorted(comparator)
                .collect(toList());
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
                .filter(bookingNotice -> StringUtils.isNotBlank(bookingNotice.getFreightForwarderReference()))
                .distinct()
                .collect(toList());
    }

    @Value
    @AllArgsConstructor
    private class ReportItemGroup {
        private final List<ReportItem> relatedReportItems;

        boolean isReconciled() {
            return relatedReportItems.stream()
                    .anyMatch(reportItem ->
                            reportItem.getReportRecordType() == ReportItem.ReportRecordType.RECONCILED);
        }

        boolean isException() {
            return !isReconciled();
        }
    }
}
