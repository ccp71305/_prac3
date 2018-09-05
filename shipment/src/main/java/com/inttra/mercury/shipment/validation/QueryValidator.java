package com.inttra.mercury.shipment.validation;

import com.inttra.mercury.shipment.exception.ShipmentRequestException;
import static com.inttra.mercury.shipment.source.DataSourceType.INTTRA;
import static com.inttra.mercury.shipment.source.DataSourceType.NON_INTTRA;
import org.apache.commons.lang3.StringUtils;

/**
 *
 *
 */
public class QueryValidator {

    private static final String ALPHANUMERIC_PATTERN = "^[a-zA-Z0-9]+$";

    public static void validateShipmentParameters(String billOfLadingNumber, String scac, String source) {
        if (scac == null || StringUtils.isBlank(scac)) {
            throw new ShipmentRequestException(ShipmentRequestException.SHIPMENT_REQ_EX.MISSING_SCAC_PARAM);
        } else if (!scac.matches(ALPHANUMERIC_PATTERN)) {
            //check regex
            throw new ShipmentRequestException(ShipmentRequestException.SHIPMENT_REQ_EX.INVALID_SCAC_PARAM);
        }
        if (billOfLadingNumber == null || StringUtils.isBlank(billOfLadingNumber)) {
            throw new ShipmentRequestException(ShipmentRequestException.SHIPMENT_REQ_EX.MISSING_BILL_OF_LADING_NUMBER_PARAM);
        } else if (!billOfLadingNumber.matches(ALPHANUMERIC_PATTERN)) {
            //check regex
            throw new ShipmentRequestException(ShipmentRequestException.SHIPMENT_REQ_EX.INVALID_BILL_OF_LADING_PARAM);
        }
        if (source != null && (!source.equals(INTTRA.getType()) && !source.equals(NON_INTTRA.getType()))) {
            throw new ShipmentRequestException(ShipmentRequestException.SHIPMENT_REQ_EX.INVALID_SOURCE_PARAM);
        }
    }

    public static void validateBookingParameters(String billOfLadingNumber, String scac, String source) {
        validateShipmentParameters(billOfLadingNumber, scac, source);
    }

    public static void validateSiParameters(String billOfLadingNumber, String scac, String source) {
        validateShipmentParameters(billOfLadingNumber, scac, source);
    }

}
