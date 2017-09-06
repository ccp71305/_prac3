package com.inttra.mercury.oceanschedules.restclient;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.exception.MercurySecurityException;
import com.inttra.mercury.oceanschedules.util.HttpResponseRange;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import lombok.extern.slf4j.Slf4j;

/**
 * Handles error response encountered by the jersey rest client
 *
 */
@Slf4j
public class RestClientErrorResolver {

    public void checkErrorResponse(Response response) {
        if (null != response) {
            int status = response.getStatus();
            if (HttpResponseRange.SERVER_ERROR_RANGE_BOTTOM.getValue() <= status &&
                    HttpResponseRange.SERVER_ERROR_RANGE_TOP.getValue() >= status) {
                response.close();
                handleServerError(status);
            } else if (HttpResponseRange.CLIENT_ERROR_RANGE_BOTTOM.getValue() <= status &&
                    HttpResponseRange.CLIENT_ERROR_RANGE_TOP.getValue() >= status) {
                response.close();
                handleClientError(status);
            }
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR);
        }
    }

    private void handleServerError(int httpStatusCode) {
        log.error("Encountered http server error response code -> " + httpStatusCode);
        if (Status.INTERNAL_SERVER_ERROR.getStatusCode() == httpStatusCode) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_ISE);
        } else if (Status.NOT_IMPLEMENTED.getStatusCode() == httpStatusCode) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_NOT_IMPLEMENTED);
        } else if (Status.BAD_GATEWAY.getStatusCode() == httpStatusCode) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_BAD_GATEWAY);
        } else if (Status.SERVICE_UNAVAILABLE.getStatusCode() == httpStatusCode) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_SERVICE_UNAVAILABLE);
        } else if (Status.GATEWAY_TIMEOUT.getStatusCode() == httpStatusCode) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_GATEWAY_TIMEOUT);
        } else if (Status.PROXY_AUTHENTICATION_REQUIRED.getStatusCode() == httpStatusCode) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_NETWORK_AUTHENTICATION_REQUIRED);
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR);
        }
    }

    private void handleClientError(int httpStatusCode) {
        log.error("Encountered http client error response code -> " + httpStatusCode);
        if (Status.BAD_REQUEST.getStatusCode() == httpStatusCode) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_BAD_REQUEST);
        } else if (Status.UNAUTHORIZED.getStatusCode() == httpStatusCode) {
            throw new MercurySecurityException(
                    MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED);
        } else if (Status.FORBIDDEN.getStatusCode() == httpStatusCode) {
            throw new MercurySecurityException(
                    MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_FORBIDDEN);
        } else if (Status.NOT_FOUND.getStatusCode() == httpStatusCode) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_NOT_FOUND);
        } else if (Status.UNSUPPORTED_MEDIA_TYPE.getStatusCode() == httpStatusCode) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNSUPPORTED_MEDIA_TYPE);
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR);
        }
    }
}
