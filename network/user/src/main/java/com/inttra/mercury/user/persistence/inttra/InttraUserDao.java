package com.inttra.mercury.user.persistence.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.user.persistence.inttra.model.ESDataSecurityDetail;
import com.inttra.mercury.user.persistence.inttra.model.ESUser;
import com.inttra.mercury.user.persistence.inttra.model.ESUserContact;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class InttraUserDao {

    private InttraUserMapper inttraUserMapper;

    private static final String SEQ_ES_DATA_SECURITY = "es_data_security_seq";
    private static final String SEQ_ES_CONTACT_ID = "es_contact_seq";
    private static final String SEQ_ES_USER_ID = "es_user_seq";


    @Inject
    public InttraUserDao(InttraUserMapper inttraUserMapper) {
        this.inttraUserMapper = inttraUserMapper;
    }

    public Long getUserGroupIdForCompany(String companyId) {
        return inttraUserMapper.getUserGroupIdForCompany(companyId);
    }

    public boolean loginNameExist(String loginName) {
        Long userId = inttraUserMapper.getUserId(loginName);
        return userId != null && userId > 0;
    }

    public Long getNextSecurityKeyValue() {
        return inttraUserMapper.getNextSequenceNumber(SEQ_ES_DATA_SECURITY);
    }

    public void insertESDataSecurity(long securityKey, int resourceId) {
        inttraUserMapper.insertDataSecurity(securityKey, resourceId);
    }

    public void insertESDataSecurityDetail(ESDataSecurityDetail esDataSecurityDetail) {
        inttraUserMapper.insertDataSecurityDetail(esDataSecurityDetail);
    }

    public Long getNextESContactId() {
        return inttraUserMapper.getNextSequenceNumber(SEQ_ES_CONTACT_ID);
    }

    public Long getESContactId(long userId) {
        return inttraUserMapper.getESContactId(userId);
    }

    public Long getNextESUserId() {
        return inttraUserMapper.getNextSequenceNumber(SEQ_ES_USER_ID);
    }

    public void insertESUser(ESUser esUser){
        inttraUserMapper.insertESUser(esUser);
    }

    public void updateESContact(ESUserContact esUserContact) {
        inttraUserMapper.updateESContact(esUserContact);
    }

    public void updateGroupUsers(long userId, long userGroupId) {
        inttraUserMapper.updateGroupUsers(userId, userGroupId);
    }

    public void deleteESRoles(long userId) {
        inttraUserMapper.deleteESRoles(userId);
    }

    public void updateESDataSecurityDetail(long companyId, long userGroupId, long userId) {
        inttraUserMapper.updateESDataSecurityDetail(companyId, userGroupId, userId);
    }

    public void insertESRoles(long userId, long userGroupId, long companyId, List<Long> rolesIdList) {
        inttraUserMapper.insertESRoles(userId, userGroupId, companyId, rolesIdList);
    }

    public void insertESContact(ESUserContact esUserContact) {
        inttraUserMapper.insertESContact(esUserContact);
    }

    public void insertToGroupUsers(long userId, long userGroupId) {
        inttraUserMapper.insertIntoGroupUsers(userId, userGroupId);
    }

    public boolean adminUserExists(long userId) {
        return inttraUserMapper.getUserCount(userId) > 0;
    }

    public void updateUserIdOnDataSecurityDetail(long newuserId, long oldUserId, long companyId, long securityKey) {
        inttraUserMapper.updateUserIdOnDataSecurityDetail(newuserId, oldUserId, companyId, securityKey);
    }
}
