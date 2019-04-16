package com.inttra.mercury.bkfeed.handler.impl;

import com.inttra.mercury.bkfeed.processor.CBookingCarrierProcessor;
import com.inttra.mercury.bkfeed.processor.CBookingCustomerProcessor;
import com.inttra.mercury.bkfeed.processor.CSOCustomerProcessor;
import com.inttra.mercury.bkfeed.service.CBookingFeedService;
import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.util.NStatus;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.ERuntime;
import com.inttra.mercury.common.handler.CFeedHandler;
import com.inttra.mercury.common.ilog.CILogContext;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.processor.IFeedProcessor;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Handler class for Booking service
 *
 * @author ini002
 */
@Slf4j
public class CBookingFeedHandler extends CFeedHandler {

    private static String BOOKING_STATUS = "BookingStatus";
    CBookingFeedService bookingFeedService;

    public CBookingFeedHandler(CBookingFeedService bookingFeedService) {
        this.bookingFeedService = bookingFeedService;
    }

    /**
     * Implemented method for message processing
     */
    @Override
    public void processMessage(CMessageContext messageContext, CILogContext logContext) throws EException {
        log.debug("[Method Entry][process]");
        final String PACKAGE_NAME = "com.inttra.mercury.common.schema.bkws.validate.v1";
        try {
            /* Retrieve data feed sub type, version_id
             * from Integrator message context and validate
			 */
            NDataFeedSubType datSubType = messageContext.getDataFeedSubType();
            BigDecimal version_id = messageContext.getTransactionId();

            if (version_id == null)
                throw new ERuntime.EInvalidMessageException("Booking version id is missing ");
            if (datSubType == null)
                throw new ERuntime.EInvalidMessageException("Datafeed subtype is null for vesrion " + version_id);

            String bkHarmPayload = null;
            ValidateAdditionalSync validateAdditionalSync = null;

			/* If the booking status is Request, register the booking
			 * for alerts
			 */
            try {
                String bookingStatus = messageContext.getProperty(BOOKING_STATUS);
                if (NStatus.Request.getName().equals(bookingStatus)) {
                    //CAlertService.getInstance().registerBKNTR(version_id, TOLERANCE_LIMIT_HOURS); JPV
                    log.debug("BK NTR Alert registering successful for verion " + version_id);
                }
            } catch (Exception e) {
                log.error("BK NTR Alert registering failed for version " + version_id);
                log.error("Exception: " + e.getMessage());
            }
			/* Unmarshal harmonization pay load to object
			 */
            bkHarmPayload = messageContext.getPayload();
            if (!CBKFeedUtil.isEmpty(bkHarmPayload)) {
                validateAdditionalSync = unmarshalPayloadToObject(
                        bkHarmPayload, ValidateAdditionalSync.class,
                        PACKAGE_NAME);
            } else {
                throw new ERuntime.EInvalidMessageException(
                        "BK HARM payload is null for version " + version_id);
            }

            log.debug("Processing transaction id: " + version_id);
			/* Create Booking Processor value object and set version id, Harmonization payload and
			 * partner object header
			 */
            CBookingVO processorVO = new CBookingVO(datSubType);
            processorVO.setVersionId(version_id);
            processorVO.setExportHeader(getHeader(messageContext, logContext));
            processorVO.setHarmObj(validateAdditionalSync);

            // Retrieve Booking details from DB
            bookingFeedService.getBookingDetailsForPartnerPayLoad(processorVO);

			/* invoke the process() method of the Processor class to create the partner object
			 */
			/* JPV
			CProcessorFactory processorFactory = CProcessorFactory.getInstance();
			IFeedProcessor feedProcessor = processorFactory.getProcessor(datSubType.toString());
			feedProcessor.process(processorVO);
			*/

            IFeedProcessor feedProcessor;
            if ("BOOKING_CUSTOMER".equals(datSubType.toString())) {
                feedProcessor = new CBookingCustomerProcessor();
            } else if ("BOOKING_CARRIER".equals(datSubType.toString())) {
                feedProcessor = new CBookingCarrierProcessor();
            } else if ("SO_CUSTOMER".equals(datSubType.toString())) {
                feedProcessor = new CSOCustomerProcessor();
            } else {
                throw new RuntimeException("Error ");
            }

            feedProcessor.process(processorVO);

			/* Marshal the object to Partner XML and set in message context
			 */
            String partnerPayload = marshalAnnotatedObject(processorVO.getPartnerObj());
            messageContext.setPartnerPayload(partnerPayload);

            log.debug(" feedProcessor completed :");

        } catch (ERuntime.EInvalidMessageException e) {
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
