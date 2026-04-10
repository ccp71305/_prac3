package com.inttra.mercury.booking.template.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.cloudsdk.database.annotation.TTL;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;

import java.time.OffsetDateTime;
import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

/**
 * DynamoDB entity for Template data.
 * Migrated to AWS SDK 2.x Enhanced Client.
 */
@Table(name = "Template")
@DynamoDbBean
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class Template implements Expires {

	private String hashKey;
	
	private String sortKey;
	
	private String name;
	
	@TTL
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

	@DynamoDbPartitionKey
	@DynamoDbAttribute("hashKey")
	public String getHashKey() {
		return hashKey;
	}

	@DynamoDbSortKey
	@DynamoDbAttribute("sortKey")
	public String getSortKey() {
		return sortKey;
	}

	@DynamoDbAttribute("name")
	public String getName() {
		return name;
	}

	@Override
	@DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
	@DynamoDbAttribute("expiresOn")
	public Date getExpiresOn() {
		return expiresOn;
	}

	@DynamoDbAttribute("data")
	public String getData() {
		return data;
	}

	@DynamoDbAttribute("formatVersion")
	public String getFormatVersion() {
		return formatVersion;
	}

	public static String calcSortKey(String name) {
		return String.format("t_%s", name);
	}

	public static Date calcExpiresOn(OffsetDateTime now) {
		return new Date((Date.from(now.plusDays(366).toInstant()).getTime() / 1000) * 1000);
	}
	
}
