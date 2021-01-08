package com.inttra.mercury.networkparticipant.persistence.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle.InttraCompanyMapper;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESCompany;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESContact;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessCarriers;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessContact;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.InttraCarrier;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Set;

@Slf4j
public class InttraCompanyDao {

    private InttraCompanyMapper mapper;

    private static final String SEQUENCE_NAME_ES_REQ_ACCESS_CONTACT_INFO_SEQ = "ES_REQ_ACCESS_CONTACT_INFO_SEQ";
    private static final String SEQUENCE_NAME_ES_REQ_FOR_ACCESS_SEQ = "ES_REQ_FOR_ACCESS_SEQ";

    @Inject
    public InttraCompanyDao(InttraCompanyMapper mapper) {
        this.mapper = mapper;
    }

    public boolean requestAccountFoundByExternalId(String externalId) {
        return mapper.getRequestAccessCountByExternalId(externalId) > 0;
    }

    public Long getNextSequenceNumberForESRequestForAccess(){
        return mapper.getNextSequenceNumber(SEQUENCE_NAME_ES_REQ_FOR_ACCESS_SEQ);
    }

    public void insertESRequestForAccess(ESRequestForAccess esRequestForAccess) {
        mapper.insertESRequestForAccess(esRequestForAccess);
    }

    public int getIndustryIdByName(String industryName) {
        return mapper.getIndustryIdByName(industryName.toUpperCase());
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

    public Set<InttraCarrier> getInttraCarrierSet() {
        return mapper.getInttraCarriers();
    }

    public void insertESRequestAccessCarriers(Set<ESRequestForAccessCarriers> esRequestForAccessCarriersSet) {
        esRequestForAccessCarriersSet.forEach(esRequestForAccessCarriers -> mapper.insertESRequestForAccessCarriers(esRequestForAccessCarriers));
    }

    public ESApproveProcess approveCompany(ESApproveProcess esApproveProcess){
        mapper.approveCompany(esApproveProcess);
        return esApproveProcess;
    }

    public ESCompany getESCompany(Long inttraCompanyId) {
        return mapper.getESCompanyByInttraCompanyId(inttraCompanyId);
    }

    public List<ESAddress> getESCompanyAddress(Long inttraCompanyId) {
        return mapper.getESCompanyAddressesByInttraCompanyId(inttraCompanyId);
    }

    public List<ESContact> getESCompanyContact(Long inttraCompanyId) {
        return mapper.getESCompanyContactsByInttraCompanyId(inttraCompanyId);
    }

    public long getNextInttraCompanyId() {
        return mapper.getNextInttraCompanyId();
    }
}
