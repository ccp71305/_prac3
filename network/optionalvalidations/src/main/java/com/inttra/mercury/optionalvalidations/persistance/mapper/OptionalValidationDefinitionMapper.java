package com.inttra.mercury.optionalvalidations.persistance.mapper;

import com.inttra.mercury.optionalvalidations.model.OptionalValidationDefinition;
import com.inttra.mercury.optionalvalidations.model.OptionalValidationDefinitionValue;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface OptionalValidationDefinitionMapper {

    @Select("SELECT originalValue, displayValue, description FROM Network.OptionalValidationDefinitions where id = #{id}")
    OptionalValidationDefinitionValue getOptionalValidationDefinitionValue(@Param("id") long id);

    @Select("SELECT id, module FROM Network.OptionalValidationDefinitions where active = 1")
    @Results(id = "OptionalValidationResults", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "module", property = "module"),
            @Result(column = "id", property = "value", javaType = OptionalValidationDefinitionValue.class,
                    one =  @One(select = "getOptionalValidationDefinitionValue"))

    })
    List<OptionalValidationDefinition> getOptionalValidationDefinitions();
}
