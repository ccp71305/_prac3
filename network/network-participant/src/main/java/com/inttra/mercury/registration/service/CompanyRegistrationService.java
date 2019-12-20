package com.inttra.mercury.registration.service;


import com.google.inject.Inject;
import com.inttra.mercury.registration.model.ApproveAccount;
import com.inttra.mercury.registration.model.ApproveAccountResponse;
import lombok.extern.slf4j.Slf4j;


@Slf4j
public class CompanyRegistrationService {

    @Inject
    public CompanyRegistrationService() {

    }

    public ApproveAccountResponse approveAmount(ApproveAccount approveAccount) {
        return new ApproveAccountResponse();
    }

    public String getServiceStatus() {
        return "OK";
    }

}
