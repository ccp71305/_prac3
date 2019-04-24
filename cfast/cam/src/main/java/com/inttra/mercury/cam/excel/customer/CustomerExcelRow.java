package com.inttra.mercury.cam.excel.customer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerExcelRow {
    static class Column {
        final static int COMPANY_NAME = 0;
        final static int CUSTOMER_ALIAS = 1;
        final static int STREET1 = 2;
        final static int STREET2 = 3;
        final static int CITY = 4;
        final static int STATE = 5;
        final static int COUNTRY = 6;
        final static int POSTAL_CODE = 7;
        final static int HEADQUARTERS = 8;
        final static int PARENT_ALIAS = 9;
        final static int CONTROLLING_BRANCH_ALIAS = 10;
    }

    private String name;
    private String alias;
    private String street1;
    private String street2;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private Boolean headquarters;
    private String parentAlias;
    private String controllingBranchAlias;
}
