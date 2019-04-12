package com.inttra.mercury.bkfeed.service;


import com.inttra.mercury.bkfeed.dao.CBookingFeedDao;
import com.inttra.mercury.bkfeed.vo.CBookingVO;

public class CBookingFeedService {

	public static CBookingFeedService getInstance(){
		return new CBookingFeedService();
	}

	public CBookingVO getBookingDetailsForPartnerPayLoad(CBookingVO bookingVO){
		CBookingFeedDao.getInstance().getBookingDetailsForPartnerPayLoad(bookingVO);
		return bookingVO;
	}
}
