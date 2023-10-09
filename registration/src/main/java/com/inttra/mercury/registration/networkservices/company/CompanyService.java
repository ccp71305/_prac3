package com.inttra.mercury.registration.networkservices.company;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.networkservices.company.model.CompanyCreationRequest;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.Response;

@Slf4j
public class CompanyService {

    private final ServiceClient client;
    private final String GENERATE_INTTRACOMPANY_ID_SERVICE_PATH = "/generateinttracompanyId";
    private final String CREATE_COMPANY_SERVICE_PATH = "/create";
    private final String COMPANY_SERVICE_NAME = "company";

    private ServiceDefinition serviceDefinition;

    @Inject
    public CompanyService(@Named(COMPANY_SERVICE_NAME) ServiceDefinition serviceDefinition, ServiceClient serviceClient) {
        this.serviceDefinition = serviceDefinition;
        this.client = serviceClient;
    }

    public Long generateInttraCompanyId() {
        return client.get(serviceDefinition.getUri() + GENERATE_INTTRACOMPANY_ID_SERVICE_PATH, null, Long.class).orElse(null);
    }

    public void createCompany(CompanyCreationRequest companyCreationRequest ) {
        Response response = client.post(serviceDefinition.getUri() + CREATE_COMPANY_SERVICE_PATH, companyCreationRequest, Response.class);
            if(response.getStatus() != Response.Status.NO_CONTENT.getStatusCode()) {
                String exceptionMessage = "Error while creating company with ";
                String[] DetailedError = response.readEntity(String.class).replace("{","")
                                                    .replace("}","")
                                                    .replace("\"","")
                                                    .replace("\\","")
                                                    .split(",");
                throw new RuntimeException(exceptionMessage+DetailedError[2]);
           }
        }
    }
