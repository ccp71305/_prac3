package com.inttra.mercury.booking.networkservices.userservice;

import com.inttra.mercury.auth.model.User;

public interface UserService {

    public String getUserCompanyId(String loginName);

    public User getUserById(String userId);

}
