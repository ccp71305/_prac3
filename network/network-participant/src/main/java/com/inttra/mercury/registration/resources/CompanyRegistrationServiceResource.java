package com.inttra.mercury.registration.resources;

import com.google.inject.Inject;
import com.inttra.mercury.ServicePath;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.model.ApproveAccountResponse;
import com.inttra.mercury.registration.model.RegistrationRequestType;
import com.inttra.mercury.registration.service.CompanyRegistrationService;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import javax.annotation.security.RolesAllowed;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;
import javax.validation.constraints.NotNull;
import javax.xml.ws.WebServiceContext;


@WebService(name = "CompanyRegistrationServicePortType", serviceName = "CompanyRegistrationServiceResource", targetNamespace = "http://xml.inttra.com/registration/services/01")
@SOAPBinding
@NoArgsConstructor
@ServicePath(value = "/registration")
@Slf4j
public class CompanyRegistrationServiceResource {

    @Resource
    WebServiceContext serviceContext;

    private CompanyRegistrationService companyRegistrationService;

    @Inject
    public CompanyRegistrationServiceResource(CompanyRegistrationService companyRegistrationService){
        this.companyRegistrationService = companyRegistrationService;
    }

    @WebMethod(operationName = "approveAccount", action = "approveAccount")
    @RolesAllowed("NETWORK_ADMIN")
    public ApproveAccountResponse approveAccount(@NotNull @WebParam(name = "RegistrationRequest") RegistrationRequestType registrationRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) serviceContext.getUserPrincipal();
        return companyRegistrationService.approveAccount(loggedInUser, registrationRequest);
    }

    @WebMethod(operationName = "getServiceStatus")
    public String getServiceStatus() {
        return companyRegistrationService.getServiceStatus();
    }
}
