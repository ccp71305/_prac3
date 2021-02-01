package com.inttra.mercury.registration.networkservices.company;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceRequest;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CompanyComplianceService {

    private final ServiceClient client;
    private final String SERVICE_NAME = "np-compliance-screening";
    private ServiceDefinition serviceDefinition;

    @Inject
    public CompanyComplianceService(@Named(SERVICE_NAME) ServiceDefinition serviceDefinition, ServiceClient serviceClient) {
        this.client = serviceClient;
        this.serviceDefinition = serviceDefinition;
    }

    public NPComplianceResponse doCompanyCompliance(NPComplianceRequest npComplianceRequest) {
        return client.post(serviceDefinition.getUri(), npComplianceRequest, NPComplianceResponse.class);
    }
}
