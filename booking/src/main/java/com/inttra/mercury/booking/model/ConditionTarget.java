package com.inttra.mercury.booking.model;

/**
 * Property of a message on which a CarrierRule may be activated.
 */
public enum ConditionTarget {
	PLACE_OF_RECEIPT_LOCATION_ID,
	PLACE_OF_RECEIPT_COUNTRY_ID,
	BOOKER_COMPANY_ID,
	CHANNEL,
	PLACE_OF_DELIVERY_LOCATION_ID,
	PLACE_OF_DELIVERY_COUNTRY_ID
}
