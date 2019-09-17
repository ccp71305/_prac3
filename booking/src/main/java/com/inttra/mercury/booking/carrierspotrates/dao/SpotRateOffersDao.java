package com.inttra.mercury.booking.carrierspotrates.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.carrierspotrates.model.Offers;
import com.inttra.mercury.booking.carrierspotrates.model.OffersDetail;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class SpotRateOffersDao extends DynamoDBCrudRepository<OffersDetail, DynamoHashAndSortKey<String, String>> {

    @Inject
    public SpotRateOffersDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(Offers.class)
                        .build()
        );
    }

    // find using hashkey
    public List<OffersDetail> findByOfferKey(String offerKey) {
        return query(offerKey, "offerKey = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    // find by offer Id from external API
    public List<OffersDetail> findByOfferId(String offerId) {
        List<OffersDetail> offersDetails = query(OffersDetail.OFFER_ID_INDEX, offerId,
                null, "offerId = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
        // take key from first matching offers detail
        if (!offersDetails.isEmpty()) {
            return findByOfferKey(offersDetails.get(0).getOfferKey());
        } else {
            return new ArrayList<>();
        }
    }

}
