package com.accuity.facfilter.webservice;

public class FilterServicePortTypeProxy implements FilterServicePortType {
    private String _endpoint = null;
    private FilterServicePortType filterServicePortType = null;

    public FilterServicePortTypeProxy() {
        _initFilterServicePortTypeProxy();
    }

    public FilterServicePortTypeProxy(String endpoint) {
        _endpoint = endpoint;
        _initFilterServicePortTypeProxy();
    }

    private void _initFilterServicePortTypeProxy() {
        try {
            filterServicePortType = (new FilterServiceLocator()).getFilterServiceHttpSoap11Endpoint();
            if (filterServicePortType != null) {
                if (_endpoint != null)
                    ((javax.xml.rpc.Stub) filterServicePortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
                else
                    _endpoint = (String) ((javax.xml.rpc.Stub) filterServicePortType)._getProperty("javax.xml.rpc.service.endpoint.address");
            }

        } catch (javax.xml.rpc.ServiceException serviceException) {
        }
    }

    public String getEndpoint() {
        return _endpoint;
    }

    public void setEndpoint(String endpoint) {
        _endpoint = endpoint;
        if (filterServicePortType != null)
            ((javax.xml.rpc.Stub) filterServicePortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);

    }

    public FilterServicePortType getFilterServicePortType() {
        if (filterServicePortType == null)
            _initFilterServicePortTypeProxy();
        return filterServicePortType;
    }

    public String getListVersions(String requestXML) throws java.rmi.RemoteException {
        if (filterServicePortType == null)
            _initFilterServicePortTypeProxy();
        return filterServicePortType.getListVersions(requestXML);
    }

    public String filterDoc(String requestXML) throws java.rmi.RemoteException {
        if (filterServicePortType == null)
            _initFilterServicePortTypeProxy();
        return filterServicePortType.filterDoc(requestXML);
    }
}