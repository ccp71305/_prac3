package com.inttra.mercury.registration.resources;

import com.google.inject.Inject;
import com.inttra.mercury.ServicePath;
import com.inttra.mercury.registration.model.ApproveAccountResponse;
import com.inttra.mercury.registration.model.RegistrationRequestType;
import com.inttra.mercury.registration.service.CompanyRegistrationService;
import lombok.NoArgsConstructor;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;
import javax.validation.constraints.NotNull;

@WebService(name = "CompanyRegistrationServicePortType", serviceName = "CompanyRegistrationServiceResource", targetNamespace = "http://xml.inttra.com/registration/services/01")
@SOAPBinding
@NoArgsConstructor
@ServicePath(value = "/registration")
public class CompanyRegistrationServiceResource {

    private CompanyRegistrationService companyRegistrationService;

    @Inject
    public CompanyRegistrationServiceResource(CompanyRegistrationService companyRegistrationService){
        this.companyRegistrationService = companyRegistrationService;
    }

    @WebMethod(operationName = "approveAccount", action = "approveAccount")
    public ApproveAccountResponse approveAccount(@NotNull @WebParam(name = "RegistrationRequest") RegistrationRequestType registrationRequest) {
        return companyRegistrationService.approveAccount(registrationRequest);
    }

    @WebMethod(operationName = "getServiceStatus")
    public String getServiceStatus() {
        return companyRegistrationService.getServiceStatus();
    }
}
