package com.inttra.mercury.oceanschedules.controller;

import java.io.IOException;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;


/**
 * rest client request filter for appending elastic-search authorization
 *
 */
public class MercuryAuthorizationFilter implements ClientRequestFilter {

    @Override
    public void filter(ClientRequestContext crc) throws IOException {
        
    }

}
