package com.inttra.mercury.booking.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.booking.model.CarrierRule;

public class CarrierRuleDao {

	private static final Logger logger = LoggerFactory.getLogger(CarrierRuleDao.class);

    private DynamoDBTableMapper<CarrierRule, String, String> tableMapper;

    @Inject
    public CarrierRuleDao(DynamoDBMapper mapper) {
        tableMapper = mapper.newTableMapper(CarrierRule.class);
    }
    
    public List<CarrierRule> findByCarrierId(String carrierId) {
    	
        Map<String, AttributeValue> eav = new HashMap<String, AttributeValue>();
        eav.put(":carrierId", new AttributeValue().withS(carrierId));

        DynamoDBQueryExpression<CarrierRule> query = new DynamoDBQueryExpression<CarrierRule>()
                .withKeyConditionExpression("carrierId = :carrierId")
                .withExpressionAttributeValues(eav);

        List<CarrierRule> rules = tableMapper.query(query);
        
        logger.debug(String.format("Found %d records for carrierId %s", rules.size(), carrierId));
        
        return rules;

    }
    
    public CarrierRule findByCarrierIdAndRuleId(String carrierId, String ruleId) {
    	return tableMapper.load(carrierId, ruleId);
    }
    
    public CarrierRule save(CarrierRule entity) {
        tableMapper.save(entity);
        return entity;
    }

    public void delete(CarrierRule entity) {
    	tableMapper.delete(entity);
    }
    
}
