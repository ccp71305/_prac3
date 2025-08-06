package com.inttra.mercury.registration.model;

public enum RegistrationStatus {
    SUBMITTED(false),
    PENDING_OFAC(false),
    OFAC_PASSED(false),
    OFAC_FAILED(false),
    ON_HOLD(false),
    COMPANY_CREATED(false),
    USER_CREATED(false),
    USER_CREATION_FAILED(false),
    COMPLETED(true),
    FAILED(false),
    UPDATED(false),
    DECLINED(true),
    EMAIL_BLACKLISTED(false),
    DOMAIN_WHITELISTED(false),
    DOMAIN_WHITELIST_FAILED(false);
    private boolean terminal;

    private RegistrationStatus(boolean terminal) {
        this.terminal = terminal;
    }

    public boolean isTerminal() {
        return this.terminal;
    }
}
