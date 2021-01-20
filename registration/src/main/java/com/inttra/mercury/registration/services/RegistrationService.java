package com.inttra.mercury.registration.services;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.model.AssignUserRequest;
import com.inttra.mercury.registration.model.Audit;
import com.inttra.mercury.registration.model.Constants;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.model.RegistrationStatus;
import com.inttra.mercury.registration.model.VersionMismatchException;
import com.inttra.mercury.registration.persistence.RegistrationDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import javax.ws.rs.NotFoundException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

import static com.inttra.mercury.registration.model.Constants.DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN;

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
        registrationDetail.setRegistrationStatus(RegistrationStatus.SUBMITTED);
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

    public List<RegistrationDetail> getAllRegistrationRecords() {
        return Arrays.stream(RegistrationStatus.values())
                .map(status -> getRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN))
                .flatMap(List::stream)
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }

    public List<RegistrationDetail> getAllOpenedRegistrationRecords() {
        return Arrays.stream(RegistrationStatus.values())
                .filter(status -> !status.isTerminal())
                .map(status -> getRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN))
                .flatMap(List::stream)
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }

    public List<RegistrationDetail> getAllAssignedToUserRegistrationRecords(String userId) {
        return Arrays.stream(RegistrationStatus.values())
                .filter(status -> !status.isTerminal())
                .map(status -> getAssignedRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN, userId))
                .flatMap(List::stream)
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }

    public List<RegistrationDetail> getAllUnassignedRegistrationRecords() {
        return Arrays.stream(RegistrationStatus.values())
                .filter(status -> !status.isTerminal())
                .map(status -> getUnAssignedRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN))
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .filter(reg -> Strings.isNullOrEmpty(reg.getAssignedToUserId()))
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }


    public List<RegistrationDetail> getAllRegistrationStatusWithTerminalStatus() {
        return Arrays.stream(RegistrationStatus.values())
                .filter(status -> status.isTerminal())
                .map(status -> getRegistrationDetailsForStatus(status, DYNAMODB_MAX_NUMBER_OF_DAYS_OLDER_THAN))
                .flatMap(List::stream)
                .sorted(Comparator.comparing(RegistrationDetail::getSubmittedOn).reversed())
                .collect(Collectors.toList());
    }

    public RegistrationDetail getRegistrationDetailForId(String registrationId) {
        return registrationDao.getRegistrationDetailByID(registrationId);
    }

    public RegistrationDetail assignUser(InttraPrincipal actor, AssignUserRequest assignUserRequest) {
        try {
            RegistrationDetail registrationDetailFromDB = registrationDao.getRegistrationDetailByID(assignUserRequest.getRegistrationId());

            if(registrationDetailFromDB == null) {
                throw new NotFoundException("No registration detail found for registrationId : " + assignUserRequest.getRegistrationId());
            }
            RegistrationDetail registrationDetailToUpdate = RegistrationDetail.builder()
                    .assignedToUserId(assignUserRequest.getAssignToUserId())
                    .assignedToUser(assignUserRequest.getAssignToUserName())
                    .version(assignUserRequest.getVersionNumber())
                    .build();

            supplementRegistrationDetailForUpdate(registrationDetailToUpdate, registrationDetailFromDB, actor,
                    String.format(Constants.LOG_MESSAGE_ASSIGNED_FORMAT, assignUserRequest.getAssignToUserName(), assignUserRequest.getAssignToUserId()));

            registrationDao.update(registrationDetailToUpdate);
            return registrationDao.getRegistrationDetailByID(assignUserRequest.getRegistrationId());
        }
        catch (ConditionalCheckFailedException ccfe) {
            String errorMessage = String.format("Version Number mismatch during user assignment for registrationId: %s", assignUserRequest.getRegistrationId());
            log.error(errorMessage, ccfe);
            throw new VersionMismatchException(errorMessage);
        }
        catch (Exception ex) {
            log.error("Error during user assigned for registration: " + assignUserRequest.getRegistrationId(), ex);
            throw ex;
        }
    }

    private void supplementRegistrationDetailForUpdate(RegistrationDetail registrationDetailToUpdate,
                                                       RegistrationDetail registrationDetailFromDB,
                                                       InttraPrincipal actor,
                                                       String logMessage) {
        // registrationId
        registrationDetailToUpdate.setRegistrationId(registrationDetailFromDB.getRegistrationId());

        // Update Audit log
        registrationDetailToUpdate.setAudit(registrationDetailFromDB.getAudit());
        registrationDetailToUpdate.getAudit().updateLastModified(actor);

        // update activity message
        registrationDetailToUpdate.setActivityMessageLogs(registrationDetailFromDB.getActivityMessageLogs());
        if(!Strings.isNullOrEmpty(logMessage)) {
            registrationDetailToUpdate.addToMessageLog(logMessage, registrationDetailToUpdate.getAudit());
        }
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

    private List<RegistrationDetail> getAssignedRegistrationDetailsForStatus(RegistrationStatus registrationStatus, int numberOfDaysOld, String assignedUserId) {
        List<RegistrationDetail> resultList = registrationDao.getIndexedRegistrationDetails(registrationStatus, numberOfDaysOld);
        if(resultList != null && !resultList.isEmpty()) {
            return resultList.stream().filter(Objects::nonNull)
                    .filter(regDetail -> assignedUserId.trim().equalsIgnoreCase(regDetail.getAssignedToUserId()))
                    .map(regDetail -> registrationDao.getRegistrationDetailByID(regDetail.getRegistrationId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<RegistrationDetail> getUnAssignedRegistrationDetailsForStatus(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        List<RegistrationDetail> resultList = registrationDao.getIndexedRegistrationDetails(registrationStatus, numberOfDaysOld);
        if(resultList != null && !resultList.isEmpty()) {
            return resultList.stream().filter(Objects::nonNull)
                    .filter(regDetail -> Strings.isNullOrEmpty(regDetail.getAssignedToUserId()))
                    .map(regDetail -> registrationDao.getRegistrationDetailByID(regDetail.getRegistrationId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public List<RegistrationDetail> getRegistrationDetailsForStatus(RegistrationStatus registrationStatus, int numberOfDaysOld) {
        List<RegistrationDetail> resultList = registrationDao.getIndexedRegistrationDetails(registrationStatus, numberOfDaysOld);
        if(resultList != null && !resultList.isEmpty()) {
            return resultList.stream().filter(Objects::nonNull)
                    .map(regDetail -> registrationDao.getRegistrationDetailByID(regDetail.getRegistrationId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
