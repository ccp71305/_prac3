package com.inttra.mercury.booking.template.persistence;

import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.inject.Inject;

/**
 * Data Access Object for {@link TemplateSummary} entities.
 * Migrated to cloud-sdk's DatabaseRepository using AWS SDK 2.x.
 */
public class TemplateSummaryDao {

    private final DatabaseRepository<TemplateSummary, DefaultCompositeKey<String, String>> repository;

    @Inject
    public TemplateSummaryDao(DatabaseRepository<TemplateSummary, DefaultCompositeKey<String, String>> repository) {
        this.repository = repository;
    }

    /**
     * Saves a TemplateSummary entity to DynamoDB.
     *
     * @param templateSummary the entity to save
     * @return the saved entity
     */
    public TemplateSummary save(TemplateSummary templateSummary) {
        return repository.save(templateSummary);
    }

    /**
     * Finds all templates for a given company ID with sort key prefix filter.
     *
     * @param companyId the company ID (partition key)
     * @return list of TemplateSummary for the company
     */
    public List<TemplateSummary> findByCompanyId(Integer companyId) {
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .partitionKeyValue(CloudAttributeValue.ofString(String.valueOf(companyId)))
            .sortKeyName("sortKey")
            .sortKeyValue(CloudAttributeValue.ofString("s_"))
            .sortKeyCondition("BEGINS_WITH")
            .build();
        return repository.query(querySpec);
    }

    /**
     * Finds templates for a company filtered by carrier ID.
     *
     * @param companyId the company ID (partition key)
     * @param carrierId the carrier ID to filter by
     * @return list of matching TemplateSummary entities
     */
    public List<TemplateSummary> findByCompanyIdAndCarrierId(Integer companyId, Integer carrierId) {
        Map<String, CloudAttributeValue> expressionValues = new HashMap<>();
        expressionValues.put(":carrierId", CloudAttributeValue.ofNumber(carrierId));

        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .partitionKeyValue(CloudAttributeValue.ofString(String.valueOf(companyId)))
            .sortKeyName("sortKey")
            .sortKeyValue(CloudAttributeValue.ofString("s_"))
            .sortKeyCondition("BEGINS_WITH")
            .filterExpression("carrierId = :carrierId")
            .expressionAttributeValues(expressionValues)
            .build();
        return repository.query(querySpec);
    }

    /**
     * Finds templates for a company filtered by port of discharge location code.
     *
     * @param companyId the company ID (partition key)
     * @param portOfDischargeLocationCode the port code to filter by
     * @return list of matching TemplateSummary entities
     */
    public List<TemplateSummary> findByCompanyIdAndPortOfDischargeLocationCode(Integer companyId, String portOfDischargeLocationCode) {
        Map<String, CloudAttributeValue> expressionValues = new HashMap<>();
        expressionValues.put(":portOfDischargeLocationCode", CloudAttributeValue.ofString(portOfDischargeLocationCode));

        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .partitionKeyValue(CloudAttributeValue.ofString(String.valueOf(companyId)))
            .sortKeyName("sortKey")
            .sortKeyValue(CloudAttributeValue.ofString("s_"))
            .sortKeyCondition("BEGINS_WITH")
            .filterExpression("portOfDischargeLocationCode = :portOfDischargeLocationCode")
            .expressionAttributeValues(expressionValues)
            .build();
        return repository.query(querySpec);
    }

    /**
     * Finds a specific template by company ID and name.
     *
     * @param companyId the company ID (partition key)
     * @param name the template name
     * @return optional containing the found entity
     */
    public Optional<TemplateSummary> findByCompanyIdAndName(Integer companyId, String name) {
        return repository.findById(new DefaultCompositeKey<>(String.valueOf(companyId), TemplateSummary.calcSortKey(name)));
    }

    /**
     * Deletes a template by company ID and name.
     *
     * @param companyId the company ID (partition key)
     * @param name the template name
     */
    public void delete(Integer companyId, String name) {
        repository.deleteById(new DefaultCompositeKey<>(String.valueOf(companyId), TemplateSummary.calcSortKey(name)));
    }
}
