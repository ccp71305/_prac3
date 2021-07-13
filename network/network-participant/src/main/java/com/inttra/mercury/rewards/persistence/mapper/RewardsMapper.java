package com.inttra.mercury.rewards.persistence.mapper;

import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface RewardsMapper {
    @Select("SELECT companyId,enrollmentId,enrolledEmailAddress,createdDate,createdBy,lastModifiedDate,lastModifiedBy,recordType FROM RewardGTAEnrollment WHERE companyId = #{inttraCompanyId}")
    List<EnrolledEmailAddress> getGTAEnrollmentForCompany(@Param("inttraCompanyId") String inttraCompanyId);

    @Insert("INSERT INTO `RewardGTAEnrollment` (`companyId`, `firstName`, `lastName`, `enrolledEmailAddress`, `recordType`, `createdBy`, `createdDate`, `lastModifiedBy`, `lastModifiedDate`) " +
            "VALUES (#{companyId}, TRIM(#{gtaEnrollmentRequest.firstName}), TRIM(#{gtaEnrollmentRequest.lastName}), TRIM(#{gtaEnrollmentRequest.emailAddress}), #{recordType}, #{user}, CURRENT_TIMESTAMP, #{user} , CURRENT_TIMESTAMP )")
    int addGTAEnrollment(@Param("companyId") String companyId,@Param("recordType") String recordType, @Param("gtaEnrollmentRequest") GTAEnrollmentRequest gtaEnrollmentRequest, @Param("user") String user);

    @Update("UPDATE RewardGTAEnrollment SET firstName = TRIM(#{enrolledEmailAddress.firstName}) , lastName = TRIM(#{enrolledEmailAddress.lastName}), enrolledEmailAddress = TRIM(#{enrolledEmailAddress.enrolledEmailAddress}), lastModifiedBy=#{lastModifiedBy}, lastModifiedDate = CURRENT_TIMESTAMP WHERE enrollmentId = #{enrollmentId}")
    void updateGTAEnrollment(@Param("enrollmentId") int enrollmentId, @Param("enrolledEmailAddress") EnrolledEmailAddress enrolledEmailAddress, @Param("lastModifiedBy") String lastModifiedBy);

    @Select("SELECT enrollmentId, firstName, lastName, enrolledEmailAddress, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM RewardGTAEnrollment WHERE companyId = #{companyId} and recordType = #{recordType} ")
    List<EnrolledEmailAddress> getGTAEnrollments(@Param("companyId") String companyId, @Param("recordType") String recordType);
}
