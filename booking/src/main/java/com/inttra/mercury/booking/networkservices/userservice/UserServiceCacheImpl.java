package com.inttra.mercury.booking.networkservices.userservice;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import org.apache.commons.lang3.StringUtils;

public class UserServiceCacheImpl implements UserService {

    public final UserServiceImpl userService;
    private final ServiceCache<String, User> userCache;

    @Inject
    public UserServiceCacheImpl(UserServiceImpl userService,
                                @Named(LocalCacheModule.USER_CACHE) ServiceCache<String, User> userIdToUserCache) {
        this.userService = userService;
        this.userCache = userIdToUserCache;

    }

    @Override
    public String getUserCompanyId(String loginName) {
        return userService.getUserCompanyId(loginName);
    }

    @Override
    public User getUserById(String userId) {
        if (StringUtils.isBlank(userId)) {
            return null;
        }

        return userCache.getValue(userId).orElse(null);
    }
}
