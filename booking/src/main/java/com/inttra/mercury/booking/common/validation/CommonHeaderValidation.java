package com.inttra.mercury.booking.common.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.Contact;

public class CommonHeaderValidation {
    public static boolean checkIfNameExistsWithoutContactInformation(final Contact contact) {
        if (contact != null && contact.getName() != null) {
            if ((contact.getEmails() == null || contact.getEmails().isEmpty()) &&
                    (contact.getFaxes() == null || contact.getFaxes().isEmpty()) &&
                    (contact.getPhones() == null || contact.getPhones().isEmpty())) {
                return true;
            }
        }
        return false;
    }
}
