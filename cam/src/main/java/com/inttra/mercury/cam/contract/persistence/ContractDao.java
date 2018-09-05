package com.inttra.mercury.cam.contract.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Account;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class ContractDao extends AbstractDynamoDBRepository<Contract, String> {

    @Inject
    public ContractDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(Contract.class));
    }

    public List<Contract> findByGlobalParticipantId(final Integer globalParticipantId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":val1", new AttributeValue().withN(globalParticipantId.toString()));

        final DynamoDBQueryExpression<Contract> queryExpression = new DynamoDBQueryExpression<Contract>()
                .withIndexName("globalParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :val1")
                .withExpressionAttributeValues(eav);

        List<Contract> contracts = query(queryExpression);
        contracts.forEach(this::enrichPreBasketContract);

        return contracts;
    }

    public List<Contract> findByIds(final List<String> contractIds) {
        final List<Contract> itemsToGet = contractIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .map(id -> Contract.builder().uniqueId(id).build())
                .collect(Collectors.toList());

        List<Contract> contracts = tableMapper.batchLoad(itemsToGet);
        contracts.forEach(this::enrichPreBasketContract);

        return contracts;
    }

    private void enrichPreBasketContract(Contract contract) {
        if (contract.getMqcType() == null) {
            contract.setMqcType(MqcType.TERM);
        }

        List<Commitment> commitments = contract.getCommitments();
        if (commitments != null && !commitments.isEmpty()) {
            commitments.forEach(this::enrichPreBasketCommitment);
        }
    }

    private void enrichPreBasketCommitment(Commitment commitment) {
        if (commitment.getRateType() == RateType.NAC &&
                (commitment.getAccounts() == null || commitment.getAccounts().isEmpty())) {
            List<Account> accounts = Arrays.asList(new Account(commitment.getAccountKey(), commitment.getAccountName()));
            commitment.setAccounts(accounts);
        }
    }
}
