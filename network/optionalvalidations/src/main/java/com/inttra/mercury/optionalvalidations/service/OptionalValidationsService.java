package com.inttra.mercury.optionalvalidations.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.optionalvalidations.model.Audit;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationsDao;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class OptionalValidationsService {

    private OptionalValidationsDao optionalValidationsDao;

    @Inject
    public OptionalValidationsService(OptionalValidationsDao optionalValidationsDao) {
        this.optionalValidationsDao = optionalValidationsDao;
    }

    public OptionalValidation createOrUpdate(InttraPrincipal actor, OptionalValidation optionalValidation) {
        if(optionalValidation != null) {
            if(foundOptionalValidation(optionalValidation.getHashKey())){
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
            return optionalValidationsDao.save(optionalValidation);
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

    private boolean foundOptionalValidation(String hashKey) {
        if(!Strings.isNullOrEmpty(hashKey)) {
            return findByHashKey(hashKey).isPresent();
        }
        return false;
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

    public List<String> listCarrierRules(ModuleType moduleType, Integer inttraCompanyId, boolean includeInactive) {
        return optionalValidationsDao.findByModuleAndCompanyId(moduleType, inttraCompanyId, includeInactive).stream()
                .map(OptionalValidation::getRuleName).collect(Collectors.toList());
    }
}
