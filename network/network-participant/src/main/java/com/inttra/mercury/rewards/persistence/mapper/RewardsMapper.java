package com.inttra.mercury.rewards.persistence.mapper;

import com.inttra.mercury.rewards.persistence.model.EnrollmentDetail;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.Reward;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface RewardsMapper {
    @Select("SELECT companyId,enrollmentId,enrolledEmailAddress,createdDate,createdBy,lastModifiedDate,lastModifiedBy,recordType FROM RewardGTAEnrollment WHERE companyId = #{inttraCompanyId}")
    List<EnrollmentDetail> getGTAEnrollmentForCompany(@Param("inttraCompanyId") String inttraCompanyId);

    @Insert("INSERT INTO `RewardGTAEnrollment` (`companyId`, `firstName`, `lastName`, `enrolledEmailAddress`, `recordType`, `createdBy`, `createdDate`, `lastModifiedBy`, `lastModifiedDate`) " +
            "VALUES (#{companyId}, TRIM(#{gtaEnrollmentRequest.firstName}), TRIM(#{gtaEnrollmentRequest.lastName}), TRIM(#{gtaEnrollmentRequest.emailAddress}), #{recordType}, #{user}, CURRENT_TIMESTAMP, #{user} , CURRENT_TIMESTAMP )")
    int addGTAEnrollment(@Param("companyId") String companyId,@Param("recordType") String recordType, @Param("gtaEnrollmentRequest") GTAEnrollmentRequest gtaEnrollmentRequest, @Param("user") String user);

    @Update("UPDATE RewardGTAEnrollment SET firstName = TRIM(#{enrollmentDetail.firstName}) , lastName = TRIM(#{enrollmentDetail.lastName}), enrolledEmailAddress = TRIM(#{enrollmentDetail.enrolledEmailAddress}), lastModifiedBy=#{lastModifiedBy}, lastModifiedDate = CURRENT_TIMESTAMP WHERE enrollmentId = #{enrollmentId}")
    void updateGTAEnrollment(@Param("enrollmentId") int enrollmentId, @Param("enrollmentDetail") EnrollmentDetail enrollmentDetail, @Param("lastModifiedBy") String lastModifiedBy);

    @Select("SELECT enrollmentId, firstName, lastName, enrolledEmailAddress, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM RewardGTAEnrollment WHERE companyId = #{companyId} and recordType = #{recordType} ")
    List<EnrollmentDetail> getGTAEnrollments(@Param("companyId") String companyId, @Param("recordType") String recordType);

    @Insert({
            "<script>",
            "INSERT INTO Network.Rewards (companyId, companyName, segmentType, lastCalculatedDate, currentTier, earnedRewards, volumeGapForNextTier," +
                    "nextTier, recordType, createdBy, lastModifiedBy, createdDate, lastModifiedDate) VALUES ",
            "<foreach item='reward' collection='rewards' open='' separator=',' close=''>",
            "(",
            "#{reward.companyId,jdbcType=INTEGER}, #{reward.companyName,jdbcType=VARCHAR}, #{reward.segmentType,jdbcType=VARCHAR}, ",
            "#{reward.lastCalculatedDate,jdbcType=DATE}, #{reward.currentTier,jdbcType=VARCHAR}, ",
            "#{reward.earnedRewards,jdbcType=INTEGER}, #{reward.volumeGapForNextTier,jdbcType=INTEGER}, #{reward.nextTier,jdbcType=VARCHAR}, ",
            "#{reward.recordType,jdbcType=VARCHAR}, #{userName,jdbcType=VARCHAR}, #{userName,jdbcType=VARCHAR}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP",
            ") ",
            "</foreach>",
            " ON DUPLICATE KEY UPDATE companyName = values(companyName),segmentType = values(segmentType), currentTier = values(currentTier)",
            ", earnedRewards = values(earnedRewards), volumeGapForNextTier = values(volumeGapForNextTier), nextTier = values(nextTier)",
            ", lastModifiedBy = values(lastModifiedBy), lastModifiedDate = values(lastModifiedDate)",
            "</script>"
    })
    void upsertRewards(@Param("userName") String userName, @Param("rewards") List<Reward> rewards);
}
