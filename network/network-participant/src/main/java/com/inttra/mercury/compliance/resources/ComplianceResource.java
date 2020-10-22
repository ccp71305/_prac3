package com.inttra.mercury.compliance.resources;

import com.google.inject.Inject;
import com.inttra.mercury.ServicePath;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.compliance.model.ComplianceListScreenRequest;
import com.inttra.mercury.compliance.model.ComplianceListScreenResponse;
import com.inttra.mercury.compliance.services.ComplianceService;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;
import javax.validation.constraints.NotNull;
import javax.xml.ws.WebServiceContext;

import static com.inttra.mercury.compliance.model.Constants.XML_NAMESPACE_COMPLIANCE;

@Slf4j
@NoArgsConstructor
@SOAPBinding
@ServicePath("/compliance")
@WebService(name = "complianceservice", portName = "complianceservicePort", serviceName = "complianceservice", targetNamespace = "http://xml.inttra.com/compliance/services/01" )
public class ComplianceResource {

    @Resource
    WebServiceContext serviceContext;

    private ComplianceService complianceService;

    @Inject
    public ComplianceResource(ComplianceService complianceService) {
        this.complianceService = complianceService;
    }

    @WebMethod(action = "urn:doCompliance")
    @WebResult(name = "ComplianceListScreenResponse", targetNamespace = XML_NAMESPACE_COMPLIANCE )
    public ComplianceListScreenResponse doCompliance(
            @NotNull @WebParam( name = "ComplianceListScreenRequest", targetNamespace = XML_NAMESPACE_COMPLIANCE) ComplianceListScreenRequest complianceListScreenRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) serviceContext.getUserPrincipal();
        return complianceService.doCompliance(complianceListScreenRequest);
    }

    @WebMethod(action = "urn:getServiceStatus")
    public String getServiceStatus() {
        return "OK";
    }
}
