package com.inttra.mercury.users.providers.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.users.model.CompanyDomainWhitelist;
import com.inttra.mercury.users.persistence.UserDao;

public class DomainWhiteListService {

    private UserDao userDao;

    @Inject
    public DomainWhiteListService(UserDao userDao) {
        this.userDao = userDao;
    }


    public boolean isWhitelistedDomain(String emailAddress, Integer companyId) {
        String domain = emailAddress.substring(emailAddress.indexOf("@") + 1).trim().toLowerCase();
        CompanyDomainWhitelist companyDomainWhitelist = userDao.getDomainWhitelist(domain, companyId);
        if (companyDomainWhitelist != null) {
            return true;
        }
        return false;
    }

}
