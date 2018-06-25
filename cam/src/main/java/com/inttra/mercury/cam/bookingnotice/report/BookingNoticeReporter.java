package com.inttra.mercury.cam.bookingnotice.report;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;

import static java.util.Comparator.comparing;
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
        LocalDateTime dateTo = dateFrom.plusDays(ONE_DAY);
        List<BookingNotice> bookingNotices = bookingNoticeService.findByDate(tenantContext, dateFrom, dateTo);
        List<ReportItem> reportItems = bookingNotices.stream()
                .map(bookingNoticeToReportItemMapper::toReportItem)
                .sorted(comparing(ReportItem::getReceived))
                .collect(toList());

        ReportPresenter reportPresenter = new ExcelDailyReportPresenter();
        return reportPresenter.createReport(reportItems);
    }
}
