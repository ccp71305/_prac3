package com.inttra.mercury.registration.services;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.Utils.Constants;
import com.inttra.mercury.registration.model.Audit;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.concurrent.ExecutorService;

@Slf4j
public class RegistrationService {

    private RegistrationDao registrationDao;
    private final ExecutorService executorService;

    @Inject
    public RegistrationService(RegistrationDao registrationDao,
                               @Named("processor") ExecutorService executorService) {
        this.registrationDao = registrationDao;
        this.executorService = executorService;
    }

    public RegistrationDetail register(InttraPrincipal principal, RegistrationDetail registrationDetail) {
        log.info("Registration Started for company: " + registrationDetail.getCompanyName());
        // Supplement registration message
        registrationDetail.setStatus(RegistrationStatus.SUBMITTED);
        registrationDetail.setAudit(new Audit(principal));
        registrationDetail.setExpiresOn(calcExpiresOn(registrationDetail.getAudit().getCreatedDateUtc()));
        registrationDetail.addToMessageLog(Constants.LOG_MESSAGE_SUBMITTED, registrationDetail.getAudit());
        registrationDetail.setSubmittedOn(OffsetDateTime.now(Clock.systemUTC()));

        RegistrationDetail savedRegistration = null;
        try {
            // Initial save to DynamoDB
            savedRegistration = registrationDao.save(registrationDetail);
            process(savedRegistration);
        }
        catch (Exception ex) {
            log.error("Error during registration for company:  " + registrationDetail.getCompanyName(), ex);
            throw ex;
        }

        return savedRegistration;
    }

    private void process(RegistrationDetail persistedRegistration) {
        executorService.submit(() -> {
            try {
                log.info("Processor executor: {}", executorService);
                processRegistration(persistedRegistration);
            } catch (Exception ex) {
                log.error("Error wile executing processor executor: ", ex);
            }
        });
    }

    private void processRegistration(RegistrationDetail persistedRegistration) {

        // 1. create inttra companyId:
        // 2. OFAC check

        // TODO: to be implemented

    }


    /**
     * Compute a 400 day expiry date from the given instant.
     */
    private final Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt == null ? OffsetDateTime.now().plusDays(400) : odt.plusDays(400);
        Date expiresOnDate = Date.from(expiresOn.toInstant());
        // drop millisec precision
        expiresOnDate.setTime((expiresOnDate.getTime() / 1000) * 1000);
        return expiresOnDate;
    }
}
