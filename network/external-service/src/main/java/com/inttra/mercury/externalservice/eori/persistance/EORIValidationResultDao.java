package com.inttra.mercury.externalservice.eori.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.persistance.mapper.EORIValidationResultMapper;
import java.util.Collections;
import java.util.Set;

public class EORIValidationResultDao {
    private final EORIValidationResultMapper eoriValidationResultMapper;

    @Inject
    public EORIValidationResultDao(EORIValidationResultMapper eoriValidationResultMapper) {
        this.eoriValidationResultMapper = eoriValidationResultMapper;
    }

    public Set<EORIDetails> findByEoriNumbers(Set<String> eoriNumbers) {
        Set<EORIDetails> resultSet = eoriValidationResultMapper.findByEoriNumbers(eoriNumbers);
        return resultSet == null ? Collections.emptySet() : resultSet;
    }

    public void upsert(EORIDetails entity) {
        eoriValidationResultMapper.upsert(entity);
    }

}
