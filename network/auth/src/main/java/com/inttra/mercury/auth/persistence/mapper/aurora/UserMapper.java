package com.inttra.mercury.auth.persistence.mapper.aurora;

import com.inttra.mercury.auth.model.User;

public interface UserMapper {

    User getUserById(int userId);
    User getUserByLogin(String loginName);
    void addUser(User user);



}
