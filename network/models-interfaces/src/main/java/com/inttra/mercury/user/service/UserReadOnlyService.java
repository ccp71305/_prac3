package com.inttra.mercury.user.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;

import java.util.List;

public interface UserReadOnlyService {

    User getUser(InttraPrincipal loggedInUser, int userId);

    List<User> getCompanyAdmins(InttraPrincipal loggedInUser, int networkParticipantId);
}
