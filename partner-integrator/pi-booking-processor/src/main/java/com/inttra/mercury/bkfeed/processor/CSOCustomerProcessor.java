package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.processor.IFeedProcessor;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;

// TODO: Auto-generated Javadoc

/**
 * This processor class is responsible for populating the ExportBRKewill object
 * with values from harmonization payload and missing details fetched from
 * database for SO requests.
 *
 * @author srh002
 * @version last updated : Jul 26, 2013
 * @since Jul 7,2013
 */
public class CSOCustomerProcessor extends CBKCustomerProcessor {
    /**
     * Gets the instance of CSOCustomerProcessor.
     *
     * @return instance of CSOCustomerProcessor
     */
    public static IFeedProcessor getInstance() {

        return new CSOCustomerProcessor();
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
        new CSOCustomerPropertiesBuilder().populateProperties(
                piBRPropertiesType, bkHarmPropertiesType, bookingVO);
    }

    /**
     * Function to populate the properties element. The elements common to SO
     * and Booking are populated here.
     */
    protected void populateDetails(PIBRDetailsType piBRDetailsType,
                                   DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
        new CSOCustomerDetailsBuilder().populateDetails(piBRDetailsType,
                bkHarmDetailsType, bookingVO);
    }
}
