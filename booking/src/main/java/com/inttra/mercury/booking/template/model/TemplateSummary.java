package com.inttra.mercury.booking.template.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dynamodb.Audit;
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
public class TemplateSummary implements DynamoHashAndSortKey<String, String>, Expires {

	@DynamoDBHashKey
	private String hashKey;
	
	@DynamoDBRangeKey
	private String name;
	
	@DynamoDBAttribute
	@DynamoDBTypeConverted(converter = DateToEpochSecond.class)
	private Date expiresOn;
	
	@DynamoDBAttribute
	private Integer carrierId;
	
	@DynamoDBAttribute
	private String portOfDischargeLocationCode;
		
	private Audit audit;
	
	public TemplateSummary(User createdBy, OffsetDateTime createdDateUtc, String name) {
		this.hashKey = calcHashKey(createdBy.getCompanyId());
		this.name = name;
		this.audit = new Audit(createdBy);
		this.audit.setLastModifiedBy(createdBy.getName());
		this.audit.setLastModifiedById(createdBy.getId());
		this.audit.setLastModifiedByFullName(createdBy.calcFullName());
		this.audit.setLastModifiedDateUtc(createdDateUtc);
		this.expiresOn = new Date((Date.from(createdDateUtc.plusDays(366).toInstant()).getTime() / 1000) * 1000);
	}
	
	public static String calcHashKey(Integer companyId) {
		return String.format("s_%d", companyId);
	}

	@Override
	public String getSortKey() {
		return getName();
	}

	@Override
	public void setSortKey(String sortKey) {
		setName(sortKey);
	}
	
	
}
