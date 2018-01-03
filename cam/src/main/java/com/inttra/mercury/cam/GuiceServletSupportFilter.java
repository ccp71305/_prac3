package com.inttra.mercury.cam;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Context;
import java.io.IOException;

public class GuiceServletSupportFilter implements ContainerRequestFilter {

    public static final String PRINCIPAL_ATTRIBUTE = "current_principal";

    @Context
    private HttpServletRequest request;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        request.setAttribute(PRINCIPAL_ATTRIBUTE, requestContext.getSecurityContext().getUserPrincipal());
    }
}
