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

import jakarta.inject.Inject;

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

	public Optional<Template> findByCompanyIdAndName(Integer companyId, String name) {
		return findOne(new DynamoHashAndSortKeyImpl<String, String>(String.valueOf(companyId), Template.calcSortKey(name)));
	}
	
	public void delete(Integer companyId, String name) throws DBRecordNotFoundException {
		deleteById(new DynamoHashAndSortKeyImpl<String, String>(String.valueOf(companyId), Template.calcSortKey(name)));
	}

}
