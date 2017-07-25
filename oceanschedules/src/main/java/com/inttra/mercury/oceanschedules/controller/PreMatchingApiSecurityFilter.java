package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.oceanschedules.security.ClientJsonWebTokenRTO;
import com.inttra.mercury.oceanschedules.security.UserJsonWebTokenRTO;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import com.inttra.mercury.oceanschedules.util.RequestContextProperty;
import java.io.IOException;
import javax.annotation.Priority;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.PreMatching;

/**
 * This filter will de-serialize authorization tokens
 * 
 */
@PreMatching
@Priority(10)
public class PreMatchingApiSecurityFilter implements ContainerRequestFilter {
    
    public PreMatchingApiSecurityFilter() { }
    
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        /*
        * TODO call token deserializer api to get user context
        */
        String xAppAuthorizationHeader = requestContext.getHeaderString(HttpHeaderEnum.X_APP_AUTHORIZATION.getAttribute());
        //if(null != xAppAuthorizationHeader && !xAppAuthorizationHeader.isEmpty()) {
            requestContext.setProperty(RequestContextProperty.CLIENT_JWT.getProperty(), new ClientJsonWebTokenRTO());
        //}
        String authorizationHeader = requestContext.getHeaderString(HttpHeaderEnum.AUTHORIZATION.getAttribute());
        //if(null != authorizationHeader && !authorizationHeader.isEmpty()) {
            requestContext.setProperty(RequestContextProperty.USER_JWT.getProperty(), new UserJsonWebTokenRTO());
        //} 
    }
    
}
