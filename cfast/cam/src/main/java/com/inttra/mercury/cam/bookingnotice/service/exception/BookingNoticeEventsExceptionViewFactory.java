package com.inttra.mercury.cam.bookingnotice.service.exception;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;

@Singleton
public final class BookingNoticeEventsExceptionViewFactory {
    private final CachingContainerTypeService cachingContainerTypeService;

    @Inject
    BookingNoticeEventsExceptionViewFactory(CachingContainerTypeService cachingContainerTypeService) {
        this.cachingContainerTypeService = cachingContainerTypeService;
    }

    public BookingNoticeEventsExceptionView create(BookingNoticeExceptionEntry exceptionEntry) {
        return new BookingNoticeEventsExceptionView(cachingContainerTypeService, exceptionEntry);
    }
}
