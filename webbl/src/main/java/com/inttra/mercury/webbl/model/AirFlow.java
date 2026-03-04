package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.inttra.mercury.webbl.model.types.AirFlowType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class AirFlow {
    private AirFlowType type;

    private Double value;
}
