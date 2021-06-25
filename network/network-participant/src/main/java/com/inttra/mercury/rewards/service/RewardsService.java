package com.inttra.mercury.rewards.service;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.GTATrainingEnrollment;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import com.inttra.mercury.validator.EmailValidator;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class RewardsService {

    private RewardsDao rewardsDao;
    private EmailValidator emailValidator;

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
        int enrolledEmailAddressCount = existingRewardsEnrollment.getGtaTrainingEnrollment().getEnrolledEmailAddresses().size();

        // Validate Max GTA EnrollmentCount
        if(enrolledEmailAddressCount >= maxGTAEnrollmentCount) {
            throw new WebApplicationException("Reached max GTA Enrollment limit",Response.Status.BAD_REQUEST);
        }

        // check for duplicate email address.
        boolean duplicateEmailAddressFound = existingRewardsEnrollment.getGtaTrainingEnrollment().getEnrolledEmailAddresses()
                .stream().anyMatch(enrolledEmailAddress -> enrolledEmailAddress
                        .getEnrolledEmailAddress().equalsIgnoreCase(enrollmentRequest.getEmailAddress().trim()));

        if(duplicateEmailAddressFound) {
            throw new WebApplicationException("Duplicate email address for enrollment",Response.Status.BAD_REQUEST);
        }
        rewardsDao.addGTAEnrollment(existingRewardsEnrollment.getCompanyId(), existingRewardsEnrollment.getRecordType().name(),
                enrollmentRequest.getEmailAddress().trim(), loggedInUser.getName());
        return getGTAEnrollmentForCompany(enrollmentRequest.getInttraCompanyId());
    }

    @Transactional
    public RewardEnrollment updateGTAEnrollment(InttraPrincipal loggedInUser, String inttraCompanyId, List<EnrolledEmailAddress> enrolledEmailAddressesToUpdate) {
        RewardEnrollment existingRewardEnrollment = getGTAEnrollmentForCompany(inttraCompanyId);
        validateRewardEnrollmentForUpdate(existingRewardEnrollment, enrolledEmailAddressesToUpdate);
        enrolledEmailAddressesToUpdate.forEach(enrolledEmailAddress -> {
            rewardsDao.updateGTAEnrollment(enrolledEmailAddress, loggedInUser.getName());
        });
        return getGTAEnrollmentForCompany(inttraCompanyId);
    }

    private void validateRewardEnrollmentForUpdate(RewardEnrollment existingRewardEnrollment, List<EnrolledEmailAddress> enrolledEmailAddressesToUpdate) {
        // validate for duplicate emailAddress
        Set<String> distinctEmailAddressSet = enrolledEmailAddressesToUpdate.stream().filter(Objects::nonNull)
                .filter(enrolledEmailAddress -> !Strings.isNullOrEmpty(enrolledEmailAddress.getEnrolledEmailAddress()))
                .map(enrolledEmailAddress -> enrolledEmailAddress.getEnrolledEmailAddress().trim())
                .collect(Collectors.toSet());

        if(enrolledEmailAddressesToUpdate.size() != distinctEmailAddressSet.size()) {
            throw new IllegalArgumentException("Duplicates or Empty email address found in the list");
        }

        // validate email addresses
        List<String> invalidEmailAddressList = distinctEmailAddressSet.stream().filter(emailAddress -> !emailValidator.validate(emailAddress))
                .collect(Collectors.toList());
        if(invalidEmailAddressList != null && !invalidEmailAddressList.isEmpty()) {
            throw new IllegalArgumentException("Invalid email address found." + String.join(", ", invalidEmailAddressList));
        }

        // Validate for empty list
        if(enrolledEmailAddressesToUpdate == null || enrolledEmailAddressesToUpdate.isEmpty()) {
            throw new IllegalArgumentException("Email Address list cannot be null / empty");
        }

        // Validate for size
        if(enrolledEmailAddressesToUpdate.size() != existingRewardEnrollment.getGtaTrainingEnrollment().getEnrolledEmailAddresses().size()) {
            throw new IllegalArgumentException("Email Address list count does not match the existing enrollment");
        }

        // validate for invalid enrollment id
        List<Integer> existingEnrollmentIdList = existingRewardEnrollment.getGtaTrainingEnrollment().getEnrolledEmailAddresses()
                .stream().map(EnrolledEmailAddress::getEnrollmentId).collect(Collectors.toList());
        boolean invalidEnrollmentIdFound = enrolledEmailAddressesToUpdate.stream()
                .anyMatch(enrolledEmailAddress -> !existingEnrollmentIdList.contains(enrolledEmailAddress.getEnrollmentId()));
        if(invalidEnrollmentIdFound) {
            throw new IllegalArgumentException("Invalid enrollmentId found in the updated list");
        }
    }

    private RewardEnrollment getGTAEnrollment(Reward reward) {
        if(reward != null) {
            List<EnrolledEmailAddress> enrolledEmailAddresses = rewardsDao.getGTAEnrollments(reward.getCompanyId(), reward.getRecordType().name());
            if(enrolledEmailAddresses != null && !enrolledEmailAddresses.isEmpty()){
                return RewardEnrollment.builder()
                        .companyId(reward.getCompanyId())
                        .recordType(reward.getRecordType())
                        .gtaTrainingEnrollment(GTATrainingEnrollment.builder()
                                .maxRegistrationCount(reward.getMaxGTARegistrationCount())
                                .enrolledEmailAddresses(enrolledEmailAddresses)
                                .build())
                        .build();
            }
        }
        return null;
    }
}
