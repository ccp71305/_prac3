package com.inttra.mercury.booking.template.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.model.DateToEpochSecond;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;

import java.time.OffsetDateTime;
import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "Template")
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class Template implements DynamoHashAndSortKey<String, String>, Expires {

	@DynamoDBHashKey
	private String hashKey;
	
	@DynamoDBRangeKey
	private String sortKey;
	
	private String name;
	
	@DynamoDBAttribute
	@DynamoDBTypeConverted(converter = DateToEpochSecond.class)
	private Date expiresOn;
	
	private String data;
	
	private String formatVersion;
	
	public Template(User createdBy, OffsetDateTime createdDateUtc, String name, String data, String formatVersion) {
		this.hashKey = String.valueOf(createdBy.getCompanyId());
		this.sortKey = calcSortKey(name);
		this.name = name;
		this.expiresOn = calcExpiresOn(createdDateUtc);
		this.data = data;
		this.formatVersion = formatVersion;
	}

	public static String calcSortKey(String name) {
		return String.format("t_%s", name);
	}

	public static Date calcExpiresOn(OffsetDateTime now) {
		return new Date((Date.from(now.plusDays(366).toInstant()).getTime() / 1000) * 1000);
	}
	
}
