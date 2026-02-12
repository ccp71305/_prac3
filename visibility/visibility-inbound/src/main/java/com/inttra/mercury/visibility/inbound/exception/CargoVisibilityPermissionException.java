package com.inttra.mercury.visibility.inbound.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.Getter;

/**
 * Exception thrown when a company does not have the required cargo visibility permissions
 */
@Getter
public class CargoVisibilityPermissionException extends WebApplicationException {

    private final Integer companyId;

    public CargoVisibilityPermissionException(Integer companyId) {
        super(buildResponse(companyId));
        this.companyId = companyId;
    }

    private static Response buildResponse(Integer companyId) {
        return Response.status(Response.Status.FORBIDDEN)
                .entity(new ErrorResponse("ERROR",
                        "Company does not have cargo visibility permissions"))
                .build();
    }

    private record ErrorResponse(String status, String message) {
    }
}

