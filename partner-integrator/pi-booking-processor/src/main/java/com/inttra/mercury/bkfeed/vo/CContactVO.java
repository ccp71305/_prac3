package com.inttra.mercury.bkfeed.vo;

import java.util.List;

public class CContactVO {

    private String contactName;
    private List<String> phone;
    private List<String> email;
    private List<String> fax;

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public List<String> getPhone() {
        return phone;
    }

    public void setPhone(List<String> phone) {
        this.phone = phone;
    }

    public List<String> getEmail() {
        return email;
    }

    public void setEmail(List<String> email) {
        this.email = email;
    }

    public List<String> getFax() {
        return fax;
    }

    public void setFax(List<String> fax) {
        this.fax = fax;
    }

}
