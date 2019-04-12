package com.inttra.mercury.shared.alerts;

public interface IAlertConstants {
	
	String TIMER_FETCH_SIZE_PROPERTY 	= "alertfeedtimer.fetch.size";
	String BK_NTR_TOLERANCE_LIMIT_TIME_PROPERTY = "bk.ntr.alert.tolerance.limit.time";
	
	String ALERT_FEED_ID_ELEMENT	= "AlertFeedId";
	String ALERT_DATE_ELEMENT 		= "AlertDate";
	String MODULE_ALERTFEED 		= "alertfeed";
	String RESOURCE_BUNDLE 			= "resource";
	//Queue Senders
	String ALERTS_QUEUE_SENDER		= "alerts";
	String ALERTS_ERR_QUEUE_SENDER	= "alerts.error";
	
	//Export Kewill
	String CONTENT_SCHEMA_VERSION 	= "1.0";
	String FORMAT_CCYYMMDDHHMMSS 	= "yyyyMMddhhmmss";
	String FORMAT_CCYYMMDDHHMM 		= "yyyyMMddhhmm";
	Integer EXPIRATION_HRS 			= 120;
	
}
