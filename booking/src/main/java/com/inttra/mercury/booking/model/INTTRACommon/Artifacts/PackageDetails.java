package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.util.StringListPattern;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;
import java.util.*;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class PackageDetails {
    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @ApiModelProperty(value = "Internal Use Only to indicate it is Outer, Inner or InnerInner.")
    private PackageType packageType;

    @Max(99999999)
    @ApiModelProperty(required = true, value = "Line item in the sequence.")
    private Integer lineNumber;

    @Max(99999999)
    @ApiModelProperty(value = "Number of outer packages. Required if typeValue or typeDescription are provided.")
    private Integer count;

    @Size(max = 17, message = ERROR_999990)
    @ApiModelProperty(value = "Code for outer package type. Enum: StandardName, ShortName, EDI, X12, Xml, IMO ")
    //TODO: why not enum?
    private String typeCode;

    @Size(max = 17, message = ERROR_999990)
    @ApiModelProperty(value = "Universal EDI package code. Required if typeCode provided.")
    private String typeValue;

    //@Size(max = 35, message = ERROR_999990)
    @ApiModelProperty(value = "Description of the outer package type.")
    private String typeDescription;

    @Max(99999999)
    @ApiModelProperty(value = "Number of inner packages. Required if inTypeValue or InTypeDescription are provided.")
    private Integer inCount;

    @Size(max = 17, message = ERROR_999990)
    @ApiModelProperty(value = "Code for inner package type.")
    private String inTypeCode;

    @Size(max = 17, message = ERROR_999990)
    @ApiModelProperty(value = "Universal EDI package code. Required if inTypeCode is provided.")
    private String inTypeValue;

    //@Size(max = 35, message = ERROR_999990)
    @ApiModelProperty(value = "Description of the inner package type.")
    private String inTypeDescription;

    @Max(99999999)
    @ApiModelProperty(value = "Number of inner inner packages. Required if inInTypeValue or inInTypeDescription are provided.")
    private Integer inInCount;

    @Size(max = 17, message = ERROR_999990)
    @ApiModelProperty(value = "Code for inner inner package type.")
    private String inInTypeCode;

    @Size(max = 17, message = ERROR_999990)
    @ApiModelProperty(value = "Universal EDI package code.")
    private String inInTypeValue;

    //@Size(max = 35, message = ERROR_999990)
    @ApiModelProperty(value = "Description of the inner inner package type.")
    private String inInTypeDescription;

    @Size(max = 1024, message = ERROR_999990)
    private String goodsDescription;

    private GoodsClassificationType goodsClassificationType;

    @Size(max = 35, message = ERROR_999990)
    private String goodsClassificationValue;

    @Size(max = 35, message = ERROR_999990)
    private String goodsClassificationSchedBValue;

    @Valid
    private Weight goodsGrossWeight;
    
    @Valid
    private Weight goodsNetWeight;

    @Valid
    private Volume goodsGrossVolume;

    @Valid
    private List<GoodsReference> goodsReferences = new ArrayList<>();

    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> marks = new ArrayList<>();
    
    @Valid
    private List<MarksAndNumber> marksAndNumbers = new ArrayList<>();
    
    @Valid
    private OutOfGaugeDetails outOfGaugeDetails;

    @Valid
    private List<SplitGoodsDetails> splitGoodsDetailsList = new ArrayList<>();

    @Valid
    private List<DangerousGoods> dangerousGoods;

    @JsonIgnore
    private Integer cargoItemNumber;

    public void addSplitGoodsDetail(SplitGoodsDetails splitGoodsDetails) {
        if (this.splitGoodsDetailsList == null) {
            this.splitGoodsDetailsList = new ArrayList<SplitGoodsDetails>();
        }
        this.splitGoodsDetailsList.add(splitGoodsDetails);
    }

    public void addGoodsReference(GoodsReference goodsReference) {
        if (goodsReferences == null) {
            this.goodsReferences = new ArrayList<GoodsReference>();
        }
        goodsReferences.add(goodsReference);
    }

    public void addPackageMark(String mark) {
        if (marks == null) {
            marks = new ArrayList<String>();
        }

        marks.add(mark);
    }

    public PackageTypeCodeType calcPackageTypeCodeType() {
        try {
            return PackageTypeCodeType.valueOf(typeCode);
        } catch (RuntimeException e) {
            return null;
        }
    }

    public PackageTypeCodeType calcInPackageTypeCodeType() {
        try {
            return PackageTypeCodeType.valueOf(inTypeCode);
        } catch (RuntimeException e) {
            return null;
        }
    }

    public PackageTypeCodeType calcInInPackageTypeCodeType() {
        try {
            return PackageTypeCodeType.valueOf(inInTypeCode);
        } catch (RuntimeException e) {
            return null;
        }
    }

    public PackageTypeCodeType calcPackageTypeCodeType(String code) {
        try {
            return PackageTypeCodeType.valueOf(code);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Used by email template
     */
    @JsonIgnore
    @DynamoDBIgnore
    public Map<String, List<GoodsReference>> getSplittedGoodsReference() {
        if(this.goodsReferences != null) {
            return this.goodsReferences.stream()
                    .collect(Collectors.toMap(
                            r -> r.getType().name(), // key mapper
                            r -> new ArrayList<GoodsReference>() {{ // value mapper
                                add(r);
                            }},
                            (r1, r2) -> {  // merge if key is same
                                r1.addAll(r2);
                                return r1;
                            })
                    );
        } else{
            return Collections.emptyMap();
        }
    }

    public List<SplitGoodsDetails> calcSplitGoodsDetails(){
        return new ArrayList<>(Optional.ofNullable(this.splitGoodsDetailsList).orElse(Collections.emptyList()));
    }

    @JsonIgnore
    @DynamoDBIgnore
    public boolean hasDangerousGoods() {
    if (this.getDangerousGoods() != null && !this.getDangerousGoods().isEmpty()
        && this.getDangerousGoods().stream().anyMatch(dangerousGoods -> !Strings.isNullOrEmpty(dangerousGoods.getCode()))) {
            return true;
        }
        return false;
    }

}

