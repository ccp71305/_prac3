package com.inttra.mercury.connections.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.validator.AccountValidator;

import java.util.HashMap;
import java.util.Map;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

public class Utils {

    public static void validateLoggedInUser(InttraPrincipal loggedInUser, NetworkParticipant networkParticipant) {
        Map<String, String> rolesCompanyIdMap = new HashMap<>();
        rolesCompanyIdMap.put(NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID);
        rolesCompanyIdMap.put(COMPANY_USER_ADMIN_ROLE, networkParticipant.getInttraCompanyId().toString());
        AccountValidator.validateUserAuthorization(loggedInUser, rolesCompanyIdMap);
    }
}
