/**
 * FilterServicePortType.java
 * <p>
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package com.accuity.facfilter.webservice;

public interface FilterServicePortType extends java.rmi.Remote {
    String getListVersions(String requestXML) throws java.rmi.RemoteException;

    String filterDoc(String requestXML) throws java.rmi.RemoteException;
}
