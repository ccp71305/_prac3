package com.inttra.mercury.shipment.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.shipment.model.DynamoDBShipmentBooking;
import static com.inttra.mercury.shipment.model.DynamoDBShipmentBooking.INTTRA_COMPANY_ID_BL_INDEX_NAME;
import com.inttra.mercury.shipment.model.DynamoDBShipmentSi;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ShipmentSiDao extends DynamoDBCrudRepository<DynamoDBShipmentSi, DynamoHashKey<String>> {

    @Inject
    public ShipmentSiDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(DynamoDBShipmentBooking.class)
                        .build()
        );
    }

    public List<DynamoDBShipmentSi> getByInttraCompanyIdBillOfLading(String inttraCompanyId, String billOfLadingNumber) {
        final DynamoDBShipmentSi siData = new DynamoDBShipmentSi();
        siData.setInttraCompanyId(inttraCompanyId);
        siData.setBillOfLading(billOfLadingNumber);
        List<DynamoDBShipmentSi> gsiQueryResult = query(INTTRA_COMPANY_ID_BL_INDEX_NAME, siData.getInttraCompanyIdBillOfLadingKey(), null,
                "inttraCompanyIdBillOfLading = :hashKeyValue");
        if (gsiQueryResult == null || gsiQueryResult.isEmpty()) {
            return Collections.emptyList();
        }
        return findAll(gsiQueryResult.stream().collect(Collectors.toList()));
    }
}
