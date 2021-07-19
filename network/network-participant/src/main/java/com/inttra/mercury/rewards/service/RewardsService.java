package com.inttra.mercury.rewards.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.EnrollmentDetail;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentExport;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.GTATrainingEnrollment;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import com.inttra.mercury.validator.EmailValidator;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public class RewardsService {

    private RewardsDao rewardsDao;
    private EmailValidator emailValidator;

    private static final int GTA_EXPORT_PAGE_SIZE = 10000;
    private static final int GTA_EXPORT_MAX_LOOP = 10;

    @Inject
    public RewardsService(RewardsDao rewardsDao, EmailValidator emailValidator) {
        this.rewardsDao = rewardsDao;
        this.emailValidator = emailValidator;
    }

    public Reward getRewardsForCompany(String inttraCompanyId){
        return rewardsDao.getRewardsForCompany(inttraCompanyId);
    }

    public RewardEnrollment getGTAEnrollmentForCompany(String inttraCompanyId) {
        Reward reward = getRewardsForCompany(inttraCompanyId);
        if(reward == null){
            throw new NotFoundException("No Rewards found for given Company");
        }
        return getGTAEnrollment(reward);
    }

    public RewardEnrollment addGTAEnrollmentForCompany(InttraPrincipal loggedInUser,  GTAEnrollmentRequest enrollmentRequest) {

        // validate emailAddress
        if(!emailValidator.validate(enrollmentRequest.getEmailAddress())) {
            throw new IllegalArgumentException("Invalid email address");
        }

        RewardEnrollment existingRewardsEnrollment = getGTAEnrollmentForCompany(enrollmentRequest.getInttraCompanyId());
        int maxGTAEnrollmentCount = existingRewardsEnrollment.getGtaTrainingEnrollment().getMaxRegistrationCount();
        int enrolledEmailAddressCount = existingRewardsEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails().size();

        // Validate Max GTA EnrollmentCount
        if(enrolledEmailAddressCount >= maxGTAEnrollmentCount) {
            throw new WebApplicationException("Reached max GTA Enrollment limit",Response.Status.BAD_REQUEST);
        }

        // check for duplicate email address.
        boolean duplicateEmailAddressFound = existingRewardsEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails()
                .stream().anyMatch(enrolledEmailAddress -> enrolledEmailAddress
                        .getEnrolledEmailAddress().equalsIgnoreCase(enrollmentRequest.getEmailAddress().trim()));

        if(duplicateEmailAddressFound) {
            throw new WebApplicationException("Duplicate email address for enrollment",Response.Status.BAD_REQUEST);
        }
        rewardsDao.addGTAEnrollment(existingRewardsEnrollment.getCompanyId(), existingRewardsEnrollment.getRecordType().name(),
                enrollmentRequest, loggedInUser.getName());
        return getGTAEnrollmentForCompany(enrollmentRequest.getInttraCompanyId());
    }

    public RewardEnrollment updateGTAEnrollment(InttraPrincipal loggedInUser, String inttraCompanyId, EnrollmentDetail enrollmentDetailToUpdate) {
        RewardEnrollment existingRewardEnrollment = getGTAEnrollmentForCompany(inttraCompanyId);
        validateRewardEnrollmentForUpdate(existingRewardEnrollment, enrollmentDetailToUpdate);
        final List<EnrollmentDetail> enrollmentDetailFromDB = existingRewardEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails();
        if(isUpdateRequired(enrollmentDetailToUpdate, enrollmentDetailFromDB)) {
            rewardsDao.updateGTAEnrollment(enrollmentDetailToUpdate, loggedInUser.getName());
        }
        return getGTAEnrollmentForCompany(inttraCompanyId);
    }

    public List<GTAEnrollmentExport> exportAllGTAEnrollment() {
        Integer offset = 0;
        List<GTAEnrollmentExport> resultExportList = new ArrayList<>();
        // Run max of 10 loops with each page size of 10000, Max records = 100000
        for(int counter = 0; counter < GTA_EXPORT_MAX_LOOP; counter++) {
            offset = counter * GTA_EXPORT_PAGE_SIZE;
            List<GTAEnrollmentExport> tempExportResult = rewardsDao.getGTAEnrollment(offset, GTA_EXPORT_PAGE_SIZE);
            if(tempExportResult != null && !tempExportResult.isEmpty()) {
                resultExportList.addAll(tempExportResult);

                if(tempExportResult.size() < GTA_EXPORT_PAGE_SIZE) {
                    // break the loop when result count is less than the pagesize.
                    break;
                }
            }
            else {
                // break when no result returned.
                break;
            }
        }
        return resultExportList;
    }

    private boolean isUpdateRequired(EnrollmentDetail enrollmentDetailToUpdate, List<EnrollmentDetail> enrolledEmailAddressesFromDB) {
        if(enrolledEmailAddressesFromDB != null &&
                !enrolledEmailAddressesFromDB.isEmpty() && enrollmentDetailToUpdate != null) {
           Optional<EnrollmentDetail> matchedEnrolledEmailAddress = enrolledEmailAddressesFromDB.stream()
                   .filter(Objects::nonNull)
                   .filter(enrolledEmailAddress -> enrolledEmailAddress.getEnrollmentId() == enrollmentDetailToUpdate.getEnrollmentId())
                   .findFirst();
           if(matchedEnrolledEmailAddress.isPresent()) {
               String emailAddressToUpdate = enrollmentDetailToUpdate.getEnrolledEmailAddress().trim();
               String emailAddressInDB = matchedEnrolledEmailAddress.get().getEnrolledEmailAddress().trim();
               String firstNameToUpdate = enrollmentDetailToUpdate.getFirstName().trim();
               String lastNameToUpdate = enrollmentDetailToUpdate.getFirstName().trim();
               String firstNameInDB = matchedEnrolledEmailAddress.get().getFirstName().trim();
               String lastNameInDB = matchedEnrolledEmailAddress.get().getLastName().trim();

               return !(emailAddressInDB.equalsIgnoreCase(emailAddressToUpdate) && firstNameInDB.equalsIgnoreCase(firstNameToUpdate)
                                    && lastNameInDB.equalsIgnoreCase(lastNameToUpdate));
           }
           else {
               throw new IllegalArgumentException("Invalid enrollment id provided" + enrollmentDetailToUpdate.getEnrollmentId());
           }
        }
        return false;
    }

    private void validateRewardEnrollmentForUpdate(RewardEnrollment existingRewardEnrollment, EnrollmentDetail enrollmentDetailToUpdate) {
        // Validate existing
        List<EnrollmentDetail> enrolledEmailAddressesFromDB = existingRewardEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails();
        if(enrolledEmailAddressesFromDB == null || enrolledEmailAddressesFromDB.isEmpty()){
            throw new NotFoundException("No enrollments found to update");
        }

        // validate for duplicate emailAddress (same email address is present with other enrollmentid
        boolean duplicateFound = enrolledEmailAddressesFromDB.stream().filter(Objects::nonNull)
                .anyMatch(enrolledEmailAddressFromDB ->
                        enrolledEmailAddressFromDB.getEnrollmentId() != enrollmentDetailToUpdate.getEnrollmentId() &&
                        enrolledEmailAddressFromDB.getEnrolledEmailAddress().equalsIgnoreCase(enrollmentDetailToUpdate.getEnrolledEmailAddress()));
        if(duplicateFound) {
            throw new IllegalArgumentException("This email address is already present " + enrollmentDetailToUpdate.getEnrolledEmailAddress());
        }

        // validate email addresses
        if(!emailValidator.validate(enrollmentDetailToUpdate.getEnrolledEmailAddress())) {
            throw new IllegalArgumentException("Invalid email address found. " + enrollmentDetailToUpdate.getEnrolledEmailAddress());
        }

        // validate for invalid enrollment id
        boolean validEnrollmentIdFound = enrolledEmailAddressesFromDB.stream()
                .anyMatch(enrolledEmailAddressFromDB -> enrollmentDetailToUpdate.getEnrollmentId() == enrolledEmailAddressFromDB.getEnrollmentId());
        if(!validEnrollmentIdFound) {
            throw new IllegalArgumentException("Invalid enrollmentId found in the updated list " + enrollmentDetailToUpdate.getEnrollmentId());
        }
    }

    private RewardEnrollment getGTAEnrollment(Reward reward) {
        List<EnrollmentDetail> enrollmentDetails = rewardsDao.getGTAEnrollments(reward.getCompanyId(), reward.getRecordType().name());
        enrollmentDetails = (enrollmentDetails != null && !enrollmentDetails.isEmpty()) ? enrollmentDetails : Collections.emptyList();
        return RewardEnrollment.builder()
                .companyId(reward.getCompanyId())
                .recordType(reward.getRecordType())
                .gtaTrainingEnrollment(GTATrainingEnrollment.builder()
                        .maxRegistrationCount(reward.getMaxGTARegistrationCount())
                        .enrollmentDetails(enrollmentDetails)
                        .build())
                .build();
    }
}
