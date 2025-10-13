package com.inttra.mercury.user.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.inttra.InttraUserDao;
import com.inttra.mercury.user.persistence.inttra.model.ESDataSecurityDetail;
import com.inttra.mercury.user.persistence.inttra.model.ESUser;
import com.inttra.mercury.user.persistence.inttra.model.ESUserContact;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Slf4j
public class InttraUserService {

    private InttraUserDao inttraUserDao;

    private static final int CONTACT_RESOURCE_ID = 13;
    private static final String DUMMY_PHONE_NUMBER = "9999999999";
    private static final String LOGIN_NAME_FORMAT = "%s_%s";
    private static final String LOGIN_NAME_WITH_SUFFIX_FORMAT = "%s_%s_%s";
    private static final String ACCOUNT_STATUS = "ACT";
    private final String adminLegacyUserId;
    private static final int MAX_LOGIN_NAME_RETRY = 10;
    private static final List<Long> DEFAULT_ROLES = Arrays.asList(800154L, 800155L, 800156L, 800157L, 800158L); // default roles to be assigned to new user

    @Inject
    public InttraUserService(InttraUserDao inttraUserDao, @Named("adminLegacyUserId") String adminLegacyUserId) {
        this.inttraUserDao = inttraUserDao;
        this.adminLegacyUserId = adminLegacyUserId;
    }


    @Transactional
    public User createUser(User user) {
        try {
            log.debug("Legacy user creation started for user:  " + user.getLoginName());
            long startTime = System.currentTimeMillis();
            validateAdminUserId(adminLegacyUserId);
            long adminUserIdLong = Long.parseLong(adminLegacyUserId);
            long userGroupId = inttraUserDao.getUserGroupIdForCompany(user.getCompanyId().toString());
            Long generatedUserId = inttraUserDao.getNextESUserId();
            user.setLegacyUserId(generatedUserId.intValue()); // set legacy userId

            long securityKey = createSecurity(adminUserIdLong, userGroupId, Long.valueOf(user.getCompanyId()));
            long contactId = createESContact(user, userGroupId, securityKey);
            createESUser(user, contactId);

            // update the userId on data_security table with correct userId.
            inttraUserDao.updateUserIdOnDataSecurityDetail(generatedUserId, adminUserIdLong, Long.parseLong(user.getCompanyId().toString()), securityKey);

            addRoles(user, userGroupId);
            addToGroupUsers(generatedUserId, userGroupId);

            log.debug("Legacy user creation ended for user:  " + user.getLoginName());
            log.info(String.format("Time taken create legacy user %s is %s ms", user.getLoginName(), System.currentTimeMillis() - startTime));

        }
        catch (Exception ex) {
            log.error("Error during legacyUserCreation", ex);
            throw new RuntimeException(ex);
        }

        return user;
    }

    private void addToGroupUsers(long userId, long userGroupId) {
        inttraUserDao.insertToGroupUsers(userId, userGroupId);
    }

    private void addRoles(User user, long userGroupId) {
        if(user.getLegacyRoles() != null && !user.getLegacyRoles().isEmpty()) {
            List<Long> legacyRoles = user.getLegacyRoles().stream()
                    .filter(role -> isLong(role))
                    .map(role -> Long.valueOf(role)).collect(Collectors.toList());
            inttraUserDao.insertESRoles(user.getLegacyUserId(), userGroupId, Long.valueOf(user.getCompanyId()), legacyRoles);
        }
    }

    private void updateRoles(long userId, long userGroupId, String companyId, List<Long> legacyRoles) {
        inttraUserDao.deleteESRoles(userId);
        List<Long> rolesIdList = legacyRoles != null ? new ArrayList<>(legacyRoles) : new ArrayList<>();
        inttraUserDao.insertESRoles(userId, userGroupId, Long.valueOf(companyId), rolesIdList);
    }

    private void createESUser(User user, long contactId) {
        String loginName = buildLoginName(user);
        inttraUserDao.insertESUser(ESUser.builder()
                .userId(user.getLegacyUserId())
                .contactId(contactId)
                .loginName(loginName)
                .password(UUID.randomUUID().toString())
                .accountStatus(ACCOUNT_STATUS)
                .build());
    }


    private long createESContact(User user, long userGroupId, long securityKey) {

        Long contactId = inttraUserDao.getNextESContactId();
        inttraUserDao.insertESContact(ESUserContact.builder()
                .contactId(contactId)
                .securityKey(securityKey)
                .firstName(user.getFirstName())
                .surName(user.getSurName())
                .middleName(user.getMiddleName())
                .primaryPhone(Strings.isNullOrEmpty(user.getPrimaryPhone()) ? DUMMY_PHONE_NUMBER : user.getPrimaryPhone())
                .mobilePhone(user.getMobilePhone())
                .emailAddress(user.getEmailAddress())
                .fax(user.getFax())
                .build());
        return contactId;
    }

    private void updateESContact(ESUserContact esUserContact) {
        inttraUserDao.updateESContact(esUserContact);
    }

    private long createSecurity(long userId, long userGroupId, long companyId) {
        long securityKeyValue = inttraUserDao.getNextSecurityKeyValue();
        if(securityKeyValue == 0) {
            throw new RuntimeException("Error during generating securityKeyValue");
        }
        inttraUserDao.insertESDataSecurity(securityKeyValue, CONTACT_RESOURCE_ID);
        inttraUserDao.insertESDataSecurityDetail(ESDataSecurityDetail.builder()
                .securityKey(securityKeyValue)
                .userId(userId)
                .userGroupId(userGroupId)
                .companyId(companyId)
                .exchangeId(0)
                .perspective("NA")
                .build());
        return securityKeyValue;
    }

    private void validateAdminUserId(String adminUserId) {
        try {
            long adminUserIdLong = Long.parseLong(adminUserId);
            if(!inttraUserDao.adminUserExists(adminUserIdLong)) {
                throw new IllegalArgumentException("Admin UserId does not exists.");
            }
        }
        catch (Exception ex) {
            throw new IllegalArgumentException("Invalid adminUserId: "  + adminUserId, ex);
        }
    }

    private String buildLoginName(User user) {
        String tempLoginName = String.format(LOGIN_NAME_FORMAT, user.getCompanyId(), user.getLoginName());
        Random random = new Random();
        int counter = 0;
        boolean found = false;

        do{
            if(!inttraUserDao.loginNameExist(tempLoginName)) {
                found = true;
                break;
            }

            tempLoginName = String.format(LOGIN_NAME_WITH_SUFFIX_FORMAT, user.getCompanyId(), random.nextInt(10000), user.getLoginName());
            counter++;
        }while (counter < MAX_LOGIN_NAME_RETRY);

         if(!found) {
             throw new IllegalArgumentException("Loginname already exists : " + user.getLoginName());
         }
        return tempLoginName;
    }


    private boolean isLong(String value) {
        try {
            if(Strings.isNullOrEmpty(value)) {
                return false;
            }
            Long.parseLong(value);
            return true;
        }
        catch (NumberFormatException nfe) {
            return false;
        }
    }
    public void updateUser(int esUserId, String companyId,  ESUserContact esUserContact, List<Long> legacyRoles) {
        try {
            log.debug("Legacy user Update started for user:  " + esUserId);
            long userGroupId = inttraUserDao.getUserGroupIdForCompany(companyId);
            long contactId = inttraUserDao.getESContactId(esUserId);
            esUserContact.setContactId(contactId);
            updateESContact(esUserContact);
            updateRoles(esUserId, userGroupId, companyId, legacyRoles);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static ESUserContact buildESUserContact(User user) {
        return ESUserContact.builder()
                .firstName(user.getFirstName())
                .surName(user.getSurName())
                .middleName(user.getMiddleName())
                .primaryPhone(Strings.isNullOrEmpty(user.getPrimaryPhone()) ? DUMMY_PHONE_NUMBER : user.getPrimaryPhone())
                .mobilePhone(user.getMobilePhone())
                .emailAddress(user.getEmailAddress())
                .fax(user.getFax())
                .build();
    }
}
