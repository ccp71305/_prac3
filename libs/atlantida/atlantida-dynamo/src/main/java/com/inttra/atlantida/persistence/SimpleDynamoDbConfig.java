package com.inttra.atlantida.persistence;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SimpleDynamoDbConfig implements DynamoDbConfig {

    private String tablesPrefix;
}
