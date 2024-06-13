package com.inttra.mercury.networkparticipant.persistence.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.InttraAddress;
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
    private static final String SEQUENCE_NAME_ES_GEOGRAPHY_AREA_SEQ = "ES_GEOGRAPHY_AREA_SEQ";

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

    public void activateCompany(Integer inttraCompanyId, Integer userId) {
        mapper.activateCompany(inttraCompanyId, userId);
    }

    public void deactivateCompany(Integer inttraCompanyId, Integer userId) {
        mapper.deactivateCompany(inttraCompanyId, userId);
    }

    public void updateCompanyName(Integer inttraCompanyId, Integer userId, String companyName) {
        mapper.updateCompanyName(inttraCompanyId, userId, companyName);
    }

    public Long getInttraAddressId(Integer inttraCompanyId) {
        return mapper.getCompanyAddressId(inttraCompanyId);
    }

    public int updateCompanyAddress(InttraAddress inttraAddress) {
        return mapper.updateCompanyAddress(inttraAddress);
    }

    public Integer getExistingGeoArea(InttraAddress inttraAddress) {
        return mapper.getExistingGeoArea(inttraAddress);
    }

    public void updateGeographyArea(InttraAddress inttraAddress) {
        mapper.updateGeographyArea(inttraAddress);
    }

    public Long getNextSequenceNumberForGeographyArea(){
        return mapper.getNextSequenceNumber(SEQUENCE_NAME_ES_GEOGRAPHY_AREA_SEQ);
    }

    public boolean createGeographyArea(InttraAddress inttraAddress, Long id) {
        return mapper.createGeographyArea(inttraAddress, id) == 1 ? true : false;
    }

    public String getExistingPostalCode(InttraAddress inttraAddress) {
        return mapper.getExistingPostalCode(inttraAddress);
    }

    public boolean isGeoAreaAndPostalCodeComboExist(InttraAddress inttraAddress) {
        Integer result = mapper.isGeoAreaAndPostalCodeComboExist(inttraAddress);
        return (result != null && result > 0) ? true : false;
    }

    public boolean createPostalCode(InttraAddress inttraAddress) {
        return mapper.createPostalCode(inttraAddress) == 1 ? true : false;
    }

    public void createPostalCodeAndGeographyAreaIdCombo(InttraAddress inttraAddress) {
        mapper.createPostalCodeAndGeographyAreaIdCombo(inttraAddress);
    }

    public void updateGovernmentId(String governmentId, Integer inttraCompanyId, Integer userId) {
        mapper.updateCompanyGovernmentId(governmentId, inttraCompanyId, userId);
    }

    public void removeParent(int inttraCompany, int companyLevel){
        mapper.removeParent(inttraCompany, companyLevel);
    }

    public int insertParent(int inttraParentCompany, int inttraCompany, int companyLevel){
        return mapper.insertParent(inttraParentCompany, inttraCompany, companyLevel);
    }
}