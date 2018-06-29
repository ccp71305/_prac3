/**
 * FilterServiceLocator.java
 * <p>
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package com.accuity.facfilter.webservice;

public class FilterServiceLocator extends org.apache.axis.client.Service implements FilterService {

    // Use to get a proxy class for FilterServiceHttpSoap11Endpoint
    private String FilterServiceHttpSoap11Endpoint_address = "http://uat.compliance-link.com:8080/ComplianceLinkWS/services/FilterService.FilterServiceHttpSoap11Endpoint/";
    // The WSDD service name defaults to the port name.
    private String FilterServiceHttpSoap11EndpointWSDDServiceName = "FilterServiceHttpSoap11Endpoint";
    private java.util.HashSet ports = null;

    public FilterServiceLocator() {
    }

    public FilterServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public FilterServiceLocator(String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    public String getFilterServiceHttpSoap11EndpointAddress() {
        return FilterServiceHttpSoap11Endpoint_address;
    }

    public String getFilterServiceHttpSoap11EndpointWSDDServiceName() {
        return FilterServiceHttpSoap11EndpointWSDDServiceName;
    }

    public void setFilterServiceHttpSoap11EndpointWSDDServiceName(String name) {
        FilterServiceHttpSoap11EndpointWSDDServiceName = name;
    }

    public com.accuity.facfilter.webservice.FilterServicePortType getFilterServiceHttpSoap11Endpoint() throws javax.xml.rpc.ServiceException {
        java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(FilterServiceHttpSoap11Endpoint_address);
        } catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getFilterServiceHttpSoap11Endpoint(endpoint);
    }

    public com.accuity.facfilter.webservice.FilterServicePortType getFilterServiceHttpSoap11Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            com.accuity.facfilter.webservice.FilterServiceSoap11BindingStub _stub = new com.accuity.facfilter.webservice.FilterServiceSoap11BindingStub(portAddress, this);
            _stub.setPortName(getFilterServiceHttpSoap11EndpointWSDDServiceName());
            return _stub;
        } catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setFilterServiceHttpSoap11EndpointEndpointAddress(String address) {
        FilterServiceHttpSoap11Endpoint_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (com.accuity.facfilter.webservice.FilterServicePortType.class.isAssignableFrom(serviceEndpointInterface)) {
                com.accuity.facfilter.webservice.FilterServiceSoap11BindingStub _stub = new com.accuity.facfilter.webservice.FilterServiceSoap11BindingStub(new java.net.URL(FilterServiceHttpSoap11Endpoint_address), this);
                _stub.setPortName(getFilterServiceHttpSoap11EndpointWSDDServiceName());
                return _stub;
            }
        } catch (Throwable t) {
            throw new javax.xml.rpc.ServiceException(t);
        }
        throw new javax.xml.rpc.ServiceException("There is no stub implementation for the interface:  " + (serviceEndpointInterface == null ? "null" : serviceEndpointInterface.getName()));
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(javax.xml.namespace.QName portName, Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        if (portName == null) {
            return getPort(serviceEndpointInterface);
        }
        String inputPortName = portName.getLocalPart();
        if ("FilterServiceHttpSoap11Endpoint".equals(inputPortName)) {
            return getFilterServiceHttpSoap11Endpoint();
        } else {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://webservice.facfilter.accuity.com", "FilterService");
    }

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://webservice.facfilter.accuity.com", "FilterServiceHttpSoap11Endpoint"));
        }
        return ports.iterator();
    }

    /**
     * Set the endpoint address for the specified port name.
     */
    public void setEndpointAddress(String portName, String address) throws javax.xml.rpc.ServiceException {

        if ("FilterServiceHttpSoap11Endpoint".equals(portName)) {
            setFilterServiceHttpSoap11EndpointEndpointAddress(address);
        } else { // Unknown Port Name
            throw new javax.xml.rpc.ServiceException(" Cannot set Endpoint Address for Unknown Port" + portName);
        }
    }

    /**
     * Set the endpoint address for the specified port name.
     */
    public void setEndpointAddress(javax.xml.namespace.QName portName, String address) throws javax.xml.rpc.ServiceException {
        setEndpointAddress(portName.getLocalPart(), address);
    }

}
