package com.inttra.mercury.compliance.resources;

import com.inttra.mercury.ServicePath;
import com.inttra.mercury.compliance.model.ComplianceListScreenRequest;
import com.inttra.mercury.compliance.model.ComplianceListScreenResponse;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;
import javax.validation.constraints.NotNull;

@Slf4j
@NoArgsConstructor
@SOAPBinding
@ServicePath("/compliance")
@WebService(name = "complianceservicePortType", serviceName = "complianceservice", targetNamespace = "http://xml.inttra.com/compliance/services/01" )
public class ComplianceResource {

    @WebMethod
    public ComplianceListScreenResponse doCompliance(@NotNull @WebParam( name = "ComplianceListScreenRequest") ComplianceListScreenRequest complianceListScreenRequest) {
        return new ComplianceListScreenResponse();
    }
}
