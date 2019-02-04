package com.inttra.mercury.cam.bookingnotice.persistence;

import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import com.inttra.mercury.cam.redshift.model.ReferenceType;
import org.apache.commons.lang.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeFinderTest {
    private static final String FREIGHT_FORWARDER_REFERENCE = "FFREF";
    private static final String INTTRA_REFERENCE = "INTTRAREF";
    private static final String CARRIER_BOOKING_NUMBER = "CBN";

    @Mock
    private ViewRecovery viewRecovery;

    @Mock
    private BookingNoticeService bookingNoticeService;

    @InjectMocks
    private BookingNoticeFinder bookingNoticeFinder;

    @Before
    public void setUp() {
        given(viewRecovery.recover(ArgumentMatchers.<BookingNotice>any(), any())).willReturn(new BookingNoticeView());
    }

    @Test
    public void shouldFindRelatedBookingNotices1() {
        //given
        final BookingNotice bookingNotice1 = new BookingNoticeBuilder()
                .inttraReference(INTTRA_REFERENCE)
                .carrierBookingNumber(CARRIER_BOOKING_NUMBER)
                .build();
        final BookingNotice bookingNotice2 = new BookingNoticeBuilder()
                .inttraReference(INTTRA_REFERENCE)
                .build();
        saveBookingNotices(bookingNotice1, bookingNotice2);

        //when
        final BookingNotice bookingNotice = new BookingNoticeBuilder()
                .freightForwarderReference(FREIGHT_FORWARDER_REFERENCE)
                .carrierBookingNumber(CARRIER_BOOKING_NUMBER)
                .build();
        final List<BookingNotice> relatedBookingNotices =
                bookingNoticeFinder.findRelatedBookingNotices(null, bookingNotice);

        //then
        assertThat(relatedBookingNotices).containsExactlyInAnyOrder(
                bookingNotice1, bookingNotice2, bookingNotice
        );
    }

    @Test
    public void shouldFindRelatedBookingNotices2() {
        //given
        final BookingNotice bookingNotice1 = new BookingNoticeBuilder()
                .freightForwarderReference(FREIGHT_FORWARDER_REFERENCE)
                .carrierBookingNumber(CARRIER_BOOKING_NUMBER)
                .build();
        final BookingNotice bookingNotice2 = new BookingNoticeBuilder()
                .inttraReference(INTTRA_REFERENCE)
                .build();
        saveBookingNotices(bookingNotice1, bookingNotice2);

        //when
        final BookingNotice bookingNotice = new BookingNoticeBuilder()
                .inttraReference(INTTRA_REFERENCE)
                .carrierBookingNumber(CARRIER_BOOKING_NUMBER)
                .build();
        final List<BookingNotice> relatedBookingNotices =
                bookingNoticeFinder.findRelatedBookingNotices(null, bookingNotice);

        //then
        assertThat(relatedBookingNotices).containsExactlyInAnyOrder(
                bookingNotice1, bookingNotice2, bookingNotice
        );
    }

    @Test
    public void shouldFindRelatedBookingNotices3() {
        //given
        final BookingNotice bookingNotice1 = new BookingNoticeBuilder()
                .freightForwarderReference(FREIGHT_FORWARDER_REFERENCE)
                .inttraReference(INTTRA_REFERENCE)
                .build();
        final BookingNotice bookingNotice2 = new BookingNoticeBuilder()
                .carrierBookingNumber(CARRIER_BOOKING_NUMBER)
                .build();
        saveBookingNotices(bookingNotice1, bookingNotice2);

        //when
        final BookingNotice bookingNotice = new BookingNoticeBuilder()
                .inttraReference(INTTRA_REFERENCE)
                .carrierBookingNumber(CARRIER_BOOKING_NUMBER)
                .build();
        final List<BookingNotice> relatedBookingNotices =
                bookingNoticeFinder.findRelatedBookingNotices(null, bookingNotice);

        //then
        assertThat(relatedBookingNotices).containsExactlyInAnyOrder(
                bookingNotice1, bookingNotice2, bookingNotice
        );
    }

    @Test
    public void shouldFindRelatedBookingNotices4() {
        //given
        final BookingNotice bookingNotice1 = new BookingNoticeBuilder()
                .freightForwarderReference(FREIGHT_FORWARDER_REFERENCE)
                .build();
        final BookingNotice bookingNotice2 = new BookingNoticeBuilder()
                .carrierBookingNumber(CARRIER_BOOKING_NUMBER)
                .build();
        saveBookingNotices(bookingNotice1, bookingNotice2);

        //when
        final BookingNotice bookingNotice = new BookingNoticeBuilder()
                .freightForwarderReference(FREIGHT_FORWARDER_REFERENCE)
                .carrierBookingNumber(CARRIER_BOOKING_NUMBER)
                .build();
        final List<BookingNotice> relatedBookingNotices =
                bookingNoticeFinder.findRelatedBookingNotices(null, bookingNotice);

        //then
        assertThat(relatedBookingNotices).containsExactlyInAnyOrder(
                bookingNotice1, bookingNotice2, bookingNotice
        );
    }

    @Test
    public void shouldFindRelatedBookingNotices5() {
        //given

        //when
        final BookingNotice bookingNotice = new BookingNoticeBuilder()
                .freightForwarderReference(FREIGHT_FORWARDER_REFERENCE)
                .carrierBookingNumber(CARRIER_BOOKING_NUMBER)
                .build();
        final List<BookingNotice> relatedBookingNotices =
                bookingNoticeFinder.findRelatedBookingNotices(null, bookingNotice);

        //then
        assertThat(relatedBookingNotices).containsExactlyInAnyOrder(
                bookingNotice
        );
    }

    @Test
    public void shouldIgnoreInvalidBookingNotices() {
        //given
        final BookingNotice bookingNotice1 = new BookingNoticeBuilder()
                .freightForwarderReference(FREIGHT_FORWARDER_REFERENCE)
                .inttraReference(INTTRA_REFERENCE)
                .build();
        final BookingNotice bookingNotice2 = new BookingNoticeBuilder()
                .freightForwarderReference(FREIGHT_FORWARDER_REFERENCE)
                .build();
        saveBookingNotices(bookingNotice1, bookingNotice2);
        markBookingNoticesAsInvalid(bookingNotice2);

        //when
        final BookingNotice bookingNotice = new BookingNoticeBuilder()
                .inttraReference(INTTRA_REFERENCE)
                .build();
        final List<BookingNotice> relatedBookingNotices =
                bookingNoticeFinder.findRelatedBookingNotices(null, bookingNotice);

        //then
        assertThat(relatedBookingNotices).containsExactlyInAnyOrder(
                bookingNotice1, bookingNotice
        );
    }

    private void saveBookingNotices(BookingNotice... bookingNotices) {
        final List<BookingNotice> inttraBookingNotices = Arrays.stream(bookingNotices)
                .filter(bN -> StringUtils.isNotBlank(bN.getInttraReference())).collect(toList());
        given(bookingNoticeService.findByINTTRARef(any(), eq(INTTRA_REFERENCE)))
                .willReturn(inttraBookingNotices);

        final List<BookingNotice> carrierBookingNotices = Arrays.stream(bookingNotices)
                .filter(bN -> StringUtils.isNotBlank(bN.getCarrierBookingNumber())).collect(toList());
        given(bookingNoticeService.findByCarrierBookingNumber(any(), eq(CARRIER_BOOKING_NUMBER)))
                .willReturn(carrierBookingNotices);

        final List<BookingNotice> freightForwarderBookingNotices = Arrays.stream(bookingNotices)
                .filter(bN -> StringUtils.isNotBlank(bN.getFreightForwarderReference())).collect(toList());
        given(bookingNoticeService.findByFreightForwarderRef(any(), eq(FREIGHT_FORWARDER_REFERENCE)))
                .willReturn(freightForwarderBookingNotices);
    }

    private void markBookingNoticesAsInvalid(BookingNotice... bookingNotices) {
        BookingNoticeView view = new BookingNoticeView();
        view.onRequestRejected(null);

        for (BookingNotice bookingNotice : bookingNotices) {
            given(viewRecovery.recover(eq(bookingNotice), any())).willReturn(view);
        }
    }

    private class BookingNoticeBuilder {
        private String freightForwarderReference;
        private String inttraReference;
        private String carrierBookingNumber;

        BookingNoticeBuilder freightForwarderReference(String freightForwarderReference) {
            this.freightForwarderReference = freightForwarderReference;
            return this;
        }

        BookingNoticeBuilder inttraReference(String inttraReference) {
            this.inttraReference = inttraReference;
            return this;
        }

        BookingNoticeBuilder carrierBookingNumber(String carrierBookingNumber) {
            this.carrierBookingNumber = carrierBookingNumber;
            return this;
        }

        public BookingNotice build() {
            return BookingNotice.builder()
                    .uniqueId(UUID.randomUUID().toString())
                    .freightForwarderReference(freightForwarderReference)
                    .inttraReference(inttraReference)
                    .carrierBookingNumber(carrierBookingNumber)
                    .references(getReferences())
                    .build();
        }

        private List<Reference> getReferences() {
            List<Reference> references = new ArrayList<>();
            if (freightForwarderReference != null) {
                references.add(new Reference(ReferenceType.FFReferenceNumber.getCode(), freightForwarderReference));
            }
            if (carrierBookingNumber != null) {
                references.add(new Reference(ReferenceType.CarrierBookingNumber.getCode(), carrierBookingNumber));
            }
            return references;
        }
    }
}
