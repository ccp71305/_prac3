package com.inttra.mercury.cam.config;

import com.coreoz.wisp.Job;
import com.coreoz.wisp.Scheduler;
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.inttra.mercury.cam.bookingnotice.BookingNoticePoller;

import java.time.Duration;

import static com.coreoz.wisp.schedule.Schedules.fixedDelaySchedule;

public class PollerJobProvider implements Provider<Job> {
    private final BookingNoticePoller bookingNoticePoller;
    private final BookingNoticePollerConfig config;

    @Inject
    public PollerJobProvider(BookingNoticePoller bookingNoticePoller, BookingNoticePollerConfig config) {
        this.bookingNoticePoller = bookingNoticePoller;
        this.config = config;
    }

    @Override
    public Job get() {
        Integer pollIntervalInSec = config.getBookingNoticePollIntervalInSec();

        Scheduler scheduler = new Scheduler();

        return scheduler.schedule(bookingNoticePoller::loadNewBookingNotices,
                fixedDelaySchedule(Duration.ofSeconds(pollIntervalInSec)));
    }
}
