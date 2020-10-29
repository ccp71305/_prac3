package com.inttra.mercury.registration.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.registration.model.RegistrationInfo;
import com.inttra.mercury.registration.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.registration.persistence.mercury.RegistrationDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.BadRequestException;

@Slf4j
public class RegistrationService {

    private InttraCompanyDao inttraCompanyDao;
    private RegistrationDao registrationDao;

    @Inject
    public RegistrationService(InttraCompanyDao inttraCompanyDao, RegistrationDao registrationDao) {
        this.inttraCompanyDao = inttraCompanyDao;
        this.registrationDao = registrationDao;
    }


    public RegistrationInfo persistRegistrationInfo(RegistrationInfo registrationInfo) {

        if(registrationInfo == null ||
                Strings.isNullOrEmpty(registrationInfo.getRegistrationId()) ||
                Strings.isNullOrEmpty(registrationInfo.getUserId()) ||
                Strings.isNullOrEmpty(registrationInfo.getRegistrationId().trim()) ||
                Strings.isNullOrEmpty(registrationInfo.getUserId().trim())) {
            throw new BadRequestException("Invalid input data");
        }

        if(registrationDao.registrationIdExists(registrationInfo.getRegistrationId())) {
            throw new BadRequestException("RegistrationId is already used..");

        }

        registrationInfo.setInttraCompanyid(inttraCompanyDao.getNextInttraCompanyId());
        log.debug("New InttraCompanyId created. " + registrationInfo.getInttraCompanyid());

        registrationDao.insertRegistrationDetails(registrationInfo);
        log.debug("Registration Info persisted");
        return registrationInfo;
    }


    public Long getInttraCompanyId(String registrationId) {
        return registrationDao.getInttraCompanyId(registrationId);
    }

    public void updateOfacStatus(String registrationId, Long inttraCompanyid, String ofacStatus) {
        registrationDao.updateOfacStatus(registrationId, inttraCompanyid, ofacStatus);
    }

    public void updateCompanyCreationStatus(String registrationId, Long inttraCompanyid, String status) {
        registrationDao.updateCompanyCreationStatus(registrationId, inttraCompanyid, status);
    }

    public void disableCompanyRegistration(String registrationId, Long inttraCompanyId) {
        registrationDao.disableCompanyRegistration(registrationId, inttraCompanyId);
    }



}
