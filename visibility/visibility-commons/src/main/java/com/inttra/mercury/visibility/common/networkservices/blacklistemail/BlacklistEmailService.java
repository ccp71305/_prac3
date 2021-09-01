package com.inttra.mercury.visibility.common.networkservices.blacklistemail;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.format.FormatServiceImpl;

import java.util.Collection;
import java.util.Set;

@ImplementedBy(BlacklistEmailServiceImpl.class)
public interface BlacklistEmailService {
    public Set<String> validate(Collection<String> sourceEmailAddressList);
}
