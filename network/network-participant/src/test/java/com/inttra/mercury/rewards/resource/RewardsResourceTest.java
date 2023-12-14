package com.inttra.mercury.rewards.resource;

import com.amazonaws.services.s3.transfer.Upload;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.EnrollmentDetail;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import com.inttra.mercury.rewards.persistence.model.RewardType;
import com.inttra.mercury.rewards.persistence.model.UploadRequest;
import com.inttra.mercury.rewards.persistence.model.UploadResponse;
import com.inttra.mercury.rewards.service.RewardsService;
import com.inttra.mercury.validator.EmailValidator;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import jakarta.ws.rs.core.SecurityContext;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test for Network Participant Resource
 */
public class RewardsResourceTest {

    @Mock
    private static RewardsDao rewardsDao = mock(RewardsDao.class);
    private static RewardsResource resource;
    private static RewardsService rewardsService;
    private static EmailValidator emailValidator;
    private static SecurityContext securityContext = mock(SecurityContext.class);

    @BeforeClass
    public static void before() {
        emailValidator = new EmailValidator();
        rewardsService = new RewardsService(rewardsDao, emailValidator);
        resource = new RewardsResource(rewardsService);
        given(securityContext.getUserPrincipal()).willReturn(User.builder().companyId(1000).build());
    }

    @Test
    public void getRewardsByCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        Reward actualRewardRecord = resource.getRewardsForCompany("1234");
        assertEquals("1234",actualRewardRecord.getCompanyId());
        assertEquals(reward.getEarnedRewards(),actualRewardRecord.getEarnedRewards());
    }

    @Test
    public void getGTAEnrollmentForCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                                                            earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        RewardEnrollment actualRewardRecord = resource.getGTAEnrollmentForCompany("1234");
        assertEquals(reward.getMaxGTARegistrationCount(),actualRewardRecord.getGtaTrainingEnrollment().getMaxRegistrationCount());
    }

    @Test
    public void addGTAEnrollmentForCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                            maxGTARegistrationCount(2).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234").emailAddress("test1@test.com").build();
        RewardEnrollment actualRewardRecord = resource.addGTAEnrollmentForCompany(securityContext,enrollmentRequest);
        assertEquals(reward.getMaxGTARegistrationCount(),actualRewardRecord.getGtaTrainingEnrollment().getMaxRegistrationCount());
    }

    @Test
    public void updateGTAEnrollmentForCompany() throws Exception {
        Reward reward = Reward.builder().companyId("1234").companyName("test company").currentTier(RewardTier.Silver).recordType(RewardType.InttraCompany).
                maxGTARegistrationCount(1).earnedRewards(20).build();
        when(rewardsDao.getRewardsForCompany("1234")).thenReturn(reward);
        EnrollmentDetail enrollmentDetail = EnrollmentDetail.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).firstName("FN").lastName("LN").build();
        when(rewardsDao.getGTAEnrollments("1234",RewardType.InttraCompany.name())).thenReturn(Arrays.asList(enrollmentDetail));
        EnrollmentDetail enrollmentDetailUpdated = EnrollmentDetail.builder().enrollmentId(5).enrolledEmailAddress("test_updated@test.com").
                                                        firstName("FN").lastName("LN").build();
        RewardEnrollment actualRewardRecord = resource.updateGTAEnrollmentForCompany(securityContext,"1234", enrollmentDetail);
        assertEquals("test@test.com",actualRewardRecord.getGtaTrainingEnrollment().getEnrollmentDetails().get(0).getEnrolledEmailAddress());
    }

    @Test
    public void uploadRewards() throws Exception {
        UploadRequest uploadRequest = UploadRequest.builder().batchNumber(1).rewardType(RewardType.InttraCompany)
                    .rewards(Arrays.asList("1234|RS Logistics|'Level 1|1-99|2021-06-01 00:00:00.000000|Silver|86|14|Gold")).build();
        UploadResponse uploadResponse = resource.uploadRewards(securityContext,uploadRequest);
        assertEquals(true,uploadResponse.isSuccess());
    }

}
