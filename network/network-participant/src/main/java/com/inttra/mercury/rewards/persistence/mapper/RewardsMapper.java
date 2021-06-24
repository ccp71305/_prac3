package com.inttra.mercury.rewards.persistence.mapper;

import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

public interface RewardsMapper {
    @Select("SELECT companyId,enrollmentId,enrolledEmailAddress,createdDate,createdBy,lastModifiedDate,lastModifiedBy,recordType FROM RewardGTAEnrollment WHERE companyId = #{inttraCompanyId}")
    List<EnrolledEmailAddress> getGTAEnrollmentForCompany(@Param("inttraCompanyId") String inttraCompanyId);

    @Insert("INSERT INTO `RewardGTAEnrollment` (`companyId`, `enrolledEmailAddress`, `recordType`, `createdBy`, `createdDate`, `lastModifiedBy`, `lastModifiedDate`) " +
            "VALUES (#{companyId}, #{enrolledEmailAddress}, #{recordType}, #{user}, #{createdDate}, #{user} , #{createdDate})")
    int addGTAEnrollmentForCompany(@Param("companyId") String companyId,@Param("recordType") String recordType, @Param("enrolledEmailAddress") String enrolledEmailAddress, @Param("user") String user,@Param("createdDate") Date createdDate);

    @Update("UPDATE RewardGTAEnrollment SET enrolledEmailAddress = #{eea.enrolledEmailAddress}, lastModifiedBy=#{eea.lastModifiedBy}, lastModifiedDate=#{eea.lastModifiedDate} WHERE companyId= #{companyId} AND enrollmentId = #{eea.enrollmentId}")
    void updateGTAEnrollmentForCompany(@Param("companyId") String companyId,@Param("eea") EnrolledEmailAddress enrolledEmailAddress);
}
