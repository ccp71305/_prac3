package com.inttra.mercury.users.service;

import javax.inject.Inject;
import com.inttra.mercury.auth.persistence.mapper.aurora.UserProfilePreferencesMapper;
import com.inttra.mercury.users.model.UserProfilePreference;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Select;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;

@Slf4j
public class UserProfilePreferencesService {
    private final UserProfilePreferencesMapper sharedLoginDao;

    @Inject
    public UserProfilePreferencesService(UserProfilePreferencesMapper argSharedLoginDao) {
        this.sharedLoginDao = argSharedLoginDao;
    }

    public UserProfilePreference getUserProfilePreference(int userId) {
        UserProfilePreference preference = select(userId);
        if (null==preference){
            DateTime dt = new DateTime(DateTimeZone.UTC);
            preference = UserProfilePreference.builder().
                    userId(userId).
                    companyInfoPreference(false).
                    inttraEntitlementPreference(false).
                    userInfoPreference(false).
                    createdDate(dt.toDate()).
                    lastModifiedDate(dt.toDate()).build();
            create(preference);
            log.info("successfully added shared login preferences for userid" + userId);
        }
        return preference;
    }

    public void create(UserProfilePreference preference){
        sharedLoginDao.insert(preference);
    }

    public void update(UserProfilePreference preference){
        sharedLoginDao.update(preference);
    }


    public UserProfilePreference select(int userId){
        return sharedLoginDao.getPreferenceByUserId(userId);
    }
}
