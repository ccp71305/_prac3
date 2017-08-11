package com.inttra.mercury.oceanschedules.exception;

import com.inttra.mercury.exception.MercuryUuidException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * This exception holds messages which will be mapped to 500 level rest responses
 *
 */
public class MercuryOSServiceException extends MercuryUuidException {

    public static enum MER_OSSVC_EX {

        //generic exception
        GENERIC_SERVICE_EXCEPTION(3100, "An error occurred"),
        //mercury resource failures
        RESOURCE_FETCH_EXCEPTION(3101, "Resource fetch exception."),
        RESOURCE_CREATE_EXCEPTION(3102, "Resource create exception."),
        RESOURCE_UPDATE_EXCEPTION(3103, "Resource update exception."),
        RESOURCE_PATCH_EXCEPTION(3104, "Resource patch exception."),
        RESOURCE_DELETE_EXCEPTION(3105, "Resource delete exception."),
        //rest client method not implemented
        REST_CLIENT_UNKNOWN_METHOD_REQUEST(3300, "Unknown rest client method request"),
        REST_CLIENT_REQUEST_FAILURE(3301, "Rest client request failed."),
        REST_CLIENT_WEBTARGET_BUILD_FAILURE(3302, "Rest client webtarget build failure."),
        REST_CLIENT_INVALID_ELASTIC_SEARCH_URL(3303, "Rest client invalid elastic search url."),
        //rest client get request failures
        REST_CLIENT_GET_FAILURE(3305, "Rest client failed to resolve get request."),
        //rest client post request failures
        REST_CLIENT_POST_FAILURE(3310, "Rest client failed to resolve get request."),
        //rest client put request failures
        REST_CLIENT_PUT_FAILURE(3320, "Rest client failed to resolve get request."),
        //rest client patch request failures
        REST_CLIENT_PATCH_FAILURE(3330, "Rest client failed to resolve get request."),
        //rest client delete request failures
        REST_CLIENT_DELETE_FAILURE(3340, "Rest client failed to resolve get request."),
        //rest client mapping failures
        REST_CLIENT_RESPONSE_MAPPING_ERROR(3350, "Rest client failed to map response."),
        //rest client response client request errors
        REST_CLIENT_RESOURCE_UNKNOWN_ERROR(3399, "Rest client resource unknown error."),
        REST_CLIENT_RESOURCE_BAD_REQUEST(3400, "Rest client request failure."),
        REST_CLIENT_RESOURCE_UNAUTHORIZED(3401, "Rest client resource unauthorized."),
        REST_CLIENT_RESOURCE_FORBIDDEN(3403, "Rest client resource forbidden."),
        REST_CLIENT_RESOURCE_NOT_FOUND(3404, "Rest client resource not found."),
        REST_CLIENT_RESOURCE_UNSUPPORTED_MEDIA_TYPE(3415,
                "Rest client resource unsupported media type."),
        //rest client response internal server errors
        REST_CLIENT_RESOURCE_ISE(3500, "Rest client resource internal server error."),
        REST_CLIENT_RESOURCE_NOT_IMPLEMENTED(3501, "Rest client resource not implemented."),
        REST_CLIENT_RESOURCE_BAD_GATEWAY(3502, "Rest client resource bad gateway."),
        REST_CLIENT_RESOURCE_SERVICE_UNAVAILABLE(3503, "Rest client resource service unavailable."),
        REST_CLIENT_RESOURCE_GATEWAY_TIMEOUT(3504, "Rest client resource gateway timeout."),
        REST_CLIENT_NETWORK_AUTHENTICATION_REQUIRED(3511,
                "Rest client network authentication required."),
        //rest client authorizations
        REST_CLIENT_FAILURE_TO_ADD_AUTHORIZATIONS(3550, "Rest client failure to add authorizations."),
        REST_CLIENT_AUTHORIZATIONS_INVALID_ELASTIC_SCOPE_TIME(3551,
                "Rest client invalid elastic scope authorization time."),
        REST_CLIENT_AUTHORIZATIONS_INVALID_ALROGITHM(3552,
                "Rest client invalid authorization algorithm."),
        REST_CLIENT_AUTHORIZATIONS_INVALID_KEY_IN_KEYSPEC(3553,
                "Rest client invalid key in keyspec."),
        //general exceptions
        INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED(3601,
                "INTTRA fallback schedule data resource not defined."),
        INTTRA_CARRIER_DATA_RESOURCE_NOT_DEFINED(3602, "INTTRA carrier data resource not defined."),
        INTTRA_FALLBACK_RESOURCE_COMMUNICATION_FAILURE(3603,
                "Cannot communicate with INTTRA schedule data resource."),
        DATE_CONVERSION_EXCEPTION(3604, "Date conversion exception."),
        //cut off service
        TERMINAL_CUT_OFF_RETRIEVAL_FAILURE(3651, "Failed to retrieve terminal cut off details."),
        //carrier data service exceptions
        NO_CARRIER_DATA_FOUND(3701, "No carrier data found."),
        //request configurator exceptions
        API_REQUEST_CONFIGURATOR_NOT_AVAILABLE(3751,
                "No api request configurator is available to configure external request"),
        //translator exceptions
        SCHEDULE_TRANSLATOR_NOT_AVAILABLE(3801,
                "No translator is available to interpret schedule data.");

        private final int errorCode;
        private final String errorMessage;
        private static Map<String, String> mapError;

        private MER_OSSVC_EX(int code, String message) {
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
            if (mapError == null) {
                initializeMap();
            }
            if (mapError.containsKey(code)) {
                return mapError.get(code);
            }
            return null;
        }

        private static void initializeMap() {
            mapError = new HashMap<>();
            for (MER_OSSVC_EX s : MER_OSSVC_EX.values()) {
                mapError.put(Integer.toString(s.errorCode), s.errorMessage);
            }
        }
    }

    public MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX merSvcEx) {
        super();
        if (null == merSvcEx) {
            merSvcEx = MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION;
        }
        this.errorCode = merSvcEx.getErrorCode();
        this.errorMessage = merSvcEx.getErrorMessage();
    }

    public MercuryOSServiceException(UUID interruptionId,
            MercuryOSServiceException.MER_OSSVC_EX merSvcEx) {
        super(interruptionId);
        if (null == merSvcEx) {
            merSvcEx = MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION;
        }
        this.errorCode = merSvcEx.getErrorCode();
        this.errorMessage = merSvcEx.getErrorMessage();
    }
}
