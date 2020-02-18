package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class Equipment {
    private Integer count;

    private String supplierType;

    private String containerNumber;

    private String containerProfileCode;

    private Weight netWeight;

    private Volume netVolume;

    private AirFlow airFlow;

    private boolean nonActiveReefer;

    private Temperature temperature;

    private List<ContainerSeal> containerSeals;

    private List<EquipmentReference> references = new ArrayList<>();

    private List<String> comments = new ArrayList<>();

    private List<DangerousGoods> dangerousGoods;
}
