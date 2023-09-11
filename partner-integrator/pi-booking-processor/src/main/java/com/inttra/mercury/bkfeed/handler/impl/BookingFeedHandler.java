package com.inttra.mercury.bkfeed.handler.impl;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.processor.CBookingCarrierProcessor;
import com.inttra.mercury.bkfeed.processor.CBookingCustomerProcessor;
import com.inttra.mercury.bkfeed.processor.CSOCustomerProcessor;
import com.inttra.mercury.bkfeed.service.BookingFeedService;
import com.inttra.mercury.bkfeed.service.BookingService;
import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.ERuntime;
import com.inttra.mercury.common.handler.CFeedHandler;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.processor.IFeedProcessor;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Handler class for Booking service
 */
@Slf4j
public class BookingFeedHandler extends CFeedHandler {

    private BookingFeedService bookingFeedService;
    private BookingService bookingService;

    @Inject
    public BookingFeedHandler(BookingFeedService bookingFeedService, BookingService bookingService) {
        this.bookingFeedService = bookingFeedService;
        this.bookingService = bookingService;
    }

    /**
     * Implemented method for message processing
     */
    @Override
    public void processMessage(CMessageContext messageContext) throws EException {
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

            String bkHarmPayload;
            ValidateAdditionalSync validateAdditionalSync;

            /* Unmarshal harmonization pay load to object
             */
            bkHarmPayload = messageContext.getPayload();
            log.info("bkHarmPayload:::"+bkHarmPayload);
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
            processorVO.setExportHeader(getHeader(messageContext));
            processorVO.setHarmObj(validateAdditionalSync);

            // Retrieve Booking details from DB
            bookingFeedService.getBookingDetailsForPartnerPayLoad(processorVO);

            IFeedProcessor feedProcessor = null;
            if ("BOOKING_CUSTOMER".equals(datSubType.toString())) {
                feedProcessor = new CBookingCustomerProcessor();
            } else if ("BOOKING_CARRIER".equals(datSubType.toString())) {
                feedProcessor = new CBookingCarrierProcessor();
            } else if ("SO_CUSTOMER".equals(datSubType.toString())) {
                feedProcessor = new CSOCustomerProcessor();
            } else {
                log.error("Unknown message type");
            }

            if (feedProcessor != null) {
                feedProcessor.process(processorVO);
                // process booking to cloud
                bookingService.processBookingMessage(processorVO);
                messageContext.setPartnerObject(processorVO.getPartnerObj());
            }
            log.debug(" feedProcessor completed :");
        } catch (Exception e) {
            log.error("Error occured while processing the message ", e);
            EDataSupplementationException ex = new EDataSupplementationException(e.getMessage());
            ex.setStackTrace(e.getStackTrace());
            throw ex;
        }
    }
}
