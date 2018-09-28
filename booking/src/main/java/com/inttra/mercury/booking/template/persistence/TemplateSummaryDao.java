package com.inttra.mercury.booking.template.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKeyImpl;

import java.util.List;
import java.util.Optional;

import javax.inject.Inject;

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
		return query(String.format(TemplateSummary.calcHashKey(companyId)), "hashKey = :hashKeyValue");
	}
	
	public List<TemplateSummary> findByCompanyIdAndUserId(Integer companyId, Integer userId) {
		return query(String.format(TemplateSummary.calcHashKey(companyId)), 
				TemplateSummary.calcSortKey(userId, ""), 
				"hashKey = :hashKeyValue and begins_with(sortKey, :sortKeyValue)");
	}
	
	public Optional<TemplateSummary> findByCompanyIdUserIdAndName(Integer companyId, Integer userId, String name) {
		return findOne(new DynamoHashAndSortKeyImpl<String, String>(TemplateSummary.calcHashKey(companyId), 
				TemplateSummary.calcSortKey(userId, name)));
	}
	
	public void delete(Integer companyId, Integer userId, String name) throws DBRecordNotFoundException {
		deleteById(new DynamoHashAndSortKeyImpl<String, String>(TemplateSummary.calcHashKey(companyId), 
				TemplateSummary.calcSortKey(userId, name)));
	}


}
