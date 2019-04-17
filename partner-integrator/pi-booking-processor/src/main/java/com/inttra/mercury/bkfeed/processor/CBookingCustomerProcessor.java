package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.processor.IFeedProcessor;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import lombok.extern.slf4j.Slf4j;

/**
 * The class for populating Customer data feed The elements used only in booking
 * are populated here
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 1,2013
 */
@Slf4j
public class CBookingCustomerProcessor extends CBKCustomerProcessor {


    public static IFeedProcessor getInstance() {

        return new CBookingCustomerProcessor();
    }

    /**
     * Function to populate properties
     *
     * @param piBRPropertiesType
     * @param bkHarmPropertiesType
     * @param bookingVO
     */
    protected void populateProperties(PIBRPropertiesType piBRPropertiesType,
                                      PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {
        new CBookingCustomerPropertiesBuilder().populateProperties(
                piBRPropertiesType, bkHarmPropertiesType, bookingVO);
    }

    /**
     * Function to populate the properties element. The elements common to SO
     * and Booking are populated here.
     */
    protected void populateDetails(PIBRDetailsType piBRDetailsType,
                                   DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
        new CBookingCustomerDetailsBuilder().populateDetails(piBRDetailsType,
                bkHarmDetailsType, bookingVO);
    }

}
