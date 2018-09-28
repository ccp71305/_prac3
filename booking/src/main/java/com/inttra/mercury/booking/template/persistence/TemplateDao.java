package com.inttra.mercury.booking.template.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKeyImpl;

import java.util.Optional;

import javax.inject.Inject;

public class TemplateDao extends DynamoDBCrudRepository<Template, DynamoHashAndSortKey<String, String>> {

	@Inject
	public TemplateDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                    .builder()
                    .domainType(Template.class)
                    .build()
            );
	}

	public Optional<Template> findByCompanyIdUserIdAndName(Integer companyId, Integer userId, String name) {
		return findOne(new DynamoHashAndSortKeyImpl<String, String>(Template.calcHashKey(companyId), 
				Template.calcSortKey(userId, name)));
	}
	
	public void delete(Integer companyId, Integer userId, String name) throws DBRecordNotFoundException {
		deleteById(new DynamoHashAndSortKeyImpl<String, String>(Template.calcHashKey(companyId), 
				Template.calcSortKey(userId, name)));
	}

}
