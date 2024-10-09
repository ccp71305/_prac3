package com.inttra.mercury.registration.networkservices.domainwhitelist;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.model.ExceptionResponse;
import com.inttra.mercury.registration.networkservices.company.model.CompanyDomainWhitelist;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DomainWhitelistService {

    private final ServiceClient client;
    private ServiceDefinition serviceDefinition;


    @Inject
    public DomainWhitelistService(@Named("domain-whitelist") ServiceDefinition serviceDefinition, ServiceClient serviceClient) {
        this.client = serviceClient;
        this.serviceDefinition = serviceDefinition;
    }


    public CompanyDomainWhitelist addCompanyDomainWhitelist(String inttraCompanyId, String businessEmail) {
        String domain = businessEmail.substring(businessEmail.indexOf("@") + 1).trim().toLowerCase();
        CompanyDomainWhitelist companyDomainWhitelist = new CompanyDomainWhitelist();
        companyDomainWhitelist.setInttraCompanyId(Integer.parseInt(inttraCompanyId));
        companyDomainWhitelist.setDomain(domain);
        Response response = client.post(serviceDefinition.getUri(), companyDomainWhitelist, Response.class);
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            CompanyDomainWhitelist updatedCompanyDomain = response.readEntity(CompanyDomainWhitelist.class);
            return updatedCompanyDomain;
        } else {
            ExceptionResponse errorResponse = response.readEntity(ExceptionResponse.class);
            log.error("Error in addCompanyDomainWhitelist. Response status {} Response message {} ",response.getStatus(),errorResponse.getErrorMessages());
            throw new RuntimeException(String.join(",", errorResponse.getErrorMessages()));

        }
    }


}
