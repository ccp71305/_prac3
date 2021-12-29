package com.inttra.mercury.optionalvalidations.persistance;

import com.google.inject.Inject;
import com.inttra.mercury.optionalvalidations.model.OptionalValidationDefinition;
import com.inttra.mercury.optionalvalidations.persistance.mapper.OptionalValidationDefinitionMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class OptionalValidationDefinitionDao {

    private OptionalValidationDefinitionMapper mapper;

    @Inject
    public OptionalValidationDefinitionDao(OptionalValidationDefinitionMapper mapper) {
        this.mapper = mapper;
    }

    public List<OptionalValidationDefinition> getOptionalValidationDefinitions() {
        return mapper.getOptionalValidationDefinitions();
    }
}
