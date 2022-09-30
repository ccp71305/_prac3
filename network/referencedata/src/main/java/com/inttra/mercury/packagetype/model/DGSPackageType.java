package com.inttra.mercury.packagetype.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DGSPackageType  extends PackageType{

    @Builder(builderMethodName = "DGSPackageTypeBuilder")

    public DGSPackageType(int id,String standardName,String shortName,String description,String edifactCode,
                          String x12Code,String xmlCode, Status statusCode,Date lastModifiedDateUtc,
                          String lastModifiedBy,String imoCode,String type) {
        super(id,standardName,shortName,description,edifactCode,x12Code,xmlCode,statusCode,lastModifiedDateUtc,
               lastModifiedBy);
       this.imoCode = imoCode;
       this.type = type;

    }

    private String imoCode;
    private String type;
}
