package com.inttra.mercury.booking.networkservices.referencedata.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.inttra.mercury.booking.networkservices.Status;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContainerType {
	
	public static final String TYPE_CATEGORY_REEFER = "Reefer";
	
	public static final String TYPE_CATEGORY_HYBRID = "Hybrid";
	
	public static final String TYPE_CATEGORY_NOT_CONTROLLED = "Not Controlled";

    private int id;

    private String typeCode;

    private String groupCode;

    private String typeCategory;

    private String description;

    private String shortDescription;

    private boolean oogFlag;

    private String listHeight;

    private Double height;

    private String listLength;

    private Double length;

    private String listWidth;

    private Double width;

    private boolean spareIndicator;

    private String nonStandardType;

    private boolean displayFlag;

    private String displayCategory;

    private Status statusCode;

    private double teu;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    @JsonDeserialize(using = FlexibleDateDeserializer.class)
    private Date lastModifiedDateUtc;

    private String lastModifiedBy;
}
