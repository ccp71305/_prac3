package com.inttra.mercury.emailservice.service;

import java.util.List;

public interface BlacklistEmailReadOnlyService {
    List<String> filterBlacklistedEmails(List<String> sourceEmailAddressList);
}
