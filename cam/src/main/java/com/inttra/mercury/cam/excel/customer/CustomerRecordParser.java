package com.inttra.mercury.cam.excel.customer;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.service.message.ErrorString;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ProcessedRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static org.apache.commons.lang3.StringUtils.trimToNull;

@Singleton
public class CustomerRecordParser {
    public static final String YES = "Y";
    public static final String NO = "N";

    public ProcessedRecord<CustomerExcelRow> parse(ExcelRow valueRow) {
        final CustomerExcelRow row = new CustomerExcelRow();
        List<ErrorString> errors = new ArrayList<>();
        getTrimmed(valueRow, CustomerExcelRow.Column.COMPANY_NAME)
                .ifPresent(row::setName);

        getTrimmed(valueRow, CustomerExcelRow.Column.CUSTOMER_ALIAS)
                .ifPresent(row::setAlias);

        getTrimmed(valueRow, CustomerExcelRow.Column.PARENT_ALIAS)
                .ifPresent(row::setParentAlias);

        getTrimmed(valueRow, CustomerExcelRow.Column.CONTROLLING_BRANCH_ALIAS)
                .ifPresent(row::setControllingBranchAlias);


        initAddressFields(valueRow, row);


        validateField(errors, row.getName(), ExcelErrorMessages.CUSTOMER_NAME_BLANK,
                Customer.NAME_MAX, ExcelErrorMessages.CUSTOMER_NAME_TOO_LONG);
        validateField(errors, row.getAlias(), ExcelErrorMessages.CUSTOMER_ALIAS_BLANK,
                Customer.ALIAS_MAX, ExcelErrorMessages.CUSTOMER_ALIAS_TOO_LONG);
        validateField(errors, row.getParentAlias(), null,
                Customer.ALIAS_MAX, ExcelErrorMessages.PARENT_CUSTOMER_ALIAS_TOO_LONG);
        validateAddress(row, errors);
        validateHeadquartersFlag(valueRow, row, errors);
        validateChildIsNotHeadquarter(row, errors);

        return new ProcessedRecord<>(valueRow.getRowIndex(), row, errors);
    }

    private void validateAddress(CustomerExcelRow row, List<ErrorString> errors) {
        validateField(errors, row.getStreet1(), ExcelErrorMessages.ADDRESS_STREET1_BLANK,
                Address.STREET1_MAX, ExcelErrorMessages.ADDRESS_STREET1_TOO_LONG);
        validateField(errors, row.getStreet2(), null,
                Address.STREET2_MAX, ExcelErrorMessages.ADDRESS_STREET2_TOO_LONG);
        validateField(errors, row.getPostalCode(), null,
                Address.POSTAL_CODE_MAX, ExcelErrorMessages.ADDRESS_POSTAL_CODE_TOO_LONG);
        validateField(errors, row.getCity(), ExcelErrorMessages.ADDRESS_CITY_BLANK,
                Address.CITY_MAX, ExcelErrorMessages.ADDRESS_CITY_TOO_LONG);
        validateField(errors, row.getState(), ExcelErrorMessages.ADDRESS_STATE_BLANK,
                Address.STATE_MAX, ExcelErrorMessages.ADDRESS_STATE_TOO_LONG);
        validateField(errors, row.getCountry(), ExcelErrorMessages.ADDRESS_COUNTRY_BLANK,
                Address.COUNTRY_MAX, ExcelErrorMessages.ADDRESS_COUNTRY_TOO_LONG);
    }

    private void validateHeadquartersFlag(ExcelRow valueRow, CustomerExcelRow row, List<ErrorString> errors) {
        Optional<String> headquartersOpt = getTrimmed(valueRow, CustomerExcelRow.Column.HEADQUARTERS);
        if (headquartersOpt.isPresent()) {
            String headquarters = headquartersOpt.get();
            if (headquarters.equalsIgnoreCase(YES)) {
                row.setHeadquarters(true);
            } else if (headquarters.equalsIgnoreCase(NO)) {
                row.setHeadquarters(false);
            } else {
                errors.add(wrap(ExcelErrorMessages.HEADQUARTERS_INVALID));
            }
        } else {
            row.setHeadquarters(false);
        }
    }

    private void validateField(List<ErrorString> errors, String field, String fieldBlankError, int fieldMaxLength, String lengthExceededError) {
        if (field == null && fieldBlankError != null) {
            errors.add(wrap(fieldBlankError));
        } else if (field != null && field.length() > fieldMaxLength) {
            errors.add(wrap(lengthExceededError, fieldMaxLength));
        }
    }

    private void initAddressFields(ExcelRow valueRow, CustomerExcelRow row) {
        getTrimmed(valueRow, CustomerExcelRow.Column.STREET1)
                .ifPresent(row::setStreet1);

        getTrimmed(valueRow, CustomerExcelRow.Column.STREET2)
                .ifPresent(row::setStreet2);

        getTrimmed(valueRow, CustomerExcelRow.Column.COUNTRY)
                .ifPresent(row::setCountry);

        getTrimmed(valueRow, CustomerExcelRow.Column.STATE)
                .ifPresent(row::setState);

        getTrimmed(valueRow, CustomerExcelRow.Column.CITY)
                .ifPresent(row::setCity);

        getTrimmed(valueRow, CustomerExcelRow.Column.POSTAL_CODE)
                .ifPresent(row::setPostalCode);
    }

    private void validateChildIsNotHeadquarter(CustomerExcelRow row, List<ErrorString> errors) {
        final boolean isHeadquarter = row.getHeadquarters() != null && row.getHeadquarters();
        if (isHeadquarter && row.getParentAlias() != null) {
            errors.add(wrap(ExcelErrorMessages.INVALID_CHILD_HEADQUARTER));
        }
    }

    private Optional<String> getTrimmed(ExcelRow valueRow, int column) {
        String trimmed = trimToNull(valueRow.getColumnValue(column));
        return Optional.ofNullable(trimmed);
    }
}
