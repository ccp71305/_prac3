package com.inttra.mercury.shipment.exception;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.shipment.source.DataSourceType;
import java.util.Arrays;
import java.util.UUID;

/**
 * This exception holds messages which will be mapped to 400 http responses
 *
 */
public class ShipmentRequestException extends MercuryUuidException {

    public static enum SHIPMENT_REQ_EX {

        //generic bad request
        GENERIC_INVALID_REQUEST(5500, "Invalid request."),
        NO_CARRIER_FOUND_WITH_SCAC(5501, "No carrier found with the provided scac code."),
        INVALID_SOURCE_PARAM(5502, "Invalid 'source' query parameter. Must be one of " + Arrays.toString(DataSourceType.values())),
        MISSING_BILL_OF_LADING_NUMBER(5503, "Missing 'billOfLadingNumber' query parameter."),
        MISSING_SCAC(5504, "Missing 'scac' query parameter."),
        NO_SHIPMENT_DATA_FOUND(5505, "No shipment data found.");

        private final int errorCode;
        private final String errorMessage;
        private static final ImmutableMap<String, String> mapError;

        static {
            ImmutableMap.Builder<String, String> builder = new ImmutableMap.Builder<>();
            for (SHIPMENT_REQ_EX s : SHIPMENT_REQ_EX.values()) {
                builder.put(Integer.toString(s.errorCode), s.errorMessage);
            }
            mapError = builder.build();
        }

        private SHIPMENT_REQ_EX(int code, String message) {
            this.errorCode = code;
            this.errorMessage = message;
        }

        public int getErrorCode() {
            return errorCode;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public static String getErrorMessage(int errorCode) {
            String code = Integer.toString(errorCode);
            if (mapError.containsKey(code)) {
                return mapError.get(code);
            }
            return null;
        }
    }

    public ShipmentRequestException(SHIPMENT_REQ_EX shipmentReqEx) {
        super();
        if (null == shipmentReqEx) {
            shipmentReqEx = SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST;
        }
        this.errorCode = shipmentReqEx.getErrorCode();
        this.errorMessage = shipmentReqEx.getErrorMessage();
    }

    public ShipmentRequestException(UUID interruptionId, SHIPMENT_REQ_EX shipmentReqEx) {
        super(interruptionId);
        if (null == shipmentReqEx) {
            shipmentReqEx = SHIPMENT_REQ_EX.GENERIC_INVALID_REQUEST;
        }
        this.errorCode = shipmentReqEx.getErrorCode();
        this.errorMessage = shipmentReqEx.getErrorMessage();
    }
}
