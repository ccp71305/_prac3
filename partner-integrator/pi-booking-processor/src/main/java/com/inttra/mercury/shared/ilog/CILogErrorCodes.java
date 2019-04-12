package com.inttra.mercury.shared.ilog;

import java.math.BigDecimal;

/**
 * @author sja002
 * 
 */
public class CILogErrorCodes
{
	public static final BigDecimal	INTEGRATOR_MESSAGE_CREATION_FAILED			           = new BigDecimal("500001");
	public static final BigDecimal	INTEGRATOR_MESSAGE_SENT_TO_ERROR_QUEUE		           = new BigDecimal("600001");
	public static final BigDecimal	INTEGRATOR_MESSAGE_NOT_SENT					           = new BigDecimal("600002");
	public static final BigDecimal	UNEXPECTED_EXCEPTION_IN_CLIENT				           = new BigDecimal("500002");
	public static final BigDecimal	ERROR_IN_PAYLOAD_PARSING					           = new BigDecimal("500003");
	public static final BigDecimal	ERROR_IN_DATA_SUPPLIMENTATION				           = new BigDecimal("600003");
	public static final BigDecimal	ERROR_CREATING_PARTNER_PAYLOAD				           = new BigDecimal("500004");
	public static final BigDecimal	ERROR_IN_SCHEMA_VALIDATION					           = new BigDecimal("500005");
	public static final BigDecimal	PARTNER_PAYLOAD_NOT_SENT_TO_STAGING_QUEUE	           = new BigDecimal("600004");
	public static final BigDecimal	UNEXPECTED_EXCEPTION_IN_MDB					           = new BigDecimal("500006");
	public static final BigDecimal	PARTNER_PAYLOAD_NOT_SENT_TO_ACTIVE_MQ		           = new BigDecimal("600005");
	// Partner FTP Router Changes
	public static final BigDecimal  ERROR_IN_SCHEMA_VALIDATION_FTP_ROUTER                  = new BigDecimal("500007");
	public static final BigDecimal  PARTNER_PAYLOAD_NOT_SENT_TO_FTP_ROUTER_STAGING_QUEUE   = new BigDecimal("600006");
	public static final BigDecimal  UNEXPECTED_EXCEPTION_IN_FTP_ROUTER_MDB                 = new BigDecimal("500008");
	public static final BigDecimal  ERROR_IN_PAYLOAD_PARSING_FTP_ROUTER                    = new BigDecimal("500009");
	public static final BigDecimal  ERROR_UPLOADING_TO_PARTNER_FTP                   = new BigDecimal("500010");
	
}
