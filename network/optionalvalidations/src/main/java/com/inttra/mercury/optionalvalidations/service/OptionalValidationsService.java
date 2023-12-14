package com.inttra.mercury.optionalvalidations.service;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.optionalvalidations.model.Audit;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.model.OptionalValidationDefinition;
import com.inttra.mercury.optionalvalidations.model.ValidationType;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationDefinitionDao;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationsDao;
import org.apache.commons.lang3.EnumUtils;

import jakarta.ws.rs.BadRequestException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class OptionalValidationsService {

    private OptionalValidationsDao optionalValidationsDao;
    private OptionalValidationDefinitionDao optionalValidationDefinitionDao;

    @Inject
    public OptionalValidationsService(OptionalValidationsDao optionalValidationsDao, OptionalValidationDefinitionDao optionalValidationDefinitionDao) {
        this.optionalValidationsDao = optionalValidationsDao;
        this.optionalValidationDefinitionDao = optionalValidationDefinitionDao;
    }

    public OptionalValidation createOrUpdate(InttraPrincipal actor, OptionalValidation optionalValidation) {
        if(optionalValidation != null) {

            // validate validationType value
            if(!EnumUtils.isValidEnum(ValidationType.class, optionalValidation.getValidationType())) {
                throw new BadRequestException("Invalid validation type value");
            }

            Optional<OptionalValidation> ov = null;
            if(!Strings.isNullOrEmpty(optionalValidation.getHashKey())) {
                ov = findByHashKey(optionalValidation.getHashKey());
            }

            if(ov != null && ov.isPresent()) {
                optionalValidation.setVersion(ov.get().getVersion());
                optionalValidation.setAudit(ov.get().getAudit());
                return update(actor, optionalValidation);
            }
            else {
                return create(actor, optionalValidation);
            }
        }
        return null;
    }

    private OptionalValidation create(InttraPrincipal actor, OptionalValidation optionalValidation) {
        if (optionalValidation != null) {
            setAudit(actor, optionalValidation);
            return optionalValidationsDao.save(optionalValidation);
        }
        return null;
    }

    private OptionalValidation update(InttraPrincipal actor, OptionalValidation optionalValidation) {
        if (optionalValidation != null) {
            if(optionalValidation.getAudit() == null) {
                optionalValidation.setAudit(new Audit());
            }
            optionalValidation.getAudit().updateLastModified(actor);
            return optionalValidationsDao.save(optionalValidation, DynamoDBMapperConfig.SaveBehavior.UPDATE_SKIP_NULL_ATTRIBUTES);
        }
        return null;
    }

    private void setAudit(InttraPrincipal actor, OptionalValidation optionalValidation) {
        if(optionalValidation != null) {
            if (optionalValidation.getAudit() == null) {
                optionalValidation.setAudit(new Audit(actor));
            }
        }
    }

    public Optional<OptionalValidation> findByHashKey(String hashKey) {
        return optionalValidationsDao.findOne(new DynamoHashKeyImpl(hashKey));
    }

    public List<OptionalValidation> findOptionalValidation(ModuleType moduleType, Integer inttraCompanyId, boolean includeInactive) {
        return optionalValidationsDao.findByModuleAndCompanyId(moduleType, inttraCompanyId, includeInactive);
    }

    public void deleteOptionalValidation(String hashKey) throws DBRecordNotFoundException {
        optionalValidationsDao.deleteById(new DynamoHashKeyImpl<>(hashKey));
    }

    public OptionalValidation updateActiveFlag(InttraPrincipal actor, String hashKey, boolean activeFlag) throws DBRecordNotFoundException {
        Optional<OptionalValidation> optionalValidation = findByHashKey(hashKey);
        if(optionalValidation.isPresent()) {
            optionalValidation.get().setActiveFlag(activeFlag);
            return update(actor, optionalValidation.get());
        }
        else {
            throw new DBRecordNotFoundException(String.format("No OptionalValidation found for hashkey %s:", hashKey));
        }
    }

    public List<String> listRules(ModuleType moduleType, Integer inttraCompanyId, boolean includeInactive) {
        return optionalValidationsDao.findByModuleAndCompanyId(moduleType, inttraCompanyId, includeInactive).stream()
                .map(OptionalValidation::getRuleName).collect(Collectors.toList());
    }

    public List<OptionalValidationDefinition> getOptionalValidationDefinitions() {
        return optionalValidationDefinitionDao.getOptionalValidationDefinitions();
    }
}
