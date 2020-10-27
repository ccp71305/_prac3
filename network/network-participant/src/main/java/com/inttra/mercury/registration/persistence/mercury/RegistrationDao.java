package com.inttra.mercury.registration.persistence.mercury;

import com.google.inject.Inject;
import com.inttra.mercury.registration.model.RegistrationInfo;
import com.inttra.mercury.registration.persistence.mercury.mapper.aurora.RegistrationMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RegistrationDao {

    private RegistrationMapper registrationMapper;

    @Inject
    public RegistrationDao(RegistrationMapper registrationMapper) {
        this.registrationMapper = registrationMapper;
    }

    public Long getInttraCompanyId(String registrationId){
        return registrationMapper.getInttraCompanyId(registrationId);
    }

    public void insertRegistrationDetails(RegistrationInfo registrationInfo){
        registrationMapper.insertRegistrationDetails(registrationInfo);
    }

    public void updateOfacStatus(String registrationId, Long inttraCompanyid, String ofacStatus){
        registrationMapper.updateOfacStatus(registrationId, inttraCompanyid, ofacStatus);
    }

    public void updateCompanyCreationStatus(String registrationId, Long inttraCompanyId, String status) {
        registrationMapper.updateCompanyCreationStatus(registrationId, inttraCompanyId, status);
    }

    public void disableCompanyRegistration(String registrationId, Long inttraCompanyId) {
        registrationMapper.disableCompanyRegistration(registrationId, inttraCompanyId);
    }

    public boolean registrationIdExists(String registrationId) {
        return registrationMapper.getRegistrationIdCount(registrationId) > 0;
    }

}
