package com.inttra.mercury.booking.template.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "Template")
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class Template implements DynamoHashAndSortKey<String, String>{

	@DynamoDBHashKey
	private String hashKey;
	
	@DynamoDBRangeKey
	private String sortKey;
	
	private String name;
	
	private String data;

	private Audit audit;

	public Template(User createdBy, String name, String data) {
		this.hashKey = calcHashKey(createdBy.getCompanyId());
		this.sortKey = calcSortKey(createdBy.getUserId(), name);
		this.name = name;
		this.data = data;
		this.audit = new Audit(createdBy, createdBy);
	}

	public static String calcHashKey(Integer companyId) {
		return String.format("t_%d", companyId);
	}
	
	public static String calcSortKey(Integer userId, String name) {
		return String.format("%d_%s", userId, name);
	}

}
