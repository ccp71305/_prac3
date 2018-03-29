package com.inttra.mercury.cam.customassert;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;

public class BookingNoticeAssert extends AbstractAssert<BookingNoticeAssert, BookingNotice> {

    public BookingNoticeAssert(BookingNotice bookingNotice) {
        super(bookingNotice, BookingNoticeAssert.class);
    }

    public static BookingNoticeAssert assertBookingNotice(BookingNotice actualBookingNotice) {
        return new BookingNoticeAssert(actualBookingNotice);
    }

    public BookingNoticeAssert isMatched() {
        Assertions.assertThat(actual.isMatched()).isTrue();
        return this;
    }

    public BookingNoticeAssert isNotMatched() {
        Assertions.assertThat(actual.isMatched()).isFalse();
        return this;
    }

    public BookingNoticeAssert hasAllocationId(String expectedAllocationId) {
        Assertions.assertThat(actual.getAllocationId()).isEqualTo(expectedAllocationId);
        return this;
    }

    public BookingNoticeAssert hasSupplyId(String expectedSupplyId) {
        Assertions.assertThat(actual.getSupplyId()).isEqualTo(expectedSupplyId);
        return this;
    }

    public BookingNoticeAssert hasNoAllocationId() {
        Assertions.assertThat(actual.getAllocationId()).isNull();
        return this;
    }
}
