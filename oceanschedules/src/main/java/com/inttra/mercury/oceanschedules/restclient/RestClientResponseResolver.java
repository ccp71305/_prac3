package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import javax.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;

/**
 * Handles success responses encountered by the jersey rest client
 *
 */
@Slf4j
public class RestClientResponseResolver {

    //valid response, OK
    public static <T> List<T> resolveGetResponse(ObjectMapper objectMapper, Response response, Class<T> responseClass) {
        if (responseClass != null) {
            if (response != null) {
                int status = response.getStatus();
                if (Response.Status.OK.getStatusCode() == status) {
                    return mapResponseEntity(objectMapper, response, responseClass);
                } else {
                    response.close();
                }
            }
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE);
        } else {
            return null;
        }
    }

    //valid responses, CREATED and NO_CONTENT, but mapping not required if NO_CONTENT
    public static <T> List<T> resolvePostResponse(ObjectMapper objectMapper, Response response, Class<T> responseClass) {
        if (responseClass != null) {
            if (response != null) {
                int status = response.getStatus();
                //TODO remove non-restful OK status after migrating elastic-search calls to amazon api
                if (Response.Status.CREATED.getStatusCode() == status || Response.Status.OK.getStatusCode() == status) {
                    return mapResponseEntity(objectMapper, response, responseClass);
                } else if (Response.Status.NO_CONTENT.getStatusCode() == status) {
                    response.close();
                    return null;
                } else {
                    response.close();
                }
            }
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE);
        } else {
            return null;
        }
    }

    //valid responses, OK and NO_CONTENT, but mapping not required if NO_CONTENT
    public static <T> List<T> resolvePutResponse(ObjectMapper objectMapper, Response response, Class<T> responseClass) {
        if (responseClass != null) {
            if (response != null) {
                int status = response.getStatus();
                if (Response.Status.OK.getStatusCode() == status) {
                    return mapResponseEntity(objectMapper, response, responseClass);
                } else if (Response.Status.NO_CONTENT.getStatusCode() == status) {
                    response.close();
                    return null;
                } else {
                    response.close();
                }
            }
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE);
        } else {
            return null;
        }
    }

    //valid responses, OK, ACCEPTED, and NO_CONTENT, but mapping not required if NO_CONTENT
    public static <T> List<T> resolveDeleteResponse(ObjectMapper objectMapper, Response response, Class<T> responseClass) {
        if (responseClass != null) {
            if (response != null) {
                int status = response.getStatus();
                if (Response.Status.OK.getStatusCode() == status
                        || Response.Status.ACCEPTED.getStatusCode() == status) {
                    return mapResponseEntity(objectMapper, response, responseClass);
                } else {
                    response.close();
                }
            }
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE);
        } else {
            return null;
        }
    }

    private static <T> List<T> mapResponseEntity(ObjectMapper objectMapper, Response response, Class<T> responseClass) {
        if (response == null || responseClass == null) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR);
        }
        JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, responseClass);
        if (responseClass.equals(Response.class)) {
            return (List<T>) Arrays.asList(response);
        } else if (responseClass.equals(Header.class)) {
            return objectMapper.convertValue(response.getHeaders(), type);
        } else {
            String responseString = response.readEntity(String.class);
            log.debug("api response string -> " + responseString);
            try {
                return objectMapper.readValue(responseString, type);
            } catch (IOException ex) {
                log.error("mapResponseEntity() -> ", ex);
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR);
            }
        }
    }

    public static <T> T mapSingleEntityString(ObjectMapper objectMapper, String responseEntity, Class<T> responseClass) {
        if (responseEntity == null || responseClass == null) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR);
        }
        log.debug("api response entity -> " + responseEntity);
        try {
            return objectMapper.readValue(responseEntity, responseClass);
        } catch (IOException ex) {
            log.error("mapResponseEntity() -> ", ex);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR);
        }
    }
}
