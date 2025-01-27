package com.inttra.mercury.paymentterms.persistence;

import com.inttra.mercury.paymentterms.model.CompanyPaymentTerms;
import com.inttra.mercury.paymentterms.model.PaymentTerms;
import com.inttra.mercury.paymentterms.model.UserPaymentTerms;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface PaymentTermsMapper {


    @Insert({"INSERT INTO Network.CompanyPaymentTerms", "(id, networkParticipantId, paymentTermsAccepted,enrolledDate,acceptedDate,enrollmentStatus,deadlineDate,createdDate,createdBy, lastModifiedDate, lastModifiedBy) ",
            "VALUES (null, #{networkParticipantId}, #{paymentTermsAccepted},#{enrolledDate}, #{acceptedDate},#{enrollmentStatus}, #{deadlineDate},#{createdDate}, #{createdBy}, #{lastModifiedDate}, #{lastModifiedBy})"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int enrollCompany(CompanyPaymentTerms companyPaymentTerms);

    @Select("select cpt.id as companyPaymentTermsId,UPT.id as userPaymentTermsId,cpt.enrolledDate,cpt.deadlineDate,cpt.enrollmentStatus,cpt.paymentTermsAccepted as companyTermsAccepted,UPT.paymentTermsAccepted as userTermsAccepted " +
            "from Network.CompanyPaymentTerms cpt  inner join Network.NetworkParticipant NP on cpt.networkParticipantId = NP.Id " +
            " inner join Network.User U on cpt.networkParticipantId = U.networkParticipantId  " +
            "left join Network.UserPaymentTerms UPT on U.userId = UPT.userId " +
            "where NP.inttraCompanyId = #{inttraCompanyId, jdbcType=NUMERIC}   and U.userId = #{userId, jdbcType=NUMERIC}")
    @Results(id = "paymentTermsMigratedUserResult", value = {
            @Result(column = "enrolledDate", property = "enrolledDate"),
            @Result(column = "deadlineDate", property = "deadlineDate"),
            @Result(column = "enrollmentStatus", property = "enrollmentStatus"),
            @Result(column = "companyTermsAccepted", property = "companyTermsAccepted"),
            @Result(column = "userTermsAccepted", property = "userTermsAccepted"),
            @Result(column = "companyPaymentTermsId", property = "companyPaymentTermsId"),
            @Result(column = "userPaymentTermsId", property = "userPaymentTermsId")

    })
    PaymentTerms getPaymentTermsForMigratedUser(@Param("userId") Integer userId, @Param("inttraCompanyId") Integer inttraCompanyId);


    @Select("select cpt.id as companyPaymentTermsId,UPT.id as userPaymentTermsId,cpt.enrolledDate,cpt.deadlineDate,cpt.enrollmentStatus,cpt.paymentTermsAccepted as companyTermsAccepted,UPT.paymentTermsAccepted as userTermsAccepted " +
            "from Network.CompanyPaymentTerms cpt  inner join Network.NetworkParticipant NP on cpt.networkParticipantId = NP.Id  " +
            "inner join Network.LEGACY_USERS LU on NP.inttraCompanyId = LU.COMPANY_ID  " +
            "left join Network.UserPaymentTerms UPT on (LU.USER_ID = UPT.userId and UPT.legacyUser=1)" +
            " where NP.inttraCompanyId = #{inttraCompanyId, jdbcType=NUMERIC}   and LU.USER_ID = #{userId, jdbcType=NUMERIC}")
    @Results(id = "paymentTermsLegacyUserResult", value = {
            @Result(column = "enrolledDate", property = "enrolledDate"),
            @Result(column = "deadlineDate", property = "deadlineDate"),
            @Result(column = "enrollmentStatus", property = "enrollmentStatus"),
            @Result(column = "companyTermsAccepted", property = "companyTermsAccepted"),
            @Result(column = "userTermsAccepted", property = "userTermsAccepted"),
            @Result(column = "companyPaymentTermsId", property = "companyPaymentTermsId"),
            @Result(column = "userPaymentTermsId", property = "userPaymentTermsId")


    })
    PaymentTerms getPaymentTermsForLegacyUser(@Param("userId") Integer userId, @Param("inttraCompanyId") Integer inttraCompanyId);

    @Insert({"INSERT INTO Network.UserPaymentTerms",
            "(id, userId, paymentTermsAccepted, legacyUser, acceptedDate,createdDate,createdBy,lastModifiedDate,lastModifiedBy) ",
            "VALUES (null, #{userId}, #{paymentTermsAccepted}, #{legacyUser},#{acceptedDate}, #{createdDate}, #{createdBy},#{lastModifiedDate},#{lastModifiedBy})"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertUserPaymentTerms(UserPaymentTerms userPaymentTerms);

    @Update({"UPDATE Network.CompanyPaymentTerms " +
            "SET paymentTermsAccepted=#{paymentTermsAccepted}, acceptedDate=#{acceptedDate}, lastModifiedDate=#{lastModifiedDate}, lastModifiedBy=#{lastModifiedBy} " +
            "WHERE networkParticipantId=#{networkParticipantId}"})
    int toggleCompanyPaymentTermsAcceptance(CompanyPaymentTerms companyPaymentTerms);

    @Select({"Select id, userId, paymentTermsAccepted, legacyUser, acceptedDate,createdDate,createdBy,lastModifiedDate,lastModifiedBy from  Network.UserPaymentTerms ",
            "WHERE userId=#{userId}  and legacyUser =#{isLegacyUser} "})
    UserPaymentTerms getUserPaymentTerms(@Param("userId") int userId, @Param("isLegacyUser") boolean isLegacyUser);

    @Update({"UPDATE Network.UserPaymentTerms " +
            "SET paymentTermsAccepted=#{paymentTermsAccepted}, acceptedDate=#{acceptedDate}, lastModifiedDate=#{lastModifiedDate}, lastModifiedBy=#{lastModifiedBy} " +
            "WHERE id=#{id}"})
    int updateUserPaymentTerms(UserPaymentTerms userPaymentTerms);

    @Select({"Select CPT.id, NP.inttraCompanyId,CPT.networkParticipantId, CPT.paymentTermsAccepted, CPT.enrolledDate, CPT.acceptedDate,CPT.enrollmentStatus,CPT.deadlineDate,CPT.createdDate,CPT.createdBy,CPT.lastModifiedDate,CPT.lastModifiedBy " +
            "from  Network.CompanyPaymentTerms CPT inner join Network.NetworkParticipant NP on CPT.networkParticipantId=NP.id",
            "WHERE CPT.networkParticipantId=#{networkParticipantId} "})
    CompanyPaymentTerms getCompanyPaymentTerms(@Param("networkParticipantId") int networkParticipantId);

    @Update({"UPDATE Network.CompanyPaymentTerms " +
            "SET enrollmentStatus=#{enrollmentStatus}, lastModifiedDate=#{lastModifiedDate}, lastModifiedBy=#{lastModifiedBy} " +
            "WHERE networkParticipantId=#{networkParticipantId}"})
    int unEnrollCompanyPaymentTerms(CompanyPaymentTerms companyPaymentTerms);

    @Select({"Select UPT.id, UPT.userId," +
            "U.login as loginName," +
            "CONCAT(U.firstName, ' ', U.surName) as fullName," +
            "UPT.paymentTermsAccepted," +
            "UPT.acceptedDate," +
            "UPT.lastModifiedBy," +
            "UPT.lastModifiedDate" +
            " from Network.UserPaymentTerms UPT" +
            "  inner join Network.User U on (UPT.userId = U.userId and UPT.legacyUser = 0 and U.networkParticipantId = #{networkParticipantId})" +
            " UNION " +
            "Select UPT.id, UPT.userId," +
            "LU.LOGIN_NAME     as loginName," +
            "CONCAT(LU.FIRST_NAME, ' ', LU.SURNAME) as fullName," +
            "UPT.paymentTermsAccepted," +
            "UPT.acceptedDate," +
            "UPT.lastModifiedBy," +
            "UPT.lastModifiedDate" +
            " from Network.UserPaymentTerms UPT" +
            "  inner join Network.LEGACY_USERS LU on (UPT.userId = LU.USER_ID and UPT.legacyUser = 1)" +
            "  inner join Network.NetworkParticipant NP on (NP.inttraCompanyId" +
            " = LU.COMPANY_ID and NP.Id = #{networkParticipantId})"})
    List<UserPaymentTerms> getUserPaymentTermsForCompany(int networkParticipantId);
    @Update({"UPDATE Network.CompanyPaymentTerms " +
            "SET paymentTermsAccepted=#{paymentTermsAccepted}, acceptedDate=#{acceptedDate},lastModifiedDate=#{lastModifiedDate}, lastModifiedBy=#{lastModifiedBy} " +
            "WHERE networkParticipantId=#{networkParticipantId}"})
    void unAcceptCompanyPaymentTerms(CompanyPaymentTerms companyPaymentTerms);

    @Update({"UPDATE Network.CompanyPaymentTerms " +
            "SET enrollmentStatus=#{enrollmentStatus}, enrolledDate= #{enrolledDate}, deadlineDate = #{deadlineDate}, paymentTermsAccepted=#{paymentTermsAccepted}, acceptedDate=#{acceptedDate}, lastModifiedDate=#{lastModifiedDate}, lastModifiedBy=#{lastModifiedBy} " +
            "WHERE id=#{id}"})
    int updateCompanyPaymentTermsById(CompanyPaymentTerms companyPaymentTerms);

}
