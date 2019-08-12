package com.inttra.mercury.oceanschedules.exception;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.util.SearchDateType;

import java.util.UUID;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT_ONLY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.INCLUDE_NEARBY_DESTINATION_PORTS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.INCLUDE_NEARBY_ORIGIN_PORTS;


/**
 * This exception holds messages which will be mapped to 400 http responses
 *
 */
public class MercuryOSRequestException extends MercuryUuidException {

    public static enum MER_OSREQ_EX {

        //generic bad request
        GENERIC_BAD_REQUEST(4000, "Bad request."),
        INVALID_REQUEST_PAYLOAD(4100, "Invalid request payload."),
        MISSING_REQUIRED_QUERY_PARAM(4400, "Missing required query param."),
        INVALID_SEARCH_DATE_FORMAT(4410, "Invalid search date format."),
        INVALID_SEARCH_DATE_TYPE(4411, "Invalid parameter searchDateType. Must be one of [" +
                SearchDateType.ByDepartureDate.name() + ", " + SearchDateType.ByArrivalDate.name() +
                "]"),
        INVALID_NEARBY_ORIGIN_PORTS_PARAM_FORMAT(4412, "Invalid parameter format for " +
                INCLUDE_NEARBY_ORIGIN_PORTS +
                ". Must be 'true' or 'false'."),
        INVALID_NEARBY_DESTINATION_PORTS_PARAM_FORMAT(4413, "Invalid parameter format for " +
                INCLUDE_NEARBY_DESTINATION_PORTS +
                ". Must be 'true' or 'false'."),
        INVALID_ORIGIN(4415, "Invalid origin UN location code."),
        INVALID_DESTINATION(4420, "Invalid destination UN location code."),
        INVALID_WEEKS_OUT(4425, "Weeks out must be a whole number between 1 to 6"),
        INVALID_DIRECT_ONLY_FORMAT(4430, "Invalid parameter format for " +
                DIRECT_ONLY +
                ". Must be 'true' or 'false'."),
        ;


        private final int errorCode;
        private final String errorMessage;
        private static final ImmutableMap<String, String> mapError;

        static {
            ImmutableMap.Builder<String, String> builder = new ImmutableMap.Builder<>();
            for (MER_OSREQ_EX s : MER_OSREQ_EX.values()) {
                builder.put(Integer.toString(s.errorCode), s.errorMessage);
            }
            mapError = builder.build();
        }

        private MER_OSREQ_EX(int code, String message) {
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

    public MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX merReqEx) {
        super();
        if (null == merReqEx) {
            merReqEx = MER_OSREQ_EX.GENERIC_BAD_REQUEST;
        }
        this.errorCode = merReqEx.getErrorCode();
        this.errorMessage = merReqEx.getErrorMessage();
    }

    public MercuryOSRequestException(UUID interruptionId,
            MercuryOSRequestException.MER_OSREQ_EX merReqEx) {
        super(interruptionId);
        if (null == merReqEx) {
            merReqEx = MER_OSREQ_EX.GENERIC_BAD_REQUEST;
        }
        this.errorCode = merReqEx.getErrorCode();
        this.errorMessage = merReqEx.getErrorMessage();
    }
}
