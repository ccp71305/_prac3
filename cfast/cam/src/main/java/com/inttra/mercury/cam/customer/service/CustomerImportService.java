package com.inttra.mercury.cam.customer.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.service.message.ErrorString;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ExcelWorksheet;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.customer.CustomerExcelRow;
import com.inttra.mercury.cam.excel.customer.CustomerRecordMapper;
import com.inttra.mercury.cam.excel.customer.CustomerRecordParser;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static com.inttra.mercury.cam.excel.ExcelRow.fromWorksheet;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

@Singleton
public class CustomerImportService {
    private static final double RECORDS_THRESHOLD = 1000;
    private static final Integer GLOBAL_ERROR = -1;
    private static final int HEADER_ROWS_COUNT = 1;

    private final CustomerRecordParser customerRecordParser = new CustomerRecordParser();
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final CustomerRecordMapper customerRecordMapper;
    private final CustomerService customerService;
    private final ErrorMessagesService errorMessagesService;

    @Inject
    public CustomerImportService(CustomerRecordMapper customerRecordMapper, CustomerService customerService, ErrorMessagesService errorMessagesService) {
        this.customerRecordMapper = customerRecordMapper;
        this.customerService = customerService;
        this.errorMessagesService = errorMessagesService;
    }

    public ImportResult importContracts(TenantContext context, ExcelWorkbook workbook) {
        ExcelWorksheet excelWorksheet = workbook.getWorksheets().get(0);
        List<ExcelRow> excelRows = fromWorksheet(excelWorksheet);

        if (excelRows.size() <= HEADER_ROWS_COUNT) {
            return new ImportResult(workbook.getUniqueId(),
                    singletonMap(GLOBAL_ERROR, singletonList(ExcelErrorMessages.NO_DATA_TO_IMPORT)));
        }

        List<ExcelRow> customerRows = excelRows.subList(HEADER_ROWS_COUNT, excelRows.size());

        if (customerRows.size() > RECORDS_THRESHOLD) {
            return new ImportResult(workbook.getUniqueId(),
                    singletonMap(GLOBAL_ERROR, singletonList(String.format(ExcelErrorMessages.TOO_MANY_RECORDS, excelRows.size(), RECORDS_THRESHOLD))));
        }

        List<ProcessedRecord<CustomerExcelRow>> parsedRecordsList = parseRows(customerRows);
        Map<Integer, List<String>> rowErrors = collectRowErrors(context, parsedRecordsList);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(workbook.getUniqueId(), rowErrors);
        }

        final Set<String> parentAliases = collectParentAliases(parsedRecordsList);
        List<ProcessedRecord<Customer>> customerProcessedRecords = parsedRecordsList.stream()
                .map(record -> customerRecordMapper.mapRecord(record, parentAliases))
                .collect(toList());

        checkForDuplicateAliases(customerProcessedRecords);
        checkAliasesDoNotExist(customerProcessedRecords);
        validateWithBeanAnnotations(customerProcessedRecords);

        rowErrors = collectRowErrors(context, customerProcessedRecords);
        if (!rowErrors.isEmpty()) {
            return new ImportResult(workbook.getUniqueId(), rowErrors);
        }

        //save customers
        List<Customer> savedParentCustomers = saveParentCustomers(parentAliases, customerProcessedRecords);

        List<CustomerExcelRow> childRecords = parsedRecordsList.stream()
                .map(ProcessedRecord::getBean)
                .filter(customerExcelRow -> !parentAliases.contains(customerExcelRow.getAlias()))
                .collect(toList());
        saveChildCustomers(customerProcessedRecords, savedParentCustomers, childRecords);

        return new ImportResult(workbook.getUniqueId(), Collections.emptyMap());
    }

    private void saveChildCustomers(List<ProcessedRecord<Customer>> customerProcessedRecords, List<Customer> savedParentCustomers, List<CustomerExcelRow> childRecords) {
        childRecords.forEach(childRecord -> {
            String parentAlias = childRecord.getParentAlias();
            Optional<Customer> childCustomerOpt = findCustomerByAlias(customerProcessedRecords, childRecord.getAlias());
            childCustomerOpt.ifPresent(childCustomer -> {
                populateParentCustomerKey(savedParentCustomers, parentAlias, childCustomer);
                customerService.addCustomer(childCustomer);
            });
        });
    }

    private void populateParentCustomerKey(List<Customer> savedParentCustomers, String parentAlias, Customer customer) {
        if (customer.getParentCustomerKey() == null) {
            savedParentCustomers.stream()
                    .filter(parentCustomer -> parentCustomer.getAlias().equals(parentAlias))
                    .findFirst()
                    .ifPresent(parent -> customer.setParentCustomerKey(parent.getCustomerKey()));
        }
    }

    private List<Customer> saveParentCustomers(Set<String> parentAliases, List<ProcessedRecord<Customer>> customerProcessedRecords) {
        return customerProcessedRecords.stream()
                .map(ProcessedRecord::getBean)
                .filter(customer -> parentAliases.contains(customer.getAlias()))
                .map(customerService::addCustomer)
                .collect(toList());
    }

    private Optional<Customer> findCustomerByAlias(List<ProcessedRecord<Customer>> customerProcessedRecords, String alias) {
        return customerProcessedRecords.stream()
                .map(ProcessedRecord::getBean)
                .filter(customer -> customer.getAlias().equals(alias))
                .findFirst();
    }

    private Set<String> collectParentAliases(List<ProcessedRecord<CustomerExcelRow>> parsedRecordsList) {
        return parsedRecordsList.stream()
                .map(ProcessedRecord::getBean)
                .filter(CustomerExcelRow::getHeadquarters)
                .filter(customerExcelRow -> customerExcelRow.getParentAlias() == null)
                .map(CustomerExcelRow::getAlias)
                .collect(toSet());
    }

    private void checkAliasesDoNotExist(List<ProcessedRecord<Customer>> customerProcessedRecords) {
        customerProcessedRecords.forEach(record -> {
            final String alias = record.getBean().getAlias();
            customerService.getByAlias(alias).ifPresent(existingAlias ->
                    record.getErrors().add(wrap(ErrorMessages.CUSTOMER_ALIAS_IN_USE)));
        });
    }

    private void checkForDuplicateAliases(List<ProcessedRecord<Customer>> parsedRecordsList) {
        parsedRecordsList.stream()
                .collect(Collectors.groupingBy(record -> record.getBean().getAlias().toUpperCase()))
                .forEach((alias, records) -> {
                    if (records.size() > 1) {
                        String duplicateRows = records.stream()
                                .skip(1)
                                .map(ProcessedRecord::getRowIndex)
                                .map(Object::toString)
                                .collect(Collectors.joining(", "));
                        records.get(0).getErrors().add(wrap(ErrorMessages.DUPLICATE_CUSTOMERS, duplicateRows));
                    }
                });
    }

    private void validateWithBeanAnnotations(List<ProcessedRecord<Customer>> records) {
        for (ProcessedRecord<Customer> record : records) {
            Set<ConstraintViolation<Customer>> violations = validator.validate(record.getBean());
            if (violations.isEmpty()) continue;

            List<ErrorString> errors = violations.stream()
                    .map(v -> wrap("%s: %s", v.getPropertyPath().toString(), v.getMessage()))
                    .collect(Collectors.toList());
            record.getErrors().addAll(errors);
        }
    }

    private List<ProcessedRecord<CustomerExcelRow>> parseRows(List<ExcelRow> customerRows) {
        return customerRows.stream()
                .map(customerRecordParser::parse)
                .collect(toList());
    }

    private <T> Map<Integer, List<String>> collectRowErrors(TenantContext context,
                                                            List<ProcessedRecord<T>> parsedRecordsList) {
        return parsedRecordsList.stream()
                .filter(record -> !record.isValid())
                .collect(toMap(ProcessedRecord::getRowIndex, (ProcessedRecord<?> record) -> record.getErrors().stream()
                        .map(key -> errorMessagesService.formatError(context, key))
                        .collect(toList())));
    }
}
