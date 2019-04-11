package com.inttra.bkfeed.service;


import com.inttra.bkfeed.dao.CBookingFeedDao;
import com.inttra.bkfeed.vo.CBookingVO;

public class CBookingFeedService {

	public static CBookingFeedService getInstance(){
		return new CBookingFeedService();
	}


	public CBookingVO getBookingDetailsForPartnerPayLoad(CBookingVO bookingVO){
		//CBookingFeedDao.getInstance().getBookingDetailsForPartnerPayLoad(bookingVO); JPV

		return bookingVO;
	}
}
