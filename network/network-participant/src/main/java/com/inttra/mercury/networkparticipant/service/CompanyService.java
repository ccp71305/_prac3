package com.inttra.mercury.networkparticipant.service;

import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.UUID;

@Slf4j
public class CompanyService {

    @Inject
    public CompanyService() {

    }

    public void createCompanyInLegacy(CompanyCreationRequest companyCreationRequest) {
        log.info(String.format("Company creation (in legacy) started. CompanyName: %s, CompanyId: %s", companyCreationRequest.getCompanyName(), companyCreationRequest.getInttraCompanyId()));
        String companyPassword  = UUID.randomUUID().toString(); // Dummy password.
    }


}
