package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Equipment {
    private Integer count;

    private String supplierType;

    private String containerNumber;

    private String containerProfileCode;

    private Weight netWeight;

    private Volume netVolume;

    private AirFlow airFlow;

    private Boolean nonActiveReefer;

    private Temperature temperature;

    private List<ContainerSeal> containerSeals;

    private List<EquipmentReference> references = new ArrayList<>();

    private List<String> comments = new ArrayList<>();

    private List<DangerousGoods> dangerousGoods;
}
