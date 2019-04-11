package com.inttra.shared.alerts;

import java.math.BigDecimal;
import java.util.List;

/**
 * The Class CAlertService.
 */
public class CAlertService  {

	/**
	 * Gets the single instance of CAlertService.
	 *
	 * @return single instance of CAlertService
	 */
	public static CAlertService getInstance(){
		return new CAlertService();   //JPV
	}
	
	/**
	 * Register booking for NTR alert.
	 *
	 * @param version_id the version_id
	 * @param tolerance_limit_hrs the tolerance_limit_hrs
	 */
	/*
	@TX_REQUIRES_NEW
	public void registerBKNTR(BigDecimal version_id, int tolerance_limit_hrs){
		log.info("Register Booking version "+version_id+" for alerts");
		CAlertDao.getInstance().insertBKNTR(version_id, tolerance_limit_hrs);
	}
	*/
	/**
	 * Gets the records for triggering alerts.
	 *
	 * @param fetch_size the fetch_size
	 * @return the alert records
	 */
	/*
	@TX_REQUIRES_NEW
	public List<CAlertObject> getBKNTRRecords(int fetch_size){
		
		List<CAlertObject> list = CAlertDao.getInstance().getBKNTRRecords(fetch_size);
		
		return list;
	}
	*/
	
	/**
	 * Update alert feed status.
	 *
	 * @param list the list of alert records for which the status to be updated
	 * @param status the status
	 */
	/*
	@TX_REQUIRES_NEW
	public void updateAlertFeedStatus(List<BigDecimal> list, NFeedStatusType status){
		if (list != null && !list.isEmpty()){
			log.info("Update "+list.size()+ " records with status id - "+status);
			CAlertDao.getInstance().updateAlertFeedStatus(list, status);
		}
	}
	*/
	/**
	 * Populate  alert details.
	 *
	 * @param alertObj the alert object
	 */
	/*
	@TX_REQUIRED
	public void populateBKNTRAlertDetails(CAlertObject alertObj){
		CAlertDao.getInstance().populateBKNTRAlertDetails(alertObj);
	}
	*/
	
	/**
	 * Reset alert feed record in PROCESSING status to SUBMITTED or COMPLETED.
	 */
	/*
	@TX_REQUIRES_NEW
	public void resetAlertFeedStatus(){
	    CAlertDao.getInstance().resetAlertFeedStatus();
	}
	*/
}
