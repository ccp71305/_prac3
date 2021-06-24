package com.inttra.mercury.rewards.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import com.inttra.mercury.rewards.persistence.model.GTATrainingEnrollment;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import com.mysql.cj.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
public class RewardsService {

    private RewardsDao rewardsDao;
    @Inject
    public RewardsService(RewardsDao rewardsDao) {
        this.rewardsDao = rewardsDao;
    }

    public Reward getRewardsForCompany(String inttraCompanyId){
        return rewardsDao.getRewardsForCompany(inttraCompanyId);
    }

    public RewardEnrollment getGTAEnrollmentForCompany(Reward reward){
        List<EnrolledEmailAddress> enrolledEmailAddresses = rewardsDao.getGTAEnrollmentForCompany(reward.getCompanyId());
        return prepareRewardEnrollmentResponse(enrolledEmailAddresses,reward);
    }

    public RewardEnrollment addGTAEnrollmentForCompany(Reward reward, String emailAddress, String loggedInUser){
        List<EnrolledEmailAddress> enrolledEmailAddresses = rewardsDao.getGTAEnrollmentForCompany(reward.getCompanyId());
        if(enrolledEmailAddresses.size() == reward.getMaxGTARegistrationCount()){
            throw new WebApplicationException("Reached max GTA Enrollment limit",Response.Status.BAD_REQUEST);
        }
        for(EnrolledEmailAddress eea: enrolledEmailAddresses){
            if(emailAddress.equalsIgnoreCase(eea.getEnrolledEmailAddress())){
                throw new WebApplicationException("Duplicate email address for enrollment",Response.Status.BAD_REQUEST);
            }
        }
        enrolledEmailAddresses = rewardsDao.addGTAEnrollmentForCompany(reward.getCompanyId(),reward.getRecordType().name(),emailAddress,loggedInUser);
        return prepareRewardEnrollmentResponse(enrolledEmailAddresses,reward);
    }

    public RewardEnrollment updateGTAEnrollmentForCompany(Reward reward, RewardEnrollment rewardEnrollment, String loggedInUser){
        List<EnrolledEmailAddress> enrolledEmailAddresses = rewardsDao.getGTAEnrollmentForCompany(reward.getCompanyId());
        enrolledEmailAddresses = rewardsDao.updateGTAEnrollmentForCompany(prepUpdateRequest(rewardEnrollment,enrolledEmailAddresses,loggedInUser));
        return prepareRewardEnrollmentResponse(enrolledEmailAddresses,reward);
    }

    private RewardEnrollment prepareRewardEnrollmentResponse(List<EnrolledEmailAddress> enrolledEmailAddresses, Reward reward){
        if(enrolledEmailAddresses != null && enrolledEmailAddresses.size() > 0){
            RewardEnrollment rewardEnrollment = new RewardEnrollment();
            rewardEnrollment.setCompanyId(reward.getCompanyId());
            rewardEnrollment.setRecordType(reward.getRecordType().name());
            GTATrainingEnrollment gtaTrainingEnrollment = new GTATrainingEnrollment();
            gtaTrainingEnrollment.setEnrolledEmailAddresses(enrolledEmailAddresses);
            gtaTrainingEnrollment.setMaxRegistrationCount(reward.getMaxGTARegistrationCount());
            rewardEnrollment.setGtaTrainingEnrollment(gtaTrainingEnrollment);
            return rewardEnrollment;
        }
        return null;
    }

    private RewardEnrollment prepUpdateRequest(RewardEnrollment rewardEnrollment, List<EnrolledEmailAddress> existingEnrolledEmailAddresses, String loggedInUser){
        Map<String,String> enrollmentEmailMap = new HashMap<String,String>();
        Map<String,String> emailEnrollmentMap = new HashMap<String,String>();
        for(EnrolledEmailAddress eea: existingEnrolledEmailAddresses){
            enrollmentEmailMap.put(eea.getEnrollmentId(),eea.getEnrolledEmailAddress());
            emailEnrollmentMap.put(eea.getEnrolledEmailAddress(),eea.getEnrollmentId());
        }
        List<EnrolledEmailAddress> emailAddressesForUpdate = new ArrayList<EnrolledEmailAddress>();
        Set<String> emailAddressSet = new HashSet<String>();
        GTATrainingEnrollment gte = rewardEnrollment.getGtaTrainingEnrollment();
        if(gte == null || gte.getEnrolledEmailAddresses() == null || gte.getEnrolledEmailAddresses().size() == 0){
            throw new WebApplicationException("No Email Address provided", Response.Status.NOT_FOUND);
        }
        for(EnrolledEmailAddress eea: gte.getEnrolledEmailAddresses()){
            // Check in the payload it self there are duplicats.
            if(emailAddressSet.contains(eea.getEnrolledEmailAddress())){
                throw new WebApplicationException("Duplicate email address for enrollment",Response.Status.BAD_REQUEST);
            }
            
            //Check if wrong enrollmentId provided.
            if(enrollmentEmailMap.get(eea.getEnrollmentId()) == null){
                throw new WebApplicationException("Invalid Enrollment Id", Response.Status.NOT_FOUND);
            }
            if(StringUtils.isNullOrEmpty(eea.getEnrolledEmailAddress())){
                throw new WebApplicationException("Invalid Email Address provided", Response.Status.NOT_FOUND);
            }
            emailAddressSet.add(eea.getEnrolledEmailAddress());
            String oldEmailAddress = enrollmentEmailMap.get(eea.getEnrollmentId());
            if(oldEmailAddress != null && ! oldEmailAddress.equalsIgnoreCase(eea.getEnrolledEmailAddress())){
                eea.setLastModifiedBy(loggedInUser);
                eea.setLastModifiedDate(new Date());
                emailAddressesForUpdate.add(eea);
            }
        }
        gte.setEnrolledEmailAddresses(emailAddressesForUpdate);
        rewardEnrollment.setGtaTrainingEnrollment(gte);
        return rewardEnrollment;
    }
}
