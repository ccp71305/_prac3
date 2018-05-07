package com.inttra.mercury.legalagreement.persistence.mapper.aurora;

import com.inttra.mercury.legalagreement.model.LegalAgreement;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface LegalAgreementMapper {

    @Select("SELECT legalAgreementId, version, creationDate, legalAgreementLink FROM Network.LegalAgreement")
    List<LegalAgreement> getAllLegalAgreements();

    @Select("SELECT legalAgreementId, version, creationDate, legalAgreementLink FROM Network.LegalAgreement where legalAgreementId = #{id}")
    LegalAgreement getLegalAgreementById(int id);

    @Select("SELECT legalAgreementId, version, creationDate, legalAgreementLink FROM Network.LegalAgreement where creationDate = (select max(creationDate) from Network.LegalAgreement)")
    LegalAgreement getLatestLegalAgreement();

    @Insert("INSERT INTO Network.LegalAgreement (legalAgreementId, version, creationDate, legalAgreementLink) VALUES(#{legalAgreementId}, #{version}, #{creationDate}, #{legalAgreementLink})")
    void addLegalAgreement(LegalAgreement legalAgreement);

    @Delete("DELETE FROM  Network.LegalAgreement WHERE legalAgreementId = #{legalAgreementId}")
    void deleteLegalAgreement(int legalAgreementId);
}
