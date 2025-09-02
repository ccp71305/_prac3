package com.inttra.mercury.externalservice.eori.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.externalservice.eori.model.EORIDetails;
import com.inttra.mercury.externalservice.eori.persistance.mapper.EORIValidationResultMapper;

public class EORIValidationResultDao {
    private final EORIValidationResultMapper eoriValidationResultMapper;

    @Inject
    public EORIValidationResultDao(EORIValidationResultMapper eoriValidationResultMapper) {
        this.eoriValidationResultMapper = eoriValidationResultMapper;
    }

    public java.util.List<EORIDetails> findByEoriNumbers(java.util.List<String> eoriNumbers) {
        return eoriValidationResultMapper.findByEoriNumbers(eoriNumbers);
    }

    public void upsert(EORIDetails entity) {
        eoriValidationResultMapper.upsert(entity);
    }

}
