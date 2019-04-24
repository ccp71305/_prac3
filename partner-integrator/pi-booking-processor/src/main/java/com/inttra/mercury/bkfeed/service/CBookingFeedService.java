package com.inttra.mercury.bkfeed.service;


import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.dao.CBookingFeedDao;
import com.inttra.mercury.bkfeed.vo.CBookingVO;

public class CBookingFeedService {
    private final CBookingFeedDao bookingFeedDao;

    @Inject
    public CBookingFeedService(CBookingFeedDao bookingFeedDao) {
        this.bookingFeedDao = bookingFeedDao;
    }

    public CBookingVO getBookingDetailsForPartnerPayLoad(CBookingVO bookingVO) {
        bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);
        return bookingVO;
    }
}
