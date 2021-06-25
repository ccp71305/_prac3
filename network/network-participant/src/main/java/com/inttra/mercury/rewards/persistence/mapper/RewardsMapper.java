package com.inttra.mercury.rewards.persistence.mapper;

import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface RewardsMapper {
    @Select("SELECT companyId,enrollmentId,enrolledEmailAddress,createdDate,createdBy,lastModifiedDate,lastModifiedBy,recordType FROM RewardGTAEnrollment WHERE companyId = #{inttraCompanyId}")
    List<EnrolledEmailAddress> getGTAEnrollmentForCompany(@Param("inttraCompanyId") String inttraCompanyId);

    @Insert("INSERT INTO `RewardGTAEnrollment` (`companyId`, `enrolledEmailAddress`, `recordType`, `createdBy`, `createdDate`, `lastModifiedBy`, `lastModifiedDate`) " +
            "VALUES (#{companyId}, #{enrolledEmailAddress}, #{recordType}, #{user}, CURRENT_TIMESTAMP, #{user} , CURRENT_TIMESTAMP )")
    int addGTAEnrollment(@Param("companyId") String companyId,@Param("recordType") String recordType, @Param("enrolledEmailAddress") String enrolledEmailAddress, @Param("user") String user);

    @Update("UPDATE RewardGTAEnrollment SET enrolledEmailAddress = #{emailAddress}, lastModifiedBy=#{lastModifiedBy}, lastModifiedDate = CURRENT_TIMESTAMP WHERE enrollmentId = #{enrollmentId}")
    void updateGTAEnrollment(@Param("enrollmentId") int enrollmentId, @Param("emailAddress") String emailAddress, @Param("lastModifiedBy") String lastModifiedBy);

    @Select("SELECT enrollmentId, enrolledEmailAddress, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM RewardGTAEnrollment WHERE companyId = #{companyId} and recordType = #{recordType} ")
    List<EnrolledEmailAddress> getGTAEnrollments(@Param("companyId") String companyId, @Param("recordType") String recordType);
}
