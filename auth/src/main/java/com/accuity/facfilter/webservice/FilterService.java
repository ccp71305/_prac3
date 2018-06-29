/**
 * FilterService.java
 * <p>
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package com.accuity.facfilter.webservice;

public interface FilterService extends javax.xml.rpc.Service {
    String getFilterServiceHttpSoap11EndpointAddress();

    com.accuity.facfilter.webservice.FilterServicePortType getFilterServiceHttpSoap11Endpoint() throws javax.xml.rpc.ServiceException;

    com.accuity.facfilter.webservice.FilterServicePortType getFilterServiceHttpSoap11Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException;
}
