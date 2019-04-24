package com.inttra.mercury.cam.bookingnotice.service.exception;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.helper.Result;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.bookingnotice.persistence.PaginatedResult;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static java.util.stream.Collectors.toList;

@Singleton
public class BookingNoticeExceptionsService {
    private final BookingNoticeService bookingNoticeService;
    private final BookingNoticeExceptionEntryMapper bookingNoticeExceptionEntryMapper;

    @Inject
    public BookingNoticeExceptionsService(BookingNoticeService bookingNoticeService,
                                          BookingNoticeExceptionEntryMapper bookingNoticeExceptionEntryMapper) {
        this.bookingNoticeService = bookingNoticeService;
        this.bookingNoticeExceptionEntryMapper = bookingNoticeExceptionEntryMapper;
    }

    public PaginatedResult<List<BookingNoticeExceptionEntry>> bookingNoticeExceptions(
            TenantContext tenantContext, LocalDate from, LocalDate to,
            Optional<Integer> pageSize, Optional<String> pageCursor) {
        PaginatedResult<List<BookingNotice>> paginatedResult = bookingNoticeService
                .findExceptionsByYearAndWeek(tenantContext, from, to, pageSize, pageCursor);

        return PaginatedResult.<List<BookingNoticeExceptionEntry>>builder()
                .cursorNextPage(paginatedResult.getCursorNextPage())
                .hasNextPage(paginatedResult.isHasNextPage())
                .result(paginatedResult.getResult().stream()
                        .map(bookingNoticeExceptionEntryMapper::map)
                        .collect(toList()))
                .build();
    }

    public Result<Void> dismiss(TenantContext tenantContext, String uniqueId) {
        Optional<BookingNotice> bookingNoticeOrEmpty = bookingNoticeService.findById(tenantContext, uniqueId);
        if (!bookingNoticeOrEmpty.isPresent()) {
            return Result.failure(wrap("Booking notice with id " + uniqueId + " not found."));
        }

        BookingNotice bookingNotice = bookingNoticeOrEmpty.get();
        bookingNotice.setDismissed(true);
        bookingNoticeService.save(tenantContext, bookingNotice);
        return Result.success();
    }
}
