package com.inttra.mercury.containertype.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContainerType {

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

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    private String lastModifiedBy;

}
