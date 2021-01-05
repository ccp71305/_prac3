package com.inttra.mercury.registration.services;

import com.google.inject.Inject;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RegistrationService {

    private RegistrationDao registrationDao;

    @Inject
    public RegistrationService(RegistrationDao registrationDao) {
        this.registrationDao = registrationDao;
    }
}
