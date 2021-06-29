package com.inttra.mercury.rewards.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import com.inttra.mercury.rewards.persistence.model.RewardType;
import com.inttra.mercury.validator.EmailValidator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RewardsServiceTest {

    @Mock
    private static RewardsDao rewardsDao = mock(RewardsDao.class);
    private static RewardsService rewardsService;
    private static EmailValidator emailValidator;
    private static SecurityContext securityContext = mock(SecurityContext.class);

    @Before
    public void setUp() throws Exception {
        emailValidator = new EmailValidator();
        rewardsService = new RewardsService(rewardsDao, emailValidator);
        given(securityContext.getUserPrincipal()).willReturn(User.builder().companyId(1000).build());
    }

    @Test
    public void getRewardsByCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("Test Company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        Reward rewardRec = rewardsService.getRewardsForCompany("1234");
        assertNotEquals(null,rewardRec);
        assertEquals("Test Company",rewardRec.getCompanyName());
    }

    @Test
    public void getRewardsByCompanyNullScenario() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("Test Company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        Reward rewardRec = rewardsService.getRewardsForCompany("5678");
        assertEquals(null,rewardRec);
    }

    @Test
    public void getGTAEnrollmentForCompanyNoRewards() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("Test Company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        try {
            RewardEnrollment rewardEnrollment = rewardsService.getGTAEnrollmentForCompany("5678");
        }catch (Exception e) {
            assertEquals("No Rewards found for given Company", e.getMessage());
        }
    }

    @Test
    public void getGTAEnrollmentForCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(1).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        EnrolledEmailAddress enrolledEmailAddress = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        when(rewardsDao.getGTAEnrollments("1234",RewardType.InttraCompany.name())).thenReturn(Arrays.asList(enrolledEmailAddress));
        RewardEnrollment rewardEnrollment = rewardsService.getGTAEnrollmentForCompany("1234");
        assertEquals(reward.getMaxGTARegistrationCount(),rewardEnrollment.getGtaTrainingEnrollment().getMaxRegistrationCount());
        assertEquals("test@test.com",rewardEnrollment.getGtaTrainingEnrollment().getEnrolledEmailAddresses().get(0).getEnrolledEmailAddress());
    }

    @Test
    public void addGTAEnrollmentForCompanyMaxCount() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(1).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234").emailAddress("test1@test.com").build();
        enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234").emailAddress("test2@test.com").build();
        try {
            RewardEnrollment rewardEnrollment = rewardsService.addGTAEnrollmentForCompany((InttraPrincipal)securityContext.getUserPrincipal(),enrollmentRequest);
        }catch (Exception e) {
            assertEquals("Reached max GTA Enrollment limit", e.getMessage());
        }
    }

    @Test
    public void addGTAEnrollmentForCompanyInvalidEmail() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(4).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234").emailAddress("test1@test.com").build();
        RewardEnrollment rewardEnrollment = rewardsService.addGTAEnrollmentForCompany((InttraPrincipal)securityContext.getUserPrincipal(),enrollmentRequest);
        enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234").emailAddress("test2test.com").build();
        try {
            rewardEnrollment = rewardsService.addGTAEnrollmentForCompany((InttraPrincipal) securityContext.getUserPrincipal(), enrollmentRequest);
        }catch (Exception e) {
            assertEquals("Invalid email address", e.getMessage());
        }
    }

    @Test
    public void addGTAEnrollmentForCompanyDuplicateEmail() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(4).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234").emailAddress("test@test.com").build();
        EnrolledEmailAddress enrolledEmailAddress = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        when(rewardsDao.getGTAEnrollments("1234",RewardType.InttraCompany.name())).thenReturn(Arrays.asList(enrolledEmailAddress));
        try {
            RewardEnrollment rewardEnrollment = rewardsService.addGTAEnrollmentForCompany((InttraPrincipal)securityContext.getUserPrincipal(),enrollmentRequest);
        }catch (Exception e) {
            assertEquals("Duplicate email address for enrollment", e.getMessage());
        }
    }

    @Test
    public void addGTAEnrollmentForCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(4).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234").emailAddress("test11@test.com").build();
        RewardEnrollment rewardEnrollment = rewardsService.addGTAEnrollmentForCompany((InttraPrincipal)securityContext.getUserPrincipal(),enrollmentRequest);
        assertEquals(4, rewardEnrollment.getGtaTrainingEnrollment().getMaxRegistrationCount());
    }

    @Test
    public void updateGTAEnrollment() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(1).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        EnrolledEmailAddress enrolledEmailAddress = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        when(rewardsDao.getGTAEnrollments("1234",RewardType.InttraCompany.name())).thenReturn(Arrays.asList(enrolledEmailAddress));
        RewardEnrollment rewardEnrollment = rewardsService.updateGTAEnrollment((InttraPrincipal) securityContext.getUserPrincipal(),"1234",enrolledEmailAddress);
        assertEquals("test@test.com",rewardEnrollment.getGtaTrainingEnrollment().getEnrolledEmailAddresses().get(0).getEnrolledEmailAddress());
    }

    @Test
    public void updateGTAInvalidEnrollment() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(1).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        EnrolledEmailAddress enrolledEmailAddress = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        when(rewardsDao.getGTAEnrollments("1234", RewardType.InttraCompany.name())).thenReturn(Arrays.asList(enrolledEmailAddress));
        try {
            EnrolledEmailAddress enrolledEmailAddressUpdated = EnrolledEmailAddress.builder().enrolledEmailAddress("test112@test.com").enrollmentId(500).build();
            RewardEnrollment rewardEnrollment = rewardsService.updateGTAEnrollment((InttraPrincipal) securityContext.getUserPrincipal(), "1234", enrolledEmailAddressUpdated);
        } catch (Exception e) {
            assertEquals("Invalid enrollmentId found in the updated list 500", e.getMessage());
        }
    }

    @Test
    public void updateGTAInvalidEnrollmentInvalidEmail() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(1).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        EnrolledEmailAddress enrolledEmailAddress = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        when(rewardsDao.getGTAEnrollments("1234", RewardType.InttraCompany.name())).thenReturn(Arrays.asList(enrolledEmailAddress));
        try {
            EnrolledEmailAddress enrolledEmailAddressUpdated = EnrolledEmailAddress.builder().enrolledEmailAddress("test112@antichef.net").enrollmentId(5).build();
            RewardEnrollment rewardEnrollment = rewardsService.updateGTAEnrollment((InttraPrincipal) securityContext.getUserPrincipal(), "1234", enrolledEmailAddressUpdated);
        } catch (Exception e) {
            assertEquals("Invalid email address found. test112@antichef.net", e.getMessage());
        }
    }

    @Test
    public void updateGTAInvalidEnrollmentEmailAlreadyPresent() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(1).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        EnrolledEmailAddress enrolledEmailAddress = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        when(rewardsDao.getGTAEnrollments("1234", RewardType.InttraCompany.name())).thenReturn(Arrays.asList(enrolledEmailAddress));
        try {
            EnrolledEmailAddress enrolledEmailAddressUpdated = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(6).build();
            RewardEnrollment rewardEnrollment = rewardsService.updateGTAEnrollment((InttraPrincipal) securityContext.getUserPrincipal(), "1234", enrolledEmailAddressUpdated);
        } catch (Exception e) {
            assertEquals("This email address is already present test@test.com", e.getMessage());
        }
    }

    @Test
    public void updateGTAInvalidEnrollmentEmailAlreadyPresent11() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(1).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        EnrolledEmailAddress enrolledEmailAddress = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        when(rewardsDao.getGTAEnrollments("1234", RewardType.InttraCompany.name())).thenReturn(Arrays.asList(enrolledEmailAddress));
        try {
            EnrolledEmailAddress enrolledEmailAddressUpdated = EnrolledEmailAddress.builder().enrolledEmailAddress("test@test.com").enrollmentId(6).build();
            RewardEnrollment rewardEnrollment = rewardsService.updateGTAEnrollment((InttraPrincipal) securityContext.getUserPrincipal(), "1234", enrolledEmailAddressUpdated);
        } catch (Exception e) {
            assertEquals("This email address is already present test@test.com", e.getMessage());
        }
    }
}
