package com.inttra.mercury.networkparticipant.persistence.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle.InttraCompanyMapper;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessContact;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InttraCompanyDao {

    private InttraCompanyMapper mapper;

    private static final String SEQUENCE_NAME_ES_REQ_ACCESS_CONTACT_INFO_SEQ = "ES_REQ_ACCESS_CONTACT_INFO_SEQ";
    private static final String SEQUENCE_NAME_ES_REQ_FOR_ACCESS_SEQ = "ES_REQ_FOR_ACCESS_SEQ";

    @Inject
    public InttraCompanyDao(InttraCompanyMapper mapper) {
        this.mapper = mapper;
    }

    public Long getNextSequenceNumberForESRequestForAccess(){
        return mapper.getNextSequenceNumber(SEQUENCE_NAME_ES_REQ_FOR_ACCESS_SEQ);
    }

    public void insertESRequestForAccess(ESRequestForAccess esRequestForAccess) {
        mapper.insertESRequestForAccess(esRequestForAccess);
    }

    public void insertESRequestForAccessAddress(ESRequestForAccessAddress esRequestForAccessAddress) {
        mapper.insertESRequestForAccessAddress(esRequestForAccessAddress);
    }

    public Long getNextSequenceNumberForESReqAccessContactInfo(){
        return mapper.getNextSequenceNumber(SEQUENCE_NAME_ES_REQ_ACCESS_CONTACT_INFO_SEQ);
    }

    public void insertESRequestForAccessContactInfo(ESRequestForAccessContact esRequestForAccessContact){
        mapper.insertESRequestForAccessContactInfo(esRequestForAccessContact);
    }

    public ESApproveProcess approveCompany(ESApproveProcess esApproveProcess){
        mapper.approveCompany(esApproveProcess);
        return esApproveProcess;
    }
    public long getNextInttraCompanyId() {
        return mapper.getNextInttraCompanyId();
    }

    public Integer getLanguageId(String languageCode) {
        return mapper.getLanguageId(languageCode.toUpperCase());
    }

    public void updateCompanyStatus(Integer inttraCompanyId, Integer userId, String status) {
        mapper.updateCompanySatus(inttraCompanyId, userId, status);
    }

    public void updateCompanyName(Integer inttraCompanyId, Integer userId, String companyName) {
        mapper.updateCompanyName(inttraCompanyId, userId, companyName);
    }
}
