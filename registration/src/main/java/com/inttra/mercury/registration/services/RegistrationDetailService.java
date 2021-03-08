package com.inttra.mercury.registration.services;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.registration.exceptions.AssigneeMismatchException;
import com.inttra.mercury.registration.exceptions.VersionMismatchException;
import com.inttra.mercury.registration.model.ProjectionType;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Slf4j
public class RegistrationDetailService {

    private RegistrationDao registrationDao;

    @Inject
    public RegistrationDetailService(RegistrationDao registrationDao) {
        this.registrationDao = registrationDao;
    }

    public RegistrationDetail get(String registrationId) {
        RegistrationDetail registrationDetail = registrationDao.getRegistrationDetailByID(registrationId);
        if(registrationDetail == null) {
            throw new NotFoundException("No registration detail found for registrationId : " + registrationId);
        }
        return registrationDetail;
    }

    public RegistrationDetail update(RegistrationDetail registrationDetailToUpdate) {
        try {
            registrationDao.update(registrationDetailToUpdate);
            return registrationDao.getRegistrationDetailByID(registrationDetailToUpdate.getRegistrationId());
        }
        catch (ConditionalCheckFailedException ccfe) {
            String errorMessage = String.format("Version Number mismatch during registration update for registrationId: %s", registrationDetailToUpdate.getRegistrationId());
            log.error(errorMessage, ccfe);
            throw new VersionMismatchException(errorMessage);
        }
        catch (Exception ex) {
            log.error("Error during registration update: " + registrationDetailToUpdate.getRegistrationId(), ex);
            throw ex;
        }
    }

    public RegistrationDetail validateAndGet(String registrationId, Integer versionNumber){
        if(versionNumber == null) {
            throw new IllegalArgumentException("Version number cannot be null");
        }

        return validateAndGetRegistration(registrationId, versionNumber, null);
    }


    public RegistrationDetail validateAndGet(String registrationId, Integer versionNumber, String assigneeId){
        if(versionNumber == null) {
            throw new IllegalArgumentException("Version number cannot be null");
        }

        if(Strings.isNullOrEmpty(assigneeId)) {
            throw new IllegalArgumentException("Assignee Id cannot be null");
        }

        return validateAndGetRegistration(registrationId, versionNumber, assigneeId);
    }

    private RegistrationDetail validateAndGetRegistration(String registrationId, Integer versionNumber, String assigneeId) {
        RegistrationDetail registrationDetail = get(registrationId);

        if(versionNumber != null && registrationDetail.getVersion() != versionNumber) {
            throw new VersionMismatchException("Version number provided did not database version. please refresh and try again");
        }

        if(!Strings.isNullOrEmpty(assigneeId) && !assigneeId.equalsIgnoreCase(registrationDetail.getAssignedToUserId())) {
            throw new AssigneeMismatchException("You are not authorized to perform this action");
        }

        return registrationDetail;
    }

    public List<RegistrationDetail> getIndexed(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        if(registrationStatus == null) {
            throw new IllegalArgumentException("Registration Status cannot be null.");
        }

        if(numberOfDaysOld <=0) {
            throw new IllegalArgumentException("Date Range cannot be 0 or below.");
        }
        return registrationDao.getIndexedRegistrationDetails(registrationStatus, numberOfDaysOld);
    }

    private void supplementForUpdate(RegistrationDetail registrationDetailToUpdate,
                                    RegistrationDetail registrationDetailFromDB,
                                    InttraPrincipal actor) {
        // registrationId
        registrationDetailToUpdate.setRegistrationId(registrationDetailFromDB.getRegistrationId());

        // Update Audit log
        registrationDetailToUpdate.setAudit(registrationDetailFromDB.getAudit());
        registrationDetailToUpdate.getAudit().updateLastModified(actor);

        // update activity message
        registrationDetailToUpdate.setActivityMessageLogs(registrationDetailFromDB.getActivityMessageLogs());
        if(!Strings.isNullOrEmpty(registrationDetailToUpdate.getLogMessage())) {
            registrationDetailToUpdate.addToMessageLog(registrationDetailToUpdate.getLogMessage(), registrationDetailToUpdate.getAudit());
        }
    }


    private void supplementForOverride(RegistrationDetail registrationDetailToUpdate,
                                     RegistrationDetail registrationDetailFromDB,
                                     InttraPrincipal actor) {
        // registrationId
        registrationDetailToUpdate.setRegistrationId(registrationDetailFromDB.getRegistrationId());

        // Update Audit log
        registrationDetailToUpdate.setAudit(registrationDetailFromDB.getAudit());
        registrationDetailToUpdate.getAudit().updateLastModified(actor);

        // update activity message
        registrationDetailToUpdate.setActivityMessageLogs(registrationDetailFromDB.getActivityMessageLogs());
        if(!Strings.isNullOrEmpty(registrationDetailToUpdate.getLogMessage())) {
            registrationDetailToUpdate.addToMessageLog(registrationDetailToUpdate.getLogMessage(), registrationDetailToUpdate.getAudit());
        }

        registrationDetailToUpdate.setTermsOfServiceChecked(registrationDetailFromDB.isTermsOfServiceChecked());
        registrationDetailToUpdate.setCommunicationConsentChecked(registrationDetailFromDB.isCommunicationConsentChecked());
        registrationDetailToUpdate.setInttraCompanyId(registrationDetailFromDB.getInttraCompanyId());
        registrationDetailToUpdate.setRegistrationStatus(registrationDetailFromDB.getRegistrationStatus());
        registrationDetailToUpdate.setSubmittedOn(registrationDetailFromDB.getSubmittedOn());
        registrationDetailToUpdate.setAssignedToUser(registrationDetailFromDB.getAssignedToUser());
        registrationDetailToUpdate.setAssignedToUserId(registrationDetailFromDB.getAssignedToUserId());
        registrationDetailToUpdate.setExpiresOn(registrationDetailFromDB.getExpiresOn());
        registrationDetailToUpdate.setApprovedOn(registrationDetailFromDB.getApprovedOn());
    }

    public RegistrationDetail save(RegistrationDetail registrationDetail) {
        return registrationDao.save(registrationDetail);
    }

    public RegistrationDetail supplementAndUpdate(RegistrationDetail registrationDetailToUpdate, RegistrationDetail registrationDetailFromDB, InttraPrincipal actor) {
        supplementForUpdate(registrationDetailToUpdate, registrationDetailFromDB, actor);
        return update(registrationDetailToUpdate);
    }

    public RegistrationDetail supplementAndUpdate(RegistrationDetail registrationDetailToUpdate, InttraPrincipal loggedInUser) {
        RegistrationDetail registrationDetailFromDB = validateAndGet(registrationDetailToUpdate.getRegistrationId(), registrationDetailToUpdate.getVersion(), loggedInUser.getId());
        return supplementAndUpdate(registrationDetailToUpdate, registrationDetailFromDB, loggedInUser);
    }

    public RegistrationDetail validateAndUpdate(RegistrationDetail registrationDetailToUpdate, InttraPrincipal loggedInUser) {
        if(Strings.isNullOrEmpty(registrationDetailToUpdate.getLogMessage())) {
            throw new IllegalArgumentException("Log message cannot be empty");
        }
        RegistrationDetail registrationDetailFromDB = validateAndGet(registrationDetailToUpdate.getRegistrationId(), registrationDetailToUpdate.getVersion(), loggedInUser.getId());
        supplementForUpdate(registrationDetailToUpdate, registrationDetailFromDB, loggedInUser);
        return update(registrationDetailToUpdate);
    }

    public RegistrationDetail validateAndOverride(RegistrationDetail registrationDetailToUpdate, InttraPrincipal loggedInUser) {
        if(Strings.isNullOrEmpty(registrationDetailToUpdate.getLogMessage())) {
            throw new IllegalArgumentException("Log message cannot be empty");
        }
        RegistrationDetail registrationDetailFromDB = validateAndGet(registrationDetailToUpdate.getRegistrationId(), registrationDetailToUpdate.getVersion(), loggedInUser.getId());
        supplementForOverride(registrationDetailToUpdate, registrationDetailFromDB, loggedInUser);
        return save(registrationDetailToUpdate);
    }

    public List<RegistrationDetail> export() {
        return registrationDao.export();
    }

    public List<RegistrationDetail> findAll(List<RegistrationDetail> keys) {
        return registrationDao.findAll(keys);
    }

    public void delete(String registrationId) {
        try {
            registrationDao.deleteById(RegistrationDetail.builder().registrationId(registrationId).build());
        } catch (DBRecordNotFoundException e) {
            throw new NotFoundException("No registration found with id:" + registrationId);
        }
    }


    private List<RegistrationDetail> filterDashboardProjections(List<RegistrationDetail> registrationDetailList) {
        if(registrationDetailList != null && !registrationDetailList.isEmpty()) {
            return registrationDetailList.forEach(registrationDetail -> {

            });
        }
    }


}
