package com.inttra.mercury.registration.resources;

import com.google.inject.Inject;
import com.inttra.mercury.ServicePath;
import com.inttra.mercury.registration.model.ApproveAccount;
import com.inttra.mercury.registration.model.ApproveAccountResponse;
import com.inttra.mercury.registration.service.CompanyRegistrationService;
import lombok.NoArgsConstructor;

import javax.jws.WebMethod;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;

@WebService(name = "CompanyRegistrationServicePortType", serviceName = "CompanyRegistrationServiceResource", targetNamespace = "http://api.inttra.com/companyregistration")
@SOAPBinding
@NoArgsConstructor
@ServicePath(value = "/registration")
public class CompanyRegistrationServiceResource {

    private CompanyRegistrationService companyRegistrationService;

    @Inject
    public CompanyRegistrationServiceResource(CompanyRegistrationService companyRegistrationService){
        this.companyRegistrationService = companyRegistrationService;
    }

    @WebMethod
    public ApproveAccountResponse approveAmount(ApproveAccount approveAccount) {
        return companyRegistrationService.approveAmount(approveAccount);
    }

    @WebMethod
    public String getServiceStatus() {
        return companyRegistrationService.getServiceStatus();
    }
}
