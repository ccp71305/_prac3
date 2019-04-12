package com.inttra.mercury.bkfeed.handler.impl;

import java.math.BigDecimal;

import com.inttra.mercury.bkfeed.processor.CBookingCustomerProcessor;
import com.inttra.mercury.bkfeed.service.CBookingFeedService;
import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.EException;
import com.inttra.mercury.common.persistence.EPersistence;
import com.inttra.mercury.common.util.CStringUtil;
import com.inttra.mercury.ejb.shared.handler.CFeedHandler;
import com.inttra.mercury.ejb.shared.handler.IFeedHandler;
import com.inttra.mercury.ejb.shared.processor.IFeedProcessor;
import com.inttra.mercury.ejb.shared.util.CMessageContext;
import com.inttra.mercury.shared.alerts.IAlertConstants;
import com.inttra.mercury.shared.booking.NStatus;
import com.inttra.mercury.shared.ilog.CILogContext;
import com.inttra.mercury.shared.ilog.NDataFeedSubType;
import com.inttra.mercury.shared.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.shared.visibility.exception.EDataSupplementationException;
import com.inttra.mercury.shared.visibility.exception.EInvalidMessageException;
import lombok.extern.slf4j.Slf4j;

/**
 * Handler class for Booking service
 *
 * @author ini002
 *
 */
@Slf4j
public class CBookingFeedHandler extends CFeedHandler {

	private static CBookingFeedHandler self = new CBookingFeedHandler();
	// Booking status property in the integrator message
	private static String BOOKING_STATUS	= "BookingStatus";
	// tolerance limit hours defaulted to 18 hours
	private static int TOLERANCE_LIMIT_HOURS = 18;

	/* Load the tolerance limit hours required for alert registering
	 * from the System properties
	 */
	static{
		String limit_time = null;
		try{
			limit_time = System.getProperty(IAlertConstants.BK_NTR_TOLERANCE_LIMIT_TIME_PROPERTY);
			// Parse the tolerance limit time to hours (1 sec = 1/3600 hours)
			TOLERANCE_LIMIT_HOURS = CStringUtil.parseSeconds(limit_time)/3600;
			log.debug("BK NTR TOLERANCE LIMIT HOURS value is set to :"+TOLERANCE_LIMIT_HOURS);
		} catch (Throwable e){
			log.error("Configured "+IAlertConstants.BK_NTR_TOLERANCE_LIMIT_TIME_PROPERTY+" value is invalid: "+limit_time);
			log.error(e.getMessage());
		}
	}

	private CBookingFeedHandler(){
		//Made singleton
	}

	/**
	 * This method is used by the Handler factory to return the handler class to the caller
	 * @return CBookingFeedHandler instance
	 */
	public static IFeedHandler getInstance() {
		return self;
	}

	/**
	 * Implemented method for message processing
	 */
	@Override
	public void processMessage(CMessageContext messageContext, CILogContext logContext) throws EException {
		log.debug("[Method Entry][process]");
		final String PACKAGE_NAME= "com.inttra.mercury.shared.schema.bkws.validate.v1";
		try {
			/* Retrieve data feed sub type, version_id
			 * from Integrator message context and validate
			 */
			NDataFeedSubType datSubType = messageContext.getDataFeedSubType();
			BigDecimal version_id = messageContext.getTransactionId();

			if (version_id == null)
				throw new EInvalidMessageException("Booking version id is missing ");
			if (datSubType == null)
				throw new EInvalidMessageException("Datafeed subtype is null for vesrion "+version_id);

			String bkHarmPayload=null;
	        ValidateAdditionalSync validateAdditionalSync = null;

			/* If the booking status is Request, register the booking
			 * for alerts
			 */
	        try{
				String bookingStatus = messageContext.getProperty(BOOKING_STATUS);
				if(NStatus.Request.getName().equals(bookingStatus) ){
					//CAlertService.getInstance().registerBKNTR(version_id, TOLERANCE_LIMIT_HOURS); JPV
					log.debug("BK NTR Alert registering successful for verion "+version_id);
				}
			} catch (Exception e){
				log.error("BK NTR Alert registering failed for version "+version_id);
				log.error("Exception: "+e.getMessage());
			}
			/* Unmarshal harmonization pay load to object
			 */
			bkHarmPayload = messageContext.getPayload();
			if (!CBKFeedUtil.isEmpty(bkHarmPayload)) {
				validateAdditionalSync = unmarshalPayloadToObject(
						bkHarmPayload, ValidateAdditionalSync.class,
						PACKAGE_NAME);
			} else {
				throw new EInvalidMessageException(
						"BK HARM payload is null for version " + version_id);
			}

			log.debug("Processing transaction id: "+version_id);
			/* Create Booking Processor value object and set version id, Harmonization payload and
			 * partner object header
			 */
			CBookingVO processorVO = new CBookingVO(datSubType);
			processorVO.setVersionId(version_id);
			processorVO.setExportHeader(getHeader(messageContext, logContext));
			processorVO.setHarmObj(validateAdditionalSync);

			// Retrieve Booking details from DB
			CBookingFeedService.getInstance().getBookingDetailsForPartnerPayLoad(processorVO);

			/* invoke the process() method of the Processor class to create the partner object
			 */
			/* JPV
			CProcessorFactory processorFactory = CProcessorFactory.getInstance();
			IFeedProcessor feedProcessor = processorFactory.getProcessor(datSubType.toString());
			feedProcessor.process(processorVO);
			*/

			IFeedProcessor feedProcessor = new CBookingCustomerProcessor();
			feedProcessor.process(processorVO);

			/* Marshal the object to Partner XML and set in message context
			 */
			String partnerPayload = marshalAnnotatedObject(processorVO.getPartnerObj());
			messageContext.setPartnerPayload(partnerPayload);

			log.debug(" feedProcessor completed :");

		} catch (EInvalidMessageException e) {
			log.error("Exception :" + e.getMessage());
			throw e;
		} catch (EDataSupplementationException e) {
			log.error("Exception :" + e.getMessage());
			throw e;
		} catch (Exception e) {
			e.printStackTrace();
			log.error("Error occured while processing the message " + e.getMessage());
			EDataSupplementationException ex = new EDataSupplementationException(e.getMessage());
			ex.setStackTrace(e.getStackTrace());
			throw ex;
		}

		log.debug("[Method Exit][process]");
	}

}
