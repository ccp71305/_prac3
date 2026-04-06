package com.inttra.mercury.booking.template.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKeyImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.inject.Inject;

public class TemplateSummaryDao extends DynamoDBCrudRepository<TemplateSummary, DynamoHashAndSortKey<String, String>> {

	@Inject
	public TemplateSummaryDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                    .builder()
                    .domainType(TemplateSummary.class)
                    .build()
            );
	}
	
	public List<TemplateSummary> findByCompanyId(Integer companyId) {
		Map<String, AttributeValue> expressionAttributeValues = new HashMap<String, AttributeValue>();
		expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(String.valueOf(companyId)));
		expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withS("s_"));
		return query(null, expressionAttributeValues, "hashKey = :hashKeyValue and begins_with(sortKey, :sortKeyValue)");
	}

	public List<TemplateSummary> findByCompanyIdAndCarrierId(Integer companyId, Integer carrierId) {
		Map<String, AttributeValue> expressionAttributeValues = new HashMap<String, AttributeValue>();
		expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(String.valueOf(companyId)));
		expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withS("s_"));
		expressionAttributeValues.put(":carrierId", new AttributeValue().withN(String.valueOf(carrierId)));
		return query(null, expressionAttributeValues, "hashKey = :hashKeyValue and begins_with(sortKey, :sortKeyValue)", "carrierId = :carrierId",
				DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
	}

	public List<TemplateSummary> findByCompanyIdAndPortOfDischargeLocationCode(Integer companyId, String portOfDischargeLocationCode) {
		Map<String, AttributeValue> expressionAttributeValues = new HashMap<String, AttributeValue>();
		expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(String.valueOf(companyId)));
		expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withS("s_"));
		expressionAttributeValues.put(":portOfDischargeLocationCode", new AttributeValue().withS(portOfDischargeLocationCode));
		return query(null, expressionAttributeValues, "hashKey = :hashKeyValue and begins_with(sortKey, :sortKeyValue)", "portOfDischargeLocationCode = :portOfDischargeLocationCode",
				DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
	}

	public Optional<TemplateSummary> findByCompanyIdAndName(Integer companyId, String name) {
		return findOne(new DynamoHashAndSortKeyImpl<String, String>(String.valueOf(companyId), TemplateSummary.calcSortKey(name)));
	}
	
	public void delete(Integer companyId, String name) throws DBRecordNotFoundException {
		deleteById(new DynamoHashAndSortKeyImpl<String, String>(String.valueOf(companyId), TemplateSummary.calcSortKey(name)));
	}


}
