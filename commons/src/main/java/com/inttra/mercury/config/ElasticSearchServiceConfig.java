package com.inttra.mercury.config;

public interface ElasticSearchServiceConfig {
    String getEndpointUrl();

    String getRegion();

    String getService();
    
    /**
     * Optional, a username to use when connecting to an Elasticsearch server that
     * supports username/password authentication.
     */
    String getUsername();
    
    /**
     * Optional, a password to use when connecting to an Elasticsearch server that
     * supports username/password authentication.
     */
    String getPassword();
    
    /**
     * Optional, socket connect timeout in milliseconds.
     */
    int getConnTimeoutMillis();

    /**
     * Optional, socket read timeout in milliseconds.
     */
    int getReadTimeoutMillis();
    
}
