package com.inttra.mercury.bkfeed.service;


import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.dao.BookingFeedDao;
import com.inttra.mercury.bkfeed.vo.CBookingVO;

public class BookingFeedService {
    private final BookingFeedDao bookingFeedDao;

    @Inject
    public BookingFeedService(BookingFeedDao bookingFeedDao) {
        this.bookingFeedDao = bookingFeedDao;
    }

    public CBookingVO getBookingDetailsForPartnerPayLoad(CBookingVO bookingVO) {
        bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);
        return bookingVO;
    }
}
