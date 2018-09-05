package com.inttra.mercury.shipment.exception;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.exception.MercuryUuidException;
import java.util.UUID;

/**
 * This exception holds messages which will be mapped to 500 http responses
 *
 */
public class ShipmentServiceException extends MercuryUuidException {

    public static enum SHIPMENT_SVC_EX {

        //generic exception
        GENERIC_SERVICE_EXCEPTION(850, "An internal error has occurred. Please try your request again.");

        private final int errorCode;
        private final String errorMessage;
        private static final ImmutableMap<String, String> mapError;

        static {
            ImmutableMap.Builder<String, String> builder = new ImmutableMap.Builder<>();
            for (SHIPMENT_SVC_EX s : SHIPMENT_SVC_EX.values()) {
                builder.put(Integer.toString(s.errorCode), s.errorMessage);
            }
            mapError = builder.build();
        }

        private SHIPMENT_SVC_EX(int code, String message) {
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

    public ShipmentServiceException(SHIPMENT_SVC_EX shipmentSvcEx) {
        super();
        if (null == shipmentSvcEx) {
            shipmentSvcEx = SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION;
        }
        this.errorCode = shipmentSvcEx.getErrorCode();
        this.errorMessage = shipmentSvcEx.getErrorMessage();
    }

    public ShipmentServiceException(UUID interruptionId, SHIPMENT_SVC_EX shipmentSvcEx) {
        super(interruptionId);
        if (null == shipmentSvcEx) {
            shipmentSvcEx = SHIPMENT_SVC_EX.GENERIC_SERVICE_EXCEPTION;
        }
        this.errorCode = shipmentSvcEx.getErrorCode();
        this.errorMessage = shipmentSvcEx.getErrorMessage();
    }
}
